import { Injectable } from '@angular/core';
import { CrudService } from '../../../core/services/crud.service';
import { FuelSensor, FuelSensorRequest } from '../models/tracking.models';

/** /tracking/fuel-sensors CRUD. */
@Injectable({ providedIn: 'root' })
export class FuelSensorService extends CrudService<FuelSensor, FuelSensorRequest> {
  protected readonly path = '/tracking/fuel-sensors';
}
