import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ConfirmDialog } from './shared/confirm/confirm-dialog';

/** Componente raíz: outlet del router + diálogo de confirmación global. */
@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, ConfirmDialog],
  template: '<router-outlet /><app-confirm-dialog />',
})
export class App {}
