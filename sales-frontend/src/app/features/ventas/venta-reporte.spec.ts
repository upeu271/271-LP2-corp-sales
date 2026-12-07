import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { LIMITE_TOP, VentaReporte } from './venta-reporte';
import { VentaService } from './venta-service';

describe('VentaReporte', () => {
  const servicio = { reporte: vi.fn(), topProductos: vi.fn() };
  let fixture: ComponentFixture<VentaReporte>;
  let el: HTMLElement;

  beforeEach(() => {
    vi.resetAllMocks();
    vi.useFakeTimers({ toFake: ['Date'] });
    vi.setSystemTime(new Date(2026, 11, 7, 10, 0)); // "hoy" = 7 de diciembre de 2026
    servicio.reporte.mockReturnValue(
      of({
        desde: '2026-12-01',
        hasta: '2026-12-07',
        agregado: { cantidadVentas: 2, totalVendido: 87.1, ticketPromedio: 43.55 },
        ventas: [
          {
            id: 6,
            fecha: '2026-12-05T16:20:00',
            estado: 'REGISTRADA',
            total: 44.7,
            cantidadDetalles: 3,
          },
          {
            id: 5,
            fecha: '2026-12-01T08:50:00',
            estado: 'REGISTRADA',
            total: 42.4,
            cantidadDetalles: 3,
          },
        ],
      }),
    );
    servicio.topProductos.mockReturnValue(
      of([
        {
          productoId: 1,
          nombreProducto: 'Agua mineral 625 ml',
          cantidadVendida: 4,
          totalVendido: 6,
        },
      ]),
    );
    TestBed.configureTestingModule({
      imports: [VentaReporte],
      providers: [provideRouter([]), { provide: VentaService, useValue: servicio }],
    });
  });

  afterEach(() => vi.useRealTimers());

  it('por defecto consulta del 1 del mes a hoy y pinta tarjetas y top de productos', async () => {
    fixture = TestBed.createComponent(VentaReporte);
    await fixture.whenStable();
    el = fixture.nativeElement;

    expect(servicio.reporte).toHaveBeenCalledWith('2026-12-01', '2026-12-07');
    expect(servicio.topProductos).toHaveBeenCalledWith('2026-12-01', '2026-12-07', LIMITE_TOP);
    const valores = [...el.querySelectorAll('.tarjetas .valor')].map((v) => v.textContent?.trim());
    expect(valores).toEqual(['2', 'S/ 87.10', 'S/ 43.55']);
    expect(el.textContent).toContain('Agua mineral 625 ml');
    expect(el.querySelectorAll('tr[mat-row]').length).toBe(3); // 1 del top + 2 ventas
  });
});
