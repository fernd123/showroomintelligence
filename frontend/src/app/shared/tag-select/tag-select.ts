import { Component, computed, inject, input, model, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CatalogValueService } from '../../core/catalog/catalog-value.service';

/**
 * Selector de etiquetas con "crear-al-escribir": muestra opciones existentes,
 * permite añadir N valores, y si lo escrito no existe ofrece "Crear «X»" que lo
 * persiste en la plataforma y lo deja seleccionado.
 */
@Component({
  selector: 'app-tag-select',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './tag-select.html',
  styleUrl: './tag-select.scss',
})
export class TagSelect implements OnInit {
  /** Tipo de catálogo a gestionar. */
  readonly type = input.required<'FINISH' | 'FORMAT'>();
  readonly placeholder = input('Escribe y pulsa Enter…');
  /** Valores seleccionados (two-way con el formulario padre). */
  readonly selected = model<string[]>([]);

  private readonly svc = inject(CatalogValueService);
  readonly options = signal<string[]>([]);
  readonly query = signal('');

  /** Coincidencias no seleccionadas. */
  readonly matches = computed(() => {
    const q = this.query().toLowerCase().trim();
    return this.options().filter((o) => !this.selected().includes(o) && (!q || o.toLowerCase().includes(q)));
  });
  /** ¿Lo escrito no existe como opción? -> permite crear. */
  readonly canCreate = computed(() => {
    const q = this.query().trim();
    return q.length > 0 && !this.options().some((o) => o.toLowerCase() === q.toLowerCase());
  });

  ngOnInit(): void {
    this.svc.list(this.type()).subscribe((vs) => this.options.set(vs.map((v) => v.value)));
  }

  add(value: string): void {
    const v = value.trim();
    if (!v || this.selected().includes(v)) { this.query.set(''); return; }
    this.selected.set([...this.selected(), v]);
    this.query.set('');
  }

  remove(value: string): void {
    this.selected.set(this.selected().filter((s) => s !== value));
  }

  create(): void {
    const v = this.query().trim();
    if (!v) return;
    this.svc.create(this.type(), v).subscribe((created) => {
      if (!this.options().includes(created.value)) this.options.set([...this.options(), created.value]);
      this.add(created.value);
    });
  }
}
