import { expect, test } from '@playwright/test';
import { iniciarSesion } from './utilidades';

test.describe('Acceso denegado por rol', () => {
  test('un VENDEDOR no entra al reporte ni a crear productos', async ({ page }) => {
    await iniciarSesion(page, 'vendedor');

    // Escribir la URL a mano: el rolGuard lo manda a /sin-permiso (el menú ni siquiera la muestra).
    await page.goto('/ventas/reporte');
    await expect(page).toHaveURL('/sin-permiso');
    await expect(page.getByRole('heading', { name: 'No tienes permiso' })).toBeVisible();

    await page.goto('/catalogo/productos');
    await expect(page.getByRole('heading', { name: 'Productos' })).toBeVisible();
    await expect(page.getByRole('link', { name: 'Nuevo producto' })).toHaveCount(0);

    await page.goto('/catalogo/productos/nuevo');
    await expect(page).toHaveURL('/sin-permiso');
  });

  test('un SUPERVISOR sí ve el reporte', async ({ page }) => {
    await iniciarSesion(page, 'supervisor', '/ventas/reporte');
    await expect(page.getByRole('heading', { name: 'Reporte de ventas' })).toBeVisible();
  });
});
