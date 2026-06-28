import { Component, inject, OnInit, computed } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent } from '@ionic/angular/standalone';
import { BrandService } from '../../core/brand.service';
import { VisitStateService } from '../../core/visit-state.service';

/** Splash: marca del cliente durante la carga inicial; pasa a la bienvenida. */
@Component({
  selector: 'app-splash',
  standalone: true,
  imports: [IonContent],
  templateUrl: './splash.page.html',
  styleUrl: './splash.page.scss',
})
export class SplashPage implements OnInit {
  private readonly brand = inject(BrandService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  readonly appName = computed(() => this.brand.branding()?.appName ?? 'Showroom Intelligence');
  readonly logo = computed(() => this.brand.branding()?.logoUrl ?? null);
  readonly showroomName = computed(() => this.state.session().showroomName);

  ngOnInit(): void {
    setTimeout(() => this.router.navigate(['/welcome'], { replaceUrl: true }), 1600);
  }
}
