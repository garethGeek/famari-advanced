import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { PermissionGroupDto, RoleDto } from '../models/admin.models';

@Injectable({ providedIn: 'root' })
export class RoleService {
  private readonly http = inject(HttpClient);
  private readonly url = environment.apiUrl;

  roles(): Observable<RoleDto[]> {
    return this.http.get<ListResponse<RoleDto>>(`${this.url}/roles`).pipe(map((r) => r.data));
  }

  role(id: number): Observable<RoleDto> {
    return this.http.get<ApiResponse<RoleDto>>(`${this.url}/roles/${id}`).pipe(map((r) => r.data));
  }

  permissions(): Observable<PermissionGroupDto[]> {
    return this.http.get<ListResponse<PermissionGroupDto>>(`${this.url}/permissions`).pipe(map((r) => r.data));
  }
}
