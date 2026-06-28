import { Component, computed, inject } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward, sparklesOutline } from 'ionicons/icons';
import { VisitStateService } from '../../core/visit-state.service';

/** 09 · Resumen del vector inicial: muestra el perfil de personalidad calculado. */
@Component({
  selector: 'app-survey-result',
  standalone: true,
  imports: [IonContent, IonButton, IonIcon],
  templateUrl: './survey-result.page.html',
  styleUrl: './survey-result.page.scss',
})
export class SurveyResultPage {
  private readonly visitState = inject(VisitStateService);
  private readonly router = inject(Router);

  constructor() { addIcons({ arrowForward, sparklesOutline }); }

  readonly bars = computed(() => {
    const v = this.visitState.session().vector ?? {};
    const entries = Object.entries(v).sort((a, b) => b[1] - a[1]);
    const max = Math.max(1, ...entries.map(([, n]) => n));
    return entries.map(([style, value]) => ({ style, value, pct: Math.round((value / max) * 100) }));
  });
  readonly dominant = computed(() => this.bars()[0]?.style ?? null);

  explore(): void { this.router.navigate(['/home']); }
}
