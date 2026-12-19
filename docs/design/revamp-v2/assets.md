# Bản v2: nền, icon, icon app

Nguồn: folder Drive `hoa_dang` của Khang (`background.webp` + `icon in app/` 21 icon), tải ngày 19/12/2026 vào `~/reskin/figma-reskin/x-spiritual-v2/_drive/`; bản đã xử lý (cắt quầng 6 icon) ở `x-spiritual-v2/img/`. Icon app do bản vẽ v2 tự vẽ (`lib.app_icon_layers`), Khang đã duyệt ngày 19/12/2026. Thay cho bộ trong [`../assets.md`](../assets.md) ở các phần ghi dưới đây; phần không nhắc (69 icon Phosphor, quy trình xuất, kiểm đủ cặp) giữ nguyên.

## 1. Nền chung (`background.webp`)

| Mục | Giá trị |
|---|---|
| Tệp | `x-spiritual-v2/img/background.webp` (giống bản Drive), WebP RGB 853 × 1844 px, không trong suốt, khoảng 1,7 MB |
| Hình | Tranh màu nước: giấy dó kem, mây núi mờ, lá sen xanh viền vàng kim; búp sen hồng trên trái, sen hồng dưới trái, sen trắng dưới phải |
| Đặt trong code | `core:designsystem/src/commonMain/composeResources/drawable/paper_backdrop.webp` (dùng chung Android và iOS). Không đặt tên `background`: accessor sinh ra `Res.drawable.background` trùng tên với `Modifier.background` khi import, file Compose nào cũng vướng |
| Cách phủ | Cover theo kích thước cửa sổ, căn giữa trên (CSS `center top / cover`). Khung 360 × 800 dp cắt khoảng 5 dp mỗi bên |
| Đứng yên | Không cuộn theo nội dung; khi chuyển màn, mỗi màn vẽ tranh ở toạ độ cửa sổ nên tranh không trượt theo màn (components mục 1, `AppPaperBackdrop`) |
| Màn dài | Màn cao hơn một cửa sổ (3.7, 2.5…): nội dung cuộn trên tranh đứng yên. Ảnh bản vẽ màn dài đặt tranh 370 × 800 ở đầu, phần dưới là giấy: đó chỉ là cách dựng ảnh tĩnh |
| Giải mã | Một lần mỗi lần mở app, ngoài luồng chính (rule `compose-ui.md`: ảnh lớn không dùng `painterResource` trên luồng chính). Đọc byte bằng `getDrawableResourceBytes`, giải mã `decodeToImageBitmap()` trong `Dispatchers.Default`, giữ `ImageBitmap` dùng chung (`AppPaperBackdropState`, cấp qua `LocalPaperBackdrop` ở `core:designsystem`, nạp ở `App()`). Bộ nhớ khoảng 6,3 MB (853 × 1844 × 4) |
| Trước khi giải mã xong | Vẽ `ground` `#F3E8D2`; tranh hiện dần 200 ms khi có (mức Giảm / Tối thiểu: hiện ngay) |
| Làm mờ | Tranh là nguồn làm mờ của thẻ giấy (`appBlurSource()` như `LotusBackdrop` cũ) |
| Phủ thêm | Thiền 9.4–9.8: giấy `#F3E8D2` @0,42. Canh ảnh 4.11: mực `#1C1E16` @0,84. Ảnh chia sẻ 2.6, 2.7: tranh làm nền khung |

Màn chờ của hệ thống (trước 1.1) không dùng tranh: nền đặc `#F3E8D2` (mục 3).

## 2. 21 icon màu

