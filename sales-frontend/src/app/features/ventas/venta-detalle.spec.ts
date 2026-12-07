import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthService } from '../../core/auth/auth-service';
import { AuthFalso, proveerAuthFalso } from '../../core/auth/testing/auth-falso';
import { MatDialog } from '@angular/material/dialog';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { VentaDetalle } from './venta-detalle';
import { VentaService } from './venta-service';
import { Venta } from './venta.model';

describe('VentaDetalle', () => {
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
      {
        productoId: 2,
        nombreProducto: 'Gaseosa 1.5 L',
        cantidad: 3,
        precioUnitario: 6.9,
        subtotal: 20.7,
      },
    ],
  };
  const servicio = { obtener: vi.fn(), anular: vi.fn() };
  const dialogo = { open: vi.fn() };
  let fixture: ComponentFixture<VentaDetalle>;
  let el: HTMLElement;

  async function crear(id: string): Promise<void> {
    fixture = TestBed.createComponent(VentaDetalle);
    fixture.componentRef.setInput('id', id);
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [VentaDetalle],
      providers: [
        provideRouter([]),
        proveerAuthFalso(), // ADMIN + SUPERVISOR + VENDEDOR: ve todos los botones
        { provide: VentaService, useValue: servicio },
        { provide: MatDialog, useValue: dialogo },
        { provide: NotificacionService, useValue: { exito: vi.fn(), error: vi.fn() } },
      ],
    });
  });

  it('muestra cabecera, líneas y total; al anular pasa a ANULADA y oculta el botón', async () => {
    servicio.obtener.mockReturnValue(of(venta));
    servicio.anular.mockReturnValue(of({ ...venta, estado: 'ANULADA' }));
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    await crear('7');

    expect(servicio.obtener).toHaveBeenCalledWith(7);
    expect(el.querySelector('mat-card-title')?.textContent).toContain('Venta N.º 7');
    expect(el.querySelector('mat-card-subtitle')?.textContent).toContain('07/12/2026 17:30');
    expect(el.querySelectorAll('tr[mat-row]').length).toBe(2);
    expect(el.querySelector('tr[mat-footer-row]')?.textContent).toContain('S/ 37.70');

    (el.querySelector('.boton-anular') as HTMLButtonElement).click();
    await fixture.whenStable();
    expect(servicio.anular).toHaveBeenCalledWith(7);
    expect(el.querySelector('.estado-venta')?.textContent).toBe('ANULADA');
    expect(el.querySelector('.boton-anular')).toBeNull();
  });

  it('una venta inexistente muestra el 404 del backend', async () => {
    servicio.obtener.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 404,
            error: { status: 404, message: 'Venta no encontrada: 99' },
          }),
      ),
    );
    await crear('99');
    expect(el.querySelector('.alerta-error')?.textContent).toContain('Venta no encontrada: 99');
    expect(el.querySelector('mat-card')).toBeNull();
  });

  it('como VENDEDOR no ofrece anular (computed puedeAnular)', async () => {
    (TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['VENDEDOR']);
    servicio.obtener.mockReturnValue(of(venta));
    await crear('7');

    expect(el.textContent).toContain('Venta N.º 7');
    expect(el.querySelector('.boton-anular')).toBeNull();
  });
});
