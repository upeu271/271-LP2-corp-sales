import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpErrorResponse } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { AuthService } from '../../../core/auth/auth-service';
import { AuthFalso, proveerAuthFalso } from '../../../core/auth/testing/auth-falso';
import { MatDialog } from '@angular/material/dialog';
import { of, throwError } from 'rxjs';
import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
import { CategoriaService } from '../categoria/categoria-service';
import { DEBOUNCE_BUSQUEDA_MS, ProductoList } from './producto-list';
import { ProductoService } from './producto-service';
import { Pagina, Producto } from './producto.model';

describe('ProductoList', () => {
  const productos: Producto[] = [
    {
      id: 1,
      nombre: 'Agua mineral 625 ml',
      precio: 1.5,
      stock: 120,
      categoria: { id: 1, nombre: 'Bebidas' },
    },
    {
      id: 5,
      nombre: 'Detergente 2 kg',
      precio: 18.9,
      stock: 4,
      categoria: { id: 3, nombre: 'Limpieza' },
    },
  ];
  const pagina = (
    content: Producto[],
    page = 0,
    totalElements = content.length,
  ): Pagina<Producto> => ({
    content,
    page,
    size: 10,
    totalElements,
    totalPages: Math.ceil(totalElements / 10),
    first: page === 0,
    last: true,
  });
  const servicio = { buscar: vi.fn(), listarStockBajo: vi.fn(), eliminar: vi.fn() };
  const categoriaServicio = { listar: vi.fn() };
  const dialogo = { open: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };
  let fixture: ComponentFixture<ProductoList>;
  let el: HTMLElement;

  async function crear(): Promise<void> {
    fixture = TestBed.createComponent(ProductoList);
    await fixture.whenStable();
    el = fixture.nativeElement;
  }

  /** Último filtro con el que se llamó a ProductoService.buscar. */
  const ultimoFiltro = () => servicio.buscar.mock.lastCall![0];

  beforeEach(() => {
    vi.resetAllMocks();
    servicio.buscar.mockReturnValue(of(pagina(productos)));
    servicio.listarStockBajo.mockReturnValue(of([productos[1]]));
    categoriaServicio.listar.mockReturnValue(
      of([
        { id: 1, nombre: 'Bebidas', descripcion: null },
        { id: 3, nombre: 'Limpieza', descripcion: null },
      ]),
    );
    TestBed.configureTestingModule({
      imports: [ProductoList],
      providers: [
        provideRouter([]),
        proveerAuthFalso(), // ADMIN + SUPERVISOR + VENDEDOR: ve todos los botones
        { provide: ProductoService, useValue: servicio },
        { provide: CategoriaService, useValue: categoriaServicio },
        { provide: MatDialog, useValue: dialogo },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
  });

  it('pide la primera página ordenada por id y pinta categoría, precio y stock bajo', async () => {
    await crear();

    expect(servicio.buscar).toHaveBeenCalledTimes(1);
    expect(ultimoFiltro()).toEqual({ q: '', categoriaId: null, page: 0, size: 10, sort: 'id,asc' });
    const filas = el.querySelectorAll('tr[mat-row]');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('Bebidas');
    expect(filas[0].textContent).toContain('S/ 1.50');
    expect(filas[0].querySelector('.stock-bajo')).toBeNull();
    expect(filas[1].querySelector('.stock-bajo')?.textContent).toContain('4');
    expect(el.querySelector('[role="status"]')?.textContent).toContain(
      '1 producto(s) con stock bajo',
    );
    expect(el.querySelector('.mat-mdc-paginator-range-label')?.textContent).toContain('1 – 2 de 2');
  });

  it('la búsqueda espera el debounce y vuelve a la página 0', async () => {
    await crear();
    const input = el.querySelector('input[matinput]') as HTMLInputElement;
    for (const texto of ['a', 'ag', 'agua ']) {
      input.value = texto;
      input.dispatchEvent(new Event('input'));
    }
    expect(servicio.buscar).toHaveBeenCalledTimes(1); // aún no: está esperando

    await new Promise((r) => setTimeout(r, DEBOUNCE_BUSQUEDA_MS + 50));
    expect(servicio.buscar).toHaveBeenCalledTimes(2); // una sola consulta por las 3 teclas
    expect(ultimoFiltro()).toMatchObject({ q: 'agua', page: 0 });
  });

  it('ordenar por categoría envía sort=categoria.nombre', async () => {
    await crear();
    (el.querySelector('th.mat-column-categoria .mat-sort-header-container') as HTMLElement).click();
    await fixture.whenStable();
    expect(ultimoFiltro()).toMatchObject({ sort: 'categoria.nombre,asc', page: 0 });
  });

  it('cambiar de página pide esa página al servidor', async () => {
    servicio.buscar.mockReturnValue(of(pagina(productos, 0, 25)));
    await crear();
    (el.querySelector('button.mat-mdc-paginator-navigation-next') as HTMLButtonElement).click();
    await fixture.whenStable();
    expect(ultimoFiltro()).toMatchObject({ page: 1, size: 10 });
  });

  it('al eliminar con 409 muestra el mensaje del backend y no recarga', async () => {
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    const mensaje =
      "No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas";
    servicio.eliminar.mockReturnValue(
      throwError(
        () => new HttpErrorResponse({ status: 409, error: { status: 409, message: mensaje } }),
      ),
    );
    await crear();

    (
      el.querySelector('button[aria-label="Eliminar Agua mineral 625 ml"]') as HTMLButtonElement
    ).click();
    await fixture.whenStable();

    expect(servicio.eliminar).toHaveBeenCalledWith(1);
    expect(el.querySelector('[role="alert"]')?.textContent).toContain(mensaje);
    expect(servicio.buscar).toHaveBeenCalledTimes(1);
  });

  it('al eliminar con éxito notifica y recarga lista e indicador de stock', async () => {
    dialogo.open.mockReturnValue({ afterClosed: () => of(true) });
    servicio.eliminar.mockReturnValue(of(undefined));
    await crear();

    (
      el.querySelector('button[aria-label="Eliminar Detergente 2 kg"]') as HTMLButtonElement
    ).click();
    await fixture.whenStable();

    expect(notificacion.exito).toHaveBeenCalledWith('Producto "Detergente 2 kg" eliminado.');
    expect(servicio.buscar).toHaveBeenCalledTimes(2);
    expect(servicio.listarStockBajo).toHaveBeenCalledTimes(2);
  });

  it('si la página quedó vacía tras borrar, retrocede a la última que existe', async () => {
    servicio.buscar
      .mockReturnValueOnce(of({ ...pagina([], 2, 20), totalPages: 2 }))
      .mockReturnValue(of(pagina(productos, 1, 20)));
    await crear();
    expect(servicio.buscar).toHaveBeenCalledTimes(2);
    expect(ultimoFiltro()).toMatchObject({ page: 1 });
  });

  it('como VENDEDOR solo consulta: sin "Nuevo producto" ni editar/eliminar', async () => {
    (TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['VENDEDOR']);
    await crear();

    expect(el.querySelectorAll('tr[mat-row]').length).toBe(2);
    expect(el.textContent).not.toContain('Nuevo producto');
    expect(el.querySelector('button[aria-label^="Eliminar"]')).toBeNull();
  });
});
