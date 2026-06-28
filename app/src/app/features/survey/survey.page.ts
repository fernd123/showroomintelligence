import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward, checkmark } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { GamificationService } from '../../core/gamification.service';
import { ModulesService } from '../../core/modules.service';
import { SurveyQuestion } from '../../core/models';

/** Encuesta de personalidad: una pregunta por pantalla, opciones (visuales o texto),
 *  acumula respuestas, calcula el vector y lo asocia a la visita. */
@Component({
  selector: 'app-survey',
  standalone: true,
  imports: [IonContent, IonButton, IonIcon, IonSpinner],
  templateUrl: './survey.page.html',
  styleUrl: './survey.page.scss',
})
export class SurveyPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly gam = inject(GamificationService);
  private readonly mod = inject(ModulesService);
  private readonly router = inject(Router);

  readonly questions = signal<SurveyQuestion[]>([]);
  readonly index = signal(0);
  readonly answers = signal<Record<string, string>>({}); // questionId -> optionId
  readonly loading = signal(true);
  readonly submitting = signal(false);

  readonly current = computed(() => this.questions()[this.index()] ?? null);
  readonly total = computed(() => this.questions().length);
  readonly progress = computed(() => this.total() ? (this.index() + 1) / this.total() : 0);
  readonly selectedOption = computed(() => {
    const q = this.current();
    return q ? this.answers()[q.id] ?? null : null;
  });
  readonly isLast = computed(() => this.index() >= this.total() - 1);

  constructor() {
    addIcons({ arrowForward, checkmark });
    if (!this.mod.survey) {
      // Survey module inactive: navigate straight to home without loading questions.
      this.loading.set(false);
      setTimeout(() => this.router.navigate(['/home'], { replaceUrl: true }), 0);
      return;
    }
    this.api.surveyQuestions().subscribe({
      next: (qs) => {
        if (!qs?.length) { this.router.navigate(['/home'], { replaceUrl: true }); return; }
        this.questions.set(qs); this.loading.set(false);
      },
      error: () => this.router.navigate(['/home'], { replaceUrl: true }),
    });
  }

  pick(optionId: string): void {
    const q = this.current(); if (!q) return;
    this.answers.set({ ...this.answers(), [q.id]: optionId });
  }

  next(): void {
    if (!this.selectedOption()) return;
    if (this.isLast()) { this.finish(); return; }
    this.index.set(this.index() + 1);
  }

  private finish(): void {
    const optionIds = Object.values(this.answers());
    const { visitId, showroomId } = this.state.session();
    this.submitting.set(true);

    const navigate = () => { this.submitting.set(false); this.router.navigate(['/survey-result']); };

    // Sin visita/sede: solo submit y listo.
    if (!visitId || !showroomId) {
      this.api.submitSurvey(optionIds).subscribe({
        next: (r) => { this.state.patch({ vector: r?.vector ?? {} }); navigate(); },
        error: () => navigate(),
      });
      return;
    }

    // Paso 1: obtener estado actual de misiones y guardar baseline.
    this.api.missions(visitId, showroomId).subscribe({
      next: (gam) => {
        this.gam.seedBaseline(gam);
        const pending: any[] = (gam?.missions ?? [])
          .filter((m: any) => m.goalType === 'COMPLETE_SURVEY' && !m.completed);

        // Paso 2: submit encuesta.
        this.api.submitSurvey(optionIds).subscribe({
          next: (r) => {
            this.state.patch({ vector: r?.vector ?? {} });

            if (!pending.length) {
              // No hay misión COMPLETE_SURVEY activa; refresh de cortesía y navegar.
              this.gam.refresh(visitId, showroomId);
              navigate();
              return;
            }

            // Paso 3: marcar misiones COMPLETE_SURVEY en el backend.
            let completed = 0;
            for (const m of pending) {
              this.api.completeMission(visitId, m.id).subscribe({
                next: () => {
                  completed++;
                  if (completed === pending.length) {
                    // Paso 4: refresh → detecta el delta y dispara confeti/toast.
                    this.gam.refresh(visitId, showroomId);
                    navigate();
                  }
                },
                error: () => {
                  completed++;
                  if (completed === pending.length) {
                    this.gam.refresh(visitId, showroomId);
                    navigate();
                  }
                },
              });
            }
          },
          error: () => navigate(),
        });
      },
      error: () => {
        // Si falla la carga de misiones, al menos submitimos la encuesta.
        this.api.submitSurvey(optionIds).subscribe({
          next: (r) => { this.state.patch({ vector: r?.vector ?? {} }); navigate(); },
          error: () => navigate(),
        });
      },
    });
  }
}
