package pe.edu.upeu.sales.ventas.venta.service;

import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import java.time.LocalDate;
import java.util.List;

public interface VentaService {
    /**
     * Ventas con filtros opcionales (null = sin filtro), de la más reciente a la más antigua.
     * Las fechas son días completos: desde 00:00 del día 'desde' hasta 23:59:59.999 del día 'hasta'.
     * @throws pe.edu.upeu.sales.exception.SolicitudInvalidaException si desde es posterior a hasta (400)
     */
    List<VentaResponse> buscar(EstadoVenta estado, LocalDate desde, LocalDate hasta);

    VentaResponse obtener(Long id);

    /**
     * Registra la venta a nombre de 'vendedor' (el username del token, semana 10).
     */
    VentaResponse crear(VentaRequest request, String vendedor);

    /**
     * Anula una venta REGISTRADA y repone el stock de cada línea, todo en una transacción (semana 9).
     * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si la venta no existe (404)
     * @throws pe.edu.upeu.sales.exception.VentaYaAnuladaException si ya estaba anulada (409)
     */
    VentaResponse anular(Long id);

    /** Total vendido, cantidad de ventas y ticket promedio de las ventas REGISTRADAS del rango. */
    VentaReporte reporte(LocalDate desde, LocalDate hasta);

    /** Los productos más vendidos (en unidades) de las ventas REGISTRADAS; el rango es opcional. */
    List<ProductoVendido> topProductos(LocalDate desde, LocalDate hasta, int limite);
}
