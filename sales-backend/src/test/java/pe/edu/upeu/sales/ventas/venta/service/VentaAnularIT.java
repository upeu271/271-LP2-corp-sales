package pe.edu.upeu.sales.ventas.venta.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import pe.edu.upeu.sales.exception.VentaYaAnuladaException;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de integración contra Oracle (necesita el contenedor arriba).
 * NO es @Transactional, igual que VentaRollbackIT: crear() y anular() abren y cierran su propia
 * transacción y se ve el stock real en la BD. Al final borra la venta de prueba (el stock ya quedó
 * como estaba gracias a la anulación).
 */
@Tag("integracion")
@SpringBootTest
class VentaAnularIT {

    @Autowired
    private VentaService ventaService;
    @Autowired
    private ProductoService productoService;
    @Autowired
    private JdbcTemplate jdbc;

    private Long ventaCreada;

    @Test
    void anular_reponeElStockEnLaBaseDeDatos_yNoSePuedeAnularDosVeces() {
        Long agua = 1L;
        Long lejia = 8L;
        int aguaAntes = productoService.obtener(agua).stock();
        int lejiaAntes = productoService.obtener(lejia).stock();

        VentaResponse venta = ventaService.crear(new VentaRequest(List.of(
                new DetalleVentaRequest(agua, 3), new DetalleVentaRequest(lejia, 2))), "vendedor");
        ventaCreada = venta.id();
        assertThat(productoService.obtener(agua).stock()).isEqualTo(aguaAntes - 3);
        assertThat(productoService.obtener(lejia).stock()).isEqualTo(lejiaAntes - 2);

        VentaResponse anulada = ventaService.anular(venta.id());

        assertThat(anulada.estado()).isEqualTo(EstadoVenta.ANULADA);
        assertThat(productoService.obtener(agua).stock()).isEqualTo(aguaAntes);
        assertThat(productoService.obtener(lejia).stock()).isEqualTo(lejiaAntes);
        assertThat(jdbc.queryForObject("SELECT ESTADO FROM VENTAS WHERE ID = ?", String.class, venta.id()))
                .isEqualTo("ANULADA");

        // Segunda anulación: 409 y el stock NO sube otra vez.
        assertThatThrownBy(() -> ventaService.anular(venta.id()))
                .isInstanceOf(VentaYaAnuladaException.class);
        assertThat(productoService.obtener(agua).stock()).isEqualTo(aguaAntes);
    }

    @AfterEach
    void borrarVentaDePrueba() {
        if (ventaCreada != null) {
            jdbc.update("DELETE FROM DETALLE_VENTAS WHERE ID_VENTA = ?", ventaCreada);
            jdbc.update("DELETE FROM VENTAS WHERE ID = ?", ventaCreada);
        }
    }
}
