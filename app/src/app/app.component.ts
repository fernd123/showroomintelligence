import { Component, inject, OnInit } from '@angular/core';
import { IonApp, IonRouterOutlet } from '@ionic/angular/standalone';
import { BrandService } from './core/brand.service';
import { VisitStateService } from './core/visit-state.service';
import { GamificationService } from './core/gamification.service';
import { ModulesService } from './core/modules.service';
import { ApiService } from './core/api.service';
import { ToastHost } from './shared/toast-host/toast-host';
import { Confetti } from './shared/confetti/confetti';
import { RewardSplash } from './shared/reward-splash/reward-splash';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [IonApp, IonRouterOutlet, ToastHost, Confetti, RewardSplash],
  template: '<ion-app><ion-router-outlet></ion-router-outlet><app-toast-host></app-toast-host><app-confetti></app-confetti><app-reward-splash></app-reward-splash></ion-app>',
})
export class App implements OnInit {
  private readonly brand = inject(BrandService);
  private readonly state = inject(VisitStateService);
  private readonly gam = inject(GamificationService);
  private readonly mod = inject(ModulesService);
  private readonly api = inject(ApiService);

  ngOnInit(): void {
    this.brand.load();
    // El showroom de las visitas libres viene en la URL de entrada de la app
    // (p. ej. ?s=<showroomId> o ?showroom=<id>); se captura y persiste al arrancar.
    const params = new URLSearchParams(window.location.search);
    const showroomId = params.get('s') ?? params.get('showroom');
    const session = this.state.session();

    if (showroomId && showroomId !== session.showroomId) {
      // Showroom diferente: la sesión anterior (visitId, nombre…) pertenece a otro
      // showroom y no es válida → se limpia para empezar de cero con el nuevo.
      this.state.clear();
      this.state.patch({ showroomId });
    } else if (showroomId) {
      this.state.patch({ showroomId });
    }

    // Lee el estado ya actualizado para las operaciones siguientes.
    const currentSession = this.state.session();
    const sid = currentSession.showroomId;

    // Carga el nombre del showroom para mostrarlo en el splash.
    if (sid && !currentSession.showroomName) {
      this.api.getShowroom(sid).subscribe({
        next: (s) => this.state.patch({ showroomName: s.name }),
        error: () => {},
      });
    }
    // Carga los módulos activos y, si hay visita, inicializa el baseline de gamificación.
    const vid = currentSession.visitId;
    this.mod.load().subscribe({
      next: (list) => {
        this.mod.apply(list);
        if (vid && sid && this.mod.objectives) this.gam.refresh(vid, sid);
      },
      error: () => {},
    });
  }
}
