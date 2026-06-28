import { Component, output, input } from '@angular/core';

/** Modal reutilizable para formularios de alta/edición. Proyecta el contenido. */
@Component({
  selector: 'app-modal',
  standalone: true,
  template: `
    <div class="modal__backdrop" (click)="dismiss.emit()"></div>
    <div class="modal__panel">
      <header class="modal__head">
        <h2 class="modal__title">{{ title() }}</h2>
        <button class="modal__close" (click)="dismiss.emit()"><span class="msr">close</span></button>
      </header>
      <div class="modal__body"><ng-content></ng-content></div>
    </div>
  `,
  styleUrl: './modal.scss',
})
export class Modal {
  readonly title = input('');
  readonly dismiss = output<void>();
}
