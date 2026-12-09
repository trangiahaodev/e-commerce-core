# 03. Decision Log (ADR) — GreenHarvest

**Nguyên tắc sử dụng:** Chỉ ghi vào file này khi đứng trước một **ngã rẽ quyết định** (có ít nhất 2 phương án cần cân nhắc, hoặc thay đổi từ phương án T1 sang T2). Mỗi mục viết tối đa 4 phần trong ~2 phút để giữ thói quen lâu dài và làm vốn trả lời câu hỏi *"Vì sao thiết kế như vậy?"* khi phản biện hoặc phỏng vấn PO/Tech Lead.

## [ADR-01] Thống nhất đơn vị tiền tệ toàn hệ thống là USD (`$`)
- **Ngày:** 2026-12-09 | **Trạng thái:** Đã chốt | **Liên quan:** `REQ-01`, `REQ-02`
- **Bối cảnh (T1):** Dữ liệu sản phẩm và giao diện GreenHarvest đều viết bằng tiếng Anh (`Organic Fruits`, `ProductCard` in ký hiệu `$`), nhưng `FilterSidebar` lại cấu hình thanh trượt giá `0 – 1,000,000` (step `50,000` theo tỷ lệ VND) và file `formatCurrency.ts` đã bị xóa ở commit `92d9022`.
- **Các phương án đã cân nhắc:**
  - *(A) Dùng VND (`₫`):* Hợp với người dùng Việt Nam, nhưng phải dịch/đổi lại toàn bộ giá và nội dung tiếng Anh trong `seed-products.json` và UI.
  - *(B) Dùng USD (`$`):* Khớp 100% với ngôn ngữ giao diện, tên sản phẩm tiếng Anh và cấu trúc `seed-products.json` hiện có.
- **Lựa chọn & Đánh đổi:** Chọn **(B) USD (`$`)**. Được: đồng bộ nhanh toàn bộ storefront, làm portfolio quốc tế đẹp. Chấp nhận mất: nếu sau này tích hợp cổng thanh toán nội địa VNPay/MoMo thì cần thêm bước quy đổi tỷ giá ở tầng Payment.
- **Hậu kiểm:** *(Cập nhật sau khi hoàn thành `REQ-01` — ghi rõ thang giá thực tế của `FilterSidebar` sau khi check `seed-products.json`.)*

## [ADR-02] Thiết kế API PDP trả gộp dữ liệu nhưng tách ranh giới `InventoryService` (Lộ trình Monolith $\rightarrow$ Microservices)
- **Ngày:** 2026-12-09 | **Trạng thái:** Đã chốt | **Liên quan:** `REQ-02`
- **Bối cảnh (T1):** Trang Product Detail Page cần hiển thị đồng thời thông tin `Product`, danh sách `ProductVariant` (JSONB) và số lượng tồn kho `Inventory.availableQuantity`. Dự án hiện là Modular Monolith (`ecommerce-core`), nhưng có roadmap học và tách sang Microservices ở T2.
- **Các phương án đã cân nhắc:**
  - *(A) Tách 2 API riêng ngay từ đầu:* Frontend gọi `GET /api/v1/products/{code}` xong gọi tiếp `GET /api/v1/inventories?skus=...`. Đúng kiểu Microservices sớm nhưng tăng độ trễ mạng (waterfall/2 round-trips) và làm phức tạp code Frontend lúc chưa cần thiết.
  - *(B) Trả gộp bằng cách cho `ProductService` query trực tiếp `InventoryRepository`:* Code nhanh nhất nhưng tạo kết nối chặt (tight coupling) giữa bảng `products` và `inventories`, sau này tách `inventory-service` sẽ phải đập đi viết lại nhiều chỗ.
  - *(C) Trả gộp ở API Contract (`ProductDetailResponseDTO`), nhưng bên trong tách rạch ròi ranh giới gọi qua `InventoryService`:* `ProductService` không được gọi trực tiếp `InventoryRepository` mà chỉ gọi một interface/method duy nhất của `InventoryService` nhận vào danh sách `sku` và trả về `Map<String, Integer>`.
- **Lựa chọn & Đánh đổi:** Chọn **(C)**. Được: Frontend chỉ tốn 1 request gọn nhẹ ở T1, đồng thời giữ ranh giới module sạch để sang T2 khi tách `inventory-service` thành microservice độc lập, chỉ cần đổi phần triển khai bên trong `InventoryService` thành HTTP/gRPC client mà **không vỡ hợp đồng với Frontend**. Chấp nhận mất: thêm 1 lớp service mỏng ngay từ giai đoạn Monolith.
- **Hậu kiểm:** *(Cập nhật sau khi hoàn thành `REQ-02`.)*

## [ADR-03] Xếp thứ tự triển khai 30% AI Automation: Hướng B (`REQ-03B`) trước $\rightarrow$ Hướng A (`REQ-03A`) sau
- **Ngày:** 2026-12-09 | **Trạng thái:** Đã chốt | **Liên quan:** `REQ-03B`, `REQ-03A`
- **Bối cảnh (T1):** Muốn làm cả 2 workflow AI Automation trong Sprint 1: (B) AI chuẩn hóa dữ liệu nông sản đẩy vào Catalog API và (A) AI kiểm tra lệch Contract + viết Release Notes từ git diff.
- **Các phương án đã cân nhắc:**
  - *(A) Làm song song cả 2 cùng lúc với Phase 1:* Dễ phân tán sự tập trung, loãng trọng tâm 70% PO và tăng nguy cơ bỏ ngang.
  - *(B) Làm tuần tự B $\rightarrow$ A sau khi xanh Phase 1:* Hướng B nhanh, độc lập, nhìn thấy ngay sản phẩm thật lên giao diện; còn Hướng A cần sẵn lịch sử commit có tag `[REQ-xx]`/`[ADR-xx]` từ Phase 1 để chạy kiểm chứng trên dữ liệu thật.
- **Lựa chọn & Đánh đổi:** Chọn **(B) Tuần tự Phase 2A (`REQ-03B`) $\rightarrow$ Phase 2B (`REQ-03A`)**. Được: giữ kỷ luật PO prioritization, mỗi chặng đều có sản phẩm chạy thật để demo. Chấp nhận mất: Hướng A sẽ hoàn thành muộn hơn 1–2 ngày.
- **Hậu kiểm:** *(Cập nhật sau khi xong Phase 2.)*

## [Template cho quyết định tiếp theo — ADR-04]
- **Ngày:** YYYY-MM-DD | **Trạng thái:** Đang cân nhắc / Đã chốt | **Liên quan:** `REQ-xx`
- **Bối cảnh (T1/T2):** ...
- **Các phương án đã cân nhắc:** (A) ... vs. (B) ...
- **Lựa chọn & Đánh đổi:** Chọn ... Được: ... Chấp nhận mất: ...
- **Hậu kiểm:** ...
