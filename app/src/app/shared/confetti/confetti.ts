import { Component, inject } from '@angular/core';
import { GamificationService } from '../../core/gamification.service';

/** Confeti que explota al completar misión / subir de nivel (global). */
@Component({
  selector: 'app-confetti',
  standalone: true,
  template: `
    @if (gam.confetti()) {
      <div class="cf">
        @for (p of pieces; track p) {
          <span class="cf__p" [style.left.%]="p.x" [style.background]="p.c"
                [style.animation-delay.ms]="p.d" [style.transform]="'rotate(' + p.r + 'deg)'"></span>
        }
      </div>
    }
  `,
  styleUrl: './confetti.scss',
})
export class Confetti {
  readonly gam = inject(GamificationService);
  readonly pieces = Array.from({ length: 60 }).map(() => ({
    x: Math.random() * 100,
    c: ['#3B6CFF', '#E5484D', '#1F8A5B', '#eab308', '#8AA8FF'][Math.floor(Math.random() * 5)],
    d: Math.floor(Math.random() * 600),
    r: Math.floor(Math.random() * 360),
  }));
}
