import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { MAT_ICON_DEFAULT_OPTIONS } from '@angular/material/icon';
import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth-interceptor';
import { errorInterceptor } from './core/interceptors/error-interceptor';
import { traceIdInterceptor } from './core/interceptors/trace-id-interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    // Orden de ida (petición): traceId -> auth -> error -> backend; la respuesta vuelve al revés.
    // - traceId primero: el reintento tras un refresh sale con el MISMO X-Trace-ID (una operación).
    // - auth antes que error: auth envuelve a error, así que error ve CADA respuesta real del backend
    //   (también la del reintento) y sigue avisando solo 0/5xx; los 401/403 los decide auth.
    provideHttpClient(withInterceptors([traceIdInterceptor, authInterceptor, errorInterceptor])),
    // index.html carga la fuente "Material Symbols Outlined" (la agregó ng add @angular/material).
    { provide: MAT_ICON_DEFAULT_OPTIONS, useValue: { fontSet: 'material-symbols-outlined' } },
  ],
};
