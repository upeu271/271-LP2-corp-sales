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
    ],
  },
  { path: '**', redirectTo: '' },
];
