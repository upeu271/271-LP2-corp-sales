import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { AuthService } from '../core/auth/auth-service';
import { Rol } from '../core/auth/auth.model';
import { AuthFalso, proveerAuthFalso } from '../core/auth/testing/auth-falso';
import { Layout } from './layout';

describe('Layout', () => {
  async function crear(roles: Rol[], url?: string) {
    TestBed.configureTestingModule({
      imports: [Layout],
      providers: [provideRouter([{ path: '**', children: [] }]), proveerAuthFalso(roles)],
    });
    if (url) {
      await TestBed.inject(Router).navigateByUrl(url);
    }
    const fixture = TestBed.createComponent(Layout);
    await fixture.whenStable();
    return fixture;
  }

  const enlaces = (el: HTMLElement) =>
    [...el.querySelectorAll('mat-nav-list a')].map((a) => a.getAttribute('href'));

  it('como SUPERVISOR muestra el menú completo (con Reporte), su nombre y sus roles', async () => {
    const el: HTMLElement = (await crear(['SUPERVISOR', 'VENDEDOR'])).nativeElement;
    expect(el.querySelector('mat-toolbar')?.textContent).toContain('Sistema de Ventas');
    expect(enlaces(el)).toEqual([
      '/inicio',
      '/catalogo/categorias',
      '/catalogo/productos',
      '/ventas',
      '/ventas/reporte',
    ]);
    expect(el.querySelector('.usuario-nombre')?.textContent).toBe('Usuario de Prueba');
    expect(el.querySelector('.usuario-roles')?.textContent).toBe('SUPERVISOR · VENDEDOR');
  });

  it('como VENDEDOR el menú no incluye "Reporte de ventas"', async () => {
    const el: HTMLElement = (await crear(['VENDEDOR'])).nativeElement;
    expect(enlaces(el)).toEqual([
      '/inicio',
      '/catalogo/categorias',
      '/catalogo/productos',
      '/ventas',
    ]);
  });

  it('"Salir" llama a logout', async () => {
    const fixture = await crear(['VENDEDOR']);
    (fixture.nativeElement.querySelector('button.salir') as HTMLButtonElement).click();
    expect((TestBed.inject(AuthService) as unknown as AuthFalso).logoutLlamado).toBe(1);
  });

  it('en /ventas/reporte resalta solo "Reporte de ventas" (la ruta más larga que coincide)', async () => {
    const fixture = await crear(['ADMIN'], '/ventas/reporte');
    const activas = [
      ...fixture.nativeElement.querySelectorAll('mat-nav-list a.mdc-list-item--activated'),
    ];
    expect(activas.map((a: Element) => a.textContent?.trim())).toEqual([
      'bar_chartReporte de ventas',
    ]);
  });

  // Semana 14: accesibilidad
  it('marca la opción activa con aria-current="page" (lo que anuncia un lector de pantalla)', async () => {
    const fixture = await crear(['ADMIN'], '/ventas/reporte');
    const actuales = [...fixture.nativeElement.querySelectorAll('nav a[aria-current="page"]')];
    expect(actuales.map((a: Element) => a.getAttribute('href'))).toEqual(['/ventas/reporte']);
    expect(fixture.nativeElement.querySelector('nav')?.getAttribute('aria-label')).toBe(
      'Menú principal',
    );
  });

  it('al cambiar de página mueve el foco al <main>, pero no al cambiar solo los query params', async () => {
    const fixture = await crear(['VENDEDOR'], '/inicio');
    const main: HTMLElement = fixture.nativeElement.querySelector('main#contenido');
    const router = TestBed.inject(Router);
    expect(document.activeElement).not.toBe(main);

    await router.navigateByUrl('/ventas');
    await fixture.whenStable();
    expect(document.activeElement).toBe(main);

    main.blur();
    await router.navigateByUrl('/ventas?estado=ANULADA');
    await fixture.whenStable();
    expect(document.activeElement).not.toBe(main);
  });
});
