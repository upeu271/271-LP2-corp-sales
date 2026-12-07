#!/usr/bin/env node
// Regenera todo lo que depende de docs/curso/calendario.json:
//   - docs/curso/README.md                    (índice del curso)
//   - docs/curso/meditaciones.md              (índice de meditaciones)
//   - README.md (raíz), bloque <!-- gen:semanas -->
//   - docs/interactivo/assets/calendario.js   (datos para las páginas HTML y la plantilla Jekyll)
//   - los bloques <!-- gen:... --> de cada guía en docs/curso/sesiones/
//
// Uso (desde la raíz del repositorio):
//   node docs/curso/generar.mjs           -> escribe los archivos
//   node docs/curso/generar.mjs --check   -> falla si algo está desactualizado
import { readFileSync, writeFileSync, existsSync, mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const raiz = join(dirname(fileURLToPath(import.meta.url)), '..', '..');
const CURSO = 'docs/curso';
const cal = JSON.parse(readFileSync(join(raiz, CURSO, 'calendario.json'), 'utf8'));
const soloRevisar = process.argv.includes('--check');
const desactualizados = [];

const nn = (n) => String(n).padStart(2, '0');
const fecha = (iso) => iso.split('-').reverse().join('-');
const minutosTotales = cal.duracionSesionHoras * 60;
const urlRepo = `https://github.com/${cal.repositorio}`;
const rama = (n) => `semana-${nn(n)}`;
const guia = (s) => `semana-${nn(s.numero)}-${s.slug}.md`;
const interactiva = (n) => `${cal.urlPages}interactivo/semana-${nn(n)}/`;
const unidad = (n) => cal.unidades.find((u) => u.numero === n);
const existe = (ruta) => existsSync(join(raiz, ruta));
const hayGuia = (s) => existe(`${CURSO}/sesiones/${guia(s)}`);
const hayInteractiva = (s) => existe(`docs/interactivo/semana-${nn(s.numero)}/index.html`);
const meditacionRuta = (s) => `${CURSO}/meditaciones/semana-${nn(s.numero)}.md`;

// Lee una meditación: { titulo, cuerpo, referencia }
function meditacion(s) {
  if (!existe(meditacionRuta(s))) return null;
  const texto = readFileSync(join(raiz, meditacionRuta(s)), 'utf8').trim();
  const [primera, ...resto] = texto.split('\n');
  const titulo = primera.replace(/^#\s*/, '').replace(/^Semana \d+ · /, '');
  const ref = (texto.match(/\*\*([^*]+?)\s*\(RVR1960\)\.?\*\*/) || [])[1] || '';
  return { titulo, cuerpo: resto.join('\n').trim(), referencia: ref };
}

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
  return re.test(texto) ? texto.replace(re, () => `<!-- gen:${nombre} -->\n${contenido}\n<!-- /gen:${nombre} -->`) : texto;
}

// ---------- Bloques de cada guía ----------
for (const s of cal.semanas) {
  if (!hayGuia(s)) continue;
  const ruta = `${CURSO}/sesiones/${guia(s)}`;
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
    `> **Explicación interactiva de la semana ${s.numero}:** [ábrela en GitHub Pages](${interactiva(s.numero)})`,
    `> o, si clonaste el repositorio, con doble clic en [\`docs/interactivo/semana-${nn(s.numero)}/index.html\`](../../interactivo/semana-${nn(s.numero)}/index.html).`,
  ].join('\n');

  const m = meditacion(s);
  const bloqueMeditacion = m
    ? `## 🙏 Meditación (${cal.minutosMeditacion} min) · ${m.titulo}\n\n${m.cuerpo}\n\n<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>`
    : '';

  let md = readFileSync(join(raiz, ruta), 'utf8');
  md = reemplazarBloque(md, 'encabezado', encabezado);
  md = reemplazarBloque(md, 'meditacion', bloqueMeditacion);
  md = reemplazarBloque(md, 'ruta', tabla);
  md = reemplazarBloque(md, 'enlaces', enlaces);
  escribir(ruta, md);
}

// ---------- Índice del curso ----------
const filasIndice = cal.semanas.map((s) => {
  const g = hayGuia(s);
  const tema = s.evaluacion ? `**${s.tema}**` : s.tema;
  const r = g ? `[\`${rama(s.numero)}\`](${urlRepo}/tree/${rama(s.numero)})` : `\`${rama(s.numero)}\``;
  const m = meditacion(s);
  return `| ${s.numero} | U${s.unidad} | ${fecha(s.fecha)} | ${tema} | ${r} | ${g ? `[Guía](sesiones/${guia(s)})` : 'pendiente'} | ${hayInteractiva(s) ? `[Interactiva](${interactiva(s.numero)})` : 'pendiente'} | ${m ? `[${m.titulo}](meditaciones/semana-${nn(s.numero)}.md)` : '—'} |`;
});

