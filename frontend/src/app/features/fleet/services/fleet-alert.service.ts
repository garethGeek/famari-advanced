import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { LicenseExpiryAlert } from '../models/driver.models';

/** /fleet/alerts */
@Injectable({ providedIn: 'root' })
export class FleetAlertService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/fleet/alerts`;

  /** Drivers whose licence expires within the next `days` days (expired included). */
  licenseExpiry(days = 30): Observable<LicenseExpiryAlert> {
    return this.http
      .get<ApiResponse<LicenseExpiryAlert>>(`${this.url}/license-expiry`, { params: { days } })
      .pipe(map((r) => r.data));
  }
}
