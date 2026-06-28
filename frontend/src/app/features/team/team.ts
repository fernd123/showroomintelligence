import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AdminService, TeamMember } from '../../core/admin/admin.service';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { Modal } from '../../shared/modal/modal';

/** Equipo: invitar usuarios y dar acceso (el admin fija la contraseña). */
@Component({
  selector: 'app-team',
  standalone: true,
  imports: [FormsModule, Modal],
  templateUrl: './team.html',
  styleUrls: ['../_shared.scss', '../../shared/form.scss', './team.scss'],
})
export class Team {
  private readonly admin = inject(AdminService);
  readonly showrooms = inject(ShowroomService);
  readonly rows = signal<TeamMember[]>([]);
  readonly editing = signal<string | null>(null);
  readonly password = signal('');

  // Alta por invitación
  readonly inviteOpen = signal(false);
  readonly invite = signal({ email: '', fullName: '', role: 'SALES', assignedShowroomId: '' });

  constructor() { this.reload(); this.showrooms.load().subscribe(); }
  reload() { this.admin.team().subscribe((r) => this.rows.set(r)); }

  open(id: string) { this.editing.set(id); this.password.set(''); }

  initials(name: string): string {
    if (!name) return '?';
    const parts = name.trim().split(/\s+/);
    return (parts[0][0] + (parts[1]?.[0] ?? '')).toUpperCase();
  }
  save(id: string) {
    if (this.password().length < 8) return;
    this.admin.setCredentials(id, this.password()).subscribe(() => { this.editing.set(null); this.reload(); });
  }

  patchInvite(k: string, v: string) { this.invite.set({ ...this.invite(), [k]: v }); }
  sendInvite() {
    const i = this.invite();
    if (!i.email || !i.fullName) return;
    this.admin.inviteUser({ ...i, assignedShowroomId: i.assignedShowroomId || null }).subscribe(() => {
      this.inviteOpen.set(false);
      this.invite.set({ email: '', fullName: '', role: 'SALES', assignedShowroomId: '' });
      this.reload();
    });
  }
}
