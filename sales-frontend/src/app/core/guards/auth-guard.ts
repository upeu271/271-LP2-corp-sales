import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth-service';

/**
 * Solo deja entrar con sesión. Si no hay, devuelve un UrlTree a /login?returnUrl=<a dónde iba>:
 * tras iniciar sesión, la pantalla de login vuelve ahí.
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  if (auth.autenticado()) {
    return true;
  }
  return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
};
