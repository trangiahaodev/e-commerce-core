# 01. Scope & Contracts — GreenHarvest (Sprint 1)

**Ngày chốt:** 2026-12-09  
**Trọng tâm phân bổ:** 70% Product Owner (Discovery $\rightarrow$ PDP Vertical Slice) + 30% AI Automation (Catalog Enricher & Contract Auditor)  
**Lộ trình kiến trúc:** Modular Monolith (`ecommerce-core`) $\rightarrow$ Chuẩn bị ranh giới sạch để tách Microservices ở các giai đoạn sau.

## 1. Mục tiêu đầu ra (Outcome) & Phạm vi loại trừ (Non-goals)

### Outcome của Sprint 1
Khách chưa đăng nhập vào được GreenHarvest $\rightarrow$ bấm đúng danh mục thật tải từ DB $\rightarrow$ lọc đúng khoảng giá USD và chứng nhận thật $\rightarrow$ bấm vào 1 sản phẩm để xem trang **Product Detail Page (PDP)**, chọn biến thể động từ JSONB (`attributes`) và thấy chính xác trạng thái tồn kho từ `Inventory` — kèm theo 2 workflow AI Automation chạy thật trên dự án.

### Non-goals (KHÔNG làm trong Sprint 1)
- Chưa xây dựng Giỏ hàng hoàn chỉnh (`Cart`), Thanh toán (`/checkout`), Hồ sơ người dùng (`/profile`), hoặc Đánh giá sản phẩm (`Review`).
- Chưa tách vật lý thành nhiều Microservices (giữ nguyên Modular Monolith chạy xanh trước).
- Chưa xây dựng hệ thống Personal OS tổng thể ngoài bộ 4 file `/docs` này.

## 2. Quy ước Git Commit (Thay thế Activity Log viết tay)

Mọi commit ở cả `ecommerce-core` và `e-commerce-client` tuân theo format:

`<type>(<REQ-ID>): <mô tả ngắn gọn> [<ADR-ID nếu có>]`

Ví dụ:
- `chore(PHASE-0): init git repo and seed BUYER ADMIN roles`
- `fix(REQ-01): permit public GET categories and map certifications in ProductService`
- `feat(REQ-02): add GET product detail endpoint with variants and inventory [ADR-02]`

## 3. Phase 0 — Checklist Dọn Nền (Bắt buộc xanh trước khi code tính năng)

| Hạng mục | Hệ thống | Công việc cụ thể | Tiêu chí hoàn thành (DoD) |
| :--- | :--- | :--- | :--- |
| **P0-1** | Server (`ecommerce-core`) | Chạy `git init`, thêm `.gitignore` chuẩn Gradle/Java, commit snapshot hiện trạng | `git status` clean, có commit gốc làm mốc rollback |
| **P0-2** | Server (`DatabaseSeeder`) | Seed sẵn `Role` (`BUYER`, `ADMIN`) nếu bảng `roles` đang trống | Gọi `POST /api/v1/auth/register` không còn crash `RuntimeException` |
| **P0-3** | Server (`RefreshTokenService`) | Dùng biến `refreshTokenDurationMs` (`604800000`) thay vì hardcode `86400000` | Thời hạn token trong DB khớp cookie `refresh_token` (7 ngày) |
| **P0-4** | Client (`e-commerce-client`) | Xóa file chết `ProductShowcase.tsx`; fix 8 lỗi TypeScript + 12 lỗi ESLint (`AuthState.ts`, `ToastContext.tsx`, `FilterSidebar.tsx`, `any`, unused vars) | `npm run build` và `npm run lint` exit code `0`, không còn lỗi |

## 4. Phase 1 — Yêu Cầu & Hợp Đồng Giao Tiếp (70% PO)

### [REQ-01] Đồng bộ Catalog, Danh mục & Chuẩn hóa Tiền tệ USD
- **Outcome:** Không còn bất kỳ nút danh mục, bộ lọc hay đơn vị tiền tệ nào trên Client bị lệch với dữ liệu thật của Server.
- **Owner & Dependency:** Server mở public API danh mục & vá DTO trước $\rightarrow$ Client bỏ hardcode & đồng bộ UI sau.
- **Interface Contract (Output Server $\rightarrow$ Input Client):**
  - `GET /api/v1/categories` — Công khai (`permitAll()`), trả về `200 OK` danh sách `Category` gồm `categoryId`, `categoryCode`, `categoryName`, `slug`, `isActive`.
  - `GET /api/v1/products`, `/seasonal`, `/recommended`, `/top-rated`, `/trending` — `ProductService.mapToDTO` bổ sung đủ `certifications: string[]` và `diets: string[]` giống `ProductSearchService`.
  - `GET /api/v1/products/search` — Thêm `query.distinct(true)` trong `ProductSpecification` để không trùng lặp bản ghi khi lọc nhiều `certs`/`diets`.
  - `POST /api/v1/products` — Tự set `isActive = true` và `createdAt = LocalDateTime.now()`; mở rộng `ProductRequestDTO` nhận thêm `imageUrl`, `certifications`, `diets` (phục vụ `REQ-03B`).
- **Quy ước Client (`e-commerce-client`):**
  - Tạo `src/utils/formatCurrency.ts` format chuẩn **USD** (`$12.50`) theo `ADR-01`.
  - `Navbar.tsx`: Gọi `GET /api/v1/categories` thay cho 6 danh mục hardcode; đồng bộ `activeCategory` với `useSearchParams()`.
  - `FilterSidebar.tsx`: Bỏ `VietGAP`, đồng bộ checkbox chứng nhận với dữ liệu seed (`USDA Organic`, `Local Grown`, `Fair Trade`, `GlobalGAP`); điều chỉnh thanh trượt giá theo thang **USD** khớp giá thực tế trong `seed-products.json`.
  - `HeroBanner.tsx`: Nút `"Shop Seasonal Picks"` trỏ tới route/filter trả về sản phẩm thật (không ra 0 kết quả).
  - `authSlice.ts` & `LoginPage.tsx`: Gán `user: initialUser` ở `initialState`, reset `isAuthenticated = false` nếu parse cookie lỗi, bỏ `dispatch(fetchProduct())` thừa, và redirect về `location.state?.from || "/"` sau khi đăng nhập.
