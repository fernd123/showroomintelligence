import { Component, computed, inject, model, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CatalogValueService } from '../../core/catalog/catalog-value.service';

/**
 * Selector de UNA personalidad por respuesta, con "crear-al-escribir": si la
 * personalidad escrita no existe, ofrece crearla y la persiste en el catálogo.
 */
@Component({
  selector: 'app-personality-select',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="psel">
      @if (value()) {
        <span class="psel__chip">{{ value() }}<button type="button" (click)="clear()"><span class="msr">close</span></button></span>
      } @else {
        <div class="psel__input">
          <input [ngModel]="query()" (ngModelChange)="query.set($event)" (focus)="open.set(true)"
                 [placeholder]="placeholder()" />
        </div>
        @if (open()) {
          <div class="psel__pop">
            @for (o of matches(); track o) {
              <button type="button" class="psel__opt" (click)="pick(o)">{{ o }}</button>
            }
            @if (canCreate()) {
              <button type="button" class="psel__create" (click)="create()">
                <span class="msr">add</span>No encontrado. Crear «{{ query().trim() }}»</button>
            }
            @if (!matches().length && !canCreate()) { <div class="psel__empty">Escribe una personalidad…</div> }
          </div>
        }
      }
    </div>
  `,
  styleUrl: './personality-select.scss',
})
export class PersonalitySelect implements OnInit {
  readonly value = model<string>('');
  readonly placeholder = signal('Personalidad — ej. industrial');
  private readonly svc = inject(CatalogValueService);
  readonly options = signal<string[]>([]);
  readonly query = signal('');
  readonly open = signal(false);

  readonly matches = computed(() => {
    const q = this.query().toLowerCase().trim();
    return this.options().filter((o) => !q || o.toLowerCase().includes(q));
  });
  readonly canCreate = computed(() => {
    const q = this.query().trim();
    return q.length > 0 && !this.options().some((o) => o.toLowerCase() === q.toLowerCase());
  });

  ngOnInit(): void {
    this.svc.list('PERSONALITY').subscribe((vs) => this.options.set(vs.map((v) => v.value)));
  }

  pick(v: string) { this.value.set(v); this.open.set(false); this.query.set(''); }
  clear() { this.value.set(''); }
  create() {
    const v = this.query().trim();
    if (!v) return;
    this.svc.create('PERSONALITY', v).subscribe((created) => {
      if (!this.options().includes(created.value)) this.options.set([...this.options(), created.value]);
      this.pick(created.value);
    });
  }
}
