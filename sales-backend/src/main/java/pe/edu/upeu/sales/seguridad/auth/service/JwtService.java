package pe.edu.upeu.sales.seguridad.auth.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Service;
import pe.edu.upeu.sales.seguridad.config.JwtProperties;
import pe.edu.upeu.sales.seguridad.usuario.entity.Rol;
import pe.edu.upeu.sales.seguridad.usuario.entity.Usuario;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static pe.edu.upeu.sales.seguridad.config.JwtKeyConfig.CLAIM_TIPO;
import static pe.edu.upeu.sales.seguridad.config.JwtKeyConfig.TIPO_ACCESS;
import static pe.edu.upeu.sales.seguridad.config.JwtKeyConfig.TIPO_REFRESH;

/**
 * Emite los JWT firmados con la clave privada (RS256).
 *
 * accessToken (15 min): lo que se envía en cada petición. Lleva los roles para que el backend no
 *   tenga que ir a la base de datos en cada request.
 * refreshToken (8 h): solo sirve para pedir un accessToken nuevo en /auth/refresh. NO lleva roles:
 *   al renovar se vuelven a leer de la base de datos (si al usuario le quitaron un rol o lo
 *   desactivaron, se nota en la siguiente renovación).
 */
@Service
public class JwtService {
    private final JwtEncoder jwtEncoder;
    private final RSAKey rsaKey;
    private final JwtProperties props;
    private final NimbusJwtDecoder refreshDecoder;

    public JwtService(JwtEncoder jwtEncoder, RSAKey rsaKey, JwtProperties props) throws JOSEException {
        this.jwtEncoder = jwtEncoder;
        this.rsaKey = rsaKey;
        this.props = props;
        // Decoder propio para refreshTokens: misma firma y emisor, pero exige tipo=refresh.
        this.refreshDecoder = NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
        this.refreshDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(props.issuer()),
                new JwtClaimValidator<String>(CLAIM_TIPO, TIPO_REFRESH::equals)));
    }

    public String generarAccessToken(Usuario usuario) {
        List<String> roles = usuario.getRoles().stream().map(Rol::getNombre).sorted().toList();
        JwtClaimsSet claims = base(usuario, Duration.ofMinutes(props.expiracionMinutos()), TIPO_ACCESS)
                .claim("email", usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("realm_access", Map.of("roles", roles))
                .build();
        return firmar(claims);
    }

    public String generarRefreshToken(Usuario usuario) {
        JwtClaimsSet claims = base(usuario, Duration.ofMinutes(props.refreshExpiracionMinutos()), TIPO_REFRESH)
                .id(UUID.randomUUID().toString())   // "jti": identificador único del refreshToken
                .build();
        return firmar(claims);
    }

    /**
     * Verifica firma, emisor, vencimiento y tipo=refresh.
     * @throws JwtException si el refreshToken no es válido (alterado, vencido, o es un accessToken)
     */
    public Jwt validarRefreshToken(String refreshToken) {
        return refreshDecoder.decode(refreshToken);
    }

    /** Segundos de vida del accessToken (campo expiresIn de la respuesta). */
    public long getExpiracionSegundos() {
        return Duration.ofMinutes(props.expiracionMinutos()).toSeconds();
    }

    private JwtClaimsSet.Builder base(Usuario usuario, Duration vida, String tipo) {
        Instant ahora = Instant.now();
        return JwtClaimsSet.builder()
                .issuer(props.issuer())              // iss
                .subject(usuario.getUsername())      // sub: Authentication.getName() en los controllers
                .issuedAt(ahora)                     // iat
                .expiresAt(ahora.plus(vida))         // exp
                .claim(CLAIM_TIPO, tipo);
    }

    private String firmar(JwtClaimsSet claims) {
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(rsaKey.getKeyID()).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
