import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { JobCardCompleteRequest, JobCardDefaults, JobCardDto, JobCardRequest } from './job-card.models';

/** /workshop/job-cards: CRUD, lookup and the status workflow. */
@Injectable({ providedIn: 'root' })
export class JobCardService extends CrudService<JobCardDto, JobCardRequest> {
  protected readonly path = '/workshop/job-cards';

  defaults(maintenanceRequestId: number | string): Observable<JobCardDefaults> {
    return this.http
      .get<ApiResponse<JobCardDefaults>>(`${this.url}/defaults`, { params: { maintenanceRequestId: String(maintenanceRequestId) } })
      .pipe(map((r) => r.data));
  }

  markInProgress(id: number): Observable<ApiResponse<JobCardDto>> {
    return this.http.patch<ApiResponse<JobCardDto>>(`${this.url}/${id}/mark-in-progress`, {});
  }

  markOnHold(id: number, reason: string | null): Observable<ApiResponse<JobCardDto>> {
    return this.http.patch<ApiResponse<JobCardDto>>(`${this.url}/${id}/mark-on-hold`, { reason });
  }

  markCompleted(id: number, body: JobCardCompleteRequest): Observable<ApiResponse<JobCardDto>> {
    return this.http.patch<ApiResponse<JobCardDto>>(`${this.url}/${id}/mark-completed`, body);
  }
}
