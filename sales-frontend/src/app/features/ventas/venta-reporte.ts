import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  catchError,
  debounceTime,
  filter,
  forkJoin,
  map,
  of,
  startWith,
  switchMap,
  tap,
} from 'rxjs';
import { MatCardModule } from '@angular/material/card';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { mensajeDeError } from '../../core/http/api-error';
import { provideFechasEs } from '../../core/i18n/fecha-adapter';
import { aFechaIso, inicioDeMes } from '../../shared/fechas/fechas';
import { VentaService } from './venta-service';
import { ProductoVendido, VentaReporte as Reporte } from './venta.model';

/** Cuántos productos muestra el ranking. */
export const LIMITE_TOP = 5;

/** Reporte de un rango: tarjetas con los agregados, top de productos y las ventas incluidas. */
@Component({
  selector: 'app-venta-reporte',
  imports: [
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    MatCardModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressBarModule,
    MatTableModule,
  ],
  providers: [provideFechasEs()],
  templateUrl: './venta-reporte.html',
  styleUrl: './venta-reporte.css',
})
export class VentaReporte {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly ventaService = inject(VentaService);

  protected readonly columnasTop = ['puesto', 'producto', 'unidades', 'total'];
  protected readonly columnasVentas = ['id', 'fecha', 'lineas', 'total'];

  /** Por defecto: del 1 del mes actual a hoy. Ambas fechas son obligatorias en el backend. */
  protected readonly rango = this.fb.group({
    desde: this.fb.control<Date | null>(inicioDeMes(new Date()), Validators.required),
    hasta: this.fb.control<Date | null>(new Date(), Validators.required),
  });

  protected readonly reporte = signal<Reporte | null>(null);
  protected readonly top = signal<ProductoVendido[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  constructor() {
    this.rango.valueChanges
      .pipe(
        debounceTime(300),
        startWith(this.rango.value),
        filter(() => this.rango.valid), // rango incompleto (solo "desde") o fecha mal escrita
        map((valor) => ({ desde: aFechaIso(valor.desde!), hasta: aFechaIso(valor.hasta!) })),
        tap(() => {
          this.cargando.set(true);
          this.error.set(null);
        }),
        // Dos peticiones en paralelo; forkJoin espera a que terminen ambas.
        switchMap(({ desde, hasta }) =>
          forkJoin({
            reporte: this.ventaService.reporte(desde, hasta),
            top: this.ventaService.topProductos(desde, hasta, LIMITE_TOP),
          }).pipe(
            catchError((err: HttpErrorResponse) => {
              this.error.set(mensajeDeError(err, 'No se pudo cargar el reporte.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((resultado) => {
        this.cargando.set(false);
        if (resultado) {
          this.reporte.set(resultado.reporte);
          this.top.set(resultado.top);
        }
      });
  }
}
