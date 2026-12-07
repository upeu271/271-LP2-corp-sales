package pe.edu.upeu.sales.catalogo.producto.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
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

    /** Método derivado: ... WHERE ID_CATEGORIA = ?. También con la categoría cargada en el mismo SELECT. */
    @EntityGraph(attributePaths = "categoria")
    List<Producto> findByCategoriaId(Long categoriaId, Sort sort);

    /** Método derivado: SELECT COUNT(...) WHERE ID_CATEGORIA = ?. Lo usa CategoriaService antes de eliminar. */
    long countByCategoriaId(Long categoriaId);
}
