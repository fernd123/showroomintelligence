import { Component, inject, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { IonSpinner } from '@ionic/angular/standalone';
import { ApiService } from '../../core/api.service';
import { VisitStateService } from '../../core/visit-state.service';

/**
 * Hoja de escaneo: el visitante abre la ficha de una pieza por QR (cámara) o
 * introduciendo la referencia manualmente. Ambos resuelven a la colección.
 */
@Component({
  selector: 'app-scan-sheet',
  standalone: true,
  imports: [FormsModule, IonSpinner],
  templateUrl: './scan-sheet.html',
  styleUrl: './scan-sheet.scss',
})
export class ScanSheet {
  private readonly api = inject(ApiService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  readonly closed = output<void>();
  readonly busy = signal(false);
  readonly error = signal<string | null>(null);
  ref = '';

  close(): void { this.closed.emit(); }

  /** Busca por referencia entre las colecciones de la sede y abre su ficha. */
  byReference(): void {
    const q = this.ref.trim().toLowerCase();
    if (!q) return;
    const sid = this.state.session().showroomId;
    if (!sid) { this.error.set('No hay showroom activo.'); return; }
    this.busy.set(true); this.error.set(null);
    this.api.collections(sid).subscribe({
      next: (cs) => {
        this.busy.set(false);
        const hit = cs.find((c) => (c.name?.toLowerCase().includes(q)) || (c as any).reference?.toLowerCase() === q);
        if (hit) { this.close(); this.router.navigate(['/collection', hit.id]); }
        else this.error.set('No se encontró ninguna pieza con esa referencia.');
      },
      error: () => { this.busy.set(false); this.error.set('No se pudo buscar. Revisa la conexión.'); },
    });
  }

  /** Simula el escaneo de QR: en producción usaría la cámara (Capacitor). */
  scanQr(): void {
    this.error.set('El escaneo por cámara se activa en la app instalada. Usa la referencia mientras tanto.');
  }
}
