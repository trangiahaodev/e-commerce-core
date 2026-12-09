# 02. Traceability Map — GreenHarvest (Sprint 1)

**Mục đích:** Truy xuất ngược trong 10 giây từ **Yêu cầu nghiệp vụ (REQ)** $\rightarrow$ **Luồng logic** $\rightarrow$ **Class / Method thực thi** $\rightarrow$ **Quyết định thiết kế (ADR)** $\rightarrow$ **Bằng chứng Commit / Test** (phục vụ phản biện đồ án 9–10 điểm và làm case study CV).

## Quy tắc ghi nhận (Bắt buộc)
- **KHÔNG ghi số dòng code** (vì code sửa là lệch ngay); chỉ ghi `Module / Class / Method`.
- Cập nhật bảng này **1 lần vào cuối tuần hoặc ngay trước khi merge PR lớn** (khoảng 10 phút).
- Mỗi dòng cần chỉ rõ cả hai đầu **Server** và **Client** để không bao giờ bị đứt khớp nối.

## Bảng Truy Xuất Nguồn Gốc (Sprint 1)

| Mã REQ | Logical Flow | Server Implementation (Module / Class / Method) | Client Implementation (Feature / File / Symbol) | ADR liên quan | Bằng chứng (Commit / Test) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **PHASE-0** (Dọn nền & Roles) | App Boot $\rightarrow$ Seed Roles (`BUYER`, `ADMIN`) $\rightarrow$ Build/Lint Clean | `config/DatabaseSeeder.run()`<br>`account/service/RefreshTokenService.createRefreshToken()` | Xóa `home/components/ProductShowcase.tsx`<br>Fix TS/ESLint (`AuthState.ts`, `ToastContext.tsx`, `FilterSidebar.tsx`) | — | `[Pending Commit]`<br>`npm run build` & `lint` pass | Chưa bắt đầu |
| **REQ-01** (Catalog Sync & USD) | Guest mở `/` hoặc `/products` $\rightarrow$ `GET /api/v1/categories` $\rightarrow$ Lọc theo `slug`/`certs`/`USD` $\rightarrow$ `GET /api/v1/products/search` | `config/SecurityConfig.securityFilterChain()`<br>`product/service/ProductService.mapToDTO()` & `createProduct()`<br>`product/repository/ProductSpecification` (`distinct(true)`) | `utils/formatCurrency.ts`<br>`home/components/Navbar.tsx`<br>`home/components/FilterSidebar.tsx`<br>`home/components/HeroBanner.tsx`<br>`auth/store/authSlice.ts` & `LoginPage.tsx` | `ADR-01` | `[Pending Commit]` | Chưa bắt đầu |
| **REQ-02** (PDP, JSONB Variants & Stock) | Click `ProductCard` $\rightarrow$ `/products/:productCode` $\rightarrow$ `GET /api/v1/products/{productCode}` $\rightarrow$ Chọn variant JSONB $\rightarrow$ Đổi giá & tồn kho | `product/controller/ProductController.getProductDetail()`<br>`product/service/ProductService.getProductDetail()`<br>`product/service/InventoryService.getAvailableQuantities()`<br>`product/dto/ProductDetailResponseDTO` | `home/api/productApi.ts` (`getProductDetail`)<br>`home/components/ProductCard.tsx`<br>`home/pages/ProductDetailPage.tsx`<br>`App.tsx` (Route `/products/:productCode`) | `ADR-01`, `ADR-02` | `[Pending Commit]` | Chưa bắt đầu |
| **REQ-03B** (AI Catalog Enricher) | Mô tả thô $\rightarrow$ LLM Structured Output $\rightarrow$ PO Approve $\rightarrow$ `POST /api/v1/products` + `POST /api/v1/products/{code}/variants` | `product/controller/ProductController.createProduct()`<br>`product/controller/ProductVariantController.createVariant()`<br>`product/dto/ProductRequestDTO` | `[Workflow file / n8n JSON sẽ gắn link tại đây]` | `ADR-03` | `[Pending Demo / Commit]` | Chưa bắt đầu |
| **REQ-03A** (AI Contract Auditor) | `git push` có tag `[REQ-xx]` $\rightarrow$ Đọc `git diff` + `01_SCOPE_AND_CONTRACTS.md` $\rightarrow$ Cảnh báo lệch Contract & xuất Release Notes | `.github/workflows/contract-auditor.yml` *(hoặc n8n webhook)* | Đối chiếu chéo với `docs/01_SCOPE_AND_CONTRACTS.md` | `ADR-03` | `[Pending PR Run]` | Chưa bắt đầu |

## Checklist tự kiểm tra trước khi phản biện / demo
1. Chỉ vào bất kỳ tính năng nào trên UI: bạn có đọc vanh vách được **Endpoint $\rightarrow$ Controller $\rightarrow$ Service $\rightarrow$ Repository** mà không cần mò lại code không?
2. Nếu bị hỏi **"Vì sao làm cách này mà không làm cách khác?"**: bạn có trỏ ngay được sang đúng mã `ADR-xx` trong `03_DECISION_LOG.md` không?
3. Nếu bị hỏi **"Làm sao chứng minh nó chạy đúng?"**: bạn có sẵn mã Commit hoặc Test case tương ứng ở cột Bằng chứng không?
