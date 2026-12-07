import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';
import { Subject, of, throwError } from 'rxjs';
import { AuthService } from '../../core/auth/auth-service';
import { UsuarioSesion } from '../../core/auth/auth.model';
import { Login, destinoSeguro } from './login';

describe('Login', () => {
  const auth = { login: vi.fn() };
  let fixture: ComponentFixture<Login>;
  let el: HTMLElement;
  let navegar: ReturnType<typeof vi.spyOn>;

  async function crear(returnUrl?: string): Promise<void> {
    fixture = TestBed.createComponent(Login);
    if (returnUrl) {
      fixture.componentRef.setInput('returnUrl', returnUrl);
    }
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  async function escribirYEnviar(usuario: string, clave: string): Promise<void> {
    const [u, p] = el.querySelectorAll('input');
    u.value = usuario;
    u.dispatchEvent(new Event('input'));
    p.value = clave;
    p.dispatchEvent(new Event('input'));
    (el.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    await fixture.whenStable();
  }

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [Login],
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }],
    });
    navegar = vi.spyOn(TestBed.inject(Router), 'navigateByUrl').mockResolvedValue(true);
  });

  it('con campos vacíos no llama al backend y marca los errores', async () => {
    await crear();
    await escribirYEnviar('', '');
    expect(auth.login).not.toHaveBeenCalled();
    expect(el.textContent).toContain('Ingresa tu usuario o correo');
    expect(el.textContent).toContain('Ingresa tu contraseña');
  });

  it('login correcto: envía las credenciales y vuelve al returnUrl', async () => {
    auth.login.mockReturnValue(of({ username: 'vendedor' } as UsuarioSesion));
    await crear('/ventas/nueva');
    await escribirYEnviar('vendedor', 'vende123');
    expect(auth.login).toHaveBeenCalledWith({ username: 'vendedor', password: 'vende123' });
    expect(navegar).toHaveBeenCalledWith('/ventas/nueva');
  });

  it('sin returnUrl va a /inicio', async () => {
    auth.login.mockReturnValue(of({ username: 'admin' } as UsuarioSesion));
    await crear();
    await escribirYEnviar('admin', 'admin123');
    expect(navegar).toHaveBeenCalledWith('/inicio');
  });

  it('401: muestra el mensaje del backend y limpia la contraseña', async () => {
    auth.login.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 401,
            error: { status: 401, message: 'Usuario o contraseña incorrectos' },
          }),
      ),
    );
    await crear();
    await escribirYEnviar('vendedor', 'otra');
    expect(el.querySelector('[role="alert"]')?.textContent).toContain(
      'Usuario o contraseña incorrectos',
    );
    expect(el.querySelectorAll('input')[1].value).toBe('');
    expect(navegar).not.toHaveBeenCalled();
  });

  it('mientras espera muestra la barra de progreso y deshabilita el botón', async () => {
    const pendiente = new Subject<UsuarioSesion>();
    auth.login.mockReturnValue(pendiente);
    await crear();
    await escribirYEnviar('vendedor', 'vende123');
    const boton = el.querySelector('button[type="submit"]') as HTMLButtonElement;
    expect(el.querySelector('mat-progress-bar')).not.toBeNull();
    expect(boton.disabled).toBe(true);
    expect(boton.textContent).toContain('Ingresando…');
  });

  it('destinoSeguro solo acepta rutas internas', () => {
    expect(destinoSeguro('/ventas')).toBe('/ventas');
    expect(destinoSeguro('https://malo.com')).toBe('/inicio');
    expect(destinoSeguro('//malo.com')).toBe('/inicio');
    expect(destinoSeguro(undefined)).toBe('/inicio');
  });
});
