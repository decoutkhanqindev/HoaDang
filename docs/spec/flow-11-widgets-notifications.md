# Luồng 11. Widget và thông báo (F03, F05)

| Mục | Nội dung |
|---|---|
| Màn | 11.1–11.4 ([user-flow](../design/user-flow.md) mục 11) |
| Module | `feature:settings` (11.1); widget Android ở `androidApp` (Glance), widget iOS ở `iosApp` (WidgetKit, SwiftUI); thông báo: `ReminderManager`, `BellManager` (`core:platform`) và receiver ở `androidApp` |
| Destination | `WidgetSettingsDestination` (11.1); 11.2–11.4 là widget và thông báo của hệ điều hành, mở app qua `LaunchTarget` (shared-architecture mục 2.3) |
| Logic, State / Intent / Effect, test | [`features/F03-widget.md`](../features/F03-widget.md), [`features/F05-thong-bao-nhac.md`](../features/F05-thong-bao-nhac.md) |
| Dùng chung | `AppTopBar`, `AppChip`, `AppSegmentedTabs`, `AppSliderRow`, `AppSwitchRow`, `AppTextButton`, `AppSheet`; mới ở `core:designsystem` vì dùng ở 1.6 và 11.1: `AppWidgetHowTo` (khung hướng dẫn thêm widget theo nền tảng) |
| Dữ liệu | `BuildWidgetSnapshotUseCase`, `PlanRemindersUseCase`, `PlanBellsUseCase`; `DataStoreManager` (`WidgetPrefs`, `NotificationPrefs`), `WidgetManager`, `ReminderManager`, `BellManager` |
| Dữ liệu mẫu | Thứ Ba 08/12/2026: 30 tháng 10 âm, ngày Bính Thìn, năm Bính Ngọ; giờ hoàng đạo Dần, Thìn, Tỵ, Thân, Dậu, Hợi; giỗ Bà nội còn 8 ngày; mai là mùng 1 tháng 11 |

## Màn 11.1 Widget (`WidgetSettingsScreen`)

<!-- auto:image 11.1 -->
![11.1 Cài đặt widget](../design/screens/11.01_WidgetSettings.png)
<!-- /auto -->

<!-- auto:nav 11.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1060 dp, cuộn dọc.
- Vào từ: 10.1 Cài đặt.
- Đi tới:
  - external "Widget trên màn hình chính Android" → 11.2 Widget Android
  - external "Widget trên iPhone" → 11.3 Widget iPhone
  - tap "Quay lại" → 10.1 Cài đặt
  - tap "Cách thêm widget" → 1.6 Gợi ý widget
<!-- /auto -->

**Mục đích.** Chỉnh từng loại widget và xem trước ngay trong app (PRD F03).

<!-- auto:layout 11.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Widget" · `HeadlineSmall` · `Text/Primary`
- "CHỌN WIDGET ĐỂ CHỈNH" · `LabelMediumBold` · `Gold/Text`
- **Chip/Off** `16,118 · 160×40` · bo 14
  - "Ngày nhỏ" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `184,118 · 160×40` · đang chọn, bo 14
  - "Ngày ngang" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `16,166 · 160×40` · bo 14
  - "Tháng" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `184,166 · 160×40` · bo 14
  - "Đếm ngược" · `BodyMediumMedium` · `Text/Body`
- **Widget/Wide** `30,244 · 300×150` · nhãn "Widget ngày ngang", bo 24
  - "THỨ BA" · `Number14` · `Primary/Main`
  - "8" · `Number80` · `Primary/Deep`
  - "tháng 12, 2026" · `LabelLargeSemiBold` · `Text/Muted`
  - "30 tháng 10" · `HeadlineSmall` · `Accent/Red deep`
  - "năm Bính Ngọ · ngày Bính Thìn" · `LabelLargeMedium` · `Text/Muted`
  - "GIỜ HOÀNG ĐẠO" · `LabelSmallSemiBold` · `Text/Muted`
    - icon `hd-hours` 13 dp
  - "Dần" · `LabelMediumBold` · `Primary/Deep`
  - "Thìn" · `LabelMediumBold` · `Primary/Deep`
  - "Tỵ" · `LabelMediumBold` · `Primary/Deep`
  - "Thân" · `LabelMediumBold` · `Primary/Deep`
  - "Dậu" · `LabelMediumBold` · `Primary/Deep`
  - "Hợi" · `LabelMediumBold` · `Primary/Deep`
- "NỀN" · `LabelMediumBold` · `Gold/Text`
- **Chip/Off** `16,462 · 104×38` · bo 14
  - "Trong suốt" · `BodySmallMedium` · `Text/Body`
- **Chip/On** `128,462 · 89×38` · đang chọn, bo 14
  - "Kính mờ" · `BodySmallBold` · `Primary/Deep`
- **Chip/Off** `225,462 · 71×38` · bo 14
  - "Trắng" · `BodySmallMedium` · `Text/Body`
- **Chip/Off** `16,508 · 53×38` · bo 14
  - "Tối" · `BodySmallMedium` · `Text/Body`
- "Độ mờ" · `BodySmall` · `Text/Muted`
- **Slider** `78,558 · 220×26` · nhãn "Độ mờ nền"
- "60%" · `BodySmallBold` · `Primary/Deep`
- "MÀU CHỮ" · `LabelMediumBold` · `Gold/Text`
- **GlassTabs** `16,628 · 328×50` · bo 20
  - "Sáng" · `BodyLargeMedium` · `Text/Muted`
  - "Tối" · `BodyLargeMedium` · `Text/Muted`
  - "Theo máy" · `BodyLargeBold` · `Primary/Deep`
- "CỠ CHỮ" · `LabelMediumBold` · `Gold/Text`
- **GlassTabs** `16,722 · 328×50` · bo 20
  - "Vừa" · `BodyLargeMedium` · `Text/Muted`
  - "Lớn" · `BodyLargeBold` · `Primary/Deep`
  - "Rất lớn" · `BodyLargeMedium` · `Text/Muted`
- "DÒNG THỨ HAI" · `LabelMediumBold` · `Gold/Text`
- **GlassTabs** `16,816 · 328×50` · bo 20
  - "Giờ hoàng đạo" · `BodyLargeBold` · `Primary/Deep`
  - "Câu mỗi ngày" · `BodyLargeMedium` · `Text/Muted`
