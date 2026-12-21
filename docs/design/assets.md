# Hoa Đăng: bộ icon và tài nguyên hình (Android + iOS)

Ngày 28/11/2026 (bản 14). Bản v2 "sen giấy dó" (19/12/2026) thay icon app, màn chờ, icon thông báo (đã xuất lại vào bộ này), thêm 21 icon màu, tranh nền và dấu app mới: [`revamp-v2/assets.md`](revamp-v2/assets.md). Bộ icon và hình riêng của app, lấy từ đồ vật trong gian thờ Việt và việc tu tập (bát hương, mõ, khánh, chuông đồng, chuỗi hạt, đèn hoa sen, khung ảnh thờ, tờ lịch bloc). Mỗi tài nguyên có đủ bản cho cả Android và iOS; danh sách đầy đủ, nơi dùng và đường dẫn tệp nằm trong [`assets/manifest.json`](assets/manifest.json).

## Cách làm để hai nền tảng luôn đủ

- Một nguồn SVG cho mỗi hình ([`assets/src/`](assets/src/)). Sửa ở nguồn rồi xuất lại, không sửa tay tệp đã xuất.
- Icon và hình phẳng trong app là vector XML của Android, đặt ở `core:designsystem/src/commonMain/composeResources/drawable/`. Compose Multiplatform đọc cùng tệp này trên Android và iOS: thư viện hỗ trợ ảnh raster và "vector Android XML images (without references to Android resources)" ([Kotlin, Compose Multiplatform resources](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html)). Một tệp dùng cho hai nền tảng thì không thể có chuyện Android có mà iOS thiếu.
- Ảnh raster (nếu có) trong app cũng nằm ở `composeResources`, chia thư mục theo mật độ `drawable-mdpi` … `drawable-xxxhdpi`; Compose Multiplatform chọn ảnh theo mật độ màn hình của máy trên cả hai nền tảng (mdpi 1x, hdpi 1,5x, xhdpi 2x, xxhdpi 3x, xxxhdpi 4x) ([Kotlin](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html)). Bản 1 không có ảnh raster nào trong app; mọi icon, hoa sen, đèn hoa sen đều là vector.
- Phần chỉ một nền tảng đọc được (icon app, màn chờ, icon thông báo, widget) xuất riêng vào `android/` và `ios/`, và vẫn đi theo cặp trong manifest.
- Kiểm đủ cặp: `python3 docs/design/assets/check_assets.py`. Kết quả lần xuất ngày 28/11/2026: 30 tài nguyên, 23 tệp dùng chung, 34 tệp Android, 11 tệp iOS, không thiếu, không sai kích thước.
- Xuất lại: `python3 export_assets.py <thư mục assets>` trong `~/reskin/figma-reskin/x-spiritual-v2/` (nguồn icon ở `icons_hd.py`, icon app ở `lib.app_icon_layers`).

