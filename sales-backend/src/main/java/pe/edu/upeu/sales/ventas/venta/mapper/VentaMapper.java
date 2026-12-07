package pe.edu.upeu.sales.ventas.venta.mapper;

import org.mapstruct.Mapper;
import pe.edu.upeu.sales.ventas.venta.dto.DetalleVentaResponse;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.DetalleVenta;
import pe.edu.upeu.sales.ventas.venta.entity.Venta;

/**
 * Solo entidad -> DTO. La entidad se arma en el service porque necesita datos del catálogo
 * (precio y nombre actuales) y cálculos (subtotal, total).
 * Para la lista "detalles" MapStruct reutiliza toDetalleResponse elemento por elemento.
 */
@Mapper(componentModel = "spring")
public interface VentaMapper {

    VentaResponse toResponse(Venta venta);

    DetalleVentaResponse toDetalleResponse(DetalleVenta detalle);
}
