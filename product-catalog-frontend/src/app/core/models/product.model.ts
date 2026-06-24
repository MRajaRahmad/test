export interface Category {
  id: number;
  name: string;
  description?: string;
  imageUrl?: string;
  active: boolean;
  productCount?: number;
  createdAt?: string;
  updatedAt?: string;
}

export type ProductStatus = 'ACTIVE' | 'INACTIVE' | 'OUT_OF_STOCK';

export interface Product {
  id: number;
  name: string;
  sku?: string;
  description?: string;
  price: number;
  stock: number;
  imageUrl?: string;
  status: ProductStatus;
  categoryId: number;
  categoryName?: string;
  createdAt?: string;
  updatedAt?: string;
  stockLabel?: string;
}
