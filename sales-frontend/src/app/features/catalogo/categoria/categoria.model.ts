/** Lo que devuelve el backend (CategoriaResponse). */
export interface Categoria {
  id: number;
  nombre: string;
  descripcion: string | null;
}

/** Lo que se envía al crear o actualizar (CategoriaRequest). */
export interface CategoriaRequest {
  nombre: string;
  descripcion: string | null;
}

/** Versión corta que viaja dentro de otros recursos, p. ej. producto.categoria (CategoriaResumen). */
export interface CategoriaResumen {
  id: number;
  nombre: string;
}
