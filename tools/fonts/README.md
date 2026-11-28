# Font

Tệp TTF tĩnh từng độ đậm ở `core/designsystem/src/commonMain/composeResources/font/`, lấy ngày 28/11/2026 từ danh sách tải chính thức của Google Fonts (`https://fonts.google.com/download/list?family=<họ font>`, tệp nằm ở `fonts.gstatic.com`). Giấy phép SIL Open Font License 1.1: `OFL-Anton.txt`, `OFL-Archivo.txt`, `OFL-Spectral.txt`.

| Họ font | Độ đậm | Tệp trong app | Tệp gốc |
|---|---|---|---|
| Anton | 400 | `anton_regular.ttf` | `Anton-Regular.ttf` |
| Archivo | 400, 500, 600, 700 | `archivo_regular.ttf`, `archivo_medium.ttf`, `archivo_semibold.ttf`, `archivo_bold.ttf` | `static/Archivo-<Độ đậm>.ttf` (bản thường, không phải Condensed) |
| Spectral | 500, 600, 700 | `spectral_medium.ttf`, `spectral_semibold.ttf`, `spectral_bold.ttf` | `Spectral-<Độ đậm>.ttf` |

- Dùng tệp tĩnh, không dùng font variable (rule `compose-ui.md`, check "Font variable" của `tools/check-rules.sh`).
- Đã kiểm bảng ký tự (cmap) của cả 8 tệp: đủ 134 chữ có dấu tiếng Việt (ă â đ ê ô ơ ư, hoa và thường, với 5 dấu thanh).
- Thêm độ đậm mới: lấy đúng tệp tĩnh từ danh sách trên, đặt tên `<họ font>_<độ đậm>.ttf`, khai ở `Typography.kt`.
