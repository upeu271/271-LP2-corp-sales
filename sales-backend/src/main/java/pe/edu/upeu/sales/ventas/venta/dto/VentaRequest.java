package pe.edu.upeu.sales.ventas.venta.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @NotEmpty: una venta sin líneas no tiene sentido.
 * @Valid: propaga la validación a cada DetalleVentaRequest (sin él, cantidad = 0 pasaría).
 */
public record VentaRequest(
        @NotEmpty(message = "La venta debe tener al menos un detalle")
        @Valid
        List<DetalleVentaRequest> detalles) {
}
