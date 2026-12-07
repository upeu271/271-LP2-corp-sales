package pe.edu.upeu.sales.seguridad.auth.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publica la clave PÚBLICA (formato JWK Set, el mismo de Keycloak/Auth0/Google): otro servicio puede
 * verificar nuestros tokens sin compartir secretos. toPublicJWK() descarta la parte privada.
 */
@Tag(name = "Autenticación")
@RestController
@RequiredArgsConstructor
public class JwksController {
    private final RSAKey rsaKey;

    @Operation(summary = "Clave pública (JWK Set) para verificar la firma de los tokens")
    @SecurityRequirements
    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> jwks() {
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
