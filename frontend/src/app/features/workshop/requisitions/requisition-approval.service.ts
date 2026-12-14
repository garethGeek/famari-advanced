import { Injectable, inject } from '@angular/core';
import { ConfirmService } from '../../../core/services/confirm.service';
import { NotificationService } from '../../../core/services/notification.service';
import { RequisitionDto } from './requisition.models';
import { ApprovalLevel, RequisitionService } from './requisition.service';

/**
 * Approve / reject dialogs shared by the requisition detail and the approval queues
 * (PHP approve modal: optional remarks; reject modal: required reason).
 * Resolves with the updated requisition, or null when cancelled or failed.
 */
@Injectable({ providedIn: 'root' })
export class RequisitionApprovalService {
  private readonly requisitions = inject(RequisitionService);
  private readonly confirm = inject(ConfirmService);
  private readonly notify = inject(NotificationService);

  async approve(level: ApprovalLevel, req: RequisitionDto): Promise<RequisitionDto | null> {
    const remarks = await this.confirm.prompt({
      title: 'Approve Requisition',
      message: `Are you sure you want to approve ${req.requisitionNumber}?`,
      inputLabel: 'Remarks (Optional)',
      inputRequired: false,
      variant: 'success',
      confirmText: 'Approve',
    });
    if (remarks === null) {
      return null;
    }
    return this.call(() => this.requisitions.approve(level, req.id, remarks.trim() || null));
  }

  async reject(level: ApprovalLevel, req: RequisitionDto): Promise<RequisitionDto | null> {
    const remarks = await this.confirm.prompt({
      title: 'Reject Requisition',
      message: `Are you sure you want to reject ${req.requisitionNumber}?`,
      inputLabel: 'Reason for Rejection',
      inputRequired: true,
      variant: 'danger',
      confirmText: 'Reject',
    });
    if (remarks === null) {
      return null;
    }
    return this.call(() => this.requisitions.reject(level, req.id, remarks.trim()), true);
  }

  /** PHP flashed "success" for approvals and "warning" for rejections. */
  private call(request: () => ReturnType<RequisitionService['approve']>, rejection = false): Promise<RequisitionDto | null> {
    return new Promise((resolve) => {
      request().subscribe({
        next: (r) => {
          if (rejection) {
            this.notify.warning(r.description);
          } else {
            this.notify.success(r.description);
          }
          resolve(r.data);
        },
        error: (err) => {
          this.notify.httpError(err);
          resolve(null);
        },
      });
    });
  }
}