Vì sao không xuất ảnh PNG mdpi…xxxhdpi và @1x/@2x/@3x cho từng icon: Android khuyên dùng vector cho icon vì một tệp vector dùng được cho mọi mật độ ([Android, Support different pixel densities](https://developer.android.com/training/multiscreen/screendensities)); Apple khuyên dùng PDF hoặc SVG cho "flat icons, interface icons" ([Apple HIG, Images](https://developer.apple.com/design/human-interface-guidelines/images)). Ảnh raster chỉ xuất ở chỗ nền tảng bắt buộc: icon store, icon app iOS, ảnh xem trước widget trên Android 11.

## Cấu trúc thư mục

| Thư mục | Nội dung | Chép vào |
|---|---|---|
| `src/icons/`, `src/illustrations/`, `src/launcher/` | SVG nguồn | Giữ trong repo thiết kế |
| `common/composeResources/drawable/` | `ic_hd_*.xml` (21 icon), `ill_lotus_red.xml`, `ill_lotus_blue.xml`, `ill_lotus_lamp.xml` (vector có chuyển màu `aapt:attr`, cắt khung `46 86 308 308`), `ill_portrait_lantern.xml` | `core:designsystem/src/commonMain/composeResources/drawable/` |
| `android/res/mipmap-anydpi-v26/` | `ic_launcher.xml`, `ic_launcher_round.xml` (adaptive icon) | `androidApp/src/main/res/` |
| `android/res/drawable/` | Lớp nền, đơn sắc của icon app; `ic_stat_hoadang.xml`; icon dùng trong widget Glance | `androidApp/src/main/res/` |
| `android/res/drawable-{mdpi…xxxhdpi}/` | `ic_launcher_foreground.png`, `ic_splash.png` (bản v2); `widget_preview_*.png` | `androidApp/src/main/res/` |
| `android/play/` | `ic_launcher_512.png` | Play Console |
| `ios/Assets.xcassets/` | `AppIcon.appiconset` (sáng, tối, tô màu; trong app đặt tên `AppIcon.png`, `AppIcon-Dark.png`, `AppIcon-Tinted.png`), `LaunchMark.imageset` (bản v2, PNG @1x @2x @3x) | Target app trong Xcode |
| `ios/WidgetAssets.xcassets/` | Icon dùng trong widget (SVG, giữ dữ liệu vector, tô màu theo template) | Target Widget Extension |

## Icon riêng (21)

Lưới 256, nét 16 và đầu nét tròn, cùng độ dày với Phosphor regular đang dùng cho thao tác chung (quay lại, tìm, thêm, xoá, chia sẻ, phát…), để hai bộ đứng cạnh nhau không lệch. Icon một màu; khi dùng thì tô theo token (`Icon(tint = …)` hoặc `ColorFilter.tint`). Tên tài nguyên `ic_hd_<tên>`.

| Icon | Hình | Màn dùng (mã trong `user-flow.md`) | Widget |
|---|---|---|---|
| `hd-today` | Tờ lịch xé, mặt trời | Thanh tab "Hôm nay" (mọi màn có thanh tab) | |
| `hd-calendar` | Tờ lịch tháng, trăng khuyết | Thanh tab "Lịch"; 1.4; 10.8 (nguồn âm lịch) | |
| `hd-rites` | Bát hương ba nén nhang | Thanh tab "Lễ Việt" | |
| `hd-practice` | Hoa sen | Thanh tab "Tu tập"; 1.4 | |
| `hd-mo` | Mõ gỗ tròn có khe, dùi | Lối tắt Gõ mõ (2.1), thẻ Gõ mõ (7.1) | Widget gõ mõ (P1) |
| `hd-bell` | Chuông đồng của chùa | 5.4, 7.1, 7.10, 9.9, 10.3, 12.6 | |
| `hd-khanh` | Khánh hình mây | 12.3 (tiếng khánh sau mỗi biến) | |
| `hd-mala` | Vòng hạt, hạt mẫu châu, tua | 12.3 (đếm vào chuỗi hạt) | Widget lần hạt (P1) |
| `hd-incense` | Nén nhang, khói | 5.4 (Thần linh trong nhà) | |
| `hd-lantern` | Đèn hoa sen trên mặt nước | Dành cho thắp đèn tưởng niệm (F24, P2) | |
| `hd-sutra` | Kinh sách có dải tên | Lối tắt Tụng kinh (2.1), 7.1, 8.1, 8.4, 10.8 | |
| `hd-scroll` | Tờ sớ cuộn hai đầu | Nút Văn khấn (4.7, 5.1), 5.2, 5.5, câu niệm (7.7), 8.1, 10.8 | |
| `hd-portrait` | Khung ảnh thờ, ô vòm | Ngày giỗ (1.5, 4.3, 5.4, 10.3), tạo ngày giỗ (3.4–3.6) | Widget đếm ngược giỗ |
| `hd-tray` | Mâm ngũ quả trên đĩa có chân | Nút Sắm lễ (5.1) | |
| `hd-moon-full` | Trăng tròn | Mùng 1 và rằm (1.5, 5.4, 10.3) | |
| `hd-moon-new` | Trăng non | Widget màn hình khoá iOS (11.3) | Widget màn hình khoá |
| `hd-hours` | Vòng 12 giờ | Nhãn giờ hoàng đạo trên widget ngày ngang (1.6, 11.1–11.3) | Widget ngày ngang |
| `hd-convert` | Mặt trời, trăng, hai mũi tên | Đổi ngày âm dương (3.1–3.3), "Tôi chỉ biết ngày dương" (4.4) | |
| `hd-bodhi` | Lá bồ đề | Lối tắt Thiền (2.1), thẻ Thiền (7.1) | |
| `hd-festival` | Đèn lồng | Ngày lễ (3.1), dịp lễ (1.5, 5.4, 10.3, 10.4, 10.8) | |
| `hd-candle` | Đèn nến | Dành cho thắp đèn tưởng niệm (F24, P2) | |

Mã màn chính xác cho từng icon do script ghi vào `used_in` của manifest mỗi lần xuất (dựng markup từng màn rồi tìm icon).

## Hình minh hoạ

| Tài nguyên | Nội dung | Dùng ở | Tệp |
|---|---|---|---|
| `ill_lotus_red`, `ill_lotus_blue` | Sen hồng đỏ nhiều lớp cánh, súng xanh cánh nhọn lòng chén có nhuỵ; chuyển màu, gân, vệt sáng (Khang chốt 30/11/2026; nguồn `x-spiritual/lotus/`) | Nền sau lớp kính của mọi màn: đỏ là dương lịch, xanh là âm lịch, không tô màu; mờ hơn ở giao diện tối | `common/…/ill_lotus_red.xml`, `ill_lotus_blue.xml`; độ trong theo `lotusAlpha` (sáng 0,92, tối 0,55). Bản cũ `ill_lotus` (6 cánh một màu) đã bỏ |
| `ill_lotus_lamp` | Đèn hoa sen: sen hồng đỏ đỡ ngọn lửa | Dấu app, icon app, màn chờ | `common/…/ill_lotus_lamp.xml` |
| `ill_portrait_lantern` | Đèn hoa sen thắp sáng | Ảnh mặc định trong khung ảnh thờ khi chưa đặt ảnh (4.1, 4.2, 4.4, 4.12) | `common/…/ill_portrait_lantern.xml` |

Ảnh chân dung trong bản vẽ (4.1, 4.7, 4.10–4.12) là hình vẽ minh hoạ, không phải người thật, và không đóng gói vào app.

## Icon app, màn chờ, thông báo

| Tài nguyên | Android | iOS | Quy cách và nguồn |
|---|---|---|---|
| Icon app | Adaptive icon: `mipmap-anydpi-v26/ic_launcher.xml` gồm lớp nền (trắng, dải xanh có hai lỗ ghim), tiền cảnh (đèn hoa sen mới `lotus_lamp`), đơn sắc (bóng một màu của nó, mỗi cánh một lớp mờ, cho icon theo chủ đề) | `AppIcon.appiconset`: 1024 × 1024 sáng, tối, tô màu | Android: mọi lớp 108 × 108 dp, hình chính 48–66 dp vì chỉ 66 × 66 dp ở giữa luôn hiện; Android 13 trở lên dùng lớp `monochrome` khi người dùng bật icon theo chủ đề ([Android, Adaptive icons](https://developer.android.com/develop/ui/views/launch/icon_design_adaptive)). iOS: bố cục 1024 × 1024 px, có các kiểu default, dark, clear, tinted ([Apple HIG, App icons](https://developer.apple.com/design/human-interface-guidelines/app-icons)) |
| Icon trên store | `play/ic_launcher_512.png`: 512 × 512, PNG 32-bit, sRGB, vuông đủ khung, không bo góc, không bóng | Dùng icon 1024 của app | Google Play tự bo góc 30% và đổ bóng ([Google Play icon design specifications](https://developer.android.com/distribute/google-play/resources/icon-design-specifications)) |
| Màn chờ | `drawable-{mdpi…xxxhdpi}/ic_splash.png` (bản v2): khung 288 dp, hình nằm trong vòng tròn 192 dp, nền `#F3E8D2` | `LaunchMark.imageset` (PNG), nền `LaunchBackground` `#F3E8D2` trên màn LaunchScreen | Icon màn chờ Android 12 không có nền icon: 288 × 288 dp, nằm trong vòng tròn 192 dp ([Android, Splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen)) |
| Icon thông báo | `drawable/ic_stat_hoadang.xml`: đèn hoa sen một màu, 24 dp | Hệ điều hành dùng icon app | Thông báo Android bắt buộc có icon nhỏ đặt bằng `setSmallIcon()` ([Android, Create a notification](https://developer.android.com/develop/ui/views/notifications/build-notification)) |

## Widget

- Icon trong widget: Android Glance đọc `drawable` của `androidApp` (không đọc `composeResources`), iOS Widget Extension là target riêng có asset catalog riêng; nên icon nào dùng trong widget được xuất thêm một bản cho mỗi bên (`android/res/drawable/ic_hd_*.xml`, `ios/WidgetAssets.xcassets/hd-*.imageset`).
- Ảnh xem trước trong bảng chọn widget (chỉ Android): Android 15 trở lên dùng bản xem trước sinh tự động, Android 12–14 dùng `previewLayout`, máy cũ hơn dùng `previewImage` ([Android, Widget previews](https://developer.android.com/develop/ui/views/appwidgets/previews)). App hỗ trợ Android 11 (minSdk 30, `tech-design.md` mục 2), nên có `widget_preview_{day,wide,countdown,month}.png` ở đủ 5 mật độ: mdpi = kích thước dp, hdpi ×1,5, xhdpi ×2, xxhdpi ×3, xxxhdpi ×4 (tỉ lệ 3:4:6:8:12:16 giữa ldpi…xxxhdpi theo [Android](https://developer.android.com/training/multiscreen/screendensities)).
- iOS không cần ảnh xem trước: bảng chọn widget hiện bản chạy thật của widget.

## Thêm icon mới

1. Vẽ vào `icons_hd.py` (lưới 256, nét 16, đầu nét tròn, chỉ `path`, `circle`, `ellipse`, `rect`; không gradient, không chữ).
2. Chạy `python3 icons_hd.py`, xem thử trên canvas (style guide có mục "Icon riêng · Hoa Đăng").
3. Chạy `export_assets.py` rồi `check_assets.py`. Icon dùng trong widget thì thêm tên vào `WIDGET_ICONS` để có bản cho Glance và Widget Extension.
4. Thêm một dòng vào bảng icon ở trên.
