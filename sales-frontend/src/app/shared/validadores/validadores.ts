import { AbstractControl, ValidationErrors } from '@angular/forms';

/**
 * Validador propio: el stock y la cantidad son Integer en el backend; 2.5 unidades no tiene sentido.
 * (Semana 8 lo definía en producto-form.ts; en la semana 9 también lo usa el formulario de ventas.)
 */
export function entero(control: AbstractControl): ValidationErrors | null {
  const valor = control.value;
  return valor === null || valor === '' || Number.isInteger(valor) ? null : { entero: true };
}
