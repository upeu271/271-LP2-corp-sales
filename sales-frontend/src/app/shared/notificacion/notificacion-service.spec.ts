import { TestBed } from '@angular/core/testing';
import { MatSnackBar } from '@angular/material/snack-bar';
import { NotificacionService } from './notificacion-service';

describe('NotificacionService (MatSnackBar cargado con import())', () => {
  const snackBar = { open: vi.fn() };

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({ providers: [{ provide: MatSnackBar, useValue: snackBar }] });
  });

  it('abre el snackbar cuando termina de cargar el chunk, y lo reutiliza', async () => {
    const servicio = TestBed.inject(NotificacionService);

    servicio.exito('Categoría guardada');
    expect(snackBar.open).not.toHaveBeenCalled(); // el import() todavía no se resolvió
    await vi.waitFor(() => expect(snackBar.open).toHaveBeenCalledTimes(1));

    servicio.error('Sin conexión');
    await vi.waitFor(() => expect(snackBar.open).toHaveBeenCalledTimes(2));

    expect(snackBar.open).toHaveBeenNthCalledWith(1, 'Categoría guardada', 'OK', {
      duration: 3000,
    });
    expect(snackBar.open).toHaveBeenNthCalledWith(2, 'Sin conexión', 'Cerrar', {
      duration: 8000,
      panelClass: 'snack-error',
    });
  });
});
