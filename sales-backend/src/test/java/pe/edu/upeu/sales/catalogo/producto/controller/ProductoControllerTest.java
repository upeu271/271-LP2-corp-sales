package pe.edu.upeu.sales.catalogo.producto.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba solo la capa web: el service se reemplaza por un mock, así que no hace falta Oracle.
 * @WebMvcTest también carga los @RestControllerAdvice, por eso se verifican los cuerpos de error.
 */
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductoService productoService;

    private final CategoriaResumen bebidas = new CategoriaResumen(1L, "Bebidas");
    private final CategoriaResumen lacteos = new CategoriaResumen(4L, "Lácteos");

    private final ProductoResponse agua =
            new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.50"), 120, bebidas);

    @Test
    void listar_devuelve200ConLosProductos() throws Exception {
        when(productoService.listar()).thenReturn(List.of(agua));

        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$[0].precio").value(1.50))
                .andExpect(jsonPath("$[0].stock").value(120))
                .andExpect(jsonPath("$[0].categoria.id").value(1))
                .andExpect(jsonPath("$[0].categoria.nombre").value("Bebidas"));

        verify(productoService, never()).listarPorCategoria(any());
    }

    @Test
    void listar_conCategoriaId_filtraPorCategoria() throws Exception {
        when(productoService.listarPorCategoria(1L)).thenReturn(List.of(agua));

        mockMvc.perform(get("/api/v1/productos").param("categoriaId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].categoria.nombre").value("Bebidas"));

        verify(productoService, never()).listar();
    }

    @Test
    void listar_conCategoriaInexistente_devuelve404() throws Exception {
        when(productoService.listarPorCategoria(99L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

        mockMvc.perform(get("/api/v1/productos").param("categoriaId", "99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"));
    }

    @Test
    void obtener_conIdExistente_devuelve200() throws Exception {
        when(productoService.obtener(1L)).thenReturn(agua);

        mockMvc.perform(get("/api/v1/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$.categoria.nombre").value("Bebidas"));
    }

    @Test
    void obtener_conIdInexistente_devuelve404() throws Exception {
        when(productoService.obtener(999L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado: 999"));

        mockMvc.perform(get("/api/v1/productos/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Producto no encontrado: 999"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void crear_conDatosValidos_devuelve201() throws Exception {
        ProductoRequest request = new ProductoRequest("Yogurt fresa 1 L", new BigDecimal("7.20"), 30, 4L);
        when(productoService.crear(any(ProductoRequest.class)))
                .thenReturn(new ProductoResponse(9L, "Yogurt fresa 1 L", new BigDecimal("7.20"), 30, lacteos));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(9))
                .andExpect(jsonPath("$.nombre").value("Yogurt fresa 1 L"))
                .andExpect(jsonPath("$.categoria.id").value(4))
                .andExpect(jsonPath("$.categoria.nombre").value("Lácteos"));
    }

    @Test
    void crear_conCategoriaInexistente_devuelve404() throws Exception {
        ProductoRequest request = new ProductoRequest("Yogurt fresa 1 L", new BigDecimal("7.20"), 30, 99L);
        when(productoService.crear(any(ProductoRequest.class)))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"));
    }

    @Test
    void crear_conDatosInvalidos_devuelve400ConErroresPorCampo() throws Exception {
        ProductoRequest request = new ProductoRequest("", new BigDecimal("-1"), null, null);

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Error de validación en los datos enviados"))
                .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores.precio").value("El precio no puede ser negativo"))
                .andExpect(jsonPath("$.errores.stock").value("El stock es obligatorio"))
                .andExpect(jsonPath("$.errores.categoriaId").value("La categoría es obligatoria"));

        verifyNoInteractions(productoService);
    }

    @Test
    void crear_conJsonMalFormado_devuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Yogurt\",\"precio\":\"abc\",\"stock\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El cuerpo de la petición no es un JSON válido"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void actualizar_conDatosValidos_devuelve200() throws Exception {
        ProductoRequest request = new ProductoRequest("Agua mineral 625 ml", new BigDecimal("1.80"), 100, 1L);
        when(productoService.actualizar(eq(1L), any(ProductoRequest.class)))
                .thenReturn(new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.80"), 100, bebidas));

        mockMvc.perform(put("/api/v1/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.precio").value(1.80))
                .andExpect(jsonPath("$.stock").value(100));
    }

    @Test
    void actualizar_conIdInexistente_devuelve404() throws Exception {
        ProductoRequest request = new ProductoRequest("Agua mineral 625 ml", new BigDecimal("1.80"), 100, 1L);
        when(productoService.actualizar(eq(999L), any(ProductoRequest.class)))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado: 999"));

        mockMvc.perform(put("/api/v1/productos/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminar_conIdExistente_devuelve204SinCuerpo() throws Exception {
        mockMvc.perform(delete("/api/v1/productos/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productoService).eliminar(1L);
    }

    @Test
    void eliminar_conIdInexistente_devuelve404() throws Exception {
        doThrow(new ResourceNotFoundException("Producto no encontrado: 999"))
                .when(productoService).eliminar(999L);

        mockMvc.perform(delete("/api/v1/productos/999"))
                .andExpect(status().isNotFound());
    }
}
