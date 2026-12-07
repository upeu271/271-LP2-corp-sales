package pe.edu.upeu.sales.catalogo.producto.controller;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import pe.edu.upeu.sales.catalogo.producto.dto.PaginaResponse;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.entity.Producto;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.admin;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/**
 * Prueba solo la capa web: el service se reemplaza por un mock, así que no hace falta Oracle.
 * @WebMvcTest también carga los @RestControllerAdvice, por eso se verifican los cuerpos de error.
 */
@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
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
    private final CategoriaResumen limpieza = new CategoriaResumen(3L, "Limpieza");

    private final ProductoResponse agua =
            new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.50"), 120, bebidas);

    private PaginaResponse<ProductoResponse> paginaCon(ProductoResponse... productos) {
        return new PaginaResponse<>(List.of(productos), 0, 10, productos.length, 1, true, true);
    }

    @Test
    void listar_sinParametros_devuelvePaginaConValoresPorDefecto() throws Exception {
        when(productoService.buscar(any(), any(), any())).thenReturn(paginaCon(agua));

        mockMvc.perform(get("/api/v1/productos").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].nombre").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$.content[0].precio").value(1.50))
                .andExpect(jsonPath("$.content[0].categoria.nombre").value("Bebidas"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.last").value(true));

        // @PageableDefault(size = 10, sort = "id")
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(productoService).buscar(isNull(), isNull(), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isZero();
        assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
        assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by("id"));
    }

    @Test
    void listar_conPageSizeYSort_armaElPageable() throws Exception {
        when(productoService.buscar(any(), any(), any())).thenReturn(paginaCon(agua));

        mockMvc.perform(get("/api/v1/productos")
                        .param("page", "1").param("size", "5").param("sort", "precio,desc").with(vendedor()))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(productoService).buscar(isNull(), isNull(), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageable.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "precio"));
    }

    @Test
    void listar_conSizeEnorme_seRecortaAlMaximo() throws Exception {
        when(productoService.buscar(any(), any(), any())).thenReturn(paginaCon(agua));

        mockMvc.perform(get("/api/v1/productos").param("size", "100000").with(vendedor()))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        verify(productoService).buscar(isNull(), isNull(), pageable.capture());
        assertThat(pageable.getValue().getPageSize()).isEqualTo(50);   // spring.data.web.pageable.max-page-size
    }

    @Test
    void listar_conQYCategoriaId_pasaLosFiltrosAlService() throws Exception {
        when(productoService.buscar(eq("agua"), eq(1L), any())).thenReturn(paginaCon(agua));

        mockMvc.perform(get("/api/v1/productos").param("q", "agua").param("categoriaId", "1").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].categoria.nombre").value("Bebidas"));
    }

    @Test
    void listar_conCategoriaInexistente_devuelve404() throws Exception {
        when(productoService.buscar(any(), eq(99L), any()))
                .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

        mockMvc.perform(get("/api/v1/productos").param("categoriaId", "99").with(vendedor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"));
    }

    @Test
    void listar_conSortPorCampoInexistente_devuelve400() throws Exception {
        when(productoService.buscar(any(), any(), any())).thenThrow(
                new PropertyReferenceException("precioo", TypeInformation.of(Producto.class), List.of()));

        mockMvc.perform(get("/api/v1/productos").param("sort", "precioo,desc").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("No se puede ordenar ni filtrar por 'precioo'"));
    }

    @Test
    void stockBajo_sinUmbral_usaElUmbralConfigurado() throws Exception {
        ProductoResponse detergente =
                new ProductoResponse(5L, "Detergente 2 kg", new BigDecimal("18.90"), 3, limpieza);
        when(productoService.listarStockBajo(10)).thenReturn(List.of(detergente));

        mockMvc.perform(get("/api/v1/productos/stock-bajo").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Detergente 2 kg"))
                .andExpect(jsonPath("$[0].stock").value(3));

        verify(productoService).listarStockBajo(10);   // sales.inventario.umbral-stock-bajo
    }

    @Test
    void stockBajo_conUmbral_usaElDeLaPeticion() throws Exception {
        when(productoService.listarStockBajo(40)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/productos/stock-bajo").param("umbral", "40").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(productoService).listarStockBajo(40);
    }

    @Test
    void stockBajo_conUmbralNegativo_devuelve400() throws Exception {
        mockMvc.perform(get("/api/v1/productos/stock-bajo").param("umbral", "-1").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error de validación en los parámetros"))
                .andExpect(jsonPath("$.errores.umbral").value("El umbral no puede ser negativo"));

        verifyNoInteractions(productoService);
    }

    @Test
    void stockBajo_conUmbralNoNumerico_devuelve400() throws Exception {
        mockMvc.perform(get("/api/v1/productos/stock-bajo").param("umbral", "diez").with(vendedor()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'umbral' tiene un valor inválido: diez"));
    }

    @Test
    void obtener_conIdExistente_devuelve200() throws Exception {
        when(productoService.obtener(1L)).thenReturn(agua);

        mockMvc.perform(get("/api/v1/productos/1").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Agua mineral 625 ml"))
                .andExpect(jsonPath("$.categoria.nombre").value("Bebidas"));
    }

    @Test
    void obtener_conIdInexistente_devuelve404() throws Exception {
        when(productoService.obtener(999L))
                .thenThrow(new ResourceNotFoundException("Producto no encontrado: 999"));

        mockMvc.perform(get("/api/v1/productos/999").with(vendedor()))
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
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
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
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"));
    }

    @Test
    void crear_conDatosInvalidos_devuelve400ConErroresPorCampo() throws Exception {
        ProductoRequest request = new ProductoRequest("", new BigDecimal("-1"), null, null);

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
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
                        .content("{\"nombre\":\"Yogurt\",\"precio\":\"abc\",\"stock\":1}").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El cuerpo de la petición no es un JSON válido"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    /** spring.jackson.deserialization.accept-float-as-int=false: 2.5 no se trunca a 2. */
    @Test
    void crear_conStockDecimal_devuelve400SinTruncar() throws Exception {
        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Yogurt\",\"precio\":7.5,\"stock\":2.5,\"categoriaId\":4}").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El cuerpo de la petición no es un JSON válido"));

        verifyNoInteractions(productoService);
    }

    @Test
    void actualizar_conDatosValidos_devuelve200() throws Exception {
        ProductoRequest request = new ProductoRequest("Agua mineral 625 ml", new BigDecimal("1.80"), 100, 1L);
        when(productoService.actualizar(eq(1L), any(ProductoRequest.class)))
                .thenReturn(new ProductoResponse(1L, "Agua mineral 625 ml", new BigDecimal("1.80"), 100, bebidas));

        mockMvc.perform(put("/api/v1/productos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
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
                        .content(objectMapper.writeValueAsString(request)).with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void eliminar_conIdExistente_devuelve204SinCuerpo() throws Exception {
        mockMvc.perform(delete("/api/v1/productos/1").with(admin()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(productoService).eliminar(1L);
    }

    @Test
    void eliminar_conIdInexistente_devuelve404() throws Exception {
        doThrow(new ResourceNotFoundException("Producto no encontrado: 999"))
                .when(productoService).eliminar(999L);

        mockMvc.perform(delete("/api/v1/productos/999").with(admin()))
                .andExpect(status().isNotFound());
    }

    // ---------- Seguridad (semana 10) ----------

    @Test
    void listar_sinToken_devuelve401ConWwwAuthenticate() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value(
                        "Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>"))
                .andExpect(jsonPath("$.path").value("/api/v1/productos"));

        verifyNoInteractions(productoService);
    }

    @Test
    void crear_comoVendedor_devuelve403SinLlegarAlService() throws Exception {
        ProductoRequest request = new ProductoRequest("Yogurt fresa 1 L", new BigDecimal("7.20"), 30, 4L);

        mockMvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).with(vendedor()))
                .andExpect(status().isForbidden())
                .andExpect(header().string("WWW-Authenticate", containsString("insufficient_scope")))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("El usuario 'vendedor' no tiene permiso para esta operación"));

        verifyNoInteractions(productoService);
    }
}
