import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { Employee, EmployeeAttendanceSummary, EmployeeRequest, EmployeeStats, NextEmployeeNumber } from '../models/hr.models';

/** /api/v1/hr/employees */
@Injectable({ providedIn: 'root' })
export class EmployeeService extends CrudService<Employee, EmployeeRequest> {
  protected readonly path = '/hr/employees';

  stats(): Observable<EmployeeStats> {
    return this.http.get<ApiResponse<EmployeeStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  departments(): Observable<string[]> {
    return this.http.get<ListResponse<string>>(`${this.url}/departments`).pipe(map((r) => r.data ?? []));
  }

  nextNumber(): Observable<NextEmployeeNumber> {
    return this.http.get<ApiResponse<NextEmployeeNumber>>(`${this.url}/next-number`).pipe(map((r) => r.data));
  }

  attendanceSummary(id: number | string, startDate?: string, endDate?: string): Observable<EmployeeAttendanceSummary> {
    return this.http
      .get<ApiResponse<EmployeeAttendanceSummary>>(`${this.url}/${id}/attendance-summary`, { params: toHttpParams({ startDate, endDate }) })
      .pipe(map((r) => r.data));
  }
}
