# PROMPT VERIFIKASI — Product Catalog Full-Stack
# Gunakan prompt ini untuk mengecek hasil kerja setiap agent

---

## 🔍 CARA PAKAI

1. Copy prompt sesuai agent yang mau dicek
2. Paste ke Claude baru (atau Opus untuk hasil terbaik)
3. Upload kedua PDF modul
4. Upload / paste kode yang sudah dibuat agent
5. Kirim → baca laporan verifikasi

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT A
## Spring Boot: Shared Infrastructure
## ═══════════════════════════════════════════

```
Kamu adalah code reviewer senior untuk proyek Spring Boot.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode yang sudah dibuat untuk Agent A (Shared Infrastructure).
Tugasmu: verifikasi apakah kode ini sudah sesuai dengan modul PDF.

[PASTE KODE DI SINI — semua file Agent A]

Cek hal-hal berikut dan beri laporan DETAIL:

STRUKTUR:
□ Package structure sudah sesuai modul? (config, exception, dto, model, repository, service, controller)
□ Semua file yang diminta modul sudah ada?

ENTITY:
□ Category.java — semua field ada? (id, name, description, imageUrl, active, products)
□ Category.java — annotation lengkap? (@Entity, @Table, @OneToMany, Lombok)
□ Product.java — semua field ada? (id, name, sku, description, price, stock, imageUrl, status, category)
□ Product.java — ProductStatus enum ada? (ACTIVE, INACTIVE, OUT_OF_STOCK)
□ Product.java — index ada? (name, category_id, sku)
□ Auditable.java — @CreatedDate, @LastModifiedDate, @CreatedBy, @LastModifiedBy ada?
□ @EntityListeners(AuditingEntityListener.class) ada di Auditable?

EXCEPTION HIERARCHY:
□ BaseApiException.java ada dan abstract?
□ ResourceNotFoundException menggunakan format pesan "{resource} tidak ditemukan dengan {field}: '{value}'"?
□ ConflictException dengan HttpStatus.CONFLICT?
□ BusinessException dengan HttpStatus.UNPROCESSABLE_ENTITY?
□ GlobalExceptionHandler menggunakan @RestControllerAdvice?
□ Handler untuk: BaseApiException, MethodArgumentNotValidException, MethodArgumentTypeMismatchException, HttpMessageNotReadableException, MissingServletRequestParameterException, Exception (catch-all)?

DTO:
□ ApiResponse memiliki field: success, message, data, errors, timestamp?
□ ApiResponse.success(T data) static method ada?
□ ApiResponse.success(String msg, T data) static method ada?
□ ApiResponse.error(String msg, Object errors) static method ada?
□ PageResponse.from(Page<T> p) static factory method ada?
□ PageResponse field: content, page, size, totalElements, totalPages, first, last, empty?

CONFIG:
□ AppConfig.java ada ModelMapper bean dengan MatchingStrategies.STRICT?
□ @EnableJpaAuditing ada di AppConfig?
□ AuditorAware bean ada dengan return Optional.of("system")?
□ DataSeeder @Profile("dev") dan skip jika data sudah ada?
□ DataSeeder membuat 3 kategori dan 6 produk sesuai modul?

APPLICATION PROPERTIES:
□ context-path=/api ada?
□ spring.profiles.active=dev ada?
□ H2 console enabled di application-dev.properties?
□ springdoc swagger-ui path dikonfigurasi?

CHECKPOINT TEKNIS:
□ Apakah ada dependency yang kurang di pom.xml?
□ Apakah ada potensi compile error?
□ Apakah ada import yang missing?

FORMAT LAPORAN:
Berikan laporan dalam format:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item

Kemudian di bagian akhir:
RINGKASAN: X dari Y item lulus
WAJIB DIPERBAIKI SEBELUM LANJUT: [list item yang ❌]
REKOMENDASI: [saran perbaikan]
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT B
## Spring Boot: Category Feature
## ═══════════════════════════════════════════

```
Kamu adalah code reviewer senior untuk proyek Spring Boot.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent B (Category Feature).
Tugasmu: verifikasi apakah kode ini sudah sesuai dengan modul PDF.

[PASTE KODE DI SINI — CategoryRequest, CategoryResponse, CategoryRepository, CategoryService, CategoryServiceImpl, CategoryController]

Cek hal-hal berikut:

