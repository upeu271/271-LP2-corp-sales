package pe.edu.upeu.sales.catalogo.producto.service;

import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import java.util.List;

public interface ProductoService {
    List<ProductoResponse> listar();
}
