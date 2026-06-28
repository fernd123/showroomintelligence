import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface Mission {
  id: string; showroomId: string; title: string; icon: string | null;
  goalType: string; target: number; xpReward: number; active: boolean;
  availableInAll: boolean; availableShowroomIds: string[];
}
export interface TeamMember {
  id: string; email: string; fullName: string; role: string;
  assignedShowroomId: string | null; active: boolean;
}
export interface Company {
  legalName: string; taxId: string | null; sector: string | null; contactEmail: string | null;
  plan: string; planLabel: string; monthlyPriceEur: number; licenseActive: boolean; renewalDate: string | null;
}
export interface Branding {
  appName: string | null; logoUrl: string | null; backgroundUrl: string | null;
  primaryColor: string | null; onPrimaryColor: string | null;
  backgroundColor: string | null; textColor: string | null; locale: string | null;
}
export interface ModuleStatus {
  module: string; label: string; description: string; active: boolean;
}
export interface AudienceSlice { visitorType: string; count: number; pct: number; }
export interface PageConfig {
  type: string; included: boolean; fixed: boolean;
  title: string | null; subtitle: string | null; customText: string | null; imageUrl: string | null;
}
export interface ReportTemplate {
  showroomId: string; logoUrl: string | null; companyName: string | null;
  accentColor: string; bgColor: string; fontFamily: string;
  footerDate: boolean; footerBrand: boolean;
  pages: PageConfig[]; updatedAt: string;
}

/** Cliente del API de administración/plataforma: misiones, equipo, empresa, marca, módulos. */
@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  missions(showroomId: string) {
    return this.http.get<Mission[]>(`${this.base}/missions`, { params: { showroomId } });
  }
  createMission(body: Partial<Mission>) { return this.http.post<Mission>(`${this.base}/missions`, body); }
  updateMission(id: string, body: Partial<Mission>) { return this.http.put<Mission>(`${this.base}/missions/${id}`, body); }
  deleteMission(id: string) { return this.http.delete<void>(`${this.base}/missions/${id}`); }
  getReward(showroomId: string) { return this.http.get<{ reward: string | null }>(`${this.base}/missions/reward`, { params: { showroomId } }); }
  setReward(showroomId: string, reward: string) { return this.http.put<{ reward: string | null }>(`${this.base}/missions/reward`, { reward }, { params: { showroomId } }); }
  team() { return this.http.get<TeamMember[]>(`${this.base}/team`); }
  setCredentials(userId: string, password: string) {
    return this.http.put<TeamMember>(`${this.base}/team/${userId}/credentials`, { password });
  }
  company() { return this.http.get<Company>(`${this.base}/company`); }
  updateCompanyProfile(body: Partial<Company>) { return this.http.put<Company>(`${this.base}/company/profile`, body); }
  inviteUser(body: { email: string; fullName: string; role: string; assignedShowroomId: string | null }) {
    return this.http.post<TeamMember>(`${this.base}/team/invite`, body);
  }
  branding() { return this.http.get<Branding>(`${this.base}/branding`); }
  updateBranding(b: Partial<Branding>) { return this.http.put<Branding>(`${this.base}/branding`, b); }
  modules() { return this.http.get<ModuleStatus[]>(`${this.base}/modules`); }
  setModule(module: string, active: boolean, password?: string) {
    return this.http.put<ModuleStatus>(`${this.base}/modules/${module}`, { active, password });
  }
  getReportTemplate(showroomId: string) { return this.http.get<ReportTemplate>(`${this.base}/showrooms/${showroomId}/report-template`); }
  saveReportTemplate(showroomId: string, body: Omit<ReportTemplate, 'updatedAt'>) { return this.http.put<ReportTemplate>(`${this.base}/showrooms/${showroomId}/report-template`, body); }
  previewReportPdfUrl(showroomId: string) { return `${this.base}/showrooms/${showroomId}/report-template/preview-pdf`; }
  audience(showroomId: string) {
    return this.http.get<AudienceSlice[]>(`${this.base}/analytics/audience`, { params: { showroomId } });
  }
}
