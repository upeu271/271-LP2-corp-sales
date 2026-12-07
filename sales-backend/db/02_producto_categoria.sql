-- Semana 3: todo producto pertenece a una categoría.
-- La relación @ManyToOne(optional = false) de Producto se refuerza en la base de datos:
-- ID_CATEGORIA pasa a ser obligatoria (la FK FK_PRODUCTOS_CATEGORIA ya existía desde 01_catalogo.sql).
ALTER SESSION SET CONTAINER = FREEPDB1;

ALTER TABLE SALES_APP.PRODUCTOS MODIFY (ID_CATEGORIA NOT NULL);

-- Una categoría sin productos, para probar que sí se puede eliminar (DELETE -> 204).
INSERT INTO SALES_APP.CATEGORIAS (NOMBRE, DESCRIPCION) VALUES ('Lácteos', 'Leche, yogurt y quesos');

-- Más productos de ejemplo, repartidos entre las categorías existentes.
INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Jugo de naranja 1 L', 5.40, 45, 1);
INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Azúcar rubia 1 kg', 4.20, 80, 2);
INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Lejía 1 L', 3.50, 50, 3);

COMMIT;
