import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { PaymentRequest } from '../models/finance-common.models';
import { Revenue, RevenueRequest, RevenueSummary } from '../models/revenue.models';

@Injectable({ providedIn: 'root' })
export class RevenueService extends CrudService<Revenue, RevenueRequest> {
  protected readonly path = '/finance/revenue';

  summary(): Observable<RevenueSummary> {
    return this.http.get<ApiResponse<RevenueSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }

  recordPayment(id: number, body: PaymentRequest): Observable<ApiResponse<Revenue>> {
    return this.http.post<ApiResponse<Revenue>>(`${this.url}/${id}/payment`, body);
  }
}
