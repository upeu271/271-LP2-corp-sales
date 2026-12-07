/**
 * API pública del catálogo para otros módulos: ProductoService es la única forma en que, por ejemplo,
 * el módulo ventas puede leer productos o descontar stock. Nunca accede a ProductoRepository ni a la
 * entidad Producto (esos paquetes siguen siendo internos del módulo catalogo).
 */
@org.springframework.modulith.NamedInterface("producto-service")
package pe.edu.upeu.sales.catalogo.producto.service;
