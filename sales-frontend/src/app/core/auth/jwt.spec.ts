import { decodificarJwt, tokenVencido } from './jwt';
import { jwtDePrueba } from './testing/auth-falso';

describe('jwt', () => {
  it('decodifica el payload (base64url + UTF-8) sin verificar la firma', () => {
    const token = jwtDePrueba({
      sub: 'supervisor',
      nombre: 'Sofía Supervisora',
      roles: ['SUPERVISOR'],
    });
    const claims = decodificarJwt(token);
    expect(claims?.sub).toBe('supervisor');
    expect(claims?.nombre).toBe('Sofía Supervisora'); // la tilde sobrevive
    expect(claims?.realm_access?.roles).toEqual(['SUPERVISOR']);
  });

  it('devuelve null si no es un JWT', () => {
    expect(decodificarJwt('basura')).toBeNull();
    expect(decodificarJwt('a.b.c')).toBeNull();
  });

  it('tokenVencido compara exp (segundos) con la hora actual y respeta el margen', () => {
    const ahora = Date.now();
    const token = jwtDePrueba({}, 30); // vence en 30 s
    expect(tokenVencido(token, 0, ahora)).toBe(false);
    expect(tokenVencido(token, 60, ahora)).toBe(true); // con 60 s de margen ya cuenta como vencido
    expect(tokenVencido(jwtDePrueba({}, -1))).toBe(true);
    expect(tokenVencido(null)).toBe(true);
  });
});
