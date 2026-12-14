import { Injectable } from '@angular/core';
import { CrudService } from '../../../core/services/crud.service';
import { SupplierDto, SupplierRequest } from '../models/inventory.models';

/** /inventory/suppliers (list, lookup, CRUD). */
@Injectable({ providedIn: 'root' })
export class SupplierService extends CrudService<SupplierDto, SupplierRequest> {
  protected readonly path = '/inventory/suppliers';
}
