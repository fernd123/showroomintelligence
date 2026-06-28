export interface InteractionView {
  collectionId: string;
  type: string;
  weight: number;
  occurredAt: string;
}

export interface Visit {
  id: string;
  showroomId: string;
  visitorName: string | null;
  visitorEmail: string | null;
  visitorPhone: string | null;
  visitorType: string | null;
  companyName: string | null;
  assignedSalesId: string | null;
  status: 'ACTIVE' | 'FINISHED' | 'CANCELLED';
  startedAt: string | null;
  cancelReason: string | null;
  generalComments: string | null;
  leadScore: number;
  hotLead: boolean;
  initialVector: Record<string, number>;
  interactions: InteractionView[];
  interestScoreByCollection: Record<string, number>;
}

export interface LeadView {
  visitId: string;
  visitorName: string | null;
  company: string | null;
  visitorType: string | null;
  leadScore: number;
  hot: boolean;
  status: string;
  interactionCount: number;
}
