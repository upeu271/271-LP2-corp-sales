import { Component, DestroyRef, WritableSignal, computed, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormArray,
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { catchError, debounceTime, distinctUntilChanged, filter, map, of, switchMap } from 'rxjs';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { apiErrorDe, mensajeDeError } from '../../core/http/api-error';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { entero } from '../../shared/validadores/validadores';
import { ProductoService } from '../catalogo/producto/producto-service';
import { Producto } from '../catalogo/producto/producto.model';
import { VentaService } from './venta-service';
import { VentaRequest } from './venta.model';

/** Milisegundos que se espera tras la última tecla antes de buscar productos en el servidor. */
export const DEBOUNCE_PRODUCTO_MS = 300;

/**
 * Una línea del detalle. "producto" vale:
 * - un string mientras el usuario escribe en el autocomplete (texto de búsqueda), o
 * - el objeto Producto cuando elige una opción de la lista.
 */
export type LineaForm = FormGroup<{
  producto: FormControl<Producto | string | null>;
  cantidad: FormControl<number | null>;
}>;

/** El valor del control es un Producto elegido (no el texto escrito). Ojo: typeof null === 'object'. */
export function productoDe(valor: Producto | string | null | undefined): Producto | null {
  return valor !== null && typeof valor === 'object' ? valor : null;
}

/** Validador de la línea: hay que ELEGIR un producto de la lista; escribir su nombre no basta. */
export function productoElegido(control: AbstractControl): ValidationErrors | null {
  if (control.value === null || control.value === '') {
    return { required: true };
  }
  return productoDe(control.value) ? null : { productoNoElegido: true };
}

/** Validador del FormArray: el mismo producto no puede ir en dos líneas (se suma la cantidad). */
export function sinProductosRepetidos(control: AbstractControl): ValidationErrors | null {
  const ids = (control as FormArray<LineaForm>).controls
    .map((linea) => productoDe(linea.controls.producto.value)?.id)
    .filter((id) => id !== undefined);
  return new Set(ids).size === ids.length ? null : { productoRepetido: true };
}

/** Formulario cabecera–detalle: la cabecera la arma el servidor; aquí se edita el detalle (FormArray). */
@Component({
  selector: 'app-venta-form',
  imports: [
    CurrencyPipe,
    ReactiveFormsModule,
    RouterLink,
    MatAutocompleteModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatTooltipModule,
  ],
  templateUrl: './venta-form.html',
  styleUrl: './venta-form.css',
})
export class VentaForm {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly ventaService = inject(VentaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  /** Opciones del autocomplete de cada línea (la clave es el FormGroup: sobrevive a quitar líneas). */
  private readonly opcionesPorLinea = new WeakMap<AbstractControl, WritableSignal<Producto[]>>();

  /**
   * Validators.required y no Validators.minLength(1): minLength NO valida valores "vacíos"
   * (un arreglo de largo 0 se considera vacío), así que un FormArray sin líneas pasaría.
   */
  protected readonly detalles = this.fb.array<LineaForm>([this.crearLinea()], {
    validators: [Validators.required, sinProductosRepetidos],
  });
  protected readonly form = this.fb.group({ detalles: this.detalles });

  protected readonly guardando = signal(false);
  protected readonly error = signal<string | null>(null);

  /** valueChanges -> signal: cada tecla, línea agregada o quitada recalcula los computed de abajo. */
  private readonly valorDetalles = toSignal(this.detalles.valueChanges, {
    initialValue: this.detalles.value,
  });

  /** Precio, subtotal y avisos por línea. El precio es el de la búsqueda: el servidor usa el vigente. */
  protected readonly lineas = computed(() =>
    this.valorDetalles().map((valor) => {
      const producto = productoDe(valor.producto);
      const cantidad =
        Number.isInteger(valor.cantidad) && valor.cantidad! > 0 ? valor.cantidad! : 0;
      const precio = producto?.precio ?? 0;
      return {
        producto,
        precio,
        subtotal: redondear(precio * cantidad),
        excedeStock: producto !== null && cantidad > producto.stock,
      };
    }),
  );

  protected readonly total = computed(() =>
    redondear(this.lineas().reduce((suma, linea) => suma + linea.subtotal, 0)),
  );

  /** Índices de las líneas que repiten un producto de una línea anterior. */
  protected readonly repetidas = computed(() => {
    const vistos = new Set<number>();
    const repetidas = new Set<number>();
    this.lineas().forEach((linea, i) => {
      if (!linea.producto) return;
      if (vistos.has(linea.producto.id)) repetidas.add(i);
      vistos.add(linea.producto.id);
    });
    return repetidas;
  });

  protected opciones(linea: AbstractControl): Producto[] {
    return this.opcionesPorLinea.get(linea)?.() ?? [];
  }

  /** displayWith del mat-autocomplete: qué texto mostrar en el input cuando el valor es un Producto. */
  protected nombreDe(valor: Producto | string | null): string {
    return productoDe(valor)?.nombre ?? (valor as string | null) ?? '';
  }

  protected agregarLinea(): void {
    this.detalles.push(this.crearLinea());
  }

  protected quitarLinea(indice: number): void {
    this.detalles.removeAt(indice);
    this.detalles.markAsTouched();
  }

  guardar(): void {
    this.error.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    // Solo viajan productoId y cantidad: precio, subtotales y total los calcula el servidor.
    const request: VentaRequest = {
      detalles: this.detalles.controls.map((linea) => ({
        productoId: productoDe(linea.controls.producto.value)!.id,
        cantidad: linea.controls.cantidad.value!,
      })),
    };
    this.guardando.set(true);
    this.ventaService.crear(request).subscribe({
      next: (venta) => {
        this.notificacion.exito(`Venta N.º ${venta.id} registrada.`);
        this.router.navigate(['/ventas', venta.id]);
      },
      error: (err: HttpErrorResponse) => {
        // No se toca el formulario: el usuario corrige la cantidad y vuelve a enviar.
        this.guardando.set(false);
        this.mostrarErrorDelServidor(err);
      },
    });
  }

  protected mensajeProducto(linea: LineaForm): string | null {
    const control = linea.controls.producto;
    if (control.hasError('required')) return 'Elige un producto.';
    if (control.hasError('productoNoElegido')) return 'Elige un producto de la lista.';
    if (control.hasError('servidor')) return control.getError('servidor');
    return null;
  }

  protected mensajeCantidad(linea: LineaForm): string | null {
    const control = linea.controls.cantidad;
    if (control.hasError('required')) return 'Obligatoria.';
    if (control.hasError('min')) return 'Debe ser mayor que 0.';
    if (control.hasError('entero')) return 'Debe ser un número entero.';
    if (control.hasError('servidor')) return control.getError('servidor');
    return null;
  }

  private crearLinea(): LineaForm {
    const linea: LineaForm = this.fb.group({
      producto: this.fb.control<Producto | string | null>(null, productoElegido),
      cantidad: this.fb.control<number | null>(1, [Validators.required, Validators.min(1), entero]),
    });
    const opciones = signal<Producto[]>([]);
    this.opcionesPorLinea.set(linea, opciones);

    // Autocomplete contra el servidor: GET /productos?q=... cuando el usuario deja de escribir.
    linea.controls.producto.valueChanges
      .pipe(
        filter((valor): valor is string => typeof valor === 'string'), // elegir una opción pone un Producto: no se busca
        map((texto) => texto.trim()),
        debounceTime(DEBOUNCE_PRODUCTO_MS),
        distinctUntilChanged(),
        switchMap((q) =>
          q
            ? this.productoService.buscar({ q, page: 0, size: 10, sort: 'nombre,asc' }).pipe(
                map((pagina) => pagina.content),
                catchError(() => of([])),
              )
            : of([]),
        ),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((productos) => opciones.set(productos));
    return linea;
  }

  /**
   * 400 -> "errores" con rutas como "detalles[0].cantidad": se pintan bajo el campo de esa línea.
   * 404 (producto borrado) y 409 (stock insuficiente) -> alerta con el mensaje real del backend.
   */
  private mostrarErrorDelServidor(err: HttpErrorResponse): void {
    const errores = apiErrorDe(err)?.errores ?? {};
    for (const [ruta, mensaje] of Object.entries(errores)) {
      const coincide = /^detalles\[(\d+)\]\.(\w+)$/.exec(ruta);
      const linea = coincide ? this.detalles.at(Number(coincide[1])) : null;
      const control =
        coincide?.[2] === 'productoId' ? linea?.controls.producto : linea?.controls.cantidad;
      control?.setErrors({ servidor: mensaje });
      control?.markAsTouched();
    }
    this.error.set(mensajeDeError(err, 'No se pudo registrar la venta.'));
  }
}

/**
 * 6.9 * 3 = 20.700000000000003 en JavaScript (punto flotante). CurrencyPipe ya muestra 2 decimales,
 * pero se redondea a céntimos para que los signals guarden montos limpios (comparar, sumar, depurar).
 */
function redondear(monto: number): number {
  return Math.round(monto * 100) / 100;
}
