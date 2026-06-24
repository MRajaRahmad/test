import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { BehaviorSubject, Observable, throwError, of } from 'rxjs';
import { tap, catchError, map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { LoginRequest, TokenResponse, UserDecoded } from '../models/auth.model';
import { jwtDecode } from 'jwt-decode';
import { ApiResponse } from '../models/api-response.model';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private user$ = new BehaviorSubject<UserDecoded | null>(this.decodeStoredToken());
  private readonly authUrl = `${environment.apiBaseUrl}/auth`;

  readonly isLoggedIn$: Observable<boolean> = this.user$.asObservable().pipe(
    map(user => !!user)
  );

  readonly currentUser$: Observable<UserDecoded | null> = this.user$.asObservable();

  constructor(private http: HttpClient, private router: Router) {}

  login(credentials: LoginRequest): Observable<ApiResponse<TokenResponse>> {
    return this.http.post<ApiResponse<TokenResponse>>(`${this.authUrl}/login`, credentials).pipe(
      tap(res => {
        if (res.success && res.data) {
          this.storeTokens(res.data);
          this.user$.next(this.decodeStoredToken());
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem(environment.tokenKey);
    localStorage.removeItem(environment.refreshKey);
    this.user$.next(null);
    this.router.navigate(['/login']);
  }

  refreshToken(): Observable<string> {
    const refreshToken = localStorage.getItem(environment.refreshKey);
    if (!refreshToken) {
      this.logout();
      return throwError(() => new Error('No refresh token available'));
    }

    return this.http.post<ApiResponse<TokenResponse>>(`${this.authUrl}/refresh`, { refreshToken }).pipe(
      tap(res => {
        if (res.success && res.data) {
          this.storeTokens(res.data);
          this.user$.next(this.decodeStoredToken());
        }
      }),
      map(res => res.data!.accessToken),
      catchError(err => {
        this.logout();
        return throwError(() => err);
      })
    );
  }

  getAccessToken(): string | null {
    return localStorage.getItem(environment.tokenKey);
  }

  hasRole(role: string): boolean {
    const user = this.user$.value;
    return user ? user.roles?.includes(role) : false;
  }

  private storeTokens(tokens: TokenResponse): void {
    localStorage.setItem(environment.tokenKey, tokens.accessToken);
    localStorage.setItem(environment.refreshKey, tokens.refreshToken);
  }

  private decodeStoredToken(): UserDecoded | null {
    const token = localStorage.getItem(environment.tokenKey);
    if (token) {
      try {
        const decoded = jwtDecode<UserDecoded>(token);
        if (decoded.exp && decoded.exp * 1000 < Date.now()) {
          return null; // Expired
        }
        return decoded;
      } catch (e) {
        return null;
      }
    }
    return null;
  }
}
