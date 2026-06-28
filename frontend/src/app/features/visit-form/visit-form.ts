import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { VisitService } from '../../core/visit/visit.service';
import { ModuleStateService } from '../../core/module/module-state.service';
import { ExpenseService, VisitExpense } from '../../core/expense/expense.service';
import { AdminService, TeamMember } from '../../core/admin/admin.service';
import { CatalogService } from '../../core/catalog/catalog.service';
import { Visit } from '../../core/models/visit.models';
import { ConfirmService } from '../../shared/confirm/confirm.service';

const RESPONSIBLES = ['EMPRESA', 'AGENTE', 'COMERCIAL', 'EXTERNO'];
const CATEGORIES = [
  { key: 'TRANSPORT', label: 'Traslado', icon: 'directions_car' },
  { key: 'HOTEL', label: 'Hotel', icon: 'hotel' },
  { key: 'RESTAURANT', label: 'Restaurante', icon: 'restaurant' },
  { key: 'CATERING', label: 'Catering', icon: 'lunch_dining' },
  { key: 'MERCHANDISING', label: 'Merchandising', icon: 'redeem' },
];
const CAT_LABELS: Record<string, string> = {
  TRANSPORT: 'Traslado', HOTEL: 'Hotel', RESTAURANT: 'Restaurante', CATERING: 'Catering', MERCHANDISING: 'Merchandising',
};

/** Convierte un ISO UTC del backend a "YYYY-MM-DDTHH:MM" en hora local para datetime-local. */
function toLocalDatetimeInput(isoUtc: string): string {
  const d = new Date(isoUtc);
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
}

/** Convierte el valor de un datetime-local ("YYYY-MM-DDTHH:MM", hora local) a ISO UTC. */
function localDatetimeInputToISO(local: string): string {
  return new Date(local).toISOString();
}

/** Alta/edición de visita (C5): datos + acceso + asignación (base) + gastos por categoría (premium). */
@Component({
  selector: 'app-visit-form',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './visit-form.html',
  styleUrls: ['../../shared/form.scss', './visit-form.scss'],
})
export class VisitForm {
  readonly id = input<string>();

  private readonly showrooms = inject(ShowroomService);
  private readonly visits = inject(VisitService);
  private readonly expenses = inject(ExpenseService);
  private readonly admin = inject(AdminService);
  private readonly catalog = inject(CatalogService);
  private readonly router = inject(Router);
  readonly modules = inject(ModuleStateService);
  private readonly confirm = inject(ConfirmService);

  readonly types = signal<{ id: string; name: string }[]>([]);
  readonly responsibles = RESPONSIBLES;
  readonly categories = CATEGORIES;
  readonly crmActive = this.modules.crmActive;
  readonly team = signal<TeamMember[]>([]);

  readonly data = signal({
    visitorName: '', isCompany: false, companyName: '', visitorEmail: '', phone: '',
    visitorType: '', groupSize: 1, accessMethod: 'QR',
    assignMode: 'MANUAL', assignedSalesId: '', scheduledAt: '', generalComments: '',
  });

  readonly currentId = signal<string | null>(null);
  readonly status = signal<string | null>(null);
  readonly expenseRows = signal<VisitExpense[]>([]);
  readonly activity = signal<{ icon: string; label: string; time: string; weight: number }[]>([]);
  readonly leadScore = signal(0);
  readonly hotLead = signal(false);
  readonly saved = signal(false);
  readonly errorMsg = signal<string | null>(null);
  readonly cancelOpen = signal(false);
  readonly cancelReason = signal('');
  readonly drafts = signal<Record<string, any>>({});

  /** Mínimos para guardar: nombre y, si es empresa, el nombre de empresa. */
  readonly canSave = computed(() => {
    const d = this.data();
    if (!d.visitorName.trim()) return false;
    if (d.isCompany && !d.companyName.trim()) return false;
    if (d.assignMode === 'MANUAL' && !d.assignedSalesId.trim()) return false;
    return true;
  });

