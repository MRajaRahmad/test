import { Component, OnInit, inject, DestroyRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { RouterLink } from '@angular/router';
import { BehaviorSubject, Observable, combineLatest, of } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap, tap, catchError, map, startWith, shareReplay } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service';
import { LoadingService } from '../../../../core/services/loading.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Product, Category } from '../../../../core/models/product.model';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatInputModule,
    MatSelectModule,
    MatButtonToggleModule,
    MatPaginatorModule,
    MatProgressBarModule,
    MatButtonModule,
    MatIconModule,
    MatSnackBarModule,
    RouterLink
  ],
  templateUrl: './product-list.component.html',
  styleUrls: ['./product-list.component.css']
})
export class ProductListComponent implements OnInit {
  private productSvc = inject(ProductService);
  private categorySvc = inject(CategoryService);
  loadingSvc = inject(LoadingService);
  authService = inject(AuthService);
  private destroyRef = inject(DestroyRef);
  private snackBar = inject(MatSnackBar);

  searchCtrl = new FormControl('', { nonNullable: true });
  categoryCtrl = new FormControl<number | null>(null);
  sortCtrl = new FormControl('id', { nonNullable: true });
  dirCtrl = new FormControl<'asc' | 'desc'>('asc', { nonNullable: true });
  page$ = new BehaviorSubject<number>(0);
  pageSize = 12;
  totalItems = 0;

  categories$: Observable<Category[]> = this.categorySvc.getAll().pipe(
    catchError(() => of([]))
  );

  products$!: Observable<Product[]>;
  products: Product[] = [];

  ngOnInit() {
    combineLatest([
      this.searchCtrl.valueChanges.pipe(startWith(''), debounceTime(400), distinctUntilChanged()),
      this.categoryCtrl.valueChanges.pipe(startWith(null), distinctUntilChanged()),
      this.sortCtrl.valueChanges.pipe(startWith('id'), distinctUntilChanged()),
      this.dirCtrl.valueChanges.pipe(startWith('asc' as const), distinctUntilChanged())
    ]).pipe(
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(() => {
      this.page$.next(0);
    });

    const filters$ = combineLatest([
      this.searchCtrl.valueChanges.pipe(startWith(''), debounceTime(400), distinctUntilChanged()),
      this.categoryCtrl.valueChanges.pipe(startWith(null), distinctUntilChanged()),
      this.sortCtrl.valueChanges.pipe(startWith('id'), distinctUntilChanged()),
      this.dirCtrl.valueChanges.pipe(startWith('asc' as const), distinctUntilChanged())
    ]);

    this.products$ = combineLatest([filters$, this.page$]).pipe(
      tap(() => this.loadingSvc.increment()),
      switchMap(([[search, category, sortBy, dir], page]) => {
        if (search || category) {
          return this.productSvc.search({ keyword: search, categoryId: category }, page, this.pageSize).pipe(
            catchError(() => of({ content: [], page: 0, size: this.pageSize, totalElements: 0, totalPages: 0, first: true, last: true }))
          );
        } else {
          return this.productSvc.getAll(page, this.pageSize, sortBy, dir).pipe(
            catchError(() => of({ content: [], page: 0, size: this.pageSize, totalElements: 0, totalPages: 0, first: true, last: true }))
          );
        }
      }),
      tap(pageResponse => {
        this.totalItems = pageResponse.totalElements;
        this.loadingSvc.decrement();
      }),
      map(pageResponse => pageResponse.content),
      catchError(() => {
        this.loadingSvc.reset();
        return of([]);
      }),
      shareReplay(1)
    );

    this.products$.pipe(
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(list => {
      this.products = list;
    });
  }

  onPageChange(event: PageEvent) {
    this.pageSize = event.pageSize;
    this.page$.next(event.pageIndex);
  }

  deleteProduct(product: Product, event: Event): void {
    event.stopPropagation();
    if (window.confirm(`Yakin ingin menghapus produk "${product.name}"?`)) {
      // Optimistic update
      const originalProducts = [...this.products];
      const index = this.products.findIndex(p => p.id === product.id);
      if (index !== -1) {
        this.products.splice(index, 1);
        this.totalItems--;
        
        this.productSvc.delete(product.id).subscribe({
          next: () => {
            this.snackBar.open('Produk berhasil dihapus', 'Tutup', { duration: 3000 });
          },
          error: () => {
            // Rollback
            this.products = originalProducts;
            this.totalItems++;
            this.snackBar.open('Gagal menghapus produk', 'Tutup', { duration: 3000 });
          }
        });
      }
    }
  }

  trackById(_: number, p: Product): number {
    return p.id;
  }
}
