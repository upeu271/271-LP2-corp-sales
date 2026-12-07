package pe.edu.upeu.sales.seguridad.auth.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.exception.ConflictException;
import pe.edu.upeu.sales.seguridad.auth.dto.LoginRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.RefreshRequest;
import pe.edu.upeu.sales.seguridad.auth.dto.TokenResponse;
import pe.edu.upeu.sales.seguridad.auth.dto.UsuarioResponse;
import pe.edu.upeu.sales.seguridad.auth.service.AuthService;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.admin;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.supervisor;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

/** Capa web de /api/v1/auth con el service simulado: qué es público, qué exige token y qué exige ADMIN. */
@Import(SecurityConfig.class)
@WebMvcTest({AuthController.class, JwksController.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    private final UsuarioResponse vendedora = new UsuarioResponse(3L, "vendedor", "vendedor@minimarket.pe",
            "Valeria Vendedora", true, List.of("VENDEDOR"));

    @Test
    void login_correcto_esPublicoYDevuelveLosTokens() throws Exception {
        when(authService.login(new LoginRequest("vendedor", "vende123")))
                .thenReturn(new TokenResponse("aaa.bbb.ccc", "Bearer", 900, "ddd.eee.fff", vendedora));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"vendedor\",\"password\":\"vende123\"}"))   // sin token
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("aaa.bbb.ccc"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andExpect(jsonPath("$.usuario.roles[0]").value("VENDEDOR"))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());
    }

    @Test
    void login_incorrecto_devuelve401ConElFormatoDeErrores() throws Exception {
        when(authService.login(any())).thenThrow(new BadCredentialsException("Usuario o contraseña incorrectos"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"vendedor\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Usuario o contraseña incorrectos"))
                .andExpect(jsonPath("$.path").value("/api/v1/auth/login"));
    }

    @Test
    void login_sinPassword_devuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"vendedor\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.password").value("La contraseña es obligatoria"));

        verifyNoInteractions(authService);
    }

    @Test
    void refresh_esPublico() throws Exception {
        when(authService.refresh(new RefreshRequest("r.r.r")))
                .thenReturn(new TokenResponse("nuevo.access", "Bearer", 900, "nuevo.refresh", vendedora));

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"r.r.r\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("nuevo.access"));
    }

    /** El interceptor del frontend podría mandar el accessToken vencido también al renovar: se ignora. */
    @Test
    void refresh_conUnBearerVencidoOInvalido_igualFunciona() throws Exception {
        when(authService.refresh(new RefreshRequest("r.r.r")))
                .thenReturn(new TokenResponse("nuevo.access", "Bearer", 900, "nuevo.refresh", vendedora));

        mockMvc.perform(post("/api/v1/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer token.vencido.o-basura")
                        .content("{\"refreshToken\":\"r.r.r\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void otraRuta_conBearerInvalido_devuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer token.vencido.o-basura"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(
                        "Token inválido o vencido: An error occurred while attempting to decode the Jwt: Malformed token"));
    }

    @Test
    void me_conToken_usaElSubDelToken() throws Exception {
        when(authService.obtener("vendedor")).thenReturn(vendedora);

        mockMvc.perform(get("/api/v1/auth/me").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("vendedor"))
                .andExpect(jsonPath("$.nombre").value("Valeria Vendedora"));
    }

    @Test
    void me_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(authService);
    }

    @Test
    void registro_comoSupervisor_devuelve403() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("cajero2")).with(supervisor()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(authService);
    }

    @Test
    void registro_comoAdmin_devuelve201() throws Exception {
        when(authService.registrar(any())).thenReturn(new UsuarioResponse(4L, "cajero2", "cajero2@minimarket.pe",
                "Carlos Cajero", true, List.of("VENDEDOR")));

        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("cajero2")).with(admin()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void registro_duplicado_devuelve409() throws Exception {
        when(authService.registrar(any())).thenThrow(new ConflictException("Ya existe el usuario 'vendedor'"));

        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content(registro("vendedor")).with(admin()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ya existe el usuario 'vendedor'"));
    }

    @Test
    void registro_conPasswordCorta_devuelve400() throws Exception {
        mockMvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"cajero2\",\"email\":\"c@minimarket.pe\",\"nombre\":\"C\","
                                + "\"password\":\"123\",\"roles\":[\"VENDEDOR\"]}").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.password").value("La contraseña debe tener entre 8 y 72 caracteres"));
    }

    @Test
    void jwks_esPublicoYSoloTraeLaClavePublica() throws Exception {
        mockMvc.perform(get("/.well-known/jwks.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kty").value("RSA"))
                .andExpect(jsonPath("$.keys[0].n").exists())
                .andExpect(jsonPath("$.keys[0].e").value("AQAB"))
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());   // "d" es el exponente PRIVADO
    }

    private static String registro(String username) {
        return "{\"username\":\"" + username + "\",\"email\":\"" + username + "@minimarket.pe\","
                + "\"nombre\":\"Carlos Cajero\",\"password\":\"cajero123\",\"roles\":[\"VENDEDOR\"]}";
    }
}
