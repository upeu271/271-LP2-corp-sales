import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiService } from '../../core/services/api-service';
import { ProductoVendido, Venta, VentaFiltro, VentaReporte, VentaRequest } from './venta.model';

/** Acceso HTTP a /api/v1/ventas. */
@Injectable({ providedIn: 'root' })
export class VentaService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiService);
  private readonly recurso = '/api/v1/ventas';

  /** GET /api/v1/ventas?estado=REGISTRADA&desde=2026-11-01&hasta=2026-11-30 (más recientes primero). */
  buscar(filtro: VentaFiltro = {}): Observable<Venta[]> {
    let params = new HttpParams();
    if (filtro.estado) {
      params = params.set('estado', filtro.estado);
    }
    if (filtro.desde) {
      params = params.set('desde', filtro.desde);
    }
    if (filtro.hasta) {
      params = params.set('hasta', filtro.hasta);
    }
    return this.http.get<Venta[]>(this.api.url(this.recurso), { params });
  }

  obtener(id: number): Observable<Venta> {
    return this.http.get<Venta>(this.api.url(`${this.recurso}/${id}`));
  }

  /** POST: 201 con la venta (precios y total calculados por el servidor), 400, 404 o 409 (stock). */
  crear(venta: VentaRequest): Observable<Venta> {
    return this.http.post<Venta>(this.api.url(this.recurso), venta);
  }

  /** PATCH sin cuerpo: 200 con la venta ANULADA (y el stock repuesto) o 409 si ya estaba anulada. */
  anular(id: number): Observable<Venta> {
    return this.http.patch<Venta>(this.api.url(`${this.recurso}/${id}/anular`), null);
  }

  /** GET /api/v1/ventas/reporte?desde&hasta (ambas obligatorias): agregados de las ventas REGISTRADAS. */
  reporte(desde: string, hasta: string): Observable<VentaReporte> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta);
    return this.http.get<VentaReporte>(this.api.url(`${this.recurso}/reporte`), { params });
  }

  /** GET /api/v1/ventas/top-productos?desde&hasta&limite: ranking por unidades vendidas. */
  topProductos(desde: string, hasta: string, limite = 5): Observable<ProductoVendido[]> {
    const params = new HttpParams().set('desde', desde).set('hasta', hasta).set('limite', limite);
    return this.http.get<ProductoVendido[]>(this.api.url(`${this.recurso}/top-productos`), {
      params,
    });
  }
}
