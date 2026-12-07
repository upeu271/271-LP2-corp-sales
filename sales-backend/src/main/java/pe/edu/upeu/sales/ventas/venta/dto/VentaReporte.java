package pe.edu.upeu.sales.ventas.venta.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Respuesta de GET /api/v1/ventas/reporte: el rango pedido, los agregados (calculados por Oracle)
 * y el resumen de cada venta incluida. Solo cuenta ventas REGISTRADAS: una venta anulada no es ingreso.
 */
public record VentaReporte(LocalDate desde, LocalDate hasta, VentaAgregado agregado, List<VentaResumen> ventas) {
}
