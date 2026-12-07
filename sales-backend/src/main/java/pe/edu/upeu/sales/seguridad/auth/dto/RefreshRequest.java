package pe.edu.upeu.sales.seguridad.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
        @NotBlank(message = "El refreshToken es obligatorio")
        String refreshToken) {
}
