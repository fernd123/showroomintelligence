import { Component, computed, effect, inject, signal } from '@angular/core';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { AnalyticsService } from '../../core/analytics/analytics.service';
import { AdminService, AudienceSlice } from '../../core/admin/admin.service';
import { FunnelStage, TopCollection } from '../../core/models/analytics.models';
import { ModuleStateService } from '../../core/module/module-state.service';
import { ExpenseService, ExpenseAnalytics } from '../../core/expense/expense.service';

/** Analítica de la sede: básica (embudo, audiencia, top) + premium CRM de gasto si el módulo está activo. */
@Component({
  selector: 'app-analytics',
  standalone: true,
  templateUrl: './analytics.html',
  styleUrls: ['../_shared.scss', './analytics.scss'],
})
export class Analytics {
  private readonly showrooms = inject(ShowroomService);
  private readonly analytics = inject(AnalyticsService);
  private readonly admin = inject(AdminService);
  private readonly expenses = inject(ExpenseService);
  readonly modules = inject(ModuleStateService);
  readonly crmActive = this.modules.crmActive;

  readonly funnel = signal<FunnelStage[]>([]);
  readonly audience = signal<AudienceSlice[]>([]);
  readonly top = signal<TopCollection[]>([]);
  readonly expAnalytics = signal<ExpenseAnalytics | null>(null);

  private readonly catLabels: Record<string, string> = {
    TRANSPORT: 'Traslado', HOTEL: 'Hotel', RESTAURANT: 'Restaurante',
    CATERING: 'Catering', MERCHANDISING: 'Merchandising', OTHER: 'Otros',
  };
  readonly categoryBreakdown = computed(() => {
    const a = this.expAnalytics();
    if (!a?.byCategory) return [];
    const max = Math.max(1, ...Object.values(a.byCategory));
    return Object.entries(a.byCategory)
      .map(([key, amount]) => ({ key, label: this.catLabels[key] ?? key, amount, pct: Math.round((100 * amount) / max) }))
      .sort((x, y) => y.amount - x.amount);
  });

  private readonly palette = ['#3B6CFF', '#5B85FF', '#8AA8FF', '#475569', '#334155'];

  /** Construye el conic-gradient del donut a partir de los porcentajes. */
  readonly donut = computed(() => {
    let acc = 0;
    const stops = this.audience().map((a, i) => {
      const from = acc; acc += a.pct;
      return `${this.palette[i % this.palette.length]} ${from}% ${acc}%`;
    });
    return stops.length ? `conic-gradient(${stops.join(',')})` : 'conic-gradient(#334155 0 100%)';
  });

  color(i: number): string { return this.palette[i % this.palette.length]; }

  constructor() {
    this.modules.load();
    effect(() => {
      const id = this.showrooms.selectedId();
      if (id) {
        this.analytics.funnel(id).subscribe((f) => this.funnel.set(f));
        this.analytics.topCollections(id).subscribe((t) => this.top.set(t));
        this.admin.audience(id).subscribe((a) => this.audience.set(a));
        if (this.crmActive()) this.expenses.analytics(id).subscribe((a) => this.expAnalytics.set(a));
      }
    });
  }
}
