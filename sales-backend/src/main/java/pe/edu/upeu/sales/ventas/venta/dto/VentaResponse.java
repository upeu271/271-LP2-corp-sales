package pe.edu.upeu.sales.ventas.venta.dto;

import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** vendedor: username de quien registró la venta (semana 10). */
public record VentaResponse(Long id, LocalDateTime fecha, EstadoVenta estado, BigDecimal total, String vendedor,
                            List<DetalleVentaResponse> detalles) {
}
