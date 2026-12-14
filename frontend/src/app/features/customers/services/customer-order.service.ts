import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { CustomerOrderDto, CustomerOrderRequest } from '../models/order.models';

/** /api/v1/orders */
@Injectable({ providedIn: 'root' })
export class CustomerOrderService extends CrudService<CustomerOrderDto, CustomerOrderRequest> {
  protected readonly path = '/orders';

  /** Orders being handled (confirmed or in progress). */
  active(): Observable<CustomerOrderDto[]> {
    return this.http.get<ListResponse<CustomerOrderDto>>(`${this.url}/active`).pipe(map((r) => r.data ?? []));
  }
}
