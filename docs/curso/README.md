# Lenguaje de Programación II · Sistema de Ventas

<!-- Archivo generado por docs/curso/generar.mjs a partir de calendario.json. No lo edites a mano. -->

Curso de 16 semanas en el que construyes, sesión a sesión, un **Sistema de Ventas** Full-Stack:
backend REST con Spring Boot y Oracle, SPA con Angular, seguridad JWT, optimización y pruebas.

| Dato | Valor |
|---|---|
| Semestre | 2027-1 (sesiones los lunes) |
| Duración de cada sesión | **4 horas académicas** (2 h teoría + 2 h práctica) |
| Trabajo autónomo por semana | 1.5 h |
| Simulación de la arquitectura | [https://upeu271.github.io/271-LP2-corp-sales/](https://upeu271.github.io/271-LP2-corp-sales/) |
| Explicaciones interactivas | [https://upeu271.github.io/271-LP2-corp-sales/interactivo/](https://upeu271.github.io/271-LP2-corp-sales/interactivo/) |
| Meditaciones | [Las 16 meditaciones del curso](meditaciones.md) |

> [!NOTE]
> Las fechas, la duración y la URL de Pages se cambian **solo** en [`calendario.json`](calendario.json).
> Después ejecuta `node docs/curso/generar.mjs` desde la raíz para actualizar este índice, el README, la portada y las guías.

## Cómo se usa

1. Cada semana tiene una **rama** con el código resuelto al final de esa sesión. Las ramas son acumulativas.
2. Parte de la rama de la semana anterior y sigue la **guía** paso a paso hasta llegar al estado de la rama de la semana.
3. Abre la **explicación interactiva** para recorrer la teoría con diagramas y simuladores.

```bash
git fetch origin
git switch semana-01          # código resuelto de la semana 1
git diff semana-01 semana-02  # qué cambia de una semana a otra
```

## Calendario

| Sem | Unidad | Fecha | Tema | Rama | Guía | Explicación | Meditación |
|:---:|:---:|---|---|---|---|---|---|
| 1 | U1 | 15-03-2027 | Arquitectura backend REST profesional | [`semana-01`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-01) | [Guía](sesiones/semana-01-arquitectura-backend-rest.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-01/) | [Edificar sobre la roca](meditaciones/semana-01.md) |
| 2 | U1 | 22-03-2027 | CRUD REST completo de Producto | [`semana-02`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-02) | [Guía](sesiones/semana-02-crud-rest-producto.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-02/) | [La pesa cabal](meditaciones/semana-02.md) |
| 3 | U1 | 29-03-2027 | Objetos relacionados: Categoría–Producto | [`semana-03`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-03) | [Guía](sesiones/semana-03-objetos-relacionados.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-03/) | [Muchos miembros, un solo cuerpo](meditaciones/semana-03.md) |
| 4 | U1 | 05-04-2027 | Operación cabecera–detalle: Venta y DetalleVenta | [`semana-04`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-04) | [Guía](sesiones/semana-04-venta-cabecera-detalle.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-04/) | [Calcular antes de edificar](meditaciones/semana-04.md) |
| 5 | U1 | 12-04-2027 | Consultas, reportes REST y CORS | [`semana-05`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-05) | [Guía](sesiones/semana-05-consultas-reportes-cors.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-05/) | [Conocer el estado del rebaño](meditaciones/semana-05.md) |
| 6 | U1 | 19-04-2027 | **Evaluación U1: integración del backend REST** | [`semana-06`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-06) | [Guía](sesiones/semana-06-evaluacion-unidad-1.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-06/) | [Un obrero aprobado](meditaciones/semana-06.md) |
| 7 | U2 | 26-04-2027 | Creación y arquitectura de la SPA | [`semana-07`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-07) | [Guía](sesiones/semana-07-arquitectura-spa.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-07/) | [Decentemente y con orden](meditaciones/semana-07.md) |
| 8 | U2 | 03-05-2027 | CRUD de tablas dependientes | [`semana-08`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-08) | [Guía](sesiones/semana-08-crud-tablas-dependientes.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-08/) | [Permanecer en la vid](meditaciones/semana-08.md) |
| 9 | U2 | 10-05-2027 | Formularios transaccionales cabecera–detalle | [`semana-09`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-09) | [Guía](sesiones/semana-09-formulario-cabecera-detalle.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-09/) | [Fiel en lo muy poco](meditaciones/semana-09.md) |
| 10 | U2 | 17-05-2027 | Seguridad backend: JWT y roles | [`semana-10`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-10) | [Guía](sesiones/semana-10-seguridad-backend-jwt.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-10/) | [Conocidos por nombre](meditaciones/semana-10.md) |
| 11 | U2 | 24-05-2027 | Seguridad frontend: login, guards e interceptores | [`semana-11`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-11) | [Guía](sesiones/semana-11-seguridad-frontend.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-11/) | [Guardar el corazón](meditaciones/semana-11.md) |
| 12 | U2 | 31-05-2027 | **Evaluación U2: integración de la SPA segura** | [`semana-12`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-12) | [Guía](sesiones/semana-12-evaluacion-unidad-2.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-12/) | [Buenos administradores](meditaciones/semana-12.md) |
| 13 | U3 | 07-06-2027 | Optimización y preparación para producción | [`semana-13`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-13) | [Guía](sesiones/semana-13-optimizacion-produccion.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-13/) | [Aprovechar bien el tiempo](meditaciones/semana-13.md) |
| 14 | U3 | 14-06-2027 | Integración y estabilización | [`semana-14`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-14) | [Guía](sesiones/semana-14-integracion-estabilizacion.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-14/) | [Examinadlo todo](meditaciones/semana-14.md) |
| 15 | U3 | 21-06-2027 | **Evaluación U3: demostración del Proyecto Integrador** | [`semana-15`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-15) | [Guía](sesiones/semana-15-evaluacion-unidad-3.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-15/) | [Solícito en su trabajo](meditaciones/semana-15.md) |
| 16 | U3 | 28-06-2027 | **Evaluación final individual y sustentaciones** | [`semana-16`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-16) | [Guía](sesiones/semana-16-evaluacion-final.md) | [Interactiva](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-16/) | [La buena obra continúa](meditaciones/semana-16.md) |

Unidades: U1 Backend REST empresarial · U2 Frontend SPA empresarial seguro · U3 Proyecto Integrador Full-Stack.
