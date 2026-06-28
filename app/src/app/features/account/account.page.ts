import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { IonContent, IonButton, IonIcon } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack, arrowForward } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { OnboardingService } from '../../core/onboarding.service';

/** 04 · Crear cuenta: nombre, email, teléfono y particular/empresa. */
@Component({
  selector: 'app-account',
  standalone: true,
  imports: [FormsModule, IonContent, IonButton, IonIcon],
  templateUrl: './account.page.html',
  styleUrl: './account.page.scss',
})
export class AccountPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly onboarding = inject(OnboardingService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly guest = signal(false);
  readonly resumed = signal<string | null>(null);

  name = ''; email = ''; phone = '';
  kind: 'PARTICULAR' | 'EMPRESA' = 'PARTICULAR';
  company = '';

  get canNext(): boolean { return !!(this.name.trim() && this.email.trim() && this.phone.trim() && (this.kind === 'PARTICULAR' || this.company.trim())); }

  constructor() {
    addIcons({ arrowBack, arrowForward });
    const s = this.route.snapshot.queryParamMap.get('s') ?? this.route.snapshot.queryParamMap.get('showroom');
    if (s) this.state.patch({ showroomId: s });
    this.guest.set(this.route.snapshot.queryParamMap.get('guest') === '1');
  }

  back(): void { this.router.navigate(['/welcome']); }
  setKind(k: 'PARTICULAR' | 'EMPRESA'): void { this.kind = k; }

  /** Si el email ya tiene una visita ACTIVE en esta sede, la retoma. */
  onEmailBlur(): void {
    const email = this.email.trim();
    const showroomId = this.state.session().showroomId;
    if (!email) return;
    this.api.myVisits(email).subscribe({
      next: (visits) => {
        const open = (visits ?? []).find((v) =>
          v.status === 'ACTIVE' && (!showroomId || v.showroomId === showroomId));
        if (open) { this.state.patch({ visitId: open.visitId, visitorEmail: email }); this.resumed.set('Tienes una visita en curso. Continúa para retomarla.'); }
        else this.resumed.set(null);
      },
      error: () => {},
    });
  }

  next(): void {
    if (this.resumed() && this.state.session().visitId) { this.router.navigate(['/survey']); return; }
    this.onboarding.patch({ name: this.name, email: this.email, phone: this.phone, kind: this.kind, company: this.company, guest: this.guest() });
    this.router.navigate(['/profile-pick']);
  }
}
