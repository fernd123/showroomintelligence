import { Component, computed, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

/** Iconos Material Symbols sugeridos para objetivos y tipos de visitante. */
const ICONS = [
  'flag', 'emoji_events', 'military_tech', 'workspace_premium', 'stars', 'verified',
  'explore', 'map', 'location_on', 'near_me', 'tour', 'directions_walk',
  'visibility', 'qr_code_scanner', 'photo_camera', 'favorite', 'thumb_up', 'bookmark',
  'palette', 'brush', 'auto_awesome', 'diamond', 'category', 'interests',
  'person', 'groups', 'architecture', 'design_services', 'home', 'business_center',
  'shopping_bag', 'store', 'handshake', 'school', 'lightbulb', 'rocket_launch',
  'check_circle', 'task_alt', 'trending_up', 'insights', 'leaderboard', 'redeem',
];

/** Selector visual de iconos con búsqueda. Reemplaza el campo de texto del icono. */
@Component({
  selector: 'app-icon-select',
  standalone: true,
  template: `
    <div class="iconsel">
      <button type="button" class="iconsel__current" (click)="open.set(!open())">
        <span class="msr">{{ value() || 'add_reaction' }}</span>
        <span class="iconsel__name">{{ value() || 'Elegir icono' }}</span>
        <span class="msr iconsel__caret">{{ open() ? 'expand_less' : 'expand_more' }}</span>
      </button>
      @if (open()) {
        <div class="iconsel__pop">
          <div class="iconsel__search">
            <span class="msr">search</span>
            <input [ngModel]="q()" (ngModelChange)="q.set($event)" placeholder="Buscar icono…" />
          </div>
          <div class="iconsel__grid">
            @for (ic of filtered(); track ic) {
              <button type="button" class="iconsel__opt" [class.iconsel__opt--on]="ic === value()"
                      (click)="pick(ic)" [title]="ic"><span class="msr">{{ ic }}</span></button>
            }
          </div>
        </div>
      }
    </div>
  `,
  styleUrl: './icon-select.scss',
  imports: [FormsModule],
})
export class IconSelect {
  readonly value = input<string>('');
  readonly valueChange = output<string>();
  readonly open = signal(false);
  readonly q = signal('');

  readonly filtered = computed(() => {
    const q = this.q().toLowerCase().trim();
    return q ? ICONS.filter((i) => i.includes(q)) : ICONS;
  });

  pick(ic: string) { this.valueChange.emit(ic); this.open.set(false); }
}
