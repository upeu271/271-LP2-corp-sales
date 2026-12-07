/**
 * Fecha local -> "yyyy-MM-dd", el formato que esperan los @RequestParam LocalDate del backend.
 * No se usa toISOString(): convierte a UTC y, en Perú (UTC-5), una fecha elegida a las 20:00 o más
 * saldría como el día siguiente.
 */
export function aFechaIso(fecha: Date): string {
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${fecha.getFullYear()}-${mes}-${dia}`;
}

/** Primer día del mes de la fecha dada (a las 00:00). */
export function inicioDeMes(fecha: Date): Date {
  return new Date(fecha.getFullYear(), fecha.getMonth(), 1);
}