- **Acceptance Criteria (DoD):**
  1. Khách chưa đăng nhập tải trang `/` thấy danh mục thật từ DB trên `Navbar` và click bất kỳ danh mục nào đều hiển thị sản phẩm tương ứng.
  2. Toàn bộ giá trên `ProductCard` và `FilterSidebar` hiển thị thống nhất theo định dạng USD (`$`).
  3. Lọc đồng thời 2 chứng nhận trên `/products` không sinh ra thẻ sản phẩm trùng lặp.

### [REQ-02] Trang Chi Tiết Sản Phẩm (PDP) với Biến Thể JSONB & Tồn Kho Thực
- **Outcome:** Khách bấm vào bất kỳ `ProductCard` nào sẽ mở trang chi tiết sản phẩm, chọn được quy cách/biến thể động và biết ngay còn hàng hay hết hàng.
- **Owner & Dependency:** Server triển khai `GET /api/v1/products/{productCode}` (tuân thủ ranh giới `ADR-02`) $\rightarrow$ Client xây `ProductDetailPage`.
- **Interface Contract (`GET /api/v1/products/{productCode}` — Public `permitAll()`):**
  - **Response `200 OK` (`ProductDetailResponseDTO`):**

```json
{
  "productCode": "PRD-0000000001",
  "productName": "Organic Honeycrisp Apples",
  "description": "Crisp, sweet organic apples...",
  "brand": "GreenHarvest Farms",
  "basePrice": 4.99,
  "imageUrl": "https://...",
  "rating": 4.8,
  "salesCount": 120,
  "isSeasonal": true,
  "isRecommended": true,
  "category": {
    "categoryCode": "CAT-000001",
    "categoryName": "Organic Fruits",
    "slug": "organic-fruits"
  },
  "certifications": ["USDA Organic", "Local Grown"],
  "diets": ["Vegan", "Gluten-Free"],
  "variants": [
    {
      "sku": "PRD-0000000001-BAG-1KG",
      "price": 4.99,
      "isActive": true,
      "attributes": {
        "packaging": "Bag",
        "weight": "1kg"
      },
      "availableQuantity": 45
    }
  ]
}
```

  - **Response `404 Not Found`:** Khi `productCode` không tồn tại hoặc đã bị soft-delete.
- **Acceptance Criteria (DoD):**
  1. Click vào `ProductCard` ở `HomePage` hoặc `ProductListingPage` điều hướng sang `/products/:productCode`.
  2. PDP hiển thị đầy đủ ảnh, mô tả, thương hiệu, badge `certifications` & `diets`, giá theo biến thể đang chọn (format USD).
  3. Bộ chọn biến thể tự sinh động theo các key trong `attributes` JSONB; khi đổi biến thể, giá và trạng thái tồn kho (`In Stock` / `Low Stock <= 5` / `Out of Stock = 0`) cập nhật ngay lập tức.
  4. Khi `availableQuantity === 0`, nút `"Add to Cart"` bị disable; khi còn hàng, bấm nút sẽ hiện Toast xác nhận đã chọn đúng `sku` (khung chờ cho Sprint 2 làm Cart).

## 5. Phase 2 — Yêu Cầu AI Automation (30% Kỹ Năng Bổ Trợ, Chạy Tuần Tự B $\rightarrow$ A)

### [REQ-03B] AI Organic Catalog Enricher (Làm trước)
- **Outcome:** Rút ngắn thời gian nhập liệu sản phẩm mới cho PO từ 10 phút xuống dưới 30 giây bằng workflow tự động chuẩn hóa JSON và đẩy vào API Backend.
- **Luồng vận hành:** Mô tả thô (1–2 câu tiếng Việt/Anh) $\rightarrow$ Workflow (n8n hoặc script + LLM Structured Output) sinh JSON chuẩn theo `ProductRequestDTO` + danh sách `VariantRequestDTO` (có `certifications`, `diets`, `attributes` JSONB) $\rightarrow$ Bước PO duyệt nhanh $\rightarrow$ Gọi `POST /api/v1/products` và `POST /api/v1/products/{productCode}/variants`.
- **Acceptance Criteria (DoD):** Tạo thành công ít nhất 1 sản phẩm mới có >= 2 biến thể qua workflow và sản phẩm đó hiển thị ngay trên trang `/products` và `/products/:productCode`.

### [REQ-03A] AI Contract & Release-Note Auditor (Làm sau)
- **Outcome:** Tự động phát hiện sớm lỗi lệch Contract giữa Client & Server trước khi merge và sinh bản nháp Release Notes cho PO.
- **Luồng vận hành:** Khi push commit có tag `[REQ-xx]` / `[ADR-xx]` $\rightarrow$ GitHub Actions (hoặc n8n webhook) đọc `git diff` + `docs/01_SCOPE_AND_CONTRACTS.md` $\rightarrow$ Gọi LLM kiểm tra sai lệch tên field/endpoint và xuất tóm tắt thay đổi theo ngôn ngữ sản phẩm.
- **Acceptance Criteria (DoD):** Chạy thành công trên ít nhất 1 PR/commit thật của Sprint 1; cố tình đổi sai 1 tên field ở test case và workflow bắt được lỗi lệch Contract.
