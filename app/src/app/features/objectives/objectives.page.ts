import { Component, computed, effect, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack, arrowForward } from 'ionicons/icons';
import { VisitStateService } from '../../core/visit-state.service';
import { GamificationService } from '../../core/gamification.service';
import { TabBar } from '../../shared/tab-bar/tab-bar';

interface MissionStatus { id: string; title: string; icon: string | null; goalType: string; target: number; current: number; xpReward: number; completed: boolean; }
interface Gamification { missions: MissionStatus[]; allComplete: boolean; reward: string | null; xp: number; level: string; xpToNextLevel: number; }

/** Objetivos: misiones auto-evaluadas, nivel/XP y premio final con splash al 100%. */
@Component({
  selector: 'app-objectives',
  standalone: true,
  imports: [IonContent, IonIcon, IonSpinner, TabBar],
  templateUrl: './objectives.page.html',
  styleUrl: './objectives.page.scss',
})
export class ObjectivesPage {
  private readonly state = inject(VisitStateService);
  private readonly gam = inject(GamificationService);
  private readonly router = inject(Router);

  readonly data = signal<Gamification | null>(null);
  readonly loading = signal(true);

  readonly xpPct = computed(() => {
    const d = this.data(); if (!d) return 0;
    const total = d.xp + d.xpToNextLevel;
    return total > 0 ? Math.round((d.xp / total) * 100) : 100;
  });

  constructor() {
    addIcons({arrowBack,arrowForward});
    const sid = this.state.session().showroomId;
    const vid = this.state.session().visitId;
    if (vid && sid) {
      this.gam.refresh(vid, sid);
      effect(() => {
        const d = this.gam.data() as any;
        if (d) { this.data.set(d); this.loading.set(false); }
      });
    } else { this.loading.set(false); }
  }

  back(): void { this.router.navigate(['/home']); }
}
