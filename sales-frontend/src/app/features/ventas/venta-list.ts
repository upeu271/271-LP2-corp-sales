import { Component, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subject, catchError, debounceTime, filter, map, merge, of, switchMap, tap } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { SUPERVISOR_O_ADMIN } from '../../core/auth/auth.model';
import { SiTieneRol } from '../../core/auth/si-tiene-rol';
import { mensajeDeError } from '../../core/http/api-error';
import { provideFechasEs } from '../../core/i18n/fecha-adapter';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/confirm-dialog/confirm-dialog';
import { aFechaIso } from '../../shared/fechas/fechas';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { VentaService } from './venta-service';
import { EstadoVenta, Venta, VentaFiltro } from './venta.model';

@Component({
  selector: 'app-venta-list',
  imports: [
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    MatButtonModule,
    MatDatepickerModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatSelectModule,
    MatTableModule,
    MatTooltipModule,
    SiTieneRol,
  ],
  // El datepicker necesita un DateAdapter (aquí, uno que lee día/mes/año). Se provee en el componente
  // (no en app.config) para que viaje en este chunk lazy y no engorde el bundle inicial.
  providers: [provideFechasEs()],
  templateUrl: './venta-list.html',
  styleUrl: './venta-list.css',
})
export class VentaList {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly ventaService = inject(VentaService);
  private readonly dialog = inject(MatDialog);
  private readonly notificacion = inject(NotificacionService);

  protected readonly columnas = ['id', 'fecha', 'estado', 'lineas', 'total', 'acciones'];
  /** Anular y ver el reporte: solo SUPERVISOR o ADMIN (el VENDEDOR registra y consulta). */
  protected readonly supervisorOAdmin = SUPERVISOR_O_ADMIN;
  protected readonly estados: EstadoVenta[] = ['REGISTRADA', 'ANULADA'];

  protected readonly filtros = this.fb.group({
    desde: this.fb.control<Date | null>(null),
    hasta: this.fb.control<Date | null>(null),
    estado: this.fb.control<EstadoVenta | null>(null),
  });

  protected readonly ventas = signal<Venta[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  private readonly recargar = new Subject<void>();

  constructor() {
    // Cambiar un filtro o pedir recarga -> GET /ventas. switchMap cancela la consulta anterior.
    merge(
      this.filtros.valueChanges.pipe(debounceTime(300)),
      this.recargar.pipe(map(() => this.filtros.value)),
    )
      .pipe(
        filter(() => this.filtros.valid), // fecha mal escrita (matDatepickerParse): no se consulta
        map((valor) => this.aFiltro(valor)),
        tap(() => {
          this.cargando.set(true);
          this.error.set(null);
        }),
        switchMap((filtro) =>
          this.ventaService.buscar(filtro).pipe(
            catchError((err: HttpErrorResponse) => {
              this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de ventas.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((ventas) => {
        this.cargando.set(false);
        if (ventas) {
          this.ventas.set(ventas);
        }
      });
    this.cargar();
  }

  cargar(): void {
    this.recargar.next();
  }

  protected limpiarFiltros(): void {
    this.filtros.reset();
  }

  anular(venta: Venta): void {
    const data: ConfirmDialogData = {
      titulo: 'Anular venta',
      mensaje:
        `¿Anular la venta N.º ${venta.id} por S/ ${venta.total.toFixed(2)}? ` +
        'El stock de sus productos se repondrá y la venta quedará como ANULADA.',
      textoConfirmar: 'Anular',
    };
    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        switchMap(() => this.ventaService.anular(venta.id)),
      )
      .subscribe({
        next: (anulada) => {
          this.notificacion.exito(`Venta N.º ${anulada.id} anulada; stock repuesto.`);
          this.cargar();
        },
        error: (err: HttpErrorResponse) => {
          // 409: otra persona ya la anuló -> se refresca la lista para ver su estado real.
          // Primero recargar y DESPUÉS poner el error: la recarga limpia this.error al empezar.
          if (err.status === 409 || err.status === 404) {
            this.cargar();
          }
          this.error.set(mensajeDeError(err, 'No se pudo anular la venta.'));
        },
      });
  }

  private aFiltro(valor: typeof this.filtros.value): VentaFiltro {
    return {
      estado: valor.estado ?? null,
      desde: valor.desde ? aFechaIso(valor.desde) : null,
      hasta: valor.hasta ? aFechaIso(valor.hasta) : null,
    };
  }
}
