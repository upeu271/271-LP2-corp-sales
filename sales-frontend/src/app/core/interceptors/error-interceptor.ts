import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { mensajeDeError } from '../http/api-error';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { TRACE_ID_HEADER } from './trace-id-interceptor';

/**
 * Manejo GLOBAL de errores HTTP: los que ninguna pantalla puede resolver (sin conexión/CORS = 0,
 * error del servidor = 5xx) se avisan aquí con un snackbar que incluye el X-Trace-ID.
 * Los 4xx (400 validación, 404, 409 conflicto) se re-lanzan sin aviso para que cada componente
 * muestre el mensaje del backend donde corresponde.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificacion = inject(NotificacionService);
  return next(req).pipe(
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse && (err.status === 0 || err.status >= 500)) {
        const traza = err.headers.get(TRACE_ID_HEADER) ?? req.headers.get(TRACE_ID_HEADER);
        notificacion.error(`${mensajeDeError(err)}${traza ? ` (traza ${traza.slice(0, 8)})` : ''}`);
      }
      return throwError(() => err);
    }),
  );
};
