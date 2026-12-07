package pe.edu.upeu.sales.seguridad.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;

/**
 * Propiedades sales.jwt.* (application.yml). Spring convierte "classpath:keys/x.pem" en un Resource.
 *
 * @param issuer                   claim "iss": quién emitió el token; el decoder rechaza otro emisor
 * @param expiracionMinutos        vida del accessToken
 * @param refreshExpiracionMinutos vida del refreshToken (más larga)
 * @param clavePrivada             PEM PKCS#8 para FIRMAR; si falta, se genera un par en memoria
 * @param clavePublica             PEM X.509 para VERIFICAR
 */
@ConfigurationProperties(prefix = "sales.jwt")
public record JwtProperties(
        @DefaultValue("sales-backend") String issuer,
        @DefaultValue("15") long expiracionMinutos,
        @DefaultValue("480") long refreshExpiracionMinutos,
        Resource clavePrivada,
        Resource clavePublica) {
}
