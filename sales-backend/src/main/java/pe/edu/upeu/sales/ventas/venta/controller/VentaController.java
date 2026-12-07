package pe.edu.upeu.sales.ventas.venta.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido;
import pe.edu.upeu.sales.ventas.venta.dto.VentaReporte;
import pe.edu.upeu.sales.ventas.venta.dto.VentaRequest;
import pe.edu.upeu.sales.ventas.venta.dto.VentaResponse;
import pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta;
import pe.edu.upeu.sales.ventas.venta.service.VentaService;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Ventas", description = "Registro y consulta de ventas (cabecera y detalle)")
@RestController
@RequestMapping("/api/v1/ventas")
@RequiredArgsConstructor
public class VentaController {
    private final VentaService ventaService;

    /**
     * Ejemplo: ?desde=2026-11-01&hasta=2026-11-30&estado=REGISTRADA (todos opcionales).
     * @DateTimeFormat(iso = DATE) exige yyyy-MM-dd; "2026-13-45" o "01/11/2026" responden 400.
     */
    @Operation(summary = "Lista las ventas (más recientes primero), con filtros opcionales por rango de fechas y estado")
    @ApiResponse(responseCode = "200", description = "Lista de ventas")
    @ApiResponse(responseCode = "400", description = "Fecha mal formada, estado desconocido o desde > hasta")
    @GetMapping
    public ResponseEntity<List<VentaResponse>> listar(
            @Parameter(description = "Estado de la venta: REGISTRADA o ANULADA")
            @RequestParam(required = false) EstadoVenta estado,
            @Parameter(description = "Primer día del rango (yyyy-MM-dd), inclusive")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @Parameter(description = "Último día del rango (yyyy-MM-dd), inclusive")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(ventaService.buscar(estado, desde, hasta));
    }

    @Operation(summary = "Reporte de ventas REGISTRADAS en un rango: total vendido, cantidad y ticket promedio")
    @ApiResponse(responseCode = "200", description = "Reporte del rango")
    @ApiResponse(responseCode = "400", description = "Falta una fecha, está mal formada o desde > hasta")
    @GetMapping("/reporte")
    public ResponseEntity<VentaReporte> reporte(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(ventaService.reporte(desde, hasta));
    }

    @Operation(summary = "Ranking de productos más vendidos (en unidades) de las ventas REGISTRADAS")
    @ApiResponse(responseCode = "200", description = "Ranking, del más vendido al menos vendido")
    @ApiResponse(responseCode = "400", description = "Fecha mal formada, desde > hasta o límite fuera de 1..50")
    @GetMapping("/top-productos")
    public ResponseEntity<List<ProductoVendido>> topProductos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @Parameter(description = "Cuántos productos devolver (1 a 50)")
            @RequestParam(defaultValue = "5")
            @Min(value = 1, message = "El límite debe ser al menos 1")
            @Max(value = 50, message = "El límite no puede ser mayor que 50") int limite) {
        return ResponseEntity.ok(ventaService.topProductos(desde, hasta, limite));
    }

    @Operation(summary = "Consulta una venta por id, con sus detalles")
    @ApiResponse(responseCode = "200", description = "Venta encontrada")
    @ApiResponse(responseCode = "404", description = "No existe una venta con ese id")
    @GetMapping("/{id}")
    public ResponseEntity<VentaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.obtener(id));
    }

    @Operation(summary = "Registra una venta con sus detalles y descuenta el stock (todo o nada)")
    @ApiResponse(responseCode = "201", description = "Venta registrada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos (sin detalles, cantidad <= 0...)")
    @ApiResponse(responseCode = "404", description = "Algún producto no existe")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente; no se registra nada")
    @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    @ApiResponse(responseCode = "403", description = "El rol del usuario no puede registrar ventas")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VentaResponse crear(@Valid @RequestBody VentaRequest request, Authentication authentication) {
        // Spring inyecta la autenticación construida a partir del JWT; getName() = claim "sub" (username).
        return ventaService.crear(request, authentication.getName());
    }

    /**
     * PATCH porque es un cambio parcial del recurso (solo el estado), no un reemplazo (PUT) ni un
     * borrado (DELETE): la venta anulada sigue existiendo como historial. Sin cuerpo.
     */
    @Operation(summary = "Anula una venta registrada y repone el stock de sus productos (todo o nada)")
    @ApiResponse(responseCode = "200", description = "Venta anulada (estado ANULADA)")
    @ApiResponse(responseCode = "404", description = "No existe una venta con ese id")
    @ApiResponse(responseCode = "409", description = "La venta ya estaba anulada; no se repone nada")
    @ApiResponse(responseCode = "403", description = "Solo SUPERVISOR o ADMIN pueden anular")
    @PatchMapping("/{id}/anular")
    public ResponseEntity<VentaResponse> anular(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.anular(id));
    }
}
