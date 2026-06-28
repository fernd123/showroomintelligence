import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth.guard';

/**
 * Rutas del backoffice. El login es público; el resto cuelga del layout
 * protegido por authGuard. Las vistas se cargan de forma lazy (standalone).
 */
export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/login/login').then((m) => m.Login),
  },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./layout/shell/shell').then((m) => m.Shell),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        loadComponent: () => import('./features/dashboard/dashboard').then((m) => m.Dashboard),
      },
      {
        path: 'visits',
        loadComponent: () => import('./features/visits/visits').then((m) => m.Visits),
      },
      {
        path: 'visits/new',
        loadComponent: () => import('./features/visit-form/visit-form').then((m) => m.VisitForm),
      },
      {
        path: 'visits/:id',
        loadComponent: () => import('./features/visit-form/visit-form').then((m) => m.VisitForm),
      },
      {
        path: 'visitors',
        redirectTo: 'visits',
      },
      {
        path: 'leads',
        loadComponent: () => import('./features/leads/leads').then((m) => m.Leads),
      },
      {
        path: 'collections',
        loadComponent: () => import('./features/collections/collections').then((m) => m.Collections),
      },
      {
        path: 'collections/new',
        loadComponent: () => import('./features/collection-detail/collection-detail').then((m) => m.CollectionDetail),
      },
      {
        path: 'collections/:id',
        loadComponent: () => import('./features/collection-detail/collection-detail').then((m) => m.CollectionDetail),
      },
      {
        path: 'zones',
        loadComponent: () => import('./features/zones/zones').then((m) => m.Zones),
      },
      {
        path: 'survey',
        loadComponent: () => import('./features/survey/survey').then((m) => m.Survey),
      },
      {
        path: 'visitor-types',
        loadComponent: () => import('./features/visitor-types/visitor-types').then((m) => m.VisitorTypes),
      },
      {
        path: 'missions',
        loadComponent: () => import('./features/missions/missions').then((m) => m.Missions),
      },
      {
        path: 'analytics',
        loadComponent: () => import('./features/analytics/analytics').then((m) => m.Analytics),
      },
      {
        path: 'team',
        loadComponent: () => import('./features/team/team').then((m) => m.Team),
      },
      {
        path: 'settings',
        loadComponent: () => import('./features/settings/settings').then((m) => m.Settings),
      },
      {
        path: 'showrooms',
        loadComponent: () => import('./features/showrooms/showrooms').then((m) => m.Showrooms),
      },
      {
        path: 'reports',
        loadComponent: () => import('./features/reports/reports').then((m) => m.Reports),
      },
      {
        path: 'modules',
        loadComponent: () => import('./features/modules/modules').then((m) => m.Modules),
      },
      {
        path: 'branding',
        loadComponent: () => import('./features/branding/branding').then((m) => m.Branding),
      },
      {
        path: 'api',
        loadComponent: () => import('./features/api/api').then((m) => m.ApiPage),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
