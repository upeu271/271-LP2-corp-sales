import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, finalize, map, shareReplay, tap, throwError } from 'rxjs';
import { ApiService } from '../services/api-service';
import { LoginRequest, Rol, TokenResponse, UsuarioSesion } from './auth.model';
import { decodificarJwt, tokenVencido } from './jwt';

/**
 * Dónde se guardan los tokens para sobrevivir a una recarga (F5).
 *
 * sessionStorage (elegido) vs localStorage: los dos los puede leer cualquier JavaScript de la página,
 * así que ante un XSS ambos se pueden robar. La diferencia es CUÁNTO dura el daño:
 * - sessionStorage es por pestaña y se borra al cerrarla: el refreshToken no queda en el disco
 *   días después, y otra persona que use la PC no hereda la sesión. A cambio, cada pestaña nueva
 *   pide login otra vez.
 * - localStorage comparte la sesión entre pestañas y sobrevive al cierre del navegador (cómodo, pero el
 *   refreshToken de 8 h queda guardado mucho más tiempo).
 * Lo más seguro sería una cookie HttpOnly + Secure + SameSite para el refreshToken (JavaScript no la
 * puede leer), pero eso exige cambios en el backend (CSRF, cookie en /auth/refresh).
 */
const ALMACEN: Storage = sessionStorage;
const CLAVE_ACCESS = 'sales.accessToken';
const CLAVE_REFRESH = 'sales.refreshToken';

/** Margen para considerar vencido el accessToken antes de su exp real (renovación anticipada). */
export const MARGEN_VENCIMIENTO_SEGUNDOS = 10;

/**
 * Estado de la sesión con signals. El usuario y sus roles NO se guardan aparte: se calculan
 * (computed) a partir de los claims del accessToken, así siempre coinciden con el token vigente.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  private readonly token = signal<string | null>(null);
  private refreshToken: string | null = null;
  /** Renovación en curso: si llegan varios 401 a la vez, todos esperan ESTA misma petición. */
  private refrescoEnCurso: Observable<string> | null = null;

  readonly accessToken = this.token.asReadonly();

  readonly usuario = computed<UsuarioSesion | null>(() => {
    const token = this.token();
    const claims = token ? decodificarJwt(token) : null;
    if (!claims) {
      return null;
    }
    return {
      username: claims.sub,
      nombre: claims.nombre ?? claims.sub,
      email: claims.email ?? '',
      roles: claims.realm_access?.roles ?? [],
    };
  });

  readonly roles = computed<Rol[]>(() => this.usuario()?.roles ?? []);

  /** Hay sesión mientras tengamos tokens; si el access venció, el interceptor lo renueva. */
  readonly autenticado = computed(() => this.usuario() !== null);

  constructor() {
    this.restaurarSesion();
  }

  login(credenciales: LoginRequest): Observable<UsuarioSesion> {
    return this.http.post<TokenResponse>(this.api.url('/api/v1/auth/login'), credenciales).pipe(
      tap((respuesta) => this.guardar(respuesta)),
      map(() => this.usuario()!),
    );
  }

  /**
   * Pide un accessToken nuevo con el refreshToken. Si ya hay una renovación en vuelo, devuelve la
   * MISMA (shareReplay): 5 peticiones con 401 al mismo tiempo provocan un solo POST /auth/refresh.
   */
  refrescar(): Observable<string> {
    if (!this.refreshToken) {
      return throwError(() => new Error('No hay refreshToken: inicia sesión.'));
    }
    this.refrescoEnCurso ??= this.http
      .post<TokenResponse>(this.api.url('/api/v1/auth/refresh'), {
        refreshToken: this.refreshToken,
      })
      .pipe(
        tap((respuesta) => this.guardar(respuesta)),
        map((respuesta) => respuesta.accessToken),
        finalize(() => (this.refrescoEnCurso = null)),
        shareReplay(1),
      );
    return this.refrescoEnCurso;
  }

  /** ¿Se puede intentar renovar? (hay refreshToken y no ha vencido). */
  puedeRefrescar(): boolean {
    return !tokenVencido(this.refreshToken);
  }

  /** ¿El accessToken actual venció (o está por vencer)? Lee el claim exp. */
  accessTokenVencido(): boolean {
    return tokenVencido(this.token(), MARGEN_VENCIMIENTO_SEGUNDOS);
  }

  /** true si el usuario tiene AL MENOS UNO de los roles indicados. Lee un signal: sirve en computed(). */
  tieneRol(...roles: readonly Rol[]): boolean {
    const mios = this.roles();
    return roles.some((rol) => mios.includes(rol));
  }

  /**
   * Cierra la sesión EN ESTE NAVEGADOR y va a /login. Con JWT sin estado el backend no "olvida" el
   * token: sigue siendo válido hasta su exp. Por eso el accessToken dura poco (15 min).
   */
  logout(returnUrl?: string): void {
    this.limpiar();
    const queryParams =
      returnUrl && returnUrl !== '/' && !returnUrl.startsWith('/login') ? { returnUrl } : {};
    void this.router.navigate(['/login'], { queryParams });
  }

  private guardar(respuesta: TokenResponse): void {
    this.refreshToken = respuesta.refreshToken;
    this.token.set(respuesta.accessToken);
    ALMACEN.setItem(CLAVE_ACCESS, respuesta.accessToken);
    ALMACEN.setItem(CLAVE_REFRESH, respuesta.refreshToken);
  }

  private limpiar(): void {
    this.refreshToken = null;
    this.refrescoEnCurso = null;
    this.token.set(null);
    ALMACEN.removeItem(CLAVE_ACCESS);
    ALMACEN.removeItem(CLAVE_REFRESH);
  }

  /**
   * Al recargar la página: si el refreshToken sigue vigente, se recupera la sesión (aunque el access
   * ya haya vencido: la primera petición lo renovará). Si no, se borra todo.
   */
  private restaurarSesion(): void {
    const access = ALMACEN.getItem(CLAVE_ACCESS);
    const refresh = ALMACEN.getItem(CLAVE_REFRESH);
    if (access && refresh && !tokenVencido(refresh) && decodificarJwt(access)) {
      this.refreshToken = refresh;
      this.token.set(access);
    } else {
      this.limpiar();
    }
  }
}
