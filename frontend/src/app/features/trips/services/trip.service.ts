import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { TripCreateRequest, TripDto, TripStats, TripUpdateRequest } from '../models/trip.models';

/** /api/v1/trips */
@Injectable({ providedIn: 'root' })
export class TripService extends CrudService<TripDto, TripCreateRequest | TripUpdateRequest> {
  protected readonly path = '/trips';

  /** Trips in progress. */
  active(): Observable<TripDto[]> {
    return this.http.get<ListResponse<TripDto>>(`${this.url}/active`).pipe(map((r) => r.data ?? []));
  }

  /** Counts per status and totals; customerId limits them to one customer. */
  stats(customerId?: number | null): Observable<TripStats> {
    return this.http
      .get<ApiResponse<TripStats>>(`${this.url}/stats`, { params: toHttpParams({ customerId }) })
      .pipe(map((r) => r.data));
  }
}
