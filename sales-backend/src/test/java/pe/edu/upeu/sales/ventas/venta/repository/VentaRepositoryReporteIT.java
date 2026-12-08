package pe.edu.upeu.sales.ventas.venta.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResumen;
import pe.edu.upeu.sales.ventas.venta.entity.DetalleVenta;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Prueba de repositorio contra Oracle (necesita el contenedor arriba).
 * @DataJpaTest levanta solo JPA (sin controllers ni services) y envuelve cada test en una transacción
 * que se deshace al final: las ventas de 2031 que se insertan aquí nunca quedan en la BD.
 * replace = NONE: usar el Oracle configurado y no reemplazarlo por una BD en memoria.
 * Se usa el año 2031 para no mezclarse con las ventas de ejemplo de db/04_ventas_ejemplo.sql.
 */
@Tag("integracion")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class VentaRepositoryReporteIT {

    private static final LocalDateTime MARZO = LocalDateTime.of(2031, 3, 1, 0, 0);
    private static final LocalDateTime ABRIL = LocalDateTime.of(2031, 4, 1, 0, 0);   // exclusivo

    @Autowired
    private VentaRepository ventaRepository;

    private Venta v1;
    private Venta v2;

    @BeforeEach
    void cargarVentas() {
        // productoId 1 = Agua (1.50) y 2 = Gaseosa (6.90): existen en PRODUCTOS (hay FK)
        v1 = guardar(LocalDateTime.of(2031, 3, 1, 10, 0), EstadoVenta.REGISTRADA,
                linea(1L, "Agua mineral 625 ml", 2, "1.50"), linea(2L, "Gaseosa 1.5 L", 1, "6.90"));   // 9.90
        v2 = guardar(LocalDateTime.of(2031, 3, 31, 23, 59, 59), EstadoVenta.REGISTRADA,
                linea(1L, "Agua mineral 625 ml", 6, "1.50"));                                       // 9.00, último segundo de marzo
        guardar(LocalDateTime.of(2031, 3, 15, 12, 0), EstadoVenta.ANULADA,
                linea(2L, "Gaseosa 1.5 L", 10, "6.90"));                                            // anulada: no cuenta
        guardar(LocalDateTime.of(2031, 4, 1, 0, 0), EstadoVenta.REGISTRADA,
                linea(2L, "Gaseosa 1.5 L", 5, "6.90"));                                             // ya es abril: fuera
    }

    @Test
    void agregar_cuentaSumaYPromediaSoloLasRegistradasDelRango() {
        VentaAgregado agregado = ventaRepository.agregar(EstadoVenta.REGISTRADA, MARZO, ABRIL);

        assertThat(agregado.cantidadVentas()).isEqualTo(2);
        assertThat(agregado.totalVendido()).isEqualByComparingTo("18.90");
        assertThat(agregado.ticketPromedio()).isEqualByComparingTo("9.45");
    }

    @Test
    void agregar_sinVentasEnElRango_devuelveCeros() {
        VentaAgregado agregado = ventaRepository.agregar(EstadoVenta.REGISTRADA,
                LocalDateTime.of(2031, 5, 1, 0, 0), LocalDateTime.of(2031, 6, 1, 0, 0));

        assertThat(agregado.cantidadVentas()).isZero();
        assertThat(agregado.totalVendido()).isEqualByComparingTo("0");   // COALESCE(SUM(...), 0)
        assertThat(agregado.ticketPromedio()).isEqualByComparingTo("0"); // sin dividir entre cero
    }

    @Test
    void resumir_devuelveCabecerasConCantidadDeLineas_recientesPrimero() {
        List<VentaResumen> resumen = ventaRepository.resumir(EstadoVenta.REGISTRADA, MARZO, ABRIL);

        assertThat(resumen).extracting(VentaResumen::id).containsExactly(v2.getId(), v1.getId());
        assertThat(resumen).extracting(VentaResumen::cantidadDetalles).containsExactly(1, 2);
    }

    @Test
    void topProductos_agrupaPorProductoYOrdenaPorUnidades() {
        List<ProductoVendido> top = ventaRepository.topProductos(EstadoVenta.REGISTRADA, MARZO, ABRIL,
                PageRequest.of(0, 5));

        assertThat(top).hasSize(2);
        assertThat(top.get(0).nombreProducto()).isEqualTo("Agua mineral 625 ml");
        assertThat(top.get(0).cantidadVendida()).isEqualTo(8L);                  // 2 + 6
        assertThat(top.get(0).totalVendido()).isEqualByComparingTo("12.00");
        assertThat(top.get(1).cantidadVendida()).isEqualTo(1L);                  // la anulada (10) no suma

        assertThat(ventaRepository.topProductos(EstadoVenta.REGISTRADA, MARZO, ABRIL, PageRequest.of(0, 1)))
                .hasSize(1);
    }

    @Test
    void buscar_conFiltrosNulos_noFiltra_yConEstadoSiFiltra() {
        List<Venta> marzoTodas = ventaRepository.buscar(null, MARZO, ABRIL, Sort.by("fecha"));
        List<Venta> marzoAnuladas = ventaRepository.buscar(EstadoVenta.ANULADA, MARZO, ABRIL, Sort.by("fecha"));

        assertThat(marzoTodas).hasSize(3);
        assertThat(marzoAnuladas).hasSize(1);
        assertThat(marzoAnuladas.getFirst().getDetalles()).hasSize(1);
    }

    private Venta guardar(LocalDateTime fecha, EstadoVenta estado, DetalleVenta... lineas) {
        Venta venta = new Venta();
        venta.setFecha(fecha);
        venta.setEstado(estado);
        venta.setVendedor("vendedor");   // NOT NULL desde la semana 10 (db/06_ventas_vendedor.sql)
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleVenta linea : lineas) {
            venta.agregarDetalle(linea);
            total = total.add(linea.getSubtotal());
        }
        venta.setTotal(total);
        return ventaRepository.saveAndFlush(venta);
    }

    private static DetalleVenta linea(Long productoId, String nombre, int cantidad, String precio) {
        DetalleVenta d = new DetalleVenta();
        d.setProductoId(productoId);
        d.setNombreProducto(nombre);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(new BigDecimal(precio));
        d.setSubtotal(new BigDecimal(precio).multiply(BigDecimal.valueOf(cantidad)));
        return d;
    }
}
