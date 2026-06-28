import { Injectable, inject, signal } from '@angular/core';
import { ApiService } from './api.service';

/** Estado global de módulos activos. Se carga una vez en el splash y se consume en toda la app. */
@Injectable({ providedIn: 'root' })
export class ModulesService {
  private readonly api = inject(ApiService);

  private readonly active = signal<Set<string>>(new Set());
  readonly loaded = signal(false);

  load() {
    return this.api.activeModules();
  }

  apply(modules: { module: string; active: boolean }[]) {
    const active = new Set(modules.filter((m) => m.active).map((m) => m.module));
    this.active.set(active);
    this.loaded.set(true);
  }

  isActive(module: 'ZONES' | 'SURVEY' | 'OBJECTIVES' | string): boolean {
    return this.active().has(module);
  }

  get zones() { return this.isActive('ZONES'); }
  get survey() { return this.isActive('SURVEY'); }
  get objectives() { return this.isActive('OBJECTIVES'); }
}
