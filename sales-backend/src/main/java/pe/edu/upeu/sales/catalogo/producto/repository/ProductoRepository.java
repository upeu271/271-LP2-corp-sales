package pe.edu.upeu.sales.catalogo.producto.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upeu.sales.catalogo.producto.entity.Producto;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Se redefine findAll(Sort) solo para agregarle @EntityGraph: Hibernate trae productos y categorías
     * en UN solo SELECT con JOIN, en vez de 1 consulta de productos + 1 por cada categoría (N+1).
     */
    @Override
    @EntityGraph(attributePaths = "categoria")
    List<Producto> findAll(Sort sort);

    /**
     * Versión paginada (semana 5). Con Pageable, Spring Data ejecuta DOS consultas: la página
     * (ORDER BY ... OFFSET ? ROWS FETCH FIRST ? ROWS ONLY) y un SELECT COUNT(...) para totalElements.
     */
    @Override
    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findAll(Pageable pageable);

    /** Método derivado: ... WHERE ID_CATEGORIA = ?. También con la categoría cargada en el mismo SELECT. */
    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByCategoriaId(Long categoriaId, Sort sort);

    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByCategoriaId(Long categoriaId, Pageable pageable);

    /** Búsqueda por nombre: ... WHERE UPPER(NOMBRE) LIKE UPPER('%' || ? || '%'). */
    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

    @EntityGraph(attributePaths = "categoria")
    Page<Producto> findByCategoriaIdAndNombreContainingIgnoreCase(Long categoriaId, String nombre,
                                                                  Pageable pageable);

    /** Método derivado: SELECT COUNT(...) WHERE ID_CATEGORIA = ?. Lo usa CategoriaService antes de eliminar. */
    long countByCategoriaId(Long categoriaId);

    /**
     * Consulta JPQL escrita a mano: se habla de ENTIDADES y atributos (Producto, p.stock), no de tablas.
     * JOIN FETCH cumple el papel del @EntityGraph: trae la categoría en el mismo SELECT.
     */
    @Query("""
            SELECT p FROM Producto p JOIN FETCH p.categoria
            WHERE p.stock <= :umbral
            ORDER BY p.stock ASC, p.nombre ASC
            """)
    List<Producto> buscarStockBajo(@Param("umbral") int umbral);
}