  readonly byCategory = computed(() => {
    const map: Record<string, VisitExpense[]> = {};
    for (const c of CATEGORIES) map[c.key] = [];
    for (const e of this.expenseRows()) (map[e.category] ??= []).push(e);
    return map;
  });
  readonly total = computed(() => this.expenseRows().reduce((a, e) => a + (e.cost || 0), 0));
  /** Resumen en vivo: total por categoría para el panel derecho. */
  readonly summaryRows = computed(() =>
    CATEGORIES.map((c) => ({ label: c.label, icon: c.icon, total: (this.byCategory()[c.key] ?? []).reduce((a, e) => a + (e.cost || 0), 0) }))
      .filter((r) => r.total > 0));

  constructor() {
    this.modules.load();
    this.admin.team().subscribe({ next: (t) => this.team.set(t), error: () => {} });
    this.catalog.visitorTypes().subscribe({ next: (ts: any) => this.types.set(ts.map((t: any) => ({ id: t.id, name: t.name }))), error: () => {} });
    effect(() => {
      const id = this.id();
      if (id) {
        this.currentId.set(id);
        this.visits.getVisit(id).subscribe((v: Visit) => { this.status.set(v.status); this.leadScore.set(v.leadScore); this.hotLead.set(v.hotLead); this.activity.set(this.buildActivity(v)); this.data.set({
          ...this.data(),
          visitorName: v.visitorName ?? '', isCompany: !!v.companyName, companyName: v.companyName ?? '',
          visitorEmail: v.visitorEmail ?? '', phone: v.visitorPhone ?? '',
          scheduledAt: v.startedAt ? toLocalDatetimeInput(v.startedAt) : '',
          generalComments: v.generalComments ?? '',
          visitorType: v.visitorType ?? '', assignMode: v.assignedSalesId ? 'MANUAL' : 'FREE',
          assignedSalesId: v.assignedSalesId ?? '',
        }); });
        if (this.crmActive()) this.loadExpenses(id);
      }
    });
  }

  private loadExpenses(id: string) { this.expenses.list(id).subscribe((e) => this.expenseRows.set(e)); }

  private buildActivity(v: Visit) {
    const ic: Record<string, string> = { LOVE: 'favorite', LIKE: 'thumb_up', SAVE: 'bookmark', PHOTO: 'photo_camera', SHARE: 'ios_share', VIEW: 'visibility' };
    const lb: Record<string, string> = { LOVE: 'Me encanta', LIKE: 'Me gusta', SAVE: 'Guardado', PHOTO: 'Foto', SHARE: 'Compartido', VIEW: 'Ficha vista' };
    return [...(v.interactions ?? [])]
      .sort((a, b) => (b.occurredAt ?? '').localeCompare(a.occurredAt ?? ''))
      .map((it) => ({
        icon: ic[it.type] ?? 'circle', label: lb[it.type] ?? it.type, weight: it.weight,
        time: it.occurredAt ? new Date(it.occurredAt).toLocaleTimeString('es-ES', { hour: '2-digit', minute: '2-digit' }) : '',
      }));
  }
  patch(k: string, v: any) { this.data.set({ ...this.data(), [k]: v }); }

