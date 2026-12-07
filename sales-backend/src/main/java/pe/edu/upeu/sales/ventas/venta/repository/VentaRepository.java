package pe.edu.upeu.sales.ventas.venta.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResumen;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Con @EntityGraph los detalles llegan en el mismo SELECT (JOIN): sin N+1 al mapear a VentaResponse.
 *
 * Filtros opcionales (semana 5): "(:param IS NULL OR condición)" hace que un parámetro null no filtre.
 * El rango es medio abierto: fecha >= desde AND fecha < hasta (hasta = día siguiente a las 00:00),
 * así una venta de las 23:59:59 del último día también entra.
 */
public interface VentaRepository extends JpaRepository<Venta, Long> {

    @Override
    @EntityGraph(attributePaths = "detalles")
    List<Venta> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "detalles")
    Optional<Venta> findById(Long id);

    @EntityGraph(attributePaths = "detalles")
    @Query("""
            SELECT v FROM Venta v
            WHERE (:estado IS NULL OR v.estado = :estado)
              AND (:desde IS NULL OR v.fecha >= :desde)
              AND (:hasta IS NULL OR v.fecha < :hasta)
            """)
    List<Venta> buscar(@Param("estado") EstadoVenta estado,
                       @Param("desde") LocalDateTime desde,
                       @Param("hasta") LocalDateTime hasta,
                       Sort sort);

    /** Constructor expression: Oracle hace COUNT y SUM; Hibernate llama a new VentaAgregado(long, BigDecimal). */
    @Query("""
            SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0))
            FROM Venta v
            WHERE v.estado = :estado AND v.fecha >= :desde AND v.fecha < :hasta
            """)
    VentaAgregado agregar(@Param("estado") EstadoVenta estado,
                          @Param("desde") LocalDateTime desde,
                          @Param("hasta") LocalDateTime hasta);

    /** SIZE(v.detalles) cuenta las líneas de cada venta sin cargarlas (subconsulta COUNT en SQL). */
    @Query("""
            SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaResumen(
                v.id, v.fecha, v.estado, v.total, SIZE(v.detalles))
            FROM Venta v
            WHERE v.estado = :estado AND v.fecha >= :desde AND v.fecha < :hasta
            ORDER BY v.fecha DESC
            """)
    List<VentaResumen> resumir(@Param("estado") EstadoVenta estado,
                               @Param("desde") LocalDateTime desde,
                               @Param("hasta") LocalDateTime hasta);

    /**
     * Ranking: agrupa las líneas por producto (GROUP BY) y ordena por unidades vendidas.
     * El Pageable solo limita cuántas filas devolver (PageRequest.of(0, limite) = "los N primeros").
     */
    @Query("""
            SELECT new pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido(
                d.productoId, d.nombreProducto, SUM(d.cantidad), SUM(d.subtotal))
            FROM DetalleVenta d
            WHERE d.venta.estado = :estado
              AND (:desde IS NULL OR d.venta.fecha >= :desde)
              AND (:hasta IS NULL OR d.venta.fecha < :hasta)
            GROUP BY d.productoId, d.nombreProducto
            ORDER BY SUM(d.cantidad) DESC, SUM(d.subtotal) DESC
            """)
    List<ProductoVendido> topProductos(@Param("estado") EstadoVenta estado,
                                       @Param("desde") LocalDateTime desde,
                                       @Param("hasta") LocalDateTime hasta,
                                       Pageable limite);
}
