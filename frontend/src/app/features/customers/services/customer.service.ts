import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { CustomerDto, CustomerRequest, CustomerTripDto, CustomerTripStats } from '../models/customer.models';

/** /api/v1/customers (plus the customer's trips from /api/v1/trips). */
@Injectable({ providedIn: 'root' })
export class CustomerService extends CrudService<CustomerDto, CustomerRequest> {
  protected readonly path = '/customers';

  /** Latest trips of the customer, newest first. */
  recentTrips(customerId: number, size = 5): Observable<PageResponse<CustomerTripDto>> {
    return this.http.get<PageResponse<CustomerTripDto>>(`${environment.apiUrl}/trips`, {
      params: toHttpParams({ customerId, size, page: 0, sortBy: 'createdAt', direction: 'desc' }),
    });
  }

  /** Trip counts and revenue of the customer. */
  tripStats(customerId: number): Observable<CustomerTripStats> {
    return this.http
      .get<ApiResponse<CustomerTripStats>>(`${environment.apiUrl}/trips/stats`, { params: toHttpParams({ customerId }) })
      .pipe(map((r) => r.data));
  }
}
