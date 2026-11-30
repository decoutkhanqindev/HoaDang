# Font

App dùng một font: Archivo (Khang chốt 30/11/2026). Tệp TTF tĩnh từng độ đậm ở `core/designsystem/src/commonMain/composeResources/font/`, lấy từ danh sách tải chính thức của Google Fonts (`https://fonts.google.com/download/list?family=Archivo`, tệp nằm ở `fonts.gstatic.com`). Giấy phép SIL Open Font License 1.1: `OFL-Archivo.txt`.

| Họ font | Độ đậm | Tệp trong app | Tệp gốc | Ngày lấy |
|---|---|---|---|---|
| Archivo | 400, 500, 600, 700 | `archivo_regular.ttf`, `archivo_medium.ttf`, `archivo_semibold.ttf`, `archivo_bold.ttf` | `static/Archivo-<Độ đậm>.ttf` | 28/11/2026 |
| Archivo ExtraCondensed | 800 | `archivo_extracondensed_extrabold.ttf` | `static/Archivo_ExtraCondensed-ExtraBold.ttf` (SHA-256 `19e5df27…a0a8`) | 30/11/2026 |

- Archivo 400–700 cho mọi kiểu chữ; Archivo ExtraCondensed 800 cho số lịch, bộ đếm (`Number*`), thay Anton. Spectral, Anton đã gỡ ngày 30/11/2026.
- Dùng tệp tĩnh, không dùng font variable (rule `compose-ui.md`, check "Font variable" của `tools/check-rules.sh`).
- Đã kiểm đủ 134 chữ có dấu tiếng Việt (ă â đ ê ô ơ ư, hoa và thường, với 5 dấu thanh) ở cả 5 tệp.
- Thêm độ đậm mới: lấy đúng tệp tĩnh từ danh sách trên, đặt tên `<họ font>_<độ đậm>.ttf`, khai ở `Typography.kt`.
