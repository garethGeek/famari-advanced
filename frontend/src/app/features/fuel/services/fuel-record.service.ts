import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { FuelRecord, FuelRecordRequest, FuelRecordSummary } from '../models/fuel-record.models';

/** /fuel/records */
@Injectable({ providedIn: 'root' })
export class FuelRecordService extends CrudService<FuelRecord, FuelRecordRequest> {
  protected readonly path = '/fuel/records';

  summary(): Observable<FuelRecordSummary> {
    return this.http.get<ApiResponse<FuelRecordSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }
}
