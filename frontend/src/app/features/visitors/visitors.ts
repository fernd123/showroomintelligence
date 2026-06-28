import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ShowroomService } from '../../core/showroom/showroom.service';
import { VisitService } from '../../core/visit/visit.service';
import { LeadView } from '../../core/models/visit.models';

/** Vista unificada Visitantes + Leads: ranking por Lead Score, filtro de calientes y acceso a la ficha. */
@Component({
  selector: 'app-visitors',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './visitors.html',
  styleUrl: '../leads/leads.scss',
})
export class Visitors {
  private readonly showrooms = inject(ShowroomService);
  private readonly visits = inject(VisitService);

  readonly rows = signal<LeadView[]>([]);
  readonly onlyHot = signal(false);

  constructor() {
    effect(() => {
      const id = this.showrooms.selectedId();
      this.onlyHot();
      if (id) {
        this.visits.leads(id, this.onlyHot()).subscribe((r) => this.rows.set(r));
      }
    });
  }

  get hotCount(): number {
    return this.rows().filter((r) => r.hot).length;
  }
}
