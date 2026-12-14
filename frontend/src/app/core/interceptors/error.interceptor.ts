import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { ResponseCode } from '../models/api.models';
import { NotificationService } from '../services/notification.service';
import { apiError, errorMessage } from '../utils/error.utils';

/**
 * Shows a toast for errors that no screen handles itself: no connection, 403 and 5xx.
 * Screens show 400/404/409/422 messages with NotificationService.httpError(), which skips these statuses.
 */
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const notify = inject(NotificationService);
  const router = inject(Router);
  return next(req).pipe(
    catchError((err: unknown) => {
      if (err instanceof HttpErrorResponse) {
        const body = apiError(err);
        if (err.status === 403 && body?.code === ResponseCode.EMAIL_NOT_VERIFIED) {
          router.navigate(['/verify-notice']);
        } else if (err.status === 403 && body?.code === ResponseCode.PASSWORD_CHANGE_REQUIRED) {
          router.navigate(['/profile'], { queryParams: { changePassword: 1 } });
        } else if (err.status === 0 || err.status === 403 || err.status >= 500) {
          notify.error(errorMessage(err));
        }
      }
      return throwError(() => err);
    }),
  );
};
