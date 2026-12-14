import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Signed-in users only. Unverified users go to /verify-notice; users who must change their password go to /profile. */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const user = auth.user();
  if (!user) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }
  if (!user.emailVerified) {
    return router.createUrlTree(['/verify-notice']);
  }
  if (user.mustChangePassword && !state.url.startsWith('/profile')) {
    return router.createUrlTree(['/profile'], { queryParams: { changePassword: 1 } });
  }
  return true;
};

/** Signed-in users, verified or not (verify-notice page). */
export const signedInGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() ? true : inject(Router).createUrlTree(['/login']);
};

/** Guests only (login, register...): signed-in users go to the dashboard. */
export const guestGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.isLoggedIn() ? inject(Router).createUrlTree(['/dashboard']) : true;
};

/**
 * Role check for a route: data: { roles: ['super_admin', 'admin'] }.
 * Used only for the admin area, as in the PHP app. Permissions are not enforced yet.
 */
export const roleGuard: CanActivateFn = (route) => {
  const roles = (route.data['roles'] as string[] | undefined) ?? [];
  const auth = inject(AuthService);
  if (roles.length === 0 || auth.hasRole(...roles)) {
    return true;
  }
  return inject(Router).createUrlTree(['/forbidden']);
};
