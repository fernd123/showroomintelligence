import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { cloudDownloadOutline, shareSocialOutline, sparklesOutline } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { GamificationService } from '../../core/gamification.service';
import { ModulesService } from '../../core/modules.service';

interface Report { visitId: string; status: string; narrative: string | null; generatedAt: string | null; }

/** Pantalla final de visita: estadísticas, descarga PDF e informe IA. */
@Component({
  selector: 'app-report',
  standalone: true,
  imports: [IonContent, IonButton, IonIcon, IonSpinner],
  templateUrl: './report.page.html',
  styleUrl: './report.page.scss',
})
export class ReportPage {
  private readonly api    = inject(ApiService);
  private readonly state  = inject(VisitStateService);
  private readonly gam    = inject(GamificationService);
  readonly mod            = inject(ModulesService);
  private readonly router = inject(Router);

  readonly allComplete = computed(() => this.gam.data()?.allComplete ?? false);
  readonly reward      = computed(() => this.gam.data()?.reward ?? null);
  readonly level       = computed(() => this.gam.data()?.level ?? null);
  readonly favCount    = computed(() => {
    const m = this.gam.data();
    return m?.missions?.find((x: any) => x.goalType === 'MARK_FAVORITES')?.current ?? 0;
  });

  readonly report     = signal<Report | null>(null);
  readonly visit      = signal<any>(null);
  readonly finishing  = signal(true);
  readonly downloading = signal(false);
  readonly narrativeOpen = signal(false);
  private pollTimer: any = null;

  readonly ready = computed(() => this.report()?.status === 'READY');

  readonly durationMin = computed(() => {
    const v = this.visit();
    if (!v?.startedAt) return null;
    const start = new Date(v.startedAt).getTime();
    const end   = v.finishedAt ? new Date(v.finishedAt).getTime() : Date.now();
    return Math.round((end - start) / 60000);
  });

  constructor() {
    addIcons({ cloudDownloadOutline, shareSocialOutline, sparklesOutline });
    this.finishVisit();
  }

  private finishVisit(): void {
    const visitId = this.state.session().visitId;
    if (!visitId) { this.finishing.set(false); return; }
    this.api.finishVisit(visitId).subscribe({
      next:  (v) => { this.visit.set(v);  this.requestAndPoll(visitId); },
      error: ()  => { this.api.getVisit(visitId).subscribe((v) => this.visit.set(v)); this.requestAndPoll(visitId); },
    });
  }

  private requestAndPoll(visitId: string): void {
    this.api.requestReport(visitId).subscribe({ next: () => this.poll(visitId), error: () => this.poll(visitId) });
  }

  private poll(visitId: string): void {
    const tick = () => this.api.report(visitId).subscribe({
      next: (r) => {
        this.report.set(r);
        this.finishing.set(false);
        if (r.status === 'PENDING') this.pollTimer = setTimeout(tick, 1800);
      },
      error: () => this.finishing.set(false),
    });
    tick();
  }

  /** Descarga el PDF generado en el backend. */
  downloadPdf(): void {
    const visitId = this.state.session().visitId;
    if (!visitId) return;
    this.downloading.set(true);
    this.api.downloadReportPdf(visitId).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = 'mi-informe.pdf'; a.click();
        URL.revokeObjectURL(url);
        this.downloading.set(false);
      },
      error: () => this.downloading.set(false),
    });
  }

  async share(): Promise<void> {
    const text  = this.report()?.narrative ?? '';
    const title = 'Mi memoria de diseño';
    try {
      if ((navigator as any).share) await (navigator as any).share({ title, text });
      else await navigator.clipboard.writeText(`${title}\n\n${text}`);
    } catch { /* cancelado */ }
  }

  home(): void {
    clearTimeout(this.pollTimer);
    this.state.clear();
    this.router.navigate(['']);
  }
}
