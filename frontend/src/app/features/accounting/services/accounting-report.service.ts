import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { TrialBalance } from '../models/accounting.models';

const API = `${environment.apiUrl}/accounting`;

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/reports/... */
@Injectable({ providedIn: 'root' })
export class AccountingReportService {
  private readonly http = inject(HttpClient);

  trialBalance(asOfDate?: string | null, accountType?: string | null): Observable<TrialBalance> {
    return data(this.http.get<ApiResponse<TrialBalance>>(`${API}/reports/trial-balance`, {
      params: toHttpParams({ asOfDate: asOfDate || undefined, accountType: accountType || undefined }),
    }));
  }
}
