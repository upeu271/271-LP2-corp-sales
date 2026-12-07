package pe.edu.upeu.sales.seguridad.usuario.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.upeu.sales.seguridad.usuario.entity.Usuario;
import java.util.Optional;

/** @EntityGraph("roles"): el usuario llega con sus roles en el mismo SELECT (JOIN). */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByUsername(String username);

    /** Para el login: se acepta el username o el correo. */
    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByUsernameOrEmail(String username, String email);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);
}
