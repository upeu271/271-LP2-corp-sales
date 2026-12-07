package pe.edu.upeu.sales.ventas.venta.repository;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;
import java.util.List;
import java.util.Optional;

/** Con @EntityGraph los detalles llegan en el mismo SELECT (JOIN): sin N+1 al mapear a VentaResponse. */
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @Override
    @EntityGraph(attributePaths = "detalles")
    List<Venta> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "detalles")
    Optional<Venta> findById(Long id);
}
