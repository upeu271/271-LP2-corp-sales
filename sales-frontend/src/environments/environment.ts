// Configuración de PRODUCCIÓN (ng build). Semana 13: apiBaseUrl vacía = MISMO origen que la SPA.
// En la imagen Docker, nginx sirve la SPA en http://localhost:8088 y reenvía /api/** al backend
// (ver nginx.conf), así que el navegador llama a "/api/v1/..." sin CORS y sin conocer el host del backend.
// Si el backend se publica en otro dominio, pon aquí su URL (p. ej. 'https://api.mi-minimarket.pe').
export const environment = {
  production: true,
  apiBaseUrl: '',
};
