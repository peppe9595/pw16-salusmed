import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';
import { Ruolo } from './models';

export const authGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.autenticato()) {
    return router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  }
  const ruoli = route.data?.['ruoli'] as Ruolo[] | undefined;
  if (ruoli && !auth.haRuolo(...ruoli)) {
    return router.createUrlTree([auth.homePerRuolo()]);
  }
  return true;
};
