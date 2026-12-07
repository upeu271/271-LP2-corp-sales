import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../../environments/environment';
import { CategoriaService } from './categoria-service';
import { Categoria } from './categoria.model';

describe('CategoriaService', () => {
  const url = `${environment.apiBaseUrl}/api/v1/categorias`;
  let service: CategoriaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(CategoriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  // Falla si quedó alguna petición sin atender o si se hizo una que el test no esperaba.
  afterEach(() => httpMock.verify());

  it('listar hace GET /api/v1/categorias y devuelve el arreglo', () => {
    const datos: Categoria[] = [
      { id: 1, nombre: 'Bebidas', descripcion: 'Gaseosas, aguas y jugos' },
      { id: 2, nombre: 'Abarrotes', descripcion: null },
    ];
    let recibido: Categoria[] | undefined;
    service.listar().subscribe((c) => (recibido = c));

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush(datos);

    expect(recibido).toEqual(datos);
  });

  it('obtener hace GET /api/v1/categorias/{id}', () => {
    service.obtener(3).subscribe();
    const req = httpMock.expectOne(`${url}/3`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 3, nombre: 'Limpieza', descripcion: null });
  });

  it('crear hace POST con el cuerpo', () => {
    const body = { nombre: 'Lácteos', descripcion: 'Leche y derivados' };
    service.crear(body).subscribe();
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 4, ...body }, { status: 201, statusText: 'Created' });
  });

  it('actualizar hace PUT /api/v1/categorias/{id}', () => {
    const body = { nombre: 'Bebidas', descripcion: null };
    service.actualizar(1, body).subscribe();
    const req = httpMock.expectOne(`${url}/1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 1, ...body });
  });

  it('eliminar hace DELETE y propaga el 409 del backend', () => {
    let status = 0;
    service.eliminar(1).subscribe({ error: (err) => (status = err.status) });
    const req = httpMock.expectOne(`${url}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(
      { status: 409, message: 'No se puede eliminar la categoría' },
      { status: 409, statusText: 'Conflict' },
    );
    expect(status).toBe(409);
  });
});
