import { expect, test } from '@playwright/test';
import { iniciarSesion } from './utilidades';

test.describe('Inicio y cierre de sesión', () => {
  test('sin sesión, una ruta protegida lleva al login y luego vuelve a ella', async ({ page }) => {
    await page.goto('/ventas');
    await expect(page).toHaveURL('/login?returnUrl=%2Fventas');
    await expect(page.getByRole('heading', { name: 'Sistema de Ventas' })).toBeVisible();

    await page.getByLabel('Usuario o correo').fill('vendedor');
    await page.getByLabel('Contraseña', { exact: true }).fill('vende123');
    await page.getByRole('button', { name: 'Ingresar' }).click();

    await expect(page).toHaveURL('/ventas');
    await expect(page.getByText('Valeria Vendedora', { exact: true })).toBeVisible();
  });

  test('credenciales incorrectas muestran el mensaje del backend', async ({ page }) => {
    await page.goto('/login');
    await page.getByLabel('Usuario o correo').fill('vendedor');
    await page.getByLabel('Contraseña', { exact: true }).fill('clave-equivocada');
    await page.getByRole('button', { name: 'Ingresar' }).click();

    await expect(page.getByRole('alert')).toHaveText('Usuario o contraseña incorrectos');
    await expect(page).toHaveURL(/\/login/);
  });

  test('el menú depende del rol', async ({ page }) => {
    const menu = page.getByRole('navigation', { name: 'Menú principal' });

    await iniciarSesion(page, 'vendedor');
    await expect(menu.getByRole('link', { name: 'Ventas', exact: true })).toBeVisible();
    await expect(menu.getByRole('link', { name: 'Reporte de ventas' })).toHaveCount(0);

    await page.getByRole('button', { name: 'Salir' }).click();
    await iniciarSesion(page, 'supervisor');
    await expect(menu.getByRole('link', { name: 'Reporte de ventas' })).toBeVisible();
  });

  test('cerrar sesión borra los tokens y vuelve a pedir login', async ({ page }) => {
    await iniciarSesion(page, 'admin');
    expect(await page.evaluate(() => sessionStorage.getItem('sales.accessToken'))).not.toBeNull();

    await page.getByRole('button', { name: 'Salir' }).click();

    await expect(page).toHaveURL('/login');
    expect(await page.evaluate(() => sessionStorage.getItem('sales.accessToken'))).toBeNull();
    await page.goto('/catalogo/productos');
    await expect(page).toHaveURL(/\/login\?returnUrl=/);
  });
});
