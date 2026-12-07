package pe.edu.upeu.sales.seguridad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * AuthenticationManager para el LOGIN (usuario + contraseña): DaoAuthenticationProvider busca al usuario
 * con UsuarioDetailsService y compara la contraseña con el hash usando BCrypt.
 * Está separado de SecurityConfig para que las pruebas @WebMvcTest puedan importar las reglas de
 * acceso sin necesitar la base de datos.
 */
@Configuration
public class AutenticacionConfig {

    @Bean
    public AuthenticationManager authenticationManager(UserDetailsService usuarioDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarioDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
