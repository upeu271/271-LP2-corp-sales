package pe.edu.upeu.sales.integracion;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static pe.edu.upeu.sales.integracion.ApiDePrueba.bearer;
import static pe.edu.upeu.sales.integracion.ApiDePrueba.login;

/**
 * Semana 14 · prueba de integración del flujo COMPLETO, con tres usuarios reales:
 *
 *   ADMIN crea un producto -> VENDEDOR lo vende -> el stock baja -> una venta sin stock da 409 y no
 *   toca nada -> SUPERVISOR ve la venta en el reporte -> el VENDEDOR no puede anular (403) ->
 *   SUPERVISOR anula -> el stock vuelve -> anular otra vez da 409.
 *
 * webEnvironment = RANDOM_PORT: arranca Tomcat de verdad en un puerto libre y RestTestClient hace
 * peticiones HTTP reales (a diferencia de MockMvc, que llama al DispatcherServlet sin red).
 * No es @Transactional (el servidor corre en otro hilo: un rollback de la prueba no le alcanzaría), así
 * que @AfterEach borra lo que se creó: la BD queda como estaba.
 */
@Tag("integracion")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class FlujoVentaIT {

    private static final long CATEGORIA_LACTEOS = 4L;

    @Autowired
    private RestTestClient cliente;
    @Autowired
    private JdbcTemplate jdbc;

    private String admin;
    private String supervisor;
    private String vendedor;

    private Long productoCreado;
    private final List<Long> ventasCreadas = new ArrayList<>();

    @BeforeEach
    void iniciarSesiones() {
        admin = login(cliente, "admin");
        supervisor = login(cliente, "supervisor");
        vendedor = login(cliente, "vendedor");
    }

    @Test
    void crearProducto_vender_reportar_anular_yElStockVuelve() {
        LocalDate hoy = LocalDate.now();
        long ventasHoyAntes = cantidadVentasEnReporte(hoy);

        // 1) ADMIN crea un producto con stock 10.
        String nombre = "Yogurt IT " + System.nanoTime();
        String producto = cliente.post().uri("/api/v1/productos")
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("nombre", nombre, "precio", 3.50, "stock", 10, "categoriaId", CATEGORIA_LACTEOS))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class).returnResult().getResponseBody();
        productoCreado = ((Number) JsonPath.read(producto, "$.id")).longValue();
        assertThat((String) JsonPath.read(producto, "$.categoria.nombre")).isEqualTo("Lácteos");

        // 2) VENDEDOR registra una venta de 3 unidades: 201, total 10.50 y queda a su nombre.
        String venta = cliente.post().uri("/api/v1/ventas")
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("detalles", List.of(Map.of("productoId", productoCreado, "cantidad", 3))))
                .exchange()
                .expectStatus().isCreated()
                .expectBody(String.class).returnResult().getResponseBody();
        Long ventaId = ((Number) JsonPath.read(venta, "$.id")).longValue();
        ventasCreadas.add(ventaId);
        assertThat((String) JsonPath.read(venta, "$.estado")).isEqualTo("REGISTRADA");
        assertThat((String) JsonPath.read(venta, "$.vendedor")).isEqualTo("vendedor");
        assertThat(((Number) JsonPath.read(venta, "$.total")).doubleValue()).isEqualTo(10.50);
        assertThat(stockDe(productoCreado)).isEqualTo(7);

        // 3) Pedir más de lo que hay: 409 con el mensaje del negocio, y el stock NO cambia (rollback).
        cliente.post().uri("/api/v1/ventas")
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("detalles", List.of(Map.of("productoId", productoCreado, "cantidad", 8))))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Stock insuficiente para " + nombre + ": disponible 7, solicitado 8");
        assertThat(stockDe(productoCreado)).isEqualTo(7);

        // 4) SUPERVISOR ve la venta en el reporte de hoy (la caché del reporte se vació al registrar).
        assertThat(cantidadVentasEnReporte(hoy)).isEqualTo(ventasHoyAntes + 1);

        // 5) El VENDEDOR no puede anular: 403 con el formato uniforme.
        cliente.patch().uri("/api/v1/ventas/{id}/anular", ventaId)
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.status").isEqualTo(403)
                .jsonPath("$.message").isEqualTo("El usuario 'vendedor' no tiene permiso para esta operación");

        // 6) SUPERVISOR anula: el stock vuelve a 10 y la venta sale del reporte.
        cliente.patch().uri("/api/v1/ventas/{id}/anular", ventaId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisor))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.estado").isEqualTo("ANULADA");
        assertThat(stockDe(productoCreado)).isEqualTo(10);
        assertThat(cantidadVentasEnReporte(hoy)).isEqualTo(ventasHoyAntes);

        // 7) Anular dos veces: 409 y el stock no sube de nuevo.
        cliente.patch().uri("/api/v1/ventas/{id}/anular", ventaId)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisor))
                .exchange()
                .expectStatus().isEqualTo(409);
        assertThat(stockDe(productoCreado)).isEqualTo(10);

        // 8) El producto tiene una venta (aunque anulada): no se puede borrar.
        cliente.delete().uri("/api/v1/productos/{id}", productoCreado)
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .exchange()
                .expectStatus().isEqualTo(409);
    }

    /** Stock leído por la API (no por JDBC): así se ve lo mismo que vería el frontend. */
    private int stockDe(Long productoId) {
        String cuerpo = cliente.get().uri("/api/v1/productos/{id}", productoId)
                .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        return JsonPath.read(cuerpo, "$.stock");
    }

    private long cantidadVentasEnReporte(LocalDate dia) {
        String cuerpo = cliente.get().uri("/api/v1/ventas/reporte?desde={d}&hasta={h}", dia, dia)
                .header(HttpHeaders.AUTHORIZATION, bearer(supervisor))
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        return ((Number) JsonPath.read(cuerpo, "$.agregado.cantidadVentas")).longValue();
    }

    /** Deja la BD como estaba: primero los detalles y las ventas (FK), luego el producto. */
    @AfterEach
    void limpiar() {
        for (Long id : ventasCreadas) {
            jdbc.update("DELETE FROM DETALLE_VENTAS WHERE ID_VENTA = ?", id);
            jdbc.update("DELETE FROM VENTAS WHERE ID = ?", id);
        }
        if (productoCreado != null) {
            jdbc.update("DELETE FROM PRODUCTOS WHERE ID = ?", productoCreado);
        }
    }
}