- **Group** `16,880 · 328×66` · bo 20
  - **Row** `33,883 · 294×60`
    - **Medal** `33,897 · 32×32` · bo 50%
      - icon `calendar-check` 17 dp
    - "Hiện dòng sự kiện" · `BodyLargeSemiBold` · `Text/Primary`
    - "Giỗ, dịp lễ, mùng 1 sắp tới" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,897 · 52×32` · nhãn "Hiện dòng sự kiện", bật, bo 16
- **Button/Text** `104,956 · 151×48` · → 1.6 Gợi ý widget
  - icon `info` 18 dp
  - "Cách thêm widget" · `BodyMediumBold` · `Primary/Main`
<!-- /auto -->

**Ghi chú bố cục và hành vi**

- Màn đẩy (từ 10.1), cuộn (khung 1060); thanh trên ‹ + "Widget".
- "CHỌN WIDGET ĐỂ CHỈNH": 4 chip (2 × 2) "Ngày nhỏ", "Ngày ngang", "Tháng", "Đếm ngược"; mở sẵn widget đang có trên màn hình chính (nhiều thì loại đầu theo thứ tự đó; chưa có thì "Ngày ngang").
- Xem trước: widget đang chọn vẽ bằng mặt widget dùng chung (`AppWidgetDaySmall` / `AppWidgetDayWide` / `AppWidgetMonth` / `AppWidgetCountdown`, quyết định 14) trên hình nền mẫu bo 24, cỡ gần widget thật (ngày ngang 300 × 150, tháng 300 × 300, ngày nhỏ và đếm ngược 156 × 156), dữ liệu hôm nay, áp ngay mọi chỉnh bên dưới.
- "NỀN" (chỉ Android): chip "Trong suốt / Kính mờ / Trắng / Tối"; `AppSliderRow` "Độ mờ" (0–100%, hiện "60%"). iOS không có mục này (quyết định 1).
- "MÀU CHỮ" (chỉ Android): "Sáng / Tối / Theo máy" ("Theo máy" chọn chữ hợp với nền, quyết định 15). "CỠ CHỮ": "Vừa / Lớn / Rất lớn".
- iOS: xem trước vẽ như widget iPhone (bản v2: nền giấy `#FCF8EE`, bảng màu giấy, quyết định 18).
- Sheet "Cách thêm widget": 3 bước của hệ điều hành đang chạy, không có khung chọn "Android / iPhone" (flow-01 quyết định 8).
- "DÒNG THỨ HAI" (chỉ widget ngày ngang): "Giờ hoàng đạo / Câu mỗi ngày".
- "MỐC ĐẾM NGƯỢC" (chỉ widget đếm ngược; bản vẽ chưa có, quyết định 2): danh sách chọn một: "Việc gần nhất (tự chọn)", từng ngày giỗ, từng dịp lễ đang nhắc, "Mùng 1 hoặc rằm kế tiếp".
- `AppSwitchRow` "Hiện dòng sự kiện" · "Giỗ, dịp lễ, mùng 1 sắp tới" (không có ở widget đếm ngược).
- Nút chữ "Cách thêm widget" → `AppSheet` chứa `AppWidgetHowTo` (cùng nội dung 1.6).
- Mọi thay đổi ghi `WidgetPrefs.styles[loại]` ngay, rồi `BuildWidgetSnapshotUseCase` + `WidgetManager.refresh()` để widget trên màn hình chính đổi theo.

<!-- auto:actions 11.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 10.1 Cài đặt |
| Ngày nhỏ | Chip/Off | 160×40 (mở rộng vùng chạm lên 48) | trong màn |
| Ngày ngang | Chip/On | 160×40 (mở rộng vùng chạm lên 48) | trong màn |
| Tháng | Chip/Off | 160×40 (mở rộng vùng chạm lên 48) | trong màn |
| Đếm ngược | Chip/Off | 160×40 (mở rộng vùng chạm lên 48) | trong màn |
| Trong suốt | Chip/Off | 104×38 (mở rộng vùng chạm lên 48) | trong màn |
| Kính mờ | Chip/On | 89×38 (mở rộng vùng chạm lên 48) | trong màn |
| Trắng | Chip/Off | 71×38 (mở rộng vùng chạm lên 48) | trong màn |
| Tối | Chip/Off | 53×38 (mở rộng vùng chạm lên 48) | trong màn |
| Độ mờ nền | Slider | 220×26 (mở rộng vùng chạm lên 48) | trong màn |
| Hiện dòng sự kiện | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
| Cách thêm widget | Button/Text | 151×48 | → 1.6 Gợi ý widget |
<!-- /auto -->

