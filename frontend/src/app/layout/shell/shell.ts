import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive, Router } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { ShowroomService } from '../../core/showroom/showroom.service';
import { ThemeService } from '../../core/theme/theme.service';
import { AdminService } from '../../core/admin/admin.service';
import { ModuleStateService } from '../../core/module/module-state.service';

interface NavItem {
  icon: string;
  label: string;
  path: string;
  roles?: ReadonlyArray<'ADMIN' | 'MANAGER' | 'SALES'>;
  module?: string;
}

/** Layout principal: barra lateral con selector de sede, navegación, tema y usuario. */
@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly admin = inject(AdminService);
  readonly showrooms = inject(ShowroomService);
  readonly themeSvc = inject(ThemeService);
  readonly moduleState = inject(ModuleStateService);

  readonly user = this.auth.user;
  readonly showroomOpen = signal(false);
  private readonly activeModules = signal<Set<string>>(new Set());

  private readonly allNav: NavItem[] = [
    { icon: 'dashboard', label: 'Resumen', path: '/dashboard' },
    { icon: 'store', label: 'Sedes', path: '/showrooms', roles: ['ADMIN', 'MANAGER'] },
    { icon: 'receipt_long', label: 'Visitas · CRM', path: '/visits' },
    { icon: 'local_fire_department', label: 'Leads', path: '/leads' },
    { icon: 'grid_view', label: 'Colecciones', path: '/collections' },
    { icon: 'map', label: 'Zonas', path: '/zones', module: 'ZONES' },
    { icon: 'flag', label: 'Objetivos', path: '/missions', module: 'OBJECTIVES' },
    { icon: 'interests', label: 'Encuesta', path: '/survey', module: 'SURVEY' },
    { icon: 'badge_critical_battery', label: 'Tipos visitante', path: '/visitor-types' },
    { icon: 'insights', label: 'Analítica', path: '/analytics' },
    { icon: 'description', label: 'Informes', path: '/reports', module: 'REPORT' },
    { icon: 'badge', label: 'Equipo', path: '/team', roles: ['ADMIN'] },
    { icon: 'settings', label: 'Ajustes', path: '/settings' },
  ];

  private readonly platformNav: NavItem[] = [
    { icon: 'palette', label: 'Personalización', path: '/branding', roles: ['ADMIN'] },
    { icon: 'extension', label: 'Módulos', path: '/modules', roles: ['ADMIN'] },
    { icon: 'api', label: 'API', path: '/api', roles: ['ADMIN'], module: 'API_ACCESS' },
  ];

  readonly nav = computed(() => this.allNav.filter((i) => this.allowed(i)));
  readonly platform = computed(() => this.platformNav.filter((i) => this.allowed(i)));

  ngOnInit(): void {
    this.showrooms.load().subscribe();
    this.admin.modules().subscribe({
      next: (list) => {
        const active = new Set(list.filter((m) => m.active).map((m) => m.module));
        this.activeModules.set(active);
        this.moduleState.load();
      },
      error: () => {},
    });
  }

  private allowed(item: NavItem): boolean {
    if (item.roles && !this.auth.hasAnyRole(...item.roles)) return false;
    if (item.module && !this.activeModules().has(item.module)) return false;
    return true;
  }

  pick(id: string): void {
    this.showrooms.select(id);
    this.showroomOpen.set(false);
  }

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
