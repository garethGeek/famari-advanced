import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, PageQuery, PageResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { TrackingDashboard, VehicleTrackingStatus } from '../models/tracking.models';

/** GET /tracking/dashboard and /tracking/dashboard/vehicles. */
@Injectable({ providedIn: 'root' })
export class TrackingDashboardService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tracking/dashboard`;

  dashboard(): Observable<TrackingDashboard> {
    return this.http.get<ApiResponse<TrackingDashboard>>(this.url).pipe(map((r) => r.data));
  }

  vehicles(query: PageQuery): Observable<PageResponse<VehicleTrackingStatus>> {
    return this.http.get<PageResponse<VehicleTrackingStatus>>(`${this.url}/vehicles`, { params: toHttpParams(query) });
  }
}
