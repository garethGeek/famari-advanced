import { NotificationService } from '../../../core/services/notification.service';

/**
 * Toast for a successful workflow call. The API reports partial outcomes in the message (as the PHP flash
 * "warning"/"info" did): an SMS that failed, or parts sent to a purchase order instead of being allocated.
 */
export function notifyWorkflow(notify: NotificationService, message: string): void {
  if (/failed/i.test(message)) {
    notify.warning(message);
  } else if (/insufficient stock/i.test(message)) {
    notify.info(message);
  } else {
    notify.success(message);
  }
}
