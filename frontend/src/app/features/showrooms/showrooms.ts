import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { ConfirmService } from '../../shared/confirm/confirm.service';
import { Showroom } from '../../core/models/showroom.models';
import { Modal } from '../../shared/modal/modal';
import { ModuleStateService } from '../../core/module/module-state.service';

const EMPTY = (): Partial<Showroom> => ({ name: '', code: '', address: '', city: '', responsible: '' });

/** Gestión de sedes (showrooms): alta, edición y desactivación. */
@Component({
  selector: 'app-showrooms',
  standalone: true,
  imports: [FormsModule, Modal],
  templateUrl: './showrooms.html',
  styleUrls: ['../_shared.scss', '../../shared/form.scss', './showrooms.scss'],
})
export class Showrooms {
  private readonly svc = inject(ShowroomService);
  private readonly confirm = inject(ConfirmService);
  readonly moduleState = inject(ModuleStateService);
  readonly rows = signal<Showroom[]>([]);
  readonly draft = signal<Partial<Showroom> | null>(null);
  readonly editId = signal<string | null>(null);

  constructor() { this.reload(); }
  reload() { this.svc.load().subscribe((r) => this.rows.set(r)); }

  add() { this.editId.set(null); this.draft.set(EMPTY()); }
  edit(s: Showroom) { this.editId.set(s.id); this.draft.set({ ...s }); }
  patch<K extends keyof Showroom>(k: K, v: Showroom[K]) { const d = this.draft(); if (d) this.draft.set({ ...d, [k]: v }); }

  save() {
    const d = this.draft(); if (!d?.name) return;
    const id = this.editId();
    const req = id ? this.svc.update(id, d) : this.svc.create(d);
    req.subscribe(() => { this.draft.set(null); this.reload(); });
  }
  remove(s: Showroom) {
    this.confirm.ask({ title: 'Desactivar sede', message: `¿Desactivar la sede "${s.name}"?`, danger: true, confirmText: 'Desactivar' })
      .then((ok) => { if (ok) this.svc.deactivate(s.id).subscribe(() => this.reload()); });
  }
}
