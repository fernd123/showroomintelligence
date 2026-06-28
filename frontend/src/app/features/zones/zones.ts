import { Component, computed, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { CatalogService } from '../../core/catalog/catalog.service';
import { ConfirmService } from '../../shared/confirm/confirm.service';
import { Floor, Pin, ShowroomMap } from '../../core/models/catalog.models';

type Tool = 'select' | 'ENTRANCE' | 'ZONE' | 'PIECE' | 'route';

/** Editor del mapa de la sede: plano por planta, pines (clic) y ruta sugerida. */
@Component({
  selector: 'app-zones',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './zones.html',
  styleUrl: './zones.scss',
})
export class Zones {
  private readonly showrooms = inject(ShowroomService);
  private readonly catalog = inject(CatalogService);
  private readonly confirm = inject(ConfirmService);

  readonly map = signal<ShowroomMap | null>(null);
  readonly tool = signal<Tool>('select');
  readonly currentFloor = signal(0);
  readonly newPinLabel = signal('');
  readonly selectedZone = signal<Pin | null>(null);
  readonly zoneCollections = signal<string[]>([]);
  readonly allCollections = signal<{ id: string; name: string }[]>([]);

  /** Pines de la planta activa. */
  readonly floorPins = computed(() => (this.map()?.pins ?? []).filter((p) => p.floor === this.currentFloor()));
  readonly floors = computed<Floor[]>(() => {
    const f = this.map()?.floors ?? [];
    return f.length ? f : [{ level: 0, name: 'Planta baja', planUrl: null }];
  });
  readonly activePlan = computed(() => this.floors().find((f) => f.level === this.currentFloor())?.planUrl ?? null);

  constructor() {
    effect(() => {
      const id = this.showrooms.selectedId();
      if (id) {
        this.catalog.map(id).subscribe((m) => this.map.set(this.normalize(m)));
        this.catalog.collections(id).subscribe((cs: any) => this.allCollections.set(cs.map((c: any) => ({ id: c.id, name: c.name }))));
        this.selectedZone.set(null);
      }
    });
  }

  /** Selecciona una zona para gestionar sus colecciones. */
  selectZone(p: Pin): void {
    if (p.type !== 'ZONE') return;
    this.selectedZone.set(p);
    const id = this.sid(); if (!id) return;
    this.catalog.zoneCollections(id, p.id).subscribe((ids) => this.zoneCollections.set(ids));
  }
  closeZone(): void { this.selectedZone.set(null); }
  inZone(cid: string): boolean { return this.zoneCollections().includes(cid); }
  toggleZoneCollection(cid: string): void {
    const id = this.sid(); const z = this.selectedZone(); if (!id || !z) return;
    const next = this.inZone(cid) ? this.zoneCollections().filter((x) => x !== cid) : [...this.zoneCollections(), cid];
    this.zoneCollections.set(next);
    this.catalog.setZoneCollections(id, z.id, next).subscribe();
  }
  assignAll(): void {
    const id = this.sid(); const z = this.selectedZone(); if (!id || !z) return;
    const all = this.allCollections().map((c) => c.id);
    this.zoneCollections.set(all);
    this.catalog.setZoneCollections(id, z.id, all).subscribe();
  }
  clearZone(): void {
    const id = this.sid(); const z = this.selectedZone(); if (!id || !z) return;
    this.zoneCollections.set([]);
    this.catalog.setZoneCollections(id, z.id, []).subscribe();
  }

  private normalize(m: ShowroomMap): ShowroomMap {
    if (!m.floors?.length) m = { ...m, floors: [{ level: 0, name: 'Planta baja', planUrl: m.floorPlanUrl }] };
    return m;
  }

  private sid(): string | null { return this.showrooms.selectedId(); }

  setTool(t: Tool) { this.tool.set(t); }

  // --- Plantas ---
  addFloor() {
    const m = this.map(); const id = this.sid(); if (!m || !id) return;
    const next = Math.max(...this.floors().map((f) => f.level)) + 1;
    const floors = [...this.floors(), { level: next, name: `Planta ${next}`, planUrl: null }];
    this.catalog.setFloors(id, floors).subscribe((r) => { this.map.set(this.normalize(r)); this.currentFloor.set(next); });
  }
  renameFloor(level: number, name: string) {
    const id = this.sid(); if (!id) return;
    const floors = this.floors().map((f) => (f.level === level ? { ...f, name } : f));
    this.catalog.setFloors(id, floors).subscribe((r) => this.map.set(this.normalize(r)));
  }
  removeFloor(level: number, ev: Event) {
    ev.stopPropagation();
    const id = this.sid(); if (!id) return;
    if (this.floors().length <= 1) {
      this.confirm.ask({ title: 'No se puede', message: 'Debe quedar al menos una planta.', confirmText: 'Entendido' });
      return;
    }
    const f = this.floors().find((x) => x.level === level);
    this.confirm.ask({
      title: 'Eliminar planta',
      message: `¿Eliminar "${f?.name}" y sus pines? Esta acción no se puede deshacer.`,
      danger: true, confirmText: 'Eliminar planta',
    }).then((ok) => {
      if (!ok) return;
      const floors = this.floors().filter((x) => x.level !== level);
      this.catalog.setFloors(id, floors).subscribe((r) => {
        this.map.set(this.normalize(r));
        if (this.currentFloor() === level) this.currentFloor.set(this.floors()[0].level);
      });
    });
  }
  uploadPlan(ev: Event) {
    const file = (ev.target as HTMLInputElement).files?.[0]; const id = this.sid(); if (!file || !id) return;
    const reader = new FileReader();
    reader.onload = () => {
      const floors = this.floors().map((f) => (f.level === this.currentFloor() ? { ...f, planUrl: reader.result as string } : f));
      this.catalog.setFloors(id, floors).subscribe((r) => this.map.set(this.normalize(r)));
    };
    reader.readAsDataURL(file);
  }

  // --- Pines ---
  onCanvasClick(ev: MouseEvent) {
    const t = this.tool(); const id = this.sid();
    if (id == null || t === 'select' || t === 'route') return;
    const rect = (ev.currentTarget as HTMLElement).getBoundingClientRect();
    const x = ((ev.clientX - rect.left) / rect.width) * 100;
    const y = ((ev.clientY - rect.top) / rect.height) * 100;
    const label = t === 'PIECE' ? (this.newPinLabel() || 'Pieza') : (this.newPinLabel() || (t === 'ENTRANCE' ? 'Entrada' : 'Zona'));
    this.catalog.addPin(id, { label, type: t, floor: this.currentFloor(), x, y, collectionId: null })
      .subscribe(() => { this.newPinLabel.set(''); this.reload(); });
  }
  removePin(p: Pin, ev: Event) {
    ev.stopPropagation(); const id = this.sid(); if (!id) return;
    this.confirm.ask({ title: 'Eliminar pin', message: `¿Eliminar "${p.label || p.type}"?`, danger: true, confirmText: 'Eliminar' })
      .then((ok) => { if (ok) this.catalog.removePin(id, p.id).subscribe((r) => this.map.set(this.normalize(r))); });
  }

  // --- Ruta ---
  toggleRoute(p: Pin) {
    if (this.tool() !== 'route') return;
    const m = this.map(); const id = this.sid(); if (!m || !id) return;
    const order = m.routeOrder.includes(p.id) ? m.routeOrder.filter((x) => x !== p.id) : [...m.routeOrder, p.id];
    this.catalog.setRoute(id, order).subscribe((r) => this.map.set(this.normalize(r)));
  }
  routeIndex(p: Pin): number { return (this.map()?.routeOrder ?? []).indexOf(p.id); }
  routePins(): Pin[] {
    const m = this.map(); if (!m) return [];
    return m.routeOrder.map((pid) => m.pins.find((p) => p.id === pid)).filter((p): p is Pin => !!p);
  }
  /** Puntos de la polilínea de ruta (solo pines de la planta activa). */
  routePoints(): string {
    return this.routePins().filter((p) => p.floor === this.currentFloor()).map((p) => `${p.x},${p.y}`).join(' ');
  }

  private reload() { const id = this.sid(); if (id) this.catalog.map(id).subscribe((m) => this.map.set(this.normalize(m))); }
  pinClass(type: string): string { return 'pin pin--' + type.toLowerCase(); }
}
