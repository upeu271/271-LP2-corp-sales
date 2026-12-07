package pe.edu.upeu.sales.seguridad.auth.service;

import com.nimbusds.jose.jwk.RSAKey;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import pe.edu.upeu.sales.seguridad.config.JwtKeyConfig;
import pe.edu.upeu.sales.seguridad.config.JwtProperties;
import pe.edu.upeu.sales.seguridad.usuario.entity.Rol;
import pe.edu.upeu.sales.seguridad.usuario.entity.Usuario;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba unitaria (sin Spring ni Oracle): se arman las mismas piezas que JwtKeyConfig con un par RSA
 * generado en memoria, se emiten tokens y se verifican con el decoder que usa la API.
 */
class JwtServiceTest {

    private final JwtProperties props = new JwtProperties("sales-backend", 15, 480, null, null);
    private JwtEncoder encoder;
    private JwtDecoder decoderDeLaApi;
    private JwtService jwtService;
    private RSAKey rsaKey;

    private final Usuario supervisor = usuario("supervisor", "SUPERVISOR", "VENDEDOR");

    @BeforeEach
    void setUp() throws Exception {
        JwtKeyConfig config = new JwtKeyConfig();
        rsaKey = config.rsaKey(props);                       // sin PEM: par generado en memoria
        encoder = config.jwtEncoder(rsaKey);
        decoderDeLaApi = config.jwtDecoder(rsaKey, props);
        jwtService = new JwtService(encoder, rsaKey, props);
    }

    @Test
    void accessToken_llevaIssuerSubjectRolesYVence15MinutosDespues() {
        String token = jwtService.generarAccessToken(supervisor);

        Jwt jwt = decoderDeLaApi.decode(token);   // firma + exp + issuer + tipo=access
        assertThat(jwt.getHeaders()).containsEntry("alg", "RS256").containsEntry("kid", rsaKey.getKeyID());
        // getIssuer() devuelve URL y "sales-backend" no es una URL: se lee el claim como texto.
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("sales-backend");
        assertThat(jwt.getSubject()).isEqualTo("supervisor");
        assertThat(jwt.getClaimAsString("email")).isEqualTo("supervisor@minimarket.pe");
        assertThat(jwt.getClaimAsString("tipo")).isEqualTo("access");
        Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
        assertThat(realmAccess.get("roles")).isEqualTo(List.of("SUPERVISOR", "VENDEDOR"));   // ordenados
        assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plusSeconds(15 * 60));
        assertThat(jwtService.getExpiracionSegundos()).isEqualTo(900);
    }

    @Test
    void refreshToken_noSirveParaLaApi_yElAccessTokenNoSirveParaRenovar() {
        String refresh = jwtService.generarRefreshToken(supervisor);
        String access = jwtService.generarAccessToken(supervisor);

        Jwt jwt = jwtService.validarRefreshToken(refresh);
        assertThat(jwt.getSubject()).isEqualTo("supervisor");
        assertThat(jwt.getClaims()).doesNotContainKey("realm_access");   // los roles se releen al renovar
        assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plusSeconds(480 * 60));

        assertThatThrownBy(() -> decoderDeLaApi.decode(refresh))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("tipo");
        assertThatThrownBy(() -> jwtService.validarRefreshToken(access))
                .isInstanceOf(JwtValidationException.class);
    }

    @Test
    void tokenVencido_esRechazado() {
        Instant hace1Hora = Instant.now().minusSeconds(3600);
        String vencido = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(),
                JwtClaimsSet.builder().issuer("sales-backend").subject("vendedor").claim("tipo", "access")
                        .issuedAt(hace1Hora).expiresAt(hace1Hora.plusSeconds(900)).build())).getTokenValue();

        assertThatThrownBy(() -> decoderDeLaApi.decode(vencido))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("Jwt expired at");
    }

    @Test
    void tokenConPayloadAlterado_fallaLaFirma() {
        String token = jwtService.generarAccessToken(usuario("vendedor", "VENDEDOR"));
        String[] partes = token.split("\\.");
        // El atacante cambia el payload (p. ej. para darse el rol ADMIN) pero no puede volver a firmarlo.
        String payloadFalso = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                ("{\"iss\":\"sales-backend\",\"sub\":\"vendedor\",\"tipo\":\"access\","
                        + "\"realm_access\":{\"roles\":[\"ADMIN\"]},\"exp\":4102444800}").getBytes());
        String manipulado = partes[0] + "." + payloadFalso + "." + partes[2];

        assertThatThrownBy(() -> decoderDeLaApi.decode(manipulado))
                .isInstanceOf(BadJwtException.class)
                .hasMessageContaining("Invalid signature");
    }

    @Test
    void tokenDeOtroEmisor_esRechazado() {
        String ajeno = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(SignatureAlgorithm.RS256).build(),
                JwtClaimsSet.builder().issuer("otro-sistema").subject("vendedor").claim("tipo", "access")
                        .expiresAt(Instant.now().plusSeconds(600)).build())).getTokenValue();

        assertThatThrownBy(() -> decoderDeLaApi.decode(ajeno))
                .isInstanceOf(JwtValidationException.class)
                .hasMessageContaining("iss");
    }

    private static Usuario usuario(String username, String... roles) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setEmail(username + "@minimarket.pe");
        u.setNombre(username);
        u.setRoles(Set.of(roles).stream().map(nombre -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            return rol;
        }).collect(java.util.stream.Collectors.toSet()));
        return u;
    }
}
