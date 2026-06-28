import { Injectable, signal } from '@angular/core';

const KEY = 'si.visit';

interface VisitSession {
  visitId: string | null;
  showroomId: string | null;
  showroomName: string | null;
  visitorEmail: string | null;
  vector?: Record<string, number>;
}

/**
 * Estado de la sesión de visita en el dispositivo. Persiste para poder retomar
 * la visita (memoria del visitante) entre recargas.
 */
@Injectable({ providedIn: 'root' })
export class VisitStateService {
  readonly session = signal<VisitSession>(this.restore());

  private restore(): VisitSession {
    try { const s = localStorage.getItem(KEY); if (s) return JSON.parse(s); } catch {}
    return { visitId: null, showroomId: null, showroomName: null, visitorEmail: null };
  }

  patch(p: Partial<VisitSession>): void {
    const next = { ...this.session(), ...p };
    this.session.set(next);
    localStorage.setItem(KEY, JSON.stringify(next));
  }

  clear(): void {
    this.session.set({ visitId: null, showroomId: null, showroomName: null, visitorEmail: null });
    localStorage.removeItem(KEY);
  }
}
