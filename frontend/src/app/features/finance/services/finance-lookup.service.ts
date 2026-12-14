import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ListResponse, Lookup } from '../../../core/models/api.models';
import { toHttpParams } from '../../../core/utils/http-params';

/**
 * Trip and order dropdowns of the finance forms (GET /finance/lookups/...; the shared LookupService has none).
 * Defaults to completed records; pass includeId so an edit form keeps its current value.
 */
@Injectable({ providedIn: 'root' })
export class FinanceLookupService {
  private readonly http = inject(HttpClient);

  trips(includeId?: number | null): Observable<Lookup[]> {
    return this.get('/finance/lookups/trips', { includeId });
  }

  orders(includeId?: number | null): Observable<Lookup[]> {
    return this.get('/finance/lookups/orders', { includeId });
  }

  private get(path: string, params: object): Observable<Lookup[]> {
    return this.http
      .get<ListResponse<Lookup>>(`${environment.apiUrl}${path}`, { params: toHttpParams(params) })
      .pipe(map((r) => r.data ?? []));
  }
}
