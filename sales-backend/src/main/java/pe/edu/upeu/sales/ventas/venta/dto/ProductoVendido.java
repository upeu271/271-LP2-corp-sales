package pe.edu.upeu.sales.ventas.venta.dto;

import java.math.BigDecimal;

/**
 * Fila del ranking de productos más vendidos: resultado de un GROUP BY sobre DETALLE_VENTAS.
 * SUM sobre un Integer devuelve Long en JPQL; SUM sobre un BigDecimal devuelve BigDecimal.
 */
public record ProductoVendido(Long productoId, String nombreProducto, Long cantidadVendida,
                              BigDecimal totalVendido) {
}
