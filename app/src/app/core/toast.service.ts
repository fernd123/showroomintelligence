import { Injectable, signal } from '@angular/core';

export interface AppToast {
  id: number;
  kind: 'mission' | 'levelup' | 'info';
  title: string;
  subtitle?: string;
  icon?: string;
}

/** Cola simple de toasts (misión cumplida, subida de nivel). */
@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly toasts = signal<AppToast[]>([]);
  private seq = 0;

  show(t: Omit<AppToast, 'id'>, ms = 3500): void {
    const id = ++this.seq;
    this.toasts.set([...this.toasts(), { ...t, id }]);
    setTimeout(() => this.dismiss(id), ms);
  }

  mission(title: string): void { this.show({ kind: 'mission', title: '¡Misión cumplida!', subtitle: title, icon: 'military_tech' }); }
  levelUp(level: string): void { this.show({ kind: 'levelup', title: '¡Subiste de nivel!', subtitle: level, icon: 'auto_awesome' }, 4200); }

  dismiss(id: number): void { this.toasts.set(this.toasts().filter((t) => t.id !== id)); }
}
