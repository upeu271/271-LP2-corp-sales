package pe.edu.upeu.sales;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.catalogo.producto.controller.ProductoController;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/**
 * Simula lo que hace el navegador: un preflight OPTIONS con Origin y Access-Control-Request-Method.
 * @WebMvcTest carga los WebMvcConfigurer, así que CorsConfig participa (con sales.cors.allowed-origins
 * de application.yml = http://localhost:4200).
 */
@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
@WebMvcTest(ProductoController.class)
class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @Test
    void preflight_desdeElFrontendPermitido_respondeConCabecerasCors() throws Exception {
        mockMvc.perform(options("/api/v1/productos/1")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PUT")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,PUT,PATCH,DELETE"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "content-type"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"));

        verifyNoInteractions(productoService);   // el preflight no llega al controller
    }

    @Test
    void preflight_desdeOtroOrigen_esRechazadoCon403() throws Exception {
        mockMvc.perform(options("/api/v1/productos")
                        .header(HttpHeaders.ORIGIN, "http://sitio-malicioso.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Invalid CORS request"))
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void preflight_conMetodoNoPermitido_esRechazadoCon403() throws Exception {
        mockMvc.perform(options("/api/v1/productos")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4200")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "TRACE"))
                .andExpect(status().isForbidden());
    }

    @Test
    void peticionReal_desdeElFrontend_incluyeAllowOriginYExponeTraceId() throws Exception {
        mockMvc.perform(get("/api/v1/productos/stock-bajo").header(HttpHeaders.ORIGIN, "http://localhost:4200").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, containsString("X-Trace-ID")));
    }

    /**
     * El preflight pasa SIN token (lo responde el filtro CORS de Spring Security antes de autenticar) y
     * el 401 de una petición real lleva Access-Control-Allow-Origin: si no, el navegador ocultaría el
     * 401 al frontend como un "error de CORS" y no sabría que debe iniciar sesión.
     */
    @Test
    void peticionSinToken_devuelve401ConCabecerasCors() throws Exception {
        mockMvc.perform(get("/api/v1/productos").header(HttpHeaders.ORIGIN, "http://localhost:4200"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
    }
}
