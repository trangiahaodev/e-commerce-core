# 04. Retrospective & Learning Log — GreenHarvest

**Nguyên tắc sử dụng:** Viết nhanh trong 5–10 phút sau mỗi mốc lớn (Phase/Sprint). Chỉ giữ đúng 3 mục để biến trải nghiệm thực tế thành năng lực thật, tránh lặp lại lỗi cũ.

## Retro #0 — Bài học nền từ Java WWW & Kiểm toán GreenHarvest (2026-12-09)
- **Đúng thiết kế:** Tư duy Modular Monolith (`account`, `auth`, `product`), Split-Cookie JWT, JSONB `attributes` cho biến thể nông sản, Optimistic Locking ở `Inventory` và kiến trúc URL-driven trên `ProductListingPage` đều là nền tảng kỹ thuật tốt.
- **Vỡ / Lệch:**
  1. Setup môi trường kỹ nhưng quên chốt Contract giữa hai đầu (Java WWW lệch giữa 5 member; GreenHarvest lệch slug danh mục giữa `Navbar` và `seed-products.json`, lệch tiền tệ `$` và thang giá `1,000,000`).
  2. Thiếu hệ thống lưu trữ ngoài bộ não ("chạy bằng RAM"): Server chưa `git init`, bỏ dở dự án nửa năm quay lại quên sạch ngữ cảnh và để tồn 8 lỗi TS + 12 lỗi ESLint.
- **1 hành động sửa cụ thể cho Sprint 1:** Không viết dòng code tính năng mới nào trước khi chốt xong `01_SCOPE_AND_CONTRACTS.md` (Input/Output Contract) và bật `git init` + build/lint xanh ở Phase 0.

## Retro #1 — Sau khi hoàn thành Phase 1 (70% PO: Discovery $\rightarrow$ PDP)
- **Ngày:** `[Điền sau khi xong Phase 1]`
- **Đúng thiết kế:** ...
- **Vỡ / Lệch:** ...
- **1 hành động sửa cụ thể cho lần sau:** ...

## Retro #2 — Sau khi hoàn thành Phase 2 (30% AI Automation: B $\rightarrow$ A)
- **Ngày:** `[Điền sau khi xong Phase 2]`
- **Đúng thiết kế:** ...
- **Vỡ / Lệch:** ...
- **1 hành động sửa cụ thể cho lần sau:** ...
