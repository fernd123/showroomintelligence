import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

/** Gasto de visita: superconjunto de campos por categoría (N por visita). */
export interface VisitExpense {
  id: string; visitId: string; category: string; cost: number;
  responsible: string | null; people: number | null; date: string | null; time: string | null; notes: string | null;
  pickup: string | null; destination: string | null; serviceType: string | null;
  rooms: number | null; roomType: string | null; checkIn: string | null; checkOut: string | null; location: string | null;
  placeName: string | null; mealType: string | null; bags: number | null; description: string | null;
}
export interface ExpenseAnalytics {
  totalSpend: number; byCategory: Record<string, number>;
  visitsWithExpenses: number; avgSpendPerVisit: number; costPerHotLead: number;
}
export interface ResponsibleOption { id: string; name: string; active: boolean; }

/** Cliente del CRM premium: gastos de visita, analítica y "a cargo de". */
@Injectable({ providedIn: 'root' })
export class ExpenseService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  list(visitId: string) { return this.http.get<VisitExpense[]>(`${this.base}/visits/${visitId}/expenses`); }
  summary(visitId: string) { return this.http.get<{ total: number; byCategory: Record<string, number> }>(`${this.base}/visits/${visitId}/expenses/summary`); }
  add(visitId: string, body: Partial<VisitExpense>) { return this.http.post<VisitExpense>(`${this.base}/visits/${visitId}/expenses`, body); }
  remove(visitId: string, expenseId: string) { return this.http.delete<void>(`${this.base}/visits/${visitId}/expenses/${expenseId}`); }
  analytics(showroomId: string) { return this.http.get<ExpenseAnalytics>(`${this.base}/analytics/expenses/analytics`, { params: { showroomId } }); }
  responsibleOptions() { return this.http.get<ResponsibleOption[]>(`${this.base}/visit-crm/responsible-options`); }
}
