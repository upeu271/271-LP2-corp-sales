import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { FormArray, FormControl, Validators } from '@angular/forms';
import { Router, provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { ProductoService } from '../catalogo/producto/producto-service';
import { Producto } from '../catalogo/producto/producto.model';
import { DEBOUNCE_PRODUCTO_MS, LineaForm, VentaForm } from './venta-form';
import { VentaService } from './venta-service';

describe('VentaForm', () => {
  const bebidas = { id: 1, nombre: 'Bebidas' };
  const agua: Producto = {
    id: 1,
    nombre: 'Agua mineral 625 ml',
    precio: 1.5,
    stock: 120,
    categoria: bebidas,
  };
  const gaseosa: Producto = {
    id: 2,
    nombre: 'Gaseosa 1.5 L',
    precio: 6.9,
    stock: 60,
    categoria: bebidas,
  };
  const detergente: Producto = {
    id: 5,
    nombre: 'Detergente 2 kg',
    precio: 18.9,
    stock: 25,
    categoria: { id: 3, nombre: 'Limpieza' },
  };
  const productoServicio = { buscar: vi.fn() };
  const ventaServicio = { crear: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  let fixture: ComponentFixture<VentaForm>;
  let el: HTMLElement;
  let router: Router;

  async function crear(): Promise<void> {
    fixture = TestBed.createComponent(VentaForm);
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  /** El FormArray del componente (protected: se accede con corchetes, solo en la prueba). */
  const detalles = () => fixture.componentInstance['detalles'] as FormArray<LineaForm>;

  /** Llena una línea como si el usuario ya hubiera elegido el producto en el autocomplete. */
  async function linea(
    i: number,
    producto: Producto | string,
    cantidad: number | null,
  ): Promise<void> {
    while (detalles().length <= i) {
      clic('Agregar producto');
    }
    detalles().at(i).setValue({ producto, cantidad });
    await fixture.whenStable();
  }

  function clic(texto: string): void {
    const boton = [...el.querySelectorAll('button')].find((b) => b.textContent?.includes(texto));
    boton!.click();
  }

  async function enviar(): Promise<void> {
    (el.querySelector('button[type="submit"]') as HTMLButtonElement).click();
    await fixture.whenStable();
  }

  const texto = () => el.textContent ?? '';
  const errores = () => [...el.querySelectorAll('mat-error')].map((e) => e.textContent?.trim());
  const avisos = () => [...el.querySelectorAll('mat-hint.aviso')].map((e) => e.textContent?.trim());

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [VentaForm],
      providers: [
        provideRouter([]),
        { provide: ProductoService, useValue: productoServicio },
        { provide: VentaService, useValue: ventaServicio },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    router = TestBed.inject(Router);
    vi.spyOn(router, 'navigate').mockResolvedValue(true);
  });

  it('Validators.minLength(1) NO detecta un FormArray vacío; Validators.required sí', () => {
    const vacio = new FormArray<FormControl<number>>([]);
    expect(Validators.minLength(1)(vacio)).toBeNull(); // trata [] como "vacío" y no lo valida
    expect(Validators.required(vacio)).toEqual({ required: true });
  });

  it('calcula precio, subtotal de cada línea y el total redondeado a céntimos', async () => {
    await crear();
    await linea(0, agua, 3);
    await linea(1, gaseosa, 3); // 6.9 * 3 = 20.700000000000003 en JavaScript

    const filas = [...el.querySelectorAll('.linea')].map((f) => f.textContent);
    expect(filas[0]).toContain('S/ 1.50');
    expect(filas[0]).toContain('S/ 4.50');
    expect(filas[1]).toContain('S/ 6.90');
    expect(filas[1]).toContain('S/ 20.70');
    expect(el.querySelector('.total')?.textContent).toContain('S/ 25.20');

    // Cambiar la cantidad desde el input recalcula al instante (valueChanges -> signal -> computed).
    const cantidad = el.querySelectorAll(
      'input[formcontrolname="cantidad"]',
    )[0] as HTMLInputElement;
    cantidad.value = '10';
    cantidad.dispatchEvent(new Event('input'));
    await fixture.whenStable();
    expect(el.querySelector('.total')?.textContent).toContain('S/ 35.70');

    // Quitar una línea también recalcula.
    (el.querySelectorAll('button[aria-label="Quitar línea"]')[1] as HTMLButtonElement).click();
    await fixture.whenStable();
    expect(el.querySelector('.total')?.textContent).toContain('S/ 15.00');
  });

  it('el autocomplete busca en el servidor tras el debounce y al elegir fija el precio', async () => {
    productoServicio.buscar.mockReturnValue(
      of({
        content: [agua],
        page: 0,
        size: 10,
        totalElements: 1,
        totalPages: 1,
        first: true,
        last: true,
      }),
    );
    await crear();
    const input = el.querySelector('input[formcontrolname="producto"]') as HTMLInputElement;
    input.focus();
    for (const t of ['a', 'ag', 'agu']) {
      input.value = t;
      input.dispatchEvent(new Event('input'));
    }
    expect(productoServicio.buscar).not.toHaveBeenCalled(); // aún esperando el debounce
    await new Promise((r) => setTimeout(r, DEBOUNCE_PRODUCTO_MS + 50));
    await fixture.whenStable();

    expect(productoServicio.buscar).toHaveBeenCalledTimes(1);
    expect(productoServicio.buscar).toHaveBeenCalledWith({
      q: 'agu',
      page: 0,
      size: 10,
      sort: 'nombre,asc',
    });
    const opcion = [...document.querySelectorAll('mat-option')].find((o) =>
      o.textContent?.includes('Agua mineral'),
    ) as HTMLElement;
    expect(opcion.textContent).toContain('stock 120');
    opcion.click();
    await fixture.whenStable();

    expect(detalles().at(0).controls.producto.value).toEqual(agua); // el valor es el objeto, no el texto
    expect(input.value).toBe('Agua mineral 625 ml'); // displayWith
    expect(el.querySelector('.linea')?.textContent).toContain('S/ 1.50');
  });

  it('no envía si no se eligió el producto de la lista o la cantidad no es un entero mayor que 0', async () => {
    await crear();
    await linea(0, 'agua', 0); // escribió el nombre pero no eligió la opción
    await enviar();
    expect(errores()).toEqual(['Elige un producto de la lista.', 'Debe ser mayor que 0.']);

    await linea(0, agua, 2.5);
    await enviar();
    expect(errores()).toEqual(['Debe ser un número entero.']);
    expect(ventaServicio.crear).not.toHaveBeenCalled();
  });

  it('no permite repetir un producto en dos líneas', async () => {
    await crear();
    await linea(0, agua, 1);
    await linea(1, gaseosa, 1);
    await linea(2, agua, 2);
    await enviar();

    expect(avisos()).toEqual(['Este producto ya está en otra línea.']);
    expect(texto()).toContain('Hay un producto repetido');
    expect(ventaServicio.crear).not.toHaveBeenCalled();
  });

  it('sin líneas pide al menos un producto', async () => {
    await crear();
    (el.querySelector('button[aria-label="Quitar línea"]') as HTMLButtonElement).click();
    await fixture.whenStable();
    await enviar();

    expect(detalles().length).toBe(0);
    expect(texto()).toContain('Agrega al menos un producto a la venta.');
    expect(ventaServicio.crear).not.toHaveBeenCalled();
  });

  it('avisa si la cantidad supera el stock, pero deja enviar (el servidor tiene la última palabra)', async () => {
    ventaServicio.crear.mockReturnValue(throwError(() => new HttpErrorResponse({ status: 0 })));
    await crear();
    await linea(0, detergente, 26);

    expect(avisos()).toEqual(['Solo hay 25 en stock.']);
    await enviar();
    expect(ventaServicio.crear).toHaveBeenCalled();
  });

  it('envía solo productoId y cantidad y, al registrar, navega al detalle de la venta', async () => {
    ventaServicio.crear.mockReturnValue(
      of({ id: 7, fecha: '2026-12-07T17:30:02', estado: 'REGISTRADA', total: 25.2, detalles: [] }),
    );
    await crear();
    await linea(0, agua, 3);
    await linea(1, gaseosa, 3);
    await enviar();

    expect(ventaServicio.crear).toHaveBeenCalledWith({
      detalles: [
        { productoId: 1, cantidad: 3 },
        { productoId: 2, cantidad: 3 },
      ],
    });
    expect(notificacion.exito).toHaveBeenCalledWith('Venta N.º 7 registrada.');
    expect(router.navigate).toHaveBeenCalledWith(['/ventas', 7]);
  });

  it('un 409 de stock muestra el mensaje real del backend y conserva lo ingresado', async () => {
    const mensaje = 'Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 26';
    ventaServicio.crear.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 409,
            error: { status: 409, error: 'Conflict', message: mensaje, path: '/api/v1/ventas' },
          }),
      ),
    );
    await crear();
    await linea(0, agua, 2);
    await linea(1, detergente, 26);
    await enviar();

    expect(el.querySelector('.alerta-error')?.textContent).toContain(mensaje);
    expect(detalles().getRawValue()).toEqual([
      { producto: agua, cantidad: 2 },
      { producto: detergente, cantidad: 26 },
    ]);
    expect(el.querySelector('.total')?.textContent).toContain('S/ 494.40');
    expect((el.querySelector('button[type="submit"]') as HTMLButtonElement).disabled).toBe(false);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('un 400 con "detalles[1].cantidad" pinta el mensaje bajo la cantidad de esa línea', async () => {
    ventaServicio.crear.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 400,
            error: {
              status: 400,
              message: 'Error de validación en los datos enviados',
              errores: { 'detalles[1].cantidad': 'La cantidad debe ser mayor que cero' },
            },
          }),
      ),
    );
    await crear();
    await linea(0, agua, 1);
    await linea(1, gaseosa, 1);
    await enviar();

    const filas = el.querySelectorAll('.linea');
    expect(filas[1].querySelector('mat-error')?.textContent).toContain(
      'La cantidad debe ser mayor que cero',
    );
    expect(filas[0].querySelector('mat-error')).toBeNull();
  });
});
