package pe.edu.upeu.sales.seguridad.usuario.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.sales.seguridad.usuario.entity.Rol;
import pe.edu.upeu.sales.seguridad.usuario.repository.UsuarioRepository;

/**
 * Puente entre NUESTRA tabla de usuarios y Spring Security: el AuthenticationManager la usa en el
 * login para traer al usuario (por username o correo) y comparar la contraseña con el hash BCrypt.
 * Solo se usa al iniciar sesión; en las demás peticiones manda el JWT, no la base de datos.
 */
@Service
@RequiredArgsConstructor
public class UsuarioDetailsService implements UserDetailsService {
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOEmail) {
        var usuario = usuarioRepository.findByUsernameOrEmail(usernameOEmail, usernameOEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + usernameOEmail));

        return User.withUsername(usuario.getUsername())          // siempre el username, aunque entre con el correo
                .password(usuario.getPassword())
                .roles(usuario.getRoles().stream().map(Rol::getNombre).toArray(String[]::new))   // ROLE_*
                .disabled(!usuario.isActivo())
                .build();
    }
}