escribir(`${CURSO}/README.md`, `# ${cal.curso} · ${cal.proyecto}

<!-- Archivo generado por docs/curso/generar.mjs a partir de calendario.json. No lo edites a mano. -->

Curso de 16 semanas en el que construyes, sesión a sesión, un **Sistema de Ventas** Full-Stack:
backend REST con Spring Boot y Oracle, SPA con Angular, seguridad JWT, optimización y pruebas.

| Dato | Valor |
|---|---|
| Semestre | ${cal.semestre} (sesiones los lunes) |
| Duración de cada sesión | **${cal.duracionSesionHoras} horas académicas** (${cal.horasTeoria} h teoría + ${cal.horasPractica} h práctica) |
| Trabajo autónomo por semana | ${cal.horasAutonomas} h |
| Simulación de la arquitectura | [${cal.urlPages}](${cal.urlPages}) |
| Explicaciones interactivas | [${cal.urlPages}interactivo/](${cal.urlPages}interactivo/) |
| Meditaciones | [Las 16 meditaciones del curso](meditaciones.md) |

> [!NOTE]
> Las fechas, la duración y la URL de Pages se cambian **solo** en [\`calendario.json\`](calendario.json).
> Después ejecuta \`node docs/curso/generar.mjs\` desde la raíz para actualizar este índice, el README, la portada y las guías.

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

| Sem | Unidad | Fecha | Tema | Rama | Guía | Explicación | Meditación |
|:---:|:---:|---|---|---|---|---|---|
${filasIndice.join('\n')}

Unidades: ${cal.unidades.map((u) => `U${u.numero} ${u.nombre}`).join(' · ')}.
`);

// ---------- Índice de meditaciones ----------
const filasMed = cal.semanas.map((s) => {
  const m = meditacion(s);
  return m ? `| ${s.numero} | ${fecha(s.fecha)} | ${s.tema} | [${m.titulo}](meditaciones/semana-${nn(s.numero)}.md) | ${m.referencia} |` : null;
}).filter(Boolean);

escribir(`${CURSO}/meditaciones.md`, `# Meditaciones del curso

<!-- Archivo generado por docs/curso/generar.mjs. Edita cada meditación en docs/curso/meditaciones/semana-NN.md. -->

Cada sesión empieza con una meditación de ${cal.minutosMeditacion} minutos que conecta el tema técnico de la semana con un principio bíblico,
desde la perspectiva adventista que inspira a la Universidad Peruana Unión. Es una invitación a pensar el trabajo
profesional como servicio: todos son bienvenidos a participar, preguntar y compartir su propia mirada.

Cada meditación tiene la misma estructura: un título, un versículo de la Biblia (Reina-Valera 1960), una reflexión breve,
una pregunta para dialogar en el aula y una aplicación práctica para la semana.

| Sem | Fecha | Tema técnico | Meditación | Referencia |
|:---:|---|---|---|---|
${filasMed.join('\n')}

> [!TIP]
> Cada meditación aparece también al inicio de su guía de sesión. El texto se edita en un solo lugar,
> \`docs/curso/meditaciones/semana-NN.md\`, y \`node docs/curso/generar.mjs\` lo copia a la guía.
`);

// ---------- README raíz ----------
const filasReadme = cal.semanas.map((s) => {
  const g = hayGuia(s);
  const m = meditacion(s);
  const tema = s.evaluacion ? `**${s.tema}**` : s.tema;
  const r = g ? `[\`${rama(s.numero)}\`](${urlRepo}/tree/${rama(s.numero)})` : `\`${rama(s.numero)}\``;
  return `| ${s.numero} | ${fecha(s.fecha)} | ${tema} | ${r} | ${g ? `[Guía](${CURSO}/sesiones/${guia(s)})` : 'pendiente'} | ${hayInteractiva(s) ? `[▶ Abrir](${interactiva(s.numero)})` : 'pendiente'} | ${m ? `[${m.titulo}](${CURSO}/meditaciones/semana-${nn(s.numero)}.md)` : '—'} |`;
});
if (existe('README.md')) {
  const tablaReadme = ['| Sem | Fecha (lunes) | Tema | Rama | Guía | Interactiva | Meditación |',
    '|:---:|---|---|---|---|---|---|', ...filasReadme].join('\n');
  escribir('README.md', reemplazarBloque(readFileSync(join(raiz, 'README.md'), 'utf8'), 'semanas', tablaReadme));
}

// ---------- Datos para las páginas HTML y la plantilla ----------
const datos = {
  curso: cal.curso, proyecto: cal.proyecto, semestre: cal.semestre,
  urlRepo, urlPages: cal.urlPages, unidades: cal.unidades,
  semanas: cal.semanas.map((s) => ({
    numero: s.numero, unidad: s.unidad, fecha: fecha(s.fecha), tema: s.tema,
    evaluacion: s.evaluacion,
    publicada: hayInteractiva(s),
    tieneGuia: hayGuia(s),
    rama: rama(s.numero),
    guia: `${urlRepo}/blob/main/${CURSO}/sesiones/${guia(s)}`,
    guiaSitio: `curso/sesiones/${guia(s).replace(/\.md$/, '.html')}`,
    meditacionSitio: `curso/meditaciones/semana-${nn(s.numero)}.html`,
  })),
};
escribir('docs/interactivo/assets/calendario.js',
  `// Generado por docs/curso/generar.mjs a partir de calendario.json. No lo edites a mano.\nwindow.CURSO = ${JSON.stringify(datos, null, 2)};\n`);

if (soloRevisar && desactualizados.length) {
  console.error(`Desactualizados (ejecuta node docs/curso/generar.mjs):\n  ${desactualizados.join('\n  ')}`);
  process.exit(1);
}