- Tệp: `x-spiritual-v2/img/hd-<tên>.webp`, WebP RGBA 231–242 px. 6 icon `today`, `calendar`, `rites`, `practice`, `mo`, `bell` đã cắt lớp quầng trắng mờ (đục khoảng 5 %) phủ cả ô; 15 icon còn lại giữ nguyên.
- Đặt trong code: `core:designsystem/src/commonMain/composeResources/drawable/hd_<tên>.webp` (gạch dưới thay gạch ngang, ví dụ `hd_moon_full.webp`). Một bản duy nhất, không chia thư mục mật độ: luôn vẽ với cỡ cố định nên không phụ thuộc cỡ gốc.
- Vẽ bằng `Image(painterResource(Res.drawable.hd_xxx), contentDescription, Modifier.size(n.dp))`, không `tint`, không `ColorFilter`. Ảnh nhỏ (khoảng 0,2 MB khi giải mã mỗi icon), `painterResource` có bộ đệm nên dùng được (rule: `painterResource` cho icon nhỏ).
- Luật cỡ: từ 20 dp trở lên dùng icon màu; dưới 20 dp (chú thích lưới tháng 11 dp, nhãn widget 13–14 dp, dấu cờ lễ) dùng `ic_hd_<tên>.xml` (nét, giữ bộ cũ) có tô màu token. 241 px đủ nét tới khoảng 80 dp ở máy 3x; chỗ lớn nhất trong bản vẽ là 56 dp (style guide) và khung ảnh thờ mặc định (icon đèn hoa sen ≤ 80 dp).
- Thanh trên (`AppIconButton`) luôn dùng icon nét, kể cả `hd-*`.

| Icon | Tệp v2 | Thay chỗ dùng (bản v2) | Cỡ |
|---|---|---|---|
| `hd-today` | `hd_today.webp` | Thanh tab "Hôm nay"; hàng "Widget" 10.1 | 32 / 26; 32 |
| `hd-calendar` | `hd_calendar.webp` | Thanh tab "Lịch"; 1.4; 10.8 "Âm lịch" | 32 / 26; 26; 32 |
| `hd-rites` | `hd_rites.webp` | Thanh tab "Lễ Việt" | 32 / 26 |
| `hd-practice` | `hd_practice.webp` | Thanh tab "Tu tập"; 1.4 | 32 / 26; 26 |
| `hd-mo` | `hd_mo.webp` | Thẻ Gõ mõ 2.1 (40), 7.1 (52); hình pháp khí 7.2 | 40 / 52 / lớn |
| `hd-bell` | `hd_bell.webp` | 5.4, 7.1, 7.10, 9.9 hàng "Tiếng chuông", 10.1 "Thông báo", 10.3, 12.6 | 32–52 |
| `hd-khanh` | `hd_khanh.webp` | 7.5 (pháp khí khánh), 12.3 | 32 / lớn |
| `hd-mala` | `hd_mala.webp` | 7.1 thẻ và hàng "Chuỗi hạt" (thay icon vẽ riêng của bản 14), 12.3 | 32 / 52 |
| `hd-incense` | `hd_incense.webp` | 5.4 nhóm thần linh | 32 |
| `hd-lantern` | `hd_lantern.webp` | Ảnh mặc định của khung ảnh thờ (`AppPortraitFrame`, 4.1, 4.2, 4.4, 4.12, thay `ill_portrait_lantern`) | 0,86 × khung |
| `hd-sutra` | `hd_sutra.webp` | Thẻ Tụng kinh 2.1, 7.1, 8.1, 8.4, 10.1 "Nội dung", 10.8 | 32–52 |
| `hd-scroll` | `hd_scroll.webp` | 4.7, 5.1, 5.2, 5.5, 7.7 câu niệm, 8.1, 10.8 | 32 |
| `hd-portrait` | `hd_portrait.webp` | 1.5, 4.3, 5.4, 10.3, 3.4–3.6 | 32 |
| `hd-tray` | `hd_tray.webp` | 5.1 Sắm lễ; 5.4 nhóm "Tết" (bản 14: `sparkle`) | 32 |
| `hd-moon-full` | `hd_moon_full.webp` | 1.5, 5.4, 10.3 | 32 |
| `hd-moon-new` | `hd_moon_new.webp` | (widget màn hình khoá iOS dùng bản nét) | |
| `hd-hours` | `hd_hours.webp` | (nhãn widget dùng bản nét 13 dp) | |
| `hd-convert` | `hd_convert.webp` | 3.1–3.3, 4.4 | 32 |
| `hd-bodhi` | `hd_bodhi.webp` | Thẻ Thiền 2.1, 7.1 | 40 / 52 |
| `hd-festival` | `hd_festival.webp` | 1.5, 5.4, 10.3, 10.4, 10.8 (dấu cờ trên lưới tháng dùng bản nét) | 32 |
| `hd-candle` | `hd_candle.webp` | Dành cho thắp đèn tưởng niệm (F24, P2) | |

