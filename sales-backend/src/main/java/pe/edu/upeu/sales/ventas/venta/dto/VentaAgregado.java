package pe.edu.upeu.sales.ventas.venta.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Proyección: NO es una entidad. La arma Hibernate directamente desde una consulta JPQL con
 * "SELECT new ...VentaAgregado(COUNT(v), SUM(v.total))": Oracle calcula el conteo y la suma,
 * y a Java solo llega una fila con dos números.
 *
 * @param cantidadVentas cuántas ventas hay en el rango
 * @param totalVendido   suma de sus totales
 * @param ticketPromedio totalVendido / cantidadVentas (0 si no hay ventas)
 */
public record VentaAgregado(long cantidadVentas, BigDecimal totalVendido, BigDecimal ticketPromedio) {

    /** Constructor que usa la consulta JPQL (2 columnas); el promedio se calcula aquí. */
    public VentaAgregado(long cantidadVentas, BigDecimal totalVendido) {
        this(cantidadVentas, totalVendido, cantidadVentas == 0
                ? BigDecimal.ZERO
                : totalVendido.divide(BigDecimal.valueOf(cantidadVentas), 2, RoundingMode.HALF_UP));
    }
}
