package pe.edu.upeu.sales.ventas.venta.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.exception.SolicitudInvalidaException;
import pe.edu.upeu.sales.exception.VentaYaAnuladaException;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResumen;
import pe.edu.upeu.sales.ventas.venta.entity.DetalleVenta;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;
import pe.edu.upeu.sales.ventas.venta.mapper.VentaMapper;
import pe.edu.upeu.sales.ventas.venta.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {
    /** Caché del reporte: su TTL y su serializador están en VentaCacheConfig. */
    static final String REPORTE = "reporte-ventas";
    /** La más reciente primero; a igual fecha, la de id mayor. */
    private static final Sort RECIENTES_PRIMERO = Sort.by(Sort.Direction.DESC, "fecha", "id");

    private final VentaRepository ventaRepository;
    /** Única puerta al catálogo: nada de ProductoRepository ni de la entidad Producto. */
    private final ProductoService productoService;
    private final VentaMapper ventaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> buscar(EstadoVenta estado, LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        return ventaRepository.buscar(estado, inicioDe(desde), finDe(hasta), RECIENTES_PRIMERO)
                .stream().map(ventaMapper::toResponse).toList();
    }

    /**
     * Semana 13: el reporte hace 2 consultas de agregación sobre VENTAS/DETALLE_VENTAS; un supervisor
     * lo abre y recarga varias veces con el mismo rango. Se cachea por (desde, hasta) con TTL corto
     * (sales.cache.ttl.reporte-ventas) y se vacía al registrar o anular una venta.
     */
    @Override
    @Cacheable(REPORTE)
    @Transactional(readOnly = true)
    public VentaReporte reporte(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        log.info("Reporte de ventas {}..{} - consulta real a la base", desde, hasta);
        LocalDateTime inicio = inicioDe(desde);
        LocalDateTime fin = finDe(hasta);
        VentaAgregado agregado = ventaRepository.agregar(EstadoVenta.REGISTRADA, inicio, fin);
        List<VentaResumen> ventas = ventaRepository.resumir(EstadoVenta.REGISTRADA, inicio, fin);
        return new VentaReporte(desde, hasta, agregado, ventas);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoVendido> topProductos(LocalDate desde, LocalDate hasta, int limite) {
        validarRango(desde, hasta);
        return ventaRepository.topProductos(EstadoVenta.REGISTRADA, inicioDe(desde), finDe(hasta),
                PageRequest.of(0, limite));
    }

    @Override
    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + id));
        return ventaMapper.toResponse(venta);
    }

    /**
     * Todo o nada: si una línea falla (producto inexistente o sin stock), la excepción sale de este
     * método y Spring hace ROLLBACK de toda la transacción, incluidos los descuentos de stock de las
     * líneas anteriores. ProductoService.descontarStock (@Transactional, propagación REQUIRED) se une
     * a esta misma transacción en vez de abrir una propia.
     */
    @Override
    @CacheEvict(value = REPORTE, allEntries = true)
    @Transactional
    public VentaResponse crear(VentaRequest request, String vendedor) {
        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);
        venta.setVendedor(vendedor);

        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVentaRequest linea : request.detalles()) {
            ProductoResponse producto = productoService.obtener(linea.productoId());   // 404 si no existe
            productoService.descontarStock(linea.productoId(), linea.cantidad());     // 409 si no alcanza

            BigDecimal subtotal = producto.precio().multiply(BigDecimal.valueOf(linea.cantidad()));

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProductoId(producto.id());
            detalle.setNombreProducto(producto.nombre());
            detalle.setCantidad(linea.cantidad());
            detalle.setPrecioUnitario(producto.precio());   // precio vigente, no el que mande el cliente
            detalle.setSubtotal(subtotal);
            venta.agregarDetalle(detalle);

            total = total.add(subtotal);
        }
        venta.setTotal(total);

        venta = ventaRepository.save(venta);   // cascade = ALL: INSERT de VENTAS y de cada DETALLE_VENTAS
        log.info("Venta registrada id={} vendedor={} lineas={} total={}", venta.getId(), vendedor,
                venta.getDetalles().size(), total);
        return ventaMapper.toResponse(venta);
    }

    /**
     * La venta NO se borra: cambia de estado (queda como historial) y cada producto recupera las
     * unidades que se vendieron. Si reponer una línea falla, el ROLLBACK deshace también las
     * líneas anteriores y el cambio de estado. Sin save(): la venta está "managed" (dirty checking).
     */
    @Override
    @CacheEvict(value = REPORTE, allEntries = true)
    @Transactional
    public VentaResponse anular(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + id));
        if (venta.getEstado() == EstadoVenta.ANULADA) {
            throw new VentaYaAnuladaException("La venta " + id + " ya está anulada");
        }
        for (DetalleVenta detalle : venta.getDetalles()) {
            productoService.reponerStock(detalle.getProductoId(), detalle.getCantidad());
        }
        venta.setEstado(EstadoVenta.ANULADA);
        log.info("Venta anulada id={} lineas={} total={}", id, venta.getDetalles().size(), venta.getTotal());
        return ventaMapper.toResponse(venta);
    }

    /** Regla de negocio: un rango al revés no es un rango vacío, es un error del cliente (400). */
    private static void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new SolicitudInvalidaException("La fecha 'desde' (" + desde
                    + ") no puede ser posterior a la fecha 'hasta' (" + hasta + ")");
        }
    }

    /** 2026-11-01 -> 2026-11-01T00:00 (inclusive). */
    private static LocalDateTime inicioDe(LocalDate desde) {
        return desde == null ? null : desde.atStartOfDay();
    }

    /** 2026-11-30 -> 2026-12-01T00:00 (exclusivo): así entra todo el día 30, hasta las 23:59:59.999. */
    private static LocalDateTime finDe(LocalDate hasta) {
        return hasta == null ? null : hasta.plusDays(1).atStartOfDay();
    }
}
