/** Estados de EstadoVenta (backend). Un union type en vez de enum: es exactamente lo que viaja en el JSON. */
export type EstadoVenta = 'REGISTRADA' | 'ANULADA';

/** Una línea de la venta tal como la devuelve el backend (DetalleVentaResponse). */
export interface DetalleVenta {
  productoId: number;
  nombreProducto: string;
  cantidad: number;
  precioUnitario: number;
  subtotal: number;
}

/** Cabecera + detalle (VentaResponse). fecha es LocalDateTime: "2026-12-07T16:42:49.151899", sin zona. */
export interface Venta {
  id: number;
  fecha: string;
  estado: EstadoVenta;
  total: number;
  detalles: DetalleVenta[];
}

/** Lo que se envía al registrar: solo producto y cantidad. El precio y los totales los pone el servidor. */
export interface DetalleVentaRequest {
  productoId: number;
  cantidad: number;
}

export interface VentaRequest {
  detalles: DetalleVentaRequest[];
}

/** Filtros de GET /api/v1/ventas. Fechas "yyyy-MM-dd"; los null no se envían. */
export interface VentaFiltro {
  estado?: EstadoVenta | null;
  desde?: string | null;
  hasta?: string | null;
}

/** GET /api/v1/ventas/reporte (record VentaReporte y sus partes). */
export interface VentaAgregado {
  cantidadVentas: number;
  totalVendido: number;
  ticketPromedio: number;
}

export interface VentaResumen {
  id: number;
  fecha: string;
  estado: EstadoVenta;
  total: number;
  cantidadDetalles: number;
}

export interface VentaReporte {
  desde: string;
  hasta: string;
  agregado: VentaAgregado;
  ventas: VentaResumen[];
}

/** Fila de GET /api/v1/ventas/top-productos. */
export interface ProductoVendido {
  productoId: number;
  nombreProducto: string;
  cantidadVendida: number;
  totalVendido: number;
}
