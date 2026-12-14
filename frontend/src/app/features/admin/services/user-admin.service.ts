import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { UserDto, UserRequest } from '../models/admin.models';

@Injectable({ providedIn: 'root' })
export class UserAdminService extends CrudService<UserDto, UserRequest> {
  protected readonly path = '/users';

  enable(id: number): Observable<ApiResponse<UserDto>> {
    return this.http.patch<ApiResponse<UserDto>>(`${this.url}/${id}/enable`, {});
  }

  disable(id: number): Observable<ApiResponse<UserDto>> {
    return this.http.patch<ApiResponse<UserDto>>(`${this.url}/${id}/disable`, {});
  }

  unlock(id: number): Observable<ApiResponse<UserDto>> {
    return this.http.patch<ApiResponse<UserDto>>(`${this.url}/${id}/unlock`, {});
  }
}
