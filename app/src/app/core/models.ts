export interface Branding {
  appName: string | null;
  logoUrl: string | null;
  backgroundUrl: string | null;
  primaryColor: string | null;
  onPrimaryColor: string | null;
  backgroundColor: string | null;
  textColor: string | null;
  locale: string | null;
}

export interface QrResolved {
  showroomId: string;
  showroomName: string;
  collectionId: string | null;
  collectionName: string | null;
}

export interface VisitorTypeDef {
  id: string; name: string; icon: string | null; description: string | null;
}

export interface SurveyOption { id: string; label: string; imageUrl: string | null; styleWeights: Record<string, number>; }
export interface SurveyQuestion { id: string; text: string; type: string; order: number; options: SurveyOption[]; }

export interface Collection {
  id: string; name: string; description: string | null; brand: string | null;
  externalUrl: string | null;
  finishes: string[]; formats: string[];
  attachments: { url: string; label: string | null; type: string | null }[];
  relatedCollectionIds: string[];
}

export interface Visit {
  id: string; showroomId: string; visitorName: string | null; status: string;
  leadScore: number; hotLead: boolean;
  interestScoreByCollection: Record<string, number>;
  interactions?: { collectionId: string; type: string }[];
}
