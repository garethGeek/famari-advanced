import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { Budget, BudgetSummary } from '../models/accounting.models';

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/budgets */
@Injectable({ providedIn: 'root' })
export class BudgetService extends CrudService<Budget> {
  protected readonly path = '/accounting/budgets';

  summary(): Observable<BudgetSummary> {
    return data(this.http.get<ApiResponse<BudgetSummary>>(`${this.url}/summary`));
  }
}
