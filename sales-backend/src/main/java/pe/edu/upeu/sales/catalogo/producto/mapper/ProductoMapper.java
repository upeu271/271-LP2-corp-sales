package pe.edu.upeu.sales.catalogo.producto.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import pe.edu.upeu.sales.catalogo.categoria.mapper.CategoriaMapper;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoRequest;
import pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse;
import pe.edu.upeu.sales.catalogo.producto.entity.Producto;

/**
 * MapStruct genera la implementación en tiempo de compilación
 * (target/generated-sources/annotations/.../ProductoMapperImpl.java) y la registra como bean de Spring.
 * uses = CategoriaMapper: para convertir Producto.categoria (entidad) en CategoriaResumen usa
 * CategoriaMapper.toResumen(...).
 */
@Mapper(componentModel = "spring", uses = CategoriaMapper.class)
public interface ProductoMapper {

    /** La categoría no sale del request (solo trae categoriaId): el service la busca y la asigna. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    Producto toEntity(ProductoRequest request);

    ProductoResponse toResponse(Producto producto);

    /** Copia los datos del request sobre una entidad ya cargada (se usa al actualizar). */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    void actualizar(ProductoRequest request, @MappingTarget Producto producto);
}
