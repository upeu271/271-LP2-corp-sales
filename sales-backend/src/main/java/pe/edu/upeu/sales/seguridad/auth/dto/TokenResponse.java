package pe.edu.upeu.sales.seguridad.auth.dto;

/**
 * Respuesta del login y del refresh.
 * expiresIn: segundos de vida del accessToken (el frontend puede renovarlo antes de que venza).
 * tokenType "Bearer": el cliente debe enviarlo como "Authorization: Bearer <accessToken>".
 */
public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken,
                            UsuarioResponse usuario) {
}
