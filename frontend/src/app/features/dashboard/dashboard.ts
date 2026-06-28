import { Component, computed, effect, inject, signal } from '@angular/core';

import { AuthService } from '../../core/auth/auth.service';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { AnalyticsService } from '../../core/analytics/analytics.service';
import { ActivityItem, DashboardSummary, FunnelStage, TopCollection } from '../../core/models/analytics.models';

/** Resumen del showroom seleccionado, con KPIs, embudo, actividad y top colecciones reales. */
@Component({
  selector: 'app-dashboard',
  standalone: true,
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss',
})
export class Dashboard {
  private readonly auth = inject(AuthService);
  private readonly showrooms = inject(ShowroomService);
  private readonly analytics = inject(AnalyticsService);

  readonly user = this.auth.user;
  readonly showroom = this.showrooms.selected;

  readonly summary = signal<DashboardSummary | null>(null);
  readonly activity = signal<ActivityItem[]>([]);
  readonly funnel = signal<FunnelStage[]>([]);
  readonly top = signal<TopCollection[]>([]);
  readonly loading = signal(false);

  readonly kpis = computed(() => {
    const s = this.summary();
    return [
      { label: 'Visitantes hoy', value: s?.visitorsToday ?? 0, live: false },
      { label: 'Activos ahora', value: s?.activeNow ?? 0, live: true },
      { label: 'Leads calientes', value: s?.hotLeads ?? 0, live: false },
      { label: 'Score medio', value: s?.avgLeadScore ?? 0, live: false },
      { label: 'Conversión', value: (s?.conversionPct ?? 0) + '%', live: false },
    ];
  });

  constructor() {
    // Recarga los datos cada vez que cambia la sede seleccionada.
    effect(() => {
      const id = this.showrooms.selectedId();
      if (id) {
        this.fetch(id);
      }
    });
  }

  private fetch(showroomId: string): void {
    this.loading.set(true);
    this.analytics.dashboard(showroomId).subscribe((d) => {
      this.summary.set(d);
      this.loading.set(false);
    });
    this.analytics.activity(showroomId).subscribe((a) => this.activity.set(a));
    this.analytics.funnel(showroomId).subscribe((f) => this.funnel.set(f));
    this.analytics.topCollections(showroomId).subscribe((t) => this.top.set(t));
  }

  relativeTime(iso: string): string {
    const diffMin = Math.round((Date.now() - new Date(iso).getTime()) / 60000);
    if (diffMin < 1) return 'ahora';
    if (diffMin < 60) return `hace ${diffMin} min`;
    const h = Math.round(diffMin / 60);
    return `hace ${h} h`;
  }
}
