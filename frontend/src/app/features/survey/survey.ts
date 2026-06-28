import { Component, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CatalogService } from '../../core/catalog/catalog.service';
import { SurveyQuestion } from '../../core/models/catalog.models';
import { Modal } from '../../shared/modal/modal';
import { ConfirmService } from '../../shared/confirm/confirm.service';
import { PersonalitySelect } from '../../shared/personality-select/personality-select';

interface OptDraft { label: string; personality: string; imageUrl: string | null; }

/** Encuesta: alta/edición/borrado de preguntas, reordenar (drag&drop) e imágenes como respuestas. */
@Component({
  selector: 'app-survey',
  standalone: true,
  imports: [FormsModule, Modal, PersonalitySelect],
  templateUrl: './survey.html',
  styleUrls: ['../../shared/form.scss', './survey.scss'],
})
export class Survey {
  private readonly catalog = inject(CatalogService);
  private readonly confirm = inject(ConfirmService);
  readonly questions = signal<SurveyQuestion[]>([]);
  readonly open = signal(false);
  readonly editId = signal<string | null>(null);
  readonly text = signal('');
  readonly type = signal('VISUAL');
  readonly opts = signal<OptDraft[]>([]);
  readonly dragIndex = signal<number | null>(null);

  constructor() { this.reload(); }
  reload() {
    this.catalog.surveyQuestions().subscribe((q) =>
      this.questions.set([...q].sort((a, b) => (a.order ?? 0) - (b.order ?? 0))));
  }

  weights(o: { styleWeights: Record<string, number> }): string {
    return Object.keys(o.styleWeights)[0] ?? '—';
  }
  /** La personalidad asociada a una opción (primera clave del mapa de pesos). */
  private personalityOf(w: Record<string, number>): string {
    return Object.keys(w)[0] ?? '';
  }

  add() {
    this.editId.set(null); this.open.set(true);
    this.text.set(''); this.type.set('VISUAL');
    this.opts.set([{ label: '', personality: '', imageUrl: null }, { label: '', personality: '', imageUrl: null }]);
  }
  edit(q: SurveyQuestion) {
    this.editId.set(q.id); this.open.set(true);
    this.text.set(q.text); this.type.set(q.type);
    this.opts.set(q.options.map((o) => ({ label: o.label, personality: this.personalityOf(o.styleWeights), imageUrl: (o as any).imageUrl ?? null })));
  }
  addOpt() { this.opts.set([...this.opts(), { label: '', personality: '', imageUrl: null }]); }
  removeOpt(i: number) { this.opts.set(this.opts().filter((_, idx) => idx !== i)); }
  patchOpt(i: number, k: keyof OptDraft, v: string | null) { const a = [...this.opts()]; a[i] = { ...a[i], [k]: v }; this.opts.set(a); }

  /** Carga una imagen de respuesta como data-URI. */
  pickImage(i: number, ev: Event) {
    const file = (ev.target as HTMLInputElement).files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => this.patchOpt(i, 'imageUrl', String(reader.result));
    reader.readAsDataURL(file);
  }

  private parseWeights(personality: string): Record<string, number> {
    const p = (personality ?? '').trim();
    return p ? { [p]: 1 } : {};
  }

  save() {
    if (!this.text()) return;
    const id = this.editId();
    const body = {
      text: this.text(), type: this.type(), order: id ? undefined : this.questions().length,
      options: this.opts().filter((o) => o.label || o.imageUrl)
        .map((o) => ({ label: o.label, imageUrl: o.imageUrl, styleWeights: this.parseWeights(o.personality) })),
    };
    const req = id ? this.catalog.updateSurveyQuestion(id, body) : this.catalog.createSurveyQuestion(body);
    req.subscribe(() => { this.open.set(false); this.reload(); });
  }

  remove(q: SurveyQuestion) {
    this.confirm.ask({ title: 'Eliminar pregunta', message: '¿Eliminar esta pregunta?', danger: true, confirmText: 'Eliminar' })
      .then((ok) => { if (ok) this.catalog.deleteSurveyQuestion(q.id).subscribe(() => this.reload()); });
  }

  // --- Reordenar con drag & drop ---
  onDragStart(i: number) { this.dragIndex.set(i); }
  onDrop(i: number) {
    const from = this.dragIndex(); this.dragIndex.set(null);
    if (from === null || from === i) return;
    const list = [...this.questions()];
    const [moved] = list.splice(from, 1);
    list.splice(i, 0, moved);
    this.questions.set(list);
    // Persiste el nuevo orden (solo las preguntas cuya posición cambió).
    list.forEach((q, idx) => {
      if ((q.order ?? 0) !== idx) {
        this.catalog.updateSurveyQuestion(q.id, { text: q.text, type: q.type, order: idx,
          options: q.options.map((o) => ({ label: o.label, imageUrl: (o as any).imageUrl ?? null, styleWeights: o.styleWeights })) }).subscribe();
      }
    });
  }
}
