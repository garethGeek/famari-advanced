import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { DashboardSummary, RecentActivity, UpcomingMaintenance, VehicleActivity } from '../models/dashboard.models';

/** GET /dashboard (KPIs) and its three lists; the page loads them in parallel. */
@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/dashboard`;

  summary(): Observable<DashboardSummary> {
    return this.http.get<ApiResponse<DashboardSummary>>(this.base).pipe(map((r) => r.data));
  }

  vehicleActivities(): Observable<VehicleActivity[]> {
    return this.http.get<ListResponse<VehicleActivity>>(`${this.base}/vehicle-activities`).pipe(map((r) => r.data ?? []));
  }

  recentActivities(): Observable<RecentActivity[]> {
    return this.http.get<ListResponse<RecentActivity>>(`${this.base}/recent-activities`).pipe(map((r) => r.data ?? []));
  }

  upcomingMaintenance(): Observable<UpcomingMaintenance[]> {
    return this.http.get<ListResponse<UpcomingMaintenance>>(`${this.base}/upcoming-maintenance`).pipe(map((r) => r.data ?? []));
  }
}
