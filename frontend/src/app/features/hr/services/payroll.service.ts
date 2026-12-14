import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { PayrollPreview, PayrollRequest, PayrollRunDetail, PayrollRunSummary, PayrollStats } from '../models/hr.models';

/** /api/v1/hr/payroll (runs are addressed by payroll number). */
@Injectable({ providedIn: 'root' })
export class PayrollService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/hr/payroll`;

  list(query: PageQuery = {}): Observable<PageResponse<PayrollRunSummary>> {
    return this.http.get<PageResponse<PayrollRunSummary>>(this.url, { params: toHttpParams(query) });
  }

  stats(): Observable<PayrollStats> {
    return this.http.get<ApiResponse<PayrollStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  get(payrollNumber: string): Observable<PayrollRunDetail> {
    return this.http.get<ApiResponse<PayrollRunDetail>>(`${this.url}/${encodeURIComponent(payrollNumber)}`).pipe(map((r) => r.data));
  }

  preview(body: PayrollRequest): Observable<PayrollPreview> {
    return this.http.post<ApiResponse<PayrollPreview>>(`${this.url}/preview`, body).pipe(map((r) => r.data));
  }

  create(body: PayrollRequest): Observable<ApiResponse<PayrollRunDetail>> {
    return this.http.post<ApiResponse<PayrollRunDetail>>(this.url, body);
  }

  process(payrollNumber: string): Observable<ApiResponse<PayrollRunDetail>> {
    return this.http.post<ApiResponse<PayrollRunDetail>>(`${this.url}/${encodeURIComponent(payrollNumber)}/process`, {});
  }

  cancel(payrollNumber: string): Observable<ApiResponse<PayrollRunDetail>> {
    return this.http.post<ApiResponse<PayrollRunDetail>>(`${this.url}/${encodeURIComponent(payrollNumber)}/cancel`, {});
  }

  delete(payrollNumber: string): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.url}/${encodeURIComponent(payrollNumber)}`);
  }
}
