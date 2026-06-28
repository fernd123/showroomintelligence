import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService, PageConfig, ReportTemplate } from '../../core/admin/admin.service';
import { ShowroomService } from '../../core/showroom/showroom.service';

const ACCENT_PRESETS = [
  { label: 'Cobalto',   hex: '#3B6CFF' },
  { label: 'Esmeralda', hex: '#10B981' },
  { label: 'Champán',   hex: '#C9A84C' },
];

const BG_PRESETS = [
  { label: 'Arena',    hex: '#F5EFE6' },
  { label: 'Blanco',   hex: '#FFFFFF' },
  { label: 'Marfil',   hex: '#F8F5F0' },
  { label: 'Humo',     hex: '#EEF0F2' },
];

const FONT_OPTIONS = [
  { label: 'Lato',      value: 'Lato, Helvetica, Arial, sans-serif',         sample: 'Lato' },
  { label: 'Manrope',   value: 'Manrope, Helvetica, Arial, sans-serif',      sample: 'Manrope' },
  { label: 'Helvetica', value: 'Helvetica, Arial, sans-serif',               sample: 'Helvetica' },
  { label: 'Georgia',   value: "Georgia, 'Times New Roman', serif",           sample: 'Georgia' },
];

const PAGE_ICONS: Record<string, string> = {
  COVER: 'home', HEATMAP: 'local_fire_department', PERSONALITY: 'interests',
  FAVORITES: 'favorite', COLLECTION_DETAIL: 'description', WORKSPACE: 'chair',
  NEWS: 'new_releases', CLOSING: 'redeem',
};

const PAGE_LABELS: Record<string, string> = {
  COVER: 'Portada', HEATMAP: 'Mapa del showroom', PERSONALITY: 'Perfil de estilo',
  FAVORITES: 'Colecciones favoritas', COLLECTION_DETAIL: 'Ficha técnica',
  WORKSPACE: 'Tu espacio', NEWS: 'Novedades', CLOSING: 'Cierre · Gracias',
};

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './reports.html',
  styleUrls: ['../_shared.scss', './reports.scss'],
})
export class Reports {
  private readonly admin = inject(AdminService);
  readonly showrooms = inject(ShowroomService);

  readonly presets     = ACCENT_PRESETS;
  readonly bgPresets   = BG_PRESETS;
  readonly fontOptions = FONT_OPTIONS;
  readonly pageIcons   = PAGE_ICONS;
  readonly pageLabels  = PAGE_LABELS;

  readonly tmpl         = signal<ReportTemplate | null>(null);
  readonly saving       = signal(false);
  readonly saved        = signal(false);
  readonly expandedPage = signal<string | null>(null);
  readonly selectedPage = signal<string | null>(null);

  readonly showroomId = computed(() => this.showrooms.selected()?.id ?? null);

  constructor() {
    this.showrooms.load().subscribe(() => {
      const sid = this.showroomId();
      if (sid) this.load(sid);
    });
  }

  private load(showroomId: string) {
    this.admin.getReportTemplate(showroomId).subscribe((t) => this.tmpl.set(t));
  }

  // Accent color
  setAccent(hex: string) { this.patch({ accentColor: hex }); }
  isAccent(hex: string)  { return this.tmpl()?.accentColor === hex; }

  // Background color
  setBg(hex: string) { this.patch({ bgColor: hex }); }
  isBg(hex: string)  { return this.tmpl()?.bgColor === hex; }

  // Font
  setFont(value: string) { this.patch({ fontFamily: value }); }
  isFont(value: string)  { return this.tmpl()?.fontFamily === value; }

  // Page selection for focused preview
  selectPage(type: string) {
    this.selectedPage.update(v => v === type ? null : type);
  }
  selectedPageConfig() {
    const t = this.tmpl();
    const s = this.selectedPage();
    if (!t || !s) return null;
    return t.pages.find(p => p.type === s) ?? null;
  }

  // Page helpers
  togglePage(p: PageConfig) {
    if (p.fixed) return;
    this.patchPages(this.tmpl()!.pages.map((pg) =>
      pg.type === p.type ? { ...pg, included: !pg.included } : pg));
  }

  updatePageField(type: string, field: keyof PageConfig, value: string) {
    this.patchPages(this.tmpl()!.pages.map((pg) =>
      pg.type === type ? { ...pg, [field]: value } : pg));
  }

  moveUp(i: number) {
    if (i === 0) return;
    const pages = [...this.tmpl()!.pages];
    [pages[i - 1], pages[i]] = [pages[i], pages[i - 1]];
    this.patchPages(pages);
  }

  moveDown(i: number) {
    const pages = this.tmpl()!.pages;
    if (i === pages.length - 1) return;
    const arr = [...pages];
    [arr[i], arr[i + 1]] = [arr[i + 1], arr[i]];
    this.patchPages(arr);
  }

  toggleExpand(type: string) {
    this.expandedPage.update((v) => (v === type ? null : type));
  }

  // Patch helpers
  patch(partial: Partial<ReportTemplate>) {
    this.tmpl.update((t) => t ? { ...t, ...partial } : t);
  }

  private patchPages(pages: PageConfig[]) {
    this.tmpl.update((t) => t ? { ...t, pages } : t);
  }

  // Save
  save() {
    const t = this.tmpl();
    const sid = this.showroomId();
    if (!t || !sid) return;
    this.saving.set(true);
    this.admin.saveReportTemplate(sid, t).subscribe({
      next: (saved) => { this.tmpl.set(saved); this.saving.set(false); this.saved.set(true); setTimeout(() => this.saved.set(false), 2000); },
      error: () => this.saving.set(false),
    });
  }

  // Preview: saves first, then opens a sample PDF in a new tab
  preview() {
    const sid = this.showroomId();
    if (!sid) return;
    const t = this.tmpl();
    if (!t) return;
    const pdfUrl = this.admin.previewReportPdfUrl(sid);
    this.admin.saveReportTemplate(sid, t).subscribe({
      next:  () => window.open(pdfUrl, '_blank'),
      error: () => window.open(pdfUrl, '_blank'),
    });
  }
}
