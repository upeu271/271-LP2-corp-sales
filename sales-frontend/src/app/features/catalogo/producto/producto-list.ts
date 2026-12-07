import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  filter,
  map,
  of,
  switchMap,
  tap,
} from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorIntl, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSelectModule } from '@angular/material/select';
import { MatSortModule, Sort } from '@angular/material/sort';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../../../core/auth/auth-service';
import { SiTieneRol } from '../../../core/auth/si-tiene-rol';
import { PaginadorEs } from '../../../core/i18n/paginador-es';
import { mensajeDeError } from '../../../core/http/api-error';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/confirm-dialog/confirm-dialog';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from '../categoria/categoria-service';
import { Categoria } from '../categoria/categoria.model';
import { ProductoService } from './producto-service';
import { Producto, ProductoFiltro } from './producto.model';

/** Milisegundos que se espera tras la última tecla antes de buscar en el servidor. */
export const DEBOUNCE_BUSQUEDA_MS = 300;

@Component({
  selector: 'app-producto-list',
  imports: [
    CurrencyPipe,
    ReactiveFormsModule,
    RouterLink,
    MatTableModule,
    MatPaginatorModule,
    MatSortModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatTooltipModule,
    SiTieneRol,
  ],
  templateUrl: './producto-list.html',
  styleUrl: './producto-list.css',
  // Textos del paginador en español. Se registra aquí (no en app.config) para que el código de
  // mat-paginator viaje en el chunk lazy de esta página y no engorde el bundle inicial.
  providers: [{ provide: MatPaginatorIntl, useClass: PaginadorEs }],
})
export class ProductoList implements OnInit {
  private readonly productoService = inject(ProductoService);
  private readonly categoriaService = inject(CategoriaService);
  private readonly dialog = inject(MatDialog);
  private readonly notificacion = inject(NotificacionService);

  /** Página, tamaño, orden y filtros actuales: lo que se envía al backend. */
  protected readonly filtro = signal<ProductoFiltro>({
    q: '',
    categoriaId: null,
    page: 0,
    size: 10,
    sort: 'id,asc',
  });

  protected readonly productos = signal<Producto[]>([]);
  protected readonly totalElementos = signal(0);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly stockBajo = signal<Producto[]>([]);
  /** Ids con stock bajo según el backend: así el umbral vive en un solo lugar (application.yml). */
  protected readonly idsStockBajo = computed(() => new Set(this.stockBajo().map((p) => p.id)));
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly busqueda = new FormControl('', { nonNullable: true });
  private readonly auth = inject(AuthService);
  /** La columna de acciones (editar/eliminar) solo existe para ADMIN, igual que en el backend. */
  protected readonly columnas = computed(() => {
    const base = ['id', 'nombre', 'categoria', 'precio', 'stock'];
    return this.auth.tieneRol('ADMIN') ? [...base, 'acciones'] : base;
  });
  protected readonly tamanos = [5, 10, 20, 50];

  /** Cada next() es una consulta; switchMap cancela la anterior si aún no respondió. */
  private readonly consultas = new Subject<ProductoFiltro>();

  constructor() {
    this.consultas
      .pipe(
        tap(() => {
          this.cargando.set(true);
          this.error.set(null);
        }),
        switchMap((f) =>
          this.productoService.buscar(f).pipe(
            catchError((err: HttpErrorResponse) => {
              this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de productos.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((pagina) => {
        this.cargando.set(false);
        if (!pagina) {
          return;
        }
        // Se borró el último producto de la última página: retrocede a la que ahora es la última.
        if (pagina.content.length === 0 && pagina.page > 0 && pagina.totalPages > 0) {
          this.aplicar({ page: pagina.totalPages - 1 });
          return;
        }
        this.productos.set(pagina.content);
        this.totalElementos.set(pagina.totalElements);
      });

    // Búsqueda por nombre: espera a que el usuario deje de escribir y no repite el mismo texto.
    this.busqueda.valueChanges
      .pipe(
        debounceTime(DEBOUNCE_BUSQUEDA_MS),
        map((texto) => texto.trim()),
        distinctUntilChanged(),
        takeUntilDestroyed(),
      )
      .subscribe((q) => this.aplicar({ q, page: 0 }));
  }

  ngOnInit(): void {
    this.categoriaService.listar().subscribe({
      next: (categorias) => this.categorias.set(categorias),
      error: (err: HttpErrorResponse) =>
        this.error.set(mensajeDeError(err, 'No se pudieron cargar las categorías.')),
    });
    this.cargarStockBajo();
    this.cargar();
  }

  cargar(): void {
    this.consultas.next(this.filtro());
  }

  protected filtrarPorCategoria(categoriaId: number | null): void {
    this.aplicar({ categoriaId, page: 0 });
  }

  protected cambiarPagina(evento: PageEvent): void {
    this.aplicar({ page: evento.pageIndex, size: evento.pageSize });
  }

  protected ordenar(orden: Sort): void {
    const sort = orden.direction ? `${orden.active},${orden.direction}` : 'id,asc';
    this.aplicar({ sort, page: 0 });
  }

  protected limpiarBusqueda(): void {
    this.busqueda.setValue('');
  }

  eliminar(producto: Producto): void {
    const data: ConfirmDialogData = {
      titulo: 'Eliminar producto',
      mensaje: `¿Seguro que deseas eliminar el producto "${producto.nombre}"?`,
      textoConfirmar: 'Eliminar',
    };
    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        switchMap(() => this.productoService.eliminar(producto.id)),
      )
      .subscribe({
        next: () => {
          this.notificacion.exito(`Producto "${producto.nombre}" eliminado.`);
          this.cargar();
          this.cargarStockBajo();
        },
        error: (err: HttpErrorResponse) => {
          // 409: tiene ventas registradas; el backend dice por qué y se muestra tal cual.
          this.error.set(mensajeDeError(err, 'No se pudo eliminar el producto.'));
          if (err.status === 404) {
            this.cargar(); // otro usuario ya lo borró: refresca la página
          }
        },
      });
  }

  private aplicar(cambios: Partial<ProductoFiltro>): void {
    this.filtro.update((actual) => ({ ...actual, ...cambios }));
    this.cargar();
  }

  private cargarStockBajo(): void {
    this.productoService.listarStockBajo().subscribe({
      next: (productos) => this.stockBajo.set(productos),
      error: () => this.stockBajo.set([]), // el indicador es secundario: no bloquea la lista
    });
  }
}
