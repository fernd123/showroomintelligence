import { Injectable, inject, signal } from '@angular/core';
import { ApiService } from './api.service';
import { ToastService } from './toast.service';

export interface Gamification {
  missions: { id: string; title: string; icon: string | null; goalType: string; target: number; current: number; xpReward: number; completed: boolean }[];
  allComplete: boolean; reward: string | null; xp: number; level: string; xpToNextLevel: number;
}

/**
 * Estado global de gamificación: cualquier pantalla puede pedir un refresh tras
 * una acción (favorito, escaneo…) y se disparan toasts + confeti de forma central.
 * También expone el nivel/XP en vivo para la cabecera de "Explorar".
 */
@Injectable({ providedIn: 'root' })
export class GamificationService {
  private readonly api = inject(ApiService);
  private readonly toast = inject(ToastService);

  readonly data = signal<Gamification | null>(null);
  readonly confetti = signal(false);
  readonly rewardSplash = signal(false);

  private lastDone: string[] = [];
  private lastLevel: string | null = null;
  private initialized = false;

  /** Refresca el progreso y lanza toasts/confeti por las novedades. */
  refresh(visitId: string, showroomId: string): void {
    this.api.missions(visitId, showroomId).subscribe({
      next: (d: any) => {
        const nowDone = (d.missions ?? []).filter((m: any) => m.completed).map((m: any) => m.id);
        if (this.initialized) {
          const fresh = nowDone.filter((id: string) => !this.lastDone.includes(id));
          for (const id of fresh) {
            const m = d.missions.find((x: any) => x.id === id);
            if (m) { this.toast.mission(m.title); this.burst(); }
          }
          if (this.lastLevel && d.level !== this.lastLevel) { this.toast.levelUp(d.level); this.burst(); }
        }
        this.lastDone = nowDone;
        this.lastLevel = d.level;
        this.initialized = true;
        this.data.set(d);
        // Splash de premio: se dispara en cualquier pantalla en cuanto allComplete = true.
        if (d.allComplete && d.reward) {
          const key = 'si.reward.' + visitId;
          if (!sessionStorage.getItem(key)) {
            sessionStorage.setItem(key, '1');
            this.rewardSplash.set(true);
            this.burst();
          }
        }
      },
      error: () => {},
    });
  }

  /** Fuerza el baseline (lastDone/lastLevel/initialized) sin disparar toasts ni confeti.
   *  A diferencia de la inicialización automática, sobreescribe siempre el baseline
   *  para que el siguiente refresh() detecte correctamente el delta tras una acción. */
  seedBaseline(d: any): void {
    this.lastDone = (d?.missions ?? []).filter((m: any) => m.completed).map((m: any) => m.id);
    this.lastLevel = d?.level ?? null;
    this.initialized = true;
    this.data.set(d);
  }

  burst(): void {
    this.confetti.set(true);
    setTimeout(() => this.confetti.set(false), 2200);
  }

  closeRewardSplash(): void { this.rewardSplash.set(false); }

  reset(): void { this.lastDone = []; this.lastLevel = null; this.initialized = false; this.data.set(null); }
}
