import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse, Lookup } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import {
  CompleteWorkRequest,
  DiagnosisRequest,
  MaintenanceRequestDto,
  MaintenanceRequestRequest,
  MaintenanceRequestStats,
  RequestPartsRequest,
} from '../models/maintenance-request.models';

/** /workshop/maintenance-requests and its workflow actions. */
@Injectable({ providedIn: 'root' })
export class MaintenanceRequestService extends CrudService<MaintenanceRequestDto, MaintenanceRequestRequest> {
  protected readonly path = '/workshop/maintenance-requests';

  stats(): Observable<MaintenanceRequestStats> {
    return this.http.get<ApiResponse<MaintenanceRequestStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  /** Employees who can be assigned (maintenance department, technicians, mechanics). */
  technicians(): Observable<Lookup[]> {
    return this.http.get<ListResponse<Lookup>>(`${this.url}/technicians`).pipe(map((r) => r.data ?? []));
  }

  assignTechnician(id: number, technicianId: number): Observable<ApiResponse<MaintenanceRequestDto>> {
    return this.http.post<ApiResponse<MaintenanceRequestDto>>(`${this.url}/${id}/assign-technician`, { technicianId });
  }

  diagnosis(id: number, body: DiagnosisRequest): Observable<ApiResponse<MaintenanceRequestDto>> {
    return this.http.post<ApiResponse<MaintenanceRequestDto>>(`${this.url}/${id}/diagnosis`, body);
  }

  requestParts(id: number, body: RequestPartsRequest): Observable<ApiResponse<MaintenanceRequestDto>> {
    return this.http.post<ApiResponse<MaintenanceRequestDto>>(`${this.url}/${id}/request-parts`, body);
  }

  complete(id: number, body: CompleteWorkRequest): Observable<ApiResponse<MaintenanceRequestDto>> {
    return this.http.post<ApiResponse<MaintenanceRequestDto>>(`${this.url}/${id}/complete`, body);
  }
}
