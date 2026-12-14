import { HttpClient } from '@angular/common/http';
import { inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse, ListResponse, Lookup, PageQuery, PageResponse } from '../models/api.models';
import { toHttpParams } from '../utils/http-params';

/**
 * Base class for feature services that talk to a standard CRUD endpoint:
 *   GET {path}?page&size&...   -> PageResponse<TDto>
 *   GET {path}/{id}            -> ApiResponse<TDto>
 *   POST {path}                -> ApiResponse<TDto>
 *   PUT {path}/{id}            -> ApiResponse<TDto>
 *   DELETE {path}/{id}         -> ApiResponse<void>
 *   GET {path}/lookup          -> ListResponse<Lookup>
 *
 * Example:
 *   @Injectable({ providedIn: 'root' })
 *   export class VehicleService extends CrudService<Vehicle, VehicleRequest> {
 *     protected readonly path = '/fleet/vehicles';
 *   }
 */
export abstract class CrudService<TDto, TRequest = Partial<TDto>> {
  protected readonly http = inject(HttpClient);
  protected abstract readonly path: string;

  protected get url(): string {
    return `${environment.apiUrl}${this.path}`;
  }

  list(query: PageQuery = {}): Observable<PageResponse<TDto>> {
    return this.http.get<PageResponse<TDto>>(this.url, { params: toHttpParams(query) });
  }

  get(id: number | string): Observable<TDto> {
    return this.http.get<ApiResponse<TDto>>(`${this.url}/${id}`).pipe(map((r) => r.data));
  }

  create(body: TRequest): Observable<ApiResponse<TDto>> {
    return this.http.post<ApiResponse<TDto>>(this.url, body);
  }

  update(id: number | string, body: TRequest): Observable<ApiResponse<TDto>> {
    return this.http.put<ApiResponse<TDto>>(`${this.url}/${id}`, body);
  }

  delete(id: number | string): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.url}/${id}`);
  }

  lookup(query: PageQuery = {}): Observable<Lookup[]> {
    return this.http
      .get<ListResponse<Lookup>>(`${this.url}/lookup`, { params: toHttpParams(query) })
      .pipe(map((r) => r.data));
  }
}
