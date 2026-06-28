import { Component, inject } from '@angular/core';
import { IonIcon } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward } from 'ionicons/icons';
import { GamificationService } from '../../core/gamification.service';

/** Splash global de premio: aparece en cualquier pantalla al completar todas las misiones. */
@Component({
  selector: 'app-reward-splash',
  standalone: true,
  imports: [IonIcon],
  template: `
    @if (gam.rewardSplash()) {
      <div class="splash">
        <div class="splash__content">
          <div class="splash__kicker mono">¡Misiones completadas!</div>
          <div class="splash__orb">
            <span class="msr splash__orb-ic">military_tech</span>
          </div>
          <h2 class="display splash__level">{{ gam.data()?.level }}</h2>
          <p class="splash__sub">Has desbloqueado una recompensa en tu visita.</p>
          @if (gam.data()?.reward; as r) {
            <div class="splash__card">
              <span class="msr splash__card-ic">redeem</span>
              <div>
                <div class="splash__card-name">{{ r }}</div>
                <div class="splash__card-hint mono">Muéstralo en recepción</div>
              </div>
            </div>
          }
        </div>
        <button class="splash__btn" (click)="gam.closeRewardSplash()">
          <ion-icon name="arrow-forward"></ion-icon>Seguir explorando
        </button>
      </div>
    }
  `,
  styleUrl: './reward-splash.scss',
})
export class RewardSplash {
  readonly gam = inject(GamificationService);
  constructor() { addIcons({ arrowForward }); }
}
