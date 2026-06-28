import { Component, computed, effect, inject, signal } from '@angular/core';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { VisitService } from '../../core/visit/visit.service';
import { LeadView, Visit } from '../../core/models/visit.models';

/** Leads: resultado comercial de las visitas. Ficha de contacto + señales + exportar CSV. */
@Component({
  selector: 'app-leads',
  standalone: true,
  templateUrl: './leads.html',
  styleUrl: './leads.scss',
})
export class Leads {
  private readonly showrooms = inject(ShowroomService);
  private readonly visits = inject(VisitService);

  readonly rows = signal<LeadView[]>([]);
  readonly onlyHot = signal(false);
  readonly selectedId = signal<string | null>(null);
  readonly detail = signal<Visit | null>(null);

  readonly vector = computed(() => {
    const v = this.detail();
    if (!v) return [];
    const total = Object.values(v.initialVector).reduce((a, b) => a + b, 0) || 1;
    return Object.entries(v.initialVector)
      .map(([style, weight]) => ({ style, pct: Math.round((100 * weight) / total) }))
      .sort((a, b) => b.pct - a.pct);
  });

  get hotCount(): number { return this.rows().filter((r) => r.hot).length; }

  constructor() {
    effect(() => {
      const id = this.showrooms.selectedId();
      this.onlyHot();
      if (id) this.visits.leads(id, this.onlyHot()).subscribe((r) => {
        this.rows.set(r);
        // Si el seleccionado ya no está en la lista filtrada, reselecciona el primero (o limpia).
        const stillThere = this.selectedId() && r.some((x) => x.visitId === this.selectedId());
        if (!stillThere) {
          if (r.length) this.select(r[0].visitId);
          else { this.selectedId.set(null); this.detail.set(null); }
        }
      });
    });
  }

  select(visitId: string): void {
    this.selectedId.set(visitId);
    this.visits.getVisit(visitId).subscribe((v) => this.detail.set(v));
  }

  iconFor(type: string): string {
    return { LOVE: 'favorite', LIKE: 'thumb_up', SAVE: 'bookmark', PHOTO: 'photo_camera', SHARE: 'ios_share', VIEW: 'visibility' }[type] ?? 'circle';
  }
  labelFor(type: string): string {
    return { LOVE: 'Me encanta', LIKE: 'Me gusta', SAVE: 'Guardado', PHOTO: 'Foto', SHARE: 'Compartido', VIEW: 'Ficha vista' }[type] ?? type;
  }
  timeOf(iso: string): string {
    if (!iso) return '';
    return new Date(iso).toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' });
  }

  /** Exporta los leads visibles a CSV. */
  exportCsv(): void {
    const head = ['Nombre', 'Empresa', 'Tipo', 'LeadScore', 'Caliente', 'Estado', 'Interacciones'];
    const lines = this.rows().map((r) => [
      r.visitorName ?? '', r.company ?? '', r.visitorType ?? '', r.leadScore,
      r.hot ? 'Sí' : 'No', r.status, r.interactionCount,
    ].map((c) => `"${String(c).replace(/"/g, '""')}"`).join(','));
    const csv = [head.join(','), ...lines].join('\n');
    const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = 'leads.csv'; a.click();
    URL.revokeObjectURL(url);
  }
}
