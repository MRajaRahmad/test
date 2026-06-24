import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { ApiService } from '../../../core/services/api.service';
import { Product } from '../../../core/models/product.model';
import { PageResponse } from '../../../core/models/api-response.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private api = inject(ApiService);

  getAll(page: number, size: number, sortBy: string, dir: string): Observable<PageResponse<Product>> {
    return this.api.get<PageResponse<Product>>('/products', { page, size, sortBy, dir });
  }

  getById(id: number): Observable<Product> {
    return this.api.get<Product>(`/products/${id}`);
  }

  search(filter: Record<string, any>, page: number, size: number): Observable<PageResponse<Product>> {
    const params = {
      keyword: filter['keyword'] || '',
      categoryId: filter['categoryId'] || '',
      minPrice: filter['minPrice'] || '',
      maxPrice: filter['maxPrice'] || ''
    };
    return this.api.get<Product[]>('/products/search', params).pipe(
      map(list => {
        const totalElements = list.length;
        const totalPages = Math.ceil(totalElements / size) || 1;
        const start = page * size;
        const end = start + size;
        const paginatedContent = list.slice(start, end);
        return {
          content: paginatedContent,
          page,
          size,
          totalElements,
          totalPages,
          first: page === 0,
          last: page >= totalPages - 1
        };
      })
    );
  }

  create(data: any): Observable<Product> {
    return this.api.post<Product>('/products', data);
  }

  update(id: number, data: any): Observable<Product> {
    return this.api.put<Product>(`/products/${id}`, data);
  }

  partialUpdate(id: number, data: any): Observable<Product> {
    return this.api.patch<Product>(`/products/${id}`, data);
  }

  delete(id: number): Observable<void> {
    return this.api.delete<void>(`/products/${id}`);
  }
}
