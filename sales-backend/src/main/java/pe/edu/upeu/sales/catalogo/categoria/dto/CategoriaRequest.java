package pe.edu.upeu.sales.catalogo.categoria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos que el cliente envía para registrar o actualizar una categoría. */
public record CategoriaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no debe superar los 80 caracteres")
        String nombre,

        @Size(max = 200, message = "La descripción no debe superar los 200 caracteres")
        String descripcion) {
}
