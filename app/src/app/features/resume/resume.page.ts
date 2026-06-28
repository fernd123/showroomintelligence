import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon, IonSpinner } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowBack, arrowForward } from 'ionicons/icons';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';

/**
 * Empezar una visita ya asignada por un comercial: el visitante introduce su
 * email y se hace match con la visita abierta de esa cuenta. No registra datos
 * nuevos; carga la visita y pasa directo a la encuesta.
 */
@Component({
  selector: 'app-resume',
  standalone: true,
  imports: [FormsModule, IonContent, IonButton, IonIcon, IonSpinner],
  templateUrl: './resume.page.html',
  styleUrl: './resume.page.scss',
})
export class ResumePage {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  email = '';
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);

  constructor() { addIcons({ arrowBack, arrowForward }); }

  back(): void { this.router.navigate(['/welcome']); }

  start(): void {
    const email = this.email.trim();
    if (!email) return;
    this.busy.set(true); this.error.set(null);
    this.api.myVisits(email).subscribe({
      next: (visits) => {
        this.busy.set(false);
        const showroomId = this.state.session().showroomId;
        debugger;
        const open = (visits ?? []).find((v) =>
          v.status !== 'FINISHED' && v.status !== 'CANCELLED' &&
          (!showroomId || v.showroomId === showroomId));
        if (open) {
          this.state.patch({ visitId: open.visitId, visitorEmail: email });
          this.router.navigate(['/survey']);
        } else {
          this.error.set('No encontramos una visita asignada a ese email. ¿Quieres continuar como invitado?');
        }
      },
      error: () => { this.busy.set(false); this.error.set('No se pudo comprobar. Revisa la conexión.'); },
    });
  }

  guest(): void { this.router.navigate(['/account'], { queryParams: { guest: 1 } }); }
}
