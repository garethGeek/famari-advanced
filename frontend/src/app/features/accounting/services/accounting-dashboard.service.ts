import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { AccountingDashboard } from '../models/accounting.models';

const API = `${environment.apiUrl}/accounting`;

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** GET /accounting/dashboard */
@Injectable({ providedIn: 'root' })
export class AccountingDashboardService {
  private readonly http = inject(HttpClient);

  dashboard(): Observable<AccountingDashboard> {
    return data(this.http.get<ApiResponse<AccountingDashboard>>(`${API}/dashboard`));
  }
}