<!-- auto:strings 11.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `widget_settings_widget` | Widget |
| `widget_settings_chon_widget_de_chinh` | CHỌN WIDGET ĐỂ CHỈNH |
| `widget_settings_ngay_nho` | Ngày nhỏ |
| `widget_settings_ngay_ngang` | Ngày ngang |
| `widget_settings_thang` | Tháng |
| `widget_settings_dem_nguoc` | Đếm ngược |
| `widget_settings_thu_ba` | THỨ BA |
| `widget_settings_thang_n_n` | tháng {n}, {n} (có dữ liệu) |
| `widget_settings_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `widget_settings_nam_binh_ngo_ngay_binh_thin` | năm Bính Ngọ · ngày Bính Thìn |
| `widget_settings_gio_hoang_dao` | GIỜ HOÀNG ĐẠO |
| `widget_settings_dan` | Dần |
| `widget_settings_thin` | Thìn |
| `widget_settings_ty` | Tỵ |
| `widget_settings_than` | Thân |
| `widget_settings_dau` | Dậu |
| `widget_settings_hoi` | Hợi |
| `widget_settings_nen` | NỀN |
| `widget_settings_trong_suot` | Trong suốt |
| `widget_settings_kinh_mo` | Kính mờ |
| `widget_settings_trang` | Trắng |
| `widget_settings_toi` | Tối |
| `widget_settings_do_mo` | Độ mờ |
| `widget_settings_mau_chu` | MÀU CHỮ |
| `widget_settings_sang` | Sáng |
| `widget_settings_theo_may` | Theo máy |
| `widget_settings_co_chu` | CỠ CHỮ |
| `widget_settings_vua` | Vừa |
| `widget_settings_lon` | Lớn |
| `widget_settings_rat_lon` | Rất lớn |
| `widget_settings_dong_thu_hai` | DÒNG THỨ HAI |
| `widget_settings_gio_hoang_dao` | Giờ hoàng đạo |
| `widget_settings_cau_moi_ngay` | Câu mỗi ngày |
| `widget_settings_hien_dong_su_kien` | Hiện dòng sự kiện |
| `widget_settings_gio_dip_le_mung_n_sap_toi` | Giỗ, dịp lễ, mùng {n} sắp tới (có dữ liệu) |
| `widget_settings_cach_them_widget` | Cách thêm widget |
<!-- /auto -->

<!-- auto:a11y 11.1 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Ngày nhỏ (nút); Ngày ngang (nút); Tháng (nút); Đếm ngược (nút); Trong suốt (nút); Kính mờ (nút); Trắng (nút); Tối (nút); Độ mờ nền (thanh trượt); Hiện dòng sự kiện (công tắc); Cách thêm widget (nút).
- "Ngày nhỏ" 160×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Ngày ngang" 160×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tháng" 160×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Đếm ngược" 160×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Trong suốt" 104×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Kính mờ" 89×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Trắng" 71×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tối" 53×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Độ mờ nền" 220×26 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Hiện dòng sự kiện" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 11.2 Widget Android (mẫu)

<!-- auto:image 11.2 -->
![11.2 Widget Android](../design/screens/11.02_AndroidWidgets.png)
<!-- /auto -->

<!-- auto:nav 11.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 11.1 Cài đặt widget.
- Đi tới:
  - tap "Widget ngày ngang" → 2.1 Hôm nay
  - tap "Widget ngày" → 2.1 Hôm nay
  - tap "Widget đếm ngược" → 4.7 Trang ngày giỗ
  - tap "Widget tháng" → 3.1 Lịch tháng
<!-- /auto -->

Màn hình chính Android có 4 widget Glance (`androidApp`). Glance là thư viện riêng của Android, nên widget không dùng lại composable của app; màu, chữ theo token (README "Token màu", "Kiểu chữ") khai lại trong tài nguyên của widget.

| Widget | Ô | Nội dung (theo bản vẽ) | Chạm |
|---|---|---|---|
| Ngày nhỏ | 2 × 2 | "THỨ BA · 12 · 2026", ngày dương lớn, "30/10 âm", năm can chi | `LaunchTarget.Today` |
| Ngày ngang | 4 × 2 | Thứ, ngày âm "30 tháng 10", ngày dương lớn, "năm Bính Ngọ · ngày Bính Thìn", dòng thứ hai: "GIỜ HOÀNG ĐẠO" + 6 giờ (hoặc câu mỗi ngày), "tháng 12, 2026"; dòng sự kiện nếu bật | `LaunchTarget.Today` |
| Tháng | 4 × 4 | "THÁNG 12 · 2026", "10–11 âm · Bính Ngọ", lưới `weeks` × 7 có số âm, dấu rằm, mùng 1, giỗ như 3.1 | `LaunchTarget.Calendar` |
| Đếm ngược | 2 × 2 | Tên việc ("GIỖ BÀ NỘI"), số ngày lớn + "ngày nữa", "8/11 âm · Thứ Tư 16/12" | `LaunchTarget.Memorial(id)` hoặc `LaunchTarget.Festival(id)`; mốc mùng 1 / rằm: `LaunchTarget.Prayer` |

<!-- auto:layout 11.2 -->
- "6:30" · `LabelLargeSemiBold` · `#FFFFFF` (cố định)
- "NGÀY NGANG · 4×2" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Wide** `16,67 · 328×150` · nhãn "Widget ngày ngang", bo 24, → 2.1 Hôm nay
  - "THỨ BA" · `Number14` · `Primary/Main`
  - "8" · `Number80` · `Primary/Deep`
  - "tháng 12, 2026" · `LabelLargeSemiBold` · `Text/Muted`
  - "30 tháng 10" · `HeadlineSmall` · `Accent/Red deep`
  - "năm Bính Ngọ · ngày Bính Thìn" · `LabelLargeMedium` · `Text/Muted`
  - "GIỜ HOÀNG ĐẠO" · `LabelSmallSemiBold` · `Text/Muted`
    - icon `hd-hours` 13 dp
  - "Dần" · `LabelMediumBold` · `Primary/Deep`
  - "Thìn" · `LabelMediumBold` · `Primary/Deep`
  - "Tỵ" · `LabelMediumBold` · `Primary/Deep`
  - "Thân" · `LabelMediumBold` · `Primary/Deep`
  - "Dậu" · `LabelMediumBold` · `Primary/Deep`
  - "Hợi" · `LabelMediumBold` · `Primary/Deep`
- "NGÀY NHỎ · 2×2" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Day** `16,255 · 156×156` · nhãn "Widget ngày", bo 24, → 2.1 Hôm nay
  - "THỨ BA" · `Number14` · `Ink/On primary`
  - "12 · 2026" · `Number14` · `Ink/On primary`
  - "8" · `Number72` · `Primary/Deep`
  - "30/10 âm" · `BodySmallBold` · `Accent/Red deep`
  - "Bính Ngọ" · `LabelLargeMedium` · `Text/Muted`
- "ĐẾM NGƯỢC · 2×2" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Countdown** `188,255 · 156×156` · nhãn "Widget đếm ngược", bo 24, → 4.7 Trang ngày giỗ
  - "GIỖ BÀ NỘI" · `LabelMediumBold` · `Text/Muted`
    - icon `hd-portrait` 14 dp
  - "8" · `Number60` · `Accent/Red deep`
  - "ngày nữa" · `BodySmallBold` · `Accent/Red deep`
  - "8/11 âm · Thứ Tư 16/12" · `LabelLargeMedium` · `Text/Muted`
