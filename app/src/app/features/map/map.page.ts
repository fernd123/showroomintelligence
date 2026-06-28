import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';

interface Pin { id: string; label: string; type: string; x: number; y: number; collectionId: string | null; floorLevel?: number; }
interface Floor { level: number; name: string; planUrl: string | null; }
interface FloorMap { floorPlanUrl: string | null; floors: Floor[]; pins: Pin[]; routeOrder: string[]; }

/** Mapa del recorrido: plano del showroom con pines y la ruta sugerida. */
@Component({
  selector: 'app-map',
  standalone: true,
  imports: [IonContent, IonIcon, IonSpinner],
  templateUrl: './map.page.html',
  styleUrl: './map.page.scss',
})
export class MapPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  readonly map = signal<FloorMap | null>(null);
  readonly loading = signal(true);
  readonly activeFloor = signal(0);

  readonly floors = computed(() => this.map()?.floors ?? []);
  /** Plano de fondo: el de la planta activa o el legacy. */
  readonly planUrl = computed(() => {
    const m = this.map(); if (!m) return null;
    const f = m.floors?.find((x) => x.level === this.activeFloor());
    return f?.planUrl ?? m.floorPlanUrl ?? null;
  });

  readonly routePins = computed(() => {
    const m = this.map(); if (!m) return [];
    return m.routeOrder.map((id) => m.pins.find((p) => p.id === id)).filter((p): p is Pin => !!p);
  });
  readonly routeLine = computed(() => this.routePins().map((p) => `${p.x},${p.y}`).join(' '));

  constructor() {
    addIcons({ arrowBack });
    const sid = this.state.session().showroomId;
    if (sid) {
      this.api.map(sid).subscribe({
        next: (m) => { this.map.set(m); if (m.floors?.length) this.activeFloor.set(m.floors[0].level); this.loading.set(false); },
        error: () => this.loading.set(false),
      });
    } else { this.loading.set(false); }
  }

  setFloor(level: number): void { this.activeFloor.set(level); }
  back(): void { this.router.navigate(['/home']); }
  iconFor(type: string): string { return type === 'ENTRANCE' ? 'login' : type === 'PIECE' ? 'grid_view' : 'place'; }
}
