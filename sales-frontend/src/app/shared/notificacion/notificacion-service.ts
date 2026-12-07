import { Injectable, Injector, inject } from '@angular/core';
import type { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

/**
 * Mensajes breves al pie de la pantalla (MatSnackBar), reutilizables por cualquier feature.
 *
 * Semana 13 (optimización): los interceptores usan este service, así que todo lo que importe termina en el
 * bundle INICIAL (main.js), el que se descarga antes de mostrar incluso el login. MatSnackBar arrastra el
 * overlay de CDK y parte de Material (~200 kB sin comprimir), y solo hace falta cuando hay algo que avisar.
 * Por eso se importa con import() la primera vez que se usa: el navegador lo baja como un chunk aparte.
 * El "import type" de arriba solo trae los TIPOS (se borra al compilar), no el código.
 */
@Injectable({ providedIn: 'root' })
export class NotificacionService {
  private readonly injector = inject(Injector);
  private snackBar?: Promise<MatSnackBar>;

  exito(mensaje: string): void {
    this.abrir(mensaje, 'OK', { duration: 3000 });
  }

  error(mensaje: string): void {
    this.abrir(mensaje, 'Cerrar', { duration: 8000, panelClass: 'snack-error' });
  }

  private abrir(mensaje: string, accion: string, config: MatSnackBarConfig): void {
    this.snackBar ??= import('@angular/material/snack-bar').then((m) =>
      this.injector.get(m.MatSnackBar),
    );
    void this.snackBar.then((snackBar) => snackBar.open(mensaje, accion, config));
  }
}
