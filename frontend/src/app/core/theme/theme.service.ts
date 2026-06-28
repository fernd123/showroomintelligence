import { Injectable, effect, signal } from '@angular/core';

export type Theme = 'dark' | 'light';
const THEME_KEY = 'si_theme';

/**
 * Tema de la interfaz (oscuro por defecto / claro). Persiste la elección y
 * refleja el tema en el atributo data-theme del documento, del que cuelgan los
 * tokens de color en styles.scss.
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly _theme = signal<Theme>((localStorage.getItem(THEME_KEY) as Theme) ?? 'dark');
  readonly theme = this._theme.asReadonly();

  constructor() {
    // Sincroniza el atributo del documento con la señal en cada cambio.
    effect(() => {
      document.documentElement.setAttribute('data-theme', this._theme());
      // Bootstrap 5.3 reacciona a data-bs-theme: así sus componentes siguen el tema.
      document.documentElement.setAttribute('data-bs-theme', this._theme());
      localStorage.setItem(THEME_KEY, this._theme());
    });
  }

  toggle(): void {
    this._theme.update((t) => (t === 'dark' ? 'light' : 'dark'));
  }

  set(theme: Theme): void {
    this._theme.set(theme);
  }
}
