import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';

@Component({
  selector: 'app-inicio',
  imports: [RouterLink, MatCardModule, MatButtonModule],
  template: `
    <h1>Bienvenido al Sistema de Ventas</h1>
    <p>Usa el menú de la izquierda para navegar entre los módulos.</p>

    <mat-card appearance="outlined" class="tarjeta">
      <mat-card-header>
        <mat-card-title>Catálogo</mat-card-title>
        <mat-card-subtitle>Categorías y productos</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <p>Registra las categorías y los productos del minimarket (precio, stock y categoría).</p>
      </mat-card-content>
      <mat-card-actions>
        <a matButton routerLink="/catalogo/categorias">Ir a categorías</a>
        <a matButton routerLink="/catalogo/productos">Ir a productos</a>
      </mat-card-actions>
    </mat-card>

    <mat-card appearance="outlined" class="tarjeta">
      <mat-card-header>
        <mat-card-title>Ventas</mat-card-title>
        <mat-card-subtitle>Cabecera y detalle</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <p>
          Registra ventas con varios productos, anúlalas y revisa el reporte por rango de fechas.
        </p>
      </mat-card-content>
      <mat-card-actions>
        <a matButton routerLink="/ventas/nueva">Nueva venta</a>
        <a matButton routerLink="/ventas">Ver ventas</a>
        <a matButton routerLink="/ventas/reporte">Reporte</a>
      </mat-card-actions>
    </mat-card>
  `,
  styles: `
    .tarjeta {
      max-width: 420px;
      margin-bottom: 16px;
    }
  `,
})
export class Inicio {}
