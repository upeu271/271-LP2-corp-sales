# Evaluación de la Unidad 2 · Frontend SPA y seguridad

Esta rama es el **punto de partida de la evaluación de la semana 12**: contiene el sistema completo de las
semanas 1 a 11 (backend REST con JWT y roles, y la SPA Angular con catálogo, ventas, reporte, login y guards) sin cambios.

1. Crea tu rama a partir de aquí: `git switch -c evaluacion-u2-<tu-codigo> semana-12`.
2. Levanta Oracle (`sales-backend/compose-dev.yml`), el backend (`./mvnw spring-boot:run`) y el frontend
   (`cd sales-frontend && npm ci && npx ng serve`). Verifica que todo pasa: `./mvnw verify` y `npx ng test --watch=false`.
3. Resuelve el caso descrito en la guía:
   [`docs/curso/sesiones/semana-12-evaluacion-unidad-2.md`](https://upeu271.github.io/271-LP2-corp-sales/curso/sesiones/semana-12-evaluacion-unidad-2.html).

Usuarios de prueba: `admin/admin123`, `supervisor/super123`, `vendedor/vende123`.
