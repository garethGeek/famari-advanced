import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { PurchaseOrderAction, PurchaseOrderDto } from '../models/purchase-order.models';

/** /workshop/purchase-orders (read + workflow actions; orders are created by the parts approval). */
@Injectable({ providedIn: 'root' })
export class PurchaseOrderService extends CrudService<PurchaseOrderDto, never> {
  protected readonly path = '/workshop/purchase-orders';

  action(id: number, action: PurchaseOrderAction): Observable<ApiResponse<PurchaseOrderDto>> {
    return this.http.post<ApiResponse<PurchaseOrderDto>>(`${this.url}/${id}/${action}`, {});
  }
}
