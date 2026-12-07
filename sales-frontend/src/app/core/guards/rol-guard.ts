import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateChildFn, CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth-service';
import { Rol } from '../auth/auth.model';

/**
 * Lee `data: { roles: [...] }` de la ruta. Sin `roles` = cualquier usuario con sesión.
 * Se registra como canActivateChild en la ruta del layout: así revisa TODAS las páginas hijas sin
 * repetir el guard en cada una. OJO: esto solo oculta pantallas; quien protege los datos es el backend
 * (un usuario puede llamar a la API con curl saltándose Angular).
 */
export const rolGuard: CanActivateFn & CanActivateChildFn = (route: ActivatedRouteSnapshot) => {
  const roles = route.data['roles'] as readonly Rol[] | undefined;
  if (!roles?.length || inject(AuthService).tieneRol(...roles)) {
    return true;
  }
  return inject(Router).createUrlTree(['/sin-permiso']);
};
