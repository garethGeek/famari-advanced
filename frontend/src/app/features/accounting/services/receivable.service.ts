import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { CustomerInvoice, ReceivableSummary } from '../models/accounting.models';

const API = `${environment.apiUrl}/accounting`;

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/receivables/invoices */
@Injectable({ providedIn: 'root' })
export class ReceivableService {
  private readonly http = inject(HttpClient);

  invoices(query: PageQuery = {}): Observable<PageResponse<CustomerInvoice>> {
    return this.http.get<PageResponse<CustomerInvoice>>(`${API}/receivables/invoices`, { params: toHttpParams(query) });
  }

  summary(): Observable<ReceivableSummary> {
    return data(this.http.get<ApiResponse<ReceivableSummary>>(`${API}/receivables/invoices/summary`));
  }
}
