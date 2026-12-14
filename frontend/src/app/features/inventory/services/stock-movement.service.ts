import { Injectable } from '@angular/core';
import { CrudService } from '../../../core/services/crud.service';
import { StockMovementDto, StockMovementRequest } from '../models/inventory.models';

/**
 * /inventory/movements: list, get and create only. Movements are a ledger and cannot be
 * edited or deleted (the backend has no PUT/DELETE); correct mistakes with an adjustment.
 */
@Injectable({ providedIn: 'root' })
export class StockMovementService extends CrudService<StockMovementDto, StockMovementRequest> {
  protected readonly path = '/inventory/movements';
}
