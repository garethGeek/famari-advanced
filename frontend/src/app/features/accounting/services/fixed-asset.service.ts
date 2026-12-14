import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { FixedAsset, FixedAssetSummary } from '../models/accounting.models';

function data<T>(obs: Observable<ApiResponse<T>>): Observable<T> {
  return obs.pipe(map((r) => r.data));
}

/** /accounting/fixed-assets */
@Injectable({ providedIn: 'root' })
export class FixedAssetService extends CrudService<FixedAsset> {
  protected readonly path = '/accounting/fixed-assets';

  summary(): Observable<FixedAssetSummary> {
    return data(this.http.get<ApiResponse<FixedAssetSummary>>(`${this.url}/summary`));
  }
}
