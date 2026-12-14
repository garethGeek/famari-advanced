import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, PageQuery } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { VehicleTrip, VehicleTripDetail, VehicleTripRequest, VehicleTripSummary } from '../models/tracking.models';

/** /tracking/trips: list, summary, detail with GPS route, create, delete. */
@Injectable({ providedIn: 'root' })
export class VehicleTripService extends CrudService<VehicleTrip, VehicleTripRequest> {
  protected readonly path = '/tracking/trips';

  /** Totals for the same filters as the list (paging keys are ignored by the API). */
  summary(query: PageQuery): Observable<VehicleTripSummary> {
    return this.http
      .get<ApiResponse<VehicleTripSummary>>(`${this.url}/summary`, { params: toHttpParams(query) })
      .pipe(map((r) => r.data));
  }

  detail(id: number | string): Observable<VehicleTripDetail> {
    return this.http.get<ApiResponse<VehicleTripDetail>>(`${this.url}/${id}`).pipe(map((r) => r.data));
  }
}
