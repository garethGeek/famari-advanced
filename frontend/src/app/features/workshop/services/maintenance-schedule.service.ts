import { Injectable } from '@angular/core';
import { CrudService } from '../../../core/services/crud.service';
import {
  MaintenanceScheduleCreateRequest,
  MaintenanceScheduleDto,
  MaintenanceScheduleUpdateRequest,
} from '../models/maintenance-schedule.models';

/** /workshop/schedules (create takes MaintenanceScheduleCreateRequest, update the UpdateRequest with status). */
@Injectable({ providedIn: 'root' })
export class MaintenanceScheduleService extends CrudService<
  MaintenanceScheduleDto,
  MaintenanceScheduleCreateRequest | MaintenanceScheduleUpdateRequest
> {
  protected readonly path = '/workshop/schedules';
}
