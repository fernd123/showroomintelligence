import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';
import { Role } from '../models/auth.models';

/** Guard funcional: exige sesión activa; si no, redirige al login. */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isAuthenticated()) {
    return true;
  }
  return router.createUrlTree(['/login']);
};

/** Guard de rol: protege rutas reservadas (p. ej. Equipo solo ADMIN). */
export const roleGuard = (...roles: Role[]): CanActivateFn => {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (auth.isAuthenticated() && auth.hasAnyRole(...roles)) {
      return true;
    }
    return router.createUrlTree(['/']);
  };
};
