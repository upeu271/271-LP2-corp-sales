package pe.edu.upeu.sales.catalogo.producto.service;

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
     * Resta unidades del stock. Lo usa el módulo ventas.
     * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si el producto no existe (404)
     * @throws pe.edu.upeu.sales.exception.StockInsuficienteException si no alcanza el stock (409)
     */
    void descontarStock(Long id, Integer cantidad);
}
