import { Routes } from '@angular/router';
import { SOLO_ADMIN, SUPERVISOR_O_ADMIN } from './core/auth/auth.model';
import { authGuard } from './core/guards/auth-guard';
import { idValidoGuard } from './core/guards/id-valido-guard';
import { rolGuard } from './core/guards/rol-guard';

/**
 * Todas las páginas se cargan de forma diferida (loadComponent): cada una es un chunk JS
 * separado que el navegador descarga solo cuando el usuario entra a esa ruta.
 *
 * Seguridad (semana 11): /login es pública; todo lo que cuelga del layout exige sesión (authGuard) y,
 * si la ruta declara data.roles, alguno de esos roles (rolGuard como canActivateChild).
 */
export const routes: Routes = [
  {
    path: 'login',
    title: 'Iniciar sesión · Sistema de Ventas',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    loadComponent: () => import('./layout/layout').then((m) => m.Layout),
    canActivate: [authGuard],
    canActivateChild: [rolGuard],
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
        data: { roles: SOLO_ADMIN },
        title: 'Nueva categoría · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
      },
      {
        path: 'catalogo/categorias/:id/editar',
        canActivate: [idValidoGuard],
        data: { roles: SOLO_ADMIN },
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
        data: { roles: SOLO_ADMIN },
        title: 'Nuevo producto · Sistema de Ventas',
        loadComponent: () =>
          import('./features/catalogo/producto/producto-form').then((m) => m.ProductoForm),
      },
      {
        path: 'catalogo/productos/:id/editar',
        canActivate: [idValidoGuard],
        data: { roles: SOLO_ADMIN },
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
        data: { roles: SUPERVISOR_O_ADMIN },
        title: 'Reporte de ventas · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-reporte').then((m) => m.VentaReporte),
      },
      {
        path: 'sin-permiso',
        title: 'Sin permiso · Sistema de Ventas',
        loadComponent: () => import('./features/sin-permiso/sin-permiso').then((m) => m.SinPermiso),
      },
      {
        path: 'ventas/:id',
        canActivate: [idValidoGuard],
        title: 'Detalle de venta · Sistema de Ventas',
        loadComponent: () => import('./features/ventas/venta-detalle').then((m) => m.VentaDetalle),
      },
      // Semana 14: cualquier otra URL (con sesión) muestra "Página no encontrada" en lugar de ir al inicio.
      {
        path: '**',
        title: 'Página no encontrada · Sistema de Ventas',
        loadComponent: () =>
          import('./features/no-encontrado/no-encontrado').then((m) => m.NoEncontrado),
      },
    ],
  },
];
