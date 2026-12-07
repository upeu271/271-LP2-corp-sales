package pe.edu.upeu.sales.ventas.venta.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Cabecera de la venta. Sus líneas (DetalleVenta) se guardan y se borran junto con ella. */
@Entity
@Table(name = "VENTAS")
@Getter
@Setter
@NoArgsConstructor
public class Venta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "FECHA", nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO", nullable = false, length = 20)
    private EstadoVenta estado;

    @Column(name = "TOTAL", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    /**
     * Username de quien registró la venta (semana 10). Sale del token (claim "sub"), NUNCA del cuerpo
     * de la petición: si viniera en el JSON, cualquiera podría registrar ventas a nombre de otro.
     */
    @Column(name = "VENDEDOR", nullable = false, length = 50)
    private String vendedor;

    /**
     * mappedBy = "venta": la FK (ID_VENTA) la maneja DetalleVenta.venta; este lado es el inverso.
     * cascade = ALL: al guardar la venta se guardan sus detalles (un solo save).
     * orphanRemoval = true: un detalle que se quita de la lista se borra de la BD.
     * @OrderBy("id"): las líneas salen en el orden en que se registraron (sin esto, al filtrar ventas
     * con JOIN el orden de los detalles queda a criterio de Oracle).
     */
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DetalleVenta> detalles = new ArrayList<>();

    /** Mantiene sincronizados los dos lados de la relación (lista y referencia a la cabecera). */
    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
        detalle.setVenta(this);
    }
}
