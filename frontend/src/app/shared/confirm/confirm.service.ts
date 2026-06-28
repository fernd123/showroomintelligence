import { Injectable, signal } from '@angular/core';

export interface ConfirmOptions {
  title?: string;
  message: string;
  confirmText?: string;
  cancelText?: string;
  danger?: boolean;
}

interface ConfirmState extends ConfirmOptions {
  resolve: (ok: boolean) => void;
}

/** Servicio de confirmación: reemplaza window.confirm por un modal propio de la plataforma. */
@Injectable({ providedIn: 'root' })
export class ConfirmService {
  readonly state = signal<ConfirmState | null>(null);

  /** Abre el diálogo y resuelve true/false según la elección del usuario. */
  ask(opts: ConfirmOptions): Promise<boolean> {
    return new Promise((resolve) => this.state.set({ ...opts, resolve }));
  }

  answer(ok: boolean) {
    const s = this.state();
    if (s) { s.resolve(ok); this.state.set(null); }
  }
}
