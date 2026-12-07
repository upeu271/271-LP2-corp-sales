package pe.edu.upeu.sales.catalogo.producto.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sales.catalogo.producto.dto.PaginaResponse;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.service.ProductoService;
import java.util.List;

@Tag(name = "Productos", description = "CRUD del catálogo de productos")
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {
    private final ProductoService productoService;

    /**
     * Ejemplos: ?page=0&size=5&sort=precio,desc · ?q=agua · ?categoriaId=1&sort=nombre
     * Spring arma el Pageable con los parámetros page, size y sort (sort se puede repetir:
     * &sort=stock,asc&sort=nombre). Si no vienen, usa @PageableDefault.
     */
    @Operation(summary = "Consulta paginada de productos, con búsqueda por nombre y filtro por categoría")
    @ApiResponse(responseCode = "200", description = "Página de productos")
    @ApiResponse(responseCode = "400", description = "Parámetro inválido (p. ej. sort por un campo que no existe)")
    @ApiResponse(responseCode = "404", description = "Se filtró por una categoría que no existe")
    @GetMapping
    public ResponseEntity<PaginaResponse<ProductoResponse>> listar(
            @Parameter(description = "Texto a buscar en el nombre (sin distinguir mayúsculas)")
            @RequestParam(required = false) String q,
            @Parameter(description = "Id de la categoría para filtrar (opcional)")
            @RequestParam(required = false) Long categoriaId,
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(productoService.buscar(q, categoriaId, pageable));
    }

    /**
     * El umbral por defecto sale de application.yml (sales.inventario.umbral-stock-bajo) y se puede
     * cambiar en cada petición con ?umbral=. @PositiveOrZero se valida sobre el parámetro mismo.
     */
    @Operation(summary = "Lista los productos con stock bajo (stock <= umbral), del más urgente al menos urgente")
    @ApiResponse(responseCode = "200", description = "Productos por reponer")
    @ApiResponse(responseCode = "400", description = "Umbral negativo o no numérico")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoResponse>> stockBajo(
            @Parameter(description = "Stock máximo para considerarlo bajo")
            @RequestParam(defaultValue = "${sales.inventario.umbral-stock-bajo:10}")
            @PositiveOrZero(message = "El umbral no puede ser negativo") int umbral) {
        return ResponseEntity.ok(productoService.listarStockBajo(umbral));
    }

    @Operation(summary = "Consulta un producto por id")
    @ApiResponse(responseCode = "200", description = "Producto encontrado")
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtener(id));
    }

    @Operation(summary = "Registra un producto nuevo")
    @ApiResponse(responseCode = "201", description = "Producto creado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "La categoría indicada no existe")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return productoService.crear(request);
    }

    @Operation(summary = "Actualiza un producto existente")
    @ApiResponse(responseCode = "200", description = "Producto actualizado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "No existe el producto o la categoría indicada")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable Long id,
                                                       @Valid @RequestBody ProductoRequest request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    @Operation(summary = "Elimina un producto")
    @ApiResponse(responseCode = "204", description = "Producto eliminado")
    @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
    @ApiResponse(responseCode = "409", description = "El producto tiene ventas registradas")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
    }
}
