import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { filter, switchMap } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { AuthService } from '../../core/auth/auth-service';
import { SUPERVISOR_O_ADMIN } from '../../core/auth/auth.model';
import { mensajeDeError } from '../../core/http/api-error';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/confirm-dialog/confirm-dialog';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { VentaService } from './venta-service';
import { Venta } from './venta.model';

/** Cabecera y líneas de una venta ya registrada (solo lectura) y la acción de anularla. */
@Component({
  selector: 'app-venta-detalle',
  imports: [
    CurrencyPipe,
    DatePipe,
    RouterLink,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressBarModule,
    MatTableModule,
  ],
  templateUrl: './venta-detalle.html',
  styleUrl: './venta-detalle.css',
})
export class VentaDetalle implements OnInit {
  private readonly ventaService = inject(VentaService);
  private readonly dialog = inject(MatDialog);
  private readonly notificacion = inject(NotificacionService);
  private readonly auth = inject(AuthService);

  /** Parámetro :id de la ruta (withComponentInputBinding). */
  readonly id = input.required<string>();

  protected readonly columnas = ['producto', 'precio', 'cantidad', 'subtotal'];
  protected readonly venta = signal<Venta | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);
  /** Con @if + computed (alternativa a la directiva *siTieneRol). */
  protected readonly puedeAnular = computed(() => this.auth.tieneRol(...SUPERVISOR_O_ADMIN));

  ngOnInit(): void {
    this.cargar();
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
          this.venta.set(anulada); // la respuesta del PATCH ya trae el estado nuevo
          this.notificacion.exito(`Venta N.º ${anulada.id} anulada; stock repuesto.`);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(mensajeDeError(err, 'No se pudo anular la venta.'));
          this.cargar(); // 409: ya estaba anulada -> se muestra su estado real
        },
      });
  }

  private cargar(): void {
    this.cargando.set(true);
    this.ventaService.obtener(Number(this.id())).subscribe({
      next: (venta) => {
        this.venta.set(venta);
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(mensajeDeError(err, 'No se pudo cargar la venta.'));
        this.cargando.set(false);
      },
    });
  }
}
