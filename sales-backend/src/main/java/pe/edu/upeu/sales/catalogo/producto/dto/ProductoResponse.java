package pe.edu.upeu.sales.catalogo.producto.dto;

import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import java.math.BigDecimal;

public record ProductoResponse(Long id, String nombre, BigDecimal precio, Integer stock,
                               CategoriaResumen categoria) {
}
