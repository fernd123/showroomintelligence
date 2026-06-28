import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import {
  IonContent, IonInput, IonButton, IonIcon, IonSegment, IonSegmentButton, IonLabel, IonSpinner,
} from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward, arrowBack } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';
import { VisitorTypeDef } from '../../core/models';

/** Onboarding: datos del visitante + tipo, e inicia la visita (asignada o libre). */
@Component({
  selector: 'app-start',
  standalone: true,
  imports: [FormsModule, IonContent, IonInput, IonButton, IonIcon, IonSegment, IonSegmentButton, IonLabel, IonSpinner],
  templateUrl: './start.page.html',
  styleUrl: './start.page.scss',
})
export class StartPage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  readonly types = signal<VisitorTypeDef[]>([]);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);
  readonly resumed = signal<string | null>(null);

  name = '';
  kind: 'PARTICULAR' | 'EMPRESA' = 'PARTICULAR';
  company = '';
  email = '';
  typeId = '';

  constructor() {
    addIcons({ arrowForward, arrowBack });
    // El showroom viene en la URL de la app (?s=<id>); se persiste para toda la visita.
    const s = this.route.snapshot.queryParamMap.get('s') ?? this.route.snapshot.queryParamMap.get('showroom');
    if (s) this.state.patch({ showroomId: s });
    this.api.visitorTypes().subscribe({ next: (t) => { this.types.set(t); if (t.length) this.typeId = t[0].id; }, error: () => {} });
  }

  get showroomName(): string { return this.state.session().showroomName ?? 'el showroom'; }

  back(): void { this.router.navigate(['']); }

  /** Si el email ya tiene una visita ACTIVE en esta sede, la retoma en vez de crear otra. */
  onEmailBlur(): void {
    const email = this.email.trim();
    const showroomId = this.state.session().showroomId;
    if (!email) return;
    this.api.myVisits(email).subscribe({
      next: (visits) => {
        const open = (visits ?? []).find((v) =>
          v.status === 'ACTIVE' && (!showroomId || v.showroomId === showroomId));
        if (open) {
          this.state.patch({ visitId: open.visitId, visitorEmail: email });
          this.resumed.set('Tienes una visita en curso. Pulsa continuar para retomarla.');
        } else { this.resumed.set(null); }
      },
      error: () => {},
    });
  }

  start(): void {
    // Si retomamos una visita existente, vamos directos.
    if (this.resumed() && this.state.session().visitId) { this.router.navigate(['/survey']); return; }

    const showroomId = this.state.session().showroomId;
    if (!showroomId) { this.error.set('No se ha detectado el showroom. Abre la app desde el enlace o QR de la sede.'); return; }
    const type = this.types().find((t) => t.id === this.typeId);
    this.loading.set(true); this.error.set(null);
    this.api.startVisit({
      showroomId,
      visitorName: this.name || null,
      visitorEmail: this.email || null,
      visitorType: type?.name ?? null,
      companyName: this.kind === 'EMPRESA' ? (this.company || null) : null,
      assignedSalesId: null,
    }).subscribe({
      next: (v) => {
        this.state.patch({ visitId: v.id, visitorEmail: this.email || null });
        this.router.navigate(['/survey']);
      },
      error: () => { this.loading.set(false); this.error.set('No se pudo iniciar la visita. Revisa la conexión.'); },
    });
  }
}
