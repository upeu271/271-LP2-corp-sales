import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthService } from '../../core/auth/auth-service';
import { AuthFalso, proveerAuthFalso } from '../../core/auth/testing/auth-falso';
import { MatDialog } from '@angular/material/dialog';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../shared/notificacion/notificacion-service';
import { VentaList } from './venta-list';
import { VentaService } from './venta-service';
import { Venta } from './venta.model';

describe('VentaList', () => {
  const ventas: Venta[] = [
    { id: 6, fecha: '2026-12-05T16:20:00', estado: 'REGISTRADA', total: 44.7, detalles: [] },
    { id: 3, fecha: '2026-11-18T11:05:00', estado: 'ANULADA', total: 37.8, detalles: [] },
  ];
  const servicio = { buscar: vi.fn(), anular: vi.fn() };
  const dialogo = { open: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  let fixture: ComponentFixture<VentaList>;
  let el: HTMLElement;

  async function crear(): Promise<void> {
    fixture = TestBed.createComponent(VentaList);
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  beforeEach(() => {
    vi.resetAllMocks();
    servicio.buscar.mockReturnValue(of(ventas));
    TestBed.configureTestingModule({
      imports: [VentaList],
      providers: [
        provideRouter([]),
        proveerAuthFalso(), // ADMIN + SUPERVISOR + VENDEDOR: ve todos los botones
        { provide: VentaService, useValue: servicio },
        { provide: MatDialog, useValue: dialogo },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
  });

  it('lista las ventas sin filtros y solo ofrece anular las REGISTRADAS', async () => {
    await crear();
    expect(servicio.buscar).toHaveBeenCalledWith({ estado: null, desde: null, hasta: null });
    const filas = el.querySelectorAll('tr[mat-row]');
    expect(filas[0].textContent).toContain('05/12/2026 16:20');
    expect(filas[0].textContent).toContain('S/ 44.70');
    expect(filas[0].querySelector('button[aria-label="Anular"]')).not.toBeNull();
    expect(filas[1].querySelector('button[aria-label="Anular"]')).toBeNull();
  });

  it('el rango de fechas viaja como yyyy-MM-dd (fecha local, sin pasar a UTC)', async () => {
    await crear();
    fixture.componentInstance['filtros'].setValue({
      desde: new Date(2026, 10, 1, 23, 30), // 1 de noviembre, 23:30 hora local
      hasta: new Date(2026, 10, 30),
      estado: 'REGISTRADA',
    });
    await new Promise((r) => setTimeout(r, 350)); // debounceTime(300)
    expect(servicio.buscar).toHaveBeenLastCalledWith({
      estado: 'REGISTRADA',
      desde: '2026-11-01',
      hasta: '2026-11-30',
    });
  });

  it('anular pide confirmación, hace PATCH, notifica y recarga', async () => {
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    servicio.anular.mockReturnValue(of({ ...ventas[0], estado: 'ANULADA' }));
    await crear();
    (el.querySelector('button[aria-label="Anular"]') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(dialogo.open.mock.lastCall![1].data.mensaje).toContain('venta N.º 6 por S/ 44.70');
    expect(servicio.anular).toHaveBeenCalledWith(6);
    expect(notificacion.exito).toHaveBeenCalledWith('Venta N.º 6 anulada; stock repuesto.');
    expect(servicio.buscar).toHaveBeenCalledTimes(2);
  });

  it('si se cancela el diálogo no anula', async () => {
    dialogo.open.mockReturnValue({ afterClosed: () => of(false) });
    await crear();
    (el.querySelector('button[aria-label="Anular"]') as HTMLButtonElement).click();
    expect(servicio.anular).not.toHaveBeenCalled();
  });

  it('un 409 (ya anulada por otra persona) muestra el mensaje del backend y refresca', async () => {
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    servicio.anular.mockReturnValue(
      throwError(
        () =>
          new HttpErrorResponse({
            status: 409,
            error: { status: 409, message: 'La venta 6 ya está anulada' },
          }),
      ),
    );
    await crear();
    (el.querySelector('button[aria-label="Anular"]') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(el.querySelector('.alerta-error')?.textContent).toContain('La venta 6 ya está anulada');
    expect(servicio.buscar).toHaveBeenCalledTimes(2);
  });

  it('como VENDEDOR no ve "Anular" ni el botón del reporte', async () => {
    (TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['VENDEDOR']);
    await crear();

    expect(el.querySelectorAll('tr[mat-row]').length).toBe(2);
    expect(el.querySelector('button[aria-label="Anular"]')).toBeNull();
    expect(el.querySelector('a[href="/ventas/reporte"]')).toBeNull();
    expect(el.querySelector('a[href="/ventas/nueva"]')).not.toBeNull();
  });

  it('la directiva reacciona al cambio de sesión: al pasar a SUPERVISOR aparece "Anular"', async () => {
    const auth = TestBed.inject(AuthService) as unknown as AuthFalso;
    auth.comoUsuario(['VENDEDOR']);
    await crear();
    expect(el.querySelector('button[aria-label="Anular"]')).toBeNull();

    auth.comoUsuario(['SUPERVISOR']);
    await fixture.whenStable();
    expect(el.querySelector('button[aria-label="Anular"]')).not.toBeNull();
  });
});
