import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CatalogService } from '../../core/catalog/catalog.service';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { Collection } from '../../core/models/catalog.models';
import { TagSelect } from '../../shared/tag-select/tag-select';
import { QrService } from '../../core/catalog/qr.service';

const EMPTY = (): Partial<Collection> => ({
  name: '', description: '', brand: '', externalUrl: '', reference: '',
  finishes: [], formats: [], attachments: [], availableInAll: true, availableShowroomIds: [], active: true,
});

/** Ficha de colección (D1): crear / editar / ver en una sola página. */
@Component({
  selector: 'app-collection-detail',
  standalone: true,
  imports: [FormsModule, RouterLink, TagSelect],
  templateUrl: './collection-detail.html',
  styleUrls: ['../../shared/form.scss', './collection-detail.scss'],
})
export class CollectionDetail {
  readonly id = input<string>();
  private readonly catalog = inject(CatalogService);
  private readonly showrooms = inject(ShowroomService);
  private readonly router = inject(Router);
  private readonly qr = inject(QrService);

  readonly allShowrooms = this.showrooms.all;
  readonly data = signal<Partial<Collection>>(EMPTY());
  readonly currentId = signal<string | null>(null);
  readonly related = signal<Collection[]>([]);
  readonly qrPng = signal<string | null>(null);
  readonly imgUrl = signal('');
  readonly fileUrl = signal('');
  readonly fileLabel = signal('');
  readonly saved = signal(false);
  readonly error = signal<string | null>(null);

  readonly images = computed(() => (this.data().attachments ?? []).filter((a) => a.type === 'image'));
  readonly files = computed(() => (this.data().attachments ?? []).filter((a) => a.type !== 'image'));

  readonly isNew = computed(() => !this.currentId());
  readonly canSave = computed(() => !!this.data().name?.trim() && !!this.data().reference?.trim());

  onImageFile(ev: Event): void {
    const f = (ev.target as HTMLInputElement).files?.[0]; if (!f) return;
    const r = new FileReader();
    r.onload = () => this.patch('attachments', [...(this.data().attachments ?? []), { url: String(r.result), label: f.name, type: 'image' }]);
    r.readAsDataURL(f);
  }
  onAttachFile(ev: Event): void {
    const f = (ev.target as HTMLInputElement).files?.[0]; if (!f) return;
    const r = new FileReader();
    r.onload = () => this.patch('attachments', [...(this.data().attachments ?? []), { url: String(r.result), label: f.name, type: 'pdf' }]);
    r.readAsDataURL(f);
  }

  constructor() {
    this.showrooms.load().subscribe({ error: () => {} });
    effect(() => {
      const id = this.id();
      if (id && id !== 'new') {
        this.currentId.set(id);
        this.catalog.getCollection(id).subscribe((c) => this.data.set({ ...c }));
        this.catalog.collections().subscribe((all) => this.related.set(all.filter((c) => c.id !== id).slice(0, 3)));
      }
    });
  }

  patch<K extends keyof Collection>(k: K, v: Collection[K]) { this.data.set({ ...this.data(), [k]: v }); }

  addImage(): void {
    const url = this.imgUrl().trim(); if (!url) return;
    this.patch('attachments', [...(this.data().attachments ?? []), { url, label: 'Imagen', type: 'image' }]);
    this.imgUrl.set('');
  }
  addFile(): void {
    const url = this.fileUrl().trim(); if (!url) return;
    this.patch('attachments', [...(this.data().attachments ?? []), { url, label: this.fileLabel() || 'Documento', type: 'pdf' }]);
    this.fileUrl.set(''); this.fileLabel.set('');
  }
  removeAttachment(url: string): void {
    this.patch('attachments', (this.data().attachments ?? []).filter((a) => a.url !== url));
  }

  loadQr(): void {
    const id = this.currentId(); const sid = this.showrooms.selectedId();
    if (!id || !sid) { this.error.set('Selecciona un showroom para generar el QR.'); return; }
    this.qr.forCollection(sid, id).subscribe((r) => this.qrPng.set(r.pngBase64));
  }
  printQr(): void {
    const png = this.qrPng(); if (png) this.qr.print(png, this.data().name ?? 'Colección');
  }
  toggleShowroom(id: string) {
    const set = new Set(this.data().availableShowroomIds ?? []);
    set.has(id) ? set.delete(id) : set.add(id);
    this.patch('availableShowroomIds', [...set]);
  }
  isOn(id: string): boolean { return (this.data().availableShowroomIds ?? []).includes(id); }

  save(goBack = false) {
    const d = this.data();
    if (!this.canSave()) { this.error.set('El nombre es obligatorio.'); return; }
    this.error.set(null);
    const id = this.currentId();
    const req = id ? this.catalog.updateCollection(id, d) : this.catalog.createCollection(d);
    req.subscribe({
      next: (c) => { this.currentId.set(c.id); this.saved.set(true); setTimeout(() => this.saved.set(false), 1600); if (goBack) this.router.navigate(['/collections']); },
      error: () => this.error.set('No se pudo guardar.'),
    });
  }
}
