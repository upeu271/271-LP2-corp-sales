-- Semana 10: cada venta guarda QUIÉN la registró (el username que viene en el token, claim "sub").
-- Se guarda el username como texto ("foto", igual que NOMBRE_PRODUCTO en el detalle) y sin FK a
-- USUARIOS: ventas y seguridad son módulos distintos y la venta debe seguir legible aunque el
-- usuario se desactive.
ALTER SESSION SET CONTAINER = FREEPDB1;

-- 1) La columna se agrega como opcional porque ya hay ventas registradas...
ALTER TABLE SALES_APP.VENTAS ADD VENDEDOR VARCHAR2(50 CHAR);

-- 2) ...se completan las ventas de ejemplo de la semana 5...
UPDATE SALES_APP.VENTAS SET VENDEDOR = 'vendedor'   WHERE ID IN (1, 2, 4, 6);
UPDATE SALES_APP.VENTAS SET VENDEDOR = 'supervisor' WHERE ID IN (3, 5);
UPDATE SALES_APP.VENTAS SET VENDEDOR = 'vendedor'   WHERE VENDEDOR IS NULL;

-- 3) ...y recién entonces se vuelve obligatoria.
ALTER TABLE SALES_APP.VENTAS MODIFY VENDEDOR NOT NULL;

CREATE INDEX SALES_APP.IX_VENTAS_VENDEDOR ON SALES_APP.VENTAS (VENDEDOR);

COMMIT;
