package pe.edu.upeu.sales.catalogo.categoria.dto;

/**
 * Vista mínima de una categoría para anidarla dentro de otros recursos (p. ej. ProductoResponse).
 * Solo id y nombre: el cliente no necesita la descripción completa en cada producto.
 */
public record CategoriaResumen(Long id, String nombre) {
}
