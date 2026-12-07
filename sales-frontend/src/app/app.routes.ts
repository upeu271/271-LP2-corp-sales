import { Routes } from '@angular/router';

/**
 * Todas las páginas se cargan de forma diferida (loadComponent): cada una es un chunk JS
 * separado que el navegador descarga solo cuando el usuario entra a esa ruta.
 */
export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/layout').then((m) => m.Layout),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'inicio' },
      {
        path: 'inicio',
        title: 'Inicio · Sistema de Ventas',
        loadComponent: () => import('./features/inicio/inicio').then((m) => m.Inicio),
      },
      {
        path: 'catalogo/categorias',
        title: 'Categorías · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/categoria/categoria-list').then((m) => m.CategoriaList),
      },
      {
        path: 'catalogo/categorias/nueva',
        title: 'Nueva categoría · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
      },
      {
        path: 'catalogo/categorias/:id/editar',
        title: 'Editar categoría · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
      },
      {
        path: 'catalogo/productos',
        title: 'Productos · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/producto/producto-list').then((m) => m.ProductoList),
      },
      {
        path: 'catalogo/productos/nuevo',
        title: 'Nuevo producto · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/producto/producto-form').then((m) => m.ProductoForm),
      },
      {
        path: 'catalogo/productos/:id/editar',
        title: 'Editar producto · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/producto/producto-form').then((m) => m.ProductoForm),
      },
      {
        path: 'ventas',
        title: 'Ventas · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-list').then((m) => m.VentaList),
      },
      // Las rutas fijas (nueva, reporte) van antes que :id; si no, "nueva" se tomaría como un id.
      {
        path: 'ventas/nueva',
        title: 'Nueva venta · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-form').then((m) => m.VentaForm),
      },
      {
        path: 'ventas/reporte',
        title: 'Reporte de ventas · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-reporte').then((m) => m.VentaReporte),
      },
      {
        path: 'ventas/:id',
        title: 'Detalle de venta · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-detalle').then((m) => m.VentaDetalle),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
