import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { VisitService } from '../../core/visit/visit.service';
import { ModuleStateService } from '../../core/module/module-state.service';
import { ExpenseService, ExpenseAnalytics } from '../../core/expense/expense.service';
import { Visit } from '../../core/models/visit.models';

/** Visitas = módulo CRM. Listado con filtros; alta/edición y gastos viven en /visits/:id. */
@Component({
  selector: 'app-visits',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './visits.html',
  styleUrl: './visits.scss',
})
export class Visits {
  private readonly showrooms = inject(ShowroomService);
  private readonly visits = inject(VisitService);
  private readonly expenses = inject(ExpenseService);
  readonly modules = inject(ModuleStateService);

  readonly rows = signal<Visit[]>([]);
  readonly totals = signal<Record<string, number>>({});
  readonly expAnalytics = signal<ExpenseAnalytics | null>(null);
  readonly crmActive = this.modules.crmActive;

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

  // Filtros
  readonly search = signal('');
  readonly kindFilter = signal('');     // '', 'Concertada', 'Libre'
  readonly statusFilter = signal('');   // '', 'ACTIVE', 'FINISHED'

  readonly filtered = computed(() => {
    const q = this.search().toLowerCase().trim();
    const k = this.kindFilter(); const st = this.statusFilter();
    return this.rows().filter((v) => {
      const matchQ = !q || (v.visitorName ?? '').toLowerCase().includes(q) || (v.companyName ?? '').toLowerCase().includes(q);
      const matchK = !k || this.kind(v) === k;
      const matchSt = !st || v.status === st;
      return matchQ && matchK && matchSt;
    });
  });

  constructor() {
    this.modules.load();
    effect(() => {
      const id = this.showrooms.selectedId();
      if (id) {
        this.visits.listVisits(id).subscribe((r) => {
          this.rows.set(r);
          if (this.crmActive()) r.forEach((v) => this.expenses.summary(v.id).subscribe({
            next: (s) => this.totals.set({ ...this.totals(), [v.id]: s.total }), error: () => {},
          }));
        });
        if (this.crmActive()) this.expenses.analytics(id).subscribe((a) => this.expAnalytics.set(a));
      }
    });
  }

  kind(v: Visit): 'Concertada' | 'Libre' { return v.assignedSalesId ? 'Concertada' : 'Libre'; }
  total(v: Visit): number { return this.totals()[v.id] ?? 0; }
  when(v: Visit): string {
    if (!v.startedAt) return '—';
    const d = new Date(v.startedAt);
    return d.toLocaleDateString('es-ES', { day: '2-digit', month: '2-digit' }) + ' ' + d.toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' });
  }
}
