import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../../core/models/api.models';
import { SmsApiSettingsRequest, SmsNotificationType, SmsResultDto, SmsSettingsDto, TestSmsRequest } from '../models/sms-settings.models';

/**
 * /settings/sms (notification-module SmsSettingsController).
 * test() and balance() answer HTTP 200 with status=false when the gateway fails: check r.status.
 */
@Injectable({ providedIn: 'root' })
export class SmsSettingsService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/settings/sms`;

  get(): Observable<SmsSettingsDto> {
    return this.http.get<ApiResponse<SmsSettingsDto>>(this.url).pipe(map((r) => r.data));
  }

  updateApi(body: SmsApiSettingsRequest): Observable<ApiResponse<SmsSettingsDto>> {
    return this.http.put<ApiResponse<SmsSettingsDto>>(`${this.url}/api`, body);
  }

  updateNotifications(notifications: Partial<Record<SmsNotificationType, boolean>>): Observable<ApiResponse<SmsSettingsDto>> {
    return this.http.put<ApiResponse<SmsSettingsDto>>(`${this.url}/notifications`, { notifications });
  }

  updateTemplates(templates: Partial<Record<SmsNotificationType, string>>): Observable<ApiResponse<SmsSettingsDto>> {
    return this.http.put<ApiResponse<SmsSettingsDto>>(`${this.url}/templates`, { templates });
  }

  test(body: TestSmsRequest): Observable<ApiResponse<SmsResultDto>> {
    return this.http.post<ApiResponse<SmsResultDto>>(`${this.url}/test`, body);
  }

  balance(): Observable<ApiResponse<SmsResultDto>> {
    return this.http.get<ApiResponse<SmsResultDto>>(`${this.url}/balance`);
  }
}
