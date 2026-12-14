import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { Invoice, InvoicePaymentRequest, InvoiceRequest, InvoiceSummary } from '../models/invoice.models';

@Injectable({ providedIn: 'root' })
export class FinanceInvoiceService extends CrudService<Invoice, InvoiceRequest> {
  protected readonly path = '/finance/invoices';

  summary(): Observable<InvoiceSummary> {
    return this.http.get<ApiResponse<InvoiceSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }

  recordPayment(id: number, body: InvoicePaymentRequest): Observable<ApiResponse<Invoice>> {
    return this.http.post<ApiResponse<Invoice>>(`${this.url}/${id}/payment`, body);
  }
}
