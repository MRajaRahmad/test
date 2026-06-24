import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { Observable } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';

import { ProductService } from '../../services/product.service';
import { LoadingService } from '../../../../core/services/loading.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Product } from '../../../../core/models/product.model';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    RouterLink
  ],
  template: `
    <div class="detail-container">
      <mat-progress-bar *ngIf="loadingSvc.isLoading$ | async" mode="indeterminate" class="loading-bar"></mat-progress-bar>
      
      <button mat-icon-button routerLink="/products" class="back-btn">
        <mat-icon>arrow_back</mat-icon> Kembali
      </button>

      <mat-card *ngIf="product$ | async as p" class="detail-card">
        <div class="detail-grid">
          <div class="image-section">
            <img [src]="p.imageUrl || 'assets/placeholder-product.png'" [alt]="p.name" class="detail-image">
          </div>
          
          <mat-card-content class="info-section">
            <div class="detail-header">
              <span class="detail-category">{{ p.categoryName }}</span>
              <span class="detail-sku" *ngIf="p.sku">SKU: {{ p.sku }}</span>
            </div>
            
            <h1 class="detail-title">{{ p.name }}</h1>
            
            <div class="price-stock-box">
              <span class="detail-price">{{ p.price | currency:'IDR':'symbol':'1.0-0' }}</span>
              <span class="detail-stock" [ngClass]="p.stock === 0 ? 'out' : (p.stock <= 5 ? 'critical' : 'available')">
                Stok: {{ p.stock }}
              </span>
            </div>

            <div class="detail-description">
              <h3>Deskripsi Produk</h3>
              <p>{{ p.description || 'Tidak ada deskripsi untuk produk ini.' }}</p>
            </div>

            <div class="detail-actions" *ngIf="authService.hasRole('ROLE_ADMIN')">
              <button mat-raised-button color="accent" [routerLink]="['/products', p.id, 'edit']">
                <mat-icon>edit</mat-icon> EDIT PRODUK
              </button>
            </div>
          </mat-card-content>
        </div>
      </mat-card>

      <div *ngIf="error" class="error-state">
        <mat-icon class="error-icon">error_outline</mat-icon>
        <p>Gagal memuat detail produk. Produk tidak ditemukan.</p>
        <button mat-raised-button color="primary" routerLink="/products">Kembali ke Katalog</button>
      </div>
    </div>
  `,
  styles: [`
    .detail-container {
      padding: 24px;
      max-width: 900px;
      margin: 0 auto;
      position: relative;
    }
    .loading-bar {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      z-index: 1000;
    }
    .back-btn {
      margin-bottom: 16px;
      display: inline-flex;
      align-items: center;
      gap: 8px;
      width: auto;
      text-decoration: none;
      color: #4a5568;
    }
    .detail-card {
      border-radius: 8px;
      overflow: hidden;
      box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
    }
    .detail-grid {
      display: grid;
      grid-template-columns: 1fr;
    }
    @media (min-width: 768px) {
      .detail-grid {
        grid-template-columns: 1fr 1.2fr;
      }
    }
    .image-section {
      background: var(--bg-secondary, #121a28);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 24px;
      border-right: 1px solid var(--border-glass, rgba(255,255,255,0.08));
    }
    .detail-image {
      max-width: 100%;
      max-height: 400px;
      object-fit: contain;
      border-radius: 4px;
    }
    .info-section {
      padding: 32px;
      display: flex;
      flex-direction: column;
      background: var(--bg-glass, rgba(18, 26, 40, 0.7));
    }
    .detail-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
    }
    .detail-category {
      font-size: 0.9rem;
      font-weight: 600;
      color: var(--accent-blue, #3b82f6);
      text-transform: uppercase;
      letter-spacing: 0.05em;
    }
    .detail-sku {
      font-size: 0.85rem;
      color: var(--text-secondary, #94a3b8);
      background: rgba(255, 255, 255, 0.05);
      padding: 4px 8px;
      border-radius: 4px;
      border: 1px solid var(--border-light, rgba(255,255,255,0.15));
    }
    .detail-title {
      font-size: 2rem;
      font-weight: 700;
      color: var(--text-primary, #f8fafc);
      margin: 0 0 20px 0;
      line-height: 1.2;
    }
    .price-stock-box {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: rgba(255, 255, 255, 0.03);
      border: 1px solid var(--border-glass, rgba(255,255,255,0.08));
      padding: 16px 24px;
      border-radius: 8px;
      margin-bottom: 24px;
    }
    .detail-price {
      font-size: 1.8rem;
      font-weight: 800;
      color: var(--accent-blue-hover, #60a5fa);
    }
    .detail-stock {
      font-size: 0.9rem;
      padding: 6px 12px;
      border-radius: 9999px;
      font-weight: 600;
    }
    .detail-stock.available {
      background: var(--status-success-bg, rgba(16, 185, 129, 0.15));
      color: var(--status-success-text, #34d399);
    }
    .detail-stock.critical {
      background: var(--status-warning-bg, rgba(245, 158, 11, 0.15));
      color: var(--status-warning-text, #fbbf24);
    }
    .detail-stock.out {
      background: var(--status-error-bg, rgba(239, 68, 68, 0.15));
      color: var(--status-error-text, #f87171);
    }
    .detail-description {
      margin-bottom: 32px;
    }
    .detail-description h3 {
      font-size: 1.1rem;
      font-weight: 600;
      margin: 0 0 12px 0;
      color: var(--text-primary, #f8fafc);
    }
    .detail-description p {
      font-size: 1rem;
      color: var(--text-secondary, #94a3b8);
      line-height: 1.6;
      margin: 0;
    }
    .detail-actions {
      margin-top: auto;
    }
    .error-state {
      text-align: center;
      padding: 48px;
      color: var(--status-error-text, #f87171);
    }
    .error-icon {
      font-size: 64px;
      height: 64px;
      width: 64px;
      margin-bottom: 16px;
    }
    .error-state p {
      font-size: 1.2rem;
      margin-bottom: 24px;
    }
  `]
})
export class ProductDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private productSvc = inject(ProductService);
  loadingSvc = inject(LoadingService);
  authService = inject(AuthService);

  product$!: Observable<Product>;
  error = false;

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loadingSvc.increment();
    this.product$ = this.productSvc.getById(id).pipe(
      tap(() => this.loadingSvc.decrement()),
      catchError(err => {
        this.loadingSvc.decrement();
        this.error = true;
        throw err;
      })
    );
  }
}
