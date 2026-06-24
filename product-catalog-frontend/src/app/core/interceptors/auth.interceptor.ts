import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { environment } from '../../../environments/environment';
import { catchError, switchMap, throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const isApiUrl = req.url.startsWith(environment.apiBaseUrl);
  const isPublicUrl = req.url.includes('/auth/login') || req.url.includes('/auth/register');
  const isRefreshUrl = req.url.includes('/auth/refresh');

  let requestToForward = req;

  if (isApiUrl && !isPublicUrl) {
    const token = authService.getAccessToken();
    if (token) {
      requestToForward = req.clone({
        setHeaders: { Authorization: `Bearer ${token}` }
      });
    }
  }

  return next(requestToForward).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !isRefreshUrl) {
        return authService.refreshToken().pipe(
          switchMap(newToken => {
            const newRequest = req.clone({
              setHeaders: { Authorization: `Bearer ${newToken}` }
            });
            return next(newRequest);
          }),
          catchError(refreshError => {
            authService.logout();
            return throwError(() => refreshError);
          })
        );
      }
      return throwError(() => error);
    })
  );
};
