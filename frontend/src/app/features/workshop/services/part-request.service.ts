import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { SparePartRequestDto } from '../models/maintenance-request.models';

/** /workshop/part-requests/{id}/approve | reject */
@Injectable({ providedIn: 'root' })
export class PartRequestService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/workshop/part-requests`;

  approve(id: number, notes?: string | null): Observable<ApiResponse<SparePartRequestDto>> {
    return this.http.post<ApiResponse<SparePartRequestDto>>(`${this.url}/${id}/approve`, { notes: notes || null });
  }

  reject(id: number, notes?: string | null): Observable<ApiResponse<SparePartRequestDto>> {
    return this.http.post<ApiResponse<SparePartRequestDto>>(`${this.url}/${id}/reject`, { notes: notes || null });
  }
}