- "THÁNG · 4×4" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Month** `16,449 · 328×328` · nhãn "Widget tháng", bo 24, → 3.1 Lịch tháng
  - "THÁNG 12 · 2026" · `Number16` · `Primary/Deep`
  - "10–11 âm · Bính Ngọ" · `LabelMediumSemiBold` · `Text/Muted`
  - "T2" · `CaptionBold` · `Text/Muted`
  - "T3" · `CaptionBold` · `Text/Muted`
  - "T4" · `CaptionBold` · `Text/Muted`
  - "T5" · `CaptionBold` · `Text/Muted`
  - "T6" · `CaptionBold` · `Text/Muted`
  - "T7" · `CaptionBold` · `Text/Muted`
  - "CN" · `CaptionBold` · `Accent/Red`
  - "30" · `Number16` · `Text/Muted`
  - "22" · `CaptionMedium` · `Text/Muted`
  - "1" · `Number16` · `Text/Primary`
  - "23" · `CaptionMedium` · `Text/Muted`
  - "2" · `Number16` · `Text/Primary`
  - "24" · `CaptionMedium` · `Text/Muted`
  - "3" · `Number16` · `Text/Primary`
  - "25" · `CaptionMedium` · `Text/Muted`
  - "4" · `Number16` · `Text/Primary`
  - "26" · `CaptionMedium` · `Text/Muted`
  - "5" · `Number16` · `Text/Primary`
  - "27" · `CaptionMedium` · `Text/Muted`
  - "6" · `Number16` · `Accent/Red`
  - "28" · `CaptionMedium` · `Text/Muted`
  - "7" · `Number16` · `Text/Primary`
  - "29" · `CaptionMedium` · `Text/Muted`
  - "8" · `Number16` · `Primary/Deep`
  - "30" · `CaptionMedium` · `Primary/Deep`
  - "9" · `Number16` · `Text/Primary`
  - "1/11" · `CaptionBold` · `Primary/Main`
  - "10" · `Number16` · `Text/Primary`
  - "2" · `CaptionMedium` · `Text/Muted`
  - "11" · `Number16` · `Text/Primary`
  - "3" · `CaptionMedium` · `Text/Muted`
  - "12" · `Number16` · `Text/Primary`
  - "4" · `CaptionMedium` · `Text/Muted`
  - "13" · `Number16` · `Accent/Red`
  - "5" · `CaptionMedium` · `Text/Muted`
  - "14" · `Number16` · `Text/Primary`
  - "6" · `CaptionMedium` · `Text/Muted`
  - "15" · `Number16` · `Text/Primary`
  - "7" · `CaptionMedium` · `Text/Muted`
  - "16" · `Number16` · `Text/Primary`
  - "8" · `CaptionMedium` · `Text/Muted`
  - "17" · `Number16` · `Text/Primary`
  - "9" · `CaptionMedium` · `Text/Muted`
  - "18" · `Number16` · `Text/Primary`
  - "10" · `CaptionMedium` · `Text/Muted`
  - "19" · `Number16` · `Text/Primary`
  - "11" · `CaptionMedium` · `Text/Muted`
  - "20" · `Number16` · `Accent/Red`
  - "12" · `CaptionMedium` · `Text/Muted`
  - "21" · `Number16` · `Text/Primary`
  - "13" · `CaptionMedium` · `Text/Muted`
  - "22" · `Number16` · `Text/Primary`
  - "14" · `CaptionMedium` · `Text/Muted`
  - "23" · `Number16` · `Text/Primary`
  - "15" · `CaptionBold` · `Primary/Main`
  - "24" · `Number16` · `Text/Primary`
  - "16" · `CaptionMedium` · `Text/Muted`
  - "25" · `Number16` · `Text/Primary`
  - "17" · `CaptionMedium` · `Text/Muted`
  - "26" · `Number16` · `Text/Primary`
  - "18" · `CaptionMedium` · `Text/Muted`
  - "27" · `Number16` · `Accent/Red`
  - "19" · `CaptionMedium` · `Text/Muted`
  - "28" · `Number16` · `Text/Primary`
  - "20" · `CaptionMedium` · `Text/Muted`
  - "29" · `Number16` · `Text/Primary`
  - "21" · `CaptionMedium` · `Text/Muted`
  - "30" · `Number16` · `Text/Primary`
  - "22" · `CaptionMedium` · `Text/Muted`
  - "31" · `Number16` · `Text/Primary`
  - "23" · `CaptionMedium` · `Text/Muted`
  - "1" · `Number16` · `Text/Muted`
  - "24" · `CaptionMedium` · `Text/Muted`
  - "2" · `Number16` · `Text/Muted`
  - "25" · `CaptionMedium` · `Text/Muted`
  - "3" · `Number16` · `Text/Muted`
  - "26" · `CaptionMedium` · `Text/Muted`
<!-- /auto -->

## Màn 11.3 Widget iOS (mẫu)

<!-- auto:image 11.3 -->
![11.3 Widget iPhone](../design/screens/11.03_IosWidgets.png)
<!-- /auto -->

<!-- auto:nav 11.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1160 dp, cuộn dọc.
- Vào từ: 11.1 Cài đặt widget.
- Đi tới:
  - tap "Widget ngày ngang" → 2.1 Hôm nay
  - tap "Widget ngày" → 2.1 Hôm nay
  - tap "Widget đếm ngược" → 4.7 Trang ngày giỗ
  - tap "Widget tháng" → 3.1 Lịch tháng
<!-- /auto -->

WidgetKit bằng SwiftUI (`iosApp`, Widget Extension), đọc ảnh chụp dữ liệu JSON từ App Group (tech-design mục 11). Cùng 4 widget như Android: medium (ngày ngang), small (ngày nhỏ, đếm ngược), large (tháng); thêm widget màn hình khoá: dòng trên giờ "30/10 âm · Bính Ngọ" và ô chữ nhật "30 tháng 10 âm" + "Mai là mùng 1" (accessory). Chạm widget mở app qua `widgetURL` mang `LaunchTarget` (cùng bảng điểm vào). Timeline dựng sẵn một mục cho mỗi nửa đêm của các ngày có trong ảnh chụp.

<!-- auto:layout 11.3 -->
- "9:41" · `LabelLargeSemiBold` · `#FFFFFF` (cố định)
- "MEDIUM" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Wide** `16,67 · 328×150` · nhãn "Widget ngày ngang", bo 22, → 2.1 Hôm nay
  - "THỨ BA" · `Number14` · `Primary/Main`
  - "8" · `Number80` · `Primary/Deep`
  - "tháng 12, 2026" · `LabelLargeSemiBold` · `Text/Muted`
  - "30 tháng 10" · `HeadlineSmall` · `Accent/Red deep`
  - "năm Bính Ngọ · ngày Bính Thìn" · `LabelLargeMedium` · `Text/Muted`
  - "GIỜ HOÀNG ĐẠO" · `LabelSmallSemiBold` · `Text/Muted`
    - icon `hd-hours` 13 dp
  - "Dần" · `LabelMediumBold` · `Primary/Deep`
  - "Thìn" · `LabelMediumBold` · `Primary/Deep`
  - "Tỵ" · `LabelMediumBold` · `Primary/Deep`
  - "Thân" · `LabelMediumBold` · `Primary/Deep`
  - "Dậu" · `LabelMediumBold` · `Primary/Deep`
  - "Hợi" · `LabelMediumBold` · `Primary/Deep`
- "SMALL" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Day** `16,255 · 156×156` · nhãn "Widget ngày", bo 22, → 2.1 Hôm nay
  - "THỨ BA" · `Number14` · `Ink/On primary`
  - "12 · 2026" · `Number14` · `Ink/On primary`
  - "8" · `Number72` · `Primary/Deep`
  - "30/10 âm" · `BodySmallBold` · `Accent/Red deep`
  - "Bính Ngọ" · `LabelLargeMedium` · `Text/Muted`
- "SMALL" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Countdown** `188,255 · 156×156` · nhãn "Widget đếm ngược", bo 22, → 4.7 Trang ngày giỗ
  - "GIỖ BÀ NỘI" · `LabelMediumBold` · `Text/Muted`
    - icon `hd-portrait` 14 dp
  - "8" · `Number60` · `Accent/Red deep`
  - "ngày nữa" · `BodySmallBold` · `Accent/Red deep`
  - "8/11 âm · Thứ Tư 16/12" · `LabelLargeMedium` · `Text/Muted`
