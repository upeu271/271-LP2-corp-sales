package pe.edu.upeu.sales.seguridad.usuario.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "USUARIOS")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    /** Nombre de inicio de sesión; es el "sub" (subject) del JWT. */
    @Column(name = "USERNAME", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
    private String email;

    /** Hash BCrypt ("$2a$10$..."), nunca la contraseña en texto plano. */
    @Column(name = "PASSWORD", nullable = false, length = 100)
    private String password;

    @Column(name = "NOMBRE", nullable = false, length = 120)
    private String nombre;

    /** Un usuario desactivado no puede iniciar sesión ni renovar su token. */
    @Column(name = "ACTIVO", nullable = false)
    private boolean activo = true;

    /**
     * Muchos a muchos: la tabla intermedia USUARIOS_ROLES guarda los pares (ID_USUARIO, ID_ROL).
     * Usuario es el dueño de la relación (@JoinTable); Rol no necesita conocer a sus usuarios.
     * Es LAZY (el valor por defecto de @ManyToMany): los repositorios piden los roles con @EntityGraph.
     */
    @ManyToMany
    @JoinTable(name = "USUARIOS_ROLES",
            joinColumns = @JoinColumn(name = "ID_USUARIO"),
            inverseJoinColumns = @JoinColumn(name = "ID_ROL"))
    private Set<Rol> roles = new HashSet<>();
}
