# Evaluación de la Unidad 3 · Optimización, producción y calidad

Esta rama es el **punto de partida de la evaluación de la semana 15**: contiene el sistema completo de las
semanas 1 a 14 (backend con JWT, SPA Angular, caché Redis, perfil prod, Docker, pruebas de integración,
E2E con Playwright y CI) sin cambios.

1. Crea tu rama a partir de aquí: `git switch -c evaluacion-u3-<tu-codigo> semana-15`.
2. Levanta la pila de producción (`deploy/compose.yml`, ver `deploy/README` o el README del backend) y verifica
   con `deploy/smoke.sh`. En desarrollo: `./mvnw verify`, `npx ng test --watch=false` y `npm run e2e`.
3. Resuelve el caso descrito en la guía:
   [`docs/curso/sesiones/semana-15-evaluacion-unidad-3.md`](https://upeu271.github.io/271-LP2-corp-sales/curso/sesiones/semana-15-evaluacion-unidad-3.html).

Usuarios de prueba: `admin/admin123`, `supervisor/super123`, `vendedor/vende123`.
