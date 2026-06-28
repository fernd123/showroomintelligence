import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Showroom } from '../models/showroom.models';

const SELECTED_KEY = 'si_showroom';

/**
 * Catálogo de sedes y sede seleccionada (estado con signals). La sede activa
 * determina el contexto de casi todas las vistas del backoffice.
 */
@Injectable({ providedIn: 'root' })
export class ShowroomService {
  private readonly http = inject(HttpClient);

  private readonly _all = signal<Showroom[]>([]);
  private readonly _selectedId = signal<string | null>(localStorage.getItem(SELECTED_KEY));

  readonly all = this._all.asReadonly();
  readonly selectedId = this._selectedId.asReadonly();
  readonly selected = computed(() => this._all().find((s) => s.id === this._selectedId()) ?? null);

  load() {
    return this.http.get<Showroom[]>(`${environment.apiBaseUrl}/showrooms`).pipe(
      tap((list) => {
        this._all.set(list);
        const stored = this._selectedId();
        const stillExists = stored && list.some((s) => s.id === stored);
        if (!stillExists && list.length) {
          this.select(list[0].id);
        }
      }),
    );
  }

  resetSelection() {
    this._selectedId.set(null);
    localStorage.removeItem(SELECTED_KEY);
  }

  select(id: string): void {
    this._selectedId.set(id);
    localStorage.setItem(SELECTED_KEY, id);
  }

  create(body: Partial<Showroom>) { return this.http.post<Showroom>(`${environment.apiBaseUrl}/showrooms`, body); }
  update(id: string, body: Partial<Showroom>) { return this.http.put<Showroom>(`${environment.apiBaseUrl}/showrooms/${id}`, body); }
  deactivate(id: string) { return this.http.delete<void>(`${environment.apiBaseUrl}/showrooms/${id}`); }
}
