import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { BankCashOverview, BankTransaction } from '../models/accounting.models';

const API = `${environment.apiUrl}/accounting`;

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/bank-accounts/overview and /accounting/bank-transactions */
@Injectable({ providedIn: 'root' })
export class BankCashService {
  private readonly http = inject(HttpClient);

  overview(bankAccountId?: number | null): Observable<BankCashOverview> {
    return data(this.http.get<ApiResponse<BankCashOverview>>(`${API}/bank-accounts/overview`, {
      params: toHttpParams({ bankAccountId: bankAccountId ?? undefined }),
    }));
  }

  transactions(query: PageQuery = {}): Observable<PageResponse<BankTransaction>> {
    return this.http.get<PageResponse<BankTransaction>>(`${API}/bank-transactions`, { params: toHttpParams(query) });
  }
}
