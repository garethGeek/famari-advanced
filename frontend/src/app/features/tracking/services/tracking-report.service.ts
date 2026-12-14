import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';
import { ReportQuery, TrackingFuelReport, TrackingSummaryReport } from '../models/tracking.models';

/** GET /tracking/reports/summary and /tracking/reports/fuel. */
@Injectable({ providedIn: 'root' })
export class TrackingReportService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/tracking/reports`;

  summary(query: ReportQuery): Observable<TrackingSummaryReport> {
    return this.http
      .get<ApiResponse<TrackingSummaryReport>>(`${this.url}/summary`, { params: toHttpParams(query) })
      .pipe(map((r) => r.data));
  }

  fuel(query: ReportQuery): Observable<TrackingFuelReport> {
    return this.http
      .get<ApiResponse<TrackingFuelReport>>(`${this.url}/fuel`, { params: toHttpParams(query) })
      .pipe(map((r) => r.data));
  }
}
