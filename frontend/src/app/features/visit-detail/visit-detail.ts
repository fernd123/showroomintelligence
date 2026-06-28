import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { VisitService } from '../../core/visit/visit.service';
import { Visit } from '../../core/models/visit.models';

/** Ficha base de la visita: vector de personalidad, señales e interacciones. */
@Component({
  selector: 'app-visit-detail',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './visit-detail.html',
  styleUrl: './visit-detail.scss',
})
export class VisitDetail {
  /** Id de la visita, inyectado desde la ruta (withComponentInputBinding). */
  readonly id = input.required<string>();

  private readonly visits = inject(VisitService);
  readonly visit = signal<Visit | null>(null);

  /** Vector inicial como lista ordenada para pintar barras. */
  readonly vector = computed(() => {
    const v = this.visit();
    if (!v) return [];
    const total = Object.values(v.initialVector).reduce((a, b) => a + b, 0) || 1;
    return Object.entries(v.initialVector)
      .map(([style, weight]) => ({ style, weight, pct: Math.round((100 * weight) / total) }))
      .sort((a, b) => b.weight - a.weight);
  });

  constructor() {
    // input() es signal: recarga cuando cambia el id de la ruta.
    effect(() => {
      const id = this.id();
      if (id) {
        this.visits.getVisit(id).subscribe((v) => this.visit.set(v));
      }
    });
  }

  iconFor(type: string): string {
    return { LOVE: 'favorite', LIKE: 'thumb_up', SAVE: 'bookmark', PHOTO: 'photo_camera', SHARE: 'ios_share', VIEW: 'visibility' }[type] ?? 'circle';
  }

  labelFor(type: string): string {
    return { LOVE: 'Me encanta', LIKE: 'Me gusta', SAVE: 'Guardado', PHOTO: 'Foto', SHARE: 'Compartido', VIEW: 'Ficha vista' }[type] ?? type;
  }
}
