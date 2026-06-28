import { Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { IonContent, IonButton, IonIcon } from '@ionic/angular/standalone';
import { addIcons } from 'ionicons';
import { arrowForward, qrCodeOutline, storefrontOutline, personOutline, personAddOutline, close } from 'ionicons/icons';
import { BrandService } from '../../core/brand.service';
import { VisitStateService } from '../../core/visit-state.service';

/** Bienvenida: marca white-label + bottom-sheet "¿Cómo quieres continuar?". */
@Component({
  selector: 'app-welcome',
  standalone: true,
  imports: [IonContent, IonButton, IonIcon],
  templateUrl: './welcome.page.html',
  styleUrl: './welcome.page.scss',
})
export class WelcomePage {
  private readonly brand = inject(BrandService);
  private readonly state = inject(VisitStateService);
  private readonly router = inject(Router);

  readonly appName = computed(() => this.brand.branding()?.appName ?? 'Showroom Intelligence');
  readonly logo = computed(() => this.brand.branding()?.logoUrl ?? null);
  readonly showroomName = computed(() => this.state.session().showroomName);
  readonly sheetOpen = signal(false);

  constructor() { addIcons({ arrowForward, qrCodeOutline, storefrontOutline, personOutline, personAddOutline, close }); }

  openSheet(): void { this.sheetOpen.set(true); }
  closeSheet(): void { this.sheetOpen.set(false); }

  asGuest(): void { this.router.navigate(['/account']); }
  assigned(): void { this.router.navigate(['/resume']); }
}
