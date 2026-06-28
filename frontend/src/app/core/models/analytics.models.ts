export interface DashboardSummary {
  visitorsToday: number;
  activeNow: number;
  hotLeads: number;
  avgLeadScore: number;
  conversionPct: number;
}

export interface ActivityItem {
  visitorName: string;
  action: string;
  detail: string;
  when: string;
}

export interface FunnelStage {
  stage: string;
  count: number;
  pct: number;
}

export interface AudienceSlice {
  visitorType: string;
  count: number;
  pct: number;
}

export interface TopCollection {
  collectionId: string;
  name: string;
  interestScore: number;
}
