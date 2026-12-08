import { APIRequestContext, Page, expect } from '@playwright/test';

/** Usuarios de sales-backend/db/05_seguridad.sql. */
export const USUARIOS = {
  admin: { clave: 'admin123', nombre: 'Ana Administradora' },
  supervisor: { clave: 'super123', nombre: 'Sergio Supervisor' },
  vendedor: { clave: 'vende123', nombre: 'Valeria Vendedora' },
} as const;
export type Usuario = keyof typeof USUARIOS;

/**
 * Dónde está la API para preparar o limpiar datos SIN pasar por la interfaz.
 * - Pila de producción (8088): el mismo origen (nginx reenvía /api).
 * - ng serve (4200): el backend de desarrollo (cámbialo con E2E_API_URL si usas otro puerto).
 */
export function urlApi(baseURL: string): string {
  return (
    process.env['E2E_API_URL'] ?? (baseURL.includes(':4200') ? 'http://localhost:8080' : baseURL)
  );
}

/** Inicia sesión por la pantalla de login, como lo haría una persona. */
export async function iniciarSesion(
  page: Page,
  usuario: Usuario,
  destino = '/inicio',
): Promise<void> {
  await page.goto(`/login?returnUrl=${encodeURIComponent(destino)}`);
  await page.getByLabel('Usuario o correo').fill(usuario);
  await page.getByLabel('Contraseña', { exact: true }).fill(USUARIOS[usuario].clave);
  await page.getByRole('button', { name: 'Ingresar' }).click();
  await expect(page).toHaveURL(destino);
  await expect(page.getByText(USUARIOS[usuario].nombre, { exact: true })).toBeVisible();
}

/** Cliente de la API con el token de un usuario (para preparar y limpiar datos). */
export class Api {
  private constructor(
    private readonly request: APIRequestContext,
    private readonly base: string,
    private readonly token: string,
  ) {}

  static async comoUsuario(
    request: APIRequestContext,
    base: string,
    usuario: Usuario,
  ): Promise<Api> {
    const respuesta = await request.post(`${base}/api/v1/auth/login`, {
      data: { username: usuario, password: USUARIOS[usuario].clave },
    });
    expect(respuesta.status(), 'login por API').toBe(200);
    return new Api(request, base, (await respuesta.json()).accessToken);
  }

  private get cabeceras() {
    return { Authorization: `Bearer ${this.token}` };
  }

  async stock(productoId: number): Promise<number> {
    const r = await this.request.get(`${this.base}/api/v1/productos/${productoId}`, {
      headers: this.cabeceras,
    });
    expect(r.ok()).toBeTruthy();
    return (await r.json()).stock;
  }

  /** Anula una venta (SUPERVISOR/ADMIN): repone el stock. */
  async anularVenta(ventaId: number): Promise<void> {
    const r = await this.request.patch(`${this.base}/api/v1/ventas/${ventaId}/anular`, {
      headers: this.cabeceras,
    });
    expect([200, 409]).toContain(r.status()); // 409 = ya estaba anulada
  }
}
