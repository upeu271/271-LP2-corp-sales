import { HttpErrorResponse, HttpEvent, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, switchMap, throwError } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AuthService } from '../auth/auth-service';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';

/** Rutas que NO llevan Authorization: el login no tiene token aún y el refresh manda el suyo en el cuerpo. */
const SIN_TOKEN = ['/api/v1/auth/login', '/api/v1/auth/refresh'];

export const MENSAJE_SIN_PERMISO = 'No tienes permiso para realizar esta operación.';
export const MENSAJE_SESION_EXPIRADA = 'Tu sesión expiró. Vuelve a iniciar sesión.';

function necesitaToken(req: HttpRequest<unknown>): boolean {
  // Solo a NUESTRO backend: el token no debe viajar a otros dominios (CDN, APIs de terceros).
  if (!req.url.startsWith(environment.apiBaseUrl)) {
    return false;
  }
  const ruta = req.url.slice(environment.apiBaseUrl.length).split('?')[0];
  return !SIN_TOKEN.includes(ruta);
}

/**
 * 1. Agrega `Authorization: Bearer <accessToken>`.
 * 2. Si el accessToken ya venció (claim exp), lo renueva ANTES de enviar (ahorra un 401).
 * 3. Si igual llega un 401, renueva UNA vez y reintenta; si la renovación falla, cierra la sesión y
 *    manda a /login?returnUrl=<pantalla actual>.
 * 4. 403 = con sesión pero sin el rol: avisa "No tienes permiso…" (la pantalla recibe el error igual).
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!necesitaToken(req)) {
    return next(req);
  }
  const auth = inject(AuthService);
  const router = inject(Router);
  const notificacion = inject(NotificacionService);
  let renovado = false;

  const enviar = (token: string | null) =>
    next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);

  const renovarYEnviar = (): Observable<HttpEvent<unknown>> => {
    renovado = true;
    return auth.refrescar().pipe(switchMap((nuevo) => enviar(nuevo)));
  };

  const primerIntento =
    auth.accessToken() && auth.accessTokenVencido() && auth.puedeRefrescar()
      ? renovarYEnviar()
      : enviar(auth.accessToken());

  // Una sola función para los errores del primer intento, del refresh y del reintento. (Ojo: catchError
  // NO atrapa los errores del observable que él mismo devuelve; por eso el reintento se encadena con
  // su propio catchError(manejarError).)
  const manejarError = (err: unknown): Observable<HttpEvent<unknown>> => {
    if (err instanceof HttpErrorResponse && err.status === 401) {
      if (!renovado && auth.puedeRefrescar()) {
        return renovarYEnviar().pipe(catchError(manejarError)); // un solo reintento
      }
      // Sin refreshToken, refreshToken rechazado o el reintento también dio 401: fin de la sesión.
      if (auth.autenticado()) {
        notificacion.error(MENSAJE_SESION_EXPIRADA);
      }
      auth.logout(router.url);
    } else if (err instanceof HttpErrorResponse && err.status === 403) {
      notificacion.error(MENSAJE_SIN_PERMISO);
    }
    return throwError(() => err);
  };

  return primerIntento.pipe(catchError(manejarError));
};
