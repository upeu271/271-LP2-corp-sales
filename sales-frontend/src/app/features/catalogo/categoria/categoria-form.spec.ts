import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaForm } from './categoria-form';
import { CategoriaService } from './categoria-service';

describe('CategoriaForm', () => {
  const servicio = { obtener: vi.fn(), crear: vi.fn(), actualizar: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  let fixture: ComponentFixture<CategoriaForm>;
  let el: HTMLElement;

  async function crear(id?: string): Promise<void> {
    fixture = TestBed.createComponent(CategoriaForm);
    if (id !== undefined) {
      fixture.componentRef.setInput('id', id);
    }
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  function escribir(selector: string, valor: string): void {
    const input = el.querySelector(selector) as HTMLInputElement;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  async function enviar(): Promise<void> {
    (el.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    await fixture.whenStable();
  }

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [CategoriaForm],
      providers: [
        provideRouter([]),
        { provide: CategoriaService, useValue: servicio },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  });

  it('no envía si el nombre está vacío o solo tiene espacios', async () => {
    await crear();
    escribir('input[formcontrolname="nombre"]', '   ');
    await enviar();

    expect(servicio.crear).not.toHaveBeenCalled();
    expect(el.querySelector('mat-error')?.textContent).toContain('El nombre es obligatorio.');
  });

  it('crea la categoría (nombre recortado, descripción vacía -> null) y vuelve a la lista', async () => {
    servicio.crear.mockReturnValue(of({ id: 4, nombre: 'Lácteos', descripcion: null }));
    await crear();
    escribir('input[formcontrolname="nombre"]', '  Lácteos ');
    await enviar();

    expect(servicio.crear).toHaveBeenCalledWith({ nombre: 'Lácteos', descripcion: null });
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith(['/catalogo/categorias']);
  });

  it('en edición carga la categoría y hace PUT', async () => {
    servicio.obtener.mockReturnValue(of({ id: 1, nombre: 'Bebidas', descripcion: 'Aguas' }));
    servicio.actualizar.mockReturnValue(
      of({ id: 1, nombre: 'Bebidas', descripcion: 'Aguas y jugos' }),
    );
    await crear('1');

    expect(el.querySelector('mat-card-title')?.textContent).toContain('Editar categoría');
    expect((el.querySelector('input[formcontrolname="nombre"]') as HTMLInputElement).value).toBe(
      'Bebidas',
    );

    escribir('textarea[formcontrolname="descripcion"]', 'Aguas y jugos');
    await enviar();
    expect(servicio.actualizar).toHaveBeenCalledWith(1, {
      nombre: 'Bebidas',
      descripcion: 'Aguas y jugos',
    });
  });

  it('muestra el 409 del backend (nombre duplicado) sin salir del formulario', async () => {
    const mensaje = "Ya existe una categoría con el nombre 'Bebidas'";
    servicio.crear.mockReturnValue(
      throwError(
        () => new HttpErrorResponse({ status: 409, error: { status: 409, message: mensaje } }),
      ),
    );
    await crear();
    escribir('input[formcontrolname="nombre"]', 'Bebidas');
    await enviar();

    expect(el.querySelector('[role="alert"]')?.textContent).toContain(mensaje);
    expect(TestBed.inject(Router).navigate).not.toHaveBeenCalled();
  });

  it('pinta bajo cada campo los "errores" de un 400 del backend', async () => {
    servicio.crear.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: {
              status: 400,
              message: 'Error de validación en los datos enviados',
              errores: { nombre: 'El nombre no debe superar los 80 caracteres' },
            },
          }),
      ),
    );
    await crear();
    escribir('input[formcontrolname="nombre"]', 'Bebidas');
    await enviar();

    expect(el.querySelector('mat-error')?.textContent).toContain(
      'El nombre no debe superar los 80 caracteres',
    );
  });
});
