import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { GpsHistory, GpsHistoryQuery, LivePosition } from '../models/tracking.models';

/** Live positions (GET /tracking/live) and GPS history (GET /tracking/history). */
@Injectable({ providedIn: 'root' })
export class LiveTrackingService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/tracking`;

  /** onlineOnly=false also returns offline devices with their last known position. */
  positions(onlineOnly: boolean, vehicleId?: number | null): Observable<LivePosition[]> {
    return this.http
      .get<ListResponse<LivePosition>>(`${this.base}/live`, { params: toHttpParams({ onlineOnly, vehicleId }) })
      .pipe(map((r) => r.data ?? []));
  }

  history(query: GpsHistoryQuery): Observable<GpsHistory> {
    return this.http
      .get<ApiResponse<GpsHistory>>(`${this.base}/history`, { params: toHttpParams(query) })
      .pipe(map((r) => r.data));
  }
}
