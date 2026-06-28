import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import { environment } from '../../../environments/environment';
import { LeadView, Visit } from '../models/visit.models';

/** Cliente del API de visitas y leads. */
@Injectable({ providedIn: 'root' })
export class VisitService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  listVisits(showroomId: string) {
    return this.http.get<Visit[]>(`${this.base}/visits`, { params: { showroomId } });
  }

  getVisit(id: string) {
    return this.http.get<Visit>(`${this.base}/visits/${id}`);
  }

  finishVisit(id: string) { return this.http.post<Visit>(`${this.base}/visits/${id}/finish`, {}); }
  updateVisit(id: string, body: {
    visitorName: string; visitorEmail: string | null; visitorPhone: string | null;
    visitorType: string | null; companyName: string | null; assignedSalesId: string | null;
    startedAt: string | null; generalComments: string | null;
  }) {
    return this.http.put<Visit>(`${this.base}/visits/${id}`, body);
  }
  cancelVisit(id: string, reason: string) { return this.http.post<Visit>(`${this.base}/visits/${id}/cancel`, { reason }); }

  /** Alta de visita concertada desde el backoffice (la app crea las libres al escanear). */
  startVisit(body: {
    showroomId: string;
    visitorName: string;
    visitorEmail: string | null;
    visitorType: string | null;
    companyName: string | null;
    assignedSalesId: string | null;
    phone?: string | null;
    groupSize?: number | null;
    accessMethod?: string | null;
    generalComments?: string | null;
  }) {
    return this.http.post<Visit>(`${this.base}/visits`, { ...body, initialVector: {} });
  }

  leads(showroomId: string, onlyHot = false) {
    return this.http.get<LeadView[]>(`${this.base}/leads`, {
      params: { showroomId, onlyHot },
    });
  }
}
