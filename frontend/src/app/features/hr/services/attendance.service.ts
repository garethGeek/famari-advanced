import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { Attendance, AttendanceExportRow, AttendanceFilter, AttendanceRequest, AttendanceStats } from '../models/hr.models';

/** /api/v1/hr/attendance */
@Injectable({ providedIn: 'root' })
export class AttendanceService extends CrudService<Attendance, AttendanceRequest> {
  protected readonly path = '/hr/attendance';

  stats(): Observable<AttendanceStats> {
    return this.http.get<ApiResponse<AttendanceStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  exportRows(filter: AttendanceFilter): Observable<AttendanceExportRow[]> {
    return this.http
      .get<ListResponse<AttendanceExportRow>>(`${this.url}/export`, { params: toHttpParams(filter) })
      .pipe(map((r) => r.data ?? []));
  }
}
