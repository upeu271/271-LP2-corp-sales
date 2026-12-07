# syntax=docker/dockerfile:1
# Imagen de PRODUCCIÓN del frontend (semana 13). Dos etapas:
#   1) build: Node compila la SPA (ng build, configuración production) -> dist/sales-frontend/browser
#   2) runtime: nginx sirve esos archivos estáticos y reenvía /api al backend. Node NO viaja a la imagen final.

############################ 1) build ############################
FROM node:22-alpine AS build
WORKDIR /app

# Primero solo package*.json: si no cambian las dependencias, Docker reutiliza la capa de npm ci.
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

COPY . .
RUN npx ng build --configuration production

############################ 2) runtime ############################
FROM nginx:1.27-alpine

# La imagen oficial procesa /etc/nginx/templates/*.template con envsubst al arrancar:
# ${BACKEND_URL} se reemplaza por el valor de la variable de entorno (las variables de nginx como $uri no).
COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY --from=build /app/dist/sales-frontend/browser /usr/share/nginx/html

ENV BACKEND_URL=http://backend:8080
EXPOSE 80

HEALTHCHECK --interval=10s --timeout=3s --retries=3 \
  CMD wget -qO /dev/null http://127.0.0.1/ || exit 1
