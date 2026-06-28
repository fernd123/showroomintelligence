import { Injectable, computed, inject, signal } from '@angular/core';
import { AdminService } from '../admin/admin.service';

/** Estado de los módulos premium, reactivo. Permite gated UI (p. ej. CRM de visitas). */
@Injectable({ providedIn: 'root' })
export class ModuleStateService {
  private readonly admin = inject(AdminService);
  private readonly active = signal<Set<string>>(new Set());

  readonly crmActive = computed(() => this.active().has('VISIT_CRM'));
  readonly multipleSitesActive = computed(() => this.active().has('MULTIPLE_SITES'));
  readonly apiActive = computed(() => this.active().has('API_ACCESS'));
  readonly reportActive = computed(() => this.active().has('REPORT'));

  load(): void {
    this.admin.modules().subscribe((mods) => {
      this.active.set(new Set(mods.filter((m) => m.active).map((m) => m.module)));
    });
  }

  isActive(module: string): boolean {
    return this.active().has(module);
  }
}
