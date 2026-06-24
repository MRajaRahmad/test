import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, retry, timer, throwError } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const snackBar = inject(MatSnackBar);

  return next(req).pipe(
    retry({
      count: 2,
      delay: (error: HttpErrorResponse, retryCount: number) => {
        if (error.status === 0 || error.status === 503) {
          return timer(1000 * retryCount);
        }
        return throwError(() => error);
      }
    }),
    catchError((err: HttpErrorResponse) => {
      if (err.status === 0) {
        snackBar.open('Tidak ada koneksi', 'Tutup', { duration: 0 });
      } else if (err.status === 403) {
        snackBar.open('Akses ditolak', 'Tutup', { duration: 3000 });
        router.navigate(['/forbidden']);
      } else if (err.status === 409 || err.status === 422) {
        snackBar.open(err.error?.message || 'Terjadi kesalahan validasi', 'Tutup', { duration: 3000 });
      } else if (err.status === 500) {
        snackBar.open('Server bermasalah', 'Tutup', { duration: 3000 });
      }

      return throwError(() => err);
    })
  );
};
