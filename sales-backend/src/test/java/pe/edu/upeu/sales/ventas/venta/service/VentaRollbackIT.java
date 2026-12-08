package pe.edu.upeu.sales.ventas.venta.service;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.StockInsuficienteException;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de integración contra Oracle (necesita el contenedor arriba).
 * A propósito NO es @Transactional: así VentaServiceImpl.crear abre y cierra su propia transacción,
 * igual que cuando llega una petición HTTP, y se ve el rollback real en la base de datos.
 * Como la venta falla, no queda nada que limpiar: la BD termina igual que empezó.
 */
@Tag("integracion")
@SpringBootTest
class VentaRollbackIT {

    @Autowired
    private VentaService ventaService;
    @Autowired
    private ProductoService productoService;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void crear_siUnaLineaNoTieneStock_noDescuentaNadaNiGuardaLaVenta() {
        Long agua = 1L;
        Long detergente = 5L;
        int stockAguaAntes = productoService.obtener(agua).stock();
        int stockDetergente = productoService.obtener(detergente).stock();
        long ventasAntes = contar("VENTAS");
        long detallesAntes = contar("DETALLE_VENTAS");

        // La 1.ª línea es válida (y su stock SÍ se descuenta en memoria); la 2.ª pide más de lo que hay.
        VentaRequest request = new VentaRequest(List.of(
                new DetalleVentaRequest(agua, 2),
                new DetalleVentaRequest(detergente, stockDetergente + 1)));

        assertThatThrownBy(() -> ventaService.crear(request, "vendedor"))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("disponible " + stockDetergente);

        assertThat(productoService.obtener(agua).stock()).isEqualTo(stockAguaAntes);
        assertThat(productoService.obtener(detergente).stock()).isEqualTo(stockDetergente);
        assertThat(contar("VENTAS")).isEqualTo(ventasAntes);
        assertThat(contar("DETALLE_VENTAS")).isEqualTo(detallesAntes);
    }

    private long contar(String tabla) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Long.class);
    }
}