  saveVisit(goBack = false): void {
    const d = this.data(); const sid = this.showrooms.selectedId();
    if (!this.canSave()) {
      this.errorMsg.set('Completa los campos obligatorios: nombre' + (d.isCompany ? ', empresa' : '') + (d.assignMode === 'MANUAL' ? ', comercial' : '') + '.');
      return;
    }
    if (!sid) { this.errorMsg.set('Selecciona un showroom en la barra lateral.'); return; }
    this.errorMsg.set(null);
    const assigned = d.assignMode === 'FREE' ? null : (d.assignedSalesId || 'self');
    if (this.currentId()) {
      this.visits.updateVisit(this.currentId()!, {
        visitorName: d.visitorName, visitorEmail: d.visitorEmail || null, visitorPhone: d.phone || null,
        visitorType: d.visitorType || null, companyName: d.isCompany ? (d.companyName || null) : null,
        assignedSalesId: assigned, startedAt: d.scheduledAt ? localDatetimeInputToISO(d.scheduledAt) : null,
        generalComments: d.generalComments || null,
      }).subscribe({
        next: () => this.flag(goBack),
        error: () => this.errorMsg.set('No se pudo guardar la visita. Revisa la conexión con el backend.'),
      });
      return;
    }
    this.visits.startVisit({
      showroomId: sid, visitorName: d.visitorName, visitorEmail: d.visitorEmail || null,
      visitorType: d.visitorType || null, companyName: d.isCompany ? (d.companyName || null) : null,
      assignedSalesId: assigned, phone: d.phone || null, groupSize: d.groupSize,
      accessMethod: d.accessMethod, generalComments: d.generalComments || null, scheduledAt: d.scheduledAt || null,
    } as any).subscribe({
      next: (v) => { this.currentId.set(v.id); this.flag(goBack); },
      error: () => this.errorMsg.set('No se pudo guardar la visita. Revisa la conexión con el backend.'),
    });
  }
  private flag(goBack: boolean) {
    this.saved.set(true); setTimeout(() => this.saved.set(false), 1600);
    if (goBack) this.router.navigate(['/visits']);
  }

  draft(cat: string) { return this.drafts()[cat] ?? {}; }
  patchExp(cat: string, k: string, v: any) {
    const all = { ...this.drafts() }; all[cat] = { ...this.draft(cat), [k]: v }; this.drafts.set(all);
  }
  addExpense(cat: string): void {
    const id = this.currentId(); const d = this.draft(cat);
    if (!id) { alert('Primero guarda la visita.'); return; }
    if (!d.cost) return;
    this.expenses.add(id, { category: cat, ...d, cost: +d.cost }).subscribe(() => {
      const all = { ...this.drafts() }; delete all[cat]; this.drafts.set(all); this.loadExpenses(id);
    });
  }
  removeExpense(e: VisitExpense): void {
    const id = this.currentId(); if (!id) return;
    this.expenses.remove(id, e.id).subscribe(() => this.loadExpenses(id));
  }

  summary(e: VisitExpense): string {
    const parts: string[] = [];
    if (e.serviceType) parts.push(e.serviceType);
    if (e.placeName) parts.push(e.placeName);
    if (e.rooms) parts.push(e.rooms + ' hab.');
    if (e.mealType) parts.push(e.mealType);
    if (e.bags) parts.push(e.bags + ' bolsas');
    if (e.people) parts.push(e.people + ' pers.');
    if (e.responsible) parts.push('· ' + e.responsible);
    return parts.join(' ');
  }

  finishVisit(): void {
    const id = this.currentId(); if (!id) return;
    this.confirm.ask({ title: 'Finalizar visita', message: '¿Finalizar esta visita?', confirmText: 'Finalizar' }).then((ok) => {
      if (!ok) return;
      this.visits.finishVisit(id).subscribe({ next: (v) => this.status.set(v.status), error: () => this.errorMsg.set('No se pudo finalizar.') });
    });
  }
  cancelVisit(): void {
    const id = this.currentId(); if (!id) return;
    this.cancelReason.set('');
    this.cancelOpen.set(true);
  }
  confirmCancel(): void {
    const id = this.currentId(); if (!id) return;
    this.visits.cancelVisit(id, this.cancelReason() ?? '').subscribe({
      next: (v) => { this.status.set(v.status); this.cancelOpen.set(false); },
      error: () => { this.errorMsg.set('No se pudo cancelar.'); this.cancelOpen.set(false); },
    });
  }
}
