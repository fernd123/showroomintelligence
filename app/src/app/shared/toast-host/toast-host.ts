import { Component, inject } from '@angular/core';
import { ToastService } from '../../core/toast.service';

/** Host de toasts: animación de misión cumplida / subida de nivel. */
@Component({
  selector: 'app-toast-host',
  standalone: true,
  template: `
    <div class="th">
      @for (t of toast.toasts(); track t.id) {
        <div class="th__toast th__toast--{{ t.kind }}">
          <span class="th__ic msr">{{ t.icon || 'check_circle' }}</span>
          <span class="th__body">
            <span class="th__title">{{ t.title }}</span>
            @if (t.subtitle) { <span class="th__sub">{{ t.subtitle }}</span> }
          </span>
        </div>
      }
    </div>
  `,
  styleUrl: './toast-host.scss',
})
export class ToastHost {
  readonly toast = inject(ToastService);
}
