import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { shareReplay } from 'rxjs/operators';
import { ApiService } from '../../../core/services/api.service';
import { Category } from '../../../core/models/product.model';

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private api = inject(ApiService);
  private categories$?: Observable<Category[]>;

  getAll(): Observable<Category[]> {
    if (!this.categories$) {
      this.categories$ = this.api.get<Category[]>('/categories').pipe(
        shareReplay(1)
      );
    }
    return this.categories$;
  }
}
