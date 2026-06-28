import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', loadComponent: () => import('./features/splash/splash.page').then((m) => m.SplashPage) },
  { path: 'welcome', loadComponent: () => import('./features/welcome/welcome.page').then((m) => m.WelcomePage) },
  { path: 'account', loadComponent: () => import('./features/account/account.page').then((m) => m.AccountPage) },
  { path: 'resume', loadComponent: () => import('./features/resume/resume.page').then((m) => m.ResumePage) },
  { path: 'profile-pick', loadComponent: () => import('./features/profile-pick/profile-pick.page').then((m) => m.ProfilePickPage) },
  { path: 'survey', loadComponent: () => import('./features/survey/survey.page').then((m) => m.SurveyPage) },
  { path: 'survey-result', loadComponent: () => import('./features/survey-result/survey-result.page').then((m) => m.SurveyResultPage) },
  { path: 'home', loadComponent: () => import('./features/home/home.page').then((m) => m.HomePage) },
  { path: 'collection/:id', loadComponent: () => import('./features/collection/collection.page').then((m) => m.CollectionPage) },
  { path: 'map', loadComponent: () => import('./features/map/map.page').then((m) => m.MapPage) },
  { path: 'objectives', loadComponent: () => import('./features/objectives/objectives.page').then((m) => m.ObjectivesPage) },
  { path: 'memory', loadComponent: () => import('./features/memory/memory.page').then((m) => m.MemoryPage) },
  { path: 'report', loadComponent: () => import('./features/report/report.page').then((m) => m.ReportPage) },
  { path: '**', redirectTo: '' },
];
