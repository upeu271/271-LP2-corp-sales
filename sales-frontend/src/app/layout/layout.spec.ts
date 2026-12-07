import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Layout } from './layout';

describe('Layout', () => {
  it('muestra la barra superior y el menú con Inicio, Categorías y Productos', async () => {
    TestBed.configureTestingModule({ imports: [Layout], providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(Layout);
    await fixture.whenStable();
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('mat-toolbar')?.textContent).toContain('Sistema de Ventas');
    const enlaces = [...el.querySelectorAll('mat-nav-list a')].map((a) => a.getAttribute('href'));
    expect(enlaces).toEqual(['/inicio', '/catalogo/categorias', '/catalogo/productos']);
  });
});
