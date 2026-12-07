package pe.edu.upeu.sales.ventas.venta.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.DetalleVenta;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;
import pe.edu.upeu.sales.ventas.venta.mapper.VentaMapper;
import pe.edu.upeu.sales.ventas.venta.repository.VentaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements VentaService {
    private static final Sort POR_ID = Sort.by("id");

    private final VentaRepository ventaRepository;
    /** Única puerta al catálogo: nada de ProductoRepository ni de la entidad Producto. */
    private final ProductoService productoService;
    private final VentaMapper ventaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<VentaResponse> listar() {
        return ventaRepository.findAll(POR_ID).stream().map(ventaMapper::toResponse).toList();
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
    @Transactional
    public VentaResponse crear(VentaRequest request) {
        Venta venta = new Venta();
        venta.setFecha(LocalDateTime.now());
        venta.setEstado(EstadoVenta.REGISTRADA);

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
        log.info("Venta registrada id={} lineas={} total={}", venta.getId(), venta.getDetalles().size(), total);
        return ventaMapper.toResponse(venta);
    }
}
