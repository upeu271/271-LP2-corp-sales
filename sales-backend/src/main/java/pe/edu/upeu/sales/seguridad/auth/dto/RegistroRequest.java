package pe.edu.upeu.sales.seguridad.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** Alta de usuarios (solo ADMIN). roles: uno o más de ADMIN, SUPERVISOR, VENDEDOR. */
public record RegistroRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "[a-z0-9._-]{3,50}",
                message = "El usuario debe tener de 3 a 50 caracteres: minúsculas, números, punto, guion o guion bajo")
        String username,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo no debe superar los 150 caracteres")
        String email,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar los 120 caracteres")
        String nombre,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String password,

        @NotEmpty(message = "Indica al menos un rol")
        Set<String> roles) {
}
