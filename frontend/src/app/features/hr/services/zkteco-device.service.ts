import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import {
  Attendance, AttendanceSyncRequest, AttendanceSyncResult, BiometricCredentials, BulkAttendanceSyncResult,
  ConnectionTestResult, DeviceHealthReport, DeviceInfo, DeviceLogClearResult, DeviceRealTimeStatus, DeviceStatistics,
  DeviceSyncStatus, SyncEmployees, UserImportResult, UserSyncResult, ZktecoDevice, ZktecoDeviceDetail, ZktecoDeviceRequest,
} from '../models/hr.models';

/** /api/v1/hr/zkteco-devices. Device errors answer 502 (shown by the error interceptor). */
@Injectable({ providedIn: 'root' })
export class ZktecoDeviceService extends CrudService<ZktecoDevice, ZktecoDeviceRequest> {
  protected readonly path = '/hr/zkteco-devices';

  all(): Observable<ZktecoDevice[]> {
    return this.http.get<ListResponse<ZktecoDevice>>(this.url).pipe(map((r) => r.data ?? []));
  }

  detail(id: number | string): Observable<ZktecoDeviceDetail> {
    return this.http.get<ApiResponse<ZktecoDeviceDetail>>(`${this.url}/${id}/detail`).pipe(map((r) => r.data));
  }

  attendance(id: number | string, query: PageQuery = {}): Observable<PageResponse<Attendance>> {
    return this.http.get<PageResponse<Attendance>>(`${this.url}/${id}/attendance`, { params: toHttpParams(query) });
  }

  toggleStatus(id: number): Observable<ApiResponse<ZktecoDevice>> {
    return this.http.post<ApiResponse<ZktecoDevice>>(`${this.url}/${id}/toggle-status`, {});
  }

  testConnection(id: number): Observable<ConnectionTestResult> {
    return this.http.post<ApiResponse<ConnectionTestResult>>(`${this.url}/${id}/test-connection`, {}).pipe(map((r) => r.data));
  }

  realTimeStatus(id: number): Observable<DeviceRealTimeStatus> {
    return this.http.get<ApiResponse<DeviceRealTimeStatus>>(`${this.url}/${id}/real-time-status`).pipe(map((r) => r.data));
  }

  info(id: number): Observable<DeviceInfo> {
    return this.http.get<ApiResponse<DeviceInfo>>(`${this.url}/${id}/info`).pipe(map((r) => r.data));
  }

  statistics(): Observable<DeviceStatistics> {
    return this.http.get<ApiResponse<DeviceStatistics>>(`${this.url}/statistics`).pipe(map((r) => r.data));
  }

  health(deviceId?: number): Observable<DeviceHealthReport> {
    return this.http
      .get<ApiResponse<DeviceHealthReport>>(`${this.url}/health`, { params: toHttpParams({ deviceId }) })
      .pipe(map((r) => r.data));
  }

  syncStatus(): Observable<DeviceSyncStatus[]> {
    return this.http.get<ListResponse<DeviceSyncStatus>>(`${this.url}/sync-status`).pipe(map((r) => r.data ?? []));
  }

  syncAttendance(id: number, body: AttendanceSyncRequest | null = null): Observable<AttendanceSyncResult> {
    return this.http.post<ApiResponse<AttendanceSyncResult>>(`${this.url}/${id}/sync-attendance`, body ?? {}).pipe(map((r) => r.data));
  }

  syncAll(): Observable<BulkAttendanceSyncResult> {
    return this.http.post<ApiResponse<BulkAttendanceSyncResult>>(`${this.url}/sync-all`, {}).pipe(map((r) => r.data));
  }

  clearDeviceLog(id: number): Observable<DeviceLogClearResult> {
    return this.http.post<ApiResponse<DeviceLogClearResult>>(`${this.url}/${id}/clear-attendance`, {}).pipe(map((r) => r.data));
  }

  employeesForSync(id: number): Observable<SyncEmployees> {
    return this.http.get<ApiResponse<SyncEmployees>>(`${this.url}/${id}/employees`).pipe(map((r) => r.data));
  }

  addEmployee(id: number, employeeId: number): Observable<UserSyncResult> {
    return this.http.post<ApiResponse<UserSyncResult>>(`${this.url}/${id}/add-employee`, { employeeId }).pipe(map((r) => r.data));
  }

  syncUsers(id: number): Observable<UserSyncResult> {
    return this.http.post<ApiResponse<UserSyncResult>>(`${this.url}/${id}/sync-users`, {}).pipe(map((r) => r.data));
  }

  importUsers(id: number): Observable<UserImportResult> {
    return this.http.post<ApiResponse<UserImportResult>>(`${this.url}/${id}/import-users`, {}).pipe(map((r) => r.data));
  }

  generateCredentials(employeeId: number): Observable<BiometricCredentials> {
    return this.http
      .post<ApiResponse<BiometricCredentials>>(`${this.url}/employees/${employeeId}/generate-credentials`, {})
      .pipe(map((r) => r.data));
  }
}
