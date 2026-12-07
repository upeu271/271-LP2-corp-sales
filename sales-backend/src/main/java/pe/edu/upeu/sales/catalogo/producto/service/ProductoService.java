package pe.edu.upeu.sales.catalogo.producto.service;

import org.springframework.data.domain.Pageable;
import pe.edu.upeu.sales.catalogo.producto.dto.PaginaResponse;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import java.util.List;

public interface ProductoService {
    List<ProductoResponse> listar();
    ProductoResponse obtener(Long id);
    ProductoResponse crear(ProductoRequest request);
    ProductoResponse actualizar(Long id, ProductoRequest request);
    void eliminar(Long id);
    List<ProductoResponse> listarPorCategoria(Long categoriaId);

    /**
     * Consulta paginada y ordenada (semana 5). q y categoriaId son filtros opcionales y se combinan.
     * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si categoriaId no existe (404)
     */
    PaginaResponse<ProductoResponse> buscar(String q, Long categoriaId, Pageable pageable);

    /** Productos con stock menor o igual al umbral, del más urgente al menos urgente. */
    List<ProductoResponse> listarStockBajo(int umbral);

    /**
     * Resta unidades del stock. Lo usa el módulo ventas.
     * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si el producto no existe (404)
     * @throws pe.edu.upeu.sales.exception.StockInsuficienteException si no alcanza el stock (409)
     */
    void descontarStock(Long id, Integer cantidad);

    /**
     * Devuelve unidades al stock (semana 9). Lo usa el módulo ventas al anular una venta.
     * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si el producto no existe (404)
     */
    void reponerStock(Long id, Integer cantidad);
}
