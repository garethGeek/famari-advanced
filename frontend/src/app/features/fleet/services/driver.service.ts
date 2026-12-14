import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { Driver, DriverCreateRequest, DriverEmployee, DriverStats, DriverUpdateRequest } from '../models/driver.models';

/** /fleet/drivers (list, stats, lookup, detail with trips, staff/external create, update, delete). */
@Injectable({ providedIn: 'root' })
export class DriverService extends CrudService<Driver, DriverCreateRequest | DriverUpdateRequest> {
  protected readonly path = '/fleet/drivers';

  stats(): Observable<DriverStats> {
    return this.http.get<ApiResponse<DriverStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  /** Active employees that are not drivers yet. */
  availableEmployees(): Observable<DriverEmployee[]> {
    return this.http.get<ListResponse<DriverEmployee>>(`${this.url}/available-employees`).pipe(map((r) => r.data ?? []));
  }
}
