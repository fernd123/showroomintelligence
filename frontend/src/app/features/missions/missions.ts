import { Component, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { AdminService, Mission } from '../../core/admin/admin.service';
import { Modal } from '../../shared/modal/modal';
import { ConfirmService } from '../../shared/confirm/confirm.service';
import { IconSelect } from '../../shared/icon-select/icon-select';
import { Showroom } from '../../core/models/showroom.models';

/** Tipos de objetivo con etiqueta en castellano. */
const GOAL_OPTIONS: { value: string; label: string }[] = [
  { value: 'COMPLETE_SURVEY', label: 'Completar la encuesta' },
  { value: 'SCAN_PIECES', label: 'Escanear piezas' },
  { value: 'MARK_FAVORITES', label: 'Marcar favoritos' },
  { value: 'LOVE_COLLECTIONS', label: 'Dar "me encanta"' },
  { value: 'TAKE_PHOTOS', label: 'Hacer fotos' },
  { value: 'DISCOVER_STYLES', label: 'Descubrir estilos' },
  { value: 'VISIT_ZONES', label: 'Recorrer zonas' },
  { value: 'SHARE_REPORT', label: 'Compartir la memoria' },
  { value: 'DOWNLOAD_REPORT', label: 'Descargar la memoria' },
  { value: 'FINISH_VISIT', label: 'Finalizar la visita' },
];

/** Objetivos del showroom (misiones) con alta, edición y borrado. */
@Component({
  selector: 'app-missions',
  standalone: true,
  imports: [FormsModule, Modal, IconSelect],
  templateUrl: './missions.html',
  styleUrls: ['../_shared.scss', '../../shared/form.scss', './missions.scss'],
})
export class Missions {
  private readonly showrooms = inject(ShowroomService);
  private readonly admin = inject(AdminService);
  private readonly confirm = inject(ConfirmService);
  readonly rows = signal<Mission[]>([]);
  readonly draft = signal<Partial<Mission> | null>(null);
  readonly editId = signal<string | null>(null);
  readonly goals = GOAL_OPTIONS;
  readonly reward = signal('');
  readonly rewardSaved = signal(false);
  readonly allShowrooms = this.showrooms.all;

  /** Etiqueta en castellano de un tipo de objetivo. */
  goalLabel(value?: string): string {
    return GOAL_OPTIONS.find((g) => g.value === value)?.label ?? value ?? '';
  }

  constructor() {
    effect(() => { const id = this.showrooms.selectedId(); if (id) this.reload(id); });
  }
  reload(id = this.showrooms.selectedId()!) {
    this.admin.missions(id).subscribe((r) => this.rows.set(r));
    this.admin.getReward(id).subscribe((r) => this.reward.set(r?.reward ?? ''));
  }

  saveReward() {
    const id = this.showrooms.selectedId(); if (!id) return;
    this.admin.setReward(id, this.reward()).subscribe(() => {
      this.rewardSaved.set(true); setTimeout(() => this.rewardSaved.set(false), 2500);
    });
  }

  add() {
    this.editId.set(null);
    this.draft.set({ showroomId: this.showrooms.selectedId()!, title: '', icon: 'flag', goalType: 'VISIT_ZONES', target: 1, xpReward: 10, availableInAll: true, availableShowroomIds: [] });
  }
  edit(m: Mission) { this.editId.set(m.id); this.draft.set({ ...m, availableShowroomIds: [...(m.availableShowroomIds ?? [])] }); }
  patch<K extends keyof Mission>(k: K, v: Mission[K]) { const d = this.draft(); if (d) this.draft.set({ ...d, [k]: v }); }

  availability(m: Mission): string {
    if (m.availableInAll) return 'Todas';
    const n = m.availableShowroomIds?.length ?? 0;
    return n === 1 ? '1 sede' : `${n} sedes`;
  }
  toggleShowroom(id: string) {
    const d = this.draft(); if (!d) return;
    const set = new Set(d.availableShowroomIds ?? []);
    set.has(id) ? set.delete(id) : set.add(id);
    this.draft.set({ ...d, availableShowroomIds: [...set] });
  }
  isOn(id: string): boolean { return (this.draft()?.availableShowroomIds ?? []).includes(id); }

  save() {
    const d = this.draft(); if (!d?.title) return;
    const id = this.editId();
    const req = id ? this.admin.updateMission(id, d) : this.admin.createMission(d);
    req.subscribe(() => { this.draft.set(null); this.reload(); });
  }
  remove(m: Mission) {
    this.confirm.ask({ title: 'Eliminar misión', message: `¿Eliminar la misión "${m.title}"?`, danger: true, confirmText: 'Eliminar' })
      .then((ok) => { if (ok) this.admin.deleteMission(m.id).subscribe(() => this.reload()); });
  }
}
