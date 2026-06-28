import { Component, inject, input } from '@angular/core';
import { NgIf } from '@angular/common';
import { Router } from '@angular/router';
import { ModulesService } from '../../core/modules.service';

/** Tab bar inferior de la app del visitante: Explorar · Misiones · Memoria · Mapa. */
@Component({
  selector: 'app-tab-bar',
  standalone: true,
  imports: [NgIf],
  template: `
    <nav class="tabs">
      <button class="tab" [class.tab--on]="active() === 'home'" (click)="go('/home')">
        <span class="msr">explore</span><span class="tab__l">Explorar</span>
      </button>
      <button *ngIf="mod.objectives" class="tab" [class.tab--on]="active() === 'objectives'" (click)="go('/objectives')">
        <span class="msr">flag</span><span class="tab__l">Misiones</span>
      </button>
      <button class="tab" [class.tab--on]="active() === 'memory'" (click)="go('/memory')">
        <span class="msr">auto_awesome</span><span class="tab__l">Memoria</span>
      </button>
      <button *ngIf="mod.zones" class="tab" [class.tab--on]="active() === 'map'" (click)="go('/map')">
        <span class="msr">map</span><span class="tab__l">Mapa</span>
      </button>
    </nav>
  `,
  styleUrl: './tab-bar.scss',
})
export class TabBar {
  private readonly router = inject(Router);
  readonly mod = inject(ModulesService);
  readonly active = input<string>('home');
  go(path: string): void { this.router.navigate([path]); }
}
