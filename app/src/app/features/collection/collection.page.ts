import { Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { IonContent, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack, bookmark, bookmarkOutline, thumbsUp, heart, heartOutline, shareSocial, sparklesOutline, arrowForward } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { ToastService } from '../../core/toast.service';
import { GamificationService } from '../../core/gamification.service';
import { Collection } from '../../core/models';

/** Ficha de colección: galería, acabados/formatos, adjuntos y favoritos (registra interacciones). */
@Component({
  selector: 'app-collection',
  standalone: true,
  imports: [IonContent, IonIcon, IonSpinner],
  templateUrl: './collection.page.html',
  styleUrl: './collection.page.scss',
})
export class CollectionPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly gam = inject(GamificationService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly collection = signal<Collection | null>(null);
  readonly loading = signal(true);
  readonly loved = signal(false);
  readonly saved = signal(false);
  readonly liked = signal(false);
  readonly related = signal<Collection[]>([]);

  readonly images = computed(() => this.collection()?.attachments?.filter((a) => a.type === 'image') ?? []);
  readonly files = computed(() => this.collection()?.attachments?.filter((a) => a.type !== 'image') ?? []);
  readonly recoToast = signal<{ collectionId: string; name: string; matchPct: number } | null>(null);

  constructor() {
    addIcons({ arrowBack, bookmark, bookmarkOutline, thumbsUp, heart, heartOutline, shareSocial, sparklesOutline, arrowForward });
    const id = this.route.snapshot.paramMap.get('id')!;
    const visitId = this.state.session().visitId;
    this.load(id);
    // VIEW cuenta como interacción al abrir la ficha.
    this.interact(id, 'VIEW');
    // Restaura el estado de interacciones previas para esta colección.
    if (visitId) {
      this.api.getVisit(visitId).subscribe({
        next: (v) => {
          const acts = (v.interactions ?? []).filter((i) => i.collectionId === id);
          if (acts.some((i) => i.type === 'LOVE')) this.loved.set(true);
          if (acts.some((i) => i.type === 'SAVE')) this.saved.set(true);
          if (acts.some((i) => i.type === 'LIKE')) this.liked.set(true);
        },
        error: () => {},
      });
    }
  }

  private load(id: string): void {
    this.loading.set(true);
    this.api.collection(id).subscribe({
      next: (c) => {
        this.collection.set(c); this.loading.set(false);
        const sid = this.state.session().showroomId;
        if (sid && c.relatedCollectionIds?.length) {
          this.api.collections(sid).subscribe((all) =>
            this.related.set(all.filter((x) => c.relatedCollectionIds.includes(x.id)).slice(0, 4)));
        }
      },
      error: () => this.loading.set(false),
    });
  }

  private interact(collectionId: string, type: string): void {
    const visitId = this.state.session().visitId;
    const showroomId = this.state.session().showroomId;
    if (visitId) this.api.interact(visitId, collectionId, type).subscribe({
      next: () => { if (showroomId) this.gam.refresh(visitId, showroomId); },
      error: () => {},
    });
  }

  /** Tras un like/guardar, recomienda otra pieza afín (excluye la actual). */
  private suggestNext(): void {
    const visitId = this.state.session().visitId;
    const cur = this.collection()?.id;
    if (!visitId) return;
    this.api.recommendations(visitId, 3).subscribe({
      next: (r) => {
        const next = (r ?? []).find((x) => x.collectionId !== cur);
        if (next) {
          this.recoToast.set(next);
          setTimeout(() => this.recoToast.set(null), 6000);
        }
      },
      error: () => {},
    });
  }

  openSheet(): void { const url = this.collection()?.externalUrl; if (url) window.open(url, '_blank', 'noopener'); }

  love(): void { const c = this.collection(); if (!c) return; this.loved.set(!this.loved()); if (this.loved()) { this.interact(c.id, 'LOVE'); this.suggestNext(); } }
  save(): void { const c = this.collection(); if (!c) return; this.saved.set(!this.saved()); if (this.saved()) { this.interact(c.id, 'SAVE'); this.suggestNext(); } }
  like(): void { const c = this.collection(); if (!c) return; this.liked.set(!this.liked()); if (this.liked()) { this.interact(c.id, 'LIKE'); this.suggestNext(); } }
  share(): void { const c = this.collection(); if (!c) return; this.interact(c.id, 'SHARE'); }

  openReco(): void { const r = this.recoToast(); if (r) { this.recoToast.set(null); this.open(r.collectionId); } }

  back(): void { this.router.navigate(['/home']); }
  open(id: string): void { this.router.navigate(['/collection', id]).then(() => location.reload()); }
  thumb(c: Collection): string | null { return c.attachments?.find((a) => a.type === 'image')?.url ?? null; }
}
