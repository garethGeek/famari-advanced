import { Injectable } from '@angular/core';
import { CrudService } from '../../../core/services/crud.service';
import { AuditLogDto } from '../models/admin.models';

/** Read-only: only list() and get() are used. */
@Injectable({ providedIn: 'root' })
export class AuditLogService extends CrudService<AuditLogDto, never> {
  protected readonly path = '/audit-logs';
}
