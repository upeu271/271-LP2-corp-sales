import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { idValidoGuard } from './id-valido-guard';

@Component({ template: '' })
class Pagina {}

describe('idValidoGuard', () => {
  let router: Router;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([
          { path: 'ventas/:id', component: Pagina, canActivate: [idValidoGuard] },
          { path: '**', component: Pagina },
        ]),
      ],
    });
    router = TestBed.inject(Router);
  });

  it('deja pasar un id entero positivo', async () => {
    await router.navigateByUrl('/ventas/15');
    expect(router.url).toBe('/ventas/15');
  });

  it.each(['abc', '0', '-3', '1.5', '1e3'])(
    '/ventas/%s va a /no-encontrado sin llamar al backend',
    async (id) => {
      await router.navigateByUrl(`/ventas/${id}`);
      expect(router.url).toBe('/no-encontrado');
    },
  );
});
