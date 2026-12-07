import { Directive, TemplateRef, ViewContainerRef, effect, inject, input } from '@angular/core';
import { AuthService } from './auth-service';
import { Rol } from './auth.model';

/**
 * Directiva ESTRUCTURAL: muestra el elemento solo si el usuario tiene alguno de los roles.
 *
 *   <button *siTieneRol="'ADMIN'">Eliminar</button>
 *   <a *siTieneRol="['SUPERVISOR', 'ADMIN']">Reporte</a>
 *
 * El `*` es azúcar: Angular envuelve el elemento en un <ng-template> y la directiva decide si crea
 * la vista (createEmbeddedView) o la quita (clear). Como lee el signal de roles dentro de un effect,
 * se actualiza sola al iniciar o cerrar sesión.
 */
@Directive({ selector: '[siTieneRol]' })
export class SiTieneRol {
  private readonly auth = inject(AuthService);
  private readonly plantilla = inject(TemplateRef<unknown>);
  private readonly contenedor = inject(ViewContainerRef);

  readonly siTieneRol = input.required<Rol | readonly Rol[]>();

  private visible = false;

  constructor() {
    effect(() => {
      const valor = this.siTieneRol();
      const roles: readonly Rol[] = typeof valor === 'string' ? [valor] : valor;
      const debeVerse = this.auth.tieneRol(...roles);
      if (debeVerse && !this.visible) {
        this.contenedor.createEmbeddedView(this.plantilla);
      } else if (!debeVerse && this.visible) {
        this.contenedor.clear();
      }
      this.visible = debeVerse;
    });
  }
}
