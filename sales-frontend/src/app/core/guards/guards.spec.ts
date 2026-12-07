import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { Component } from '@angular/core';
import { AuthService } from '../auth/auth-service';
import { SOLO_ADMIN, SUPERVISOR_O_ADMIN } from '../auth/auth.model';
import { AuthFalso, proveerAuthFalso } from '../auth/testing/auth-falso';
import { authGuard } from './auth-guard';
import { rolGuard } from './rol-guard';

@Component({ template: '' })
class Pagina {}

/** Mismo esquema que app.routes.ts, con páginas vacías. */
const rutas = [
  { path: 'login', component: Pagina },
  {
    path: '',
    canActivate: [authGuard],
    canActivateChild: [rolGuard],
    children: [
      { path: 'inicio', component: Pagina },
      { path: 'sin-permiso', component: Pagina },
      { path: 'ventas/reporte', component: Pagina, data: { roles: SUPERVISOR_O_ADMIN } },
      { path: 'catalogo/productos/nuevo', component: Pagina, data: { roles: SOLO_ADMIN } },
    ],
  },
];

describe('authGuard y rolGuard', () => {
  let router: Router;
  let auth: AuthFalso;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideRouter(rutas), proveerAuthFalso(null)] });
    router = TestBed.inject(Router);
    auth = TestBed.inject(AuthService) as unknown as AuthFalso;
  });

  it('sin sesión manda a /login con el returnUrl de la pantalla pedida', async () => {
    await router.navigateByUrl('/ventas/reporte?desde=2026-12-01');
    expect(router.url).toBe('/login?returnUrl=%2Fventas%2Freporte%3Fdesde%3D2026-12-01');
  });

  it('con sesión y sin data.roles deja pasar', async () => {
    auth.comoUsuario(['VENDEDOR']);
    await router.navigateByUrl('/inicio');
    expect(router.url).toBe('/inicio');
  });

  it('VENDEDOR en /ventas/reporte -> /sin-permiso', async () => {
    auth.comoUsuario(['VENDEDOR']);
    await router.navigateByUrl('/ventas/reporte');
    expect(router.url).toBe('/sin-permiso');
  });

  it('SUPERVISOR entra al reporte pero no a crear productos (solo ADMIN)', async () => {
    auth.comoUsuario(['SUPERVISOR', 'VENDEDOR']);
    await router.navigateByUrl('/ventas/reporte');
    expect(router.url).toBe('/ventas/reporte');
    await router.navigateByUrl('/catalogo/productos/nuevo');
    expect(router.url).toBe('/sin-permiso');
  });

  it('ADMIN entra a todo', async () => {
    auth.comoUsuario(['ADMIN']);
    await router.navigateByUrl('/catalogo/productos/nuevo');
    expect(router.url).toBe('/catalogo/productos/nuevo');
  });
});
