# Tổng Hợp Chi Tiết Dự Án Backend: `ecommerce-core` (GreenHarvest)

> **Tài liệu onboarding toàn diện** — được tổng hợp trực tiếp từ toàn bộ mã nguồn hiện có trong workspace (`57` files trong `src/`, `build.gradle`, `settings.gradle`, `HELP.md`, `gradle-wrapper.properties`).  
> Mục tiêu: giúp bạn và thành viên mới nắm toàn bộ kiến trúc, database, API, luồng bảo mật, dữ liệu mẫu, những phần đã hoàn thiện và các lỗi/việc dang dở **trong vòng ~30 phút**.

---

## Mục Lục

1. [Tổng Quan & Lịch Sử Phát Triển](#1-tổng-quan--lịch-sử-phát-triển)
2. [Tech Stack & Cấu Hình Môi Trường](#2-tech-stack--cấu-hình-môi-trường)
3. [Kiến Trúc Tổng Thể & Quy Ước Thiết Kế](#3-kiến-trúc-tổng-thể--quy-ước-thiết-kế)
4. [Bản Đồ Toàn Bộ File Trong Dự Án](#4-bản-đồ-toàn-bộ-file-trong-dự-án)
5. [Thiết Kế Cơ Sở Dữ Liệu (Entities & Schema)](#5-thiết-kế-cơ-sở-dữ-liệu-entities--schema)
6. [Chi Tiết Module Account & Auth (Xác Thực & Bảo Mật)](#6-chi-tiết-module-account--auth-xác-thực--bảo-mật)
7. [Chi Tiết Module Product (Catalog, Variants, Inventory, Search)](#7-chi-tiết-module-product-catalog-variants-inventory-search)
8. [Utilities & Redis Sequence Generators](#8-utilities--redis-sequence-generators)
9. [Dữ Liệu Seed (`DatabaseSeeder` & `seed-products.json`)](#9-dữ-liệu-seed-databaseseeder--seed-productsjson)
10. [Tổng Hợp Toàn Bộ API Endpoints](#10-tổng-hợp-toàn-bộ-api-endpoints)
11. [Hiện Trạng Dự Án: Đã Xong vs. Dang Dở / Bug Cần Lưu Ý](#11-hiện-trạng-dự-án-đã-xong-vs-dang-dở--bug-cần-lưu-ý)
12. [Lộ Trình Đọc Code Trong 30 Phút & Bước Tiếp Theo](#12-lộ-trình-đọc-code-trong-30-phút--bước-tiếp-theo)

---

## 1. Tổng Quan & Lịch Sử Phát Triển

* **Tên dự án:** `ecommerce-core` (`spring.application.name=e-commerce`), domain thực phẩm hữu cơ **GreenHarvest** (rau củ, trái cây hữu cơ, thảo mộc, nấm, thực phẩm đông lạnh, hạt & ngũ cốc).
* **Tác giả (theo header code):** Hao, Gia Tran (Copyright © 2026 IUH).
* **Git:** Thư mục hiện tại **không khởi tạo Git** (`.git` không tồn tại), toàn bộ lịch sử được nhận diện qua timestamp và header ngày tạo file:
  * **12/06/2026:** Khởi tạo project Spring Boot Gradle (`ECommerceApplication.java`, `ECommerceApplicationTests.java`).
  * **17/06 – 22/06/2026:** Xây dựng module `account` (`User`, `Role`, `Permission`, `UserProfile`, `Address`, `AccountStatus`, `UserService`, `UserCodeGeneratorService`) và DTO đăng ký/đăng nhập.
  * **30/06 – 10/07/2026:** Xây dựng hệ thống JWT + Refresh Token + Split-Cookie Security (`JwtUtil`, `AuthTokenFilter`, `AuthEntryPointJwt`, `CustomUserDetailsService`, `RefreshToken`, `RefreshTokenService`, `CustomLogoutService`, `AuthController`).
  * **13/07 – 30/07/2026:** Xây dựng `RedisSequenceGenerator`, bộ sinh mã (`CategoryCodeGeneratorService`, `ProductCodeGeneratorService`, `SkuGeneratorService`), toàn bộ module `product` (`Category`, `Product`, `ProductVariant`, `Inventory` + CRUD Controllers/Services/Repositories), cập nhật CORS trong `SecurityConfig` cho Vite React (`localhost:5173`), bắt đầu tạo `DatabaseSeeder` và DTO seed.
  * **14/08/2026 (lần chỉnh sửa cuối cùng):** Hoàn thiện `seed-products.json` (50 sản phẩm / 67 variants), cập nhật `DatabaseSeeder` (bổ sung `isSeasonal`, `isRecommended`, `rating`, `salesCount`, `certifications`, `diets`, `basePrice`), nâng cấp `ProductResponseDTO` thành Java `record`, và viết tính năng tìm kiếm/lọc động (`ProductSearchController`, `ProductSearchService`, `ProductSpecification`).

---

## 2. Tech Stack & Cấu Hình Môi Trường

### 2.1. Build & Dependencies (`build.gradle`, `gradle-wrapper.properties`)
* **Java Toolchain:** Java `17`
* **Gradle Wrapper:** `9.5.1`
* **Spring Boot:** `4.1.0` (lưu ý dùng Jackson 3 namespace `tools.jackson.*` trong `DatabaseSeeder`)
* **Spring Dependency Management:** `1.1.7`
* **Thư viện chính:**
  * `spring-boot-starter-webmvc` (REST API)
  * `spring-boot-starter-data-jpa` + `org.postgresql:postgresql` (ORM & PostgreSQL)
  * `spring-boot-starter-security` (Spring Security filter chain & BCrypt)
  * `spring-boot-starter-validation` (Jakarta Bean Validation)
  * `spring-boot-starter-data-redis` + `spring-data-redis:4.1.0` (`StringRedisTemplate` sinh sequence atomic)
  * `spring-boot-starter-json`
  * `io.jsonwebtoken:jjwt-api / jjwt-impl / jjwt-jackson` `0.12.5` (JWT HMAC-SHA)
  * `org.projectlombok:lombok`
  * Test starters (`data-jpa-test`, `security-test`, `validation-test`, `webmvc-test`, `junit-platform-launcher`)

### 2.2. Cấu Hình Runtime (`src/main/resources/application.properties`)
| Thuộc tính | Giá trị hiện tại | Ghi chú |
|---|---|---|
| `spring.application.name` | `e-commerce` | Tên app |
| `server.port` | `8686` | Cổng chạy server (`http://localhost:8686`) |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5432/e-commerce` | DB PostgreSQL local tên `e-commerce` |
| `spring.datasource.username` | `postgres` | Hardcoded local dev |
| `spring.datasource.password` | `root` | Hardcoded local dev |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate tự cập nhật schema |
| `spring.jpa.show-sql` / `format_sql` | `true` / `true` | Log SQL ra console |
| `spring.sql.init.mode` | `always` | Chế độ init SQL luôn bật (chưa có `data.sql`/`schema.sql`) |
| `jwt.secret` | `U7IJH0LQ9vFVTEdE99jRlL1FcByLwcD9JwLmBtssRHD` | Secret ký JWT HS256 |
| `jwt.expiration` | `3600000` | `1 giờ` (ms) |
| `jwt.refreshExpiration` | `604800000` | `7 ngày` (ms) *(lưu ý: `RefreshTokenService` đang hardcode `86400000`)* |
| Redis | *(mặc định Spring Boot)* | Kết nối `localhost:6379` (chưa khai báo host/port riêng) |

> **Điều kiện để chạy server local:** Cần khởi động đồng thời **PostgreSQL** (port `5432`, đã tạo database `e-commerce`, user `postgres`/`root`) và **Redis** (port `6379`) vì `DatabaseSeeder` chạy ngay lúc khởi động sẽ gọi Redis để sinh mã `CAT-` và `PRD-`.

---

## 3. Kiến Trúc Tổng Thể & Quy Ước Thiết Kế

Dự án tổ chức theo mô hình **Modular Monolith** (Layered Architecture bên trong từng module nghiệp vụ):

```
swe.project.ecommercecore
├── config/          # SecurityConfig (CORS + FilterChain), DatabaseSeeder (CommandLineRunner)
├── utils/           # JwtUtil, RedisSequenceGenerator, *CodeGeneratorService, SkuGeneratorService
└── modules/
    ├── account/     # Entity, Repository, Service quản lý User, Role, Permission, Profile, RefreshToken
    ├── auth/        # Controller, DTO, Security Filter/EntryPoint, UserDetails & Logout service
    └── product/     # Entity, DTO (Request/Response/Seed), Repository (+ Specification), Service, Controller
```

```mermaid
flowchart LR
    FE["Frontend Vite React<br/>(http://localhost:5173)"] -->|CORS + Cookies| CF["CorsFilter<br/>(HIGHEST_PRECEDENCE)"]
    CF --> SEC["Spring Security FilterChain<br/>(Stateless + AuthTokenFilter)"]
    SEC --> AUTH["AuthController<br/>(/api/v1/auth/*)"]
    SEC --> CAT["CategoryController<br/>(/api/v1/categories)"]
    SEC --> PROD["ProductController &<br/>ProductSearchController<br/>(/api/v1/products/*)"]
    SEC --> VAR["ProductVariantController<br/>(/api/v1/products/*/variants,<br/>/api/v1/variants/*)"]
    AUTH --> ACC_SVC["UserService / RefreshTokenService /<br/>CustomUserDetailsService / CustomLogoutService"]
    CAT & PROD & VAR --> PRD_SVC["CategoryService / ProductService /<br/>ProductSearchService / ProductVariantService"]
    ACC_SVC & PRD_SVC --> PG[("PostgreSQL<br/>(JPA / Hibernate + JSONB)")]
    ACC_SVC & PRD_SVC --> REDIS[("Redis<br/>(Atomic Sequences)")]
```

### 4 Quy Ước Kỹ Thuật Cốt Lõi Của Dự Án
1. **Chiến lược Dual-Key (Surrogate Key vs Business Key):**
   * DB dùng UUID (`userId`, `categoryId`, `productId`, `productVariantId`, `inventoryId`) để join nội bộ.
   * API và người dùng giao tiếp qua **Business Code** có cấu trúc sinh từ Redis: `userCode` (`UyyMMdd...`), `categoryCode` (`CAT-...`), `productCode` (`PRD-...`), và `sku` (`PRD-...-ATTR1-ATTR2`).
2. **Split-Cookie JWT (chuẩn OWASP chống XSS & CSRF):**
   * JWT `header.payload.signature` được cắt đôi khi login:
     * `payload_cookie` (`httpOnly=false`) để React đọc thông tin hiển thị UI.
     * `signature_cookie` (`httpOnly=true`) để JS không thể đánh cắp chữ ký; server ghép lại 2 cookie trong `AuthTokenFilter`.
3. **Soft Delete bằng `@SQLRestriction("deleted_at IS NULL")`:**
   * Áp dụng trên `Category`, `Product`, `ProductVariant`. Khi xóa chỉ set `isActive = false` và `deletedAt = LocalDateTime.now()`.
   * Các repository có sẵn native query `findTrashed*()` (`WHERE deleted_at IS NOT NULL`) để bỏ qua `@SQLRestriction`.
4. **Thuộc tính biến thể động bằng PostgreSQL JSONB:**
   * `ProductVariant.attributes` lưu `Map<String, Object>` với `@JdbcTypeCode(SqlTypes.JSON)` và `columnDefinition = "jsonb"`, cho phép mỗi loại nông sản có bộ thuộc tính khác nhau (`weight`+`packaging`, `count`+`format`, `color`, v.v.) mà không phải sửa schema.

---

## 4. Bản Đồ Toàn Bộ File Trong Dự Án

### 4.1. Root, Config & Resources
* [ECommerceApplication.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/ECommerceApplication.java) — Entry point `@SpringBootApplication`.
* [SecurityConfig.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/config/SecurityConfig.java) — Cấu hình `SecurityFilterChain`, `CorsFilter` ưu tiên cao nhất, `BCryptPasswordEncoder`, `AuthenticationManager`, `LogoutHandler`.
* [DatabaseSeeder.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/config/DatabaseSeeder.java) — `CommandLineRunner` đọc `seed-products.json` khi bảng `products` trống.
* [application.properties](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/resources/application.properties) — Cấu hình DB, JPA, JWT, port `8686`.
* [seed-products.json](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/resources/data/seed-products.json) — 819 dòng JSON chứa 10 danh mục, 50 sản phẩm, 67 variants.
* [ECommerceApplicationTests.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/test/java/swe/project/ecommercecore/ECommerceApplicationTests.java) — Test mặc định `contextLoads()` (chưa có unit/integration test nghiệp vụ).

### 4.2. Utils (`utils/`)
* [JwtUtil.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/JwtUtil.java) — Sinh, parse và validate JWT HMAC-SHA bằng JJWT `0.12.5`.
* [RedisSequenceGenerator.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/RedisSequenceGenerator.java) — Wrapper `StringRedisTemplate` (`INCR`, `SETNX`).
* [UserCodeGeneratorService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/UserCodeGeneratorService.java) — Sinh mã `U<yyMMdd><10-digit>`.
* [CategoryCodeGeneratorService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/CategoryCodeGeneratorService.java) — Sinh mã `CAT-<6-digit>`.
* [ProductCodeGeneratorService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/ProductCodeGeneratorService.java) — Sinh mã `PRD-<10-digit>`.
* [SkuGeneratorService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/utils/SkuGeneratorService.java) — Sinh SKU từ `productCode` + attributes sort alphabetically theo key.

### 4.3. Module Account (`modules/account/`)
* **Entities:**
  * [AccountStatus.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/AccountStatus.java) — Enum `ACTIVE`, `BANNED`.
  * [User.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/User.java)
  * [Role.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/Role.java)
  * [Permission.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/Permission.java)
  * [UserProfile.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/UserProfile.java)
  * [Address.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/Address.java)
  * [RefreshToken.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/entity/RefreshToken.java)
* **Repositories:**
  * [UserRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/repository/UserRepository.java)
  * [RoleRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/repository/RoleRepository.java)
  * [UserProfileRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/repository/UserProfileRepository.java)
  * [RefreshTokenRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/repository/RefreshTokenRepository.java)
* **Services:**
  * [UserService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/service/UserService.java)
  * [RefreshTokenService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/account/service/RefreshTokenService.java)

### 4.4. Module Auth (`modules/auth/`)
* [AuthController.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/controller/AuthController.java)
* [RegisterRequestDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/dto/RegisterRequestDTO.java)
* [LoginRequestDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/dto/LoginRequestDTO.java)
* [JwtResponseDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/dto/JwtResponseDTO.java) *(hiện chưa được sử dụng)*
* [AuthTokenFilter.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/security/AuthTokenFilter.java)
* [AuthEntryPointJwt.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/security/AuthEntryPointJwt.java)
* [CustomUserDetailsService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/service/CustomUserDetailsService.java)
* [CustomLogoutService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/auth/service/CustomLogoutService.java)

### 4.5. Module Product (`modules/product/`)
* **Entities:**
  * [Category.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/entity/Category.java)
  * [Product.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/entity/Product.java)
  * [ProductVariant.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/entity/ProductVariant.java)
  * [Inventory.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/entity/Inventory.java)
* **DTOs:**
  * [CategoryRequestDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/CategoryRequestDTO.java)
  * [ProductRequestDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/ProductRequestDTO.java)
  * [ProductResponseDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/ProductResponseDTO.java)
  * [VariantRequestDTO.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/VariantRequestDTO.java)
  * Seed DTOs: [SeedCategoryDto.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/seed/SeedCategoryDto.java), [SeedProductDto.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/seed/SeedProductDto.java), [SeedVariantDto.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/dto/seed/SeedVariantDto.java)
* **Repositories:**
  * [CategoryRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/repository/CategoryRepository.java)
  * [ProductRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/repository/ProductRepository.java)
  * [ProductSpecification.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/repository/ProductSpecification.java)
  * [ProductVariantRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/repository/ProductVariantRepository.java)
  * [InventoryRepository.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/repository/InventoryRepository.java)
* **Services:**
  * [CategoryService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/service/CategoryService.java)
  * [ProductService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/service/ProductService.java)
  * [ProductSearchService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/service/ProductSearchService.java)
  * [ProductVariantService.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/service/ProductVariantService.java)
* **Controllers:**
  * [CategoryController.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/controller/CategoryController.java)
  * [ProductController.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/controller/ProductController.java)
  * [ProductSearchController.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/controller/ProductSearchController.java)
  * [ProductVariantController.java](file:///C:/Users/fo3cp/eclipse-workspace/e-commerce/src/main/java/swe/project/ecommercecore/modules/product/controller/ProductVariantController.java)

---

## 5. Thiết Kế Cơ Sở Dữ Liệu (Entities & Schema)

### 5.1. Sơ Đồ Quan Hệ (ER Diagram)

```mermaid
erDiagram
    users ||--o| user_profile : "Shared PK (@MapsId)"
    users ||--o| refresh_tokens : "1-1 token"
    users }o--o{ roles : "user_role"
    roles }o--o{ permissions : "role_permission"
    user_profile }o--o| address : "address_id"
    user_profile ||--o{ phone_numbers : "@ElementCollection"

    categories ||--o{ categories : "parent_id (self-ref)"
    categories ||--o{ products : "category_id"
    products ||--o{ product_variants : "product_id (cascade ALL)"
    products ||--o{ product_certifications : "@ElementCollection"
    products ||--o{ product_diets : "@ElementCollection"
    product_variants ||--o| inventories : "product_variant_id"
```

### 5.2. Chi Tiết Bảng Module Account & Auth

| Bảng | PK | Các cột & Quan hệ chính | Ghi chú |
|---|---|---|---|
| `users` | `user_id` (UUID) | `user_code` (unique, non-null, updatable=false), `email`, `password_hashed`, `account_status` (`ACTIVE`/`BANNED`), `roles` (LAZY M-N qua `user_role`), `userProfile` (1-1) | `email` chưa có `@Column(unique=true)` ở DB, mới check ở service |
| `roles` | `role_id` (String, gán tay) | `role_name`, `users` (mappedBy), `permissions` (M-N qua `role_permission`) | Không có `@GeneratedValue`; cần seed sẵn trong DB (vd `BUYER`) |
| `permissions` | `permission_id` (String, gán tay) | `permission_name`, `roles` (mappedBy) | Chưa có repository hoặc logic kiểm tra permission |
| `user_profile` | `user_id` (Shared PK với `users` qua `@MapsId`) | `full_name`, `dob` (`LocalDate`), `avatar`, `address_id` (FK -> `address`), `phone_numbers` (bảng `@ElementCollection`) | Tạo đồng thời khi đăng ký trong `UserService.registerUser` |
| `address` | `address_id` (String, gán tay) | `street`, `zip_code`, `city`, `district` | Chưa có repository/service/controller |
| `refresh_tokens` | `id` (`IDENTITY` Long) | `user_id` (`@OneToOne` -> `users.userId`), `token` (unique, non-null), `expiry_date` (`Instant`, non-null) | Mỗi user chỉ có tối đa 1 row (update đè khi login lại) |

### 5.3. Chi Tiết Bảng Module Product

| Bảng | PK | Các cột & Quan hệ chính | Ghi chú |
|---|---|---|---|
| `categories` | `category_id` (UUID) | `category_code` (unique), `category_name`, `slug`, `is_active`, `parent_id` (LAZY, `@JsonIgnore`), `subCategories` (1-N cascade ALL), `deleted_at` | `@SQLRestriction("deleted_at IS NULL")`, `@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})` |
| `products` | `product_id` (UUID) | `product_code` (unique), `product_name`, `description`, `brand`, `base_price` (`double`), `created_at`, `updated_at`, `image_url`, `category_id` (LAZY FK), `is_active`, `deleted_at`, `is_seasonal`, `is_recommended`, `rating` (`double`), `sales_count` (`int`) | `@SQLRestriction("deleted_at IS NULL")`; kèm 2 bảng `@ElementCollection`: `product_certifications` (`certification`) và `product_diets` (`diet`) |
| `product_variants` | `product_variant_id` (UUID) | `sku` (unique, non-null, updatable=false), `price` (`double`), `is_active`, `attributes` (`jsonb`), `product_id` (LAZY FK, `@JsonIgnore`), `deleted_at` | `@SQLRestriction("deleted_at IS NULL")` |
| `inventories` | `inventory_id` (UUID) | `available_quantity` (`int`), `reserved_quantity` (`int`), `version` (`@Version` Long), `product_variant_id` (`@OneToOne` LAZY FK) | Dùng Optimistic Locking (`@Version`) chuẩn bị cho checkout đồng thời cao |

---

## 6. Chi Tiết Module Account & Auth (Xác Thực & Bảo Mật)

### 6.1. Cấu Trúc Security Filter Chain (`SecurityConfig`)
* **CORS (`customCorsFilter`):** Đăng ký `FilterRegistrationBean<CorsFilter>` với `Ordered.HIGHEST_PRECEDENCE` (chạy trước Spring Security):
  * `allowCredentials = true`
  * `allowedOrigins = ["http://localhost:5173"]`
  * `allowedHeaders = ["*"]`, `allowedMethods = ["GET", "POST", "PUT", "DELETE", "OPTIONS"]`
  * CORS mặc định của Spring Security bị tắt (`.cors(AbstractHttpConfigurer::disable)`) để `CorsFilter` toàn cục xử lý preflight ngay lập tức.
* **CSRF & Session:** Tắt CSRF, dùng `SessionCreationPolicy.STATELESS`.
* **Exception Handling:** `AuthEntryPointJwt` trả về `401 Unauthorized` (`"Error: Unauthorized"`).
* **Phân quyền URL hiện tại:**
  * `OPTIONS /**` → `permitAll()`
  * `/api/v1/auth/**` → `permitAll()`
  * `GET /api/v1/products/**` → `permitAll()`
  * `anyRequest()` → `authenticated()` *(lưu ý: `GET /api/v1/categories` và toàn bộ `POST/PUT/DELETE` hiện đều yêu cầu đã đăng nhập, chưa phân biệt role `ADMIN` hay `BUYER`)*.
* **Filter xác thực:** Chèn `AuthTokenFilter` (`OncePerRequestFilter`) trước `UsernamePasswordAuthenticationFilter`.

### 6.2. Luồng Đăng Ký (`POST /api/v1/auth/register`)
1. `AuthController.registerUser` nhận `RegisterRequestDTO` (`email`, `password`, `fullName`, `phone`).
2. `UserService.registerUser` (`@Transactional`):
   * Kiểm tra `userRepository.existsByEmail(email)` → ném `IllegalArgumentException` (trả `400 Bad Request`).
   * Sinh `userCode` từ `UserCodeGeneratorService`.
   * Mã hóa password bằng `BCryptPasswordEncoder`.
   * Set `AccountStatus.ACTIVE`.
   * Tìm `Role` tên `"BUYER"` trong DB (`roleRepository.findByRoleName("BUYER")`) → **ném `RuntimeException` nếu DB chưa có role `"BUYER"`**.
   * Tạo `UserProfile` (`@MapsId`) với `fullName` và `List.of(phone)`.
   * Lưu `User` và `UserProfile`.

### 6.3. Luồng Đăng Nhập & Split-Cookie JWT (`POST /api/v1/auth/login`)

```mermaid
sequenceDiagram
    actor User as React Frontend
    participant AC as AuthController
    participant AM as AuthenticationManager
    participant JU as JwtUtil
    participant RTS as RefreshTokenService
    participant DB as PostgreSQL

    User->>AC: POST /api/v1/auth/login {email, password}
    AC->>AM: authenticate(email, password)
    AM->>DB: CustomUserDetailsService -> findUserWithRolesByEmail(email)
    AM-->>AC: Authentication (ROLE_<roleName>)
    AC->>JU: generateToken(user.getEmail())
    JU-->>AC: JWT (header.payload.signature)
    AC->>RTS: createRefreshToken(user.getUserId())
    RTS->>DB: Upsert row trong refresh_tokens (UUID)
    Note over AC: Tách JWT thành 2 phần:<br/>payloadPart = parts[0] + "." + parts[1]<br/>signaturePart = parts[2]
    AC-->>User: 200 OK + 3 Set-Cookie headers:<br/>1. payload_cookie (httpOnly=false, path=/, 1h)<br/>2. signature_cookie (httpOnly=true, path=/, 1h)<br/>3. refresh_token (httpOnly=true, path=/api/v1/auth/refresh, 7d)
```

### 6.4. Luồng Xác Thực Mỗi Request (`AuthTokenFilter`)
1. Nếu method là `OPTIONS` → bypass ngay (`filterChain.doFilter`).
2. `parseJwtFromCookies(request)` tìm 2 cookie `payload_cookie` và `signature_cookie`. Nếu đủ cả 2 thì ghép lại: `payload + "." + signature`.
3. `jwtUtils.validateToken(jwt)` kiểm tra chữ ký HMAC-SHA và hạn token.
4. `jwtUtils.getEmailFromToken(jwt)` lấy claim `sub` (email) → `CustomUserDetailsService.loadUserByUsername(email)` → set `UsernamePasswordAuthenticationToken` vào `SecurityContextHolder`.

### 6.5. Luồng Lấy Session Hiện Tại (`GET /api/v1/auth/me`) & Đăng Xuất (`POST /api/v1/auth/logout`)
* **`GET /api/v1/auth/me`:** Vì `/api/v1/auth/**` là `permitAll()`, `AuthTokenFilter` vẫn parse cookie nếu có; controller tự kiểm tra `SecurityContextHolder`:
  * Nếu chưa đăng nhập hoặc `"anonymousUser"` → trả `401` `"No active session"`.
  * Nếu hợp lệ → trả JSON `{"sub": "<email>"}` cho Redux khôi phục session.
* **`POST /api/v1/auth/logout`:**
  * Cấu hình qua Spring Security `.logout()`: gọi `CustomLogoutService` (tìm user và gọi `refreshTokenRepository.deleteByUser(user)`), xóa 3 cookie (`payload_cookie`, `signature_cookie`, `refresh_token`), trả `200 OK` với JSON `{"message": "Logged out successfully."}`.
  * *Lưu ý quan trọng ở mục 11:* Có rủi ro thứ tự filter giữa `LogoutFilter` và `AuthTokenFilter`, và method `AuthController.logoutUser` bị Spring Security `.logout()` chặn trước.

---

## 7. Chi Tiết Module Product (Catalog, Variants, Inventory, Search)

### 7.1. Quản Lý Danh Mục (`CategoryController` / `CategoryService`)
* **Cây danh mục đa cấp:** `Category` tự tham chiếu `parentCategory` (`@ManyToOne`) và `subCategories` (`@OneToMany`).
* **`GET /api/v1/categories`:** Trả thẳng `List<Category>` entity (gọi trực tiếp `categoryRepository.findAll()` trong controller).
* **`POST /api/v1/categories`:** Sinh `CAT-XXXXXX`, gán `parentCategory` theo `parentCategoryCode` nếu có, trả `201 Created`.
* **`PUT /api/v1/categories/{categoryCode}`:** Xử lý 3 kịch bản `parentCategoryCode`:
  * `null` → giữ nguyên parent cũ.
  * blank (`""`) → gỡ bỏ parent (`null`).
  * Có giá trị → chặn self-loop (`categoryCode.equals(newParentCode)`), chỉ query DB nếu parent thực sự đổi.
* **`DELETE /api/v1/categories/{categoryCode}`:** Chặn xóa nếu `subCategories` không rỗng (`IllegalStateException`), ngược lại soft delete (`isActive = false`, `deletedAt = now()`).

### 7.2. Quản Lý Sản Phẩm (`ProductController` / `ProductService`)
* **Các API lấy danh sách homepage / storefront (trả `List<ProductResponseDTO>`):**
  * `GET /api/v1/products` — tất cả sản phẩm (`findAll()`)
  * `GET /api/v1/products/seasonal` — `isActive = true AND isSeasonal = true`
  * `GET /api/v1/products/recommended` — `isActive = true AND isRecommended = true`
  * `GET /api/v1/products/top-rated` — Top 8 sản phẩm `isActive = true` sắp xếp `rating DESC`
  * `GET /api/v1/products/trending` — Top 8 sản phẩm `isActive = true` sắp xếp `salesCount DESC`
* **CRUD Admin:**
  * `POST /api/v1/products` — nhận `ProductRequestDTO` (`productName`, `description`, `brand`, `basePrice`, `categoryCode`), sinh `PRD-XXXXXXXXXX`, trả `201 Created` + `productCode`.
  * `PUT /api/v1/products/{productCode}` — cập nhật các field trong `ProductRequestDTO` và đổi `Category` nếu `categoryCode` thay đổi.
  * `DELETE /api/v1/products/{productCode}` — soft delete (`isActive = false`, `deletedAt = now()`).

### 7.3. Tìm Kiếm & Lọc Nâng Cao (`ProductSearchController` / `ProductSearchService` / `ProductSpecification`)
Đây là phần mới nhất (14/08/2026), thiết kế phục vụ trang `ProductListingPage` với pagination (`Page<ProductResponseDTO>`):
* **Endpoint:** `GET /api/v1/products/search`
* **Query Params hỗ trợ:**
  * `category`: lọc theo `Category.slug` (exact match).
  * `search`: tìm không phân biệt hoa thường (`LOWER(...) LIKE %...%`) trên `productName` **hoặc** `description`.
  * `minPrice` (mặc định `0`), `maxPrice` (mặc định `1000000`): lọc khoảng `basePrice`.
  * `certs`: chuỗi phân cách dấu phẩy (vd `USDA Organic,Fair Trade`), join bảng `product_certifications` dùng `IN`.
  * `diets`: chuỗi phân cách dấu phẩy (vd `Vegan,Keto`), join bảng `product_diets` dùng `IN`.
  * `sort`: `price_asc` (`basePrice ASC`), `price_desc` (`basePrice DESC`), `best_selling` (`salesCount DESC`), `newest` / mặc định (`createdAt DESC`).
  * `page` (mặc định `0`), `size` (mặc định `24`).
* Luôn tự động ép điều kiện `isActive = true` và `deletedAt IS NULL`.

### 7.4. Quản Lý Biến Thể & Tồn Kho (`ProductVariantController` / `ProductVariantService`)
* **Tạo biến thể (`POST /api/v1/products/{productCode}/variants`):**
  1. Tìm `Product` theo `productCode`.
  2. Gọi `SkuGeneratorService.generateSku(productCode, attributes)`.
  3. Kiểm tra trùng `sku` trong DB → ném `IllegalArgumentException` nếu đã tồn tại tổ hợp thuộc tính đó.
  4. Lưu `ProductVariant` (với `attributes` dạng JSONB).
  5. Tự động tạo bản ghi `Inventory` đi kèm (`availableQuantity = initialStockQuantity`, `reservedQuantity = 0`).
  6. Trả `201 Created` + chuỗi `sku`.
* **Cập nhật (`PUT /api/v1/variants/{sku}`):** Chỉ sửa `price`, `attributes`, `isActive` (không đổi `sku`, không sửa `Inventory`).
* **Xóa (`DELETE /api/v1/variants/{sku}`):** Soft delete (`isActive = false`, `deletedAt = now()`).

---

## 8. Utilities & Redis Sequence Generators

| Service | Redis Key | Format Output | Ví dụ |
|---|---|---|---|
| `RedisSequenceGenerator` | `<sequenceName>` | `INCR` atomic (`long`) + `generateSequenceWithInitialValue` (`SETNX` + `INCR`) | `1`, `2`, `3`... |
| `UserCodeGeneratorService` | `"user_sequence"` | `"U" + yyMMdd + %010d` | `U2612090000000001` |
| `CategoryCodeGeneratorService` | `"category_sequence"` | `"CAT-" + %06d` | `CAT-000001` |
| `ProductCodeGeneratorService` | `"product_sequence"` | `"PRD-" + %010d` | `PRD-0000000001` |
| `SkuGeneratorService` | *(không dùng Redis)* | Sắp xếp key của `attributes` bằng `TreeMap`, lấy value viết hoa + bỏ khoảng trắng, nối `-` sau `productCode` | `{"weight":"1kg","packaging":"Bag"}` → `PRD-0000000001-BAG-1KG` *(chữ `P` trong `packaging` đứng trước `W` trong `weight`)* |

---

## 9. Dữ Liệu Seed (`DatabaseSeeder` & `seed-products.json`)

Khi app khởi động, `DatabaseSeeder.run()` kiểm tra `if (productRepository.count() > 0)` → skip nếu đã có dữ liệu. Nếu bảng `products` trống, nó đọc `classpath:data/seed-products.json`:

* **Tổng quy mô:** **10 Categories**, **50 Products** (mỗi category đúng 5 sản phẩm), **67 ProductVariants** (kèm 67 bản ghi `Inventory`).
* **Các Category được seed** (slug tự tạo bằng `lowercase`, thay `" & "` → `"-"`, `" "` → `"-"`):
  1. `Organic Fruits` (5 products, 8 variants)
  2. `Fresh Vegetables` (5 products, 8 variants)
  3. `Leafy Greens` (5 products, 6 variants)
  4. `Root Vegetables` (5 products, 6 variants)
  5. `Herbs & Aromatics` (5 products, 8 variants) → slug `herbs-aromatics`
  6. `Exotic Fruits` (5 products, 7 variants)
  7. `Mushrooms & Fungi` (5 products, 5 variants) → slug `mushrooms-fungi`
  8. `Frozen Produce` (5 products, 5 variants)
  9. `Pantry Staples` (5 products, 8 variants)
  10. `Nuts & Seeds` (5 products, 6 variants) → slug `nuts-seeds`
* **Các bộ lọc có trong dữ liệu seed:**
  * `certifications`: `USDA Organic`, `Local Grown`, `Fair Trade`, `GlobalGAP`, `Hydroponic Certified`, `Washed & Ready`, `Non-GMO Project Verified`, `IGP Certified`, `Natural Certified`.
  * `diets`: `Vegan`, `Raw`, `Paleo`, `Keto-Friendly`, `Keto`, `Gluten-Free`.
* **Tính `basePrice`:** `DatabaseSeeder` tự quét tất cả `variants` của mỗi sản phẩm và lấy **giá thấp nhất** làm `product.basePrice` (hoặc `0.0` nếu không có variant).

---

## 10. Tổng Hợp Toàn Bộ API Endpoints

Base URL local: `http://localhost:8686`

| Method | Endpoint | Auth (`SecurityConfig`) | Request | Response | Controller |
|---|---|---|---|---|---|
| `GET` | `/api/v1/auth/me` | `permitAll` *(tự check session trong controller)* | Cookies (`payload_cookie`, `signature_cookie`) | `200` `{"sub": email}` hoặc `401` | `AuthController` |
| `POST` | `/api/v1/auth/register` | `permitAll` | `RegisterRequestDTO` JSON | `200` message / `400` error | `AuthController` |
| `POST` | `/api/v1/auth/login` | `permitAll` | `LoginRequestDTO` JSON (`@Valid`) | `200` + 3 Cookies / `401` | `AuthController` |
| `POST` | `/api/v1/auth/logout` | `permitAll` *(xử lý bởi Spring Security `.logout()`)* | Cookies | `200` `{"message": "Logged out successfully."}` + xóa 3 cookies | `SecurityConfig` / `CustomLogoutService` |
| `GET` | `/api/v1/categories` | **Authenticated** | — | `200` `List<Category>` | `CategoryController` |
| `POST` | `/api/v1/categories` | **Authenticated** | `CategoryRequestDTO` (`@Valid`) | `201` `"New category created: CAT-..."` | `CategoryController` |
| `PUT` | `/api/v1/categories/{categoryCode}` | **Authenticated** | `CategoryRequestDTO` (`@Valid`) | `200` message | `CategoryController` |
| `DELETE` | `/api/v1/categories/{categoryCode}` | **Authenticated** | — | `200` message | `CategoryController` |
| `GET` | `/api/v1/products` | `permitAll` | — | `200` `List<ProductResponseDTO>` | `ProductController` |
| `GET` | `/api/v1/products/seasonal` | `permitAll` | — | `200` `List<ProductResponseDTO>` | `ProductController` |
| `GET` | `/api/v1/products/recommended` | `permitAll` | — | `200` `List<ProductResponseDTO>` | `ProductController` |
| `GET` | `/api/v1/products/top-rated` | `permitAll` | — | `200` Top 8 `ProductResponseDTO` | `ProductController` |
| `GET` | `/api/v1/products/trending` | `permitAll` | — | `200` Top 8 `ProductResponseDTO` | `ProductController` |
| `GET` | `/api/v1/products/search` | `permitAll` | Query: `category`, `search`, `minPrice`, `maxPrice`, `certs`, `diets`, `sort`, `page`, `size` | `200` `Page<ProductResponseDTO>` | `ProductSearchController` |
| `POST` | `/api/v1/products` | **Authenticated** | `ProductRequestDTO` (`@Valid`) | `201` `productCode` | `ProductController` |
| `PUT` | `/api/v1/products/{productCode}` | **Authenticated** | `ProductRequestDTO` (`@Valid`) | `200` empty body | `ProductController` |
| `DELETE` | `/api/v1/products/{productCode}` | **Authenticated** | — | `200` empty body | `ProductController` |
| `POST` | `/api/v1/products/{productCode}/variants` | **Authenticated** | `VariantRequestDTO` (`@Valid`) | `201` `sku` | `ProductVariantController` |
| `PUT` | `/api/v1/variants/{sku}` | **Authenticated** | `VariantRequestDTO` (`@Valid`) | `200` empty body | `ProductVariantController` |
| `DELETE` | `/api/v1/variants/{sku}` | **Authenticated** | — | `200` empty body | `ProductVariantController` |

---

## 11. Hiện Trạng Dự Án: Đã Xong vs. Dang Dở / Bug Cần Lưu Ý

### 11.1. Những Gì Đã Làm Được & Chạy Tốt
* Hạ tầng Spring Boot 4 + PostgreSQL + Redis + Security Split-Cookie + CORS cho Vite React đã dựng xong khung chuẩn.
* Schema Account/RBAC (`users`, `roles`, `permissions`, `user_profile`, `address`, `refresh_tokens`) và Catalog (`categories`, `products`, `product_variants` JSONB, `inventories` Optimistic Locking) đã định nghĩa đầy đủ.
* Seeder tự động nạp 10 danh mục, 50 sản phẩm hữu cơ, 67 variants và tồn kho ban đầu.
* API storefront homepage (`seasonal`, `recommended`, `top-rated`, `trending`) và trang lọc sản phẩm nâng cao (`/api/v1/products/search` hỗ trợ pagination, sort, search text, price range, category slug, certifications, diets) đã code xong.
* CRUD cơ bản cho Category, Product, ProductVariant (kèm tạo Inventory mặc định và soft-delete) đã có.

### 11.2. Các Lỗi / Điểm Chưa Hoàn Thiện Cần Xử Lý Ngay (Đọc kỹ trước khi code tiếp!)

1. **Refresh Token flow mới làm một nửa:**
   * `AuthController` phát cookie `refresh_token` với `.path("/api/v1/auth/refresh")` và đã có `RefreshTokenService.verifyRefreshToken(...)` + `JwtResponseDTO`, nhưng **chưa có endpoint `POST /api/v1/auth/refresh`** để cấp lại `payload_cookie` & `signature_cookie` mới khi access token hết hạn (sau 1 giờ).
   * `RefreshTokenService` inject `@Value("${jwt.refreshExpiration}") private Long refreshTokenDurationMs;` (`604800000` = 7 ngày) nhưng dòng 50 lại **hardcode `86400000` (24 giờ)** khi set `expiryDate` trong DB, lệch với cookie `maxAge` (7 ngày).
2. **Đăng ký user mới sẽ lỗi nếu DB trống bảng `roles`:**
   * `UserService.registerUser` bắt buộc `roleRepository.findByRoleName("BUYER")`, trong khi `DatabaseSeeder` chỉ seed bảng `products/categories/variants/inventories`, **chưa seed `Role` (`BUYER`, `ADMIN`)**.
   * `RegisterRequestDTO` chưa có annotation `@Valid` (`@NotBlank`, `@Email`). Nếu `phone` gửi lên là `null`, `List.of(registerRequestDTO.getPhone())` sẽ ném `NullPointerException`.
   * `User.email` chưa có `@Column(unique = true)`.
3. **Lỗ hổng & chi tiết dang dở ở Auth/Security:**
   * `CustomUserDetailsService` đang hardcode `enabled = true`, `accountNonLocked = true` — **chưa kiểm tra `AccountStatus.BANNED`**, nên user bị ban vẫn login được.
   * **Chưa phân quyền Role (RBAC):** `SecurityConfig` chưa check `.hasRole("ADMIN")` cho các API `POST/PUT/DELETE` của `categories`, `products`, `variants` — bất kỳ user `BUYER` nào đăng nhập cũng sửa/xóa được sản phẩm.
   * `GET /api/v1/categories` hiện bị yêu cầu đăng nhập (trong `SecurityConfig` chỉ `permitAll` cho `GET /api/v1/products/**`, quên `GET /api/v1/categories/**`), khiến khách chưa login không tải được menu danh mục ở frontend.
   * `AuthController.logoutUser` là dead code (bị `.logout()` của `SecurityConfig` chặn). Ngoài ra cần test thực tế xem `LogoutFilter` của Spring Security có chạy **trước** `AuthTokenFilter` hay không — nếu chạy trước thì `Authentication` truyền vào `CustomLogoutService.logout(...)` sẽ bị `null` và `refresh_tokens` trong DB không bị xóa khi logout.
4. **Thiếu dữ liệu & API cho trang Chi Tiết Sản Phẩm và CRUD:**
   * `ProductService.mapToDTO(Product)` (dùng ở `GET /products`, `/seasonal`, `/recommended`, `/top-rated`, `/trending`) **bị thiếu `.certifications(...)` và `.diets(...)`** (so với `ProductSearchService.mapToDTO` vốn map đủ 12 field của `ProductResponseDTO`).
   * **Chưa có endpoint `GET /api/v1/products/{productCode}`** (xem chi tiết 1 sản phẩm) và **chưa có API `GET` lấy danh sách `ProductVariant` + số lượng tồn kho `Inventory`** theo sản phẩm (dù `ProductVariantRepository.findByProduct_ProductCode` và `InventoryRepository.findByProductVariant_Sku` đã viết sẵn).
   * `ProductService.createProduct` dùng `ProductRequestDTO` quá tối giản (thiếu `imageUrl`, `isSeasonal`, `isRecommended`, `certifications`, `diets`, `isActive`), và **không set `product.setActive(true)` hay `product.setCreatedAt(LocalDateTime.now())`**, nên sản phẩm tạo qua API sẽ mặc định `isActive = false` và không hiện trên storefront/search. `updateProduct` cũng chưa cập nhật `updatedAt`.
   * `ProductVariantService.updateVariant` sửa `attributes` nhưng **không cập nhật/kiểm tra lại `sku` và chưa có API cập nhật số lượng tồn kho (`Inventory`)**.
   * `ProductSpecification`: khi filter `certs` hoặc `diets` dùng `root.join(...)` mà chưa có `query.distinct(true)` → có thể trả về trùng lặp sản phẩm nếu sản phẩm khớp nhiều certification/diet cùng lúc.
5. **Chưa có Global Exception Handler & Testing:**
   * Chưa có `@RestControllerAdvice` — hầu hết exception (`RuntimeException`, `IllegalStateException`, `MethodArgumentNotValidException`) chưa được map sang JSON error thống nhất.
   * Chưa có unit/integration test ngoài `contextLoads()`.
6. **Các Module Nghiệp Vụ Thương Mại Điện Tử Chưa Xây Dựng:**
   * Quản lý Profile người dùng & Sổ địa chỉ (`UserProfile`, `Address` mới có entity).
   * Giỏ hàng (**Cart**).
   * Đặt hàng & Thanh toán (**Order**, **OrderItem**, **Payment** — dù `Inventory` đã chuẩn bị sẵn `reservedQuantity` và `@Version` cho bước này!).
   * Đánh giá sản phẩm (**Review** — `Product.rating` hiện là số tĩnh) & API khôi phục dữ liệu đã xóa mềm (`findTrashed*` đã có trong repository).

---

## 12. Lộ Trình Đọc Code Trong 30 Phút & Bước Tiếp Theo

### Lộ trình đọc lại code trong ~30 phút
1. **Phút 0–5 (Cấu hình & Entry point):** Đọc `build.gradle` → `application.properties` → `DatabaseSeeder.java`.
2. **Phút 5–13 (Security & Auth):** Đọc `SecurityConfig.java` → `AuthController.java` → `AuthTokenFilter.java` → `JwtUtil.java` → `RefreshTokenService.java` → `CustomLogoutService.java`.
3. **Phút 13–20 (Account & Utils):** Đọc `User.java`, `Role.java`, `UserProfile.java` → `UserService.java` → `RedisSequenceGenerator.java` & `SkuGeneratorService.java`.
4. **Phút 20–30 (Product & Search):** Đọc `Category.java`, `Product.java`, `ProductVariant.java`, `Inventory.java` → `ProductSpecification.java` → `ProductSearchService.java` → `ProductService.java` → `ProductVariantService.java`.

### Checklist Gợi Ý Khi Quay Lại Code
- [ ] Khởi tạo Git repo (`git init` + commit hiện trạng ngay để không mất dấu thay đổi).
- [ ] Seed sẵn role `BUYER` (và `ADMIN`) trong `DatabaseSeeder` nếu bảng `roles` trống.
- [ ] Fix 4 lỗi nhỏ nhanh: (1) thêm `GET /api/v1/categories/**` vào `permitAll()`, (2) map thêm `certifications` & `diets` trong `ProductService.mapToDTO`, (3) sửa `refreshTokenDurationMs` trong `RefreshTokenService`, (4) thêm `setActive(true)` + `setCreatedAt` trong `ProductService.createProduct`.
- [ ] Bổ sung `POST /api/v1/auth/refresh` và `GET /api/v1/products/{productCode}` (trả kèm variants + tồn kho).
- [ ] Thêm `@RestControllerAdvice` xử lý lỗi chuẩn và phân quyền `ROLE_ADMIN` cho các API quản trị catalog.
- [ ] Triển khai các module tiếp theo: **Cart → Order/Checkout (trừ/giữ `Inventory` với Optimistic Locking) → User Profile/Address**.
