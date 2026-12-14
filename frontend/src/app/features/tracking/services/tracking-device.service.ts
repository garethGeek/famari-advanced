import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ListResponse, Lookup } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { TrackingDevice, TrackingDeviceRequest } from '../models/tracking.models';

/** /tracking/devices CRUD, lookup and vehicles without a device. */
@Injectable({ providedIn: 'root' })
export class TrackingDeviceService extends CrudService<TrackingDevice, TrackingDeviceRequest> {
  protected readonly path = '/tracking/devices';

  /** Vehicles without a tracking device: {id, name: 'Make Model (Year)', code: registration}. */
  unassignedVehicles(): Observable<Lookup[]> {
    return this.http.get<ListResponse<Lookup>>(`${this.url}/unassigned-vehicles`).pipe(map((r) => r.data ?? []));
  }
}
