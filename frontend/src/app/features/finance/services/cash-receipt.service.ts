import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { CashReceipt, CashReceiptRequest, CashReceiptSummary } from '../models/cash-receipt.models';

@Injectable({ providedIn: 'root' })
export class CashReceiptService extends CrudService<CashReceipt, CashReceiptRequest> {
  protected readonly path = '/finance/cash-receipts';

  summary(): Observable<CashReceiptSummary> {
    return this.http.get<ApiResponse<CashReceiptSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }
}
