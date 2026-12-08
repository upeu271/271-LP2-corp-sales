import { defineConfig } from '@playwright/test';

/**
 * Pruebas E2E (semana 14): un navegador de verdad contra la aplicación de verdad (frontend + backend +
 * Oracle). No hay mocks: si el backend no está arriba, las pruebas fallan.
 *
 * ¿Contra qué se ejecutan? (variable E2E_BASE_URL)
 * - Por defecto http://localhost:4200 (ng serve; el backend en el apiBaseUrl de environment.development.ts).
 * - La pila de producción de deploy/:  E2E_BASE_URL=http://localhost:8088 npm run e2e
 *
 * Navegador: el Google Chrome instalado en la PC (channel: 'chrome'), así no hace falta
 * "npx playwright install" (que descarga ~150 MB). En CI se puede usar el Chromium de Playwright.
 */
const baseURL = process.env['E2E_BASE_URL'] ?? 'http://localhost:4200';

export default defineConfig({
  testDir: './e2e',
  // Las pruebas comparten la base de datos (stock de productos): una a la vez, en orden.
  fullyParallel: false,
  workers: 1,
  retries: 0,
  timeout: 30_000,
  expect: { timeout: 7_000 },
  reporter: [['list'], ['html', { open: 'never', outputFolder: 'playwright-report' }]],
  use: {
    baseURL,
    channel: process.env['E2E_CHANNEL'] ?? 'chrome',
    headless: true,
    locale: 'es-PE',
    timezoneId: 'America/Lima',
    viewport: { width: 1280, height: 800 },
    // Evidencia SOLO cuando algo falla: captura y la traza (npx playwright show-trace ...), que ya trae
    // cada paso, el DOM y la red. Sin video: grabarlo exige descargar ffmpeg (npx playwright install ffmpeg).
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
});
