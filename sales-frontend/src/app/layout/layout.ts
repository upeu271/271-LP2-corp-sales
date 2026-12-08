import { Component, ElementRef, computed, effect, inject, signal, viewChild } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterOutlet } from '@angular/router';
import { filter, map } from 'rxjs';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatListModule } from '@angular/material/list';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { AuthService } from '../core/auth/auth-service';
import { Rol, SUPERVISOR_O_ADMIN } from '../core/auth/auth.model';

interface OpcionMenu {
  ruta: string;
  icono: string;
  texto: string;
  /** Si se indica, la opción solo se ve con alguno de estos roles (mismo criterio que la ruta). */
  roles?: readonly Rol[];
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
    MatTooltipModule,
  ],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);
  protected readonly menuAbierto = signal(true);

  private readonly opciones: OpcionMenu[] = [
    { ruta: '/inicio', icono: 'home', texto: 'Inicio' },
    { ruta: '/catalogo/categorias', icono: 'category', texto: 'Categorías' },
    { ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' },
    { ruta: '/ventas', icono: 'point_of_sale', texto: 'Ventas' },
    {
      ruta: '/ventas/reporte',
      icono: 'bar_chart',
      texto: 'Reporte de ventas',
      roles: SUPERVISOR_O_ADMIN,
    },
  ];

  /** Menú según el rol: computed lee auth.roles() y se recalcula solo al cambiar de usuario. */
  protected readonly opcionesVisibles = computed(() =>
    this.opciones.filter((opcion) => !opcion.roles || this.auth.tieneRol(...opcion.roles)),
  );

  /** "VENDEDOR" o "ADMIN · SUPERVISOR · VENDEDOR" bajo el nombre en la barra. */
  protected readonly rolesTexto = computed(() => this.auth.roles().join(' · '));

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
    return this.opcionesVisibles()
      .map((opcion) => opcion.ruta)
      .filter((ruta) => url === ruta || url.startsWith(`${ruta}/`))
      .sort((a, b) => b.length - a.length)[0];
  });

  private readonly principal = viewChild.required<ElementRef<HTMLElement>>('principal');

  /** Ruta sin query params: buscar o paginar no cuenta como "cambiar de página". */
  private readonly ruta = computed(() => this.url().split('?')[0]);
  private rutaAnterior: string | null = null;

  constructor() {
    /**
     * Semana 14 (accesibilidad): en una SPA el navegador no recarga la página, así que el foco se queda en
     * el enlace del menú que se pulsó y un lector de pantalla no anuncia nada. Al cambiar de ruta se mueve
     * el foco al <main>: el lector lee la nueva página y el siguiente Tab parte desde el contenido.
     */
    effect(() => {
      const ruta = this.ruta();
      if (this.rutaAnterior !== null && ruta !== this.rutaAnterior) {
        this.principal().nativeElement.focus();
      }
      this.rutaAnterior = ruta;
    });
  }

  protected irAlContenido(evento: Event): void {
    evento.preventDefault(); // sin esto el enlace #contenido cambiaría la URL del router
    this.principal().nativeElement.focus();
  }

  protected salir(): void {
    this.auth.logout();
  }

  protected alternarMenu(): void {
    this.menuAbierto.update((abierto) => !abierto);
  }
}
