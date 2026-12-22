import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

/** Only decides which screen to show. The API checks every request itself. */
export const claimantGuard: CanActivateFn = () => requireUser(false);

export const staffGuard: CanActivateFn = () => requireUser(true);

function requireUser(staff: boolean) {
  const session = inject(AuthService).session();
  const router = inject(Router);
  if (!session) {
    return router.parseUrl('/login');
  }
  return session.staff === staff || router.parseUrl(session.staff ? '/staff' : '/claims');
}
