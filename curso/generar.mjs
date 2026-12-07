#!/usr/bin/env node
// Regenera todo lo que depende de curso/calendario.json:
//   - curso/README.md                         (índice del curso)
//   - docs/interactivo/assets/calendario.js   (datos para las páginas HTML)
//   - los bloques marcados <!-- gen:... --> de cada guía en curso/sesiones/
//
// Uso:  node curso/generar.mjs           -> escribe los archivos
//       node curso/generar.mjs --check   -> falla si algo está desactualizado
import { readFileSync, writeFileSync, existsSync, mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = join(dirname(fileURLToPath(import.meta.url)), '..');
const cal = JSON.parse(readFileSync(join(raiz, 'curso/calendario.json'), 'utf8'));
const soloRevisar = process.argv.includes('--check');
const desactualizados = [];

const nn = (n) => String(n).padStart(2, '0');
const fecha = (iso) => iso.split('-').reverse().join('-');
const minutosTotales = cal.duracionSesionHoras * 60;
const urlRepo = `https://github.com/${cal.repositorio}`;
const rama = (n) => `semana-${nn(n)}`;
const guia = (s) => `semana-${nn(s.numero)}-${s.slug}.md`;
const pagina = (n) => `${cal.urlPages}semana-${nn(n)}/`;
const unidad = (n) => cal.unidades.find((u) => u.numero === n);

// Reparte los minutos de la sesión según los pesos, en múltiplos de 5.
function repartir(bloques) {
  const suma = bloques.reduce((a, b) => a + b.peso, 0);
  const res = bloques.map((b) => ({ ...b, min: Math.round((b.peso / suma) * minutosTotales / 5) * 5 }));
  res[res.length - 1].min += minutosTotales - res.reduce((a, b) => a + b.min, 0);
  return res;
}

function escribir(ruta, contenido) {
  const abs = join(raiz, ruta);
  const actual = existsSync(abs) ? readFileSync(abs, 'utf8') : null;
  if (actual === contenido) return;
  if (soloRevisar) { desactualizados.push(ruta); return; }
  mkdirSync(dirname(abs), { recursive: true });
  writeFileSync(abs, contenido);
  console.log(`escrito: ${ruta}`);
}

function reemplazarBloque(texto, nombre, contenido) {
  const re = new RegExp(`(<!-- gen:${nombre} -->)[\\s\\S]*?(<!-- /gen:${nombre} -->)`);
  return re.test(texto) ? texto.replace(re, `$1\n${contenido}\n$2`) : texto;
}

// ---------- Bloques de cada guía ----------
for (const s of cal.semanas) {
  const ruta = `curso/sesiones/${guia(s)}`;
  if (!existsSync(join(raiz, ruta))) continue;
  const u = unidad(s.unidad);
  const inicio = s.numero === 1
    ? 'ninguna (creas el proyecto desde cero)'
    : `[\`${rama(s.numero - 1)}\`](${urlRepo}/tree/${rama(s.numero - 1)})`;
  const encabezado = [
    '| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |',
    '|---|:---:|---|---|---|---|',
    `| ${u.numero}. ${u.nombre} | ${s.numero} de 16 | ${fecha(s.fecha)} | ${inicio} | [\`${rama(s.numero)}\`](${urlRepo}/tree/${rama(s.numero)}) | ${cal.duracionSesionHoras} h (${cal.horasTeoria} h teoría + ${cal.horasPractica} h práctica) + ${cal.horasAutonomas} h autónomas |`,
  ].join('\n');

  let acumulado = 0;
  const filas = repartir(s.evaluacion ? cal.rutaEvaluacion : cal.ruta).map((b) => {
    const desde = acumulado; acumulado += b.min;
    const hh = (m) => `${Math.floor(m / 60)}:${nn(m % 60)}`;
    return `| ${b.bloque} | ${b.min} min | ${hh(desde)} – ${hh(acumulado)} |`;
  });
  const tabla = ['| Bloque | Duración | Reloj |', '|---|:---:|:---:|', ...filas].join('\n');

  const enlaces = [
    '> [!TIP]',
    `> **Explicación interactiva de la semana ${s.numero}:** [ábrela en GitHub Pages](${pagina(s.numero)})`,
    `> o, si clonaste el repositorio, con doble clic en [\`docs/interactivo/semana-${nn(s.numero)}/index.html\`](../../docs/interactivo/semana-${nn(s.numero)}/index.html).`,
  ].join('\n');

  let md = readFileSync(join(raiz, ruta), 'utf8');
  md = reemplazarBloque(md, 'encabezado', encabezado);
  md = reemplazarBloque(md, 'ruta', tabla);
  md = reemplazarBloque(md, 'enlaces', enlaces);
  escribir(ruta, md);
}

// ---------- Índice del curso ----------
const filasIndice = cal.semanas.map((s) => {
  const existe = existsSync(join(raiz, 'curso/sesiones', guia(s)));
  const g = existe ? `[Guía](sesiones/${guia(s)})` : 'pendiente';
  const p = existe ? `[Interactiva](${pagina(s.numero)})` : 'pendiente';
  const tema = s.evaluacion ? `**${s.tema}**` : s.tema;
  const r = existe ? `[\`${rama(s.numero)}\`](${urlRepo}/tree/${rama(s.numero)})` : `\`${rama(s.numero)}\``;
  return `| ${s.numero} | U${s.unidad} | ${fecha(s.fecha)} | ${tema} | ${r} | ${g} | ${p} |`;
});

const indice = `# ${cal.curso} · ${cal.proyecto}

<!-- Archivo generado por curso/generar.mjs a partir de curso/calendario.json. No lo edites a mano. -->

Curso de 16 semanas en el que construyes, sesión a sesión, un **Sistema de Ventas** Full-Stack:
backend REST con Spring Boot y Oracle, SPA con Angular, seguridad JWT, optimización y pruebas.

| Dato | Valor |
|---|---|
| Semestre | ${cal.semestre} |
| Duración de cada sesión | **${cal.duracionSesionHoras} horas académicas** (${cal.horasTeoria} h teoría + ${cal.horasPractica} h práctica) |
| Trabajo autónomo por semana | ${cal.horasAutonomas} h |
| Explicaciones interactivas | [${cal.urlPages}](${cal.urlPages}) |

> [!NOTE]
> Las fechas, la duración y la URL de Pages se cambian **solo** en [\`calendario.json\`](calendario.json).
> Después ejecuta \`node curso/generar.mjs\` para actualizar este índice, la portada y las guías.

## Cómo se usa

1. Cada semana tiene una **rama** con el código resuelto al final de esa sesión. Las ramas son acumulativas.
2. Parte de la rama de la semana anterior y sigue la **guía** paso a paso hasta llegar al estado de la rama de la semana.
3. Abre la **explicación interactiva** para recorrer la teoría con diagramas y simuladores.

\`\`\`bash
git fetch origin
git switch semana-01          # código resuelto de la semana 1
git diff semana-01 semana-02  # qué cambia de una semana a otra
\`\`\`

## Calendario

| Sem | Unidad | Fecha | Tema | Rama | Guía | Explicación |
|:---:|:---:|---|---|---|---|---|
${filasIndice.join('\n')}

Unidades: ${cal.unidades.map((u) => `U${u.numero} ${u.nombre}`).join(' · ')}.
`;
escribir('curso/README.md', indice);

// ---------- Datos para las páginas HTML ----------
const datos = {
  curso: cal.curso, proyecto: cal.proyecto, semestre: cal.semestre,
  urlRepo, urlPages: cal.urlPages, unidades: cal.unidades,
  semanas: cal.semanas.map((s) => ({
    numero: s.numero, unidad: s.unidad, fecha: fecha(s.fecha), tema: s.tema,
    evaluacion: s.evaluacion,
    publicada: existsSync(join(raiz, `docs/interactivo/semana-${nn(s.numero)}/index.html`)),
    rama: rama(s.numero),
    guia: `${urlRepo}/blob/main/curso/sesiones/${guia(s)}`,
  })),
};
escribir('docs/interactivo/assets/calendario.js',
  `// Generado por curso/generar.mjs a partir de curso/calendario.json. No lo edites a mano.\nwindow.CURSO = ${JSON.stringify(datos, null, 2)};\n`);

if (soloRevisar && desactualizados.length) {
  console.error(`Desactualizados (ejecuta node curso/generar.mjs):\n  ${desactualizados.join('\n  ')}`);
  process.exit(1);
}
