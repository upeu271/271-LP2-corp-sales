package pe.edu.upeu.sales.catalogo.categoria.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.cache.interceptor.SimpleKey;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaRequest;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import pe.edu.upeu.sales.catalogo.categoria.entity.Categoria;
import pe.edu.upeu.sales.catalogo.categoria.mapper.CategoriaMapperImpl;
import pe.edu.upeu.sales.catalogo.categoria.repository.CategoriaRepository;
import pe.edu.upeu.sales.catalogo.producto.repository.ProductoRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Semana 13: demuestra que @Cacheable evita la segunda consulta y que @CacheEvict la vuelve a provocar.
 *
 * No necesita Redis ni Oracle: un contexto Spring mínimo con @EnableCaching y un CacheManager en memoria
 * (lo que importa es el PROXY de caché que Spring pone alrededor del service, no dónde se guarda).
 * Los repositorios son mocks, así se cuenta exactamente cuántas veces se "consultó la base".
 */
@SpringJUnitConfig(CategoriaCacheTest.Config.class)
class CategoriaCacheTest {

    @Configuration
    @EnableCaching
    static class Config {
        @Bean CategoriaRepository categoriaRepository() { return mock(CategoriaRepository.class); }
        @Bean ProductoRepository productoRepository() { return mock(ProductoRepository.class); }
        @Bean CacheManager cacheManager() { return new ConcurrentMapCacheManager("categorias", "categoria"); }

        @Bean
        CategoriaService categoriaService(CategoriaRepository categorias, ProductoRepository productos) {
            return new CategoriaServiceImpl(categorias, productos, new CategoriaMapperImpl());
        }
    }

    @Autowired private CategoriaService service;          // es el proxy con la caché
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private CacheManager cacheManager;

    private final Categoria bebidas = categoria(1L, "Bebidas", "Gaseosas, jugos y agua");

    private static Categoria categoria(Long id, String nombre, String descripcion) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setDescripcion(descripcion);
        return c;
    }

    @BeforeEach
    void preparar() {
        cacheManager.getCacheNames().forEach(nombre -> cacheManager.getCache(nombre).clear());
        reset(categoriaRepository);
        when(categoriaRepository.findAll(any(Sort.class))).thenReturn(List.of(bebidas));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(bebidas));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void listar_laSegundaLlamadaNoConsultaElRepositorio() {
        List<CategoriaResponse> primera = service.listar();    // fallo (miss): va a la base
        List<CategoriaResponse> segunda = service.listar();    // acierto (hit): sale de la caché

        verify(categoriaRepository, times(1)).findAll(any(Sort.class));
        assertThat(segunda).isEqualTo(primera).extracting(CategoriaResponse::nombre).containsExactly("Bebidas");
    }

    @Test
    void obtener_cacheaPorId() {
        service.obtener(1L);
        service.obtener(1L);

        verify(categoriaRepository, times(1)).findById(1L);
        assertThat(cacheManager.getCache("categoria").get(1L)).isNotNull();
    }

    @Test
    void crear_vaciaLaListaYLaSiguienteLecturaVuelveALaBase() {
        service.listar();
        service.crear(new CategoriaRequest("Lácteos", "Leche y yogurt"));
        service.listar();

        verify(categoriaRepository, times(2)).findAll(any(Sort.class));
    }

    @Test
    void actualizar_quitaLaCategoriaDeLaCacheYTambienLaLista() {
        service.listar();
        service.obtener(1L);
        clearInvocations(categoriaRepository);

        service.actualizar(1L, new CategoriaRequest("Bebidas y jugos", null));

        assertThat(cacheManager.getCache("categorias").get(SimpleKey.EMPTY)).isNull();
        assertThat(cacheManager.getCache("categoria").get(1L)).isNull();
        service.obtener(1L);
        verify(categoriaRepository, times(2)).findById(1L);   // 1 de actualizar + 1 de obtener (cache vacía)
    }
}
