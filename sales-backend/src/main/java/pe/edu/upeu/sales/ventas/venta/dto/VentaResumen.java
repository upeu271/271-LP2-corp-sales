package pe.edu.upeu.sales.ventas.venta.dto;

import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Una fila del reporte: la cabecera de la venta y cuántas líneas tiene, sin traer los detalles completos.
 * También es una proyección JPQL ("SELECT new ...VentaResumen(v.id, ..., SIZE(v.detalles))").
 */
public record VentaResumen(Long id, LocalDateTime fecha, EstadoVenta estado, BigDecimal total,
                           int cantidadDetalles) {
}
