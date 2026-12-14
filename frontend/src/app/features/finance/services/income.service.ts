import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { PaymentRequest } from '../models/finance-common.models';
import { Income, IncomeRequest, IncomeSummary } from '../models/income.models';

@Injectable({ providedIn: 'root' })
export class IncomeService extends CrudService<Income, IncomeRequest> {
  protected readonly path = '/finance/income';

  summary(): Observable<IncomeSummary> {
    return this.http.get<ApiResponse<IncomeSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }

  recordPayment(id: number, body: PaymentRequest): Observable<ApiResponse<Income>> {
    return this.http.post<ApiResponse<Income>>(`${this.url}/${id}/payment`, body);
  }

  createNextOccurrence(id: number): Observable<ApiResponse<Income>> {
    return this.http.post<ApiResponse<Income>>(`${this.url}/${id}/next-occurrence`, {});
  }
}
