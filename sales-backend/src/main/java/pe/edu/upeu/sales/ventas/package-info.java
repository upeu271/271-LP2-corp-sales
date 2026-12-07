/**
 * Módulo de ventas (operación cabecera–detalle).
 * Declara explícitamente de qué puede depender: solo de la API pública de producto en el catálogo
 * (ProductoService y sus DTO) y de las excepciones comunes. Si alguien importa ProductoRepository o la
 * entidad Producto desde aquí, ModularityTests falla.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Ventas",
        allowedDependencies = {"catalogo :: producto-service", "catalogo :: producto-dto", "exception"})
package pe.edu.upeu.sales.ventas;
