import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { JournalEntry, JournalEntryRequest, JournalStats } from '../models/accounting.models';

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/journal-entries */
@Injectable({ providedIn: 'root' })
export class JournalEntryService extends CrudService<JournalEntry, JournalEntryRequest> {
  protected readonly path = '/accounting/journal-entries';

  stats(): Observable<JournalStats> {
    return data(this.http.get<ApiResponse<JournalStats>>(`${this.url}/stats`));
  }

  post(id: number): Observable<ApiResponse<JournalEntry>> {
    return this.http.post<ApiResponse<JournalEntry>>(`${this.url}/${id}/post`, {});
  }

  reverse(id: number, reason: string, reversalDate?: string): Observable<ApiResponse<JournalEntry>> {
    return this.http.post<ApiResponse<JournalEntry>>(`${this.url}/${id}/reverse`, { reason, reversalDate: reversalDate ?? null });
  }
}
