import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

/** Semana 14: destino de las URL que no existen (antes se redirigía al inicio sin decir nada). */
@Component({
  selector: 'app-no-encontrado',
  imports: [RouterLink, MatButtonModule, MatIconModule],
  template: `
    <h1><mat-icon>search_off</mat-icon> Página no encontrada</h1>
    <p>La dirección que escribiste no existe o el enlace está incompleto.</p>
    <a matButton="filled" routerLink="/inicio">Volver al inicio</a>
  `,
  styles: `
    h1 {
      display: flex;
      align-items: center;
      gap: 8px;
    }
  `,
})
export class NoEncontrado {}
