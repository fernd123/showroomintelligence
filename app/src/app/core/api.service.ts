import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Collection, QrResolved, SurveyQuestion, Visit, VisitorTypeDef } from './models';

/** Cliente del API del backend para la app del visitante. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  activeModules() { return this.http.get<{ module: string; label: string; description: string; active: boolean }[]>(`${this.base}/modules`); }
  resolveQr(content: string) { return this.http.post<QrResolved>(`${this.base}/qr/resolve`, { content }); }
  visitorTypes() { return this.http.get<VisitorTypeDef[]>(`${this.base}/visitor-types`); }
  registerVisitor(email: string, name: string) { return this.http.post<{ id: string; email: string }>(`${this.base}/visitor/register`, { email, name }); }
  myVisits(email: string) { return this.http.get<any[]>(`${this.base}/visitor/visits`, { params: { email } }); }

  surveyQuestions() { return this.http.get<SurveyQuestion[]>(`${this.base}/survey/questions`); }
  submitSurvey(selectedOptionIds: string[]) { return this.http.post<{ vector: Record<string, number> }>(`${this.base}/survey/submit`, { selectedOptionIds }); }

  startVisit(body: any) { return this.http.post<Visit>(`${this.base}/visits`, body); }
  getVisit(id: string) { return this.http.get<Visit>(`${this.base}/visits/${id}`); }
  interact(visitId: string, collectionId: string, type: string) { return this.http.post<Visit>(`${this.base}/visits/${visitId}/interactions`, { collectionId, type }); }
  finishVisit(id: string) { return this.http.post<Visit>(`${this.base}/visits/${id}/finish`, {}); }

  collections(showroomId: string) { return this.http.get<Collection[]>(`${this.base}/collections`, { params: { showroomId } }); }
  collection(id: string) { return this.http.get<Collection>(`${this.base}/collections/${id}`); }

  map(showroomId: string) { return this.http.get<any>(`${this.base}/showrooms/${showroomId}/map`); }
  getShowroom(showroomId: string) { return this.http.get<{ id: string; name: string }>(`${this.base}/showrooms/${showroomId}`); }
  missions(visitId: string, showroomId: string) { return this.http.get<any>(`${this.base}/visits/${visitId}/gamification/missions`, { params: { showroomId } }); }
  progress(visitId: string) { return this.http.get<any>(`${this.base}/visits/${visitId}/gamification`); }
  completeMission(visitId: string, missionId: string) { return this.http.post<any>(`${this.base}/visits/${visitId}/gamification/missions/${missionId}/complete`, {}); }

  downloadReportPdf(visitId: string) { return this.http.get(`${this.base}/visits/${visitId}/report/pdf`, { responseType: 'blob' }); }
  recommendations(visitId: string, limit = 5) { return this.http.get<{ collectionId: string; name: string; matchPct: number; reason: string | null }[]>(`${this.base}/visits/${visitId}/recommendations`, { params: { limit } }); }
  report(visitId: string) { return this.http.get<any>(`${this.base}/visits/${visitId}/report`); }
  requestReport(visitId: string) { return this.http.post<void>(`${this.base}/visits/${visitId}/report`, {}); }
}