- "LARGE" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- **Widget/Month** `16,449 · 328×328` · nhãn "Widget tháng", bo 22, → 3.1 Lịch tháng
  - "THÁNG 12 · 2026" · `Number16` · `Primary/Deep`
  - "10–11 âm · Bính Ngọ" · `LabelMediumSemiBold` · `Text/Muted`
  - "T2" · `CaptionBold` · `Text/Muted`
  - "T3" · `CaptionBold` · `Text/Muted`
  - "T4" · `CaptionBold` · `Text/Muted`
  - "T5" · `CaptionBold` · `Text/Muted`
  - "T6" · `CaptionBold` · `Text/Muted`
  - "T7" · `CaptionBold` · `Text/Muted`
  - "CN" · `CaptionBold` · `Accent/Red`
  - "30" · `Number16` · `Text/Muted`
  - "22" · `CaptionMedium` · `Text/Muted`
  - "1" · `Number16` · `Text/Primary`
  - "23" · `CaptionMedium` · `Text/Muted`
  - "2" · `Number16` · `Text/Primary`
  - "24" · `CaptionMedium` · `Text/Muted`
  - "3" · `Number16` · `Text/Primary`
  - "25" · `CaptionMedium` · `Text/Muted`
  - "4" · `Number16` · `Text/Primary`
  - "26" · `CaptionMedium` · `Text/Muted`
  - "5" · `Number16` · `Text/Primary`
  - "27" · `CaptionMedium` · `Text/Muted`
  - "6" · `Number16` · `Accent/Red`
  - "28" · `CaptionMedium` · `Text/Muted`
  - "7" · `Number16` · `Text/Primary`
  - "29" · `CaptionMedium` · `Text/Muted`
  - "8" · `Number16` · `Primary/Deep`
  - "30" · `CaptionMedium` · `Primary/Deep`
  - "9" · `Number16` · `Text/Primary`
  - "1/11" · `CaptionBold` · `Primary/Main`
  - "10" · `Number16` · `Text/Primary`
  - "2" · `CaptionMedium` · `Text/Muted`
  - "11" · `Number16` · `Text/Primary`
  - "3" · `CaptionMedium` · `Text/Muted`
  - "12" · `Number16` · `Text/Primary`
  - "4" · `CaptionMedium` · `Text/Muted`
  - "13" · `Number16` · `Accent/Red`
  - "5" · `CaptionMedium` · `Text/Muted`
  - "14" · `Number16` · `Text/Primary`
  - "6" · `CaptionMedium` · `Text/Muted`
  - "15" · `Number16` · `Text/Primary`
  - "7" · `CaptionMedium` · `Text/Muted`
  - "16" · `Number16` · `Text/Primary`
  - "8" · `CaptionMedium` · `Text/Muted`
  - "17" · `Number16` · `Text/Primary`
  - "9" · `CaptionMedium` · `Text/Muted`
  - "18" · `Number16` · `Text/Primary`
  - "10" · `CaptionMedium` · `Text/Muted`
  - "19" · `Number16` · `Text/Primary`
  - "11" · `CaptionMedium` · `Text/Muted`
  - "20" · `Number16` · `Accent/Red`
  - "12" · `CaptionMedium` · `Text/Muted`
  - "21" · `Number16` · `Text/Primary`
  - "13" · `CaptionMedium` · `Text/Muted`
  - "22" · `Number16` · `Text/Primary`
  - "14" · `CaptionMedium` · `Text/Muted`
  - "23" · `Number16` · `Text/Primary`
  - "15" · `CaptionBold` · `Primary/Main`
  - "24" · `Number16` · `Text/Primary`
  - "16" · `CaptionMedium` · `Text/Muted`
  - "25" · `Number16` · `Text/Primary`
  - "17" · `CaptionMedium` · `Text/Muted`
  - "26" · `Number16` · `Text/Primary`
  - "18" · `CaptionMedium` · `Text/Muted`
  - "27" · `Number16` · `Accent/Red`
  - "19" · `CaptionMedium` · `Text/Muted`
  - "28" · `Number16` · `Text/Primary`
  - "20" · `CaptionMedium` · `Text/Muted`
  - "29" · `Number16` · `Text/Primary`
  - "21" · `CaptionMedium` · `Text/Muted`
  - "30" · `Number16` · `Text/Primary`
  - "22" · `CaptionMedium` · `Text/Muted`
  - "31" · `Number16` · `Text/Primary`
  - "23" · `CaptionMedium` · `Text/Muted`
  - "1" · `Number16` · `Text/Muted`
  - "24" · `CaptionMedium` · `Text/Muted`
  - "2" · `Number16` · `Text/Muted`
  - "25" · `CaptionMedium` · `Text/Muted`
  - "3" · `Number16` · `Text/Muted`
  - "26" · `CaptionMedium` · `Text/Muted`
- "MÀN HÌNH KHOÁ · DÒNG TRÊN GIỜ VÀ Ô CHỮ NHẬT" · `LabelMediumBold` · `#FFFFFF` (cố định) @0.95
- "30/10 âm · Bính Ngọ" · `System` · `#FFFFFF` (cố định)
- "9:41" · `System` · `#FFFFFF` (cố định)
- "30 tháng 10 âm" · `System` · `#FFFFFF` (cố định)
  - icon `hd-moon-new` 15 dp
- "Mai là mùng 1" · `System` · `#FFFFFF` (cố định)
<!-- /auto -->

## Màn 11.4 Thông báo mẫu

<!-- auto:image 11.4 -->
![11.4 Thông báo mẫu](../design/screens/11.04_Notifications.png)
<!-- /auto -->

<!-- auto:nav 11.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 10.3 Cài đặt thông báo.
- Đi tới:
  - tap "Hoa Đăng · Thứ Ba 18:00 Mai là mùng 1 tháng 11, thứ Tư Chạm " → 5.8 Văn khấn mùng 1
  - tap "Tụng kinh" → 8.1 Tủ kinh
  - tap "Hoa Đăng · Thứ Tư 9:00 Còn 7 ngày tới giỗ bà nội 8/11 âm, Th" → 4.7 Trang ngày giỗ
  - tap "Hoa Đăng · 23/1 18:00 Còn 7 ngày tới Tết ông Công ông Táo 23" → 5.2 Trang dịp lễ
<!-- /auto -->

Ba thông báo mẫu của ba ngày khác nhau (chữ do `ReminderPlanner` ghép, flow-11 bảng dưới):

