import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';

import { environment } from '../../../environments/environment';
import {
  ActivityItem,
  AudienceSlice,
  DashboardSummary,
  FunnelStage,
  TopCollection,
} from '../models/analytics.models';

/** Cliente del API de analítica del backoffice. */
@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiBaseUrl}/analytics`;

  dashboard(showroomId: string) {
    return this.http.get<DashboardSummary>(`${this.base}/dashboard`, { params: { showroomId } });
  }

  activity(showroomId: string, limit = 8) {
    return this.http.get<ActivityItem[]>(`${this.base}/activity`, {
      params: { showroomId, limit },
    });
  }

  funnel(showroomId: string) {
    return this.http.get<FunnelStage[]>(`${this.base}/funnel`, { params: { showroomId } });
  }

  audience(showroomId: string) {
    return this.http.get<AudienceSlice[]>(`${this.base}/audience`, { params: { showroomId } });
  }

  topCollections(showroomId: string, limit = 5) {
    return this.http.get<TopCollection[]>(`${this.base}/top-collections`, {
      params: { showroomId, limit },
    });
  }
}
