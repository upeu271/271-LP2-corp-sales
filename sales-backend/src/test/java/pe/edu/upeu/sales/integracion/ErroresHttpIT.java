package pe.edu.upeu.sales.integracion;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static pe.edu.upeu.sales.integracion.ApiDePrueba.bearer;
import static pe.edu.upeu.sales.integracion.ApiDePrueba.login;

/**
 * Semana 14 · los errores de punta a punta (HTTP real + Oracle). Además del código, cada respuesta debe
 * tener el MISMO formato {timestamp, status, error, message, path}, venga de un filtro de Spring Security
 * (401/403), de un controller o del GlobalExceptionHandler. Ninguna prueba modifica datos.
 */
@Tag("integracion")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class ErroresHttpIT {

    @Autowired
    private RestTestClient cliente;

    @Test
    void sinToken_401ConCabeceraWwwAuthenticate() {
        String cuerpo = cliente.get().uri("/api/v1/productos")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "Bearer.*")
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(cuerpo, 401, "/api/v1/productos");
    }

    @Test
    void tokenAlterado_401() {
        String token = login(cliente, "vendedor");
        // Cambiar un carácter de la firma: el resource server la verifica con la clave pública y la rechaza.
        String alterado = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

        String cuerpo = cliente.get().uri("/api/v1/productos")
                .header(HttpHeaders.AUTHORIZATION, bearer(alterado))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(cuerpo, 401, "/api/v1/productos");
        assertThat((String) JsonPath.read(cuerpo, "$.message")).startsWith("Token inválido o vencido");
    }

    @Test
    void loginConClaveIncorrecta_401() {
        String cuerpo = cliente.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", "vendedor", "password", "otra"))
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(cuerpo, 401, "/api/v1/auth/login");
        assertThat((String) JsonPath.read(cuerpo, "$.message")).isEqualTo("Usuario o contraseña incorrectos");
    }

    @Test
    void vendedor_noPuedeCrearProductos_niVerElReporte_403() {
        String vendedor = login(cliente, "vendedor");

        String cuerpo = cliente.post().uri("/api/v1/productos")
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nombre", "No debe existir", "precio", 1, "stock", 1, "categoriaId", 1))
                .exchange()
                .expectStatus().isForbidden()
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(cuerpo, 403, "/api/v1/productos");

        cliente.get().uri("/api/v1/ventas/reporte?desde=2026-12-01&hasta=2026-12-07")
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void conflictos_409() {
        String admin = login(cliente, "admin");

        // Nombre de categoría repetido (lo detecta el service antes de llegar a la restricción UNIQUE).
        String duplicada = cliente.post().uri("/api/v1/categorias")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nombre", "Bebidas"))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(duplicada, 409, "/api/v1/categorias");
        assertThat((String) JsonPath.read(duplicada, "$.message"))
                .isEqualTo("Ya existe una categoría con el nombre 'Bebidas'");

        // Producto con ventas: no se borra.
        String conVentas = cliente.delete().uri("/api/v1/productos/1")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody(String.class).returnResult().getResponseBody();
        formatoUniforme(conVentas, 409, "/api/v1/productos/1");
    }

    @Test
    void validacion400_noEncontrado404_metodo405_tipo415() {
        String admin = login(cliente, "admin");

        String invalido = cliente.post().uri("/api/v1/productos")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nombre", "", "precio", -1))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody(String.class).returnResult().getResponseBody();
        assertThat((Map<String, Object>) JsonPath.read(invalido, "$"))
                .containsKeys("timestamp", "status", "error", "message", "path", "errores");
        assertThat((Map<String, String>) JsonPath.read(invalido, "$.errores"))
                .containsKeys("nombre", "precio", "stock", "categoriaId");

        formatoUniforme(cliente.get().uri("/api/v1/ventas/999999")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .exchange()
                .expectStatus().isNotFound()
                .expectBody(String.class).returnResult().getResponseBody(), 404, "/api/v1/ventas/999999");

        formatoUniforme(cliente.post().uri("/api/v1/ventas/1/anular")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .exchange()
                .expectStatus().isEqualTo(405)
                .expectHeader().valueEquals(HttpHeaders.ALLOW, "PATCH")
                .expectBody(String.class).returnResult().getResponseBody(), 405, "/api/v1/ventas/1/anular");

        formatoUniforme(cliente.post().uri("/api/v1/categorias")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.TEXT_PLAIN)
                .body("Bebidas")
                .exchange()
                .expectStatus().isEqualTo(415)
                .expectBody(String.class).returnResult().getResponseBody(), 415, "/api/v1/categorias");
    }

    /** Mismo contrato para todos los errores: exactamente estas 5 claves, status y path coherentes. */
    private static void formatoUniforme(String cuerpo, int status, String path) {
        Map<String, Object> json = JsonPath.read(cuerpo, "$");
        assertThat(json).containsOnlyKeys("timestamp", "status", "error", "message", "path");
        assertThat(json.get("status")).isEqualTo(status);
        assertThat(json.get("path")).isEqualTo(path);
        assertThat((String) json.get("message")).isNotBlank();
    }
}
