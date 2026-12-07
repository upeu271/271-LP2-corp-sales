import { HttpInterceptorFn } from '@angular/common/http';

export const TRACE_ID_HEADER = 'X-Trace-ID';

/**
 * Agrega a cada petición un identificador de traza. El CorrelationIdFilter del backend lo reutiliza,
 * lo escribe en cada línea de log y lo devuelve en la respuesta: así un error que ve el usuario
 * se puede buscar en el log del servidor.
 */
export const traceIdInterceptor: HttpInterceptorFn = (req, next) => {
  if (req.headers.has(TRACE_ID_HEADER)) {
    return next(req);
  }
  return next(req.clone({ setHeaders: { [TRACE_ID_HEADER]: crypto.randomUUID() } }));
};
