package pe.edu.upeu.sales.catalogo.producto.service;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pe.edu.upeu.sales.exception.ConflictException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Prueba de integración contra Oracle (necesita el contenedor arriba, con db/04_ventas_ejemplo.sql).
 * NO es @Transactional: eliminar() abre y cierra su propia transacción como en una petición HTTP.
 * Como el DELETE falla, la BD termina igual que empezó.
 */
@Tag("integracion")
@SpringBootTest
class ProductoEliminarIT {

    @Autowired
    private ProductoService productoService;

    @Test
    void eliminar_productoConVentas_lanzaConflictConMensajeClaroYNoLoBorra() {
        Long agua = 1L;   // aparece en DETALLE_VENTAS (ventas de ejemplo)

        assertThatThrownBy(() -> productoService.eliminar(agua))
                .isInstanceOf(ConflictException.class)
                .hasMessage("No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas");

        assertThat(productoService.obtener(agua).nombre()).isEqualTo("Agua mineral 625 ml");
    }
}
