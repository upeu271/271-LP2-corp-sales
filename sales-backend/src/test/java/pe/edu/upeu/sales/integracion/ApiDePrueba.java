package pe.edu.upeu.sales.integracion;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;

/**
 * Atajos para las pruebas de integración HTTP (semana 14). Todo pasa por la red de verdad: Tomcat en un
 * puerto aleatorio, filtros de Spring Security, JSON, controllers, services y Oracle.
 */
final class ApiDePrueba {

    /** Usuarios de db/05_seguridad.sql. */
    static final Map<String, String> CLAVES = Map.of(
            "admin", "admin123",
            "supervisor", "super123",
            "vendedor", "vende123");

    private ApiDePrueba() {
    }

    /** Login REAL: POST /api/v1/auth/login y devuelve el accessToken firmado por el backend. */
    static String login(RestTestClient cliente, String usuario) {
        String cuerpo = cliente.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", usuario, "password", CLAVES.get(usuario)))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        return JsonPath.read(cuerpo, "$.accessToken");
    }

    static String bearer(String token) {
        return "Bearer " + token;
    }
}
