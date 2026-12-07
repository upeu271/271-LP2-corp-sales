import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { AuthService } from './auth-service';
import { TokenResponse } from './auth.model';
import { jwtDePrueba } from './testing/auth-falso';

const API = environment.apiBaseUrl;

function respuesta(
  access: string,
  refresh = jwtDePrueba({ tipo: 'refresh' }, 28800),
): TokenResponse {
  return {
    accessToken: access,
    tokenType: 'Bearer',
    expiresIn: 900,
    refreshToken: refresh,
    usuario: {
      id: 3,
      username: 'vendedor',
      email: 'vendedor@minimarket.pe',
      nombre: 'Valeria Vendedora',
      activo: true,
      roles: ['VENDEDOR'],
    },
  };
}

describe('AuthService', () => {
  let httpMock: HttpTestingController;

  function crear(): AuthService {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    httpMock = TestBed.inject(HttpTestingController);
    return TestBed.inject(AuthService);
  }

  beforeEach(() => sessionStorage.clear());
  afterEach(() => httpMock.verify());

  it('arranca sin sesión', () => {
    const auth = crear();
    expect(auth.autenticado()).toBe(false);
    expect(auth.usuario()).toBeNull();
    expect(auth.roles()).toEqual([]);
  });

  it('login hace POST /auth/login, guarda los tokens y expone usuario y roles (de los claims)', () => {
    const auth = crear();
    const access = jwtDePrueba({ sub: 'vendedor', roles: ['VENDEDOR'] });
    let nombre = '';
    auth
      .login({ username: 'vendedor', password: 'vende123' })
      .subscribe((u) => (nombre = u.nombre));

    const req = httpMock.expectOne(`${API}/api/v1/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ username: 'vendedor', password: 'vende123' });
    req.flush(respuesta(access));

    expect(nombre).toBe('Valeria Vendedora');
    expect(auth.autenticado()).toBe(true);
    expect(auth.accessToken()).toBe(access);
    expect(auth.roles()).toEqual(['VENDEDOR']);
    expect(auth.tieneRol('SUPERVISOR', 'ADMIN')).toBe(false);
    expect(auth.tieneRol('VENDEDOR')).toBe(true);
    expect(sessionStorage.getItem('sales.accessToken')).toBe(access);
    expect(sessionStorage.getItem('sales.refreshToken')).not.toBeNull();
  });

  it('restaura la sesión al recargar (lee sessionStorage al crearse)', () => {
    const access = jwtDePrueba({ sub: 'supervisor', roles: ['SUPERVISOR', 'VENDEDOR'] });
    sessionStorage.setItem('sales.accessToken', access);
    sessionStorage.setItem('sales.refreshToken', jwtDePrueba({ tipo: 'refresh' }, 28800));

    const auth = crear();
    expect(auth.autenticado()).toBe(true);
    expect(auth.usuario()?.username).toBe('supervisor');
    expect(auth.accessTokenVencido()).toBe(false);
  });

  it('con el access vencido pero el refresh vigente, restaura y marca el access como vencido', () => {
    sessionStorage.setItem('sales.accessToken', jwtDePrueba({}, -60));
    sessionStorage.setItem('sales.refreshToken', jwtDePrueba({ tipo: 'refresh' }, 28800));
    const auth = crear();
    expect(auth.autenticado()).toBe(true);
    expect(auth.accessTokenVencido()).toBe(true);
    expect(auth.puedeRefrescar()).toBe(true);
  });

  it('NO restaura si el refreshToken venció: borra el almacenamiento', () => {
    sessionStorage.setItem('sales.accessToken', jwtDePrueba({}, -60));
    sessionStorage.setItem('sales.refreshToken', jwtDePrueba({ tipo: 'refresh' }, -1));
    const auth = crear();
    expect(auth.autenticado()).toBe(false);
    expect(sessionStorage.getItem('sales.refreshToken')).toBeNull();
  });

  it('refrescar comparte UNA sola petición entre llamadas simultáneas', () => {
    const refresh = jwtDePrueba({ tipo: 'refresh' }, 28800);
    sessionStorage.setItem('sales.accessToken', jwtDePrueba({}, -60));
    sessionStorage.setItem('sales.refreshToken', refresh);
    const auth = crear();
    const nuevo = jwtDePrueba({ sub: 'vendedor' }, 900);
    const recibidos: string[] = [];

    auth.refrescar().subscribe((t) => recibidos.push(t));
    auth.refrescar().subscribe((t) => recibidos.push(t));
    auth.refrescar().subscribe((t) => recibidos.push(t));

    const req = httpMock.expectOne(`${API}/api/v1/auth/refresh`); // falla si hubiera 2 o 3
    expect(req.request.body).toEqual({ refreshToken: refresh });
    req.flush(respuesta(nuevo));

    expect(recibidos).toEqual([nuevo, nuevo, nuevo]);
    expect(auth.accessToken()).toBe(nuevo);
    expect(sessionStorage.getItem('sales.accessToken')).toBe(nuevo);

    // Terminada la anterior, una nueva renovación vuelve a llamar al backend.
    auth.refrescar().subscribe();
    httpMock.expectOne(`${API}/api/v1/auth/refresh`).flush(respuesta(nuevo));
  });

  it('logout borra la sesión y navega a /login con returnUrl', () => {
    sessionStorage.setItem('sales.accessToken', jwtDePrueba());
    sessionStorage.setItem('sales.refreshToken', jwtDePrueba({ tipo: 'refresh' }, 28800));
    const auth = crear();
    const navegar = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    auth.logout('/ventas/7');

    expect(auth.autenticado()).toBe(false);
    expect(sessionStorage.getItem('sales.accessToken')).toBeNull();
    expect(sessionStorage.getItem('sales.refreshToken')).toBeNull();
    expect(navegar).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/ventas/7' } });
  });
});
