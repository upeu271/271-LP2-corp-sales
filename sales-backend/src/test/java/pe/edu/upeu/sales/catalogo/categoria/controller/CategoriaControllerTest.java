package pe.edu.upeu.sales.catalogo.categoria.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaRequest;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import pe.edu.upeu.sales.catalogo.categoria.service.CategoriaService;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ConflictException;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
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
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.admin;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/**
 * Capa web de categorías. CategoriaController también usa ProductoService (subrecurso
 * /categorias/{id}/productos), así que ambos services se reemplazan por mocks.
 */
@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private ProductoService productoService;

    private final CategoriaResponse bebidas = new CategoriaResponse(1L, "Bebidas", "Gaseosas, jugos y agua");

    @Test
    void listar_devuelve200ConLasCategorias() throws Exception {
        when(categoriaService.listar()).thenReturn(List.of(bebidas));

        mockMvc.perform(get("/api/v1/categorias").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Bebidas"))
                .andExpect(jsonPath("$[0].descripcion").value("Gaseosas, jugos y agua"));
    }

    @Test
    void obtener_conIdExistente_devuelve200() throws Exception {
        when(categoriaService.obtener(1L)).thenReturn(bebidas);

        mockMvc.perform(get("/api/v1/categorias/1").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Bebidas"));
    }

    @Test
    void obtener_conIdInexistente_devuelve404() throws Exception {
        when(categoriaService.obtener(99L))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

        mockMvc.perform(get("/api/v1/categorias/99").with(vendedor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"));
    }

    @Test
    void listarProductos_devuelveLosProductosDeLaCategoria() throws Exception {
        when(productoService.listarPorCategoria(1L)).thenReturn(List.of(
                new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.50"), 120,
                        new CategoriaResumen(1L, "Bebidas"))));

        mockMvc.perform(get("/api/v1/categorias/1/productos").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$[0].categoria.nombre").value("Bebidas"));
    }

    @Test
    void crear_conDatosValidos_devuelve201() throws Exception {
        CategoriaRequest request = new CategoriaRequest("Panadería", "Pan, galletas y queques");
        when(categoriaService.crear(any(CategoriaRequest.class)))
                .thenReturn(new CategoriaResponse(5L, "Panadería", "Pan, galletas y queques"));

        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.nombre").value("Panadería"));
    }

    @Test
    void crear_conDatosInvalidos_devuelve400() throws Exception {
        CategoriaRequest request = new CategoriaRequest(" ", "x".repeat(201));

        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores.descripcion")
                        .value("La descripción no debe superar los 200 caracteres"));

        verifyNoInteractions(categoriaService);
    }

    @Test
    void crear_conNombreDuplicado_devuelve409() throws Exception {
        CategoriaRequest request = new CategoriaRequest("Bebidas", null);
        when(categoriaService.crear(any(CategoriaRequest.class)))
                .thenThrow(new ConflictException("Ya existe una categoría con el nombre 'Bebidas'"));

        mockMvc.perform(post("/api/v1/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Ya existe una categoría con el nombre 'Bebidas'"));
    }

    @Test
    void actualizar_conDatosValidos_devuelve200() throws Exception {
        CategoriaRequest request = new CategoriaRequest("Bebidas", "Gaseosas, jugos, agua y rehidratantes");
        when(categoriaService.actualizar(eq(1L), any(CategoriaRequest.class)))
                .thenReturn(new CategoriaResponse(1L, "Bebidas", "Gaseosas, jugos, agua y rehidratantes"));

        mockMvc.perform(put("/api/v1/categorias/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descripcion").value("Gaseosas, jugos, agua y rehidratantes"));
    }

    @Test
    void eliminar_sinProductos_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/v1/categorias/4").with(admin()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(categoriaService).eliminar(4L);
    }

    @Test
    void eliminar_conProductosAsociados_devuelve409() throws Exception {
        doThrow(new ConflictException(
                "No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"))
                .when(categoriaService).eliminar(1L);

        mockMvc.perform(delete("/api/v1/categorias/1").with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"));
    }

    @Test
    void eliminar_comoVendedor_devuelve403() throws Exception {
        mockMvc.perform(delete("/api/v1/categorias/1").with(vendedor()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("El usuario 'vendedor' no tiene permiso para esta operación"));

        verifyNoInteractions(categoriaService);
    }
}
