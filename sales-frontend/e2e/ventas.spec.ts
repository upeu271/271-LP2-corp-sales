import { expect, test } from '@playwright/test';
import { Api, iniciarSesion, urlApi } from './utilidades';

/** Gaseosa 1.5 L (db/02_producto_categoria.sql). */
const GASEOSA = { id: 2, nombre: 'Gaseosa 1.5 L' };

test.describe('Registrar ventas', () => {
  let supervisor: Api;
  const ventasCreadas: number[] = [];

  test.beforeEach(async ({ request, baseURL }) => {
    supervisor = await Api.comoUsuario(request, urlApi(baseURL!), 'supervisor');
  });

  // Limpieza: anular repone el stock, así la BD queda con el mismo stock que antes de la prueba.
  test.afterEach(async () => {
    for (const id of ventasCreadas.splice(0)) {
      await supervisor.anularVenta(id);
    }
  });

  async function elegirProducto(
    page: import('@playwright/test').Page,
    texto: string,
    nombre: string,
  ) {
    await page.getByLabel('Producto', { exact: true }).fill(texto);
    await page.getByRole('option', { name: new RegExp(nombre) }).click();
  }

  test('un VENDEDOR registra una venta y el stock baja', async ({ page }) => {
    const stockAntes = await supervisor.stock(GASEOSA.id);
    await iniciarSesion(page, 'vendedor', '/ventas/nueva');

    await elegirProducto(page, 'Gaseosa', GASEOSA.nombre);
    await page.getByLabel('Cantidad').fill('2');
    await expect(page.getByText('S/ 13.80').first()).toBeVisible(); // subtotal y total referencial
    await page.getByRole('button', { name: 'Registrar venta' }).click();

    await expect(page).toHaveURL(/\/ventas\/\d+$/);
    const ventaId = Number(page.url().split('/').pop());
    ventasCreadas.push(ventaId);
    await expect(page.getByText(`Venta N.º ${ventaId} registrada.`)).toBeVisible(); // snackbar
    await expect(page.getByRole('heading', { name: `Venta N.º ${ventaId}` })).toBeVisible();
    await expect(page.getByText('REGISTRADA', { exact: true })).toBeVisible();
    await expect(page.getByRole('cell', { name: GASEOSA.nombre })).toBeVisible();

    expect(await supervisor.stock(GASEOSA.id)).toBe(stockAntes - 2);
  });

  test('pedir más que el stock muestra el 409 del backend y no registra nada', async ({ page }) => {
    const stockAntes = await supervisor.stock(GASEOSA.id);
    await iniciarSesion(page, 'vendedor', '/ventas/nueva');

    await elegirProducto(page, 'Gaseosa', GASEOSA.nombre);
    await page.getByLabel('Cantidad').fill(String(stockAntes + 1));
    // El formulario avisa, pero deja enviar: el backend es quien decide (otro vendedor pudo vender antes).
    await expect(page.getByText(`Solo hay ${stockAntes} en stock.`)).toBeVisible();

    const respuesta = page.waitForResponse(
      (r) => r.url().endsWith('/api/v1/ventas') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Registrar venta' }).click();
    expect((await respuesta).status()).toBe(409);

    await expect(page.getByRole('alert')).toHaveText(
      `Stock insuficiente para ${GASEOSA.nombre}: disponible ${stockAntes}, solicitado ${stockAntes + 1}`,
    );
    await expect(page).toHaveURL('/ventas/nueva');
    expect(await supervisor.stock(GASEOSA.id)).toBe(stockAntes);
  });
});
