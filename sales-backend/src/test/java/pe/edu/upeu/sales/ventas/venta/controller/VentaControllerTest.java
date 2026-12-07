package pe.edu.upeu.sales.ventas.venta.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.exception.StockInsuficienteException;
import pe.edu.upeu.sales.exception.VentaYaAnuladaException;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaResponse;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.service.VentaService;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.eq;
import static org.hamcrest.Matchers.startsWith;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.admin;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.supervisor;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/** Capa web de ventas con el service simulado: validación anidada, códigos HTTP y cuerpos de error. */
@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
@WebMvcTest(VentaController.class)
class VentaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VentaService ventaService;

    private final VentaResponse venta = new VentaResponse(1L, LocalDateTime.of(2026, 12, 7, 10, 30),
            EstadoVenta.REGISTRADA, new BigDecimal("37.80"), "vendedor", List.of(
            new DetalleVentaResponse(1L, "Agua mineral 625 ml", 2, new BigDecimal("1.50"), new BigDecimal("3.00")),
            new DetalleVentaResponse(2L, "Gaseosa 1.5 L", 3, new BigDecimal("6.90"), new BigDecimal("20.70")),
            new DetalleVentaResponse(8L, "Lejía 1 L", 4, new BigDecimal("3.50"), new BigDecimal("14.00"))));

    private String json(Object cuerpo) {
        return objectMapper.writeValueAsString(cuerpo);
    }

    @Test
    void listar_devuelve200ConDetalles() throws Exception {
        when(ventaService.buscar(null, null, null)).thenReturn(List.of(venta));

        mockMvc.perform(get("/api/v1/ventas").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].estado").value("REGISTRADA"))
                .andExpect(jsonPath("$[0].total").value(37.80))
                .andExpect(jsonPath("$[0].detalles.length()").value(3))
                .andExpect(jsonPath("$[0].detalles[1].nombreProducto").value("Gaseosa 1.5 L"));
    }

    @Test
    void obtener_existente_devuelve200() throws Exception {
        when(ventaService.obtener(1L)).thenReturn(venta);

        mockMvc.perform(get("/api/v1/ventas/1").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha").value("2026-12-07T10:30:00"))
                .andExpect(jsonPath("$.detalles[0].subtotal").value(3.00));
    }

    @Test
    void obtener_inexistente_devuelve404() throws Exception {
        when(ventaService.obtener(99L)).thenThrow(new ResourceNotFoundException("Venta no encontrada: 99"));

        mockMvc.perform(get("/api/v1/ventas/99").with(vendedor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Venta no encontrada: 99"))
                .andExpect(jsonPath("$.path").value("/api/v1/ventas/99"));
    }

    @Test
    void crear_valida_devuelve201() throws Exception {
        VentaRequest request = new VentaRequest(List.of(
                new DetalleVentaRequest(1L, 2), new DetalleVentaRequest(2L, 3), new DetalleVentaRequest(8L, 4)));
        when(ventaService.crear(any(VentaRequest.class), any())).thenReturn(venta);

        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON).content(json(request)).with(vendedor()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").value(37.80));
    }

    @Test
    void crear_sinDetalles_devuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"detalles\":[]}").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.detalles").value("La venta debe tener al menos un detalle"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void crear_detalleInvalido_devuelve400ConCampoAnidado() throws Exception {
        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"detalles\":[{\"productoId\":1,\"cantidad\":0},{\"cantidad\":2}]}").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores['detalles[0].cantidad']").value("La cantidad debe ser mayor que cero"))
                .andExpect(jsonPath("$.errores['detalles[1].productoId']").value("El producto es obligatorio"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void crear_productoInexistente_devuelve404() throws Exception {
        when(ventaService.crear(any(VentaRequest.class), any()))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado: 99"));

        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content(json(new VentaRequest(List.of(new DetalleVentaRequest(99L, 1))))).with(vendedor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Producto no encontrado: 99"));
    }

    @Test
    void crear_sinStock_devuelve409() throws Exception {
        when(ventaService.crear(any(VentaRequest.class), any())).thenThrow(new StockInsuficienteException(
                "Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"));

        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content(json(new VentaRequest(List.of(new DetalleVentaRequest(5L, 100))))).with(vendedor()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"));
    }

    @Test
    void anular_registrada_devuelve200ConEstadoAnulada() throws Exception {
        VentaResponse anulada = new VentaResponse(venta.id(), venta.fecha(), EstadoVenta.ANULADA, venta.total(),
                venta.vendedor(), venta.detalles());
        when(ventaService.anular(1L)).thenReturn(anulada);

        mockMvc.perform(patch("/api/v1/ventas/1/anular").with(supervisor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("ANULADA"));
    }

    @Test
    void anular_yaAnulada_devuelve409() throws Exception {
        when(ventaService.anular(3L)).thenThrow(new VentaYaAnuladaException("La venta 3 ya está anulada"));

        mockMvc.perform(patch("/api/v1/ventas/3/anular").with(supervisor()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("La venta 3 ya está anulada"))
                .andExpect(jsonPath("$.path").value("/api/v1/ventas/3/anular"));
    }

    @Test
    void anular_inexistente_devuelve404() throws Exception {
        when(ventaService.anular(99L)).thenThrow(new ResourceNotFoundException("Venta no encontrada: 99"));

        mockMvc.perform(patch("/api/v1/ventas/99/anular").with(supervisor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Venta no encontrada: 99"));
    }

    @Test
    void anular_conPost_devuelve405SinStackTrace() throws Exception {
        mockMvc.perform(post("/api/v1/ventas/1/anular").with(supervisor()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "PATCH"))
                .andExpect(jsonPath("$.message").value("El método POST no está permitido en esta ruta; usa PATCH"))
                .andExpect(jsonPath("$.trace").doesNotExist());

        verifyNoInteractions(ventaService);
    }

    // ---------- Seguridad (semana 10) ----------

    @Test
    void crear_registraLaVentaANombreDelUsuarioDelToken() throws Exception {
        when(ventaService.crear(any(VentaRequest.class), any())).thenReturn(venta);

        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content(json(new VentaRequest(List.of(new DetalleVentaRequest(1L, 2))))).with(vendedor()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vendedor").value("vendedor"));

        verify(ventaService).crear(any(VentaRequest.class), eq("vendedor"));   // el "sub", no el cuerpo
    }

    @Test
    void crear_sinToken_devuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                        .content(json(new VentaRequest(List.of(new DetalleVentaRequest(1L, 2))))))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")));

        verifyNoInteractions(ventaService);
    }

    @Test
    void anular_comoVendedor_devuelve403() throws Exception {
        mockMvc.perform(patch("/api/v1/ventas/1/anular").with(vendedor()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El usuario 'vendedor' no tiene permiso para esta operación"));

        verifyNoInteractions(ventaService);
    }

    @Test
    void anular_comoAdmin_devuelve200() throws Exception {
        when(ventaService.anular(1L)).thenReturn(venta);

        mockMvc.perform(patch("/api/v1/ventas/1/anular").with(admin()))
                .andExpect(status().isOk());
    }
}
