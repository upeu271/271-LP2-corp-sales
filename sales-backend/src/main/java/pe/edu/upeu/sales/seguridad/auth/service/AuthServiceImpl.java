package pe.edu.upeu.sales.seguridad.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sales.exception.ConflictException;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.exception.SolicitudInvalidaException;
import pe.edu.upeu.sales.seguridad.auth.dto.LoginRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RefreshRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RegistroRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.TokenResponse;
import pe.edu.upeu.sales.seguridad.auth.dto.UsuarioResponse;
import pe.edu.upeu.sales.seguridad.usuario.entity.Rol;
import pe.edu.upeu.sales.seguridad.usuario.entity.Usuario;
import pe.edu.upeu.sales.seguridad.usuario.repository.RolRepository;
import pe.edu.upeu.sales.seguridad.usuario.repository.UsuarioRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    /** Un solo mensaje para usuario inexistente, contraseña mala o usuario desactivado: no se da pistas. */
    static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos";

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        Authentication autenticado;
        try {
            // DaoAuthenticationProvider: busca al usuario y compara la contraseña con el hash BCrypt
            autenticado = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        } catch (AuthenticationException ex) {
            log.warn("Login fallido usuario={} causa={}", request.username(), ex.getClass().getSimpleName());
            throw new BadCredentialsException(CREDENCIALES_INVALIDAS, ex);
        }
        Usuario usuario = usuarioRepository.findByUsername(autenticado.getName()).orElseThrow();
        log.info("Login correcto usuario={}", usuario.getUsername());
        return emitirTokens(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public TokenResponse refresh(RefreshRequest request) {
        Jwt refresh;
        try {
            refresh = jwtService.validarRefreshToken(request.refreshToken());
        } catch (JwtException ex) {
            throw new BadCredentialsException("refreshToken inválido o vencido: " + ex.getMessage(), ex);
        }
        Usuario usuario = usuarioRepository.findByUsername(refresh.getSubject())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new BadCredentialsException("El usuario ya no existe o está desactivado"));
        return emitirTokens(usuario);   // roles leídos de nuevo de la base de datos
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(String username) {
        return usuarioRepository.findByUsername(username)
                .map(AuthServiceImpl::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + username));
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        if (usuarioRepository.existsByUsernameIgnoreCase(request.username())) {
            throw new ConflictException("Ya existe el usuario '" + request.username() + "'");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Ya existe un usuario con el correo " + request.email());
        }
        Set<String> pedidos = request.roles().stream().map(String::toUpperCase).collect(Collectors.toSet());
        List<Rol> roles = rolRepository.findByNombreIn(pedidos);
        if (roles.size() != pedidos.size()) {
            Set<String> desconocidos = new TreeSet<>(pedidos);
            roles.forEach(rol -> desconocidos.remove(rol.getNombre()));
            throw new SolicitudInvalidaException("Rol desconocido: " + String.join(", ", desconocidos)
                    + " (valores permitidos: ADMIN, SUPERVISOR, VENDEDOR)");
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        usuario.setEmail(request.email());
        usuario.setNombre(request.nombre());
        usuario.setPassword(passwordEncoder.encode(request.password()));   // nunca en texto plano
        usuario.setRoles(new HashSet<>(roles));
        usuario = usuarioRepository.save(usuario);
        log.info("Usuario registrado username={} roles={}", usuario.getUsername(), pedidos);
        return toResponse(usuario);
    }

    private TokenResponse emitirTokens(Usuario usuario) {
        return new TokenResponse(
                jwtService.generarAccessToken(usuario),
                "Bearer",
                jwtService.getExpiracionSegundos(),
                jwtService.generarRefreshToken(usuario),
                toResponse(usuario));
    }

    private static UsuarioResponse toResponse(Usuario usuario) {
        List<String> roles = usuario.getRoles().stream().map(Rol::getNombre).sorted().toList();
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getEmail(),
                usuario.getNombre(), usuario.isActivo(), roles);
    }
}
