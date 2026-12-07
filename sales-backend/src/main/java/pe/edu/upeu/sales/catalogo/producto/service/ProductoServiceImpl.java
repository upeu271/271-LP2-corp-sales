package pe.edu.upeu.sales.catalogo.producto.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import pe.edu.upeu.sales.catalogo.categoria.entity.Categoria;
import pe.edu.upeu.sales.catalogo.categoria.repository.CategoriaRepository;
import pe.edu.upeu.sales.catalogo.producto.dto.PaginaResponse;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.entity.Producto;
import pe.edu.upeu.sales.catalogo.producto.mapper.ProductoMapper;
import pe.edu.upeu.sales.catalogo.producto.repository.ProductoRepository;
import pe.edu.upeu.sales.exception.ConflictException;
import pe.edu.upeu.sales.exception.ResourceNotFoundException;
import pe.edu.upeu.sales.exception.StockInsuficienteException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {
    private static final Sort POR_ID = Sort.by("id");

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoMapper productoMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll(POR_ID).stream().map(productoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
        buscarCategoriaOFallar(categoriaId);   // 404 si la categoría no existe (y no una lista vacía engañosa)
        return productoRepository.findByCategoriaId(categoriaId, POR_ID).stream().map(productoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaResponse<ProductoResponse> buscar(String q, Long categoriaId, Pageable pageable) {
        boolean conTexto = StringUtils.hasText(q);   // q=null, q="" y q="   " significan "sin filtro"
        Page<Producto> pagina;
        if (categoriaId != null) {
            buscarCategoriaOFallar(categoriaId);
            pagina = conTexto
                    ? productoRepository.findByCategoriaIdAndNombreContainingIgnoreCase(categoriaId, q.trim(), pageable)
                    : productoRepository.findByCategoriaId(categoriaId, pageable);
        } else {
            pagina = conTexto
                    ? productoRepository.findByNombreContainingIgnoreCase(q.trim(), pageable)
                    : productoRepository.findAll(pageable);
        }
        // Page.map convierte cada entidad a DTO y conserva número de página, totales, etc.
        return PaginaResponse.de(pagina.map(productoMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarStockBajo(int umbral) {
        return productoRepository.buscarStockBajo(umbral).stream().map(productoMapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return productoMapper.toResponse(buscarOFallar(id));
    }

    @Override
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Producto producto = productoMapper.toEntity(request);
        producto.setCategoria(buscarCategoriaOFallar(request.categoriaId()));
        producto = productoRepository.save(producto);
        log.info("Producto creado id={} nombre={} categoriaId={}",
                producto.getId(), producto.getNombre(), request.categoriaId());
        return productoMapper.toResponse(producto);
    }

    @Override
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarOFallar(id);
        Categoria categoria = buscarCategoriaOFallar(request.categoriaId());
        productoMapper.actualizar(request, producto);
        producto.setCategoria(categoria);
        return productoMapper.toResponse(productoRepository.save(producto));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarOFallar(id);
        try {
            productoRepository.delete(producto);
            // flush() envía el DELETE ahora y no al hacer commit: si la FK de DETALLE_VENTAS lo impide,
            // el error ocurre aquí dentro (y el log de abajo no miente diciendo "eliminado").
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // Catálogo no consulta el módulo ventas (dependería de él): la FK de Oracle es quien avisa.
            throw new ConflictException("No se puede eliminar el producto '" + producto.getNombre()
                    + "' porque tiene ventas registradas");
        }
        log.info("Producto eliminado id={}", id);
    }

    /**
     * Sin save(): el producto está "managed" dentro de la transacción y Hibernate hace el UPDATE
     * al hacer commit (dirty checking). Si la transacción termina en rollback, el UPDATE nunca se confirma.
     */
    @Override
    @Transactional
    public void descontarStock(Long id, Integer cantidad) {
        Producto producto = buscarOFallar(id);
        if (producto.getStock() < cantidad) {
            throw new StockInsuficienteException("Stock insuficiente para " + producto.getNombre()
                    + ": disponible " + producto.getStock() + ", solicitado " + cantidad);
        }
        producto.setStock(producto.getStock() - cantidad);
        log.debug("Stock descontado productoId={} cantidad={} nuevoStock={}", id, cantidad, producto.getStock());
    }

    /**
     * Igual que descontarStock: sin save(). El producto está "managed" dentro de la transacción y
     * Hibernate envía el UPDATE al hacer commit (dirty checking). Propagación REQUIRED: si la llama
     * VentaServiceImpl.anular, se une a su transacción y todo se confirma o se deshace junto.
     */
    @Override
    @Transactional
    public void reponerStock(Long id, Integer cantidad) {
        Producto producto = buscarOFallar(id);
        producto.setStock(producto.getStock() + cantidad);
        log.debug("Stock repuesto productoId={} cantidad={} nuevoStock={}", id, cantidad, producto.getStock());
    }

    private Producto buscarOFallar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
    }

    private Categoria buscarCategoriaOFallar(Long categoriaId) {
        return categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + categoriaId));
    }
}
