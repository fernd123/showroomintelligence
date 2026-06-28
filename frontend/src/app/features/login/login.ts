import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { ShowroomService } from '../../core/showroom/showroom.service';

/** Pantalla de login. Único endpoint público; al autenticar entra al backoffice. */
@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly showrooms = inject(ShowroomService);

  readonly email = signal('admin@marvella.com');
  readonly password = signal('admin123');
  readonly showPassword = signal(false);
  readonly remember = signal(true);
  readonly loading = signal(false);
  readonly error = signal<string | null>(null);

  submit(): void {
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(this.email(), this.password()).subscribe({
      next: () => {
        this.loading.set(false);
        this.showrooms.resetSelection(); // siempre empieza por el primer showroom
        this.router.navigate(['/dashboard']);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('Credenciales inválidas. Inténtalo de nuevo.');
      },
    });
  }
}
