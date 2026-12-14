import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { PayableSummary, SupplierBill, SupplierPayment, SupplierPaymentRequest } from '../models/accounting.models';

const API = `${environment.apiUrl}/accounting`;

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/payables/bills and /accounting/payables/payments */
@Injectable({ providedIn: 'root' })
export class PayableService {
  private readonly http = inject(HttpClient);

  bills(query: PageQuery = {}): Observable<PageResponse<SupplierBill>> {
    return this.http.get<PageResponse<SupplierBill>>(`${API}/payables/bills`, { params: toHttpParams(query) });
  }

  summary(): Observable<PayableSummary> {
    return data(this.http.get<ApiResponse<PayableSummary>>(`${API}/payables/bills/summary`));
  }

  recordPayment(body: SupplierPaymentRequest): Observable<ApiResponse<SupplierPayment>> {
    return this.http.post<ApiResponse<SupplierPayment>>(`${API}/payables/payments`, body);
  }
}
