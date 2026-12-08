package pe.edu.upeu.sales.seguridad.auth;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * De punta a punta con Oracle (usuarios de db/05_seguridad.sql) y tokens REALES: login -> token ->
 * endpoint protegido. A diferencia de jwt() en los @WebMvcTest, aquí el token se firma con la clave
 * privada y el resource server lo verifica con la pública. No modifica datos.
 */
@Tag("integracion")
@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegracionIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void login_tokenYEndpointProtegido_respetanLosRoles() throws Exception {
        String respuesta = login("vendedor", "vende123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.usuario.roles[0]").value("VENDEDOR"))
                .andReturn().getResponse().getContentAsString();
        String access = JsonPath.read(respuesta, "$.accessToken");
        String refresh = JsonPath.read(respuesta, "$.refreshToken");

        // Con el token: puede leer el catálogo...
        mockMvc.perform(get("/api/v1/productos").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
        mockMvc.perform(get("/api/v1/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("vendedor"));

        // ...pero un VENDEDOR no puede anular (403) ni ver reportes (403).
        mockMvc.perform(patch("/api/v1/ventas/1/anular").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/ventas/reporte?desde=2026-12-01&hasta=2026-12-07")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
                .andExpect(status().isForbidden());

        // El refreshToken NO sirve como accessToken...
        mockMvc.perform(get("/api/v1/productos").header(HttpHeaders.AUTHORIZATION, "Bearer " + refresh))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, containsString("invalid_token")));

        // ...pero sí para obtener un accessToken nuevo, que funciona.
        String renovado = mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String access2 = JsonPath.read(renovado, "$.accessToken");
        mockMvc.perform(get("/api/v1/productos").header(HttpHeaders.AUTHORIZATION, "Bearer " + access2))
                .andExpect(status().isOk());
    }

    @Test
    void supervisor_puedeVerElReporte() throws Exception {
        String access = JsonPath.read(login("supervisor", "super123").andReturn().getResponse().getContentAsString(),
                "$.accessToken");

        mockMvc.perform(get("/api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-12-07")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
                .andExpect(status().isOk());
    }

    @Test
    void login_conContrasenaIncorrecta_devuelve401() throws Exception {
        login("vendedor", "otra-clave")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
        login("noexiste", "vende123")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void login_conElCorreo_tambienFunciona() throws Exception {
        login("admin@minimarket.pe", "admin123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuario.username").value("admin"))
                .andExpect(jsonPath("$.usuario.roles.length()").value(3));
    }

    private org.springframework.test.web.servlet.ResultActions login(String usuario, String password) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + usuario + "\",\"password\":\"" + password + "\"}"));
    }
}
