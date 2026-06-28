import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack, arrowForward } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { OnboardingService } from '../../core/onboarding.service';
import { VisitorTypeDef } from '../../core/models';

/** 05 · ¿Cómo te defines?: tipo de visitante e inicio de la visita. */
@Component({
  selector: 'app-profile-pick',
  standalone: true,
  imports: [IonContent, IonButton, IonIcon, IonSpinner],
  templateUrl: './profile-pick.page.html',
  styleUrl: './profile-pick.page.scss',
})
export class ProfilePickPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly onboarding = inject(OnboardingService);
  private readonly router = inject(Router);

  readonly types = signal<VisitorTypeDef[]>([]);
  readonly selected = signal<string>('');
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  constructor() {
    addIcons({ arrowBack, arrowForward });
    this.api.visitorTypes().subscribe({ next: (t) => this.types.set(t), error: () => {} });
  }

  back(): void { this.router.navigate(['/account']); }
  pick(id: string): void { this.selected.set(id); }

  start(): void {
    const showroomId = this.state.session().showroomId;
    if (!showroomId) { this.error.set('No se ha detectado el showroom. Abre la app desde el enlace de la sede.'); return; }
    const d = this.onboarding.draft();
    const type = this.types().find((t) => t.id === this.selected());
    this.loading.set(true); this.error.set(null);
    this.api.startVisit({
      showroomId,
      visitorName: d.name || null,
      visitorEmail: d.email || null,
      visitorPhone: d.phone || null,
      visitorType: type?.name ?? null,
      companyName: d.kind === 'EMPRESA' ? (d.company || null) : null,
      assignedSalesId: null,
    }).subscribe({
      next: (v) => { this.state.patch({ visitId: v.id, visitorEmail: d.email || null }); this.router.navigate(['/survey']); },
      error: () => { this.loading.set(false); this.error.set('No se pudo iniciar la visita. Revisa la conexión.'); },
    });
  }
}
