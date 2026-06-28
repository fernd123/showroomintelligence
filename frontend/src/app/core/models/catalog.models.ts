export interface Attachment { url: string; label: string | null; type: string | null; }

export interface Collection {
  id: string;
  name: string;
  description: string | null;
  brand: string | null;
  externalUrl: string | null;
  reference: string | null;
  finishes: string[];
  formats: string[];
  attachments: Attachment[];
  availableInAll: boolean;
  availableShowroomIds: string[];
  active: boolean;
}

export interface VisitorType {
  id: string;
  name: string;
  icon: string | null;
  description: string | null;
  styleBias: string | null;
  order: number;
  active: boolean;
}

export interface SurveyOption {
  id: string;
  label: string;
  imageUrl: string | null;
  styleWeights: Record<string, number>;
}

export interface SurveyQuestion {
  id: string;
  text: string;
  type: string;
  order: number;
  options: SurveyOption[];
  active: boolean;
}

export interface Pin {
  id: string;
  label: string | null;
  type: 'ENTRANCE' | 'ZONE' | 'PIECE';
  floor: number;
  x: number;
  y: number;
  collectionId: string | null;
}

export interface Floor { level: number; name: string; planUrl: string | null; }

export interface ShowroomMap {
  showroomId: string;
  floorPlanUrl: string | null;
  floors: Floor[];
  pins: Pin[];
  routeOrder: string[];
}
