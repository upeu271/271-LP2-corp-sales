package pe.edu.upeu.sales.catalogo.producto.dto;

import org.springframework.data.domain.Page;
import java.util.List;

/**
 * Página de resultados con un JSON propio y estable. Se usa en vez de devolver Page<T> directamente:
 * PageImpl no está pensado para serializarse (Spring Data avisa en el log que su estructura JSON puede
 * cambiar entre versiones). Con este record el contrato con el frontend lo decidimos nosotros.
 *
 * @param content       elementos de esta página
 * @param page          número de página (empieza en 0)
 * @param size          tamaño de página pedido
 * @param totalElements total de elementos que cumplen el filtro (en todas las páginas)
 * @param totalPages    total de páginas
 * @param first         es la primera página
 * @param last          es la última página
 */
public record PaginaResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
                                boolean first, boolean last) {

    public static <T> PaginaResponse<T> de(Page<T> pagina) {
        return new PaginaResponse<>(pagina.getContent(), pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages(), pagina.isFirst(), pagina.isLast());
    }
}
