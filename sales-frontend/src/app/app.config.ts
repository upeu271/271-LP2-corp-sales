import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { MAT_ICON_DEFAULT_OPTIONS } from '@angular/material/icon';
import { routes } from './app.routes';
import { errorInterceptor } from './core/interceptors/error-interceptor';
import { traceIdInterceptor } from './core/interceptors/trace-id-interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    // Orden: primero se agrega el X-Trace-ID y luego se vigilan los errores de la respuesta.
    provideHttpClient(withInterceptors([traceIdInterceptor, errorInterceptor])),
    // index.html carga la fuente "Material Symbols Outlined" (la agregó ng add @angular/material).
    { provide: MAT_ICON_DEFAULT_OPTIONS, useValue: { fontSet: 'material-symbols-outlined' } },
  ],
};
