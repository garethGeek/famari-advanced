import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { Vehicle, VehicleCreateRequest, VehicleRequest } from '../models/vehicle.models';

/** /fleet/vehicles (list, lookup, detail with statistics, create with optional trailer, update, delete). */
@Injectable({ providedIn: 'root' })
export class VehicleService extends CrudService<Vehicle, VehicleRequest> {
  protected readonly path = '/fleet/vehicles';

  /** Creates the vehicle and, when registerTrailer is set, its trailer. */
  createWithTrailer(body: VehicleCreateRequest): Observable<ApiResponse<Vehicle>> {
    return this.http.post<ApiResponse<Vehicle>>(this.url, body);
  }
}
