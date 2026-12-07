import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../../environments/environment';
import { ProductoService } from './producto-service';
import { Pagina, Producto } from './producto.model';

describe('ProductoService', () => {
  const url = `${environment.apiBaseUrl}/api/v1/productos`;
  const agua: Producto = {
    id: 1,
    nombre: 'Agua mineral 625 ml',
    precio: 1.5,
    stock: 120,
    categoria: { id: 1, nombre: 'Bebidas' },
  };
  let service: ProductoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProductoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('buscar envía page, size, sort, q y categoriaId como query params', () => {
    const pagina: Pagina<Producto> = {
      content: [agua],
      page: 1,
      size: 5,
      totalElements: 6,
      totalPages: 2,
      first: false,
      last: true,
    };
    let recibido: Pagina<Producto> | undefined;
    service
      .buscar({ q: '  agua ', categoriaId: 1, page: 1, size: 5, sort: 'precio,desc' })
      .subscribe((p) => (recibido = p));

    const req = httpMock.expectOne((r) => r.url === url);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('page')).toBe('1');
    expect(req.request.params.get('size')).toBe('5');
    expect(req.request.params.get('sort')).toBe('precio,desc');
    expect(req.request.params.get('q')).toBe('agua'); // recortado
    expect(req.request.params.get('categoriaId')).toBe('1');
    expect(req.request.urlWithParams).toBe(
      `${url}?page=1&size=5&q=agua&categoriaId=1&sort=precio,desc`,
    );
    req.flush(pagina);
    expect(recibido).toEqual(pagina);
  });

  it('buscar no envía q vacío ni categoriaId null', () => {
    service.buscar({ q: '   ', categoriaId: null, page: 0, size: 10 }).subscribe();
    const req = httpMock.expectOne(`${url}?page=0&size=10`);
    expect(req.request.params.keys()).toEqual(['page', 'size']);
    req.flush({ content: [], page: 0, size: 10, totalElements: 0, totalPages: 0 });
  });

  it('listarStockBajo usa el umbral del backend si no se indica', () => {
    service.listarStockBajo().subscribe();
    httpMock.expectOne(`${url}/stock-bajo`).flush([]);
    service.listarStockBajo(40).subscribe();
    httpMock.expectOne(`${url}/stock-bajo?umbral=40`).flush([agua]);
  });

  it('obtener hace GET /productos/{id}', () => {
    let recibido: Producto | undefined;
    service.obtener(1).subscribe((p) => (recibido = p));
    const req = httpMock.expectOne(`${url}/1`);
    expect(req.request.method).toBe('GET');
    req.flush(agua);
    expect(recibido?.categoria.nombre).toBe('Bebidas');
  });

  it('crear hace POST con categoriaId (no el objeto categoría)', () => {
    const body = { nombre: 'Yogurt 1 L', precio: 7.5, stock: 5, categoriaId: 4 };
    service.crear(body).subscribe();
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush(
      { id: 9, ...body, categoria: { id: 4, nombre: 'Lácteos' } },
      { status: 201, statusText: 'Created' },
    );
  });

  it('actualizar hace PUT /productos/{id}', () => {
    const body = { nombre: 'Agua mineral 625 ml', precio: 1.8, stock: 100, categoriaId: 1 };
    service.actualizar(1, body).subscribe();
    const req = httpMock.expectOne(`${url}/1`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(body);
    req.flush({ ...agua, precio: 1.8, stock: 100 });
  });

  it('eliminar hace DELETE y propaga el 409 del backend', () => {
    let status: number | undefined;
    service.eliminar(1).subscribe({ error: (e) => (status = e.status) });
    const req = httpMock.expectOne(`${url}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(
      {
        status: 409,
        message:
          "No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas",
      },
      { status: 409, statusText: 'Conflict' },
    );
    expect(status).toBe(409);
  });
});
