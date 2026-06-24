import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private http = inject(HttpClient);

  private getFullUrl(path: string): string {
    const isAuth = path.startsWith('/auth');
    const version = isAuth ? '' : `/${environment.apiVersion}`;
    const cleanPath = path.startsWith('/') ? path : `/${path}`;
    return `${environment.apiBaseUrl}${version}${cleanPath}`;
  }

  private buildParams(paramsObj?: Record<string, any>): HttpParams {
    let params = new HttpParams();
    if (!paramsObj) return params;

    Object.keys(paramsObj).forEach(key => {
      const val = paramsObj[key];
      if (val !== null && val !== undefined && val !== '') {
        params = params.set(key, val.toString());
      }
    });

    return params;
  }

  get<T>(path: string, paramsObj?: Record<string, any>): Observable<T> {
    const options = { params: this.buildParams(paramsObj) };
    return this.http.get<ApiResponse<T>>(this.getFullUrl(path), options).pipe(
      map(response => response.data)
    );
  }

  getFull<T>(path: string, paramsObj?: Record<string, any>): Observable<ApiResponse<T>> {
    const options = { params: this.buildParams(paramsObj) };
    return this.http.get<ApiResponse<T>>(this.getFullUrl(path), options);
  }

  post<T>(path: string, body: any): Observable<T> {
    return this.http.post<ApiResponse<T>>(this.getFullUrl(path), body).pipe(
      map(response => response.data)
    );
  }

  postFull<T>(path: string, body: any): Observable<ApiResponse<T>> {
    return this.http.post<ApiResponse<T>>(this.getFullUrl(path), body);
  }

  put<T>(path: string, body: any): Observable<T> {
    return this.http.put<ApiResponse<T>>(this.getFullUrl(path), body).pipe(
      map(response => response.data)
    );
  }

  patch<T>(path: string, body?: any): Observable<T> {
    return this.http.patch<ApiResponse<T>>(this.getFullUrl(path), body || {}).pipe(
      map(response => response.data)
    );
  }

  delete<T>(path: string): Observable<T> {
    return this.http.delete<ApiResponse<T>>(this.getFullUrl(path)).pipe(
      map(response => response.data)
    );
  }
}
