import { Component, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CatalogService } from '../../core/catalog/catalog.service';
import { VisitorType } from '../../core/models/catalog.models';
import { Modal } from '../../shared/modal/modal';
import { ConfirmService } from '../../shared/confirm/confirm.service';
import { IconSelect } from '../../shared/icon-select/icon-select';

const EMPTY = (): Partial<VisitorType> => ({ name: '', icon: '', description: '', styleBias: '', order: 0 });

/** Tipos de visitante configurables con alta, edición y borrado. */
@Component({
  selector: 'app-visitor-types',
  standalone: true,
  imports: [FormsModule, Modal, IconSelect],
  templateUrl: './visitor-types.html',
  styleUrls: ['../_shared.scss', '../../shared/form.scss', './visitor-types.scss'],
})
export class VisitorTypes {
  private readonly catalog = inject(CatalogService);
  private readonly confirm = inject(ConfirmService);
  readonly rows = signal<VisitorType[]>([]);
  readonly draft = signal<Partial<VisitorType> | null>(null);
  readonly editId = signal<string | null>(null);

  constructor() { this.reload(); }
  reload() { this.catalog.visitorTypes().subscribe((r) => this.rows.set(r)); }

  add() { this.editId.set(null); this.draft.set(EMPTY()); }
  edit(t: VisitorType) { this.editId.set(t.id); this.draft.set({ ...t }); }

  patch<K extends keyof VisitorType>(k: K, v: VisitorType[K]) {
    const d = this.draft(); if (d) this.draft.set({ ...d, [k]: v });
  }

  save() {
    const d = this.draft(); if (!d?.name) return;
    const id = this.editId();
    const req = id ? this.catalog.updateVisitorType(id, d) : this.catalog.createVisitorType(d);
    req.subscribe(() => { this.draft.set(null); this.reload(); });
  }

  remove(t: VisitorType) {
    this.confirm.ask({ title: 'Eliminar tipo', message: `¿Eliminar el tipo "${t.name}"?`, danger: true, confirmText: 'Eliminar' })
      .then((ok) => { if (ok) this.catalog.deleteVisitorType(t.id).subscribe(() => this.reload()); });
  }
}
