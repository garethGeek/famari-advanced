import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { MaintenanceRecordDto, MaintenanceRecordRequest, MaintenanceRecordStats } from '../models/maintenance-record.models';

/** /workshop/maintenance-records */
@Injectable({ providedIn: 'root' })
export class MaintenanceRecordService extends CrudService<MaintenanceRecordDto, MaintenanceRecordRequest> {
  protected readonly path = '/workshop/maintenance-records';

  stats(): Observable<MaintenanceRecordStats> {
    return this.http.get<ApiResponse<MaintenanceRecordStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  /** Records whose next service is today or later, soonest first. */
  upcoming(): Observable<MaintenanceRecordDto[]> {
    return this.http.get<ListResponse<MaintenanceRecordDto>>(`${this.url}/upcoming`).pipe(map((r) => r.data ?? []));
  }
}
