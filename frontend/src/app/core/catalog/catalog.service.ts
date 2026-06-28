import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';

import { environment } from '../../../environments/environment';
import { Collection, ShowroomMap, SurveyQuestion, VisitorType } from '../models/catalog.models';

/** Cliente del API de catálogo y experiencia: colecciones, tipos, encuesta y mapa. */
@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  collections(showroomId?: string) {
    let params = new HttpParams();
    if (showroomId) {
      params = params.set('showroomId', showroomId);
    }
    return this.http.get<Collection[]>(`${this.base}/collections`, { params });
  }
  createCollection(body: Partial<Collection>) { return this.http.post<Collection>(`${this.base}/collections`, body); }
  updateCollection(id: string, body: Partial<Collection>) { return this.http.put<Collection>(`${this.base}/collections/${id}`, body); }
  deleteCollection(id: string) { return this.http.delete<void>(`${this.base}/collections/${id}`); }
  getCollection(id: string) { return this.http.get<Collection>(`${this.base}/collections/${id}`); }

  createVisitorType(body: Partial<VisitorType>) { return this.http.post<VisitorType>(`${this.base}/visitor-types`, body); }
  updateVisitorType(id: string, body: Partial<VisitorType>) { return this.http.put<VisitorType>(`${this.base}/visitor-types/${id}`, body); }
  deleteVisitorType(id: string) { return this.http.delete<void>(`${this.base}/visitor-types/${id}`); }

  visitorTypes() {
    return this.http.get<VisitorType[]>(`${this.base}/visitor-types`);
  }

  surveyQuestions() {
    return this.http.get<SurveyQuestion[]>(`${this.base}/survey/questions`);
  }
  createSurveyQuestion(body: unknown) { return this.http.post<SurveyQuestion>(`${this.base}/survey/questions`, body); }
  updateSurveyQuestion(id: string, body: unknown) { return this.http.put<SurveyQuestion>(`${this.base}/survey/questions/${id}`, body); }
  deleteSurveyQuestion(id: string) { return this.http.delete<void>(`${this.base}/survey/questions/${id}`); }

  map(showroomId: string) {
    return this.http.get<ShowroomMap>(`${this.base}/showrooms/${showroomId}/map`);
  }
  setFloors(showroomId: string, floors: { level: number; name: string; planUrl: string | null }[]) {
    return this.http.put<ShowroomMap>(`${this.base}/showrooms/${showroomId}/map/floors`, { floors });
  }
  addPin(showroomId: string, pin: { label: string | null; type: string; floor: number; x: number; y: number; collectionId: string | null }) {
    return this.http.post<unknown>(`${this.base}/showrooms/${showroomId}/map/pins`, pin);
  }
  removePin(showroomId: string, pinId: string) {
    return this.http.delete<ShowroomMap>(`${this.base}/showrooms/${showroomId}/map/pins/${pinId}`);
  }
  setRoute(showroomId: string, pinOrder: string[]) {
    return this.http.put<ShowroomMap>(`${this.base}/showrooms/${showroomId}/map/route`, { pinOrder });
  }
  zoneCollections(showroomId: string, zonePinId: string) {
    return this.http.get<string[]>(`${this.base}/showrooms/${showroomId}/zones/${zonePinId}/collections`);
  }
  setZoneCollections(showroomId: string, zonePinId: string, collectionIds: string[]) {
    return this.http.put<void>(`${this.base}/showrooms/${showroomId}/zones/${zonePinId}/collections`, { collectionIds });
  }
}
