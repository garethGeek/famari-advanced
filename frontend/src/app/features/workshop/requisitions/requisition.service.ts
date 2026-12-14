import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { toHttpParams } from '../../../core/utils/http-params';
import { RequisitionDto, RequisitionInventoryOption, RequisitionRequest } from './requisition.models';

export type ApprovalLevel = 'manager' | 'head';

/** /workshop/requisitions: CRUD, approval queues and the approval workflow. */
@Injectable({ providedIn: 'root' })
export class RequisitionService extends CrudService<RequisitionDto, RequisitionRequest> {
  protected readonly path = '/workshop/requisitions';

  queue(level: ApprovalLevel, query: PageQuery = {}): Observable<PageResponse<RequisitionDto>> {
    return this.http.get<PageResponse<RequisitionDto>>(`${this.url}/${level}-queue`, { params: toHttpParams(query) });
  }

  inventoryItems(): Observable<RequisitionInventoryOption[]> {
    return this.http.get<ListResponse<RequisitionInventoryOption>>(`${this.url}/inventory-items`).pipe(map((r) => r.data ?? []));
  }

  submit(id: number): Observable<ApiResponse<RequisitionDto>> {
    return this.http.patch<ApiResponse<RequisitionDto>>(`${this.url}/${id}/submit`, {});
  }

  approve(level: ApprovalLevel, id: number, remarks: string | null): Observable<ApiResponse<RequisitionDto>> {
    return this.http.patch<ApiResponse<RequisitionDto>>(`${this.url}/${id}/approve-by-${level}`, { remarks });
  }

  reject(level: ApprovalLevel, id: number, remarks: string): Observable<ApiResponse<RequisitionDto>> {
    return this.http.patch<ApiResponse<RequisitionDto>>(`${this.url}/${id}/reject-by-${level}`, { remarks });
  }

  complete(id: number): Observable<ApiResponse<RequisitionDto>> {
    return this.http.patch<ApiResponse<RequisitionDto>>(`${this.url}/${id}/complete`, {});
  }
}
