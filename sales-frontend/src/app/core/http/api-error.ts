import { HttpErrorResponse } from '@angular/common/http';

/** Cuerpo de error que devuelve el GlobalExceptionHandler del backend. */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  /** Solo en errores de validación (400): mensaje por campo. */
  errores?: Record<string, string>;
}

function esApiError(body: unknown): body is ApiError {
  return typeof body === 'object' && body !== null && 'message' in body && 'status' in body;
}

/** Devuelve el cuerpo ApiError si el backend lo envió. */
export function apiErrorDe(err: unknown): ApiError | null {
  return err instanceof HttpErrorResponse && esApiError(err.error) ? err.error : null;
}

/** Traduce cualquier error HTTP a un mensaje que el usuario pueda leer. */
export function mensajeDeError(err: unknown, porDefecto = 'Ocurrió un error inesperado.'): string {
  if (!(err instanceof HttpErrorResponse)) {
    return porDefecto;
  }
  if (err.status === 0) {
    // status 0 = la petición ni siquiera obtuvo respuesta legible: servidor caído o CORS rechazado.
    return 'No se pudo conectar con el servidor. Verifica que el backend esté arriba y que permita este origen (CORS).';
  }
  const body = apiErrorDe(err);
  if (body?.message) {
    return body.message;
  }
  if (err.status === 502 || err.status === 503 || err.status === 504) {
    // Semana 14: el proxy (nginx) no llega al backend: caído, reiniciándose o sobrecargado.
    return 'El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.';
  }
  return err.status >= 500 ? 'Error interno del servidor.' : porDefecto;
}
