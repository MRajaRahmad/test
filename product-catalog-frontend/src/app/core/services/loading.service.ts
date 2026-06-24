import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { map } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class LoadingService {
  private activeRequests = new BehaviorSubject<number>(0);

  isLoading$: Observable<boolean> = this.activeRequests.asObservable().pipe(
    map(count => count > 0)
  );

  get isLoading(): boolean {
    return this.activeRequests.value > 0;
  }

  increment(): void {
    this.activeRequests.next(this.activeRequests.value + 1);
  }

  decrement(): void {
    const current = this.activeRequests.value;
    if (current > 0) {
      this.activeRequests.next(current - 1);
    }
  }

  reset(): void {
    this.activeRequests.next(0);
  }
}
