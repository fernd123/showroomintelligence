import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { sparklesOutline, heart, bookmark, eyeOutline, arrowForward } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { Collection, Visit } from '../../core/models';
import { TabBar } from '../../shared/tab-bar/tab-bar';

interface MemItem { collectionId: string; name: string; score: number; thumb: string | null; }

/** Memoria: lo que el visitante ha marcado/escaneado durante la visita + acceso al cierre. */
@Component({
  selector: 'app-memory',
  standalone: true,
  imports: [IonContent, IonIcon, IonSpinner, TabBar],
  templateUrl: './memory.page.html',
  styleUrl: './memory.page.scss',
})
export class MemoryPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  readonly items = signal<MemItem[]>([]);
  readonly visit = signal<Visit | null>(null);
  readonly loading = signal(true);

  readonly leadScore = computed(() => this.visit()?.leadScore ?? 0);
  readonly count = computed(() => this.items().length);

  constructor() {
    addIcons({ sparklesOutline, heart, bookmark, eyeOutline, arrowForward });
    const visitId = this.state.session().visitId;
    const sid = this.state.session().showroomId;
    if (visitId && sid) {
      this.api.getVisit(visitId).subscribe({
        next: (v) => {
          this.visit.set(v);
          const scores = v.interestScoreByCollection ?? {};
          const ids = Object.keys(scores);
          if (!ids.length) { this.loading.set(false); return; }
          this.api.collections(sid).subscribe({
            next: (cs) => {
              const byId = new Map(cs.map((c) => [c.id, c]));
              this.items.set(ids
                .map((id) => ({ collectionId: id, name: byId.get(id)?.name ?? 'Colección', score: scores[id], thumb: this.thumb(byId.get(id)) }))
                .sort((a, b) => b.score - a.score));
              this.loading.set(false);
            },
            error: () => this.loading.set(false),
          });
        },
        error: () => this.loading.set(false),
      });
    } else { this.loading.set(false); }
  }

  private thumb(c: Collection | undefined): string | null {
    return c?.attachments?.find((a) => a.type === 'image')?.url ?? null;
  }

  open(id: string): void { this.router.navigate(['/collection', id]); }
  finish(): void { this.router.navigate(['/report']); }
}
