package pe.edu.upeu.sales.ventas.venta.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.exception.SolicitudInvalidaException;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;
import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResumen;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.service.VentaService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.supervisor;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/** Semana 5: filtros de ventas, reporte, ranking y validación de parámetros de consulta. */
@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
@WebMvcTest(VentaController.class)
class VentaConsultaControllerTest {

    private static final LocalDate NOV_01 = LocalDate.of(2026, 11, 1);
    private static final LocalDate NOV_30 = LocalDate.of(2026, 11, 30);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VentaService ventaService;

    @Test
    void listar_conFiltros_convierteFechasYEstado() throws Exception {
        when(ventaService.buscar(EstadoVenta.REGISTRADA, NOV_01, NOV_30)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/ventas")
                        .param("desde", "2026-11-01").param("hasta", "2026-11-30").param("estado", "REGISTRADA").with(vendedor()))
                .andExpect(status().isOk());

        verify(ventaService).buscar(EstadoVenta.REGISTRADA, NOV_01, NOV_30);
    }

    @Test
    void listar_conFechaMalFormada_devuelve400ConElFormatoEsperado() throws Exception {
        mockMvc.perform(get("/api/v1/ventas").param("desde", "2026-13-45").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "El parámetro 'desde' tiene un valor inválido: 2026-13-45 (formato esperado: yyyy-MM-dd)"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void listar_conEstadoDesconocido_devuelve400ConLosValoresPermitidos() throws Exception {
        mockMvc.perform(get("/api/v1/ventas").param("estado", "PAGADA").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "El parámetro 'estado' tiene un valor inválido: PAGADA (valores permitidos: [REGISTRADA, ANULADA])"));
    }

    @Test
    void listar_conDesdePosteriorAHasta_devuelve400() throws Exception {
        when(ventaService.buscar(null, NOV_30, NOV_01)).thenThrow(new SolicitudInvalidaException(
                "La fecha 'desde' (2026-11-30) no puede ser posterior a la fecha 'hasta' (2026-11-01)"));

        mockMvc.perform(get("/api/v1/ventas").param("desde", "2026-11-30").param("hasta", "2026-11-01").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(
                        "La fecha 'desde' (2026-11-30) no puede ser posterior a la fecha 'hasta' (2026-11-01)"));
    }

    @Test
    void reporte_devuelveAgregadosYResumen() throws Exception {
        VentaReporte reporte = new VentaReporte(NOV_01, NOV_30,
                new VentaAgregado(3, new BigDecimal("172.80")),
                List.of(new VentaResumen(4L, LocalDateTime.of(2026, 11, 25, 19, 30), EstadoVenta.REGISTRADA,
                        new BigDecimal("58.80"), 3)));
        when(ventaService.reporte(NOV_01, NOV_30)).thenReturn(reporte);

        mockMvc.perform(get("/api/v1/ventas/reporte").param("desde", "2026-11-01").param("hasta", "2026-11-30").with(supervisor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.desde").value("2026-11-01"))
                .andExpect(jsonPath("$.agregado.cantidadVentas").value(3))
                .andExpect(jsonPath("$.agregado.totalVendido").value(172.80))
                .andExpect(jsonPath("$.agregado.ticketPromedio").value(57.60))
                .andExpect(jsonPath("$.ventas[0].cantidadDetalles").value(3));
    }

    @Test
    void reporte_sinFechas_devuelve400() throws Exception {
        mockMvc.perform(get("/api/v1/ventas/reporte").param("desde", "2026-11-01").with(supervisor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Falta el parámetro obligatorio 'hasta'"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void topProductos_porDefectoPide5() throws Exception {
        when(ventaService.topProductos(null, null, 5)).thenReturn(List.of(
                new ProductoVendido(1L, "Agua mineral 625 ml", 20L, new BigDecimal("30.00")),
                new ProductoVendido(2L, "Gaseosa 1.5 L", 8L, new BigDecimal("55.20"))));

        mockMvc.perform(get("/api/v1/ventas/top-productos").with(supervisor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombreProducto").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$[0].cantidadVendida").value(20))
                .andExpect(jsonPath("$[1].totalVendido").value(55.20));
    }

    @Test
    void topProductos_conLimiteFueraDeRango_devuelve400() throws Exception {
        mockMvc.perform(get("/api/v1/ventas/top-productos").param("limite", "0").with(supervisor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.limite").value("El límite debe ser al menos 1"));

        mockMvc.perform(get("/api/v1/ventas/top-productos").param("limite", "500").with(supervisor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.limite").value("El límite no puede ser mayor que 50"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void topProductos_conRangoAlReves_devuelve400() throws Exception {
        when(ventaService.topProductos(any(), any(), anyInt()))
                .thenThrow(new SolicitudInvalidaException("La fecha 'desde' (2026-12-31) no puede ser posterior a la fecha 'hasta' (2026-12-01)"));

        mockMvc.perform(get("/api/v1/ventas/top-productos").param("desde", "2026-12-31").param("hasta", "2026-12-01").with(supervisor()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reporte_comoVendedor_devuelve403() throws Exception {
        mockMvc.perform(get("/api/v1/ventas/reporte")
                        .param("desde", "2026-12-01").param("hasta", "2026-12-07").with(vendedor()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ventaService);
    }
}
