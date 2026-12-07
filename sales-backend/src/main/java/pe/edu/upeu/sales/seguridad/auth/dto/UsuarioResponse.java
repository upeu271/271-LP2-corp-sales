package pe.edu.upeu.sales.seguridad.auth.dto;

import java.util.List;

/** Datos públicos del usuario (nunca el hash de la contraseña). */
public record UsuarioResponse(Long id, String username, String email, String nombre, boolean activo,
                              List<String> roles) {
}
