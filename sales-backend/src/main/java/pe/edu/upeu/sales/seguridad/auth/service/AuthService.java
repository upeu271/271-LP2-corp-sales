package pe.edu.upeu.sales.seguridad.auth.service;

import pe.edu.upeu.sales.seguridad.auth.dto.LoginRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RefreshRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RegistroRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.TokenResponse;
import pe.edu.upeu.sales.seguridad.auth.dto.UsuarioResponse;

public interface AuthService {
    /**
     * @throws org.springframework.security.authentication.BadCredentialsException usuario o contraseña
     *         incorrectos, o usuario desactivado (401, siempre el mismo mensaje)
     */
    TokenResponse login(LoginRequest request);

    /** @throws org.springframework.security.authentication.BadCredentialsException refreshToken inválido (401) */
    TokenResponse refresh(RefreshRequest request);

    /** El usuario del token, leído de la base de datos. */
    UsuarioResponse obtener(String username);

    /**
     * @throws pe.edu.upeu.sales.exception.ConflictException username o correo ya registrados (409)
     * @throws pe.edu.upeu.sales.exception.SolicitudInvalidaException algún rol no existe (400)
     */
    UsuarioResponse registrar(RegistroRequest request);
}
