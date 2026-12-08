---
paths:
  - "**/commonTest/**"
  - "**/androidHostTest/**"
  - "**/androidDeviceTest/**"
  - "**/iosTest/**"
  - "**/*Test.kt"
---

# Test

- `kotlin-test` + `kotlinx-coroutines-test` trong `commonTest`. MockK / Turbine chưa có (thêm phải hỏi): fake tại biên
  interface Repository / Manager, không mock UseCase hay class final.
- Không comment trong test; tên hàm dạng backtick nói hành vi. Tên test ở `commonTest` / `iosTest` không có dấu phẩy:
  Kotlin/Native không compile được, máy không chạy test iOS (Windows) sẽ không thấy lỗi (`tools/check-rules.sh`).
- Code có logic test được bằng unit test (mapper, quy tắc tính toán, hàm thuần, Intent → State / Effect) thì viết test
  cùng lúc với code; test của module đã sửa phải pass trước khi báo xong. Phần dính nền tảng thì tách logic thuần ra để
  test.
- Ưu tiên: UseCase, ViewModel (Intent → State / Effect), mapper, `XxxPrefs` (mặc định, đọc ghi hai chiều, JSON hỏng).
- Bắt buộc riêng của dự án:
  - âm lịch (`core:domain`, package `calendar`): so mọi ngày 1900–2100 với fixture;
  - bộ tính lịch nhắc: thứ tự ưu tiên, ngân sách 64 thông báo iOS, khoảng cách chuông;
  - Room: test migration cho mọi phiên bản schema;
  - sao lưu: xuất rồi nhập ra đủ dữ liệu.
- Mở rộng test của khu vực đã có thay vì tạo bộ test song song.
- Chạy riêng class đang sửa khi lặp, chạy cả module (`:<module>:allTests`) trước khi báo xong.
