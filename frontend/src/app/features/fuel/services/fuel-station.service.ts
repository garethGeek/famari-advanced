import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { FuelStation, FuelStationRequest, FuelStationSummary } from '../models/fuel-station.models';

/** /fuel/stations */
@Injectable({ providedIn: 'root' })
export class FuelStationService extends CrudService<FuelStation, FuelStationRequest> {
  protected readonly path = '/fuel/stations';

  summary(): Observable<FuelStationSummary> {
    return this.http.get<ApiResponse<FuelStationSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }
}
