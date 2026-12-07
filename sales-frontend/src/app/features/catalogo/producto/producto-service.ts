import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api-service';
import { Pagina, Producto, ProductoFiltro, ProductoRequest } from './producto.model';

/** Acceso HTTP a /api/v1/productos. */
@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiService);
  private readonly recurso = '/api/v1/productos';

  /**
   * GET /api/v1/productos?page=0&size=10&sort=nombre,asc&q=agua&categoriaId=1
   * La paginación, el orden y el filtro los hace el servidor: aquí solo se arman los parámetros.
   */
  buscar(filtro: ProductoFiltro): Observable<Pagina<Producto>> {
    let params = new HttpParams().set('page', filtro.page).set('size', filtro.size);
    const q = filtro.q?.trim();
    if (q) {
      params = params.set('q', q);
    }
    if (filtro.categoriaId != null) {
      params = params.set('categoriaId', filtro.categoriaId);
    }
    if (filtro.sort) {
      params = params.set('sort', filtro.sort);
    }
    return this.http.get<Pagina<Producto>>(this.api.url(this.recurso), { params });
  }

  /** GET /api/v1/productos/stock-bajo: sin umbral usa el del backend (sales.inventario.umbral-stock-bajo). */
  listarStockBajo(umbral?: number): Observable<Producto[]> {
    const params = umbral === undefined ? undefined : new HttpParams().set('umbral', umbral);
    return this.http.get<Producto[]>(this.api.url(`${this.recurso}/stock-bajo`), { params });
  }

  obtener(id: number): Observable<Producto> {
    return this.http.get<Producto>(this.api.url(`${this.recurso}/${id}`));
  }

  crear(producto: ProductoRequest): Observable<Producto> {
    return this.http.post<Producto>(this.api.url(this.recurso), producto);
  }

  actualizar(id: number, producto: ProductoRequest): Observable<Producto> {
    return this.http.put<Producto>(this.api.url(`${this.recurso}/${id}`), producto);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.api.url(`${this.recurso}/${id}`));
  }
}
