# Font

App dùng một font: Lora (bản v2 "sen giấy dó", Khang duyệt 19/12/2026; trước đó Archivo, chốt 30/11/2026). Tệp TTF tĩnh từng độ đậm ở `core/designsystem/src/commonMain/composeResources/font/`, lấy từ bản phát hành chính thức `v3.021` (22/10/2025) của [cyrealtype/Lora-Cyrillic](https://github.com/cyrealtype/Lora-Cyrillic/releases/tag/v3.021), tệp `Lora.zip`, thư mục `ttf/`. Giấy phép SIL Open Font License 1.1: `OFL-Lora.txt` (tệp `OFL.txt` của cùng bản phát hành).

| Họ font | Độ đậm | Tệp trong app | Tệp gốc | Ngày lấy |
|---|---|---|---|---|
| Lora | 400, 500, 600, 700 | `lora_regular.ttf`, `lora_medium.ttf`, `lora_semibold.ttf`, `lora_bold.ttf` | `ttf/Lora-<Độ đậm>.ttf` (SHA-256 `c72a9250…cef3`, `0342ce54…1f9a`, `a9f5bbce…1a81`, `32baf740…3791`) | 19/12/2026 |

- Lora 400–700 cho mọi kiểu chữ; số lịch, bộ đếm (`Number*`) dùng Lora 700. Archivo, Archivo ExtraCondensed đã gỡ ngày 19/12/2026.
- Widget iOS nhúng `lora_medium.ttf`, `lora_semibold.ttf`, `lora_bold.ttf` (`iosApp/HoaDangWidget/Fonts/`, `UIAppFonts`). Widget Glance không nạp được font riêng, dùng họ serif của hệ thống.
- Dùng tệp tĩnh, không dùng font variable (rule `compose-ui.md`, check "Font variable" của `tools/check-rules.sh`).
- Đã kiểm đủ 134 chữ có dấu tiếng Việt (ă â đ ê ô ơ ư, hoa và thường, với 5 dấu thanh) ở cả 4 tệp.
- Thêm độ đậm mới: lấy đúng tệp tĩnh từ bản phát hành trên, đặt tên `<họ font>_<độ đậm>.ttf`, khai ở `Typography.kt`.
