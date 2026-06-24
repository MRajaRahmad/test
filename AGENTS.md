# AGENTS.md — Product Catalog Full-Stack Project
# Spring Boot REST API + Angular Integration
# Politeknik Negeri Malang Kampus Lumajang

> **Instruksi ini wajib dibaca penuh sebelum menulis satu baris kode pun.**
> File ini adalah satu-satunya sumber kebenaran untuk semua agent yang bekerja di project ini.

---

## 📋 DAFTAR ISI

1. [Gambaran Project](#1-gambaran-project)
2. [Dependency Antar Agent](#2-dependency-antar-agent)
3. [Hard Rules — Berlaku untuk SEMUA Agent](#3-hard-rules--berlaku-untuk-semua-agent)
4. [AGENT A — Spring Boot: Shared Infrastructure](#4-agent-a--spring-boot-shared-infrastructure)
5. [AGENT B — Spring Boot: Category Feature](#5-agent-b--spring-boot-category-feature)
6. [AGENT C — Spring Boot: Product Feature](#6-agent-c--spring-boot-product-feature)
7. [AGENT D — Spring Boot: Security + Advanced](#7-agent-d--spring-boot-security--advanced)
8. [AGENT E — Angular: Infrastructure](#8-agent-e--angular-infrastructure)
9. [AGENT F — Angular: Product Catalog Read](#9-agent-f--angular-product-catalog-read)
10. [AGENT G — Angular: Auth System](#10-agent-g--angular-auth-system)
11. [AGENT H — Angular: CRUD + Finalisasi](#11-agent-h--angular-crud--finalisasi)
12. [Checklist Akhir](#12-checklist-akhir)
13. [Known Bugs & Fixes Wajib](#13-known-bugs--fixes-wajib)

---

## 1. GAMBARAN PROJECT

### Dua Aplikasi, Satu Domain
```
product-catalog-api/          ← Spring Boot 3.x (port 8080)
product-catalog-frontend/     ← Angular 17+ (port 4200)
```

### Domain
**Product Catalog** — manajemen produk dan kategori dengan autentikasi JWT.

### Stack
| Layer | Teknologi |
|-------|-----------|
| Backend | Spring Boot 3.2.x, Spring Data JPA, Spring Security, H2 (dev) |
| Frontend | Angular 17+ Standalone Components, Angular Material, RxJS 7+ |
| Auth | JWT (JJWT 0.12.5) — stateless |
| Build | Maven (backend), Angular CLI 17+ (frontend) |
| Dev DB | H2 in-memory |
| API Docs | SpringDoc OpenAPI 2.3.0 (Swagger UI) |

### Context Path Backend
Semua endpoint backend menggunakan prefix `/api`.
- REST API: `http://localhost:8080/api/v1/...`
- Auth: `http://localhost:8080/api/auth/...`
- Swagger: `http://localhost:8080/api/swagger-ui.html`
- H2: `http://localhost:8080/api/h2-console`

---

## 2. DEPENDENCY ANTAR AGENT

```
FASE 1 ──► Agent A (Spring Boot: Infrastructure)
               │
               ├──────────────────────────────────────────────────┐
               ▼                                                  ▼
FASE 2 ──► Agent B (Category Feature)          Agent C (Product Feature)
               │                                                  │
               └──────────────┬───────────────────────────────────┘
                              ▼
FASE 3 ──► Agent D (Security + Advanced)
               │
               ▼  [BACKEND HARUS SUDAH BERJALAN DI PORT 8080]
FASE 4 ──► Agent E (Angular: Infrastructure)
               │
               ├──────────────────────────────────────────────────┐
               ▼                                                  ▼
FASE 5 ──► Agent F (Product Catalog Read)      Agent G (Auth System)
               │                                                  │
               └──────────────┬───────────────────────────────────┘
                              ▼
FASE 6 ──► Agent H (CRUD Forms + Finalisasi)
```

### Aturan Dependency
- Agent TIDAK BOLEH mulai sebelum semua prerequisite-nya selesai.
- Agent B dan C boleh berjalan paralel SETELAH A selesai.
- Agent F dan G boleh berjalan paralel SETELAH E selesai.
- Setiap agent WAJIB verifikasi checkpoint sebelum declare done.

---

## 3. HARD RULES — BERLAKU UNTUK SEMUA AGENT

### 3.1 Aturan Kode Umum
- **JANGAN ubah file yang bukan tanggung jawab agent kamu** kecuali disebutkan eksplisit.
- **Selalu compile/run setelah selesai** — jangan declare done jika ada error.
- **Ikuti package structure yang sudah ditetapkan** — jangan buat package baru tanpa alasan.
- **Lombok wajib dipakai** untuk entity dan DTO Spring Boot — tidak ada manual getter/setter.
- **Standalone Components wajib** untuk semua Angular component.

### 3.2 Naming Conventions
```
Spring Boot:
  Entity:      PascalCase (Category, Product)
  DTO Request: [Entity]Request.java
  DTO Response:[Entity]Response.java
  Service:     [Entity]Service.java (interface) + [Entity]ServiceImpl.java
  Controller:  [Entity]Controller.java
  Repository:  [Entity]Repository.java

Angular:
  Service:     [entity].service.ts
  Component:   [entity]-[type].component.ts
  Model:       [entity].model.ts
  Interceptor: [name].interceptor.ts
  Guard:       [name].guard.ts
```

### 3.3 Response Format Wajib (Spring Boot)
Semua endpoint WAJIB return `ApiResponse<T>` — tidak ada endpoint yang return plain object.
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2024-01-01T00:00:00"
}
```

### 3.4 Error Format Wajib (Spring Boot)
```json
{
  "success": false,
  "message": "Pesan error yang informatif",
  "errors": { "field": "pesan", "errorCode": "KODE_ERROR" },
  "timestamp": "2024-01-01T00:00:00"
}
```

### 3.5 HTTP Status Code Wajib
| Situasi | Status |
|---------|--------|
| GET berhasil | 200 OK |
| POST berhasil | 201 Created + Location header |
| PUT/PATCH berhasil | 200 OK |
| DELETE berhasil | 200 OK |
| Validasi gagal (@Valid) | 400 Bad Request |
| Tidak ada token / token invalid | 401 Unauthorized |
| Akses ditolak (role kurang) | 403 Forbidden |
| Resource tidak ditemukan | 404 Not Found |
| Duplikat data | 409 Conflict |
| Validasi bisnis gagal | 422 Unprocessable Entity |
| Server error | 500 Internal Server Error |

### 3.6 Aturan @Transactional (Spring Boot)
```java
// BENAR: default readOnly di class level, override di write methods
@Service
@Transactional(readOnly = true)  // ← di class
public class XxxServiceImpl {

    @Transactional  // ← override di method write
    public XxxResponse create(...) { ... }
}

// SALAH: @Transactional di controller
// SALAH: @Transactional di private method
// SALAH: tidak ada @Transactional sama sekali di write method
```

### 3.7 Aturan Angular Observable
```typescript
// BENAR: unsubscribe dengan takeUntilDestroyed
export class XxxComponent {
  private destroyRef = inject(DestroyRef);

  ngOnInit() {
    someObservable$.pipe(
      takeUntilDestroyed(this.destroyRef)
    ).subscribe(...);
  }
}

// SALAH: subscribe tanpa unsubscribe (memory leak)
// SALAH: async/await untuk Observable dari HttpClient
```

---

## 4. AGENT A — Spring Boot: Shared Infrastructure

### Tanggung Jawab
Membangun fondasi project Spring Boot dari nol hingga bisa dijalankan.

### File yang Dibuat
```
product-catalog-api/
├── pom.xml
├── src/main/resources/
│   ├── application.properties
│   └── application-dev.properties
└── src/main/java/com/polinema/productcatalog/
    ├── ProductCatalogApiApplication.java
    ├── config/
    │   ├── AppConfig.java
    │   └── DataSeeder.java
    ├── exception/
    │   ├── BaseApiException.java
    │   ├── ResourceNotFoundException.java
    │   ├── ConflictException.java
    │   ├── BusinessException.java
    │   └── GlobalExceptionHandler.java
    ├── dto/
    │   └── response/
    │       ├── ApiResponse.java
    │       └── PageResponse.java
    └── model/
        ├── base/Auditable.java
        └── entity/
            ├── Category.java
            └── Product.java
```

### Spesifikasi pom.xml
```xml
<!-- Dependencies wajib: -->
spring-boot-starter-web
spring-boot-starter-data-jpa
spring-boot-starter-validation
h2
postgresql (scope: runtime)
lombok
spring-boot-devtools (scope: runtime)
modelmapper 3.2.0
springdoc-openapi-starter-webmvc-ui 2.3.0
<!-- JWT ditambahkan oleh Agent D, jangan ditambahkan Agent A -->
```

### Spesifikasi Entity

**Category.java:**
```java
@Entity @Table(name="categories")
Fields:
  Long id                    // @Id @GeneratedValue IDENTITY
  String name                // @Column nullable=false unique=true length=100
  String description         // @Column length=255
  String imageUrl            // @Column length=500
  Boolean active             // @Column nullable=false default=true
  List<Product> products     // @OneToMany mappedBy="category" LAZY, default=new ArrayList<>()
```

**Product.java:**
```java
@Entity @Table(name="products", indexes pada name, category_id, sku)
Fields:
  Long id                    // @Id @GeneratedValue IDENTITY
  String name                // @Column nullable=false length=200
  String sku                 // @Column unique=true length=50
  String description         // @Column columnDefinition="TEXT"
  BigDecimal price           // @Column nullable=false precision=15 scale=2
  Integer stock              // @Column nullable=false default=0
  String imageUrl            // @Column length=500
  ProductStatus status       // @Enumerated STRING nullable=false default=ACTIVE
  Category category          // @ManyToOne LAZY @JoinColumn category_id nullable=false

enum ProductStatus { ACTIVE, INACTIVE, OUT_OF_STOCK }
```

### DataSeeder — Data Wajib
3 kategori: Elektronik, Fashion, Kuliner
6 produk: ASUS VivoBook, iPhone 15 Pro, Samsung Galaxy S24, Kaos Cotton, Celana Chino, Kopi Arabika
Seed hanya jika `categoryRepo.count() == 0`.

### ⚠️ PERHATIAN KHUSUS Agent A
- `AppConfig.java` bertanggung jawab untuk `@EnableJpaAuditing` — jangan pisahkan ke file lain.
- `AuditorAware` bean wajib ada di `AppConfig` dengan return `Optional.of("system")`.
- Jangan tambahkan Spring Security dependency — itu tugas Agent D.
- Pastikan `Auditable.java` menggunakan `@EntityListeners(AuditingEntityListener.class)`.

### Checkpoint Wajib Agent A
```
✅ mvn spring-boot:run → Started ...Application, port 8080, TIDAK ada error
✅ GET http://localhost:8080/api/actuator/health → {"status":"UP"}
✅ http://localhost:8080/api/h2-console → login berhasil, tabel categories & products ada
✅ http://localhost:8080/api/swagger-ui.html → halaman Swagger terbuka
✅ SELECT * FROM products → 6 baris data dari seeder
✅ mvn test → semua test pass (atau tidak ada test yang fail)
```

---

## 5. AGENT B — Spring Boot: Category Feature

### Prerequisite
**Agent A harus selesai dan semua checkpointnya hijau.**

### Tanggung Jawab
CRUD lengkap untuk entity Category.

### File yang Dibuat
```
dto/request/CategoryRequest.java
dto/response/CategoryResponse.java
repository/CategoryRepository.java
service/CategoryService.java
service/impl/CategoryServiceImpl.java
controller/CategoryController.java
```

### Spesifikasi CategoryRequest
```java
@NotBlank + @Size(min=2, max=100)  String name
@Size(max=255)                      String description
@Pattern(^(https?://).+)            String imageUrl
```

### Spesifikasi CategoryResponse
```java
Long id, String name, String description, String imageUrl,
Boolean active, Long productCount, LocalDateTime createdAt, LocalDateTime updatedAt
```
`productCount` = jumlah produk ACTIVE di kategori ini (via custom query).

### Spesifikasi CategoryRepository
```java
Optional<Category> findByNameIgnoreCase(String name)
boolean existsByNameIgnoreCase(String name)
boolean existsByNameIgnoreCaseAndIdNot(String name, Long id)
List<Category> findByActiveTrue()
List<Category> findByNameContainingIgnoreCase(String keyword)

@Query("SELECT COUNT(p) FROM Product p WHERE p.category.id = :catId AND p.status = 'ACTIVE'")
long countActiveProductsByCategoryId(@Param("catId") Long catId)
```

### Endpoint Wajib
| Method | Path | Status | Deskripsi |
|--------|------|--------|-----------|
| GET | `/v1/categories` | 200 | List semua + query param `keyword` + `activeOnly=true` |
| GET | `/v1/categories/{id}` | 200 | Detail + productCount |
| POST | `/v1/categories` | 201 | Buat baru + Location header |
| PUT | `/v1/categories/{id}` | 200 | Update penuh + cek nama unik |
| PATCH | `/v1/categories/{id}/toggle-active` | 200 | Toggle boolean active |
| DELETE | `/v1/categories/{id}` | 200 | Hapus — throw 422 jika masih ada produk |

### Aturan Bisnis
- Nama kategori harus unik (case-insensitive) → 409 jika duplikat
- Tidak boleh hapus kategori yang masih punya produk → 422 dengan kode `CATEGORY_HAS_PRODUCTS`
- `productCount` selalu dihitung fresh (bukan di-cache)

### ⚠️ PERHATIAN KHUSUS Agent B
- Jangan sentuh `Product.java` atau `ProductRepository.java`.
- `@Transactional(readOnly=true)` di class, override `@Transactional` di method write.
- `toResponse()` helper method harus private di dalam ServiceImpl.
- DELETE kategori: cek `cat.getProducts().isEmpty()` — jika false throw `BusinessException`.

### Checkpoint Wajib Agent B
```
✅ GET /api/v1/categories → 200, list 3 kategori + productCount
✅ GET /api/v1/categories/9999 → 404 + errorCode RESOURCE_NOT_FOUND
✅ POST {name:"Elektronik"} → 409 + errorCode DATA_CONFLICT
✅ POST {name:"A"} → 400 + errors.name berisi pesan validasi
✅ POST {name:"Olahraga"} → 201 + Location header ada
✅ PATCH /api/v1/categories/1/toggle-active → 200, active berubah
✅ DELETE /api/v1/categories/1 → 422 + errorCode CATEGORY_HAS_PRODUCTS
```

---

## 6. AGENT C — Spring Boot: Product Feature

### Prerequisite
**Agent A harus selesai dan semua checkpointnya hijau.**
(Boleh paralel dengan Agent B)

### Tanggung Jawab
CRUD lengkap, search, filter, pagination, stok operasi untuk entity Product.

### File yang Dibuat
```
dto/request/ProductRequest.java
dto/response/ProductResponse.java
dto/filter/ProductFilter.java
repository/ProductRepository.java
repository/specification/ProductSpecification.java
service/ProductService.java
service/impl/ProductServiceImpl.java
controller/ProductController.java
```

### Spesifikasi ProductRequest
```java
@NotBlank + @Size(min=3, max=200)                String name
@Pattern(^[A-Z0-9\-]{3,30}$)                    String sku      (opsional)
@Size(max=2000)                                  String description (opsional)
@NotNull + @DecimalMin(0.01) + @DecimalMax(...)  BigDecimal price
@NotNull + @Min(0) + @Max(99999)                 Integer stock
@Pattern(^(https?://).+)                         String imageUrl (opsional)
@NotNull + @Positive                             Long categoryId
```

### Spesifikasi ProductResponse
```java
Long id, String name, String sku, String description,
BigDecimal price, Integer stock, String imageUrl,
ProductStatus status, Long categoryId, String categoryName,
LocalDateTime createdAt, LocalDateTime updatedAt

// Derived (computed, bukan kolom DB):
public String getStockLabel() {
  if (stock == 0)     return "HABIS";
  if (stock <= 5)     return "KRITIS";
  if (stock <= 20)    return "TERBATAS";
  return "TERSEDIA";
}
```

### Endpoint Wajib
| Method | Path | Status | Deskripsi |
|--------|------|--------|-----------|
| GET | `/v1/products` | 200 | List dengan paginasi + sort (max size=50) |
| GET | `/v1/products/{id}` | 200 | Detail produk |
| GET | `/v1/products/sku/{sku}` | 200 | Detail by SKU |
| GET | `/v1/products/category/{catId}` | 200 | Produk aktif per kategori |
| GET | `/v1/products/search` | 200 | Full-text search JPQL (keyword, catId, minPrice, maxPrice) |
| GET | `/v1/products/filter` | 200 | Filter Specification API (@ModelAttribute ProductFilter) |
| GET | `/v1/products/low-stock` | 200 | Stok ≤ threshold (default 10) |
| POST | `/v1/products` | 201 | Buat produk + Location header |
| PUT | `/v1/products/{id}` | 200 | Update penuh |
| PATCH | `/v1/products/{id}` | 200 | Partial update (field non-null saja) |
| PATCH | `/v1/products/{id}/status` | 200 | Ubah status |
| PATCH | `/v1/products/{id}/stock` | 200 | Increment/decrement stok |
| DELETE | `/v1/products/{id}` | 200 | Hapus produk |

### Aturan Bisnis
- SKU harus unik (jika diisi) → 409 jika duplikat
- Saat create: validasi `categoryId` exists di DB → 404 jika tidak ada
- Decrement stok: cek `stock >= delta` → 422 `INSUFFICIENT_STOCK` jika kurang
- Delta stok harus > 0 → 422 `INVALID_QUANTITY` jika tidak
- Status harus valid enum → 422 `INVALID_STATUS` jika tidak valid
- Partial update: HANYA update field yang tidak null dari request

### ⚠️ PERHATIAN KHUSUS Agent C
- `ProductServiceImpl.toResponse()` wajib mengisi `categoryId` dan `categoryName` dari relasi.
- `searchActive()` di repository menggunakan `JOIN FETCH` untuk menghindari N+1.
- Untuk bulk query di dashboard (Agent D akan pakai), tambahkan method berikut sekarang:
  ```java
  long countByStatus(ProductStatus status);
  
  @Query("SELECT c.name, COUNT(p), MIN(p.price), MAX(p.price), AVG(p.price) " +
         "FROM Product p JOIN p.category c WHERE p.status = 'ACTIVE' " +
         "GROUP BY c.name ORDER BY COUNT(p) DESC")
  List<Object[]> getPriceStatsByCategory();
  ```
- `@Modifying` query wajib ada `@Transactional` di level method repository.
- Jangan tambahkan Security dependency.

### Checkpoint Wajib Agent C
```
✅ GET /api/v1/products?size=3&sortBy=price&dir=desc → 3 produk, sorted by price desc
✅ GET /api/v1/products/search?keyword=laptop → hanya ASUS VivoBook
✅ GET /api/v1/products/filter?categoryId=1&minPrice=10000000 → iPhone + Samsung
✅ GET /api/v1/products/low-stock?threshold=20 → iPhone (stok 10) + Samsung (stok 15)
✅ POST produk dengan SKU "ASUS-VB15" → 409 Conflict
✅ PATCH /api/v1/products/1/stock?delta=5&operation=decrement → stok berkurang 5
✅ PATCH /api/v1/products/1/stock?delta=999&operation=decrement → 422 INSUFFICIENT_STOCK
✅ PageResponse fields ada: content, page, size, totalElements, totalPages, first, last
```

---

## 7. AGENT D — Spring Boot: Security + Advanced

### Prerequisite
**Agent B DAN Agent C harus selesai dan semua checkpointnya hijau.**

### Tanggung Jawab
JWT Security, AuthController, DashboardController, Bulk Operations, OpenAPI config.

### File yang Dibuat
```
pom.xml                              ← MODIFIKASI: tambah JWT + Security deps
config/SecurityConfig.java           ← BARU (menggantikan CorsConfig jika ada)
config/OpenApiConfig.java            ← BARU
security/JwtService.java             ← BARU
security/JwtAuthFilter.java          ← BARU
controller/AuthController.java       ← BARU
controller/DashboardController.java  ← BARU
dto/request/BulkStatusRequest.java   ← BARU
dto/response/BulkOperationResult.java ← BARU
```

**File yang DIMODIFIKASI:**
```
controller/ProductController.java   ← tambah bulk-status dan bulk-delete endpoint
```

### Dependency baru di pom.xml
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
```

### Spesifikasi SecurityConfig
```java
// Public endpoints (permitAll):
/api/auth/**
/api/actuator/**
/api/v3/**
/api/swagger-ui/**
/api/h2-console/**
GET /api/v1/products/**
GET /api/v1/categories/**

// Semua lainnya: authenticated()
// Session: STATELESS
// CSRF: disabled
// CORS: definisikan corsConfigurationSource() bean di sini
//   → allowedOrigin: http://localhost:4200
//   → allowedMethods: *
//   → allowedHeaders: *
//   → allowCredentials: true
//   → maxAge: 3600
```

### ⚠️ JANGAN buat CorsConfig.java terpisah
CORS harus didefinisikan di dalam `SecurityConfig.java` saja via `corsConfigurationSource()`.
Jika Agent A atau siapapun sudah membuat `CorsConfig.java`, **hapus file itu** dan pindahkan logikanya ke `SecurityConfig`.

### Spesifikasi AuthController
```java
@RestController
@RequestMapping("/auth")  // TANPA /v1 !!

// POST /api/auth/login
Body: { username: String, password: String }
Response 200: { accessToken, refreshToken, tokenType:"Bearer", expiresIn:1800 }
Response 401: ApiResponse.error("Username atau password salah.", null)

// POST /api/auth/refresh   ← WAJIB DIBUAT (Angular membutuhkan ini)
Body: { refreshToken: String }
Response 200: { accessToken, refreshToken, tokenType:"Bearer", expiresIn:1800 }
Response 401: ApiResponse.error("Refresh token tidak valid atau sudah expired.", null)
```

### Spesifikasi /auth/refresh (KRITIS — sering terlewat)
```java
@PostMapping("/refresh")
public ResponseEntity<ApiResponse<Map<String,Object>>> refresh(
    @RequestBody Map<String, String> body) {
    String refreshToken = body.get("refreshToken");
    if (refreshToken == null || refreshToken.isBlank()) {
        return ResponseEntity.status(401)
            .body(ApiResponse.error("Refresh token tidak boleh kosong.", null));
    }
    try {
        String username = jwtService.extractUsername(refreshToken);
        UserDetails user = userDetailsService.loadUserByUsername(username);
        if (!jwtService.isTokenValid(refreshToken, user)) {
            return ResponseEntity.status(401)
                .body(ApiResponse.error("Refresh token tidak valid.", null));
        }
        String newAccess = jwtService.generateAccessToken(user);
        String newRefresh = jwtService.generateRefreshToken(user);
        return ResponseEntity.ok(ApiResponse.success(Map.of(
            "accessToken", newAccess,
            "refreshToken", newRefresh,
            "tokenType", "Bearer",
            "expiresIn", 1800
        )));
    } catch (Exception e) {
        return ResponseEntity.status(401)
            .body(ApiResponse.error("Refresh token expired atau tidak valid.", null));
    }
}
```

### In-memory Users (dev)
```java
user  / user123  → ROLE_USER
admin / admin123 → ROLE_USER, ROLE_ADMIN
```

### DashboardController
Endpoint wajib:
```
GET /v1/dashboard/summary
  → totalProducts, activeProducts, inactiveProducts, outOfStockProducts
  → criticalStockCount (stok ≤ 5)
  → totalCategories, activeCategories
  → priceStatsByCategory (dari productRepo.getPriceStatsByCategory())

GET /v1/dashboard/low-stock-alert?threshold=10
  → { threshold, count, products:[{id, name, sku, stock}] }
```

Pastikan `ProductRepository` sudah punya `countByStatus()` dan `getPriceStatsByCategory()`.
Jika Agent C belum menambahkannya, tambahkan sekarang.

### Bulk Operations (tambahkan ke ProductController)
```
POST /v1/products/bulk-status
Body: BulkStatusRequest { productIds: Long[], status: String, reason?: String }
Response: BulkOperationResult { totalRequested, succeeded, failed, successIds, errorMessages }

DELETE /v1/products/bulk
Body: List<Long> (array of IDs)
Response: BulkOperationResult
```
Implementasi: loop per ID dengan try-catch, kumpulkan success dan error, selalu return 200.

### Checkpoint Wajib Agent D
```
✅ POST /api/auth/login {username:"admin",password:"admin123"} → 200 + accessToken
✅ POST /api/auth/login {username:"wrong",password:"wrong"} → 401
✅ POST /api/auth/refresh {refreshToken:"..."} → 200 + accessToken baru
✅ GET /api/v1/products (tanpa token) → 200 (public endpoint)
✅ POST /api/v1/products (tanpa token) → 401
✅ POST /api/v1/products (dengan Bearer token) → 201
✅ GET /api/v1/dashboard/summary → 200 + semua field statistik ada
✅ POST /api/v1/products/bulk-status → BulkOperationResult dengan succeeded & failed
✅ GET /api/swagger-ui.html → terbuka, Auth endpoint terdokumentasi
✅ CORS: dari browser di :4200, tidak ada CORS error di console
```

---

## 8. AGENT E — Angular: Infrastructure

### Prerequisite
**Backend berjalan di port 8080. Agent D semua checkpointnya hijau.**

### Tanggung Jawab
Setup project Angular dari nol, shared infrastructure, dan TypeScript models.

### File yang Dibuat
```
product-catalog-frontend/
├── src/
│   ├── environments/
│   │   └── environment.ts
│   └── app/
│       ├── app.config.ts
│       ├── app.routes.ts          ← placeholder, akan dilengkapi Agent F/G
│       ├── app.component.ts       ← placeholder minimal
│       └── core/
│           ├── models/
│           │   ├── api-response.model.ts
│           │   ├── product.model.ts
│           │   └── auth.model.ts
│           ├── services/
│           │   ├── api.service.ts
│           │   └── loading.service.ts
│           └── interceptors/      ← buat file kosong dengan export placeholder
│               ├── auth.interceptor.ts
│               ├── loading.interceptor.ts
│               └── error.interceptor.ts
```

### Spesifikasi environment.ts
```typescript
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api',
  apiVersion: 'v1',
  enableLogging: true,
  tokenKey: 'pcat_access_token',
  refreshKey: 'pcat_refresh_token',
};
```

### Spesifikasi ApiService
```typescript
// URL builder: baseUrl + /v1 + path
// params(): HttpParams builder (skip null/undefined/'')
// get<T>(): auto-unwrap ApiResponse<T> → T via map(r => r.data)
// getFull<T>(): return ApiResponse<T> penuh
// post<T>(): auto-unwrap
// postFull<T>(): return ApiResponse<T> penuh
// put<T>(): auto-unwrap
// patch<T>(): auto-unwrap (body optional)
// delete<T>(): auto-unwrap
```

### Spesifikasi LoadingService
```typescript
// BehaviorSubject<number> counter (concurrent requests)
// isLoading$: Observable<boolean> — true jika counter > 0
// increment(), decrement(), reset()
// isLoading getter (sync)
```

### Placeholder Interceptors
Buat file dengan export function placeholder (tidak ada logic):
```typescript
// auth.interceptor.ts placeholder:
export const authInterceptor: HttpInterceptorFn = (req, next) => next(req);

// loading.interceptor.ts placeholder:
export const loadingInterceptor: HttpInterceptorFn = (req, next) => next(req);

// error.interceptor.ts placeholder:
export const errorInterceptor: HttpInterceptorFn = (req, next) => next(req);
```
Agent G akan mengisi implementasi penuh.

### app.config.ts
Daftarkan semua 3 interceptor (walaupun masih placeholder), `provideRouter`, `provideAnimations`, `provideHttpClient(withFetch(), withInterceptors([...]))`.

### ⚠️ PERHATIAN KHUSUS Agent E
- Install: `npm install jwt-decode`
- Install Angular Material: `ng add @angular/material` (pilih Azure/Blue theme)
- Jalankan `ng serve` untuk verifikasi tidak ada error
- Jangan implement logic di komponen — itu tugas Agent F/G/H

### Checkpoint Wajib Agent E
```
✅ ng serve → browser http://localhost:4200 → Angular default page tampil
✅ Console DevTools → tidak ada error
✅ environment.ts berisi apiBaseUrl yang benar
✅ ApiService.get() bisa di-import dari core/services
✅ Semua models (api-response, product, auth) ter-export dengan benar
✅ 3 interceptor file ada (walaupun masih placeholder)
```

---

## 9. AGENT F — Angular: Product Catalog Read

### Prerequisite
**Agent E harus selesai dan semua checkpointnya hijau.**
(Boleh paralel dengan Agent G)

### Tanggung Jawab
Semua halaman read-only product catalog: list, search, filter, pagination, detail.

### File yang Dibuat
```
src/app/
├── app.routes.ts                              ← UPDATE (tambah routes)
└── features/
    └── catalog/
        ├── services/
        │   ├── product.service.ts
        │   └── category.service.ts
        └── pages/
            ├── product-list/
            │   ├── product-list.component.ts
            │   └── product-list.component.html
            └── product-detail/
                └── product-detail.component.ts   (template inline)
```

### Spesifikasi ProductService
```typescript
getAll(page, size, sortBy, dir): Observable<PageResponse<Product>>
getById(id): Observable<Product>
search(filter, page, size): Observable<PageResponse<Product>>
create(data): Observable<Product>
update(id, data): Observable<Product>
partialUpdate(id, data): Observable<Product>
delete(id): Observable<void>
```

### Spesifikasi CategoryService
```typescript
getAll(): Observable<Category[]>
// Gunakan shareReplay(1) — request hanya 1x untuk semua subscriber
```

### Spesifikasi ProductListComponent
```typescript
// State:
searchCtrl: FormControl<string>
categoryCtrl: FormControl<number | null>
sortCtrl: FormControl<string>
dirCtrl: FormControl<'asc'|'desc'>
page$: BehaviorSubject<number>
pageSize: number = 12
totalItems: number = 0

// Products stream:
products$: Observable<Product[]>  ← dari combineLatest([filters$, page$])

// Logic:
// Debounce search 400ms
// switchMap ke productSvc.search() atau getAll()
// tap update totalItems dari page.totalElements
// catchError return of([])
// Reset page ke 0 saat filter berubah

// Methods:
onPageChange(event: PageEvent)
trackById(_: number, p: Product): number
```

### Spesifikasi ProductListComponent Template
```html
<!-- Wajib ada: -->
<!-- 1. Filter bar: search input, category select, sort select, sort direction toggle -->
<!-- 2. Loading bar via loading.isLoading$ | async -->
<!-- 3. Product grid dengan mat-card -->
<!-- 4. Mat-paginator dengan totalItems -->
<!-- 5. Empty state saat products.length === 0 -->
<!-- 6. RouterLink ke /products/:id dan /products/:id/edit -->
```

### ⚠️ PERHATIAN KHUSUS Agent F
- `ProductListComponent` HARUS pakai `products$` sebagai Observable (async pipe), BUKAN local array.
- Saat implementasi delete (Agent H akan tambahkan), perlu refactor ke local state — koordinasikan.
- Import `MatButtonToggleModule` di imports array komponen (sering terlewat).
- `categoryCtrl.valueChanges` perlu `startWith(null)` agar combineLatest langsung emit.

### Routes yang Ditambahkan
```typescript
{ path: '', redirectTo: '/products', pathMatch: 'full' },
{
  path: 'products',
  canActivate: [authGuard],   // authGuard dari Agent G — gunakan lazy import
  children: [
    { path: '', loadComponent: () => import('./features/catalog/pages/product-list/...) },
    { path: ':id', loadComponent: () => import('./features/catalog/pages/product-detail/...) },
    // create dan :id/edit akan ditambahkan oleh Agent H
  ]
},
{ path: '**', redirectTo: '/products' }
```

**Catatan:** `authGuard` belum dibuat (Agent G). Untuk sementara buat placeholder:
```typescript
// core/guards/auth.guard.ts placeholder
export const authGuard: CanActivateFn = () => true;
```
Agent G akan override implementasinya.

### Checkpoint Wajib Agent F
```
✅ http://localhost:4200/products → daftar produk dari Spring Boot tampil
✅ DevTools Network → request ke http://localhost:8080/api/v1/products berhasil
✅ Ketik search → setelah 400ms → request baru ke /products/search
✅ Pilih kategori → produk terfilter
✅ Klik produk → halaman detail dengan data lengkap
✅ Pagination → klik halaman 2 → request dengan ?page=1
✅ TIDAK ada CORS error di console
✅ Loading bar muncul dan hilang saat request
```

---

## 10. AGENT G — Angular: Auth System

### Prerequisite
**Agent E harus selesai dan semua checkpointnya hijau.**
(Boleh paralel dengan Agent F)

### Tanggung Jawab
AuthService, LoginComponent, 3 interceptors implementasi penuh, AuthGuard.

### File yang DIIMPLEMENTASI (sudah dibuat placeholder oleh Agent E)
```
core/services/auth.service.ts        ← BARU (belum ada)
core/guards/auth.guard.ts            ← UPDATE (dari placeholder)
core/interceptors/auth.interceptor.ts     ← UPDATE (dari placeholder)
core/interceptors/loading.interceptor.ts  ← UPDATE (dari placeholder)
core/interceptors/error.interceptor.ts    ← UPDATE (dari placeholder)
features/auth/pages/login/login.component.ts ← BARU
```

### Spesifikasi AuthService
```typescript
// State:
private user$: BehaviorSubject<JwtPayload | null>
  // init: coba decode token dari localStorage

// Public:
readonly isLoggedIn$: Observable<boolean>
readonly currentUser$: Observable<JwtPayload | null>

// Methods:
login(credentials: LoginRequest): Observable<AuthResponse>
  // POST /api/auth/login (langsung ke authUrl, bukan via ApiService)
  // tap: simpan token, update user$

logout(): void
  // hapus localStorage, user$.next(null), navigate /login

refreshToken(): Observable<string>
  // POST /api/auth/refresh dengan refreshToken dari localStorage
  // tap: simpan accessToken baru
  // catchError: panggil logout() lalu throwError

getAccessToken(): string | null
hasRole(role: string): boolean
```

### Spesifikasi Auth Interceptor
```typescript
// Skip jika bukan URL API atau adalah URL public (/auth/login, /auth/register)
// Inject Authorization: Bearer <token> jika ada token
// catchError 401:
//   → jika bukan /auth/refresh: panggil auth.refreshToken()
//     → switchMap ke next(req dengan token baru)
//     → catchError refresh gagal: auth.logout() + throwError
//   → jika sudah /auth/refresh: langsung throwError (hindari infinite loop)
```

### Spesifikasi Loading Interceptor
```typescript
// Cek header X-Skip-Loading → jika ada, skip loading counter
// Panggil loading.increment() sebelum next(req)
// Panggil loading.decrement() di finalize()
```

### Spesifikasi Error Interceptor
```typescript
// retry: 2x untuk status 0 (no connection) dan 503, delay 1000ms * attempt
// catchError:
//   status 0  → snackBar 'Tidak ada koneksi' (duration: 0 = tidak auto close)
//   status 403 → snackBar 'Akses ditolak' + navigate /forbidden
//   status 409, 422 → snackBar dengan err.error.message
//   status 500 → snackBar 'Server bermasalah'
// PENTING: JANGAN handle 400 di sini (ditangani di komponen untuk field errors)
// PENTING: JANGAN handle 401 di sini (ditangani di auth interceptor)
// throwError(() => err) untuk SEMUA kasus (komponen bisa handle lebih lanjut)
```

### Spesifikasi AuthGuard
```typescript
export const authGuard: CanActivateFn = (route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.isLoggedIn$.pipe(
    take(1),
    map(loggedIn => loggedIn || router.createUrlTree(['/login'], {
      queryParams: { returnUrl: state.url }
    }))
  );
};
```

### Spesifikasi LoginComponent
```typescript
// Form: username (required), password (required)
// isLoading: boolean, showPassword: boolean, serverError: string | null
// onSubmit():
//   → auth.login(form.value)
//   → next: navigate ke returnUrl atau /products
//   → error: tampilkan err.error?.message atau 'Username atau password salah.'
// finalize: isLoading = false
```

### Routes yang Ditambahkan
```typescript
{ path: 'login', loadComponent: () => import('./features/auth/pages/login/...') }
```

### ⚠️ PERHATIAN KHUSUS Agent G
- `AuthService` menggunakan `HttpClient` langsung (BUKAN `ApiService`) untuk `/auth/login` dan `/auth/refresh` — karena URL tidak pakai prefix `/v1`.
- authUrl = `${environment.apiBaseUrl}/auth` (hasil: `http://localhost:8080/api/auth`)
- `jwtDecode` dari package `jwt-decode` — pastikan import: `import { jwtDecode } from 'jwt-decode'`
- `decodeStoredToken()` harus dalam try-catch — token di localStorage bisa corrupt.
- Interceptor order di `app.config.ts`: `[authInterceptor, loadingInterceptor, errorInterceptor]` — urutan ini penting.

### Checkpoint Wajib Agent G
```
✅ http://localhost:4200 → redirect ke /login (authGuard bekerja)
✅ Login user/user123 → redirect ke /products
✅ Login wrong/wrong → error message tampil di form (bukan console)
✅ DevTools Network → Authorization: Bearer eyJ... ter-inject di request ke /products
✅ Loading bar muncul dan hilang saat request
✅ Matikan backend → snackbar 'Tidak ada koneksi' muncul
✅ Logout (via console: localStorage.clear()) → buka /products → redirect ke /login
✅ Token di localStorage setelah login: pcat_access_token dan pcat_refresh_token ada
```

---

## 11. AGENT H — Angular: CRUD Forms + Finalisasi

### Prerequisite
**Agent F DAN Agent G harus selesai dan semua checkpointnya hijau.**

### Tanggung Jawab
ProductFormComponent (create + edit), delete dengan optimistic update, NavbarComponent, AppComponent final, routes lengkap.

### File yang Dibuat / Dimodifikasi
```
BARU:
features/catalog/pages/product-form/
  product-form.component.ts
  product-form.component.html
shared/components/navbar/navbar.component.ts

MODIFIKASI:
features/catalog/pages/product-list/product-list.component.ts
  ← tambah delete logic, refactor ke local array state
app.component.ts       ← implementasi final
app.routes.ts          ← tambah /products/create dan /products/:id/edit
```

### Spesifikasi ProductFormComponent
```typescript
// Mode:
isEditMode: boolean   // true jika ada :id di route
editId: number | null

// State:
isLoading: boolean    // saat prefill data edit
isSaving: boolean     // saat submit
serverFieldErrors: Record<string, string>  // dari 400 response
serverError: string | null                 // dari 409, 422

// Form controls (semua required kecuali sku, description, imageUrl):
name: [Validators.required, minLength(3), maxLength(200)]
sku: []
description: [maxLength(2000)]
price: [Validators.required, min(0.01)]
stock: [Validators.required, min(0), max(99999)]
imageUrl: []
categoryId: [Validators.required]

// ngOnInit:
//   cek route param :id → jika ada, loadProduct(id)

// loadProduct(id):
//   GET produk → patchValue form → handle 404 (navigate /products)

// onSubmit():
//   jika form.invalid → markAllAsTouched() → return
//   isEditMode → PUT, else → POST
//   next: snackBar sukses → navigate ke /products/:id
//   error 400: serverFieldErrors = err.error.errors
//   error 409: serverError = err.error.message + handle SKU field

// getServerError(field): string | null
//   → return serverFieldErrors[field] ?? null
```

### Spesifikasi Delete di ProductListComponent
```typescript
// REFACTOR: products$ (Observable) diubah ke local state
// Tambahkan:
products: Product[] = []

// Subscribe products$ di ngOnInit dan assign ke this.products:
this.products$.pipe(takeUntilDestroyed(this.destroyRef))
  .subscribe(list => this.products = list)

// Template: ganti *ngFor dari products$ | async ke products

// deleteProduct(product: Product, event: Event):
//   event.stopPropagation()
//   window.confirm(...) → jika cancel, return
//   Optimistic: splice dari this.products, totalItems--
//   productSvc.delete(product.id).subscribe({
//     next: () → snackBar sukses
//     error: () → rollback splice, totalItems++, snackBar error
//   })
```

### Spesifikasi NavbarComponent
```typescript
// Template:
// mat-toolbar dengan:
//   - Logo/title → routerLink /products
//   - Spacer
//   - Jika isLoggedIn$: user menu (username + dropdown: Tambah Produk, Logout)
//   - Jika tidak login: tombol Masuk → routerLink /login
```

### Spesifikasi AppComponent Final
```typescript
// Template:
// <app-navbar>
// <mat-progress-bar *ngIf="loading.isLoading$ | async" mode="indeterminate" class="global-loading-bar">
// <main class="app-content"><router-outlet></router-outlet></main>

// Style:
// .global-loading-bar: position fixed, top 64px, z-index 1000
// .app-content: padding 24px, max-width 1400px, margin auto
```

### Routes Final (app.routes.ts)
```typescript
[
  { path: '', redirectTo: '/products', pathMatch: 'full' },
  { path: 'login', loadComponent: LoginComponent },
  {
    path: 'products',
    canActivate: [authGuard],
    children: [
      { path: '', loadComponent: ProductListComponent },
      { path: 'create', loadComponent: ProductFormComponent },
      { path: ':id', loadComponent: ProductDetailComponent },
      { path: ':id/edit', loadComponent: ProductFormComponent },
    ]
  },
  { path: '**', redirectTo: '/products' }
]
```

### ⚠️ PERHATIAN KHUSUS Agent H
- `ProductFormComponent` menangani DUALISME route (`/products/create` dan `/products/:id/edit`) — bedakan via `route.snapshot.paramMap.get('id')`.
- Delete: HARUS `event.stopPropagation()` agar card click ke detail tidak terpicu.
- `getServerError('name')` di template: tampilkan di bawah client-side errors, bukan sebagai pengganti.
- Import `MatSnackBarModule` di komponen yang pakai snackbar.
- Saat redirect setelah create: navigate ke `/products/${product.id}` (bukan ke list).

### Checkpoint Wajib Agent H
```
✅ /products/create → form kosong tampil dengan semua field
✅ Submit form kosong → error validasi Angular di setiap field wajib
✅ Submit name='AB' (2 karakter) → error 'Minimal 3 karakter'
✅ Submit valid → POST ke Spring Boot → 201 → redirect ke detail produk baru
✅ /products/1/edit → form prefill dengan data dari server
✅ Submit edit → PUT → 200 → redirect ke detail
✅ Hapus produk → confirm → produk hilang dari list (optimistic)
✅ Navbar tampil: username saat login, tombol Masuk saat logout
✅ Logout dari navbar → redirect ke /login
✅ DevTools Network: Authorization header di semua request setelah login
```

---

## 12. CHECKLIST AKHIR

Lakukan E2E test ini secara berurutan setelah semua agent selesai:

```
1. Buka http://localhost:4200 → redirect ke /login ✅
2. Login dengan user/user123 → redirect ke /products ✅
3. Daftar produk tampil (6 produk dari seeder) ✅
4. Ketik 'laptop' di search → filter ke ASUS VivoBook ✅
5. Pilih kategori Elektronik → 3 produk ✅
6. Klik produk → halaman detail lengkap ✅
7. Klik Edit → form prefill ✅
8. Ubah harga → Submit → perubahan tersimpan ✅
9. Tambah produk baru → form kosong → isi → Submit → 201 ✅
10. Hapus produk → confirm → hilang dari list ✅
11. Logout → redirect ke /login ✅
12. Buka /products tanpa login → redirect ke /login?returnUrl=/products ✅
13. Login lagi → redirect ke /products (bukan ke /login) ✅
14. Matikan backend → snackbar 'Tidak ada koneksi' ✅
15. Nyalakan backend → request normal kembali ✅
```

---

## 13. KNOWN BUGS & FIXES WAJIB

Daftar bug yang PASTI muncul jika tidak ditangani. Setiap agent bertanggung jawab atas bagiannya.

### 🔴 KRITIS — Akan menyebabkan fitur tidak berfungsi

| # | Bug | Agent | Fix |
|---|-----|-------|-----|
| 1 | `/auth/refresh` endpoint tidak ada di backend | Agent D | Buat endpoint `POST /auth/refresh` di `AuthController` |
| 2 | `countByStatus()` & `getPriceStatsByCategory()` tidak ada di `ProductRepository` | Agent C atau D | Tambahkan 2 method ini ke `ProductRepository` |
| 3 | Double CORS config (`CorsConfig.java` + `SecurityConfig.java`) → bean conflict | Agent D | Hapus `CorsConfig.java`, definisikan CORS hanya di `SecurityConfig.java` |
| 4 | `ProductListComponent` mix `products$` (Observable) dengan `this.products` (array) → delete crash | Agent H | Refactor ke local array state, subscribe `products$` ke `this.products` |
| 5 | Auth interceptor infinite loop saat refresh juga return 401 | Agent G | Cek `!req.url.includes('/auth/refresh')` sebelum trigger refresh |

### 🟡 PENTING — Akan menyebabkan UI error / compile error

| # | Bug | Agent | Fix |
|---|-----|-------|-----|
| 6 | `MatButtonToggleModule` tidak diimport di `ProductListComponent` | Agent F | Tambahkan ke `imports[]` array |
| 7 | `MatDividerModule` tidak diimport di `NavbarComponent` | Agent H | Tambahkan ke `imports[]` array |
| 8 | `MatSnackBarModule` tidak diimport di komponen yang pakai snackbar | Agent F, G, H | Cek setiap komponen yang inject `MatSnackBar` |
| 9 | `import { jwtDecode } from 'jwt-decode'` — named import, bukan default | Agent G | Gunakan `{ jwtDecode }` bukan `jwtDecode` |
| 10 | `ProductServiceImpl.toResponse()` tidak set `categoryId` dan `categoryName` karena lazy loading | Agent C | Gunakan `p.getCategory().getId()` dalam `toResponse()` (pastikan dalam @Transactional) |

### 🟠 MINOR — Akan menyebabkan tampilan buruk

| # | Bug | Agent | Fix |
|---|-----|-------|-----|
| 11 | Tidak ada SCSS dasar → grid produk tidak tampil dengan benar | Agent F, H | Tambahkan minimal: `.catalog-container`, `.product-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(250px,1fr));gap:16px}` |
| 12 | `window.confirm()` tidak berfungsi di beberapa browser mode | Agent H | Acceptable untuk dev, tapi tambahkan comment TODO untuk ganti ke MatDialog |

---

## CHANGELOG

> Agent wajib update bagian ini setelah selesai.

| Agent | Tanggal | Status | Catatan |
|-------|---------|--------|---------|
| Agent A | 23-06-2026 | ✅ Selesai | Fondasi project, properties, config, base/entity models, exception handler, DTOs, dan data seeder |
| Agent B | 23-06-2026 | ✅ Selesai | Category CRUD (CategoryRequest, CategoryResponse, CategoryRepository, CategoryService, CategoryServiceImpl, CategoryController) — mvn compile & test sukses |
| Agent C | 23-06-2026 | ✅ Selesai | CRUD lengkap, JPQL search, Specification filter, low-stock, dan stock adjustment |
| Agent D | 23-06-2026 | ✅ Selesai | JWT Security, AuthController, DashboardController, Bulk Operations, OpenAPI Config, circular dependency fixed, mvn compile & test success |
| Agent E | 23-06-2026 | ✅ Selesai | Setup Angular project, environment setup, core models, generic ApiService & LoadingService, interceptors placeholders, npm run build success |
| Agent F | 23-06-2026 | ✅ Selesai | ProductService & CategoryService, ProductListComponent (search, filter, pagination, sorting), ProductDetailComponent, routes configured, npm run build success |
| Agent G | 23-06-2026 | ✅ Selesai | AuthService, LoginComponent, 3 interceptors (auth, loading, error), AuthGuard, login route added, npm run build success |
| Agent H | 23-06-2026 | ✅ Selesai | ProductFormComponent, NavbarComponent, delete functionality in ProductListComponent, app.component.ts refactor, routes completed, build successful |


---

*AGENTS.md — Product Catalog Full-Stack | Politeknik Negeri Malang Kampus Lumajang*
*Dibuat berdasarkan: Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf + Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf*
