import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { ApiResponse, ListResponse } from '../../../core/models/api.models';
import { CrudService } from '../../../core/services/crud.service';
import { InventoryItemDto, InventoryItemRequest, InventoryStatsDto } from '../models/inventory.models';

/** /inventory/items (list, lookup, stats, categories, CRUD). */
@Injectable({ providedIn: 'root' })
export class InventoryItemService extends CrudService<InventoryItemDto, InventoryItemRequest> {
  protected readonly path = '/inventory/items';

  stats(): Observable<InventoryStatsDto> {
    return this.http.get<ApiResponse<InventoryStatsDto>>(`${this.url}/stats`).pipe(map((r) => r.data));
  }

  categories(): Observable<string[]> {
    return this.http.get<ListResponse<string>>(`${this.url}/categories`).pipe(map((r) => r.data ?? []));
  }
}
