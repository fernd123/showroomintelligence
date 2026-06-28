import { Component, inject, signal, OnInit } from '@angular/core';
import { AdminService, Company } from '../../core/admin/admin.service';

/** Ajustes: datos de empresa y plan/licencia. */
@Component({
  selector: 'app-settings',
  standalone: true,
  templateUrl: './settings.html',
  styleUrls: ['../_shared.scss', './settings.scss'],
})
export class Settings implements OnInit {
  private readonly admin = inject(AdminService);
  readonly company = signal<Company | null>(null);
  ngOnInit(): void { this.admin.company().subscribe((c) => this.company.set(c)); }
}
