import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { SparePartDto, SparePartRequest, SparePartStats, StockAdjustmentRequest } from '../models/spare-part.models';

/** /workshop/spare-parts */
@Injectable({ providedIn: 'root' })
export class SparePartService extends CrudService<SparePartDto, SparePartRequest> {
  protected readonly path = '/workshop/spare-parts';

  stats(): Observable<SparePartStats> {
    return this.http.get<ApiResponse<SparePartStats>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  adjustStock(id: number, body: StockAdjustmentRequest): Observable<ApiResponse<SparePartDto>> {
    return this.http.post<ApiResponse<SparePartDto>>(`${this.url}/${id}/adjust-stock`, body);
  }
}
