---
paths:
  - "core/domain/src/*/kotlin/com/decoutkhanqindev/hoadang/core/domain/calendar/**"
---

# Âm lịch và lịch vạn sự

- Thuật toán của Hồ Ngọc Đức (https://www.xemamlich.uhm.vn/calrules.html): kinh tuyến 105° Đông, `timeZone = 7.0`.
  Không dùng thư viện hay lịch âm Trung Quốc của hệ điều hành (tính theo GMT+8, có tháng lệch một ngày).
- Package `calendar` của `core:domain` (trước là module `core:calendar`, gộp 01/12/2026). Không import phần khác của
  domain (model, UseCase, Repository…): chỉ thư viện chuẩn, kotlinx-datetime, `core:common` và chính package này.
- Kotlin thuần, chỉ `commonMain`; ngày dương dùng `LocalDate` của kotlinx-datetime.
- Kiểu dữ liệu: `LunarDate(day, month, year, isLeapMonth)`; đổi âm → dương trả `null` khi ngày âm không tồn tại (ngày 30
  của tháng thiếu, tháng nhuận không có trong năm).
- Tiết khí tính theo kinh độ Mặt Trời; can chi ngày / tháng / năm tính bằng công thức, không bảng cứng.
- Lịch vạn sự (hoàng đạo, sao, trực, việc nên / kiêng, tuổi xung) đọc quy tắc dạng dữ liệu từ gói nội dung; code chỉ chạy
  quy tắc, không viết cứng nội dung từng ngày.
- Mọi thay đổi trong package phải giữ test so sánh 1900–2100 với fixture sinh từ bảng của tác giả: khớp mọi tháng, trừ
  31 tháng lệch đã liệt kê trong `LunarMonthsFixture` (lý do: `docs/spec/shared-calendar.md` mục 7). Danh sách lệch
  không được dài thêm; sửa thuật toán làm lệch thêm tháng nào thì hỏi Khang.
- Tính theo tháng / năm và lưu đệm; hàm công khai không làm việc nặng lặp lại cho cùng một tháng.
