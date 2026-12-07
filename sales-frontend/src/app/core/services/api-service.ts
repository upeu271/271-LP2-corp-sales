import { Injectable } from '@angular/core';
import { environment } from '../../../environments/environment';

/** Arma las URL absolutas del backend a partir de environment.apiBaseUrl. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly baseUrl = environment.apiBaseUrl;

  url(path: string): string {
    const normalizado = path.startsWith('/') ? path : `/${path}`;
    return `${this.baseUrl}${normalizado}`;
  }
}
