import { Provider, computed, signal } from '@angular/core';
import { AuthService } from '../auth-service';
import { Rol, UsuarioSesion } from '../auth.model';

/**
 * Sustituto de AuthService para las pruebas de componentes: solo el estado (signals) y tieneRol.
 * Uso: providers: [proveerAuthFalso(['VENDEDOR'])]. Para cambiar de usuario en medio de una prueba:
 * TestBed.inject(AuthService) as unknown as AuthFalso -> .usuario.set(...).
 */
export class AuthFalso {
  readonly usuario = signal<UsuarioSesion | null>(null);
  readonly roles = computed<Rol[]>(() => this.usuario()?.roles ?? []);
  readonly autenticado = computed(() => this.usuario() !== null);
  readonly accessToken = signal<string | null>(null);
  logoutLlamado = 0;

  tieneRol(...roles: readonly Rol[]): boolean {
    return roles.some((rol) => this.roles().includes(rol));
  }

  logout(): void {
    this.logoutLlamado++;
    this.usuario.set(null);
  }

  /** Inicia una "sesión" con esos roles (null = sin sesión). */
  comoUsuario(roles: Rol[] | null, nombre = 'Usuario de Prueba'): this {
    this.usuario.set(
      roles ? { username: 'prueba', nombre, email: 'prueba@minimarket.pe', roles } : null,
    );
    return this;
  }
}

export function proveerAuthFalso(
  roles: Rol[] | null = ['ADMIN', 'SUPERVISOR', 'VENDEDOR'],
): Provider {
  return { provide: AuthService, useValue: new AuthFalso().comoUsuario(roles) };
}

/** base64url de un texto UTF-8 (como lo hace el backend al armar el JWT). */
function base64url(texto: string): string {
  const binario = String.fromCharCode(...new TextEncoder().encode(texto));
  return btoa(binario).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

/**
 * Arma un JWT con esos claims y una firma falsa: sirve para el navegador (que no verifica firmas),
 * nunca para el backend. `venceEnSegundos` negativo = ya vencido.
 */
export function jwtDePrueba(
  claims: { sub?: string; nombre?: string; roles?: Rol[]; tipo?: 'access' | 'refresh' } = {},
  venceEnSegundos = 900,
): string {
  const ahora = Math.floor(Date.now() / 1000);
  const payload = {
    iss: 'sales-backend',
    sub: claims.sub ?? 'vendedor',
    tipo: claims.tipo ?? 'access',
    iat: ahora,
    exp: ahora + venceEnSegundos,
    ...(claims.tipo === 'refresh'
      ? {}
      : {
          nombre: claims.nombre ?? 'Valeria Vendedora',
          email: `${claims.sub ?? 'vendedor'}@minimarket.pe`,
          realm_access: { roles: claims.roles ?? ['VENDEDOR'] },
        }),
  };
  return `${base64url(JSON.stringify({ alg: 'RS256', kid: 'prueba' }))}.${base64url(JSON.stringify(payload))}.firma-falsa`;
}
