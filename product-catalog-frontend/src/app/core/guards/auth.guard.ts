import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { take, map } from 'rxjs/operators';

export const authGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  
  return auth.isLoggedIn$.pipe(
    take(1),
    map(loggedIn => loggedIn || router.createUrlTree(['/login'], {
      queryParams: { returnUrl: state.url }
    }))
  );
};