Chỗ dùng chính xác từng màn: chạy `grep -n "hd-" ~/reskin/figma-reskin/x-spiritual-v2/screens_*.py`, hoặc xem cột icon trong phần "(tự trích)" của `docs/spec/flow-*.md` (`icon hd-xxx n dp`).

Hình minh hoạ bỏ: `ill_lotus_red.xml`, `ill_lotus_blue.xml` (hai hoa sen sau kính), `ill_lotus_lamp.xml` (dấu app cũ), `ill_portrait_lantern.xml` (ảnh mặc định khung ảnh thờ). Xoá khi hết nơi dùng.

## 3. Icon app, màn chờ, icon thông báo

Hình: đèn hoa sen 5 cánh men ngọc, viền vàng kim nổi, ngọn lửa vàng, đế vàng cong; nền giấy dó kem có 2 dải sương men ngọc. Ảnh duyệt: `x-spiritual-v2/_review/app-icon-v2.png`; tệp lớp: `x-spiritual-v2/_review/app-icon/` (`android-background.svg`, `android-foreground.svg`, `android-monochrome.svg`, `ios-default.svg`, `ios-dark.svg`, `ios-tinted.svg`, `ios-1024.png`). Nguồn vẽ: `lib.app_icon_layers(variant)` (lưới 108 của adaptive icon), `lib.app_icon_svg`.

