import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CatalogService } from '../../core/catalog/catalog.service';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { Collection } from '../../core/models/catalog.models';
import { Modal } from '../../shared/modal/modal';
import { TagSelect } from '../../shared/tag-select/tag-select';
import { ConfirmService } from '../../shared/confirm/confirm.service';

const EMPTY = (): Partial<Collection> => ({
  name: '', description: '', brand: '', externalUrl: '',
  finishes: [], formats: [], availableInAll: true, availableShowroomIds: [],
});
const PAGE = 8;

/** Catálogo en tabla: búsqueda, filtros (material/sede), paginación, import Excel y CRUD. */
@Component({
  selector: 'app-collections',
  standalone: true,
  imports: [FormsModule, RouterLink, Modal, TagSelect],
  templateUrl: './collections.html',
  styleUrls: ['../../shared/form.scss', './collections.scss'],
})
export class Collections {
  private readonly showrooms = inject(ShowroomService);
  private readonly catalog = inject(CatalogService);
  private readonly confirm = inject(ConfirmService);

  readonly all = signal<Collection[]>([]);
  readonly allShowrooms = this.showrooms.all;

  // Filtros
  readonly search = signal('');
  readonly material = signal('');
  readonly page = signal(0);

  // Edición
  readonly draft = signal<Partial<Collection> | null>(null);
  readonly editId = signal<string | null>(null);

  /** Materiales (acabados) únicos para el filtro. */
  readonly materials = computed(() => {
    const set = new Set<string>();
    this.all().forEach((c) => c.finishes?.forEach((f) => set.add(f)));
    return [...set].sort();
  });

  readonly filtered = computed(() => {
    const q = this.search().toLowerCase().trim();
    const mat = this.material();
    return this.all().filter((c) => {
      const matchQ = !q || c.name.toLowerCase().includes(q) || (c.brand ?? '').toLowerCase().includes(q);
      const matchMat = !mat || (c.finishes ?? []).includes(mat);
      return matchQ && matchMat;
    });
  });

  readonly pageCount = computed(() => Math.max(1, Math.ceil(this.filtered().length / PAGE)));
  readonly paged = computed(() => this.filtered().slice(this.page() * PAGE, this.page() * PAGE + PAGE));

  constructor() {
    effect(() => { this.showrooms.selectedId(); this.reload(); });
    // Resetea la página al cambiar filtros.
    effect(() => { this.search(); this.material(); this.page.set(0); });
  }
  reload() { this.catalog.collections().subscribe((r) => this.all.set(r)); }

  availability(c: Collection): string {
    if (c.availableInAll) return 'Todas';
    const n = c.availableShowroomIds.length;
    return n === 1 ? '1 sede' : `${n} sedes`;
  }

  /** URL de la primera imagen adjunta (portada) para la miniatura de la tabla. */
  thumb(c: Collection): string | null {
    const img = (c.attachments ?? []).find(
      (a) => a.url && (a.type === 'image' || /^data:image\//.test(a.url) || /\.(png|jpe?g|webp|gif)$/i.test(a.url)));
    return img?.url ?? null;
  }

  /** Descarga una plantilla CSV con las cabeceras esperadas por el importador. */
  downloadTemplate() {
    const headers = ['nombre', 'referencia', 'marca', 'descripcion', 'url', 'acabados', 'formatos'];
    const example = ['Colección Petra', 'PET-001', 'Marvella', 'Piedra natural de gran formato',
      'https://marvella.com/petra', 'Pulido;Mate;Satinado', '120x120;60x120'];
    const csv = headers.join(',') + '\n'
      + example.map((v) => /[,;"]/.test(v) ? `"${v}"` : v).join(',') + '\n';
    // BOM para que Excel respete los acentos.
    const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = 'plantilla-colecciones.csv';
    a.click();
    URL.revokeObjectURL(a.href);
  }

  prev() { this.page.update((p) => Math.max(0, p - 1)); }
  next() { this.page.update((p) => Math.min(this.pageCount() - 1, p + 1)); }

  importExcel(ev: Event) {
    const input = ev.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      const text = String(reader.result ?? '');
      const rows = this.parseCsv(text);
      if (!rows.length) { alert('El archivo no tiene filas válidas.'); input.value = ''; return; }
      let done = 0;
      rows.forEach((r) => {
        this.catalog.createCollection({
          name: r['nombre'] || r['name'] || '',
          reference: r['referencia'] || r['reference'] || null,
          brand: r['marca'] || r['brand'] || null,
          description: r['descripcion'] || r['description'] || null,
          externalUrl: r['url'] || r['externalurl'] || null,
          finishes: (r['acabados'] || r['finishes'] || '').split(';').map((s) => s.trim()).filter(Boolean),
          formats: (r['formatos'] || r['formats'] || '').split(';').map((s) => s.trim()).filter(Boolean),
          availableInAll: true, availableShowroomIds: [], active: true,
        } as any).subscribe({ next: () => { if (++done === rows.length) { this.reload(); alert(`Importadas ${done} colecciones.`); } } });
      });
      input.value = '';
    };
    reader.readAsText(file);
  }

  /** Parser CSV sencillo (separador coma o punto y coma), primera fila = cabeceras. */
  private parseCsv(text: string): Record<string, string>[] {
    const lines = text.split(/\r?\n/).filter((l) => l.trim());
    if (lines.length < 2) return [];
    const sep = lines[0].includes(';') && !lines[0].includes(',') ? ';' : ',';
    const headers = lines[0].split(sep).map((h) => h.trim().toLowerCase().replace(/^"|"$/g, ''));
    return lines.slice(1).map((line) => {
      const cells = line.split(sep).map((c) => c.trim().replace(/^"|"$/g, ''));
      const row: Record<string, string> = {};
      headers.forEach((h, i) => (row[h] = cells[i] ?? ''));
      return row;
    });
  }

  add() { this.editId.set(null); this.draft.set(EMPTY()); }
  edit(c: Collection, ev: Event) {
    ev.preventDefault(); ev.stopPropagation();
    this.editId.set(c.id); this.draft.set({ ...c, finishes: [...(c.finishes ?? [])], formats: [...(c.formats ?? [])] });
  }
  patch<K extends keyof Collection>(k: K, v: Collection[K]) { const d = this.draft(); if (d) this.draft.set({ ...d, [k]: v }); }
  setFinishes(v: string[]) { const d = this.draft(); if (d) this.draft.set({ ...d, finishes: v }); }
  setFormats(v: string[]) { const d = this.draft(); if (d) this.draft.set({ ...d, formats: v }); }
  toggleShowroom(id: string) {
    const d = this.draft(); if (!d) return;
    const set = new Set(d.availableShowroomIds ?? []);
    set.has(id) ? set.delete(id) : set.add(id);
    this.draft.set({ ...d, availableShowroomIds: [...set] });
  }
  isOn(id: string): boolean { return (this.draft()?.availableShowroomIds ?? []).includes(id); }

  save() {
    const d = this.draft(); if (!d?.name) return;
    const id = this.editId();
    const req = id ? this.catalog.updateCollection(id, d) : this.catalog.createCollection(d);
    req.subscribe(() => { this.draft.set(null); this.reload(); });
  }
  remove(c: Collection, ev: Event) {
    ev.preventDefault(); ev.stopPropagation();
    this.confirm.ask({ title: 'Eliminar colección', message: `¿Eliminar "${c.name}"?`, danger: true, confirmText: 'Eliminar' })
      .then((ok) => { if (ok) this.catalog.deleteCollection(c.id).subscribe(() => this.reload()); });
  }
}