| Loại | Lúc | Tiêu đề | Nội dung | Nút | Chạm |
|---|---|---|---|---|---|
| Mùng 1 / rằm | 18:00 hôm trước (thêm 6:00 trong ngày nếu bật) | "Mai là mùng 1 tháng 11, thứ Tư" (6:00: "Hôm nay là mùng 1 tháng 11") | "Chạm để mở văn khấn mùng 1." | "Tụng kinh" (nơi hệ điều hành cho phép; PRD F05) → `LaunchTarget.Sutras` | `LaunchTarget.Prayer(văn khấn mùng 1 / rằm, ngày đó)` |
| Giỗ | Trước N ngày lúc giờ nhắc; 18:00 hôm trước nếu bật | "Còn 7 ngày tới giỗ bà nội" / "Mai là giỗ bà nội" | "8/11 âm, Thứ Tư 16/12. Chạm để xem sắm lễ." | Không | `LaunchTarget.Memorial(id)` |
| Dịp lễ | Trước 7 và 1 ngày, lúc 9:00 (PRD mục 8.1; bản vẽ ghi 18:00 chỉ là mẫu, flow-10 quyết định 2) | "Còn 7 ngày tới Tết ông Công ông Táo" / "Mai là Tết ông Công ông Táo" | "23 tháng Chạp, Thứ Bảy 30/1/2027." | Không | `LaunchTarget.Festival(id)` |
| Chuông chánh niệm | Theo lịch chuông | Xem 9.11 | | "Tắt hôm nay" | `LaunchTarget.MindfulnessBell` |

- Không quá 2 lời nhắc mùng 1 / rằm / dịp lễ trong một ngày, không tính chuông chánh niệm (PRD F05); trùng thì gộp, giữ cái ưu tiên cao (PRD mục 8.2: giỗ → dịp lễ → mùng 1 / rằm).
- Kênh thông báo Android: nhắc (mùng 1 / rằm, dịp lễ, giỗ) và chuông (mỗi tiếng chuông một kênh, flow-09 mục 9.11). Tên kênh tiếng Việt, người dùng tắt từng kênh được trong cài đặt máy.
- Tên người trong thông báo chỉ nằm trên máy (thông báo cục bộ, không qua máy chủ).

<!-- auto:layout 11.4 -->
- "6:30" · `LabelLargeSemiBold` · `#FFFFFF` (cố định)
- "18:00" · `System` · `#FFFFFF` (cố định)
- "Thứ Ba, 8 tháng 12" · `System` · `#FFFFFF` (cố định) @0.9
- **Link** "Hoa Đăng · Thứ Ba 18:00 Mai là mùng 1 tháng 11, thứ Tư Chạm để …" `32,224 · 296×70` · → 5.8 Văn khấn mùng 1
  - **AppMark** `32,224 · 20×20` · bo 5
  - "Hoa Đăng · Thứ Ba 18:00" · `System` · `#4A505C` (cố định)
  - "Mai là mùng 1 tháng 11, thứ Tư" · `System` · `#171A20` (cố định)
  - "Chạm để mở văn khấn mùng 1." · `System` · `#3D424C` (cố định)
- "Tụng kinh" · `System` · `Primary/Main` · → 8.1 Tủ kinh
- **Link** "Hoa Đăng · Thứ Tư 9:00 Còn 7 ngày tới giỗ bà nội 8/11 âm, Thứ T…" `32,360 · 296×70` · → 4.7 Trang ngày giỗ
  - **AppMark** `32,360 · 20×20` · bo 5
  - "Hoa Đăng · Thứ Tư 9:00" · `System` · `#4A505C` (cố định)
  - "Còn 7 ngày tới giỗ bà nội" · `System` · `#171A20` (cố định)
  - "8/11 âm, Thứ Tư 16/12. Chạm để xem sắm lễ." · `System` · `#3D424C` (cố định)
- **Link** "Hoa Đăng · 23/1 18:00 Còn 7 ngày tới Tết ông Công ông Táo 23 th…" `32,468 · 296×70` · → 5.2 Trang dịp lễ
  - **AppMark** `32,468 · 20×20` · bo 5
  - "Hoa Đăng · 23/1 18:00" · `System` · `#4A505C` (cố định)
  - "Còn 7 ngày tới Tết ông Công ông Táo" · `System` · `#171A20` (cố định)
  - "23 tháng Chạp, Thứ Bảy 30/1/2027." · `System` · `#3D424C` (cố định)
