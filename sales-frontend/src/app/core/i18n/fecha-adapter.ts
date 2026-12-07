import { Injectable, Provider } from '@angular/core';
import {
  DateAdapter,
  MAT_DATE_LOCALE,
  NativeDateAdapter,
  provideNativeDateAdapter,
} from '@angular/material/core';

/**
 * NativeDateAdapter muestra la fecha según el locale (es-PE: "1/11/2026"), pero al LEER lo escrito
 * usa Date.parse, que entiende "1/11/2026" como 11 de enero (formato de EE. UU.) y "30/11/2026" como
 * fecha inválida. Este adaptador lee día/mes/año, como se escribe en Perú.
 */
@Injectable()
export class FechaAdapter extends NativeDateAdapter {
  override parse(valor: unknown, formato?: object): Date | null {
    if (typeof valor === 'string') {
      const partes = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(valor.trim());
      if (partes) {
        const [dia, mes, anio] = partes.slice(1).map(Number);
        const fecha = new Date(anio, mes - 1, dia);
        // new Date(2026, 1, 31) "se desborda" al 3 de marzo: eso es una fecha inválida.
        return fecha.getMonth() === mes - 1 ? fecha : this.invalid();
      }
    }
    return super.parse(valor, formato);
  }
}

/**
 * Providers del datepicker en español (Perú). Se registran en los componentes que usan
 * mat-datepicker (no en app.config) para que el código viaje en sus chunks lazy.
 */
export function provideFechasEs(): Provider[] {
  return [
    provideNativeDateAdapter(),
    { provide: DateAdapter, useClass: FechaAdapter },
    { provide: MAT_DATE_LOCALE, useValue: 'es-PE' },
  ];
}
