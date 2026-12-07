import { CategoriaResumen } from '../categoria/categoria.model';

/** Lo que devuelve el backend (ProductoResponse). La categoría viene anidada: es la tabla padre. */
export interface Producto {
  id: number;
  nombre: string;
  precio: number;
  stock: number;
  categoria: CategoriaResumen;
}

/** Lo que se envía al crear o actualizar (ProductoRequest). De la categoría solo viaja el id. */
export interface ProductoRequest {
  nombre: string;
  precio: number;
  stock: number;
  categoriaId: number;
}

/** Página de resultados: espejo del record PaginaResponse<T> del backend. */
export interface Pagina<T> {
  content: T[];
  /** Número de página, empieza en 0 (igual que pageIndex de mat-paginator). */
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

/** Criterios de GET /api/v1/productos. Los vacíos no se envían. */
export interface ProductoFiltro {
  q?: string;
  categoriaId?: number | null;
  page: number;
  size: number;
  /** Formato de Spring Data: "campo,asc" o "campo,desc" (p. ej. "categoria.nombre,asc"). */
  sort?: string;
}
