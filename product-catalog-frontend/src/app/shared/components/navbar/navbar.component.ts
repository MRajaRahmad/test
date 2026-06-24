import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [
    CommonModule,
    RouterModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatMenuModule,
    MatDividerModule
  ],
  template: `
    <mat-toolbar color="primary" class="navbar">
      <span class="logo" routerLink="/products">Product Catalog</span>
      <span class="spacer"></span>
      
      <ng-container *ngIf="authService.isLoggedIn$ | async; else notLoggedIn">
        <button mat-button [matMenuTriggerFor]="userMenu" class="user-button">
          <mat-icon>account_circle</mat-icon>
          <span class="username" *ngIf="authService.currentUser$ | async as user">{{ user.sub }}</span>
        </button>
        <mat-menu #userMenu="matMenu">
          <button mat-menu-item routerLink="/products/create">
            <mat-icon>add</mat-icon>
            <span>Tambah Produk</span>
          </button>
          <mat-divider></mat-divider>
          <button mat-menu-item (click)="logout()">
            <mat-icon>exit_to_app</mat-icon>
            <span>Logout</span>
          </button>
        </mat-menu>
      </ng-container>
      
      <ng-template #notLoggedIn>
        <button mat-button routerLink="/login">Masuk</button>
      </ng-template>
    </mat-toolbar>
  `,
  styles: [`
    .navbar {
      position: sticky;
      top: 0;
      z-index: 1000;
      background: rgba(10, 15, 24, 0.85) !important;
      backdrop-filter: blur(12px);
      -webkit-backdrop-filter: blur(12px);
      border-bottom: 1px solid rgba(255, 255, 255, 0.05);
      color: #f8fafc;
    }
    .logo {
      cursor: pointer;
      font-weight: 600;
      font-size: 1.2rem;
      letter-spacing: 0.5px;
      transition: color 0.3s ease;
    }
    .logo:hover {
      color: var(--accent-blue);
    }
    .spacer {
      flex: 1 1 auto;
    }
    .user-button {
      display: flex;
      align-items: center;
      color: #f8fafc !important;
    }
    .username {
      margin-left: 8px;
    }
  `]
})
export class NavbarComponent {
  constructor(public authService: AuthService) {}

  logout() {
    this.authService.logout();
  }
}
