package pe.edu.upeu.sales.ventas.venta.dto;

import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(Long id, LocalDateTime fecha, EstadoVenta estado, BigDecimal total,
                            List<DetalleVentaResponse> detalles) {
}
