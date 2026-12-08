import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

/**
 * Semana 14 (estabilización): /ventas/abc llamaba a GET /api/v1/ventas/NaN (Number('abc') = NaN) y la
 * pantalla mostraba "El parámetro 'id' tiene un valor inválido: NaN". Un :id que no es un entero positivo
 * no puede existir: se va directo a "Página no encontrada" sin molestar al backend.
 */
export const idValidoGuard: CanActivateFn = (route) => {
  const id = route.paramMap.get('id');
  return id !== null && /^[1-9]\d*$/.test(id)
    ? true
    : inject(Router).createUrlTree(['/no-encontrado']);
};
