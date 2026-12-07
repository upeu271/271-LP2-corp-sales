import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { VentaService } from './venta-service';
import { Venta } from './venta.model';

describe('VentaService', () => {
  const url = `${environment.apiBaseUrl}/api/v1/ventas`;
  const venta: Venta = {
    id: 7,
    fecha: '2026-12-07T17:30:02.219741',
    estado: 'REGISTRADA',
    total: 37.7,
    detalles: [
      {
        productoId: 1,
        nombreProducto: 'Agua mineral 625 ml',
        cantidad: 2,
        precioUnitario: 1.5,
        subtotal: 3,
      },
    ],
  };
  let service: VentaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(VentaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('buscar envía estado, desde y hasta como query params', () => {
    let recibido: Venta[] | undefined;
    service
      .buscar({ estado: 'REGISTRADA', desde: '2026-11-01', hasta: '2026-11-30' })
      .subscribe((v) => (recibido = v));

    const req = httpMock.expectOne(() => true);
    expect(req.request.method).toBe('GET');
    expect(req.request.urlWithParams).toBe(
      `${url}?estado=REGISTRADA&desde=2026-11-01&hasta=2026-11-30`,
    );
    req.flush([venta]);
    expect(recibido).toEqual([venta]);
  });

  it('buscar no envía filtros null', () => {
    service.buscar({ estado: null, desde: null, hasta: '2026-12-07' }).subscribe();
    httpMock.expectOne(`${url}?hasta=2026-12-07`).flush([]);
    service.buscar().subscribe();
    httpMock.expectOne(url).flush([]);
  });

  it('crear hace POST solo con productoId y cantidad', () => {
    const request = { detalles: [{ productoId: 1, cantidad: 2 }] };
    service.crear(request).subscribe();
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(request);
    req.flush(venta, { status: 201, statusText: 'Created' });
  });

  it('crear propaga el 409 de stock insuficiente', () => {
    let error: HttpErrorResponse | undefined;
    service
      .crear({ detalles: [{ productoId: 5, cantidad: 26 }] })
      .subscribe({ error: (e) => (error = e) });
    httpMock.expectOne(url).flush(
      {
        status: 409,
        message: 'Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 26',
      },
      { status: 409, statusText: 'Conflict' },
    );
    expect(error?.status).toBe(409);
    expect(error?.error.message).toContain('disponible 25');
  });

  it('anular hace PATCH /ventas/{id}/anular sin cuerpo', () => {
    let anulada: Venta | undefined;
    service.anular(7).subscribe((v) => (anulada = v));
    const req = httpMock.expectOne(`${url}/7/anular`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toBeNull();
    req.flush({ ...venta, estado: 'ANULADA' });
    expect(anulada?.estado).toBe('ANULADA');
  });

  it('obtener hace GET /ventas/{id}', () => {
    service.obtener(7).subscribe();
    expect(httpMock.expectOne(`${url}/7`).request.method).toBe('GET');
  });

  it('reporte y topProductos envían el rango (y el límite)', () => {
    service.reporte('2026-12-01', '2026-12-07').subscribe();
    service.topProductos('2026-12-01', '2026-12-07', 5).subscribe();
    httpMock.expectOne(`${url}/reporte?desde=2026-12-01&hasta=2026-12-07`).flush({});
    httpMock.expectOne(`${url}/top-productos?desde=2026-12-01&hasta=2026-12-07&limite=5`).flush([]);
  });
});
