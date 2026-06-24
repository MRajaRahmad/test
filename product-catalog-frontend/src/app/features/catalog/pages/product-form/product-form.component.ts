import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { ProductService } from '../../services/product.service';
import { CategoryService } from '../../services/category.service';
import { Category } from '../../../../core/models/product.model';
import { finalize } from 'rxjs';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSnackBarModule
  ],
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.css']
})
export class ProductFormComponent implements OnInit {
  productForm!: FormGroup;
  isEditMode = false;
  editId: number | null = null;
  isLoading = false;
  isSaving = false;
  serverFieldErrors: Record<string, string> = {};
  serverError: string | null = null;
  categories: Category[] = [];

  constructor(
    private fb: FormBuilder,
    private productService: ProductService,
    private categoryService: CategoryService,
    private router: Router,
    private route: ActivatedRoute,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit(): void {
    this.productForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(200)]],
      sku: [''],
      description: ['', [Validators.maxLength(2000)]],
      price: [0, [Validators.required, Validators.min(0.01)]],
      stock: [0, [Validators.required, Validators.min(0), Validators.max(99999)]],
      imageUrl: [''],
      categoryId: ['', [Validators.required]]
    });

    this.categoryService.getAll().subscribe(cats => {
      this.categories = cats;
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.isEditMode = true;
      this.editId = +idParam;
      this.loadProduct(this.editId);
    }
  }

  loadProduct(id: number): void {
    this.isLoading = true;
    this.productService.getById(id)
      .pipe(finalize(() => this.isLoading = false))
      .subscribe({
        next: (product) => {
          this.productForm.patchValue({
            ...product,
            categoryId: product.categoryId
          });
        },
        error: () => {
          this.router.navigate(['/products']);
        }
      });
  }

  getServerError(field: string): string | null {
    return this.serverFieldErrors[field] ?? null;
  }

  onSubmit(): void {
    if (this.productForm.invalid) {
      this.productForm.markAllAsTouched();
      return;
    }

    this.isSaving = true;
    this.serverFieldErrors = {};
    this.serverError = null;

    const request$ = this.isEditMode && this.editId
      ? this.productService.update(this.editId, this.productForm.value)
      : this.productService.create(this.productForm.value);

    request$.pipe(finalize(() => this.isSaving = false)).subscribe({
      next: (product) => {
        this.snackBar.open('Produk berhasil disimpan!', 'Tutup', { duration: 3000 });
        this.router.navigate(['/products', product.id]);
      },
      error: (err) => {
        if (err.status === 400 && err.error?.errors) {
          this.serverFieldErrors = err.error.errors;
        } else if (err.status === 409 || err.status === 422) {
          this.serverError = err.error?.message || 'Terjadi kesalahan saat menyimpan data.';
        }
      }
    });
  }
}
