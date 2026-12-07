import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

/** Destino del rolGuard cuando el usuario tiene sesión pero no el rol que pide la ruta. */
@Component({
  selector: 'app-sin-permiso',
  imports: [RouterLink, MatButtonModule, MatIconModule],
  template: `
    <h1><mat-icon>lock</mat-icon> No tienes permiso</h1>
    <p>
      No tienes permiso para entrar a esa pantalla. Si crees que es un error, pide a un
      administrador que te asigne el rol correspondiente.
    </p>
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
export class SinPermiso {}
