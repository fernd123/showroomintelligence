import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Branding } from './models';

const CACHE_KEY = 'si.branding';

/**
 * Carga la marca white-label del backend (público) y la aplica como variables CSS.
 * Persiste la última personalización en localStorage y la aplica al instante en el
 * arranque, de modo que la app abre ya teñida con la marca del cliente.
 */
@Injectable({ providedIn: 'root' })
export class BrandService {
  private readonly http = inject(HttpClient);
  readonly branding = signal<Branding | null>(null);

  load(): void {
    // 1) Aplica la versión cacheada al instante (sin parpadeo).
    const cached = localStorage.getItem(CACHE_KEY);
    if (cached) {
      try { const b = JSON.parse(cached) as Branding; this.branding.set(b); this.apply(b); } catch {}
    }
    // 2) Refresca desde el backend y persiste.
    this.http.get<Branding>(`${environment.apiBaseUrl}/branding`).subscribe({
      next: (b) => { this.branding.set(b); this.apply(b); localStorage.setItem(CACHE_KEY, JSON.stringify(b)); },
      error: () => {},
    });
  }

  private apply(b: Branding): void {
    const r = document.documentElement.style;
    if (b.primaryColor) r.setProperty('--brand-primary', b.primaryColor);
    if (b.onPrimaryColor) r.setProperty('--brand-on-primary', b.onPrimaryColor);
    if (b.backgroundColor) {
      r.setProperty('--brand-bg', b.backgroundColor);
      r.setProperty('--ion-background-color', b.backgroundColor);
      // Superficie ligeramente contrastada respecto al fondo.
      r.setProperty('--brand-surface', this.mixToward(b.backgroundColor, b.textColor ?? '#000000', 6));
    }
    if (b.textColor) {
      r.setProperty('--brand-text', b.textColor);
      r.setProperty('--ion-text-color', b.textColor);
      r.setProperty('--brand-mute', this.mixToward(b.textColor, b.backgroundColor ?? '#ffffff', 42));
    }
    if (b.backgroundUrl) r.setProperty('--brand-bg-image', `url(${b.backgroundUrl})`);
  }

  /** Mezcla CSS para derivar superficie/atenuado a partir de fondo y texto. */
  private mixToward(base: string, toward: string, pct: number): string {
    return `color-mix(in srgb, ${base} ${100 - pct}%, ${toward} ${pct}%)`;
  }
}
