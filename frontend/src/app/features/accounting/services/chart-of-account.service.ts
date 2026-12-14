import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { ChartOfAccount, ChartOfAccountRequest, ChartOfAccountSummary } from '../models/accounting.models';

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/accounts */
@Injectable({ providedIn: 'root' })
export class ChartOfAccountService extends CrudService<ChartOfAccount, ChartOfAccountRequest> {
  protected readonly path = '/accounting/accounts';

  summary(): Observable<ChartOfAccountSummary> {
    return data(this.http.get<ApiResponse<ChartOfAccountSummary>>(`${this.url}/summary`));
  }
}