| Tài nguyên | Android | iOS | Quy cách |
|---|---|---|---|
| Icon app | Adaptive: `drawable/ic_launcher_background.xml` (xuyên tâm `#FCF7E8` → `#EDDFBE` + 2 dải sương `#7B9A67` @0,20 / @0,16), `drawable-{mdpi…xxxhdpi}/ic_launcher_foreground.png` (đèn sen có chuyển màu, nằm trong vùng an toàn 66 dp; PNG 5 mật độ vì chuyển màu theo khung hình của SVG không đổi thẳng sang VectorDrawable), `ic_launcher_monochrome.xml` (bóng một màu cho icon theo chủ đề Android 13+); `mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml` giữ cấu trúc | `AppIcon.appiconset`: 1024 × 1024 sáng (`ios-default`), tối (`ios-dark`: nền `#2F3D2B` → `#1B2519`), tô màu (`ios-tinted`: nền đen, đèn xám `#D9D9D9` @0,92) | Lớp Android 108 × 108 dp, hình chính trong 66 dp giữa ([Android, Adaptive icons](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive)); iOS bố cục 1024 px có kiểu default, dark, tinted ([Apple HIG, App icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)) |
| Icon store | `play/ic_launcher_512.png` từ bản sáng | Dùng icon 1024 | Như bộ cũ |
| Màn chờ | `drawable-{mdpi…xxxhdpi}/ic_splash.png`: tiền cảnh đèn sen (không nền), nằm trong vòng tròn 192 dp của khung 288 dp; nền màn chờ `#F3E8D2` (`values/colors.xml`, `values-v31/themes.xml`); bỏ `values-night` cho màn chờ (app không còn giao diện tối) | `LaunchMark.imageset` thay bằng đèn sen mới (bỏ biến thể Dark), `LaunchBackground.colorset` `#F3E8D2` | Android 12: icon màn chờ 288 dp, hình trong vòng 192 dp ([Android, Splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen)) |
| Icon thông báo | `drawable/ic_stat_hoadang.xml`: đèn sen một màu trắng 24 dp (bóng của lớp monochrome) | Hệ điều hành dùng icon app | `setSmallIcon()` bắt buộc ([Android, Create a notification](https://developer.android.com/develop/ui/views/notifications/build-notification)) |
| Dấu app trong app | `core:designsystem/composeResources/drawable/ill_app_mark.webp`: bản sáng cắt vuông (nền + tiền cảnh) 288 px, dùng cho `AppLogo` (1.1, 10.9, khung chia sẻ, thông báo mẫu 1.5) | Như Android (dùng chung) | Ảnh, vẽ bằng `Image` không tô; 288 px đủ nét cho cỡ lớn nhất 96 dp ở máy 3x |

Xuất tệp: `python3.14 _tools/export_v2_icon.py <thư mục ra>` trong `x-spiritual-v2` (cần Chrome của `~/reskin/env.sh` và Pillow; dùng lại `svg_to_vd`, `page` của `export_assets.py`) ra đủ bộ Android (`android/res/…`, `android/play/ic_launcher_512.png`), iOS (`AppIcon.png`, `AppIcon-Dark.png`, `AppIcon-Tinted.png` đúng tên trong catalog của app; `LaunchMark@1x/2x/3x.png` + `Contents.json` không biến thể tối) và `common/…/ill_app_mark.webp`. Đã chép vào `androidApp/src/main/res`, `iosApp/iosApp/Assets.xcassets`, `core:designsystem` và bộ `docs/design/assets/` (mốc R4, README Q9).

## 4. Widget

- Màu widget theo theme mới, chỉ bản sáng (README Q16; [`components.md`](components.md) mục 3, dòng widget): Glance (`androidApp/src/main/res/values/colors.xml`: chữ `#2A2A1E`, phụ `#6B6650`, chính `#4A7550`, đậm `#2F5537`, đỏ `#9A4236`, Kính mờ `#F9F3E4`, Trắng `widget_paper` `#FCF8EE`, dải đầu `#6E9468` → `#4A7550` chữ `#FBF3DC`, kẻ `#C09423` @0,22, đường xé `#4A7550` @0,3, ô hôm nay men ngọc `#ECF2E2` → `#DEE7D0` viền `#C09423` @0,8; nền Tối giữ `#0E1522`, chữ trắng, phụ trắng @0,78; bỏ `values-night/colors.xml`), WidgetKit (`iosApp/HoaDangWidget/WidgetStyleKit.swift`: một bảng màu giấy, nền `containerBackground` `#FCF8EE`), xem trước trong app (`WidgetPreview` của 11.1, `AppWidgetFace`). Giữ tuỳ chọn nền Tối của widget Android.
- Font widget iOS: thay 4 tệp Archivo trong `iosApp/HoaDangWidget/Fonts/` và `Info.plist` (`UIAppFonts`) bằng Lora 500 / 600 / 700 (`Lora-Medium`, `Lora-SemiBold`, `Lora-Bold`; widget không dùng 400); số dùng `Lora-Bold` thay `ArchivoExtraCondensed-ExtraBold`.
- Font widget Android: Glance chỉ dùng được họ phông của hệ thống; chữ và số đổi từ `sans-serif-condensed` / mặc định sang `FontFamily.Serif` (gần Lora hơn).
- Icon nét trong widget (`ic_hd_*.xml` của `androidApp`, `WidgetAssets.xcassets`) giữ: dưới 20 dp.
- Ảnh xem trước Android 11 (`widget_preview_*.png`, flow-11 quyết định 11) làm ở đợt rà phát hành như kế hoạch cũ, dựng lại từ bản vẽ v2.

## 5. Giấy phép (10.9 "Giấy phép mã nguồn mở")

- "Phông chữ Archivo" (`about_lib_archivo`) đổi thành "Phông chữ Lora", giấy phép SIL OFL 1.1.
- Tranh nền và 21 icon do Khang cung cấp (Drive `hoa_dang`): không phải mã nguồn mở, không ghi vào danh sách giấy phép.
