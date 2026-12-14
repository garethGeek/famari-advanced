import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { Expense, ExpenseRequest, ExpenseSummary } from '../models/expense.models';

@Injectable({ providedIn: 'root' })
export class ExpenseService extends CrudService<Expense, ExpenseRequest> {
  protected readonly path = '/finance/expenses';

  summary(): Observable<ExpenseSummary> {
    return this.http.get<ApiResponse<ExpenseSummary>>(`${this.url}/summary`).pipe(map((r) => r.data));
  }
}
