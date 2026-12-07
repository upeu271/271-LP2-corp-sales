import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { errorInterceptor } from './error-interceptor';

describe('errorInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  const notificacion = { error: vi.fn(), exito: vi.fn() };

  beforeEach(() => {
    notificacion.error.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('avisa los 5xx con el mensaje del backend y el X-Trace-ID, y re-lanza el error', () => {
    const recibido = vi.fn();
    http.get('/x').subscribe({ error: recibido });
    httpMock
      .expectOne('/x')
      .flush(
        { status: 500, message: 'Error interno del servidor' },
        { status: 500, statusText: 'Server Error', headers: { 'X-Trace-ID': '0123456789abcdef' } },
      );
    expect(notificacion.error).toHaveBeenCalledWith('Error interno del servidor (traza 01234567)');
    expect(recibido).toHaveBeenCalled();
  });

  it('avisa cuando no hay conexión o CORS bloquea la respuesta (status 0)', () => {
    http.get('/x').subscribe({ error: () => undefined });
    httpMock.expectOne('/x').error(new ProgressEvent('error'), { status: 0 });
    expect(notificacion.error.mock.calls[0][0]).toContain('No se pudo conectar con el servidor');
  });

  it('NO avisa los 4xx: los resuelve cada pantalla', () => {
    const recibido = vi.fn();
    http.delete('/x').subscribe({ error: recibido });
    httpMock
      .expectOne('/x')
      .flush({ status: 409, message: 'conflicto' }, { status: 409, statusText: 'Conflict' });
    expect(notificacion.error).not.toHaveBeenCalled();
    expect(recibido).toHaveBeenCalled();
  });
});
