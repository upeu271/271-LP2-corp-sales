import AxeBuilder from '@axe-core/playwright';
import { Page, expect, test } from '@playwright/test';
import { iniciarSesion } from './utilidades';

/**
 * Revisión automática de accesibilidad con axe-core: reglas WCAG 2.1 A/AA (etiquetas de los campos,
 * contraste de colores, nombres de botones y enlaces, idioma...) y buenas prácticas (un <h1> y un <main>
 * por página, todo el contenido dentro de regiones). No reemplaza probar con teclado y con un lector de
 * pantalla, pero detecta los errores más comunes en segundos.
 *
 * expect.soft: si una pantalla falla, la prueba sigue y al final se ven TODAS las violaciones.
 */
async function revisar(page: Page, pantalla: string) {
  const resultado = await new AxeBuilder({ page })
    .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'best-practice'])
    .analyze();
  const resumen = resultado.violations.map(
    (v) =>
      `${v.id} (${v.impact}): ${v.help} -> ${v.nodes.map((n) => n.target.join(' ')).join(' | ')}`,
  );
  expect.soft(resumen, `violaciones de accesibilidad en ${pantalla}`).toEqual([]);
}

test.describe('Accesibilidad (axe-core)', () => {
  test('login, también con el mensaje de error', async ({ page }) => {
    await page.goto('/login');
    await expect(page.getByRole('button', { name: 'Ingresar' })).toBeVisible();
    await revisar(page, 'login');

    await page.getByRole('button', { name: 'Ingresar' }).click(); // campos vacíos -> mat-error
    await page.getByLabel('Usuario o correo').fill('vendedor');
    // Enviar con Enter (teclado) y no con clic: tras un clic, el ripple y el "hover" del botón aclaran su
    // fondo unos milisegundos (contraste 4.05:1) y axe lo reporta aunque el color en reposo cumpla 4.5:1.
    await page.getByLabel('Contraseña', { exact: true }).fill('mala');
    await page.getByLabel('Contraseña', { exact: true }).press('Enter');
    await expect(page.getByRole('alert')).toBeVisible();
    await revisar(page, 'login con error');
  });

  test('inicio, productos y nueva venta (VENDEDOR)', async ({ page }) => {
    await iniciarSesion(page, 'vendedor');
    await revisar(page, 'inicio');

    await page.goto('/catalogo/productos');
    await expect(page.getByRole('cell').first()).toBeVisible();
    await revisar(page, 'productos');

    await page.goto('/ventas/nueva');
    await page.getByRole('button', { name: 'Registrar venta' }).click(); // muestra los errores
    await expect(page.getByText('Elige un producto.')).toBeVisible();
    await revisar(page, 'nueva venta con errores');
  });

  test('ventas, detalle y reporte (SUPERVISOR)', async ({ page }) => {
    await iniciarSesion(page, 'supervisor', '/ventas');
    await expect(page.getByRole('cell').first()).toBeVisible();
    await revisar(page, 'ventas');

    await page.goto('/ventas/1');
    await expect(page.getByRole('heading', { name: 'Venta N.º 1' })).toBeVisible();
    await revisar(page, 'detalle de venta');

    await page.goto('/ventas/reporte');
    await expect(page.getByRole('heading', { name: 'Reporte de ventas' })).toBeVisible();
    await expect(page.getByRole('cell').first()).toBeVisible();
    await revisar(page, 'reporte');
  });

  test('catálogo de administración (ADMIN)', async ({ page }) => {
    await iniciarSesion(page, 'admin', '/catalogo/categorias');
    await expect(page.getByRole('cell').first()).toBeVisible();
    await revisar(page, 'categorías');

    await page.goto('/catalogo/productos/nuevo');
    await page.getByRole('button', { name: /Guardar|Registrar/ }).click();
    await revisar(page, 'nuevo producto con errores');
  });

  test('teclado: "Saltar al contenido" y el foco va al contenido al cambiar de página', async ({
    page,
  }) => {
    await iniciarSesion(page, 'vendedor');
    const idEnfocado = () => page.evaluate(() => document.activeElement?.id ?? '');

    await page.goto('/inicio'); // recarga: el foco empieza en <body>
    await expect(page.getByRole('heading', { name: /Bienvenido/ })).toBeVisible(); // Angular ya pintó
    await page.keyboard.press('Tab');
    await expect(page.getByRole('link', { name: 'Saltar al contenido' })).toBeFocused();
    await page.keyboard.press('Enter');
    expect(await idEnfocado()).toBe('contenido');

    await page
      .getByRole('navigation', { name: 'Menú principal' })
      .getByRole('link', { name: 'Productos' })
      .click();
    await expect(page.getByRole('heading', { name: 'Productos' })).toBeVisible();
    expect(await idEnfocado()).toBe('contenido');
    await expect(page.getByRole('link', { name: 'Productos', exact: true })).toHaveAttribute(
      'aria-current',
      'page',
    );
  });
});
