package pe.edu.upeu.sales.seguridad.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sales.seguridad.auth.dto.LoginRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RefreshRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RegistroRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.TokenResponse;
import pe.edu.upeu.sales.seguridad.auth.dto.UsuarioResponse;
import pe.edu.upeu.sales.seguridad.auth.service.AuthService;

@Tag(name = "Autenticación", description = "Inicio de sesión con JWT, renovación del token y usuarios")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @Operation(summary = "Inicia sesión con usuario (o correo) y contraseña; devuelve el accessToken y el refreshToken")
    @SecurityRequirements   // público: sin candado en Swagger
    @ApiResponse(responseCode = "200", description = "Credenciales correctas")
    @ApiResponse(responseCode = "400", description = "Falta el usuario o la contraseña")
    @ApiResponse(responseCode = "401", description = "Usuario o contraseña incorrectos")
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Entrega un accessToken nuevo a cambio de un refreshToken vigente")
    @SecurityRequirements
    @ApiResponse(responseCode = "200", description = "Tokens renovados")
    @ApiResponse(responseCode = "401", description = "refreshToken inválido, vencido o usuario desactivado")
    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request);
    }

    /** authentication.getName() es el claim "sub" del token (el username). */
    @Operation(summary = "Datos del usuario dueño del token")
    @ApiResponse(responseCode = "200", description = "Usuario autenticado")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        return authService.obtener(authentication.getName());
    }

    @Operation(summary = "Registra un usuario con sus roles (solo ADMIN)")
    @ApiResponse(responseCode = "201", description = "Usuario registrado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o rol desconocido")
    @ApiResponse(responseCode = "403", description = "El usuario del token no es ADMIN")
    @ApiResponse(responseCode = "409", description = "El username o el correo ya existen")
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }
}
