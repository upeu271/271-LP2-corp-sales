package pe.edu.upeu.sales.ventas.venta.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mapstruct.factory.Mappers;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.exception.SolicitudInvalidaException;
import pe.edu.upeu.sales.exception.StockInsuficienteException;
import pe.edu.upeu.sales.exception.VentaYaAnuladaException;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.DetalleVenta;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;
import pe.edu.upeu.sales.ventas.venta.mapper.VentaMapper;
import pe.edu.upeu.sales.ventas.venta.repository.VentaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Prueba unitaria (sin Spring ni Oracle) del cálculo de la venta. */
@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private ProductoService productoService;
    @Spy
    private VentaMapper ventaMapper = Mappers.getMapper(VentaMapper.class);
    @InjectMocks
    private VentaServiceImpl ventaService;

    private final CategoriaResumen bebidas = new CategoriaResumen(1L, "Bebidas");

    @Test
    void crear_calculaSubtotalesYTotalConElPrecioDelCatalogo() {
        when(productoService.obtener(1L))
                .thenReturn(new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.50"), 120, bebidas));
        when(productoService.obtener(2L))
                .thenReturn(new ProductoResponse(2L, "Gaseosa 1.5 L", new BigDecimal("6.90"), 60, bebidas));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        VentaResponse respuesta = ventaService.crear(new VentaRequest(List.of(
                new DetalleVentaRequest(1L, 2), new DetalleVentaRequest(2L, 3))), "vendedor");

        assertThat(respuesta.estado()).isEqualTo(EstadoVenta.REGISTRADA);
        assertThat(respuesta.vendedor()).isEqualTo("vendedor");               // el username del token
        assertThat(respuesta.total()).isEqualByComparingTo("23.70");          // 2 x 1.50 + 3 x 6.90
        assertThat(respuesta.detalles()).extracting("subtotal")
                .usingElementComparator((a, b) -> ((BigDecimal) a).compareTo((BigDecimal) b))
                .containsExactly(new BigDecimal("3.00"), new BigDecimal("20.70"));
        verify(productoService).descontarStock(1L, 2);
        verify(productoService).descontarStock(2L, 3);

        ArgumentCaptor<Venta> guardada = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).save(guardada.capture());
        assertThat(guardada.getValue().getDetalles()).allSatisfy(d -> assertThat(d.getVenta()).isSameAs(guardada.getValue()));
    }

    @Test
    void crear_sinStock_propagaLaExcepcionYNoGuardaLaVenta() {
        when(productoService.obtener(5L))
                .thenReturn(new ProductoResponse(5L, "Detergente 2 kg", new BigDecimal("18.90"), 25, bebidas));
        doThrow(new StockInsuficienteException("Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"))
                .when(productoService).descontarStock(5L, 100);

        assertThatThrownBy(() -> ventaService.crear(new VentaRequest(List.of(new DetalleVentaRequest(5L, 100))), "vendedor"))
                .isInstanceOf(StockInsuficienteException.class);

        verify(ventaRepository, never()).save(any());
    }

    @Test
    void buscar_conviertePorDiasCompletos_hastaEsExclusivoAlDiaSiguiente() {
        when(ventaRepository.buscar(eq(EstadoVenta.REGISTRADA), any(), any(), any())).thenReturn(List.of());

        ventaService.buscar(EstadoVenta.REGISTRADA, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        verify(ventaRepository).buscar(eq(EstadoVenta.REGISTRADA),
                eq(LocalDateTime.of(2026, 11, 1, 0, 0)),   // desde 00:00 (inclusive)
                eq(LocalDateTime.of(2026, 12, 1, 0, 0)),   // < 1 de diciembre: todo el 30 entra
                any());
    }

    @Test
    void reporte_conDesdePosteriorAHasta_lanza400YNoConsulta() {
        assertThatThrownBy(() -> ventaService.reporte(LocalDate.of(2026, 11, 30), LocalDate.of(2026, 11, 1)))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessage("La fecha 'desde' (2026-11-30) no puede ser posterior a la fecha 'hasta' (2026-11-01)");

        verifyNoInteractions(ventaRepository);
    }

    // ---------- anular (semana 9) ----------

    private Venta ventaRegistrada() {
        Venta venta = new Venta();
        venta.setId(7L);
        venta.setFecha(LocalDateTime.of(2026, 12, 7, 10, 30));
        venta.setEstado(EstadoVenta.REGISTRADA);
        venta.setTotal(new BigDecimal("23.70"));
        venta.agregarDetalle(detalle(1L, "Agua mineral 625 ml", 2, "1.50"));
        venta.agregarDetalle(detalle(2L, "Gaseosa 1.5 L", 3, "6.90"));
        return venta;
    }

    private static DetalleVenta detalle(Long productoId, String nombre, int cantidad, String precio) {
        DetalleVenta d = new DetalleVenta();
        d.setProductoId(productoId);
        d.setNombreProducto(nombre);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(new BigDecimal(precio));
        d.setSubtotal(new BigDecimal(precio).multiply(BigDecimal.valueOf(cantidad)));
        return d;
    }

    @Test
    void anular_reponeElStockDeCadaLineaYCambiaElEstado() {
        Venta venta = ventaRegistrada();
        when(ventaRepository.findById(7L)).thenReturn(Optional.of(venta));

        VentaResponse respuesta = ventaService.anular(7L);

        assertThat(respuesta.estado()).isEqualTo(EstadoVenta.ANULADA);
        assertThat(venta.getEstado()).isEqualTo(EstadoVenta.ANULADA);
        verify(productoService).reponerStock(1L, 2);
        verify(productoService).reponerStock(2L, 3);
        verify(ventaRepository, never()).save(any());   // dirty checking: sin save()
    }

    @Test
    void anular_ventaYaAnulada_lanza409YNoReponeNada() {
        Venta venta = ventaRegistrada();
        venta.setEstado(EstadoVenta.ANULADA);
        when(ventaRepository.findById(7L)).thenReturn(Optional.of(venta));

        assertThatThrownBy(() -> ventaService.anular(7L))
                .isInstanceOf(VentaYaAnuladaException.class)
                .hasMessage("La venta 7 ya está anulada");

        verify(productoService, never()).reponerStock(anyLong(), anyInt());
    }

    @Test
    void anular_ventaInexistente_lanza404() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ventaService.anular(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Venta no encontrada: 99");

        verifyNoInteractions(productoService);
    }
}
