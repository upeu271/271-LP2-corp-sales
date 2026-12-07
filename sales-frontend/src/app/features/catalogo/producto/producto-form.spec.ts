import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl } from '@angular/forms';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from '../categoria/categoria-service';
import { entero } from '../../../shared/validadores/validadores';
import { ProductoForm } from './producto-form';
import { ProductoService } from './producto-service';

describe('ProductoForm', () => {
  const servicio = { obtener: vi.fn(), crear: vi.fn(), actualizar: vi.fn() };
  const categoriaServicio = { listar: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  const categorias = [
    { id: 1, nombre: 'Bebidas', descripcion: null },
    { id: 4, nombre: 'Lácteos', descripcion: null },
  ];
  let fixture: ComponentFixture<ProductoForm>;
  let el: HTMLElement;

  async function crear(id?: string): Promise<void> {
    fixture = TestBed.createComponent(ProductoForm);
    if (id !== undefined) {
      fixture.componentRef.setInput('id', id);
    }
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  function escribir(campo: string, valor: string): void {
    const input = el.querySelector(`input[formcontrolname="${campo}"]`) as HTMLInputElement;
    input.value = valor;
    input.dispatchEvent(new Event('input'));
  }

  /** Abre el mat-select y hace clic en la opción (el panel se pinta en el overlay, fuera del componente). */
  async function elegirCategoria(nombre: string): Promise<void> {
    (el.querySelector('mat-select') as HTMLElement).click();
    await fixture.whenStable();
    const opcion = [...document.querySelectorAll('mat-option')].find((o) =>
      o.textContent?.includes(nombre),
    ) as HTMLElement;
    opcion.click();
    await fixture.whenStable();
  }

  async function enviar(): Promise<void> {
    (el.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    await fixture.whenStable();
  }

  const errores = () => [...el.querySelectorAll('mat-error')].map((e) => e.textContent?.trim());

  beforeEach(() => {
    vi.resetAllMocks();
    categoriaServicio.listar.mockReturnValue(of(categorias));
    TestBed.configureTestingModule({
      imports: [ProductoForm],
      providers: [
        provideRouter([]),
        { provide: ProductoService, useValue: servicio },
        { provide: CategoriaService, useValue: categoriaServicio },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
  });

  it('el validador entero rechaza decimales', () => {
    expect(entero(new FormControl(5))).toBeNull();
    expect(entero(new FormControl(null))).toBeNull(); // de eso se encarga required
    expect(entero(new FormControl(2.5))).toEqual({ entero: true });
  });

  it('no envía nada si faltan datos o son inválidos', async () => {
    await crear();
    escribir('precio', '-1');
    escribir('stock', '2.5');
    await enviar();

    expect(servicio.crear).not.toHaveBeenCalled();
    expect(errores()).toEqual([
      'Este campo es obligatorio.',
      'Selecciona una categoría.',
      'No puede ser negativo.',
      'Debe ser un número entero.',
    ]);
  });

  it('crea el producto con el categoriaId elegido en el mat-select', async () => {
    servicio.crear.mockReturnValue(
      of({ id: 9, nombre: 'Yogurt 1 L', precio: 7.5, stock: 5, categoria: categorias[1] }),
    );
    await crear();
    escribir('nombre', '  Yogurt 1 L ');
    escribir('precio', '7.5');
    escribir('stock', '5');
    await elegirCategoria('Lácteos');
    await enviar();

    expect(servicio.crear).toHaveBeenCalledWith({
      nombre: 'Yogurt 1 L',
      precio: 7.5,
      stock: 5,
      categoriaId: 4,
    });
    expect(notificacion.exito).toHaveBeenCalledWith('Producto "Yogurt 1 L" guardado.');
    expect(TestBed.inject(Router).navigate).toHaveBeenCalledWith(['/catalogo/productos']);
  });

  it('en edición carga el producto, preselecciona su categoría y hace PUT', async () => {
    servicio.obtener.mockReturnValue(
      of({
        id: 1,
        nombre: 'Agua',
        precio: 1.5,
        stock: 120,
        categoria: { id: 1, nombre: 'Bebidas' },
      }),
    );
    servicio.actualizar.mockReturnValue(
      of({
        id: 1,
        nombre: 'Agua',
        precio: 1.8,
        stock: 120,
        categoria: { id: 1, nombre: 'Bebidas' },
      }),
    );
    await crear('1');

    expect(el.querySelector('mat-card-title')?.textContent).toContain('Editar producto');
    expect(el.querySelector('mat-select')?.textContent).toContain('Bebidas');

    escribir('precio', '1.8');
    await enviar();
    expect(servicio.actualizar).toHaveBeenCalledWith(1, {
      nombre: 'Agua',
      precio: 1.8,
      stock: 120,
      categoriaId: 1,
    });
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
              errores: { precio: 'El precio no puede ser negativo' },
            },
          }),
      ),
    );
    await crear();
    escribir('nombre', 'Yogurt');
    escribir('precio', '7');
    escribir('stock', '1');
    await elegirCategoria('Bebidas');
    await enviar();

    expect(errores()).toContain('El precio no puede ser negativo');
    expect(el.querySelector('[role="alert"]')?.textContent).toContain(
      'Error de validación en los datos enviados',
    );
  });

  it('un 404 (categoría borrada por otro usuario) muestra el mensaje y recarga las categorías', async () => {
    servicio.crear.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 404,
            error: { status: 404, message: 'Categoría no encontrada: 4' },
          }),
      ),
    );
    await crear();
    escribir('nombre', 'Yogurt');
    escribir('precio', '7');
    escribir('stock', '1');
    await elegirCategoria('Lácteos');
    await enviar();

    expect(el.querySelector('[role="alert"]')?.textContent).toContain('Categoría no encontrada: 4');
    expect(categoriaServicio.listar).toHaveBeenCalledTimes(2);
    expect(errores()).toContain('Selecciona una categoría.');
    expect(TestBed.inject(Router).navigate).not.toHaveBeenCalled();
  });

  it('editar un producto que no existe deshabilita el formulario', async () => {
    servicio.obtener.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 404,
            error: { status: 404, message: 'Producto no encontrado: 99' },
          }),
      ),
    );
    await crear('99');
    expect(el.querySelector('[role="alert"]')?.textContent).toContain('Producto no encontrado: 99');
    expect((el.querySelector('button[type="submit"]') as HTMLButtonElement).disabled).toBe(true);
  });

  it('avisa si no hay categorías registradas', async () => {
    categoriaServicio.listar.mockReturnValue(of([]));
    await crear();
    expect(el.textContent).toContain('No hay categorías registradas');
  });
});
