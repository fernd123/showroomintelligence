import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonIcon, IonSpinner, IonButton } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward, mapOutline, flagOutline, sparklesOutline, chevronForward, qrCodeOutline } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { GamificationService } from '../../core/gamification.service';
import { ModulesService } from '../../core/modules.service';
import { Collection } from '../../core/models';
import { TabBar } from '../../shared/tab-bar/tab-bar';
import { ScanSheet } from '../../shared/scan-sheet/scan-sheet';

/** Explorar: colecciones de la sede + recomendación viva + tab bar + escaneo. */
@Component({
  selector: 'app-home',
  standalone: true,
  imports: [IonContent, IonIcon, IonSpinner, IonButton, TabBar, ScanSheet],
  templateUrl: './home.page.html',
  styleUrl: './home.page.scss',
})
export class HomePage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  readonly gam = inject(GamificationService);
  readonly mod = inject(ModulesService);
  private readonly router = inject(Router);

  readonly collections = signal<Collection[]>([]);
  readonly recommended = signal<{ collectionId: string; name: string; matchPct: number; reason: string | null } | null>(null);
  readonly loading = signal(true);
  readonly level = computed(() => { const d = this.gam.data(); return d ? { level: d.level, xp: d.xp } : null; });
  readonly scanOpen = signal(false);
  readonly finishOpen = signal(false);
  readonly finishMsg = signal('');

  constructor() {
    addIcons({ arrowForward, mapOutline, flagOutline, sparklesOutline, chevronForward, qrCodeOutline });
    const showroomId = this.state.session().showroomId;
    const visitId = this.state.session().visitId;
    if (showroomId) {
      this.api.collections(showroomId).subscribe({
        next: (c) => { this.collections.set(c); this.loading.set(false); },
        error: () => this.loading.set(false),
      });
    } else { this.loading.set(false); }
    if (visitId) {
      this.api.recommendations(visitId, 1).subscribe({ next: (r) => { if (r?.length) this.recommended.set(r[0]); }, error: () => {} });
      if (showroomId && this.mod.objectives) this.gam.refresh(visitId, showroomId);
    }
  }

  thumb(c: Collection): string | null { return c.attachments?.find((a) => a.type === 'image')?.url ?? null; }
  open(id: string): void { this.router.navigate(['/collection', id]); }
  goMap(): void { this.router.navigate(['/map']); }
  goObjectives(): void { this.router.navigate(['/objectives']); }
  finishVisit(): void {
    const sid = this.state.session().showroomId;
    const vid = this.state.session().visitId;
    if (!vid || !sid || !this.mod.objectives) { this.router.navigate(['/report']); return; }
    this.api.missions(vid, sid).subscribe({
      next: (d: any) => {
        const pending = (d.missions ?? []).filter((m: any) => !m.completed);
        if (pending.length && d.reward) {
          const names = pending.slice(0, 2).map((m: any) => m.title).join(', ');
          const extra = pending.length > 2 ? ` y ${pending.length - 2} más` : '';
          this.finishMsg.set(`Te falta completar: ${names}${extra}. Complétalas para ganar tu regalo: «${d.reward}».`);
        } else if (pending.length) {
          this.finishMsg.set(`Aún tienes ${pending.length} objetivo(s) sin completar.`);
        } else {
          this.finishMsg.set('¡Has completado todos los objetivos! ¿Finalizar tu visita?');
        }
        this.finishOpen.set(true);
      },
      error: () => this.router.navigate(['/report']),
    });
  }
  confirmFinish(): void { this.finishOpen.set(false); this.router.navigate(['/report']); }
  cancelFinish(): void { this.finishOpen.set(false); }
  openScan(): void { this.scanOpen.set(true); }
  closeScan(): void { this.scanOpen.set(false); }
}
