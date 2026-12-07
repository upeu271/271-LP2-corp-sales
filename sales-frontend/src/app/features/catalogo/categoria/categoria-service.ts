import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiService } from '../../../core/services/api-service';
import { Categoria, CategoriaRequest } from './categoria.model';

/** Acceso HTTP a /api/v1/categorias. No guarda estado: cada método devuelve un Observable. */
@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiService);
  private readonly recurso = '/api/v1/categorias';

  listar(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>(this.api.url(this.recurso));
  }

  obtener(id: number): Observable<Categoria> {
    return this.http.get<Categoria>(this.api.url(`${this.recurso}/${id}`));
  }

  crear(categoria: CategoriaRequest): Observable<Categoria> {
    return this.http.post<Categoria>(this.api.url(this.recurso), categoria);
  }

  actualizar(id: number, categoria: CategoriaRequest): Observable<Categoria> {
    return this.http.put<Categoria>(this.api.url(`${this.recurso}/${id}`), categoria);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(this.api.url(`${this.recurso}/${id}`));
  }
}
