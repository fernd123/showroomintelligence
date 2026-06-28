import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface CatalogValue { id: string; type: string; value: string; }

/** Acabados/formatos reutilizables: listar y crear-al-escribir. */
@Injectable({ providedIn: 'root' })
export class CatalogValueService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/catalog-values`;

  list(type: 'FINISH' | 'FORMAT' | 'PERSONALITY') { return this.http.get<CatalogValue[]>(`${this.base}/${type}`); }
  create(type: 'FINISH' | 'FORMAT' | 'PERSONALITY', value: string) { return this.http.post<CatalogValue>(`${this.base}/${type}`, { value }); }
}
