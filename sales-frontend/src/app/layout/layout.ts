import { Component, computed, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';

interface OpcionMenu {
  ruta: string;
  icono: string;
  texto: string;
}

/** Marco de la aplicación: barra superior + menú lateral + <router-outlet> para las páginas hijas. */
@Component({
  selector: 'app-layout',
  imports: [
    RouterOutlet,
    RouterLink,
    MatToolbarModule,
    MatSidenavModule,
    MatListModule,
    MatIconModule,
    MatButtonModule,
  ],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {
  private readonly router = inject(Router);
  protected readonly menuAbierto = signal(true);

  protected readonly opciones: OpcionMenu[] = [
    { ruta: '/inicio', icono: 'home', texto: 'Inicio' },
    { ruta: '/catalogo/categorias', icono: 'category', texto: 'Categorías' },
    { ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' },
    { ruta: '/ventas', icono: 'point_of_sale', texto: 'Ventas' },
    { ruta: '/ventas/reporte', icono: 'bar_chart', texto: 'Reporte de ventas' },
  ];

  private readonly url = toSignal(
    this.router.events.pipe(
      filter((evento) => evento instanceof NavigationEnd),
      map(() => this.router.url),
    ),
    { initialValue: this.router.url },
  );

  /**
   * Opción resaltada = la de ruta MÁS LARGA que sea prefijo de la URL. Con routerLinkActive,
   * en /ventas/reporte se marcarían dos opciones (Ventas y Reporte), porque /ventas también es prefijo.
   */
  protected readonly rutaActiva = computed(() => {
    const url = this.url().split('?')[0];
    return this.opciones
      .map((opcion) => opcion.ruta)
      .filter((ruta) => url === ruta || url.startsWith(`${ruta}/`))
      .sort((a, b) => b.length - a.length)[0];
  });

  protected alternarMenu(): void {
    this.menuAbierto.update((abierto) => !abierto);
  }
}
