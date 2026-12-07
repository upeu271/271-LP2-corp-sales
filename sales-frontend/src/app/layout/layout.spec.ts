import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { Layout } from './layout';

describe('Layout', () => {
  it('muestra la barra superior y el menú con Inicio, Categorías, Productos, Ventas y Reporte', async () => {
    TestBed.configureTestingModule({ imports: [Layout], providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Layout);
    await fixture.whenStable();
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('mat-toolbar')?.textContent).toContain('Sistema de Ventas');
    const enlaces = [...el.querySelectorAll('mat-nav-list a')].map((a) => a.getAttribute('href'));
    expect(enlaces).toEqual([
      '/inicio',
      '/catalogo/categorias',
      '/catalogo/productos',
      '/ventas',
      '/ventas/reporte',
    ]);
  });

  it('en /ventas/reporte resalta solo "Reporte de ventas" (la ruta más larga que coincide)', async () => {
    TestBed.configureTestingModule({
      imports: [Layout],
      providers: [provideRouter([{ path: '**', children: [] }])],
    });
    await TestBed.inject(Router).navigateByUrl('/ventas/reporte');
    const fixture = TestBed.createComponent(Layout);
    await fixture.whenStable();
    const activas = [
      ...fixture.nativeElement.querySelectorAll('mat-nav-list a.mdc-list-item--activated'),
    ];
    expect(activas.map((a: Element) => a.textContent?.trim())).toEqual([
      'bar_chartReporte de ventas',
    ]);
  });
});
