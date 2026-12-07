import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { filter, switchMap } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../../../core/auth/auth-service';
import { SiTieneRol } from '../../../core/auth/si-tiene-rol';
import { mensajeDeError } from '../../../core/http/api-error';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/confirm-dialog/confirm-dialog';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from './categoria-service';
import { Categoria } from './categoria.model';

@Component({
  selector: 'app-categoria-list',
  imports: [
    RouterLink,
    MatTableModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatTooltipModule,
    SiTieneRol,
  ],
  templateUrl: './categoria-list.html',
  styleUrl: './categoria-list.css',
})
export class CategoriaList implements OnInit {
  private readonly categoriaService = inject(CategoriaService);
  private readonly dialog = inject(MatDialog);
  private readonly notificacion = inject(NotificacionService);
  private readonly auth = inject(AuthService);

  /** Estado de la pantalla como signals: la vista se actualiza sola cuando cambian. */
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  /** La columna de acciones (editar/eliminar) solo existe para ADMIN, igual que en el backend. */
  protected readonly columnas = computed(() =>
    this.auth.tieneRol('ADMIN')
      ? ['id', 'nombre', 'descripcion', 'acciones']
      : ['id', 'nombre', 'descripcion'],
  );

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.categoriaService.listar().subscribe({
      next: (datos) => {
        this.categorias.set(datos);
        this.cargando.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de categorías.'));
        this.cargando.set(false);
      },
    });
  }

  eliminar(categoria: Categoria): void {
    const data: ConfirmDialogData = {
      titulo: 'Eliminar categoría',
      mensaje: `¿Seguro que deseas eliminar la categoría "${categoria.nombre}"?`,
      textoConfirmar: 'Eliminar',
    };
    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        switchMap(() => this.categoriaService.eliminar(categoria.id)),
      )
      .subscribe({
        next: () => {
          this.notificacion.exito(`Categoría "${categoria.nombre}" eliminada.`);
          this.cargar();
        },
        // 409: el backend explica por qué (tiene productos asociados); se muestra tal cual.
        error: (err: HttpErrorResponse) =>
          this.error.set(mensajeDeError(err, 'No se pudo eliminar la categoría.')),
      });
  }
}
