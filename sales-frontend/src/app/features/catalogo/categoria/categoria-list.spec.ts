import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthService } from '../../../core/auth/auth-service';
import { AuthFalso, proveerAuthFalso } from '../../../core/auth/testing/auth-falso';
import { MatDialog } from '@angular/material/dialog';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaList } from './categoria-list';
import { CategoriaService } from './categoria-service';
import { Categoria } from './categoria.model';

describe('CategoriaList', () => {
  const categorias: Categoria[] = [
    { id: 1, nombre: 'Bebidas', descripcion: 'Gaseosas, aguas y jugos' },
    { id: 2, nombre: 'Abarrotes', descripcion: null },
  ];
  const servicio = { listar: vi.fn(), eliminar: vi.fn() };
  const dialogo = { open: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  let fixture: ComponentFixture<CategoriaList>;

  async function crear(): Promise<HTMLElement> {
    fixture = TestBed.createComponent(CategoriaList);
    await fixture.whenStable();
    return fixture.nativeElement;
  }

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [CategoriaList],
      providers: [
        provideRouter([]),
        proveerAuthFalso(), // ADMIN + SUPERVISOR + VENDEDOR: ve todos los botones
        { provide: CategoriaService, useValue: servicio },
        { provide: MatDialog, useValue: dialogo },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
  });

  it('pinta una fila por categoría', async () => {
    servicio.listar.mockReturnValue(of(categorias));
    const el = await crear();
    const filas = el.querySelectorAll('tr[mat-row]');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('Bebidas');
    expect(filas[1].textContent).toContain('—'); // descripción null
  });

  it('muestra un aviso si no hay categorías', async () => {
    servicio.listar.mockReturnValue(of([]));
    const el = await crear();
    expect(el.textContent).toContain('No hay categorías registradas.');
  });

  it('al eliminar con 409 muestra el mensaje del backend y no recarga', async () => {
    servicio.listar.mockReturnValue(of(categorias));
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    const mensaje =
      "No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)";
    servicio.eliminar.mockReturnValue(
      throwError(
        () => new HttpErrorResponse({ status: 409, error: { status: 409, message: mensaje } }),
      ),
    );
    const el = await crear();

    (el.querySelector('button[aria-label="Eliminar Bebidas"]') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(servicio.eliminar).toHaveBeenCalledWith(1);
    expect(el.querySelector('[role="alert"]')?.textContent).toContain(mensaje);
    expect(servicio.listar).toHaveBeenCalledTimes(1);
  });

  it('si el usuario cancela el diálogo no llama al backend', async () => {
    servicio.listar.mockReturnValue(of(categorias));
    dialogo.open.mockReturnValue({ afterClosed: () => of(false) });
    const el = await crear();

    (el.querySelector('button[aria-label="Eliminar Abarrotes"]') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(servicio.eliminar).not.toHaveBeenCalled();
  });

  it('al eliminar con éxito notifica y recarga la lista', async () => {
    servicio.listar.mockReturnValue(of(categorias));
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    servicio.eliminar.mockReturnValue(of(undefined));
    const el = await crear();

    (el.querySelector('button[aria-label="Eliminar Abarrotes"]') as HTMLButtonElement).click();
    await fixture.whenStable();

    expect(notificacion.exito).toHaveBeenCalledWith('Categoría "Abarrotes" eliminada.');
    expect(servicio.listar).toHaveBeenCalledTimes(2);
  });

  it('sin rol ADMIN no ofrece crear, editar ni eliminar (ni la columna de acciones)', async () => {
    (TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['SUPERVISOR', 'VENDEDOR']);
    servicio.listar.mockReturnValue(of(categorias));
    const el = await crear();

    expect(el.querySelectorAll('tr[mat-row]').length).toBe(categorias.length);
    expect(el.textContent).not.toContain('Nueva categoría');
    expect(el.querySelector('button[aria-label^="Eliminar"]')).toBeNull();
    expect(el.querySelector('a[aria-label^="Editar"]')).toBeNull();
    expect(el.querySelectorAll('th[mat-header-cell]').length).toBe(3);
  });
});