- "Ba thông báo mẫu, gửi vào ba ngày khác nhau" · `LabelLarge` · `#FFFFFF` (cố định) @0.92
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Nền, màu chữ của widget trên iOS | Chỉ Android có "NỀN" và "MÀU CHỮ"; widget iPhone nền theo hệ thống (`containerBackground`), chữ theo chế độ sáng / tối của máy (chữ "Sáng" trên nền trắng sẽ không đọc được). Bỏ câu "Tuỳ chọn nền chỉ có trên Android…" ở cả hai máy. Chỉ hiện tuỳ chọn, chữ của hệ điều hành đang chạy (Khang chốt 09/12/2026: chọn hệ điều hành kia không có ích gì) | Trước 09/12/2026: iOS hiện câu giải thích, Android cũng hiện câu đó dưới mục Nền |
| 2 | "Widget đếm ngược chọn mốc" (user-flow 11.1) chưa vẽ | Mục "MỐC ĐẾM NGƯỢC" khi chọn chip "Đếm ngược"; mặc định "Việc gần nhất" | Theo user-flow |
| 3 | Bản vẽ 11.4 ghi thông báo dịp lễ lúc 18:00 | Theo PRD: 9:00 | PRD mục 8.1 |
| 4 | "Cách thêm widget" ở 11.1 dẫn tới 1.6 (bước của lần đầu mở app) | Mở sheet có cùng khung hướng dẫn (`AppWidgetHowTo`), không mở lại onboarding | Không đưa người dùng vào luồng lần đầu |
| 5 | Widget Glance (`androidApp`) không thấy model của `core:domain` | Ảnh chụp đổi sang model hiển thị `WidgetRender` (`core:platform`, chuỗi và số đã định dạng); `shared/androidMain` thêm đích chạm (`WidgetView`); xem trước ở 11.1 vẽ bằng Compose từ cùng `WidgetRender` | Một nguồn dữ liệu cho widget thật và bản xem trước; giữ bảng phụ thuộc module (M8) |
| 6 | Đổi cài đặt ở 11.1 mà widget không vẽ lại khi phiên Glance còn sống | Nội dung widget theo dõi `StateFlow` ảnh chụp của `AndroidWidgetManager`, ngoài lần gửi `ACTION_APPWIDGET_UPDATE` | Phiên Glance còn sống (khoảng 45 giây) thì `update` không chạy lại `provideGlance` (M8, thấy trên AVD) |
| 7 | Cập nhật lúc 0:00 | Báo thức không chính xác `setAndAllowWhileIdle` lúc 0:01, hệ thống có thể dời tới khoảng 1 giờ; đặt lại mỗi lần làm mới, huỷ khi không còn widget | Rule platform: chỉ chuông dùng báo thức chính xác (M8) |
| 8 | Giá trị nền đã lưu từ trước (`solid`) | Nền: `transparent` / `glass` / `white` / `dark`; giá trị lạ vẽ như `white` | Không làm hỏng dữ liệu cũ (M8) |
| 9 | `widget_added` / `widget_removed` theo từng widget hay theo loại | Theo loại: gửi khi đặt widget đầu tiên của loại đó, gỡ widget cuối cùng (`onEnabled` / `onDisabled`) | Đủ cho "chỉ số widget" PRD mục 13 (M8) |
| 10 | Phông chữ của widget | Widget Glance dùng phông hệ thống (Glance không nạp phông riêng như Archivo); cỡ chữ nhân theo "Vừa / Lớn / Rất lớn" | Giới hạn của RemoteViews (M8) |
| 11 | Ảnh xem trước trong bộ chọn widget | `android:previewImage` cho cả 4 widget: ảnh WebP ở `androidApp/src/main/res/drawable-nodpi/widget_preview_*.webp`, render từ preview `AppWidget*PickerPreview` (`core:designsystem`, `AppWidgetFace.kt`) qua `android preview render androidApp --fqn=…`, cắt theo kênh alpha, `cwebp -q 90 -alpha_q 100 -exact`. Kiểu mặc định khi mới thêm widget: nền kính độ đục 0,9, chữ tối, cỡ "Lớn" 1,15; ngày mẫu 8/12/2026. Đổi mặt widget thì render lại. Android 15+ có thêm bản xem trước sinh động (26/12/2026): `providePreview` vẽ cùng mặt widget với dữ liệu hôm nay và kiểu mặc định, đẩy lúc rời app khi dữ liệu widget đã đổi (`publishWidgetPreviews`); chưa có mốc đếm ngược thì gỡ bản sinh động, hiện lại ảnh. Hệ thống giới hạn khoảng 2 lần mỗi giờ, bị chặn thì giữ bản trước | Nợ M8, làm 22/12/2026; tài liệu Android khuyên `previewImage` cho máy dưới 15 và làm dự phòng |
| 12 | Widget iOS bản đầu (M-iOS) | 4 widget WidgetKit (`HoaDangWidget`) đọc `widgets.json` trong App Group `group.com.decoutkhanqindev.hoadang`; Kotlin (`IosWidgetManager`) dựng sẵn hiển thị cho từng ngày từ hôm nay tới hết tháng sau (cùng `WidgetRender` với Android), widget chỉ chuyển mục mỗi nửa đêm, không chạy Kotlin trong extension. Nền theo hệ thống (quyết định 1); màu chữ, cỡ chữ, dòng sự kiện, dòng thứ hai theo 11.1. Chạm mở app qua `hoadang://widget?type=…&target=<LaunchTarget>`. Bố cục theo bản vẽ 11.3 và 2 widget màn hình khoá: quyết định 13 | Có widget chạy được trên iPhone trước, rồi bám bản vẽ 11.3 |
| 13 | Widget iOS theo bản vẽ 11.3 | Phông Archivo (chữ) và Archivo ExtraCondensed 800 (số) nhúng trong Widget Extension (`UIAppFonts`); icon `hd-*` là SVG trong `Assets.xcassets`; màu theo token sáng / tối của app. Lưới tháng: mùng 1 vòng rỗng, rằm chấm đặc, giỗ cánh đỏ (cờ `hasAnniversary` riêng, ngày lễ không có dấu như bản vẽ), Chủ nhật đỏ, hôm nay khung kính. Đếm ngược: icon theo loại mốc (`kind`: giỗ `hd-portrait`, dịp lễ `hd-festival`, mùng 1 / rằm `hd-moon-new` / `hd-moon-full`, sự kiện `hd-calendar`). Màn hình khoá: dòng trên giờ "{ngày/tháng} âm · {năm can chi}" (`accessoryInline`), ô chữ nhật "{ngày âm} âm" + dòng sự kiện của ngày (vd "Ngày mai · Mùng 1"; không có thì "ngày {can chi}") (`accessoryRectangular`); hai widget này dùng dữ liệu và đích chạm của widget Ngày nhỏ (2.1 Hôm nay), `widget_tap` gửi `type` = `lock_inline` / `lock_rect` | Câu "Mai là mùng 1" trong bản vẽ là mẫu; app dùng dòng sự kiện có sẵn của ảnh chụp, không thêm câu riêng |
| 14 | Xem trước ở 11.1 tự chế bố cục, khác widget 11.2 / 11.3 | Vẽ bằng mặt widget dùng chung của `core:designsystem` (shared-designsystem quyết định 22) theo bản vẽ 11.2 / 11.3, trên hình nền mẫu như bản vẽ; nền widget: Android theo chip "NỀN" + "Độ mờ", iOS trắng / tối theo máy; màu chữ: "Sáng / Tối" là bộ màu cố định, "Theo máy" theo theme. Dòng sự kiện của widget ngày ngang nằm cuối cột phải như widget thật | Xem trước giống widget người dùng sẽ thấy (M-iOS 09/12/2026) |
| 15 | "Theo máy" với nền Tối / Trong suốt / Trắng | "Theo máy" là chữ hợp với nền: nền Tối và Trong suốt chữ sáng (như bản vẽ 11.2, như nhãn app trên màn hình chính), nền Trắng chữ tối, Kính mờ theo chế độ sáng / tối của máy. Áp cho widget Glance và xem trước 11.1 | Trước đây "Theo máy" luôn theo chế độ của máy: nền Tối ở chế độ sáng ra chữ xanh đậm trên nền tối, không đọc được (thấy trên AVD 09/12/2026) |
| 16 | Widget Glance Android vẫn là bố cục đơn giản của M8, khác bản vẽ 11.2, khác widget iPhone (quyết định 13) và khác xem trước 11.1 (quyết định 14) | Vẽ lại theo bản vẽ 11.2, cùng bố cục với mặt widget Compose `AppWidget*`: Ngày nhỏ có dải xanh (drawable gradient), Ngày ngang có đường xé chấm (drawable) và icon giờ hoàng đạo, Đếm ngược có icon theo loại mốc, Tháng có vạch kẻ tuần, ô hôm nay kính chọn (drawable), mùng 1 vòng rỗng / rằm chấm đặc, giỗ cánh đỏ, Chủ nhật đỏ. Giới hạn của Glance: phông hệ thống (số dùng `sans-serif-condensed` đậm thay Archivo ExtraCondensed, quyết định 10), không bóng, không làm mờ, không giãn chữ. Cỡ chữ Ngày nhỏ / Đếm ngược tính theo kích thước thật của widget như bản vẽ; số to không nhân thêm "Lớn / Rất lớn" (đã đủ to theo khung), các dòng chữ khác vẫn nhân; cột trái Ngày ngang rộng 104 × cỡ chữ. Nền "Kính mờ" là cặp màu sáng / tối để launcher đổi theo chế độ của máy như màu chữ | Một bản vẽ cho widget thật, xem trước và iPhone (M-iOS 09/12/2026); trước đây nền kính tính một lần thành màu cố định nên ở chế độ tối thành kính sáng với chữ sáng |
| 17 | Góc widget trên Android 11 (kiểm 18/12/2026) | Từ Android 12 launcher tự bo góc và `GlanceModifier.cornerRadius(24.dp)` có tác dụng; dưới Android 12 thì không. Dưới API 31, nền widget là `widget_background` (hình chữ nhật bo 24dp) tô màu nền đã áp độ đục bằng `Icon.setTint` + `SRC_IN`; dải trên của widget "Ngày nhỏ" (`widget_strip`) có bản bo hai góc trên ở `drawable/`, bản `drawable-v31/` giữ góc vuông vì launcher đã cắt | Trước: widget góc vuông trên Android 11 |
| 18 | Revamp v2 (19/12/2026): app bỏ giao diện tối, bản vẽ 11.2 / 11.3 chỉ có nền giấy | Widget chỉ bản sáng. iOS: nền `containerBackground` giấy `#FCF8EE` cố định và một bảng màu (thay nền / chữ theo máy ở quyết định 1, 13, 14), phông Lora 500 / 600 / 700, số `Lora-Bold` (thay Archivo ở quyết định 13), ô hôm nay men ngọc viền vàng. Android: bỏ `values-night`; "Kính mờ" một màu giấy `#F9F3E4`, "Trắng" là giấy `#FCF8EE` (bỏ cặp sáng / tối ở quyết định 16); "Theo máy" trên Kính mờ ra chữ tối (quyết định 15); nền "Tối" giữ `#0E1522`, chữ trắng, phụ trắng @0,78; chữ và số Glance dùng họ phông serif của hệ thống (thay `sans-serif-condensed`, quyết định 10, 16). Xem trước 11.1 theo đúng như vậy | Một bộ màu cho app, widget và bản vẽ v2 (`docs/design/revamp-v2/README.md` Q16) |
| 19 | Nền widget bị hệ thống bỏ hoặc người dùng chọn nền tối (sửa R4, 19/12/2026) | iOS: khi `showsWidgetContainerBackground` là `false` (StandBy, màn khoá iPad) hoặc `widgetRenderingMode` khác `.fullColor` (màn hình chính tô một màu, kính trong) thì dùng bảng màu trong: chữ trắng, chữ phụ trắng 0,78, dải và ô hôm nay trắng mờ, viền trắng 0,6. Không khoá nền bằng `containerBackgroundRemovable(false)`, vì như vậy widget mất chỗ ở StandBy và màn khoá iPad. Android và xem trước 11.1: ô hôm nay luôn dùng bảng màu giấy, vì ô chọn men ngọc nhạt gần đục ở mọi nền | Chữ mực trên nền tối của StandBy và số trắng trên ô men ngọc nhạt đều không đọc được (`/code-review` 19/12/2026). Chưa biên dịch và chưa xem trên iPhone / simulator: sửa ở máy Windows |
| 20 | So widget Android với bản vẽ 11.2 (20/12/2026) | "Kính mờ" vẽ giấy với độ đục 0,75 + 0,25 × độ mờ (mức mặc định 60% ra 0,9 như bản vẽ); nền khác giữ đúng phần trăm. Công thức ở `WidgetRender.fillAlpha`, dùng chung cho widget và xem trước 11.1. Nền giấy có viền vàng (`widget_frame`). Cỡ chữ theo `textScale` × cỡ chữ hệ thống, chặn để vừa ô (`WidgetText`); đổi cỡ chữ hệ thống thì widget vẽ lại ngay nếu tiến trình app còn sống (`HoaDangApplication.onConfigurationChanged`, 26/12/2026), không thì ở lần mở app hoặc 0:00 kế tiếp | Chữ đọc được trên mọi hình nền; widget không cắt chữ ở 200% |
| 21 | Widget lẫn với widget của app khác (Khang yêu cầu, duyệt bản vẽ 22/12/2026) | Dấu sen in chìm sau nội dung, góc dưới phải, ở cả 4 widget màn hình chính trên Android, iPhone và mặt widget Compose (xem trước 11.1, 1.6, ảnh bộ chọn widget): bóng một màu của logo (lớp `monochrome` của icon), cỡ 0,78 × cạnh ngắn của widget, tràn mép phải 14% và mép dưới 10%; Ngày nhỏ tính cạnh ngắn trong vùng thân dưới dải xanh (0,8 chiều cao). Màu theo bảng màu chữ: giấy là xanh men ngọc `#2F5537` @0,08; chữ sáng (nền Tối, Trong suốt, bảng màu trong của iOS) là trắng @0,1. Tài nguyên cắt sẵn phần nhìn thấy (viewport 61,92 × 64,8 trong khung 72 của logo), đặt 0,67 × 0,7 cạnh ngắn ở góc dưới phải, vì Glance không đặt lệch âm: `widget_watermark.xml` / `widget_watermark_light.xml` (Android, màu và `android:alpha` nằm trong file), `ill_widget_watermark.xml` (Compose, tô bằng `ColorFilter.tint`), `WidgetWatermark` (iOS, SVG template). Không áp cho 2 widget màn hình khoá iOS | Khang chọn in chìm thay dấu nhỏ ở góc (bản vẽ `plans/widget-logo-ban-ve.png`) |
| 22 | Nền khung xem trước 11.1 xanh tím, không hợp app (Khang yêu cầu, duyệt phương án A ngày 22/12/2026) | Khung xem trước 11.1 dùng gradient "sơn mài" 165°: `#2E1E18` 0%, `#5A2E22` 38%, `#84422E` 70%, `#9A6630` 100% (chữ trắng của nền "Trong suốt" / "Tối" đạt ít nhất 4,86:1 ở góc sáng nhất). Chỉ khung này đổi; màn hình chính mẫu 11.2 / 11.3, màn khoá 1.5 / 11.3 và điện thoại mẫu 1.6 giữ hình nền xanh (`appWallpaper()`, hằng `WALL` của bản vẽ) vì là mô phỏng hình nền điện thoại | Bản vẽ `plans/widget-nen-xem-truoc-ban-ve.png`, 3 phương án ở `plans/widget-nen-xem-truoc-phuong-an.png` |