DTO:
□ CategoryRequest: @NotBlank + @Size(min=2, max=100) di field name?
□ CategoryRequest: @Size(max=255) di description?
□ CategoryRequest: @Pattern(^(https?://).+) di imageUrl?
□ CategoryResponse: semua field ada? (id, name, description, imageUrl, active, productCount, createdAt, updatedAt)
□ productCount ada di CategoryResponse (bukan di entity)?

REPOSITORY:
□ findByNameIgnoreCase(String name) ada?
□ existsByNameIgnoreCase(String name) ada?
□ existsByNameIgnoreCaseAndIdNot(String name, Long id) ada?
□ findByActiveTrue() ada?
□ findByNameContainingIgnoreCase(String keyword) ada?
□ countActiveProductsByCategoryId(@Param) ada dengan @Query yang benar?

SERVICE:
□ Interface CategoryService ada dengan semua method? (findAll, findAllActive, search, findById, create, update, toggleActive, delete)
□ @Transactional(readOnly=true) di class level CategoryServiceImpl?
□ @Transactional (tanpa readOnly) di method: create, update, toggleActive, delete?
□ create() cek duplikat nama → throw ConflictException?
□ update() cek duplikat nama kecuali diri sendiri → throw ConflictException?
□ delete() cek products tidak kosong → throw BusinessException("CATEGORY_HAS_PRODUCTS")?
□ toResponse() private helper method set productCount dari repository query?

CONTROLLER:
□ @RequestMapping("/v1/categories") — BUKAN "/api/v1/categories"?
□ GET / → support query param keyword dan activeOnly?
□ GET /{id} → 200?
□ POST / → 201 Created + Location header menggunakan ServletUriComponentsBuilder?
□ PUT /{id} → 200?
□ PATCH /{id}/toggle-active → 200?
□ DELETE /{id} → 200?
□ @Valid di POST dan PUT?
□ Semua return ResponseEntity<ApiResponse<T>>?

ATURAN BISNIS:
□ POST nama duplikat → 409 (bukan 400 atau 500)?
□ DELETE kategori berisi produk → 422 dengan errorCode CATEGORY_HAS_PRODUCTS?
□ GET /categories/9999 → 404 dengan errorCode RESOURCE_NOT_FOUND?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item
RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT C
## Spring Boot: Product Feature
## ═══════════════════════════════════════════

```
Kamu adalah code reviewer senior untuk proyek Spring Boot.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent C (Product Feature).
Tugasmu: verifikasi apakah kode sudah sesuai modul PDF.

[PASTE KODE DI SINI]

Cek hal-hal berikut:

DTO:
□ ProductRequest: semua constraint ada? (@NotBlank, @Size, @Pattern untuk SKU, @NotNull, @DecimalMin, @DecimalMax, @Min, @Max)
□ ProductRequest: SKU pattern benar? (^[A-Z0-9\-]{3,30}$)
□ ProductRequest: imageUrl pattern benar? (^(https?://).+)
□ ProductResponse: semua field ada? (id, name, sku, description, price, stock, imageUrl, status, categoryId, categoryName, createdAt, updatedAt)
□ ProductResponse: getStockLabel() method ada dengan 4 kondisi? (HABIS=0, KRITIS≤5, TERBATAS≤20, TERSEDIA)
□ ProductFilter: semua field ada? (keyword, categoryId, minPrice, maxPrice, status, maxStock)

REPOSITORY:
□ Extends JpaSpecificationExecutor<Product>?
□ findBySku(String sku) → Optional<Product>?
□ existsBySku(String sku)?
□ existsBySkuAndIdNot(String sku, Long id)?
□ findByStockLessThanEqualAndStatus(Integer threshold, ProductStatus status)?
□ searchActive() @Query dengan JOIN FETCH? Parameter: kw, catId, minPrice, maxPrice, Pageable?
□ searchActive() menggunakan :kw IS NULL OR ... untuk handle null?
□ decrementStock() @Modifying @Transactional dengan kondisi stock >= qty?
□ incrementStock() @Modifying @Transactional?
□ countByStatus(ProductStatus status) ada? ← dibutuhkan Agent D
□ getPriceStatsByCategory() @Query ada? ← dibutuhkan Agent D

SPECIFICATION:
□ ProductSpecification.java ada?
□ hasStatus() — default ke ACTIVE jika null?
□ nameContains() — search di name DAN description?
□ inCategory() — null-safe?
□ priceBetween() — handle min=null, max=null, keduanya ada?
□ stockAtMost() — null-safe?
□ fromFilter(ProductFilter) — composable dengan Specification.where().and()?

SERVICE:
□ @Transactional(readOnly=true) di class level?
□ findAll() menggunakan PageResponse.from()?
□ create() cek SKU unik → ConflictException?
□ create() cek categoryId exists → ResourceNotFoundException?
□ partialUpdate() hanya update field yang tidak null?
□ changeStatus() try-catch IllegalArgumentException → BusinessException("INVALID_STATUS")?
□ adjustStock() cek delta > 0 → BusinessException("INVALID_QUANTITY")?
□ adjustStock() decrement: cek stock >= delta → BusinessException("INSUFFICIENT_STOCK")?
□ toResponse() set categoryId DAN categoryName dari relasi?

CONTROLLER:
□ @RequestMapping("/v1/products")?
□ GET / dengan batasi size max 50?
□ GET /search dengan parameter: keyword, categoryId, minPrice, maxPrice, page, size?
□ GET /filter dengan @ModelAttribute ProductFilter?
□ GET /low-stock dengan @RequestParam threshold default 10?
□ POST / return 201 + Location header?
□ PATCH /{id} tanpa @Valid (partial update)?
□ PATCH /{id}/status dengan @RequestParam String status?
□ PATCH /{id}/stock dengan @RequestParam int delta dan operation?
□ 13 endpoint total ada semua?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item
RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT D
## Spring Boot: Security + Advanced
## ═══════════════════════════════════════════

```
Kamu adalah security-focused code reviewer senior untuk Spring Boot + JWT.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent D (Security + Advanced).
Ini adalah bagian PALING KRITIS — cek dengan sangat teliti.

[PASTE KODE DI SINI — SecurityConfig, JwtService, JwtAuthFilter, AuthController, DashboardController, BulkStatusRequest, BulkOperationResult]

Cek hal-hal berikut:

DEPENDENCY:
□ spring-boot-starter-security ada di pom.xml?
□ jjwt-api 0.12.5 ada?
□ jjwt-impl 0.12.5 (scope runtime) ada?
□ jjwt-jackson 0.12.5 (scope runtime) ada?

CORS — CEK INI DULU:
□ CorsConfig.java TIDAK ADA (sudah dihapus)?
□ CORS hanya didefinisikan di SecurityConfig via corsConfigurationSource() bean?
□ allowedOrigin: http://localhost:4200?
□ allowCredentials: true?
□ allowedMethods: * atau semua method HTTP?

SECURITY CONFIG:
□ @EnableWebSecurity ada?
□ SessionCreationPolicy.STATELESS?
□ CSRF disabled?
□ /api/auth/** → permitAll?
□ GET /api/v1/products/** → permitAll?
□ GET /api/v1/categories/** → permitAll?
□ /api/swagger-ui/**, /api/v3/** → permitAll?
□ anyRequest() → authenticated()?
□ addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)?
□ InMemoryUserDetailsManager dengan user/user123 (ROLE_USER) dan admin/admin123 (ROLE_USER + ROLE_ADMIN)?
□ BCryptPasswordEncoder bean ada?
□ AuthenticationManager bean ada?

JWT SERVICE:
□ @Value untuk secret key dengan default value?
□ @Value untuk expiration (1800000ms = 30 menit)?
□ @Value untuk refresh expiration (604800000ms = 7 hari)?
□ generateAccessToken() menambahkan "roles" ke claims?
□ generateRefreshToken() tanpa extra claims?
□ isTokenValid() cek username DAN !isTokenExpired()?
□ getSigningKey() menggunakan Keys.hmacShaKeyFor()?

JWT AUTH FILTER:
□ Extends OncePerRequestFilter?
□ Cek Authorization header starts with "Bearer "?
□ Extract token dengan substring(7)?
□ Cek SecurityContextHolder.getContext().getAuthentication() == null sebelum set?
□ Set details dengan WebAuthenticationDetailsSource?
□ chain.doFilter() dipanggil di semua path (termasuk jika tidak ada token)?

AUTH CONTROLLER:
□ @RequestMapping("/auth") — TANPA /v1?
□ POST /login ada?
□ POST /refresh ADA? ← INI SERING TERLEWAT, cek dengan teliti
□ /refresh: validasi refreshToken tidak null/blank?
□ /refresh: verifikasi token valid sebelum generate baru?
□ /refresh: return 401 jika token invalid/expired?
□ Response login: accessToken, refreshToken, tokenType:"Bearer", expiresIn:1800?
□ Login gagal → 401 (bukan 400 atau 500)?

DASHBOARD:
□ GET /v1/dashboard/summary ada?
□ totalProducts menggunakan productRepo.count()?
□ activeProducts menggunakan countByStatus(ACTIVE)?
□ criticalStockCount menggunakan findByStockLessThanEqualAndStatus(5, ACTIVE)?
□ priceStatsByCategory menggunakan getPriceStatsByCategory()?
□ GET /v1/dashboard/low-stock-alert ada?
□ @Transactional(readOnly=true) di DashboardController?

BULK OPERATIONS:
□ BulkStatusRequest: @NotEmpty productIds?
□ BulkStatusRequest: @Size(max=100) productIds?
□ BulkStatusRequest: @Pattern untuk validasi status value?
□ POST /v1/products/bulk-status ada di ProductController?
□ DELETE /v1/products/bulk ada di ProductController?
□ Implementasi bulk: loop + try-catch per item (bukan transaction 1x untuk semua)?
□ BulkOperationResult: totalRequested, succeeded, failed, successIds, errorMessages?
□ Bulk selalu return 200 (bukan 207 atau error)?

POTENSI BUG KRITIS:
□ Tidak ada circular dependency antara SecurityConfig dan JwtAuthFilter?
□ JwtAuthFilter tidak @Autowired SecurityConfig (hindari circular)?
□ UserDetailsService di SecurityConfig dan JwtAuthFilter merujuk ke bean yang sama?
□ Secret key panjangnya cukup untuk HMAC-SHA (minimal 32 karakter)?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item

KHUSUS UNTUK AGENT D — tambahkan seksi:
🔒 SECURITY RISK: apakah ada celah keamanan yang obvious?
🔄 INTEGRASI ANGULAR: apakah endpoint sudah kompatibel dengan yang diharapkan Angular?

RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT E
## Angular: Infrastructure
## ═══════════════════════════════════════════

```
Kamu adalah Angular code reviewer senior.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent E (Angular Infrastructure).
Tugasmu: verifikasi apakah kode sudah sesuai modul PDF.

[PASTE KODE DI SINI — environment.ts, app.config.ts, app.routes.ts, models, api.service.ts, loading.service.ts, interceptor placeholders]

Cek hal-hal berikut:

ENVIRONMENT:
□ apiBaseUrl: 'http://localhost:8080/api'?
□ apiVersion: 'v1'?
□ tokenKey: 'pcat_access_token'?
□ refreshKey: 'pcat_refresh_token'?
□ enableLogging: boolean ada?

MODELS — api-response.model.ts:
□ ApiResponse<T> interface: success, message, data, errors, timestamp?
□ PageResponse<T> interface: content, page, size, totalElements, totalPages, first, last, empty?

MODELS — product.model.ts:
□ ProductStatus type: 'ACTIVE' | 'INACTIVE' | 'OUT_OF_STOCK'?
□ Product interface: semua field ada? (id, name, sku, description, price, stock, imageUrl, status, categoryId, categoryName, stockLabel, createdAt, updatedAt)
□ Category interface: id, name, description, imageUrl, active, productCount?
□ ProductRequest interface ada?
□ ProductFilter interface ada?

MODELS — auth.model.ts:
□ LoginRequest: username, password?
□ AuthResponse: accessToken, refreshToken, tokenType, expiresIn?
□ JwtPayload: sub, roles, exp, iat?

API SERVICE:
□ inject(HttpClient) — bukan constructor injection?
□ baseUrl = apiBaseUrl + '/' + apiVersion?
□ url(path) helper ada?
□ params(obj) HttpParams builder — skip null/undefined/''?
□ get<T>() — unwrap ApiResponse<T> via map(r => r.data)?
□ getFull<T>() — return full ApiResponse<T>?
□ post<T>() — unwrap?
□ postFull<T>() — return full?
□ put<T>() — unwrap?
□ patch<T>() — body optional (body ?? {})?
□ delete<T>() — unwrap?

LOADING SERVICE:
□ BehaviorSubject<number> private count$?
□ isLoading$: pipe(map(count => count > 0), distinctUntilChanged())?
□ increment(), decrement() (dengan Math.max(0,...)), reset()?
□ isLoading getter sync?

APP CONFIG:
□ provideRouter dengan withComponentInputBinding()?
□ provideAnimations()?
□ provideHttpClient dengan withFetch() dan withInterceptors()?
□ 3 interceptor didaftarkan: [authInterceptor, loadingInterceptor, errorInterceptor]?
□ Urutan interceptor benar: auth dulu, lalu loading, lalu error?

INTERCEPTOR PLACEHOLDERS:
□ 3 file ada: auth.interceptor.ts, loading.interceptor.ts, error.interceptor.ts?
□ Setiap file export const namaInterceptor: HttpInterceptorFn?
□ Placeholder bisa di-import tanpa error (compile clean)?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item
RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT F
## Angular: Product Catalog Read
## ═══════════════════════════════════════════

```
Kamu adalah Angular + RxJS code reviewer senior.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent F (Product Catalog Read).
Perhatikan khusus pattern RxJS karena ini area yang paling sering salah.

[PASTE KODE DI SINI — product.service.ts, category.service.ts, product-list component, product-detail component]

Cek hal-hal berikut:

PRODUCT SERVICE:
□ inject(ApiService) — bukan inject(HttpClient) langsung?
□ getAll() call api.get('/products') dengan params page/size/sortBy/dir?
□ getById() call api.get('/products/${id}')?
□ search() build params hanya untuk field yang ada (if keyword, if categoryId, dll)?
□ create(), update(), partialUpdate(), delete() semua ada?

CATEGORY SERVICE:
□ inject(ApiService)?
□ private categories$ dengan shareReplay(1)? ← penting untuk cache
□ getAll() return this.categories$ (bukan buat request baru setiap call)?

PRODUCT LIST COMPONENT:
□ standalone: true?
□ inject(ProductService), inject(CategoryService), inject(LoadingService), inject(DestroyRef)?
□ FormControl untuk search, category, sort, direction?
□ page$: BehaviorSubject<number>(0)?
□ products$: Observable<Product[]>?
□ categories$: Observable<Category[]> dari categorySvc.getAll()?

RxJS PIPELINE — INI YANG PALING PENTING:
□ searchCtrl.valueChanges pipe: startWith(''), debounceTime(400), distinctUntilChanged()?
□ categoryCtrl.valueChanges pipe: startWith(null)?
□ sortCtrl.valueChanges pipe: startWith('name')?
□ dirCtrl.valueChanges pipe: startWith('asc')?
□ combineLatest dari semua filters digabungkan ke filters$?
□ combineLatest([filters$, page$]) untuk products$?
□ switchMap digunakan (BUKAN mergeMap atau concatMap)?
□ Kondisi: jika ada keyword/categoryId → pakai search(), else → pakai getAll()?
□ tap(page => this.totalItems = page.totalElements) ada?
□ map(page => page.content) untuk extract array?
□ catchError → return of([])?
□ Reset page: combineLatest search+category changes → page$.next(0) dengan takeUntilDestroyed?

TEMPLATE PRODUCT LIST:
□ Async pipe digunakan untuk products$ dan categories$?
□ MatPaginator dengan [length]="totalItems" dan (page)="onPageChange($event)"?
□ mat-progress-bar dengan *ngIf="loading.isLoading$ | async"?
□ *ngFor dengan trackBy: trackById?
□ Empty state *ngIf="products.length === 0"?
□ RouterLink ke /products/:id dan /products/:id/edit?
□ MatButtonToggleModule diimport di imports array? ← sering terlewat

PRODUCT DETAIL COMPONENT:
□ standalone: true?
□ Menggunakan ActivatedRoute.paramMap (Observable) bukan snapshot?
□ pipe: map(params => Number(params.get('id'))), distinctUntilChanged(), switchMap?
□ catchError → EMPTY (bukan of(null))?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item

KHUSUS AGENT F — tambahkan seksi:
🔄 RxJS CORRECTNESS: apakah ada pattern RxJS yang salah atau memory leak?

RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT G
## Angular: Auth System
## ═══════════════════════════════════════════

```
Kamu adalah Angular security + RxJS code reviewer senior.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent G (Auth System).
Ini bagian PALING KRITIS di Angular — cek sangat teliti terutama interceptor.

[PASTE KODE DI SINI — auth.service.ts, auth.interceptor.ts, loading.interceptor.ts, error.interceptor.ts, auth.guard.ts, login.component.ts]

Cek hal-hal berikut:

AUTH SERVICE:
□ authUrl = environment.apiBaseUrl + '/auth' — TANPA /v1?
□ inject(HttpClient) langsung — BUKAN inject(ApiService)?
□ private user$: BehaviorSubject<JwtPayload | null>?
□ Inisialisasi user$ dengan decodeStoredToken()?
□ isLoggedIn$: map(u => !!u)?
□ currentUser$: this.user$.asObservable()?
□ login() POST ke authUrl + '/login'?
□ login() tap: simpan ke localStorage tokenKey DAN refreshKey?
□ login() tap: user$.next(decodeToken(accessToken))?
□ refreshToken() ambil dari localStorage refreshKey?
□ refreshToken() POST ke authUrl + '/refresh'?
□ refreshToken() tap: update localStorage tokenKey?
□ refreshToken() catchError: panggil logout() lalu throwError?
□ logout() hapus tokenKey DAN refreshKey dari localStorage?
□ logout() user$.next(null)?
□ logout() navigate('/login')?
□ getAccessToken() return localStorage.getItem(tokenKey)?
□ hasRole() cek this.user$.value?.roles.some()?
□ decodeStoredToken() dalam try-catch (return null jika error)?
□ import { jwtDecode } from 'jwt-decode' — named import bukan default?

AUTH INTERCEPTOR — KRITIS:
□ Daftar PUBLIC urls ada? (['/auth/login', '/auth/register'])?
□ Skip jika URL bukan API (bukan starts with apiBaseUrl)?
□ Skip jika URL adalah public endpoint?
□ Inject token via req.clone({ setHeaders: { Authorization: 'Bearer ' + token } })?
□ catchError HttpErrorResponse?
□ Jika 401 DAN bukan /auth/refresh → trigger refreshToken()?
□ switchMap dari refreshToken() → next(req baru dengan token baru)?
□ catchError refresh gagal → auth.logout() + throwError?
□ CEK INFINITE LOOP: kondisi !req.url.includes('/auth/refresh') ada? ← WAJIB
□ Jika 401 DAN sudah /auth/refresh → langsung throwError (TIDAK trigger refresh lagi)?

LOADING INTERCEPTOR:
□ Cek header X-Skip-Loading ada?
□ Jika ada X-Skip-Loading: next(req tanpa header itu) dan TIDAK increment?
□ loading.increment() sebelum next()?
□ loading.decrement() di finalize()?
□ finalize() selalu jalan (termasuk saat error)?

ERROR INTERCEPTOR:
□ retry({ count: 2, delay: ... }) ada?
□ retry HANYA untuk status 0 dan 503 (throw untuk status lain)?
□ delay: timer(1000 * attemptIndex)?
□ catchError HttpErrorResponse?
□ status 0 → snackBar 'Tidak ada koneksi' duration: 0?
□ status 403 → snackBar + navigate('/forbidden')?
□ status 409, 422 → snackBar dengan err.error?.message?
□ status 500 → snackBar 'Server bermasalah'?
□ 400 TIDAK dihandle di sini (biarkan komponen yang handle)?
□ 401 TIDAK dihandle di sini (sudah di auth interceptor)?
□ throwError(() => err) di semua path?

AUTH GUARD:
□ CanActivateFn (bukan class)?
□ inject(AuthService) dan inject(Router)?
□ return auth.isLoggedIn$.pipe(take(1), map(...))?
□ Jika tidak login: router.createUrlTree(['/login'], { queryParams: { returnUrl: state.url } })?
□ take(1) ada untuk unsubscribe otomatis?

LOGIN COMPONENT:
□ standalone: true?
□ Menggunakan FormBuilder (inject)?
□ username: [Validators.required]?
□ password: [Validators.required]?
□ isLoading: boolean state ada?
□ showPassword: boolean untuk toggle visibility?
□ serverError: string | null untuk error dari backend?
□ onSubmit() cek form.invalid → markAllAsTouched() → return?
□ finalize(() => this.isLoading = false)?
□ next: navigate ke returnUrl atau '/products'?
□ error: set serverError dari err.error?.message?
□ Template: show/hide password toggle ada?
□ Template: disabled saat form.invalid ATAU isLoading?
□ Template: tampilkan serverError dengan *ngIf?
□ Template: hint 'Dev: user/user123 | admin/admin123' ada?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item

KHUSUS AGENT G — tambahkan seksi:
🔒 SECURITY CHECK: apakah ada token yang bocor ke console? Race condition?
🔄 INFINITE LOOP RISK: apakah interceptor bisa masuk loop tak terbatas?

RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI AGENT H
## Angular: CRUD Forms + Finalisasi
## ═══════════════════════════════════════════

```
Kamu adalah Angular code reviewer senior.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Di bawah ini adalah kode Agent H (CRUD Forms + Finalisasi).

[PASTE KODE DI SINI — product-form component, product-list (updated), navbar, app.component, app.routes.ts]

Cek hal-hal berikut:

PRODUCT FORM COMPONENT:
□ standalone: true?
□ isEditMode: boolean, editId: number | null?
□ isLoading: boolean (saat prefill), isSaving: boolean (saat submit)?
□ serverFieldErrors: Record<string, string>?
□ serverError: string | null?
□ categories$ = categorySvc.getAll()?
□ Form controls: name (required, min3, max200), sku (opsional), description (max2000), price (required, min0.01), stock (required, min0, max99999), imageUrl (opsional), categoryId (required)?
□ ngOnInit: cek route.snapshot.paramMap.get('id')?
□ loadProduct(): patchValue semua field? Handle 404 dengan navigate('/products')?
□ onSubmit(): form.invalid → markAllAsTouched → return?
□ onSubmit(): isEditMode → update(), else → create()?
□ onSubmit(): error 400 → set serverFieldErrors dari err.error?.errors?
□ onSubmit(): error 409 → set serverError, cek jika SKU conflict?
□ getServerError(field) helper ada?
□ Redirect setelah berhasil: ke /products/:id (bukan ke list)?
□ snackBar sukses dengan nama produk?

TEMPLATE PRODUCT FORM:
□ Global error banner untuk serverError?
□ Client-side error DAN server-side error per field?
□ Loading state saat prefill (mat-spinner atau teks)?
□ Tombol submit disabled saat form.invalid ATAU isSaving?
□ Spinner di tombol saat isSaving?
□ Label tombol berubah: 'Simpan' vs 'Perbarui' vs 'Menyimpan...'?
□ Tombol Batal routerLink ke /products?
□ Prefix Rp di field harga?

PRODUCT LIST (DELETE — UPDATE):
□ Refactor: products: Product[] local array ada?
□ products$ di-subscribe dan assign ke this.products?
□ subscribe menggunakan takeUntilDestroyed?
□ Template menggunakan *ngFor products (array), bukan products$ | async?
□ deleteProduct(product, event) ada?
□ event.stopPropagation() dipanggil?
□ window.confirm() untuk konfirmasi?
□ Optimistic: splice dulu dari array, totalItems--?
□ Error: rollback splice, totalItems++?
□ snackBar sukses dan error?
□ Tombol Delete di template dengan (click)="deleteProduct(p, $event)"?

NAVBAR COMPONENT:
□ standalone: true?
□ inject(AuthService)?
□ isLoggedIn$ dari auth.isLoggedIn$?
□ username$ dari auth.currentUser$.pipe(map(u => u?.sub ?? 'User'))?
□ Template: mat-toolbar?
□ Template: *ngIf="isLoggedIn$ | async" untuk user menu?
□ Template: ng-template #loginLink untuk tombol Masuk?
□ Template: mat-menu dengan Tambah Produk dan Keluar?
□ logout() memanggil auth.logout()?
□ MatMenuModule diimport?
□ MatDividerModule diimport? ← sering terlewat

APP COMPONENT FINAL:
□ NavbarComponent diimport dan dipakai di template?
□ mat-progress-bar global dengan class fixed position?
□ router-outlet ada?
□ loading = inject(LoadingService)?

ROUTES FINAL:
□ '' → redirect ke '/products'?
□ 'login' → LoginComponent (lazy)?
□ 'products' → canActivate: [authGuard]?
□ 'products/create' → ProductFormComponent (lazy)?
□ 'products/:id' → ProductDetailComponent (lazy)?
□ 'products/:id/edit' → ProductFormComponent (lazy)?
□ '**' → redirect ke '/products'?
□ Semua loadComponent menggunakan lazy import (bukan direct import)?

FORMAT LAPORAN:
✅ LULUS / ❌ GAGAL / ⚠️ PERLU PERBAIKAN per item
RINGKASAN, WAJIB DIPERBAIKI, REKOMENDASI
```

---

## ═══════════════════════════════════════════
## PROMPT VERIFIKASI E2E FINAL
## Cek Integrasi Keseluruhan
## ═══════════════════════════════════════════

```
Kamu adalah full-stack integration reviewer.

Saya upload 2 file PDF modul praktikum:
1. Modul_Praktikum_Spring_Boot_REST_API_JPA_CRUD.pdf
2. Modul_Praktikum_Integrasi_Angular_Spring_Boot.pdf

Semua agent sudah selesai. Di bawah ini saya paste struktur file dan
kode-kode kunci dari kedua aplikasi.

[PASTE DI SINI:
- CorsConfig / SecurityConfig dari Spring Boot
- AuthController dari Spring Boot
- environment.ts dari Angular
- auth.service.ts dari Angular
- auth.interceptor.ts dari Angular
- app.routes.ts dari Angular
]

Cek integrasi end-to-end berikut:

CORS:
□ Backend: allowedOrigin http://localhost:4200?
□ Backend: allowCredentials true?
□ Backend: OPTIONS method diizinkan (untuk preflight)?
□ Backend: Authorization header diizinkan?
□ Tidak ada dua CORS config yang konflik?

URL CONSISTENCY:
□ Angular apiBaseUrl: 'http://localhost:8080/api'?
□ Angular apiVersion: 'v1'?
□ ApiService baseUrl = apiBaseUrl + '/' + apiVersion = 'http://localhost:8080/api/v1'?
□ AuthService authUrl = apiBaseUrl + '/auth' = 'http://localhost:8080/api/auth'?
□ Backend AuthController @RequestMapping('/auth') dengan context-path /api → 'http://localhost:8080/api/auth'?
□ Backend ProductController @RequestMapping('/v1/products') → 'http://localhost:8080/api/v1/products'?
□ Semua URL konsisten?

AUTH FLOW:
□ Angular POST ke 'http://localhost:8080/api/auth/login'?
□ Backend endpoint 'POST /api/auth/login' ada?
□ Angular POST ke 'http://localhost:8080/api/auth/refresh'?
□ Backend endpoint 'POST /api/auth/refresh' ada?
□ Response format backend: { success, data: { accessToken, refreshToken, tokenType, expiresIn } }?
□ Angular AuthService: map(res => res.data) untuk extract AuthResponse?

TOKEN STORAGE:
□ Angular simpan di localStorage dengan key 'pcat_access_token'?
□ Angular simpan refresh di 'pcat_refresh_token'?
□ Auth interceptor baca dari getAccessToken() → localStorage.getItem('pcat_access_token')?

PROTECTED ROUTES:
□ Angular: /products dan turunannya butuh login?
□ Backend: POST/PUT/DELETE /v1/products butuh Bearer token?
□ Backend: GET /v1/products TIDAK butuh token?

DATA SHAPE COMPATIBILITY:
□ Backend ApiResponse<T> fields: success, message, data, errors, timestamp?
□ Angular ApiResponse<T> interface: success, message, data, errors, timestamp?
□ Backend PageResponse fields: content, page, size, totalElements, totalPages, first, last, empty?
□ Angular PageResponse<T> interface: semua field sama?
□ Backend ProductResponse: stockLabel computed field ada? (Angular menggunakannya di template)
□ Angular Product interface: stockLabel: string ada?

FORMAT LAPORAN:
✅ KOMPATIBEL / ❌ INKOMPATIBEL / ⚠️ PERLU CEK per item

RINGKASAN INTEGRASI:
- Total item dicek: X
- Kompatibel: Y
- Inkompatibel: Z

RISIKO TERTINGGI: [list masalah yang paling mungkin menyebabkan bug saat runtime]
REKOMENDASI SEBELUM DEMO: [list fix prioritas]
```

---

## 💡 TIPS PENGGUNAAN

### Pakai model terbaik untuk cek yang paling kritis:
- Agent D dan G → gunakan Opus untuk verifikasi
- E2E Final → gunakan Opus
- Agent A, B, E → Sonnet sudah cukup

### Kapan jalankan verifikasi:
- Setelah setiap agent selesai (bukan di akhir semua)
- Jika checkpoint agent gagal, jalankan prompt verifikasi untuk cari penyebabnya

### Cara upload kode:
- Copy semua file yang relevan dari folder agent
- Paste sebagai satu blok besar di bagian [PASTE KODE DI SINI]
- Atau upload sebagai file .txt / .java / .ts

### Jika verifikasi menemukan ❌:
1. Catat semua item ❌
2. Buka chat baru dengan agent yang sama
3. Paste kode lama + laporan verifikasi
4. Minta agent perbaiki item ❌ saja (bukan buat ulang semua)
