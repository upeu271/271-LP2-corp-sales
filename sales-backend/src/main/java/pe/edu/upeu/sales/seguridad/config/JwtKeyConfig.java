package pe.edu.upeu.sales.seguridad.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

/**
 * Par de claves RSA del JWT (RS256): la clave PRIVADA firma los tokens (solo la tiene este backend) y la
 * PÚBLICA los verifica (cualquiera puede tenerla: se publica en /.well-known/jwks.json).
 *
 * En desarrollo se lee de src/main/resources/keys/dev-*.pem para que los tokens sobrevivan a los
 * reinicios (DevTools reinicia la app en cada cambio). ESA CLAVE ESTÁ EN EL REPOSITORIO: no sirve para
 * producción. En producción se pasa otra clave por fuera (variable de entorno / secreto), p. ej.
 * SALES_JWT_CLAVEPRIVADA=file:/run/secrets/jwt-private.pem.
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtKeyConfig {

    /** Claim propio que distingue el token de acceso del de renovación. */
    public static final String CLAIM_TIPO = "tipo";
    public static final String TIPO_ACCESS = "access";
    public static final String TIPO_REFRESH = "refresh";

    @Bean
    public RSAKey rsaKey(JwtProperties props) throws Exception {
        RSAPublicKey publica;
        RSAPrivateKey privada;
        if (props.clavePrivada() != null && props.clavePublica() != null) {
            privada = leer(props.clavePrivada(), true);
            publica = leer(props.clavePublica(), false);
            log.warn("JWT: claves leídas de {} y {}. Si son las de desarrollo del repositorio, NO las uses en producción.",
                    props.clavePrivada().getDescription(), props.clavePublica().getDescription());
        } else {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(2048);
            KeyPair par = generador.generateKeyPair();
            publica = (RSAPublicKey) par.getPublic();
            privada = (RSAPrivateKey) par.getPrivate();
            log.warn("JWT: no se configuró sales.jwt.clave-privada; se generó un par RSA en memoria. "
                    + "Todos los tokens dejan de servir al reiniciar la aplicación.");
        }
        return new RSAKey.Builder(publica)
                .privateKey(privada)
                .keyIDFromThumbprint()   // "kid" estable: el mismo par siempre da el mismo id
                .build();
    }

    /** Firma (login y refresh). */
    @Bean
    public JwtEncoder jwtEncoder(RSAKey rsaKey) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    /**
     * Verifica el token de CADA petición protegida (lo usa el resource server). Además de la firma y
     * de exp/nbf (con 60 s de tolerancia), exige nuestro issuer y que sea un token de ACCESO: un
     * refreshToken robado no sirve para llamar a la API.
     */
    @Bean
    public JwtDecoder jwtDecoder(RSAKey rsaKey, JwtProperties props) throws Exception {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(props.issuer()),
                new JwtClaimValidator<String>(CLAIM_TIPO, TIPO_ACCESS::equals)));
        return decoder;
    }

    private static <T> T leer(Resource recurso, boolean privada) throws IOException {
        try (InputStream in = recurso.getInputStream()) {
            @SuppressWarnings("unchecked")
            T clave = (T) (privada ? RsaKeyConverters.pkcs8().convert(in) : RsaKeyConverters.x509().convert(in));
            return clave;
        }
    }
}
