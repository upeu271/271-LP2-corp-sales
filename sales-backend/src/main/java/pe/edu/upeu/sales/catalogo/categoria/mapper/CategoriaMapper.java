package pe.edu.upeu.sales.catalogo.categoria.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaRequest;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse;
import pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResumen;
import pe.edu.upeu.sales.catalogo.categoria.entity.Categoria;

@Mapper(componentModel = "spring")
public interface CategoriaMapper {

    @Mapping(target = "id", ignore = true)
    Categoria toEntity(CategoriaRequest request);

    CategoriaResponse toResponse(Categoria categoria);

    /** La usa ProductoMapper (uses = CategoriaMapper.class) para anidar la categoría en el producto. */
    CategoriaResumen toResumen(Categoria categoria);

    @Mapping(target = "id", ignore = true)
    void actualizar(CategoriaRequest request, @MappingTarget Categoria categoria);
}
