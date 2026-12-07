import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { apiErrorDe, mensajeDeError } from '../../../core/http/api-error';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from './categoria-service';
import { CategoriaRequest } from './categoria.model';

type Campo = 'nombre' | 'descripcion';

/** Un solo formulario para crear (/nueva) y editar (/:id/editar). */
@Component({
  selector: 'app-categoria-form',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatProgressBarModule,
  ],
  templateUrl: './categoria-form.html',
  styleUrl: './categoria-form.css',
})
export class CategoriaForm implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly categoriaService = inject(CategoriaService);
  private readonly notificacion = inject(NotificacionService);
  private readonly router = inject(Router);

  /** Parámetro :id de la ruta (withComponentInputBinding). Es undefined en /nueva. */
  readonly id = input<string>();

  protected readonly esEdicion = computed(() => this.id() !== undefined);
  protected readonly cargando = signal(false);
  protected readonly guardando = signal(false);
  protected readonly error = signal<string | null>(null);

  /** Las mismas reglas que CategoriaRequest en el backend (@NotBlank, @Size). */
  protected readonly form = this.fb.group({
    nombre: ['', [Validators.required, Validators.maxLength(80)]],
    descripcion: ['', [Validators.maxLength(200)]],
  });

  ngOnInit(): void {
    const id = this.id();
    if (id === undefined) {
      return;
    }
    this.cargando.set(true);
    this.categoriaService.obtener(Number(id)).subscribe({
      next: (categoria) => {
        this.form.setValue({ nombre: categoria.nombre, descripcion: categoria.descripcion ?? '' });
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(mensajeDeError(err, 'No se pudo cargar la categoría.'));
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

    const { nombre: n, descripcion: d } = this.form.getRawValue();
    const request: CategoriaRequest = { nombre: n, descripcion: d.trim() || null };
    const id = this.id();
    const peticion =
      id === undefined
        ? this.categoriaService.crear(request)
        : this.categoriaService.actualizar(Number(id), request);

    this.guardando.set(true);
    peticion.subscribe({
      next: (categoria) => {
        this.notificacion.exito(`Categoría "${categoria.nombre}" guardada.`);
        this.router.navigate(['/catalogo/categorias']);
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
      return 'El nombre es obligatorio.';
    }
    if (control.hasError('maxlength')) {
      return `Máximo ${control.getError('maxlength').requiredLength} caracteres.`;
    }
    if (control.hasError('servidor')) {
      return control.getError('servidor');
    }
    return null;
  }

  /** 400 con "errores" por campo -> se pintan bajo cada campo; el resto (404, 409...) arriba. */
  private mostrarErrorDelServidor(err: HttpErrorResponse): void {
    const errores = apiErrorDe(err)?.errores;
    if (err.status === 400 && errores) {
      for (const [campo, mensaje] of Object.entries(errores)) {
        const control = this.form.get(campo);
        control?.setErrors({ servidor: mensaje });
        control?.markAsTouched();
      }
    }
    this.error.set(mensajeDeError(err, 'No se pudo guardar la categoría.'));
  }
}
