package pe.edu.upeu.sales.exception;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.catalogo.categoria.controller.CategoriaController;
import pe.edu.upeu.sales.catalogo.categoria.service.CategoriaService;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.admin;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/**
 * Semana 14: los errores que antes escapaban del formato {timestamp, status, error, message, path}.
 * Se usa CategoriaController como "cualquier controller": lo que se prueba es el @RestControllerAdvice.
 */
@Import(SecurityConfig.class)
@WebMvcTest(CategoriaController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private ProductoService productoService;

    @Test
    void contentTypeEquivocado_devuelve415ConMensaje() throws Exception {
        mockMvc.perform(post("/api/v1/categorias").with(admin())
                        .contentType(MediaType.TEXT_PLAIN).content("Bebidas"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.error").value("Unsupported Media Type"))
                .andExpect(jsonPath("$.message")
                        .value("El tipo de contenido text/plain no está soportado; envía application/json"))
                .andExpect(jsonPath("$.path").value("/api/v1/categorias"));
    }

    @Test
    void errorInesperado_devuelve500GenericoSinDetallesInternos() throws Exception {
        when(categoriaService.listar()).thenThrow(new IllegalStateException("ORA-12345 detalle interno"));

        mockMvc.perform(get("/api/v1/categorias").with(vendedor()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message", containsString("Error interno del servidor")))
                .andExpect(content().string(not(containsString("ORA-12345"))))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void accessDeniedDentroDelService_devuelve403Uniforme() throws Exception {
        when(categoriaService.listar()).thenThrow(new AccessDeniedException("no"));

        mockMvc.perform(get("/api/v1/categorias").with(vendedor()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("No tienes permiso para esta operación"));
    }

    @Test
    void excepcionDeSpringConCodigoPropio_conservaElCodigo() throws Exception {
        // Accept: application/xml en una API que solo produce JSON -> 406 (HttpMediaTypeNotAcceptableException).
        when(categoriaService.listar()).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/v1/categorias").with(vendedor()).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable());
    }
}
