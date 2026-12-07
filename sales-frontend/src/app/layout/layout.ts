import { Component, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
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
    RouterLinkActive,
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
  protected readonly menuAbierto = signal(true);

  protected readonly opciones: OpcionMenu[] = [
    { ruta: '/inicio', icono: 'home', texto: 'Inicio' },
    { ruta: '/catalogo/categorias', icono: 'category', texto: 'Categorías' },
    { ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' },
  ];

  protected alternarMenu(): void {
    this.menuAbierto.update((abierto) => !abierto);
  }
}
