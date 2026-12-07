/** Roles que emite el backend (tabla ROLES, claim realm_access.roles del accessToken). */
export type Rol = 'ADMIN' | 'SUPERVISOR' | 'VENDEDOR';

/** Combinaciones que se repiten en rutas, menú y botones (mismas reglas que SecurityConfig). */
export const SOLO_ADMIN: readonly Rol[] = ['ADMIN'];
export const SUPERVISOR_O_ADMIN: readonly Rol[] = ['SUPERVISOR', 'ADMIN'];

/** Cuerpo de POST /api/v1/auth/login. `username` acepta también el correo. */
export interface LoginRequest {
  username: string;
  password: string;
}

/** Usuario tal como lo devuelve el backend (UsuarioResponse). */
export interface UsuarioResponse {
  id: number;
  username: string;
  email: string;
  nombre: string;
  activo: boolean;
  roles: Rol[];
}

/** Respuesta de /auth/login y /auth/refresh (TokenResponse). */
export interface TokenResponse {
  accessToken: string;
  tokenType: 'Bearer';
  /** Vida del accessToken en segundos (900 = 15 min). */
  expiresIn: number;
  refreshToken: string;
  usuario: UsuarioResponse;
}

/** Lo que la SPA necesita saber del usuario con sesión (sale de los claims del accessToken). */
export interface UsuarioSesion {
  username: string;
  nombre: string;
  email: string;
  roles: Rol[];
}
