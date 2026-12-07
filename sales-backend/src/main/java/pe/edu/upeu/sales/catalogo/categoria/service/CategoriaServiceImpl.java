package pe.edu.upeu.sales.catalogo.categoria.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaRequest;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import pe.edu.upeu.sales.catalogo.categoria.entity.Categoria;
import pe.edu.upeu.sales.catalogo.categoria.mapper.CategoriaMapper;
import pe.edu.upeu.sales.catalogo.categoria.repository.CategoriaRepository;
import pe.edu.upeu.sales.catalogo.producto.repository.ProductoRepository;
import pe.edu.upeu.sales.exception.ConflictException;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import java.util.List;

/**
 * Semana 13: las categorías se leen en cada pantalla (filtros, formulario de producto) y casi nunca
 * cambian, así que se guardan en Redis. Regla: TODA escritura invalida lo que pudo quedar viejo.
 * <ul>
 *   <li>listar  -> caché "categorias" (una sola entrada: la lista completa)</li>
 *   <li>obtener -> caché "categoria", una entrada por id</li>
 *   <li>crear/actualizar/eliminar -> vacían "categorias" y quitan "categoria::{id}"</li>
 * </ul>
 * El TTL y el serializador (JSON) de estas cachés están en CategoriaCacheConfig.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
    static final String CACHE_LISTA = "categorias";
    static final String CACHE_POR_ID = "categoria";

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final CategoriaMapper categoriaMapper;

    @Override
    @Cacheable(CACHE_LISTA)
    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        // Si ves este mensaje, NO hubo acierto en la caché: la lista sale de Oracle.
        log.info("Listando categorías - consulta real a la base");
        return categoriaRepository.findAll(Sort.by("id")).stream().map(categoriaMapper::toResponse).toList();
    }

    @Override
    @Cacheable(CACHE_POR_ID)   // clave = id; un 404 lanza excepción y no se guarda nada
    @Transactional(readOnly = true)
    public CategoriaResponse obtener(Long id) {
        log.info("Obteniendo categoría id={} - consulta real a la base", id);
        return categoriaMapper.toResponse(buscarOFallar(id));
    }

    @Override
    @CacheEvict(value = CACHE_LISTA, allEntries = true)
    @Transactional
    public CategoriaResponse crear(CategoriaRequest request) {
        if (categoriaRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new ConflictException("Ya existe una categoría con el nombre '" + request.nombre() + "'");
        }
        Categoria categoria = categoriaRepository.save(categoriaMapper.toEntity(request));
        log.info("Categoría creada id={} nombre={}", categoria.getId(), categoria.getNombre());
        return categoriaMapper.toResponse(categoria);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = CACHE_LISTA, allEntries = true),
            @CacheEvict(value = CACHE_POR_ID, key = "#id")})
    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
        Categoria categoria = buscarOFallar(id);
        if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre(), id)) {
            throw new ConflictException("Ya existe una categoría con el nombre '" + request.nombre() + "'");
        }
        categoriaMapper.actualizar(request, categoria);
        return categoriaMapper.toResponse(categoriaRepository.save(categoria));
    }

    /**
     * Regla de negocio explícita: no se elimina una categoría que todavía agrupa productos.
     * La FK FK_PRODUCTOS_CATEGORIA también lo impediría, pero preguntar antes permite
     * responder 409 con un mensaje que el usuario entiende (en vez de un ORA-02292).
     */
    @Override
    @Caching(evict = {
            @CacheEvict(value = CACHE_LISTA, allEntries = true),
            @CacheEvict(value = CACHE_POR_ID, key = "#id")})
    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarOFallar(id);
        long productos = productoRepository.countByCategoriaId(id);
        if (productos > 0) {
            throw new ConflictException("No se puede eliminar la categoría '" + categoria.getNombre()
                    + "' porque tiene " + productos + " producto(s) asociado(s)");
        }
        categoriaRepository.delete(categoria);
        log.info("Categoría eliminada id={}", id);
    }

    private Categoria buscarOFallar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
    }
}
