import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { apiErrorDe, mensajeDeError } from '../../../core/http/api-error';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from '../categoria/categoria-service';
import { Categoria } from '../categoria/categoria.model';
import { ProductoService } from './producto-service';
import { ProductoRequest } from './producto.model';

type Campo = 'nombre' | 'precio' | 'stock' | 'categoriaId';

/** Validador propio: el stock es Integer en el backend, 2.5 unidades no tiene sentido. */
export function entero(control: AbstractControl): ValidationErrors | null {
  const valor = control.value;
  return valor === null || valor === '' || Number.isInteger(valor) ? null : { entero: true };
}

/** Un solo formulario para crear (/nuevo) y editar (/:id/editar) productos. */
@Component({
  selector: 'app-producto-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatProgressBarModule,
  ],
  templateUrl: './producto-form.html',
  styleUrl: './producto-form.css',
})
export class ProductoForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  /** Parámetro :id de la ruta (withComponentInputBinding). Es undefined en /nuevo. */
  readonly id = input<string>();

  protected readonly esEdicion = computed(() => this.id() !== undefined);
  /** Opciones del mat-select: la tabla padre (CATEGORIAS) de la que depende el producto. */
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly categoriasCargadas = signal(false);
  protected readonly cargando = signal(false);
  protected readonly guardando = signal(false);
  protected readonly error = signal<string | null>(null);

  /** Mismas reglas que ProductoRequest: @NotBlank @Size(120), @DecimalMin(0), @PositiveOrZero, @NotNull. */
  protected readonly form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(120)]],
    precio: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
    stock: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), entero]),
    categoriaId: this.fb.control<number | null>(null, Validators.required),
  });

  ngOnInit(): void {
    this.cargarCategorias();

    const id = this.id();
    if (id === undefined) {
      return;
    }
    this.cargando.set(true);
    this.productoService.obtener(Number(id)).subscribe({
      next: (producto) => {
        this.form.setValue({
          nombre: producto.nombre,
          precio: producto.precio,
          stock: producto.stock,
          categoriaId: producto.categoria.id, // el select muestra la opción con ese id
        });
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(mensajeDeError(err, 'No se pudo cargar el producto.'));
        this.form.disable();
        this.cargando.set(false);
      },
    });
  }

  guardar(): void {
    this.error.set(null);
    const nombre = this.form.controls.nombre;
    nombre.setValue(nombre.value.trim());
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valor = this.form.getRawValue();
    // Tras la validación, precio/stock/categoriaId ya no son null.
    const request: ProductoRequest = {
      nombre: valor.nombre,
      precio: valor.precio!,
      stock: valor.stock!,
      categoriaId: valor.categoriaId!,
    };
    const id = this.id();
    const peticion =
      id === undefined
        ? this.productoService.crear(request)
        : this.productoService.actualizar(Number(id), request);

    this.guardando.set(true);
    peticion.subscribe({
      next: (producto) => {
        this.notificacion.exito(`Producto "${producto.nombre}" guardado.`);
        this.router.navigate(['/catalogo/productos']);
      },
      error: (err: HttpErrorResponse) => {
        this.guardando.set(false);
        this.mostrarErrorDelServidor(err);
      },
    });
  }

  protected mensajeValidacion(campo: Campo): string | null {
    const control = this.form.controls[campo];
    if (control.hasError('required')) {
      return campo === 'categoriaId' ? 'Selecciona una categoría.' : 'Este campo es obligatorio.';
    }
    if (control.hasError('maxlength')) {
      return `Máximo ${control.getError('maxlength').requiredLength} caracteres.`;
    }
    if (control.hasError('min')) {
      return 'No puede ser negativo.';
    }
    if (control.hasError('entero')) {
      return 'Debe ser un número entero.';
    }
    if (control.hasError('servidor')) {
      return control.getError('servidor');
    }
    return null;
  }

  private cargarCategorias(): void {
    this.categoriaService.listar().subscribe({
      next: (categorias) => {
        this.categorias.set(categorias);
        this.categoriasCargadas.set(true);
      },
      error: (err: HttpErrorResponse) =>
        this.error.set(mensajeDeError(err, 'No se pudieron cargar las categorías.')),
    });
  }

  /**
   * 400 con "errores" -> bajo cada campo (los nombres coinciden con ProductoRequest).
   * 404 al guardar -> la categoría elegida ya no existe (o el producto, en edición): se recargan las opciones.
   * El resto (409...) -> alerta con el mensaje del backend.
   */
  private mostrarErrorDelServidor(err: HttpErrorResponse): void {
    const errores = apiErrorDe(err)?.errores;
    if (err.status === 400 && errores) {
      for (const [campo, mensaje] of Object.entries(errores)) {
        const control = this.form.get(campo);
        control?.setErrors({ servidor: mensaje });
        control?.markAsTouched();
      }
    }
    if (err.status === 404) {
      this.form.controls.categoriaId.setValue(null);
      this.form.controls.categoriaId.markAsTouched();
      this.cargarCategorias();
    }
    this.error.set(mensajeDeError(err, 'No se pudo guardar el producto.'));
  }
}
