import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { AuthService } from '../auth/auth-service';
import { TokenResponse } from '../auth/auth.model';
import { jwtDePrueba } from '../auth/testing/auth-falso';
import {
  MENSAJE_SESION_EXPIRADA,
  MENSAJE_SIN_PERMISO,
  authInterceptor,
  rutaDelBackend,
} from './auth-interceptor';

const API = environment.apiBaseUrl;
const PRODUCTOS = `${API}/api/v1/productos`;
const REFRESH = `${API}/api/v1/auth/refresh`;

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let auth: AuthService;
  let navegar: ReturnType<typeof vi.spyOn>;
  const notificacion = { error: vi.fn(), exito: vi.fn() };
  const ACCESS = jwtDePrueba({ sub: 'vendedor' }, 900);
  const NUEVO = jwtDePrueba({ sub: 'vendedor', nombre: 'Renovado' }, 900);

  const tokens = (access: string): TokenResponse => ({
    accessToken: access,
    tokenType: 'Bearer',
    expiresIn: 900,
    refreshToken: jwtDePrueba({ tipo: 'refresh' }, 28800),
    usuario: {
      id: 3,
      username: 'vendedor',
      email: '',
      nombre: '',
      activo: true,
      roles: ['VENDEDOR'],
    },
  });
  const noAutorizado = { status: 401, statusText: 'Unauthorized' };

  /** Simula una sesión guardada (como tras un login) y arma el HttpClient con el interceptor. */
  async function iniciar(access = ACCESS): Promise<void> {
    sessionStorage.clear();
    sessionStorage.setItem('sales.accessToken', access);
    sessionStorage.setItem('sales.refreshToken', jwtDePrueba({ tipo: 'refresh' }, 28800));
    notificacion.error.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([{ path: '**', children: [] }]),
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
    const router = TestBed.inject(Router);
    await router.navigateByUrl('/ventas/7'); // pantalla "actual" para el returnUrl
    navegar = vi.spyOn(router, 'navigate').mockResolvedValue(true);
  }

  afterEach(() => httpMock.verify());

  it('agrega Authorization: Bearer a las peticiones a nuestra API', async () => {
    await iniciar();
    http.get(PRODUCTOS).subscribe();
    expect(httpMock.expectOne(PRODUCTOS).request.headers.get('Authorization')).toBe(
      `Bearer ${ACCESS}`,
    );
  });

  it('NO lo agrega en /auth/login, /auth/refresh ni a otros dominios', async () => {
    await iniciar();
    http.post(`${API}/api/v1/auth/login`, {}).subscribe();
    http.post(REFRESH, {}).subscribe();
    http.get('https://cdn.ejemplo.com/logo.json').subscribe();
    expect(
      httpMock.expectOne(`${API}/api/v1/auth/login`).request.headers.has('Authorization'),
    ).toBe(false);
    expect(httpMock.expectOne(REFRESH).request.headers.has('Authorization')).toBe(false);
    expect(
      httpMock.expectOne('https://cdn.ejemplo.com/logo.json').request.headers.has('Authorization'),
    ).toBe(false);
  });

  it('ante un 401 renueva con el refreshToken y reintenta con el token nuevo', async () => {
    await iniciar();
    const datos = vi.fn();
    http.get(PRODUCTOS).subscribe(datos);

    httpMock.expectOne(PRODUCTOS).flush({ status: 401 }, noAutorizado);
    httpMock.expectOne(REFRESH).flush(tokens(NUEVO));
    const reintento = httpMock.expectOne(PRODUCTOS);
    expect(reintento.request.headers.get('Authorization')).toBe(`Bearer ${NUEVO}`);
    reintento.flush({ content: [] });

    expect(datos).toHaveBeenCalledWith({ content: [] }); // el componente ni se enteró del 401
    expect(navegar).not.toHaveBeenCalled();
  });

  it('tres 401 simultáneos provocan UN solo refresh y tres reintentos', async () => {
    await iniciar();
    http.get(`${PRODUCTOS}?a`).subscribe();
    http.get(`${PRODUCTOS}?b`).subscribe();
    http.get(`${PRODUCTOS}?c`).subscribe();
    for (const q of ['a', 'b', 'c']) {
      httpMock.expectOne(`${PRODUCTOS}?${q}`).flush({}, noAutorizado);
    }
    httpMock.expectOne(REFRESH).flush(tokens(NUEVO)); // expectOne: falla si hubo más de uno
    for (const q of ['a', 'b', 'c']) {
      expect(httpMock.expectOne(`${PRODUCTOS}?${q}`).request.headers.get('Authorization')).toBe(
        `Bearer ${NUEVO}`,
      );
    }
  });

  it('si el refresh falla: cierra la sesión, avisa y va a /login?returnUrl=<pantalla actual>', async () => {
    await iniciar();
    const error = vi.fn();
    http.get(PRODUCTOS).subscribe({ error });

    httpMock.expectOne(PRODUCTOS).flush({}, noAutorizado);
    httpMock.expectOne(REFRESH).flush({ message: 'refreshToken inválido o vencido' }, noAutorizado);

    expect(error).toHaveBeenCalled();
    expect(auth.autenticado()).toBe(false);
    expect(sessionStorage.getItem('sales.refreshToken')).toBeNull();
    expect(notificacion.error).toHaveBeenCalledWith(MENSAJE_SESION_EXPIRADA);
    expect(navegar).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/ventas/7' } });
  });

  it('reintenta UNA sola vez: si el reintento también da 401, cierra la sesión', async () => {
    await iniciar();
    http.get(PRODUCTOS).subscribe({ error: () => undefined });
    httpMock.expectOne(PRODUCTOS).flush({}, noAutorizado);
    httpMock.expectOne(REFRESH).flush(tokens(NUEVO));
    httpMock.expectOne(PRODUCTOS).flush({}, noAutorizado);

    httpMock.expectNone(REFRESH);
    expect(navegar).toHaveBeenCalledTimes(1);
    expect(auth.autenticado()).toBe(false);
  });

  it('si el accessToken ya venció (exp), renueva ANTES de enviar: sin 401 de por medio', async () => {
    await iniciar(jwtDePrueba({ sub: 'vendedor' }, -5));
    http.get(PRODUCTOS).subscribe();

    httpMock.expectNone(PRODUCTOS); // todavía no salió
    httpMock.expectOne(REFRESH).flush(tokens(NUEVO));
    expect(httpMock.expectOne(PRODUCTOS).request.headers.get('Authorization')).toBe(
      `Bearer ${NUEVO}`,
    );
  });

  it('403: avisa "No tienes permiso…", re-lanza el error y NO cierra la sesión', async () => {
    await iniciar();
    const error = vi.fn();
    http.patch(`${API}/api/v1/ventas/1/anular`, null).subscribe({ error });
    httpMock.expectOne(`${API}/api/v1/ventas/1/anular`).flush(
      { status: 403, message: "El usuario 'vendedor' no tiene permiso para esta operación" },
      {
        status: 403,
        statusText: 'Forbidden',
      },
    );

    expect(notificacion.error).toHaveBeenCalledWith(MENSAJE_SIN_PERMISO);
    expect(error).toHaveBeenCalled();
    expect(auth.autenticado()).toBe(true);
    expect(navegar).not.toHaveBeenCalled();
  });
});

describe('rutaDelBackend (semana 13)', () => {
  it('con apiBaseUrl absoluta (desarrollo) solo reconoce URLs de esa base', () => {
    const base = 'http://localhost:8080';
    expect(rutaDelBackend('http://localhost:8080/api/v1/productos?page=0', base)).toBe(
      '/api/v1/productos?page=0',
    );
    expect(rutaDelBackend('https://cdn.ejemplo.com/x.json', base)).toBeNull();
  });

  it('con apiBaseUrl vacía (producción detrás de nginx) solo reconoce rutas relativas', () => {
    expect(rutaDelBackend('/api/v1/productos', '')).toBe('/api/v1/productos');
    expect(rutaDelBackend('https://cdn.ejemplo.com/x.json', '')).toBeNull();
    expect(rutaDelBackend('//cdn.ejemplo.com/x.json', '')).toBeNull();
  });
});
