package pe.edu.upeu.sales;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.upeu.sales.seguridad.config.SecurityConfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static pe.edu.upeu.sales.seguridad.TokensDePrueba.vendedor;

@Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void hello_respondeOkConSaludo() throws Exception {
        mockMvc.perform(get("/api/v1/hello").with(vendedor()))
                .andExpect(status().isOk())
                .andExpect(content().string("Hola Sistema de Ventas"));
    }

    @Test
    void hello_sinToken_devuelve401() throws Exception {
        mockMvc.perform(get("/api/v1/hello"))
                .andExpect(status().isUnauthorized());
    }
}
