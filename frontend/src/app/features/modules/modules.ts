import { Component, signal, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService, ModuleStatus } from '../../core/admin/admin.service';

const PREMIUM_MODULES = new Set(['VISIT_CRM', 'MULTIPLE_SITES', 'API_ACCESS', 'REPORT']);

@Component({
  selector: 'app-modules',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './modules.html',
  styleUrls: ['../_shared.scss', './modules.scss'],
})
export class Modules {
  private readonly admin = inject(AdminService);

  readonly rows = signal<ModuleStatus[]>([]);
  readonly pendingModule = signal<ModuleStatus | null>(null);
  readonly passwordInput = signal('');
  readonly passwordError = signal('');

  constructor() { this.reload(); }

  reload() { this.admin.modules().subscribe((r) => this.rows.set(r)); }

  isPremium(m: ModuleStatus) { return PREMIUM_MODULES.has(m.module); }

  toggle(m: ModuleStatus) {
    if (!m.active && this.isPremium(m)) {
      this.pendingModule.set(m);
      this.passwordInput.set('');
      this.passwordError.set('');
    } else {
      this.admin.setModule(m.module, !m.active).subscribe(() => this.reload());
    }
  }

  confirmPassword() {
    const m = this.pendingModule();
    if (!m) return;
    this.admin.setModule(m.module, true, this.passwordInput()).subscribe({
      next: () => { this.pendingModule.set(null); this.reload(); },
      error: () => this.passwordError.set('Contraseña incorrecta. Inténtalo de nuevo.'),
    });
  }

  cancelPassword() { this.pendingModule.set(null); }
}
