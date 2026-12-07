import { Rol } from './auth.model';

/** Claims que nos interesan del accessToken/refreshToken que firma el backend (JwtService). */
export interface JwtPayload {
  sub: string;
  exp: number;
  iat?: number;
  tipo?: 'access' | 'refresh';
  nombre?: string;
  email?: string;
  realm_access?: { roles: Rol[] };
}

/**
 * Lee el payload (la parte del medio) de un JWT. NO verifica la firma: eso solo lo puede hacer el
 * backend con su clave. En el navegador el payload sirve para MOSTRAR datos (nombre, roles) y para
 * saber cuándo vence el token; nunca para decidir permisos de verdad.
 */
export function decodificarJwt(token: string): JwtPayload | null {
  const partes = token.split('.');
  if (partes.length !== 3) {
    return null;
  }
  try {
    // base64url -> base64 (y relleno '=') -> bytes -> texto UTF-8 (para tildes y ñ).
    const base64 = partes[1].replace(/-/g, '+').replace(/_/g, '/');
    const relleno = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
    const bytes = Uint8Array.from(atob(relleno), (c) => c.charCodeAt(0));
    const payload = JSON.parse(new TextDecoder().decode(bytes)) as JwtPayload;
    return typeof payload.exp === 'number' && typeof payload.sub === 'string' ? payload : null;
  } catch {
    return null;
  }
}

/**
 * ¿El token ya venció (o vence en menos de `margenSegundos`)? `exp` viene en SEGUNDOS desde 1970;
 * Date.now() en milisegundos. El margen evita mandar un token que vencerá mientras viaja.
 */
export function tokenVencido(
  token: string | null,
  margenSegundos = 0,
  ahoraMs = Date.now(),
): boolean {
  const payload = token ? decodificarJwt(token) : null;
  return payload === null || payload.exp * 1000 - margenSegundos * 1000 <= ahoraMs;
}
