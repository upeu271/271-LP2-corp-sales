import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TRACE_ID_HEADER, traceIdInterceptor } from './trace-id-interceptor';

describe('traceIdInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([traceIdInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('agrega un X-Trace-ID (UUID) distinto a cada petición', () => {
    http.get('/a').subscribe();
    http.get('/b').subscribe();
    const a = httpMock.expectOne('/a').request.headers.get(TRACE_ID_HEADER);
    const b = httpMock.expectOne('/b').request.headers.get(TRACE_ID_HEADER);
    expect(a).toMatch(/^[0-9a-f-]{36}$/);
    expect(b).not.toEqual(a);
  });

  it('respeta un X-Trace-ID que ya venga en la petición', () => {
    http.get('/c', { headers: { [TRACE_ID_HEADER]: 'abc-123' } }).subscribe();
    expect(httpMock.expectOne('/c').request.headers.get(TRACE_ID_HEADER)).toBe('abc-123');
  });
});
