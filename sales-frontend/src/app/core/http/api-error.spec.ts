import { HttpErrorResponse } from '@angular/common/http';
import { apiErrorDe, mensajeDeError } from './api-error';

describe('api-error', () => {
  it('usa el "message" del cuerpo de error del backend', () => {
    const err = new HttpErrorResponse({
      status: 409,
      error: { status: 409, message: 'No se puede eliminar la categoría' },
    });
    expect(mensajeDeError(err)).toBe('No se puede eliminar la categoría');
  });

  it('expone los errores por campo de un 400', () => {
    const err = new HttpErrorResponse({
      status: 400,
      error: { status: 400, message: 'Error de validación', errores: { nombre: 'obligatorio' } },
    });
    expect(apiErrorDe(err)?.errores).toEqual({ nombre: 'obligatorio' });
  });

  it('explica el status 0 (backend caído o CORS)', () => {
    expect(mensajeDeError(new HttpErrorResponse({ status: 0 }))).toContain('CORS');
  });

  it('usa el mensaje por defecto si el cuerpo no es un ApiError', () => {
    expect(mensajeDeError(new HttpErrorResponse({ status: 404, error: 'texto' }), 'Falló')).toBe(
      'Falló',
    );
    expect(mensajeDeError(new Error('x'), 'Falló')).toBe('Falló');
  });
});
