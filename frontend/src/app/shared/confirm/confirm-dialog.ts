import { Component, inject } from '@angular/core';
import { ConfirmService } from './confirm.service';

/** Diálogo de confirmación global. Se monta una vez en la raíz de la app. */
@Component({
  selector: 'app-confirm-dialog',
  standalone: true,
  template: `
    @if (svc.state(); as s) {
      <div class="confirm-overlay" (click)="svc.answer(false)">
        <div class="confirm" (click)="$event.stopPropagation()" role="alertdialog" aria-modal="true">
          <div class="confirm__icon" [class.confirm__icon--danger]="s.danger">
            <span class="msr">{{ s.danger ? 'warning' : 'help' }}</span>
          </div>
          <h2 class="confirm__title">{{ s.title || 'Confirmar' }}</h2>
          <p class="confirm__msg">{{ s.message }}</p>
          <div class="confirm__actions">
            <button class="confirm__btn confirm__btn--ghost" (click)="svc.answer(false)">{{ s.cancelText || 'Cancelar' }}</button>
            <button class="confirm__btn" [class.confirm__btn--danger]="s.danger" [class.confirm__btn--primary]="!s.danger"
                    (click)="svc.answer(true)">{{ s.confirmText || 'Confirmar' }}</button>
          </div>
        </div>
      </div>
    }
  `,
  styleUrl: './confirm-dialog.scss',
})
export class ConfirmDialog {
  readonly svc = inject(ConfirmService);
}
