import { Injectable, signal } from '@angular/core';

/** Borrador de onboarding: datos que se recogen en Cuenta (04) y se usan al elegir Perfil (05). */
export interface OnboardingDraft {
  name: string;
  email: string;
  phone: string;
  kind: 'PARTICULAR' | 'EMPRESA';
  company: string;
  guest: boolean;
}

@Injectable({ providedIn: 'root' })
export class OnboardingService {
  readonly draft = signal<OnboardingDraft>({ name: '', email: '', phone: '', kind: 'PARTICULAR', company: '', guest: false });
  patch(p: Partial<OnboardingDraft>): void { this.draft.set({ ...this.draft(), ...p }); }
}
