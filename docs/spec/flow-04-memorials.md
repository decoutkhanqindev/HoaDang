# Luồng 4. Ngày giỗ và sự kiện (F04)

| Mục | Nội dung |
|---|---|
| Màn | 4.1–4.12 ([user-flow](../design/user-flow.md) mục 4) |
| Module | `feature:calendar` (cùng module với luồng 3); `AppMemorialCard`, `AppLunarDateSheet`, `AppReminderSheet` ở `core:designsystem` vì dùng ở ≥ 2 màn (shared-architecture quyết định 4) |
| Destination | `MemorialsDestination` (tab `MEMORIALS`), `DeceasedFormDestination(…)`, `MemorialDestination(deceasedId)`, `EventFormDestination(eventId, dateIso)`, `PortraitCropDestination(sourcePath, deceasedId)`; sheet 4.3, 4.5, 4.6, 4.9, 4.12 là state của màn chứa nó |
| Logic, State / Intent / Effect, test | [`features/F04-nhac-gio.md`](../features/F04-nhac-gio.md) |
| Dùng chung | `AppTopBar`, `AppSegmentedTabs`, `AppGlass`, `AppSectionLabel`, `AppDateStub`, `AppSeal`, `AppPortraitFrame`, `AppEmptyState`, `AppSheet`, `AppConfirmSheet`, `AppValueRow`, `AppTextField`, `AppTextArea`, `AppChip`, `AppSwitchRow`, `AppStepper`, `AppDateWheel`, `AppTimeWheel`, `AppCheckRow`, `AppBadge`, `AppPrimaryButton`, `AppDangerButton`, `AppTextButton`, `AppIconButton`, `AppToastHost` |
| Dữ liệu | `ObserveAnniversariesUseCase`, `ObservePersonalEventsUseCase`, `ObserveMemorialUseCase`, `GetDeceasedUseCase`, `SaveDeceasedUseCase`, `DeleteDeceasedUseCase`, `RestoreDeceasedUseCase`, `GetPersonalEventUseCase`, `SavePersonalEventUseCase`, `DeletePersonalEventUseCase`, `RestorePersonalEventUseCase`, `ConvertLunarToSolarUseCase`, `ConvertSolarToLunarUseCase`, `ObserveOfferingChecklistUseCase`, `ToggleOfferingItemUseCase`; `PortraitManager`, `PermissionManager` ([shared-data](shared-data.md), [shared-platform](shared-platform.md)) |
| Dữ liệu mẫu (preview, test) | Hôm nay 08/12/2026. Bà nội Nguyễn Thị Lan, mất 8/11 âm 1998 (26/12/1998), giỗ thường năm thứ 28, 16/12/2026, còn 8 ngày, có ảnh. Ông nội Nguyễn Văn Phúc, giỗ 12 tháng Giêng (17/2/2027), năm thứ 15, còn 71 ngày. Ông ngoại Trần Văn Hải, giỗ hết, 25/3 âm (1/5/2027), còn 144 ngày. Sự kiện: "Sinh nhật mẹ" 20 tháng Chạp âm, lặp (27/1/2027, còn 50 ngày); "Kỷ niệm ngày cưới" 18/3 dương, lặp (còn 100 ngày) |

## Màn 4.1 Ngày giỗ và sự kiện (`MemorialsScreen`)

<!-- auto:image 4.1 -->
![4.1 Ngày giỗ và sự kiện](../design/screens/04.01_Memorials.png)
<!-- /auto -->

<!-- auto:nav 4.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 4.3 Thêm mới, 4.4 Thêm ngày giỗ, 4.7 Trang ngày giỗ, 4.8 Thêm sự kiện, 4.9 Xoá ngày giỗ, 4.10 Thêm ngày giỗ · có ảnh.
- Đi tới:
  - auto "Chưa có ngày giỗ nào" → 4.2 Ngày giỗ · trống
  - tap "Thêm ngày giỗ hoặc sự kiện" → 4.3 Thêm mới
  - tap "Lịch tháng" → 3.1 Lịch tháng
  - tap "Ngày giỗ Bà nội" → 4.7 Trang ngày giỗ
  - tap "Ngày giỗ Ông nội" → 4.7 Trang ngày giỗ
  - tap "Ngày giỗ Ông ngoại" → 4.7 Trang ngày giỗ
  - tap "Sinh nhật mẹ (âm lịch)" → 4.8 Thêm sự kiện
  - tap "Kỷ niệm ngày cưới" → 4.8 Thêm sự kiện
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Xem mọi ngày giỗ và sự kiện riêng, gần nhất trước; mở trang ngày giỗ, thêm mới (F04).

**Bố cục (tự trích)**

<!-- auto:layout 4.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm ngày giỗ hoặc sự kiện", bo 24, → 4.3 Thêm mới
    - icon `plus` 24 dp
- **GlassTabs** `16,86 · 328×50` · bo 20
  - **Link** "Lịch tháng" `21,91 · 156×40` · → 3.1 Lịch tháng
    - "Lịch tháng" · `BodyLargeMedium` · `Text/Muted`
  - "Ngày giỗ & sự kiện" · `BodyLargeBold` · `Primary/Deep`
- "Người đã khuất" · `TitleLarge` · `Text/Primary`
- "gần nhất trước" · `LabelLarge` · `Text/Muted`
- **MemorialCard** `16,184 · 328×109` · nhãn "Ngày giỗ Bà nội", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Photo** `31,206 · 50×66`
  - "Bà nội" · `TitleLarge` · `Text/Primary`
  - "Nguyễn Thị Lan" · `BodySmall` · `Text/Muted`
  - "8/11 âm · Thứ Tư 16/12" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ thường · năm thứ 28" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,210 · 58×58` · bo 12
    - "8" · `Number26` · `Accent/Red deep`
    - "ngày nữa" · `LabelSmallBold` · `Accent/Red deep`
- **MemorialCard** `16,303 · 328×129` · nhãn "Ngày giỗ Ông nội", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Default** `31,335 · 50×66`
    - icon `hd-lantern` 38 dp
  - "Ông nội" · `TitleLarge` · `Text/Primary`
  - "Nguyễn Văn Phúc" · `BodySmall` · `Text/Muted`
  - "12 tháng Giêng âm · Thứ Tư 17/2" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ thường · năm thứ 15" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,339 · 58×58` · bo 12
    - "71" · `Number26` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
- **MemorialCard** `16,442 · 328×109` · nhãn "Ngày giỗ Ông ngoại", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Default** `31,464 · 50×66`
    - icon `hd-lantern` 38 dp
  - "Ông ngoại" · `TitleLarge` · `Text/Primary`
  - "Trần Văn Hải" · `BodySmall` · `Text/Muted`
  - "25/3 âm · Thứ Bảy 1/5" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ hết (đại tường)" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,468 · 58×58` · bo 12
    - "144" · `Number20` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
- "Sự kiện khác" · `TitleLarge` · `Text/Primary`
- **Stub** `16,600 · 328×90` · nhãn "Sinh nhật mẹ (âm lịch)", bo 16, → 4.8 Thêm sự kiện
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "27" · `Number44` · `Primary/Main`
  - "tháng 1" · `LabelMediumSemiBold` · `Text/Body`
  - "Sinh nhật mẹ (âm lịch)" · `BodyLargeBold` · `Text/Primary`
  - "20 tháng Chạp âm · còn 50 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,700 · 328×90` · nhãn "Kỷ niệm ngày cưới", bo 16, → 4.8 Thêm sự kiện
  - "THỨ NĂM" · `LabelMediumBold` · `Primary/Main`
  - "18" · `Number44` · `Primary/Main`
  - "tháng 3" · `LabelMediumSemiBold` · `Text/Body`
  - "Kỷ niệm ngày cưới" · `BodyLargeBold` · `Text/Primary`
  - "18/3 dương lịch · còn 100 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Cả màn cuộn dọc bằng `LazyColumn` vì số người đã khuất, sự kiện không giới hạn (`key` là `"d-<id>"` cho người đã khuất, `"e-<id>"` cho sự kiện vì hai bảng có id riêng; `contentType` theo loại thẻ: người đã khuất, sự kiện, nhãn nhóm; README quyết định 15), thanh trên ghim (nền kính khi nội dung chạm dưới thanh), thanh tab nổi ghim đáy, đệm đáy 104 dp. Thanh trên: tiêu đề "Lịch", nút "+" (`AppIconButton`, nhãn "Thêm ngày giỗ hoặc sự kiện") → 4.3.
- `AppSegmentedTabs` (mục "Ngày giỗ & sự kiện" đang chọn); chạm "Lịch tháng" gọi `onSelectTab(CALENDAR)`.
- Mục "Người đã khuất" (`AppSectionLabel` kiểu tiêu đề) + chữ phụ "gần nhất trước" bên phải; danh sách `AppMemorialCard`, cách nhau 10.
- `AppMemorialCard` (kính bo 18, đệm 12 / 12 / 12 / 14): `AppPortraitFrame` 50 (ảnh, hoặc đèn hoa sen khi chưa có ảnh); giữa: quan hệ (tiêu đề), họ tên, dòng ngày "8/11 âm · Thứ Tư 16/12" (quyết định 1), loại giỗ ("Giỗ thường · năm thứ 28", "Giỗ đầu (tiểu tường)", "Giỗ hết (đại tường)"); phải: triện số ngày 58 (`AppSeal`). Triện đỏ (`Accent/Red`, chữ `Accent/Red deep`) khi còn ≤ 30 ngày, xanh (`Primary/Main`, chữ `Primary/Deep`) khi > 30 (hàm `count_seal` của bản vẽ); số dùng `Number26`, ≥ 100 thì `Number20`; chữ "ngày nữa" `LabelSmallBold`; còn 0 ngày thì triện ghi "Hôm nay" (quyết định 2).
- Mục "Sự kiện khác": `AppDateStub` tông xanh cho mỗi sự kiện (thứ, ngày, "tháng 1"; tên; dòng phụ "20 tháng Chạp âm · còn 50 ngày" hoặc "18/3 dương lịch · còn 100 ngày"). Sự kiện không lặp đã qua nằm cuối, dòng phụ "đã qua", chữ `Text/Muted`.
- Không có sự kiện nào thì ẩn cả mục "Sự kiện khác".

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Có dữ liệu | ≥ 1 người đã khuất | Như bản vẽ 4.1 |
| Trống | Không có người đã khuất và không có sự kiện | 4.2 |
| Chỉ có sự kiện | 0 người đã khuất, ≥ 1 sự kiện | Mục "Người đã khuất" là khối trống của 4.2 (không có nút "Thêm sự kiện khác"), dưới là "Sự kiện khác" (quyết định 3) |
| Vừa xoá | Nhận `DeceasedDeleteRequested` / `EventDeleteRequested` từ 4.7 / 4.8 | Mục biến mất (mờ dần 200 ms), toast "Đã xoá ngày giỗ của Bà nội" + "Hoàn tác" 4 giây |
| Đang tải | Lần đầu, chưa có dữ liệu sau 300 ms | Khung xương 3 thẻ (README "Trạng thái chung") |

**Dữ liệu**

| Phần | Nguồn | Định dạng |
|---|---|---|
| Thẻ giỗ | `ObserveAnniversariesUseCase(today)` (sắp theo `daysLeft`) | Quan hệ: chuỗi giao diện theo `Relation`; `OTHER` dùng `customRelation`. Ngày: `lunarDayMonth` + " âm · " + `weekdayName` + " " + `dayMonth`. Loại: `FIRST` "Giỗ đầu (tiểu tường)", `FINAL` "Giỗ hết (đại tường)", `REGULAR` "Giỗ thường · năm thứ {n}" |
| Thẻ sự kiện | `ObservePersonalEventsUseCase(today)` | Âm: `lunarDateText` + " âm · " + `daysLeft`; dương: `dayMonth` + " dương lịch · " + `daysLeft` |
| Ảnh | `PortraitManager.load(photoPath)` (nạp lười, 50 dp) | Không nạp được thì hiện đèn hoa sen |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| "+" | Mở 4.3 | Sheet |
| Thẻ giỗ | `backStack.add(MemorialDestination(deceasedId))` | Đẩy màn |
| Thẻ sự kiện | `backStack.add(EventFormDestination(eventId))` (sửa) | Đẩy màn |
| "Lịch tháng" | `onSelectTab(CALENDAR)` | Mờ chéo |
| "Hoàn tác" trên toast | `RestoreDeceasedUseCase` / `RestorePersonalEventUseCase` | Mục hiện lại đúng chỗ |

<!-- auto:actions 4.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Thêm ngày giỗ hoặc sự kiện | IconButton | 48×48 | → 4.3 Thêm mới |
| Lịch tháng | Link | 156×40 (mở rộng vùng chạm lên 48) | → 3.1 Lịch tháng |
| Ngày giỗ Bà nội | MemorialCard | 328×109 | → 4.7 Trang ngày giỗ |
| Ngày giỗ Ông nội | MemorialCard | 328×129 | → 4.7 Trang ngày giỗ |
| Ngày giỗ Ông ngoại | MemorialCard | 328×109 | → 4.7 Trang ngày giỗ |
| Sinh nhật mẹ (âm lịch) | Stub | 328×90 | → 4.8 Thêm sự kiện |
| Kỷ niệm ngày cưới | Stub | 328×90 | → 4.8 Thêm sự kiện |
| Hôm nay | Link | 83×58 | → 2.1 Hôm nay |
| Lịch | Link | 85×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
<!-- /auto -->

**Đo lường.** Không có event riêng.

<!-- auto:strings 4.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `memorials_lich` | Lịch |
| `memorials_lich_thang` | Lịch tháng |
| `memorials_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `memorials_nguoi_da_khuat` | Người đã khuất |
| `memorials_gan_nhat_truoc` | gần nhất trước |
| `memorials_ba_noi` | Bà nội |
| `memorials_nguyen_thi_lan` | Nguyễn Thị Lan |
| `memorials_n_n_am_thu_tu_n_n` | {n}/{n} âm · Thứ Tư {n}/{n} (có dữ liệu) |
| `memorials_gio_thuong_nam_thu_n` | Giỗ thường · năm thứ {n} (có dữ liệu) |
| `memorials_ngay_nua` | ngày nữa |
| `memorials_ong_noi` | Ông nội |
| `memorials_nguyen_van_phuc` | Nguyễn Văn Phúc |
| `memorials_n_thang_gieng_am_thu_tu_n_n` | {n} tháng Giêng âm · Thứ Tư {n}/{n} (có dữ liệu) |
| `memorials_ong_ngoai` | Ông ngoại |
| `memorials_tran_van_hai` | Trần Văn Hải |
| `memorials_n_n_am_thu_bay_n_n` | {n}/{n} âm · Thứ Bảy {n}/{n} (có dữ liệu) |
| `memorials_gio_het_dai_tuong` | Giỗ hết (đại tường) |
| `memorials_su_kien_khac` | Sự kiện khác |
| `memorials_thu_tu` | THỨ TƯ |
| `memorials_thang_n` | tháng {n} (có dữ liệu) |
| `memorials_sinh_nhat_me_am_lich` | Sinh nhật mẹ (âm lịch) |
| `memorials_n_thang_chap_am_con_n_ngay` | {n} tháng Chạp âm · còn {n} ngày (có dữ liệu) |
| `memorials_thu_nam` | THỨ NĂM |
| `memorials_ky_niem_ngay_cuoi` | Kỷ niệm ngày cưới |
| `memorials_n_n_duong_lich_con_n_ngay` | {n}/{n} dương lịch · còn {n} ngày (có dữ liệu) |
| `memorials_hom_nay` | Hôm nay |
| `memorials_le_viet` | Lễ Việt |
| `memorials_tu_tap` | Tu tập |
<!-- /auto -->

<!-- auto:a11y 4.1 -->
- Nhãn trình đọc màn hình: Thêm ngày giỗ hoặc sự kiện (nút); Lịch tháng (nút); Ngày giỗ Bà nội (nút); Ngày giỗ Ông nội (nút); Ngày giỗ Ông ngoại (nút); Sinh nhật mẹ (âm lịch) (nút); Kỷ niệm ngày cưới (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- "Lịch tháng" 156×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Thẻ giỗ đọc một câu: "Ngày giỗ Bà nội, Nguyễn Thị Lan, 8 tháng 11 âm, Thứ Tư 16 tháng 12, giỗ thường năm thứ 28, còn 8 ngày".
- Triện số ngày không đọc riêng (đã có trong câu của thẻ).

## Màn 4.2 Ngày giỗ · trống

<!-- auto:image 4.2 -->
![4.2 Ngày giỗ · trống](../design/screens/04.02_MemorialsEmpty.png)
<!-- /auto -->

<!-- auto:nav 4.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 4.1 Ngày giỗ và sự kiện.
- Đi tới:
  - tap "Thêm ngày giỗ hoặc sự kiện" → 4.3 Thêm mới
  - tap "Lịch tháng" → 3.1 Lịch tháng
  - tap "Thêm ngày giỗ" → 4.4 Thêm ngày giỗ
  - tap "Thêm sự kiện khác" → 4.8 Thêm sự kiện
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

Cùng `MemorialsScreen`, chưa có người đã khuất và sự kiện. `AppEmptyState` trong khối kính (y 172): hình khung ảnh thờ 88 + triện "+" 44; tiêu đề "Chưa có ngày giỗ nào"; câu "Thêm ngày giỗ của ông bà, cha mẹ. App tự đổi sang ngày dương mỗi năm và nhắc trước 7 ngày."; `AppPrimaryButton` "Thêm ngày giỗ" (icon +) → `DeceasedFormDestination()`; `AppTextButton` "Thêm sự kiện khác" → `EventFormDestination()`.

<!-- auto:layout 4.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm ngày giỗ hoặc sự kiện", bo 24, → 4.3 Thêm mới
    - icon `plus` 24 dp
- **GlassTabs** `16,86 · 328×50` · bo 20
  - **Link** "Lịch tháng" `21,91 · 156×40` · → 3.1 Lịch tháng
    - "Lịch tháng" · `BodyLargeMedium` · `Text/Muted`
  - "Ngày giỗ & sự kiện" · `BodyLargeBold` · `Primary/Deep`
- **Glass** `16,172 · 328×443` · bo 24
  - **Empty** `39,195 · 282×397`
    - **Portrait/Default** `136,195 · 88×116`
      - icon `hd-lantern` 67 dp
    - **Seal** `190,287 · 44×44` · bo 12
      - icon `plus` 22 dp
    - "Chưa có ngày giỗ nào" · `HeadlineMedium` · `Text/Primary`
    - "Thêm ngày giỗ của ông bà, cha mẹ. App tự đổi sang ngày dương mỗ…" · `BodyMedium` · `Text/Muted`
    - **Button/Primary** `39,480 · 282×54` · bo 16, → 4.4 Thêm ngày giỗ
      - icon `plus` 22 dp
      - "Thêm ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
    - **Button/Text** `113,544 · 135×48` · → 4.8 Thêm sự kiện
      - "Thêm sự kiện khác" · `BodyMediumBold` · `Primary/Main`
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 4.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `memorials_empty_lich` | Lịch |
| `memorials_empty_lich_thang` | Lịch tháng |
| `memorials_empty_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `memorials_empty_chua_co_ngay_gio_nao` | Chưa có ngày giỗ nào |
| `memorials_empty_them_ngay_gio_cua_ong_ba_cha_me_ap` | Thêm ngày giỗ của ông bà, cha mẹ. App tự đổi sang ngày dương mỗi năm và nhắc trước {n} ngày. (có dữ liệu) |
| `memorials_empty_them_ngay_gio` | Thêm ngày giỗ |
| `memorials_empty_them_su_kien_khac` | Thêm sự kiện khác |
| `memorials_empty_hom_nay` | Hôm nay |
| `memorials_empty_le_viet` | Lễ Việt |
| `memorials_empty_tu_tap` | Tu tập |
<!-- /auto -->

## Màn 4.3 Thêm mới (`AddMemorialSheet`)

<!-- auto:image 4.3 -->
![4.3 Thêm mới](../design/screens/04.03_AddMemorialSheet.png)
<!-- /auto -->

<!-- auto:nav 4.3 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống.
- Đi tới:
  - tap "Đóng" → 4.1 Ngày giỗ và sự kiện
  - tap "Ngày giỗ" → 4.4 Thêm ngày giỗ
  - tap "Sự kiện" → 4.8 Thêm sự kiện
<!-- /auto -->

`AppSheet` của `MemorialsScreen` (`showAddSheet`), cao 300. Đầu sheet "Thêm mới" + nút chữ "Đóng"; nhóm hai hàng (cao tối thiểu 68): "Ngày giỗ" (icon `hd-portrait`, phụ "Người đã khuất, tự nhắc trước 7 ngày") → đóng sheet rồi `DeceasedFormDestination()`; "Sự kiện" (icon `calendar-plus`, phụ "Sinh nhật âm lịch, ngày kỷ niệm, việc riêng") → `EventFormDestination()`.

<!-- auto:layout 4.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm ngày giỗ hoặc sự kiện", bo 24, → 4.3 Thêm mới
    - icon `plus` 24 dp
- **GlassTabs** `16,86 · 328×50` · bo 20
  - **Link** "Lịch tháng" `21,91 · 156×40` · → 3.1 Lịch tháng
    - "Lịch tháng" · `BodyLargeMedium` · `Text/Muted`
  - "Ngày giỗ & sự kiện" · `BodyLargeBold` · `Primary/Deep`
- "Người đã khuất" · `TitleLarge` · `Text/Primary`
- "gần nhất trước" · `LabelLarge` · `Text/Muted`
- **MemorialCard** `16,184 · 328×109` · nhãn "Ngày giỗ Bà nội", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Photo** `31,206 · 50×66`
  - "Bà nội" · `TitleLarge` · `Text/Primary`
  - "Nguyễn Thị Lan" · `BodySmall` · `Text/Muted`
  - "8/11 âm · Thứ Tư 16/12" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ thường · năm thứ 28" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,210 · 58×58` · bo 12
    - "8" · `Number26` · `Accent/Red deep`
    - "ngày nữa" · `LabelSmallBold` · `Accent/Red deep`
- **MemorialCard** `16,303 · 328×129` · nhãn "Ngày giỗ Ông nội", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Default** `31,335 · 50×66`
    - icon `hd-lantern` 38 dp
  - "Ông nội" · `TitleLarge` · `Text/Primary`
  - "Nguyễn Văn Phúc" · `BodySmall` · `Text/Muted`
  - "12 tháng Giêng âm · Thứ Tư 17/2" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ thường · năm thứ 15" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,339 · 58×58` · bo 12
    - "71" · `Number26` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
- **MemorialCard** `16,442 · 328×109` · nhãn "Ngày giỗ Ông ngoại", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Default** `31,464 · 50×66`
    - icon `hd-lantern` 38 dp
  - "Ông ngoại" · `TitleLarge` · `Text/Primary`
  - "Trần Văn Hải" · `BodySmall` · `Text/Muted`
  - "25/3 âm · Thứ Bảy 1/5" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ hết (đại tường)" · `LabelLarge` · `Text/Muted`
  - **Seal** `273,468 · 58×58` · bo 12
    - "144" · `Number20` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
- "Sự kiện khác" · `TitleLarge` · `Text/Primary`
- **Stub** `16,600 · 328×90` · nhãn "Sinh nhật mẹ (âm lịch)", bo 16, → 4.8 Thêm sự kiện
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "27" · `Number44` · `Primary/Main`
  - "tháng 1" · `LabelMediumSemiBold` · `Text/Body`
  - "Sinh nhật mẹ (âm lịch)" · `BodyLargeBold` · `Text/Primary`
  - "20 tháng Chạp âm · còn 50 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,700 · 328×90` · nhãn "Kỷ niệm ngày cưới", bo 16, → 4.8 Thêm sự kiện
  - "THỨ NĂM" · `LabelMediumBold` · `Primary/Main`
  - "18" · `Number44` · `Primary/Main`
  - "tháng 3" · `LabelMediumSemiBold` · `Text/Body`
  - "Kỷ niệm ngày cưới" · `BodyLargeBold` · `Text/Primary`
  - "18/3 dương lịch · còn 100 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
- **Sheet** `0,500 · 360×300` · bo 28
  - "Thêm mới" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `305,528 · 38×48` · → 4.1 Ngày giỗ và sự kiện
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - **Group** `17,576 · 326×165` · bo 20
    - **Row** `34,579 · 292×80` · nhãn "Ngày giỗ", → 4.4 Thêm ngày giỗ
      - icon `hd-portrait` 32 dp
      - "Ngày giỗ" · `BodyLargeSemiBold` · `Text/Primary`
      - "Người đã khuất, tự nhắc trước 7 ngày" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
    - **Row** `34,659 · 292×79` · nhãn "Sự kiện", → 4.8 Thêm sự kiện
      - **Medal** `34,683 · 32×32` · bo 50%
        - icon `calendar-plus` 17 dp
      - "Sự kiện" · `BodyLargeSemiBold` · `Text/Primary`
      - "Sinh nhật âm lịch, ngày kỷ niệm, việc riêng" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
<!-- /auto -->

<!-- auto:strings 4.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `add_memorial_sheet_lich` | Lịch |
| `add_memorial_sheet_lich_thang` | Lịch tháng |
| `add_memorial_sheet_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `add_memorial_sheet_nguoi_da_khuat` | Người đã khuất |
| `add_memorial_sheet_gan_nhat_truoc` | gần nhất trước |
| `add_memorial_sheet_ba_noi` | Bà nội |
| `add_memorial_sheet_nguyen_thi_lan` | Nguyễn Thị Lan |
| `add_memorial_sheet_n_n_am_thu_tu_n_n` | {n}/{n} âm · Thứ Tư {n}/{n} (có dữ liệu) |
| `add_memorial_sheet_gio_thuong_nam_thu_n` | Giỗ thường · năm thứ {n} (có dữ liệu) |
| `add_memorial_sheet_ngay_nua` | ngày nữa |
| `add_memorial_sheet_ong_noi` | Ông nội |
| `add_memorial_sheet_nguyen_van_phuc` | Nguyễn Văn Phúc |
| `add_memorial_sheet_n_thang_gieng_am_thu_tu_n_n` | {n} tháng Giêng âm · Thứ Tư {n}/{n} (có dữ liệu) |
| `add_memorial_sheet_ong_ngoai` | Ông ngoại |
| `add_memorial_sheet_tran_van_hai` | Trần Văn Hải |
| `add_memorial_sheet_n_n_am_thu_bay_n_n` | {n}/{n} âm · Thứ Bảy {n}/{n} (có dữ liệu) |
| `add_memorial_sheet_gio_het_dai_tuong` | Giỗ hết (đại tường) |
| `add_memorial_sheet_su_kien_khac` | Sự kiện khác |
| `add_memorial_sheet_thu_tu` | THỨ TƯ |
| `add_memorial_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `add_memorial_sheet_sinh_nhat_me_am_lich` | Sinh nhật mẹ (âm lịch) |
| `add_memorial_sheet_n_thang_chap_am_con_n_ngay` | {n} tháng Chạp âm · còn {n} ngày (có dữ liệu) |
| `add_memorial_sheet_thu_nam` | THỨ NĂM |
| `add_memorial_sheet_ky_niem_ngay_cuoi` | Kỷ niệm ngày cưới |
| `add_memorial_sheet_n_n_duong_lich_con_n_ngay` | {n}/{n} dương lịch · còn {n} ngày (có dữ liệu) |
| `add_memorial_sheet_hom_nay` | Hôm nay |
| `add_memorial_sheet_le_viet` | Lễ Việt |
| `add_memorial_sheet_tu_tap` | Tu tập |
| `add_memorial_sheet_them_moi` | Thêm mới |
| `add_memorial_sheet_dong` | Đóng |
| `add_memorial_sheet_ngay_gio` | Ngày giỗ |
| `add_memorial_sheet_nguoi_da_khuat_tu_nhac_truoc_n_nga` | Người đã khuất, tự nhắc trước {n} ngày (có dữ liệu) |
| `add_memorial_sheet_su_kien` | Sự kiện |
| `add_memorial_sheet_sinh_nhat_am_lich_ngay_ky_niem_vie` | Sinh nhật âm lịch, ngày kỷ niệm, việc riêng |
<!-- /auto -->

## Màn 4.4 Thêm ngày giỗ (`DeceasedFormScreen`)

<!-- auto:image 4.4 -->
![4.4 Thêm ngày giỗ](../design/screens/04.04_DeceasedForm.png)
<!-- /auto -->

<!-- auto:nav 4.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1000 dp, cuộn dọc.
- Vào từ: 3.4 Đổi ngày dương → âm, 3.5 Đổi ngày âm → dương, 4.2 Ngày giỗ · trống, 4.3 Thêm mới, 4.5 Chọn ngày âm, 4.6 Nhắc ngày giỗ, 4.7 Trang ngày giỗ, 4.11 Canh khung ảnh, 4.12 Ảnh người đã khuất.
- Đi tới:
  - tap "Quay lại" → 4.1 Ngày giỗ và sự kiện
  - tap "Lưu" → 4.7 Trang ngày giỗ
  - tap "Chọn ảnh" → 4.11 Canh khung ảnh
  - tap "Ngày mất (âm lịch)" → 4.5 Chọn ngày âm
  - tap "Nhắc" → 4.6 Nhắc ngày giỗ
  - tap "Lưu ngày giỗ" → 4.7 Trang ngày giỗ
- Bước của hệ điều hành: Nút Chọn ảnh: bộ chọn ảnh của hệ điều hành (Android Photo Picker, iOS PHPickerViewController), không cần quyền thư viện ảnh; chọn xong sang 4.11.
<!-- /auto -->

**Mục đích.** Nhập người đã khuất một lần để năm nào cũng được nhắc (F04).

**Bố cục (tự trích)**

<!-- auto:layout 4.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.7 Trang ngày giỗ
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Portrait/Default** `16,92 · 70×93` · nhãn "Chọn ảnh", → 4.11 Canh khung ảnh
  - icon `hd-lantern` 53 dp
- **Button/Text** `102,96 · 90×48` · → 4.11 Canh khung ảnh
  - icon `image` 18 dp
  - "Chọn ảnh" · `BodyMediumBold` · `Primary/Main`
- "Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy nà…" · `BodySmall` · `Text/Muted`
- **Field/Text** `16,207 · 328×76`
  - "Họ và tên" · `LabelLargeSemiBold` · `Text/Muted`
- "Quan hệ" · `LabelLargeSemiBold` · `Text/Muted`
- **Chip/Off** `16,327 · 88×40` · bo 14
  - "Ông nội" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `112,327 · 77×40` · đang chọn, bo 14
  - "Bà nội" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `196,327 · 104×40` · bo 14
  - "Ông ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,375 · 92×40` · bo 14
  - "Bà ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `116,375 · 59×40` · bo 14
  - "Cha" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `183,375 · 54×40` · bo 14
  - "Mẹ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `245,375 · 67×40` · bo 14
  - "Khác" · `BodyMediumMedium` · `Text/Body`
- **Field/Select** `16,433 · 328×100`
  - "Ngày mất (âm lịch)" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "8 tháng 11 năm Mậu Dần (1998)" `16,457 · 328×52` · nhãn "Ngày mất (âm lịch)", bo 14, → 4.5 Chọn ngày âm
    - "8 tháng 11 năm Mậu Dần (1998)" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Dương lịch: Thứ Bảy 26/12/1998" · `LabelLarge` · `Text/Muted`
- **Button/Text** `16,533 · 183×48`
  - icon `hd-convert` 18 dp
  - "Tôi chỉ biết ngày dương" · `BodyMediumBold` · `Primary/Main`
- **Glass** `16,587 · 328×66` · bo 16
  - icon `calendar-check` 22 dp
  - "Giỗ năm nay: Thứ Tư 16/12/2026" · `BodyMediumBold` · `Text/Primary`
  - "Giỗ thường, năm thứ 28" · `BodySmall` · `Text/Muted`
- **Field/Select** `16,671 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" `16,695 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Field/Area** `16,765 · 328×116`
  - "Ghi chú (tuỳ chọn)" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Primary** `16,903 · 328×54` · bo 16, → 4.7 Trang ngày giỗ
  - "Lưu ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy, cuộn dọc (khung 1000 ở bản vẽ); thanh trên ghim: ‹, tiêu đề "Thêm ngày giỗ" (sửa: "Sửa ngày giỗ"), nút chữ "Lưu".
- Khối ảnh: `AppPortraitFrame` 70 + cột phải: nút chữ "Chọn ảnh" (icon `image`) và câu "Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy này." Có ảnh: 4.10.
- "Họ và tên" (`AppTextField`); "Quan hệ" (nhãn + hàng `AppChip` xuống dòng: Ông nội, Bà nội, Ông ngoại, Bà ngoại, Cha, Mẹ, Khác; chọn một). Chọn "Khác" thì hiện `AppTextField` "Gọi là" ngay dưới hàng chip (quyết định 4).
- "Ngày mất (âm lịch)": `AppValueRow` kiểu ô (icon lịch bên phải) → 4.5; dòng gợi ý dưới ô "Dương lịch: Thứ Bảy 26/12/1998". Dưới ô: nút chữ "Tôi chỉ biết ngày dương" (icon `hd-convert`) → 4.5 ở chế độ dương (quyết định 5).
- Khối kính xanh "Giỗ năm nay: Thứ Tư 16/12/2026" + "Giỗ thường, năm thứ 28" (icon `calendar-check`); chỉ hiện khi đã có ngày mất hợp lệ.
- "Nhắc": `AppValueRow` (icon chuông, mũi tên) "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" → 4.6.
- "Ghi chú (tuỳ chọn)": `AppTextArea` cao 92, gợi ý "Món cúng, nơi thờ, người lo cỗ…"; đếm ký tự hiện khi còn 50 ký tự (tối đa 500).
- Nút `AppPrimaryButton` "Lưu ngày giỗ" (sửa: "Lưu thay đổi") cuối nội dung.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Thêm mới | `deceasedId == null` | Ô trống, chưa chọn quan hệ, chưa có ngày; nhắc mặc định "Trước 7 ngày lúc 9:00, và 18:00 hôm trước"; khối "Giỗ năm nay" ẩn |
| Điền sẵn ngày | Mở từ 3.4 / 3.5 (`lunarDay`, `lunarMonth`, `lunarYear`, `isLeapMonth`) | Ô ngày mất có sẵn; khối "Giỗ năm nay" hiện |
| Sửa | `deceasedId != null` | Đủ dữ liệu cũ, ảnh cũ (4.10) |
| Có ảnh | Đã chọn hoặc có sẵn ảnh | Màn 4.10 |
| Lỗi nhập | Bấm Lưu khi thiếu | Chữ lỗi `Status/Danger` dưới đúng ô, cuộn tới ô lỗi đầu tiên, `haptic.reject` |
| Đang lưu | `isSaving` | Nút Lưu (cả hai) tắt, chữ nút cuối thành vòng xoay tại chỗ (rule MVI) |
| Rời màn khi đã sửa | Back khi có thay đổi chưa lưu | `AppConfirmSheet` "Bỏ thay đổi?" ("Bỏ" / "Ở lại") (quyết định 6) |

**Form**

| Ô | Ràng buộc | Lỗi |
|---|---|---|
| Họ và tên | Bắt buộc, cắt khoảng trắng, 1–60 ký tự | "Nhập họ tên" |
| Quan hệ | Bắt buộc; "Khác" thì "Gọi là" 1–30 ký tự | "Chọn quan hệ" / "Nhập cách gọi" |
| Ngày mất | Bắt buộc; năm âm 1900 – năm nay; ngày phải có | "Chọn ngày mất" / "Ngày này không có trong năm …" |
| Ghi chú | Tối đa 500 ký tự | Không lỗi: không gõ thêm được quá 500 |

Luật lưu: hai nút Lưu làm cùng việc. Lưu xong: thêm mới thì thay form bằng `MemorialDestination(id)` (bỏ form khỏi back stack), toast "Đã lưu, sẽ nhắc trước 7 ngày" (số theo cài đặt; chưa có quyền thông báo thì chỉ "Đã lưu"); sửa thì về 4.7, toast "Đã lưu thay đổi".

**Quyền.** Không xin quyền ảnh (bộ chọn của hệ điều hành, tech-design mục 13.3). Không hỏi quyền thông báo ở đây; chưa có quyền thì thẻ 2.8 ở Hôm nay lo việc đó (PRD F04: tắt quyền thì Hôm nay vẫn hiện thẻ ngày giỗ sắp tới).

**Đo lường.** `deceased_added` (`has_photo`, `reminder_days`) khi lưu thành công một người mới; sửa không gửi.

<!-- auto:actions 4.4 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 4.1 Ngày giỗ và sự kiện |
| Lưu | Button/Text | 28×48 (mở rộng vùng chạm lên 48) | → 4.7 Trang ngày giỗ |
| Chọn ảnh | Portrait/Default | 70×93 | → 4.11 Canh khung ảnh |
| Chọn ảnh | Button/Text | 90×48 | → 4.11 Canh khung ảnh |
| Ông nội | Chip/Off | 88×40 (mở rộng vùng chạm lên 48) | trong màn |
| Bà nội | Chip/On | 77×40 (mở rộng vùng chạm lên 48) | trong màn |
| Ông ngoại | Chip/Off | 104×40 (mở rộng vùng chạm lên 48) | trong màn |
| Bà ngoại | Chip/Off | 92×40 (mở rộng vùng chạm lên 48) | trong màn |
| Cha | Chip/Off | 59×40 (mở rộng vùng chạm lên 48) | trong màn |
| Mẹ | Chip/Off | 54×40 (mở rộng vùng chạm lên 48) | trong màn |
| Khác | Chip/Off | 67×40 (mở rộng vùng chạm lên 48) | trong màn |
| Ngày mất (âm lịch) | Link | 328×52 | → 4.5 Chọn ngày âm |
| Tôi chỉ biết ngày dương | Button/Text | 183×48 | trong màn |
| Nhắc | Link | 328×52 | → 4.6 Nhắc ngày giỗ |
| Lưu ngày giỗ | Button/Primary | 328×54 | → 4.7 Trang ngày giỗ |
<!-- /auto -->

<!-- auto:strings 4.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `deceased_form_them_ngay_gio` | Thêm ngày giỗ |
| `deceased_form_luu` | Lưu |
| `deceased_form_chon_anh` | Chọn ảnh |
| `deceased_form_tuy_chon_chon_tu_thu_vien_anh_cua` | Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy này. |
| `deceased_form_ho_va_ten` | Họ và tên |
| `deceased_form_quan_he` | Quan hệ |
| `deceased_form_ong_noi` | Ông nội |
| `deceased_form_ba_noi` | Bà nội |
| `deceased_form_ong_ngoai` | Ông ngoại |
| `deceased_form_ba_ngoai` | Bà ngoại |
| `deceased_form_cha` | Cha |
| `deceased_form_me` | Mẹ |
| `deceased_form_khac` | Khác |
| `deceased_form_ngay_mat_am_lich` | Ngày mất (âm lịch) |
| `deceased_form_n_thang_n_nam_mau_dan_n` | {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `deceased_form_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy {n}/{n}/{n} (có dữ liệu) |
| `deceased_form_toi_chi_biet_ngay_duong` | Tôi chỉ biết ngày dương |
| `deceased_form_gio_nam_nay_thu_tu_n_n_n` | Giỗ năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `deceased_form_gio_thuong_nam_thu_n` | Giỗ thường, năm thứ {n} (có dữ liệu) |
| `deceased_form_nhac` | Nhắc |
| `deceased_form_truoc_n_ngay_luc_n_n_va_n_n_hom_tr` | Trước {n} ngày lúc {n}:{n}, và {n}:{n} hôm trước (có dữ liệu) |
| `deceased_form_ghi_chu_tuy_chon` | Ghi chú (tuỳ chọn) |
| `deceased_form_luu_ngay_gio` | Lưu ngày giỗ |
<!-- /auto -->

<!-- auto:a11y 4.4 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Lưu (nút); Chọn ảnh (nút); Chọn ảnh (nút); Ông nội (nút); Bà nội (nút); Ông ngoại (nút); Bà ngoại (nút); Cha (nút); Mẹ (nút); Khác (nút); Ngày mất (âm lịch) (nút); Tôi chỉ biết ngày dương (nút); Nhắc (nút); Lưu ngày giỗ (nút).
- "Lưu" 28×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Ông nội" 88×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Bà nội" 77×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Ông ngoại" 104×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Bà ngoại" 92×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Cha" 59×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Mẹ" 54×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Khác" 67×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Khung ảnh trống đọc "Chọn ảnh"; có ảnh đọc "Ảnh của Bà nội, chạm để đổi" (user-flow mục 4).
- Hàng chip quan hệ là nhóm chọn một (`selectableGroup`), mỗi chip `Role.RadioButton`.

## Màn 4.5 Chọn ngày âm (`AppLunarDateSheet`)

<!-- auto:image 4.5 -->
![4.5 Chọn ngày âm](../design/screens/04.05_LunarDateSheet.png)
<!-- /auto -->

<!-- auto:nav 4.5 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 2.4 Chọn ngày, 4.4 Thêm ngày giỗ, 4.8 Thêm sự kiện, 4.10 Thêm ngày giỗ · có ảnh.
- Đi tới:
  - tap "Xong" → 4.4 Thêm ngày giỗ
<!-- /auto -->

`AppLunarDateSheet` (dựa trên `AppSheet`) của form 4.4 hoặc 4.8, cao 500. Đầu sheet: tiêu đề theo ô gọi ("Ngày mất (âm lịch)", "Ngày sự kiện") + nút chữ "Xong".

- `AppDateWheel` ba cột: ngày 1–30, tháng ("tháng Giêng", "tháng 2" … "tháng Chạp"), năm ("Mậu Dần 1998", 1900 – năm nay với ngày mất; sự kiện lặp thì không có cột năm).
- Hàng "Tháng nhuận" (`AppSwitchRow`): như 3.5 (chỉ bật được khi năm đó nhuận đúng tháng đang chọn; không bật được thì công tắc mờ 0,45, chữ "Tháng nhuận" `Text/Muted`); dòng giải thích luôn rõ: "Năm Mậu Dần nhuận tháng 5, không nhuận tháng 11", "Năm Đinh Sửu không có tháng nhuận".
- Dòng kết quả (kính xanh, icon `hd-convert`): "Dương lịch: Thứ Bảy, 26/12/1998".
- Ngày không có (30 của tháng thiếu): chữ hàng giữa cột ngày `Status/Danger`, dòng kết quả thành lỗi "Tháng 11 năm Mậu Dần chỉ có 29 ngày", "Xong" tắt, `haptic.reject` một lần (quyết định 7, cùng cách 3.6).
- Chế độ dương (từ "Tôi chỉ biết ngày dương"): tiêu đề "Ngày mất (dương lịch)"; bánh xe ngày / tháng / năm dương; không có hàng nhuận; dòng kết quả "Âm lịch: 8 tháng 11 năm Mậu Dần". "Xong" điền ngày âm vào ô (quyết định 5).
- "Xong": điền vào form, đóng sheet. Vuốt xuống / chạm lớp tối / Back: đóng, không đổi.

<!-- auto:layout 4.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.7 Trang ngày giỗ
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Portrait/Default** `16,92 · 70×93` · nhãn "Chọn ảnh", → 4.11 Canh khung ảnh
  - icon `hd-lantern` 53 dp
- **Button/Text** `102,96 · 90×48` · → 4.11 Canh khung ảnh
  - icon `image` 18 dp
  - "Chọn ảnh" · `BodyMediumBold` · `Primary/Main`
- "Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy nà…" · `BodySmall` · `Text/Muted`
- **Field/Text** `16,207 · 328×76`
  - "Họ và tên" · `LabelLargeSemiBold` · `Text/Muted`
- "Quan hệ" · `LabelLargeSemiBold` · `Text/Muted`
- **Chip/Off** `16,327 · 88×40` · bo 14
  - "Ông nội" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `112,327 · 77×40` · đang chọn, bo 14
  - "Bà nội" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `196,327 · 104×40` · bo 14
  - "Ông ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,375 · 92×40` · bo 14
  - "Bà ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `116,375 · 59×40` · bo 14
  - "Cha" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `183,375 · 54×40` · bo 14
  - "Mẹ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `245,375 · 67×40` · bo 14
  - "Khác" · `BodyMediumMedium` · `Text/Body`
- **Field/Select** `16,433 · 328×100`
  - "Ngày mất (âm lịch)" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "8 tháng 11 năm Mậu Dần (1998)" `16,457 · 328×52` · nhãn "Ngày mất (âm lịch)", bo 14, → 4.5 Chọn ngày âm
    - "8 tháng 11 năm Mậu Dần (1998)" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Dương lịch: Thứ Bảy 26/12/1998" · `LabelLarge` · `Text/Muted`
- **Button/Text** `16,533 · 183×48`
  - icon `hd-convert` 18 dp
  - "Tôi chỉ biết ngày dương" · `BodyMediumBold` · `Primary/Main`
- **Glass** `16,587 · 328×66` · bo 16
  - icon `calendar-check` 22 dp
  - "Giỗ năm nay: Thứ Tư 16/12/2026" · `BodyMediumBold` · `Text/Primary`
  - "Giỗ thường, năm thứ 28" · `BodySmall` · `Text/Muted`
- **Field/Select** `16,671 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" `16,695 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Field/Area** `16,765 · 328×116`
  - "Ghi chú (tuỳ chọn)" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Primary** `16,903 · 328×54` · bo 16, → 4.7 Trang ngày giỗ
  - "Lưu ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,300 · 360×500` · bo 28
  - "Ngày mất (âm lịch)" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,328 · 37×48` · → 4.4 Thêm ngày giỗ
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Wheel** `17,386 · 326×220`
    - "6" · `BodySmallMedium` · `Text/Muted`
    - "7" · `BodyLargeMedium` · `Text/Muted`
    - "8" · `BodyXLargeBold` · `Text/Primary`
    - "9" · `BodyLargeMedium` · `Text/Muted`
    - "10" · `BodySmallMedium` · `Text/Muted`
    - "tháng 9" · `BodySmallMedium` · `Text/Muted`
    - "tháng 10" · `BodyLargeMedium` · `Text/Muted`
    - "tháng 11" · `BodyXLargeBold` · `Text/Primary`
    - "tháng Chạp" · `BodyLargeMedium` · `Text/Muted`
    - "Bính Tý 1996" · `BodySmallMedium` · `Text/Muted`
    - "Đinh Sửu 1997" · `BodyLargeMedium` · `Text/Muted`
    - "Mậu Dần 1998" · `BodyXLargeBold` · `Text/Primary`
    - "Kỷ Mão 1999" · `BodyLargeMedium` · `Text/Muted`
    - "Canh Thìn 2000" · `BodySmallMedium` · `Text/Muted`
  - "Tháng nhuận" · `BodyLargeSemiBold` · `Text/Muted`
  - "Năm Mậu Dần nhuận tháng 5, không nhuận tháng 11" · `BodySmall` · `Text/Muted`
  - **Switch/Off** `291,632 · 52×32` · nhãn "Tháng nhuận", tắt, bo 16
  - icon `hd-convert` 20 dp
  - "Dương lịch: Thứ Bảy, 26/12/1998" · `BodyMediumBold` · `Text/Primary`
<!-- /auto -->

<!-- auto:strings 4.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `lunar_date_sheet_them_ngay_gio` | Thêm ngày giỗ |
| `lunar_date_sheet_luu` | Lưu |
| `lunar_date_sheet_chon_anh` | Chọn ảnh |
| `lunar_date_sheet_tuy_chon_chon_tu_thu_vien_anh_cua` | Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy này. |
| `lunar_date_sheet_ho_va_ten` | Họ và tên |
| `lunar_date_sheet_quan_he` | Quan hệ |
| `lunar_date_sheet_ong_noi` | Ông nội |
| `lunar_date_sheet_ba_noi` | Bà nội |
| `lunar_date_sheet_ong_ngoai` | Ông ngoại |
| `lunar_date_sheet_ba_ngoai` | Bà ngoại |
| `lunar_date_sheet_cha` | Cha |
| `lunar_date_sheet_me` | Mẹ |
| `lunar_date_sheet_khac` | Khác |
| `lunar_date_sheet_ngay_mat_am_lich` | Ngày mất (âm lịch) |
| `lunar_date_sheet_n_thang_n_nam_mau_dan_n` | {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `lunar_date_sheet_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy {n}/{n}/{n} (có dữ liệu) |
| `lunar_date_sheet_toi_chi_biet_ngay_duong` | Tôi chỉ biết ngày dương |
| `lunar_date_sheet_gio_nam_nay_thu_tu_n_n_n` | Giỗ năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `lunar_date_sheet_gio_thuong_nam_thu_n` | Giỗ thường, năm thứ {n} (có dữ liệu) |
| `lunar_date_sheet_nhac` | Nhắc |
| `lunar_date_sheet_truoc_n_ngay_luc_n_n_va_n_n_hom_tr` | Trước {n} ngày lúc {n}:{n}, và {n}:{n} hôm trước (có dữ liệu) |
| `lunar_date_sheet_ghi_chu_tuy_chon` | Ghi chú (tuỳ chọn) |
| `lunar_date_sheet_luu_ngay_gio` | Lưu ngày giỗ |
| `lunar_date_sheet_xong` | Xong |
| `lunar_date_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `lunar_date_sheet_thang_chap` | tháng Chạp |
| `lunar_date_sheet_binh_ty_n` | Bính Tý {n} (có dữ liệu) |
| `lunar_date_sheet_dinh_suu_n` | Đinh Sửu {n} (có dữ liệu) |
| `lunar_date_sheet_mau_dan_n` | Mậu Dần {n} (có dữ liệu) |
| `lunar_date_sheet_ky_mao_n` | Kỷ Mão {n} (có dữ liệu) |
| `lunar_date_sheet_canh_thin_n` | Canh Thìn {n} (có dữ liệu) |
| `lunar_date_sheet_thang_nhuan` | Tháng nhuận |
| `lunar_date_sheet_nam_mau_dan_nhuan_thang_n_khong_nh` | Năm Mậu Dần nhuận tháng {n}, không nhuận tháng {n} (có dữ liệu) |
| `lunar_date_sheet_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy, {n}/{n}/{n} (có dữ liệu) |
<!-- /auto -->

## Màn 4.6 Nhắc ngày giỗ (`AppReminderSheet`)

<!-- auto:image 4.6 -->
![4.6 Nhắc ngày giỗ](../design/screens/04.06_ReminderSheet.png)
<!-- /auto -->

<!-- auto:nav 4.6 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 4.4 Thêm ngày giỗ, 4.7 Trang ngày giỗ, 4.8 Thêm sự kiện, 4.10 Thêm ngày giỗ · có ảnh.
- Đi tới:
  - tap "Xong" → 4.4 Thêm ngày giỗ
<!-- /auto -->

`AppReminderSheet` (dựa trên `AppSheet`), cao 560, mở từ ô "Nhắc" của 4.4 / 4.8 và từ hàng nhắc của 4.7. Đầu sheet "Nhắc ngày giỗ" (sự kiện: "Nhắc sự kiện") + "Xong".

- "Nhắc trước": `AppStepper` (nút "Bớt" / "Thêm", giá trị "7 ngày") + chữ "1 đến 30 ngày"; hàng chip nhanh 1, 3, 7, 14, 30 (chip đang đúng giá trị thì sáng).
- "Giờ nhắc": `AppValueRow` kiểu ô (icon đồng hồ) "9:00 sáng"; chạm thì mở `AppTimeWheel` ngay dưới ô trong sheet (giờ, phút bước 5), chạm lại thì thu (quyết định 8).
- `AppSwitchRow` "Nhắc thêm chiều hôm trước" (icon chuông), dòng phụ "Lúc 18:00, Thứ Ba 15/12" (ngày tính từ lần giỗ tới). Sự kiện không có hàng này (quyết định 9).
- Câu tóm tắt `Text/Muted`: "Sẽ nhắc lúc 9:00 Thứ Tư 9/12 và 18:00 Thứ Ba 15/12." (ngày theo lần giỗ / sự kiện tới; chưa có ngày thì ẩn câu).
- "Xong": ở form thì điền vào form (lưu cùng form); ở 4.7 thì lưu ngay, đặt lại lịch nhắc, toast "Đã đổi giờ nhắc" (quyết định 10).
- Bấm stepper, chip: `haptic.toggle`; giữ nút "Thêm" / "Bớt" thì tăng giảm liên tục (300 ms đầu, rồi 100 ms một nấc), dừng ở 1 và 30.

<!-- auto:layout 4.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.7 Trang ngày giỗ
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Portrait/Default** `16,92 · 70×93` · nhãn "Chọn ảnh", → 4.11 Canh khung ảnh
  - icon `hd-lantern` 53 dp
- **Button/Text** `102,96 · 90×48` · → 4.11 Canh khung ảnh
  - icon `image` 18 dp
  - "Chọn ảnh" · `BodyMediumBold` · `Primary/Main`
- "Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy nà…" · `BodySmall` · `Text/Muted`
- **Field/Text** `16,207 · 328×76`
  - "Họ và tên" · `LabelLargeSemiBold` · `Text/Muted`
- "Quan hệ" · `LabelLargeSemiBold` · `Text/Muted`
- **Chip/Off** `16,327 · 88×40` · bo 14
  - "Ông nội" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `112,327 · 77×40` · đang chọn, bo 14
  - "Bà nội" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `196,327 · 104×40` · bo 14
  - "Ông ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,375 · 92×40` · bo 14
  - "Bà ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `116,375 · 59×40` · bo 14
  - "Cha" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `183,375 · 54×40` · bo 14
  - "Mẹ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `245,375 · 67×40` · bo 14
  - "Khác" · `BodyMediumMedium` · `Text/Body`
- **Field/Select** `16,433 · 328×100`
  - "Ngày mất (âm lịch)" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "8 tháng 11 năm Mậu Dần (1998)" `16,457 · 328×52` · nhãn "Ngày mất (âm lịch)", bo 14, → 4.5 Chọn ngày âm
    - "8 tháng 11 năm Mậu Dần (1998)" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Dương lịch: Thứ Bảy 26/12/1998" · `LabelLarge` · `Text/Muted`
- **Button/Text** `16,533 · 183×48`
  - icon `hd-convert` 18 dp
  - "Tôi chỉ biết ngày dương" · `BodyMediumBold` · `Primary/Main`
- **Glass** `16,587 · 328×66` · bo 16
  - icon `calendar-check` 22 dp
  - "Giỗ năm nay: Thứ Tư 16/12/2026" · `BodyMediumBold` · `Text/Primary`
  - "Giỗ thường, năm thứ 28" · `BodySmall` · `Text/Muted`
- **Field/Select** `16,671 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" `16,695 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Field/Area** `16,765 · 328×116`
  - "Ghi chú (tuỳ chọn)" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Primary** `16,903 · 328×54` · bo 16, → 4.7 Trang ngày giỗ
  - "Lưu ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,240 · 360×560` · bo 28
  - "Nhắc ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,268 · 37×48` · → 4.4 Thêm ngày giỗ
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - "Nhắc trước" · `LabelLargeSemiBold` · `Text/Muted`
  - **Stepper** `17,350 · 164×48` · bo 16
    - **Button** `20,352 · 44×44` · nhãn "Bớt"
      - icon `minus` 20 dp
    - "7" · `BodyXLargeBold` · `Text/Primary`
      - "ngày" · `BodySmallMedium` · `Text/Muted`
    - **Button** `134,352 · 44×44` · nhãn "Thêm"
      - icon `plus` 20 dp
  - "1 đến 30 ngày" · `BodySmall` · `Text/Muted`
  - **Chip/Off** `17,408 · 56×40` · bo 14
    - "1" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `81,408 · 56×40` · bo 14
    - "3" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `145,408 · 56×40` · đang chọn, bo 14
    - "7" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `209,408 · 56×40` · bo 14
    - "14" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `273,408 · 56×40` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Field/Select** `17,466 · 326×76`
    - "Giờ nhắc" · `LabelLargeSemiBold` · `Text/Muted`
    - **Link** "9:00 sáng" `17,490 · 326×52` · nhãn "Giờ nhắc", bo 14
      - icon `clock` 22 dp
      - "9:00 sáng" · `BodyLargeSemiBold` · `Text/Primary`
      - icon `caret-down` 20 dp
  - **Group** `17,558 · 326×88` · bo 20
    - **Row** `34,561 · 292×82`
      - **Medal** `34,586 · 32×32` · bo 50%
        - icon `bell-ringing` 17 dp
      - "Nhắc thêm chiều hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
      - "Lúc 18:00, Thứ Ba 15/12" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,586 · 52×32` · nhãn "Nhắc thêm chiều hôm trước", bật, bo 16
  - "Sẽ nhắc lúc 9:00 Thứ Tư 9/12 và 18:00 Thứ Ba 15/12." · `BodySmall` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 4.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reminder_sheet_them_ngay_gio` | Thêm ngày giỗ |
| `reminder_sheet_luu` | Lưu |
| `reminder_sheet_chon_anh` | Chọn ảnh |
| `reminder_sheet_tuy_chon_chon_tu_thu_vien_anh_cua` | Tuỳ chọn. Chọn từ thư viện ảnh của máy; ảnh chỉ lưu trên máy này. |
| `reminder_sheet_ho_va_ten` | Họ và tên |
| `reminder_sheet_quan_he` | Quan hệ |
| `reminder_sheet_ong_noi` | Ông nội |
| `reminder_sheet_ba_noi` | Bà nội |
| `reminder_sheet_ong_ngoai` | Ông ngoại |
| `reminder_sheet_ba_ngoai` | Bà ngoại |
| `reminder_sheet_cha` | Cha |
| `reminder_sheet_me` | Mẹ |
| `reminder_sheet_khac` | Khác |
| `reminder_sheet_ngay_mat_am_lich` | Ngày mất (âm lịch) |
| `reminder_sheet_n_thang_n_nam_mau_dan_n` | {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `reminder_sheet_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy {n}/{n}/{n} (có dữ liệu) |
| `reminder_sheet_toi_chi_biet_ngay_duong` | Tôi chỉ biết ngày dương |
| `reminder_sheet_gio_nam_nay_thu_tu_n_n_n` | Giỗ năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `reminder_sheet_gio_thuong_nam_thu_n` | Giỗ thường, năm thứ {n} (có dữ liệu) |
| `reminder_sheet_nhac` | Nhắc |
| `reminder_sheet_truoc_n_ngay_luc_n_n_va_n_n_hom_tr` | Trước {n} ngày lúc {n}:{n}, và {n}:{n} hôm trước (có dữ liệu) |
| `reminder_sheet_ghi_chu_tuy_chon` | Ghi chú (tuỳ chọn) |
| `reminder_sheet_luu_ngay_gio` | Lưu ngày giỗ |
| `reminder_sheet_nhac_ngay_gio` | Nhắc ngày giỗ |
| `reminder_sheet_xong` | Xong |
| `reminder_sheet_nhac_truoc` | Nhắc trước |
| `reminder_sheet_ngay` | ngày |
| `reminder_sheet_n_den_n_ngay` | {n} đến {n} ngày (có dữ liệu) |
| `reminder_sheet_gio_nhac` | Giờ nhắc |
| `reminder_sheet_n_n_sang` | {n}:{n} sáng (có dữ liệu) |
| `reminder_sheet_nhac_them_chieu_hom_truoc` | Nhắc thêm chiều hôm trước |
| `reminder_sheet_luc_n_n_thu_ba_n_n` | Lúc {n}:{n}, Thứ Ba {n}/{n} (có dữ liệu) |
| `reminder_sheet_se_nhac_luc_n_n_thu_tu_n_n_va_n_n` | Sẽ nhắc lúc {n}:{n} Thứ Tư {n}/{n} và {n}:{n} Thứ Ba {n}/{n}. (có dữ liệu) |
<!-- /auto -->

## Màn 4.7 Trang ngày giỗ (`MemorialScreen`)

<!-- auto:image 4.7 -->
![4.7 Trang ngày giỗ](../design/screens/04.07_Memorial.png)
<!-- /auto -->

<!-- auto:nav 4.7 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 4.1 Ngày giỗ và sự kiện, 4.4 Thêm ngày giỗ, 4.9 Xoá ngày giỗ, 4.10 Thêm ngày giỗ · có ảnh, 11.2 Widget Android, 11.3 Widget iPhone, 11.4 Thông báo mẫu.
- Đi tới:
  - tap "Quay lại" → 4.1 Ngày giỗ và sự kiện
  - tap "Sửa" → 4.4 Thêm ngày giỗ
  - tap "Xoá" → 4.9 Xoá ngày giỗ
  - tap "Nhắc trước 7 ngày lúc 9:00 và chiều hôm trước lúc 18:00" → 4.6 Nhắc ngày giỗ
  - tap "Văn khấn giỗ thường" → 5.8 Văn khấn mùng 1
<!-- /auto -->

**Mục đích.** Tới ngày giỗ thì có ngay văn khấn đúng loại và danh sách sắm lễ (F04). Mở từ 4.1, 3.2, thẻ "Sắp tới" của 2.1, thông báo giỗ (luồng 11).

**Bố cục (tự trích)**

<!-- auto:layout 4.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Sửa", bo 24, → 4.4 Thêm ngày giỗ
    - icon `pencil-simple` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Xoá", bo 24, → 4.9 Xoá ngày giỗ
    - icon `trash` 24 dp
- **Portrait/Photo** `16,92 · 98×129`
- "Bà nội" · `DisplayMedium` · `Text/Primary`
- "Nguyễn Thị Lan" · `BodyLargeSemiBold` · `Text/Body`
- "Mất ngày 8 tháng 11 năm Mậu Dần (1998)" · `BodySmall` · `Text/Muted`
- "Giỗ thường · năm thứ 28" · `LabelLargeBold` · `Accent/Red deep`
- **Glass** `16,236 · 328×191` · bo 20
  - "NGÀY GIỖ NĂM NAY" · `LabelMediumSemiBold` · `Text/Muted`
  - "8 tháng 11 âm" · `HeadlineLarge` · `Text/Primary`
  - "Thứ Tư, 16/12/2026" · `BodyLargeSemiBold` · `Text/Body`
  - **Seal** `239,253 · 88×88` · bo 12
    - "8" · `Number44` · `Accent/Red deep`
    - "ngày nữa" · `LabelMediumBold` · `Accent/Red deep`
  - **Link** "Nhắc trước 7 ngày lúc 9:00 và chiều hôm trước lúc 18:00" `33,354 · 294×56` · → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 24 dp
    - "Nhắc trước 7 ngày lúc 9:00" · `BodyMediumSemiBold` · `Text/Primary`
    - "và chiều hôm trước lúc 18:00" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- **Button/Primary** `16,432 · 328×54` · bo 16, → 5.8 Văn khấn mùng 1
  - icon `hd-scroll` 22 dp
  - "Văn khấn giỗ thường" · `BodyLargeBold` · `Ink/On primary`
- **Glass** `16,504 · 328×252` · bo 20
  - "Sắm lễ" · `TitleLarge` · `Text/Primary`
  - **CheckRow** `33,546 · 294×51` · bật
    - **Seal** `33,557 · 28×28` · bo 12
      - icon `check` 15 dp
    - "Hương, hoa, đèn nến" · `BodyLargeMedium` · `Text/Muted`
  - **CheckRow** `33,597 · 294×51` · tắt
    - "Mâm cơm cúng" · `BodyLargeMedium` · `Text/Primary`
  - **CheckRow** `33,648 · 294×51` · tắt
    - "Trầu cau, rượu, nước" · `BodyLargeMedium` · `Text/Primary`
  - **CheckRow** `33,699 · 294×50` · tắt
    - "Vàng mã (tuỳ gia đình)" · `BodyLargeMedium` · `Text/Primary`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy, cuộn dọc; thanh trên ghim: ‹, "Ngày giỗ", nút sửa (`pencil-simple`) → `DeceasedFormDestination(deceasedId)`, nút xoá (`trash`) → 4.9.
- Đầu trang: `AppPortraitFrame` 98 (thanh treo xanh, vòm 4:5) + cột phải: quan hệ (tiêu đề 28), họ tên, "Mất ngày 8 tháng 11 năm Mậu Dần (1998)" (`lunarFull` + năm dương), nhãn loại giỗ (`AppBadge` nhuộm đỏ "Giỗ thường · năm thứ 28").
- Khối khắc (`AppGlass` kiểu khắc, bo 16): "NGÀY GIỖ NĂM NAY", "8 tháng 11 âm" (tiêu đề 25), "Thứ Tư, 16/12/2026"; triện 88 bên phải (số 46 + "ngày nữa", đỏ hay xanh theo cùng luật 4.1); vạch; hàng nhắc (icon chuông, "Nhắc trước 7 ngày lúc 9:00" / "và chiều hôm trước lúc 18:00", mũi tên) → 4.6.
- `AppPrimaryButton` "Văn khấn giỗ thường" (icon `hd-scroll`; chữ theo loại: "Văn khấn giỗ đầu", "Văn khấn giỗ hết").
- Khối "Sắm lễ": tiêu đề + các `AppCheckRow` (đánh dấu: triện đỏ đóng xuống, gạch ngang chữ; motion-spec mục 8), cuối khối hàng "+ Thêm món" (`AppAddRow`) để tự thêm món (quyết định 18).
- Có ghi chú thì thêm khối kính "Ghi chú" sau "Sắm lễ" (quyết định 11).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Có dữ liệu | Như bản vẽ |
| Hôm nay là ngày giỗ | `daysLeft == 0` | Triện "Hôm nay"; nút văn khấn đứng đầu như bản vẽ |
| Chưa có ảnh | `photoPath == null` | Đèn hoa sen trong khung |
| Không có sắm lễ | Bài văn khấn không có `offerings` và chưa tự thêm món | Khối "Sắm lễ" chỉ còn tiêu đề và "+ Thêm món" (quyết định 18) |
| Người đã bị xoá | `ObserveMemorialUseCase` trả `null` (vd mở từ thông báo cũ) | Quay về màn trước, toast "Mục này không còn" (như `LaunchTarget`, shared-common-ui U11) |
| Đã đổi nhắc | "Xong" ở 4.6 | Hàng nhắc đổi chữ, toast "Đã đổi giờ nhắc" |

**Dữ liệu**

| Phần | Nguồn |
|---|---|
| Người, lần giỗ tới, loại, số năm, số ngày | `ObserveMemorialUseCase(deceasedId, today)` |
| Bài văn khấn | `anniversary_rules.json` `prayerIds[kind]` (shared-data mục 1.1) |
| Sắm lễ | `offerings` của bài văn khấn; đánh dấu `ObserveOfferingChecklistUseCase("deceased:<id>", nextDate)` (giữ tới hết ngày giỗ) |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Văn khấn | `backStack.add(PrayerDestination(prayerId, dateIso = nextDate, deceasedId, source = "memorial"))` (điền sẵn ngày, người đã khuất) | Đẩy màn |
| Hàng sắm lễ | `ToggleOfferingItemUseCase` | Triện đỏ đóng xuống (200 ms), `haptic.toggle` |
| Hàng nhắc | Mở 4.6 cho người này | Sheet |
| Sửa | `DeceasedFormDestination(deceasedId)` | Đẩy màn |
| Xoá | Mở 4.9 | Sheet |

**Đo lường.** Không gửi event riêng; 5.8 tự gửi `prayer_view` (`source = memorial`).

<!-- auto:actions 4.7 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 4.1 Ngày giỗ và sự kiện |
| Sửa | IconButton | 48×48 | → 4.4 Thêm ngày giỗ |
| Xoá | IconButton | 48×48 | → 4.9 Xoá ngày giỗ |
| Nhắc trước 7 ngày lúc 9:00 và chiều hôm trước l… | Link | 294×56 | → 4.6 Nhắc ngày giỗ |
| Văn khấn giỗ thường | Button/Primary | 328×54 | → 5.8 Văn khấn mùng 1 |
| Hương, hoa, đèn nến | CheckRow | 294×51 | trong màn |
| Mâm cơm cúng | CheckRow | 294×51 | trong màn |
| Trầu cau, rượu, nước | CheckRow | 294×51 | trong màn |
| Vàng mã (tuỳ gia đình) | CheckRow | 294×50 | trong màn |
<!-- /auto -->

<!-- auto:strings 4.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `memorial_ngay_gio` | Ngày giỗ |
| `memorial_ba_noi` | Bà nội |
| `memorial_nguyen_thi_lan` | Nguyễn Thị Lan |
| `memorial_mat_ngay_n_thang_n_nam_mau_dan_n` | Mất ngày {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `memorial_gio_thuong_nam_thu_n` | Giỗ thường · năm thứ {n} (có dữ liệu) |
| `memorial_ngay_gio_nam_nay` | NGÀY GIỖ NĂM NAY |
| `memorial_n_thang_n_am` | {n} tháng {n} âm (có dữ liệu) |
| `memorial_thu_tu_n_n_n` | Thứ Tư, {n}/{n}/{n} (có dữ liệu) |
| `memorial_ngay_nua` | ngày nữa |
| `memorial_nhac_truoc_n_ngay_luc_n_n` | Nhắc trước {n} ngày lúc {n}:{n} (có dữ liệu) |
| `memorial_va_chieu_hom_truoc_luc_n_n` | và chiều hôm trước lúc {n}:{n} (có dữ liệu) |
| `memorial_van_khan_gio_thuong` | Văn khấn giỗ thường |
| `memorial_sam_le` | Sắm lễ |
| `memorial_huong_hoa_den_nen` | Hương, hoa, đèn nến |
| `memorial_mam_com_cung` | Mâm cơm cúng |
| `memorial_trau_cau_ruou_nuoc` | Trầu cau, rượu, nước |
| `memorial_vang_ma_tuy_gia_dinh` | Vàng mã (tuỳ gia đình) |
<!-- /auto -->

<!-- auto:a11y 4.7 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Sửa (nút); Xoá (nút); Nhắc trước 7 ngày lúc 9:00 và chiều hôm… (nút); Văn khấn giỗ thường (nút); Hương, hoa, đèn nến (ô đánh dấu); Mâm cơm cúng (ô đánh dấu); Trầu cau, rượu, nước (ô đánh dấu); Vàng mã (tuỳ gia đình) (ô đánh dấu).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Khung ảnh đọc "Ảnh của Bà nội" (không bấm được ở đây); triện đọc "còn 8 ngày".
- Hàng sắm lễ là `toggleable` với `Role.Checkbox`, đọc tên món và "đã chuẩn bị" / "chưa chuẩn bị".

## Màn 4.8 Thêm sự kiện (`EventFormScreen`)

<!-- auto:image 4.8 -->
![4.8 Thêm sự kiện](../design/screens/04.08_EventForm.png)
<!-- /auto -->

<!-- auto:nav 4.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.3 Hôm nay · ngày khác, 2.5 Chi tiết ngày, 3.4 Đổi ngày dương → âm, 3.5 Đổi ngày âm → dương, 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống, 4.3 Thêm mới.
- Đi tới:
  - tap "Quay lại" → 4.1 Ngày giỗ và sự kiện
  - tap "Lưu" → 4.1 Ngày giỗ và sự kiện
  - tap "Ngày" → 4.5 Chọn ngày âm
  - tap "Nhắc" → 4.6 Nhắc ngày giỗ
  - tap "Lưu sự kiện" → 4.1 Ngày giỗ và sự kiện
<!-- /auto -->

**Mục đích.** Sự kiện riêng theo âm hoặc dương lịch, lặp hằng năm hay không (F04).

<!-- auto:layout 4.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm sự kiện" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.1 Ngày giỗ và sự kiện
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Field/Text** `16,96 · 328×76`
  - "Tên sự kiện" · `LabelLargeSemiBold` · `Text/Muted`
- "Tính theo" · `LabelLargeSemiBold` · `Text/Muted`
- **GlassTabs** `16,216 · 328×50` · bo 20
  - "Âm lịch" · `BodyLargeBold` · `Primary/Deep`
  - "Dương lịch" · `BodyLargeMedium` · `Text/Muted`
- **Field/Select** `16,284 · 328×100`
  - "Ngày" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "20 tháng Chạp" `16,308 · 328×52` · nhãn "Ngày", bo 14, → 4.5 Chọn ngày âm
    - "20 tháng Chạp" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Năm nay: Thứ Tư 27/1/2027" · `LabelLarge` · `Text/Muted`
- **Group** `16,402 · 328×85` · bo 20
  - **Row** `33,405 · 294×79`
    - **Medal** `33,429 · 32×32` · bo 50%
      - icon `repeat` 17 dp
    - "Lặp lại hằng năm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tự tính lại ngày dương mỗi năm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,429 · 52×32` · nhãn "Lặp lại hằng năm", bật, bo 16
- **Field/Select** `16,505 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 1 ngày lúc 9:00" `16,529 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 1 ngày lúc 9:00" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Button/Primary** `16,609 · 328×54` · bo 16, → 4.1 Ngày giỗ và sự kiện
  - "Lưu sự kiện" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy; thanh trên: ‹, "Thêm sự kiện" (sửa: "Sửa sự kiện", thêm nút xoá `trash`), nút chữ "Lưu". "Tên sự kiện" (`AppTextField`); "Tính theo" + `AppSegmentedTabs` "Âm lịch / Dương lịch"; "Ngày" (`AppValueRow` kiểu ô, icon lịch) → 4.5 (âm) hoặc 4.5 ở chế độ dương, gợi ý "Năm nay: Thứ Tư 27/1/2027"; `AppSwitchRow` "Lặp lại hằng năm" (icon `repeat`, phụ "Tự tính lại ngày dương mỗi năm", bật sẵn); "Nhắc" (`AppValueRow`, chuông) "Trước 1 ngày lúc 9:00" → 4.6 kiểu sự kiện; `AppPrimaryButton` "Lưu sự kiện".

**Trạng thái và form**

| Trạng thái / ô | Quy tắc |
|---|---|
| Thêm mới | Tính theo âm lịch, chưa có ngày; mở từ 3.4 (`dateIso`) thì tính theo dương lịch, ngày điền sẵn |
| Sửa | Dữ liệu cũ; nút xoá trên thanh trên → `AppConfirmSheet` "Xoá sự kiện Sinh nhật mẹ?" ("Huỷ" / "Xoá") → về 4.1, 4.1 xoá và hiện toast Hoàn tác (quyết định 12) |
| Tên sự kiện | Bắt buộc, 1–60 ký tự; lỗi "Nhập tên sự kiện" |
| Ngày | Bắt buộc; lỗi "Chọn ngày". Lặp hằng năm: chỉ chọn ngày, tháng (bánh xe không có cột năm); không lặp: chọn đủ ngày, tháng, năm (quyết định 13) |
| Đổi âm ⇄ dương khi đã có ngày | Đổi ngày đang chọn sang lịch kia (cùng một ngày thật trong năm nay), không xoá |
| Lưu | Thêm mới hay sửa đều về màn trước, toast "Đã lưu sự kiện"; đang lưu thì nút tắt |
| Rời màn khi đã sửa | Như 4.4 ("Bỏ thay đổi?") |

<!-- auto:actions 4.8 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 4.1 Ngày giỗ và sự kiện |
| Lưu | Button/Text | 28×48 (mở rộng vùng chạm lên 48) | → 4.1 Ngày giỗ và sự kiện |
| Ngày | Link | 328×52 | → 4.5 Chọn ngày âm |
| Lặp lại hằng năm | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
| Nhắc | Link | 328×52 | → 4.6 Nhắc ngày giỗ |
| Lưu sự kiện | Button/Primary | 328×54 | → 4.1 Ngày giỗ và sự kiện |
<!-- /auto -->

<!-- auto:strings 4.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `event_form_them_su_kien` | Thêm sự kiện |
| `event_form_luu` | Lưu |
| `event_form_ten_su_kien` | Tên sự kiện |
| `event_form_tinh_theo` | Tính theo |
| `event_form_am_lich` | Âm lịch |
| `event_form_duong_lich` | Dương lịch |
| `event_form_ngay` | Ngày |
| `event_form_n_thang_chap` | {n} tháng Chạp (có dữ liệu) |
| `event_form_nam_nay_thu_tu_n_n_n` | Năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `event_form_lap_lai_hang_nam` | Lặp lại hằng năm |
| `event_form_tu_tinh_lai_ngay_duong_moi_nam` | Tự tính lại ngày dương mỗi năm |
| `event_form_nhac` | Nhắc |
| `event_form_truoc_n_ngay_luc_n_n` | Trước {n} ngày lúc {n}:{n} (có dữ liệu) |
| `event_form_luu_su_kien` | Lưu sự kiện |
<!-- /auto -->

<!-- auto:a11y 4.8 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Lưu (nút); Ngày (nút); Lặp lại hằng năm (công tắc); Nhắc (nút); Lưu sự kiện (nút).
- "Lưu" 28×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Lặp lại hằng năm" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 4.9 Xoá ngày giỗ (`DeleteMemorialConfirmSheet`)

<!-- auto:image 4.9 -->
![4.9 Xoá ngày giỗ](../design/screens/04.09_DeleteMemorialSheet.png)
<!-- /auto -->

<!-- auto:nav 4.9 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 4.7 Trang ngày giỗ.
- Đi tới:
  - tap "Xoá" → 4.1 Ngày giỗ và sự kiện
  - tap "Huỷ" → 4.7 Trang ngày giỗ
<!-- /auto -->

Theo README quyết định 1, bản vẽ đã đổi từ hộp thoại giữa màn thành `AppConfirmSheet` (lớp phủ đáy) của `MemorialScreen` (`showDeleteConfirm`). Nội dung giữ nguyên: tiêu đề "Xoá ngày giỗ của Bà nội?", câu "Lời nhắc của ngày giỗ này cũng bị xoá. Ngay sau khi xoá vẫn hoàn tác được.", `AppDangerButton` "Xoá", `AppTextButton` "Huỷ".

| Tương tác | Việc làm |
|---|---|
| "Xoá" | Đóng sheet; gửi `DeceasedDeleteRequested(deceasedId)` qua `ResultEventBus` (shared-architecture mục 2.4); về tab `MEMORIALS` (4.1). 4.1 gọi `DeleteDeceasedUseCase`, hiện toast "Đã xoá ngày giỗ của Bà nội" + "Hoàn tác" 4 giây |
| "Hoàn tác" | `RestoreDeceasedUseCase(deleted)`: người, ảnh, đánh dấu sắm lễ, lịch nhắc trở lại như trước |
| Hết 4 giây | `PortraitManager.delete(trashPhotoPath)` |
| "Huỷ" / vuốt xuống / Back | Đóng, không đổi |

<!-- auto:layout 4.9 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Sửa", bo 24, → 4.4 Thêm ngày giỗ
    - icon `pencil-simple` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Xoá", bo 24, → 4.9 Xoá ngày giỗ
    - icon `trash` 24 dp
- **Portrait/Photo** `16,92 · 98×129`
- "Bà nội" · `DisplayMedium` · `Text/Primary`
- "Nguyễn Thị Lan" · `BodyLargeSemiBold` · `Text/Body`
- "Mất ngày 8 tháng 11 năm Mậu Dần (1998)" · `BodySmall` · `Text/Muted`
- "Giỗ thường · năm thứ 28" · `LabelLargeBold` · `Accent/Red deep`
- **Glass** `16,236 · 328×191` · bo 20
  - "NGÀY GIỖ NĂM NAY" · `LabelMediumSemiBold` · `Text/Muted`
  - "8 tháng 11 âm" · `HeadlineLarge` · `Text/Primary`
  - "Thứ Tư, 16/12/2026" · `BodyLargeSemiBold` · `Text/Body`
  - **Seal** `239,253 · 88×88` · bo 12
    - "8" · `Number44` · `Accent/Red deep`
    - "ngày nữa" · `LabelMediumBold` · `Accent/Red deep`
  - **Link** "Nhắc trước 7 ngày lúc 9:00 và chiều hôm trước lúc 18:00" `33,354 · 294×56` · → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 24 dp
    - "Nhắc trước 7 ngày lúc 9:00" · `BodyMediumSemiBold` · `Text/Primary`
    - "và chiều hôm trước lúc 18:00" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- **Button/Primary** `16,432 · 328×54` · bo 16, → 5.8 Văn khấn mùng 1
  - icon `hd-scroll` 22 dp
  - "Văn khấn giỗ thường" · `BodyLargeBold` · `Ink/On primary`
- **Glass** `16,504 · 328×252` · bo 20
  - "Sắm lễ" · `TitleLarge` · `Text/Primary`
  - **CheckRow** `33,546 · 294×51` · bật
    - **Seal** `33,557 · 28×28` · bo 12
      - icon `check` 15 dp
    - "Hương, hoa, đèn nến" · `BodyLargeMedium` · `Text/Muted`
  - **CheckRow** `33,597 · 294×51` · tắt
    - "Mâm cơm cúng" · `BodyLargeMedium` · `Text/Primary`
  - **CheckRow** `33,648 · 294×51` · tắt
    - "Trầu cau, rượu, nước" · `BodyLargeMedium` · `Text/Primary`
  - **CheckRow** `33,699 · 294×50` · tắt
    - "Vàng mã (tuỳ gia đình)" · `BodyLargeMedium` · `Text/Primary`
- **ConfirmSheet** `0,510 · 360×290` · bo 28
  - "Xoá ngày giỗ của Bà nội?" · `HeadlineSmall` · `Text/Primary`
  - "Lời nhắc của ngày giỗ này cũng bị xoá. Ngay sau khi xoá vẫn hoà…" · `BodyMedium` · `Text/Body`
  - **Button/Danger** `17,635 · 326×54` · bo 16, → 4.1 Ngày giỗ và sự kiện
    - "Xoá" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Text** `165,693 · 29×48` · → 4.7 Trang ngày giỗ
    - "Huỷ" · `BodyMediumBold` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 4.9 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `delete_memorial_sheet_ngay_gio` | Ngày giỗ |
| `delete_memorial_sheet_ba_noi` | Bà nội |
| `delete_memorial_sheet_nguyen_thi_lan` | Nguyễn Thị Lan |
| `delete_memorial_sheet_mat_ngay_n_thang_n_nam_mau_dan_n` | Mất ngày {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `delete_memorial_sheet_gio_thuong_nam_thu_n` | Giỗ thường · năm thứ {n} (có dữ liệu) |
| `delete_memorial_sheet_ngay_gio_nam_nay` | NGÀY GIỖ NĂM NAY |
| `delete_memorial_sheet_n_thang_n_am` | {n} tháng {n} âm (có dữ liệu) |
| `delete_memorial_sheet_thu_tu_n_n_n` | Thứ Tư, {n}/{n}/{n} (có dữ liệu) |
| `delete_memorial_sheet_ngay_nua` | ngày nữa |
| `delete_memorial_sheet_nhac_truoc_n_ngay_luc_n_n` | Nhắc trước {n} ngày lúc {n}:{n} (có dữ liệu) |
| `delete_memorial_sheet_va_chieu_hom_truoc_luc_n_n` | và chiều hôm trước lúc {n}:{n} (có dữ liệu) |
| `delete_memorial_sheet_van_khan_gio_thuong` | Văn khấn giỗ thường |
| `delete_memorial_sheet_sam_le` | Sắm lễ |
| `delete_memorial_sheet_huong_hoa_den_nen` | Hương, hoa, đèn nến |
| `delete_memorial_sheet_mam_com_cung` | Mâm cơm cúng |
| `delete_memorial_sheet_trau_cau_ruou_nuoc` | Trầu cau, rượu, nước |
| `delete_memorial_sheet_vang_ma_tuy_gia_dinh` | Vàng mã (tuỳ gia đình) |
| `delete_memorial_sheet_xoa_ngay_gio_cua_ba_noi` | Xoá ngày giỗ của Bà nội? |
| `delete_memorial_sheet_loi_nhac_cua_ngay_gio_nay_cung_bi` | Lời nhắc của ngày giỗ này cũng bị xoá. Ngay sau khi xoá vẫn hoàn tác được. |
| `delete_memorial_sheet_xoa` | Xoá |
| `delete_memorial_sheet_huy` | Huỷ |
<!-- /auto -->

## Màn 4.10 Form · có ảnh

<!-- auto:image 4.10 -->
![4.10 Thêm ngày giỗ · có ảnh](../design/screens/04.10_DeceasedFormPhoto.png)
<!-- /auto -->

<!-- auto:nav 4.10 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1000 dp, cuộn dọc.
- Vào từ: 4.11 Canh khung ảnh, 4.12 Ảnh người đã khuất.
- Đi tới:
  - tap "Quay lại" → 4.1 Ngày giỗ và sự kiện
  - tap "Lưu" → 4.7 Trang ngày giỗ
  - tap "Ảnh của Bà nội, chạm để đổi" → 4.12 Ảnh người đã khuất
  - tap "Đổi ảnh" → 4.12 Ảnh người đã khuất
  - tap "Canh khung" → 4.11 Canh khung ảnh
  - tap "Ngày mất (âm lịch)" → 4.5 Chọn ngày âm
  - tap "Nhắc" → 4.6 Nhắc ngày giỗ
  - tap "Lưu ngày giỗ" → 4.7 Trang ngày giỗ
<!-- /auto -->

Cùng `DeceasedFormScreen` khi có ảnh. Khác 4.4: khung ảnh hiện ảnh (chạm → 4.12, nhãn "Ảnh của Bà nội, chạm để đổi"); hai nút chữ "Đổi ảnh" (icon `image`) → 4.12 và "Canh khung" (icon `crop`) → 4.11 với ảnh đang có; câu "Ảnh chỉ lưu trên máy này, có trong file sao lưu."

<!-- auto:layout 4.10 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.7 Trang ngày giỗ
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Portrait/Photo** `16,92 · 70×93` · nhãn "Ảnh của Bà nội, chạm để đổi", → 4.12 Ảnh người đã khuất
- **Button/Text** `102,96 · 77×48` · → 4.12 Ảnh người đã khuất
  - icon `image` 18 dp
  - "Đổi ảnh" · `BodyMediumBold` · `Primary/Main`
- **Button/Text** `197,96 · 108×48` · → 4.11 Canh khung ảnh
  - icon `crop` 18 dp
  - "Canh khung" · `BodyMediumBold` · `Primary/Main`
- "Ảnh chỉ lưu trên máy này, có trong file sao lưu." · `BodySmall` · `Text/Muted`
- **Field/Text** `16,207 · 328×76`
  - "Họ và tên" · `LabelLargeSemiBold` · `Text/Muted`
- "Quan hệ" · `LabelLargeSemiBold` · `Text/Muted`
- **Chip/Off** `16,327 · 88×40` · bo 14
  - "Ông nội" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `112,327 · 77×40` · đang chọn, bo 14
  - "Bà nội" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `196,327 · 104×40` · bo 14
  - "Ông ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,375 · 92×40` · bo 14
  - "Bà ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `116,375 · 59×40` · bo 14
  - "Cha" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `183,375 · 54×40` · bo 14
  - "Mẹ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `245,375 · 67×40` · bo 14
  - "Khác" · `BodyMediumMedium` · `Text/Body`
- **Field/Select** `16,433 · 328×100`
  - "Ngày mất (âm lịch)" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "8 tháng 11 năm Mậu Dần (1998)" `16,457 · 328×52` · nhãn "Ngày mất (âm lịch)", bo 14, → 4.5 Chọn ngày âm
    - "8 tháng 11 năm Mậu Dần (1998)" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Dương lịch: Thứ Bảy 26/12/1998" · `LabelLarge` · `Text/Muted`
- **Button/Text** `16,533 · 183×48`
  - icon `hd-convert` 18 dp
  - "Tôi chỉ biết ngày dương" · `BodyMediumBold` · `Primary/Main`
- **Glass** `16,587 · 328×66` · bo 16
  - icon `calendar-check` 22 dp
  - "Giỗ năm nay: Thứ Tư 16/12/2026" · `BodyMediumBold` · `Text/Primary`
  - "Giỗ thường, năm thứ 28" · `BodySmall` · `Text/Muted`
- **Field/Select** `16,671 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" `16,695 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Field/Area** `16,765 · 328×116`
  - "Ghi chú (tuỳ chọn)" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Primary** `16,903 · 328×54` · bo 16, → 4.7 Trang ngày giỗ
  - "Lưu ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

<!-- auto:strings 4.10 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `deceased_form_photo_them_ngay_gio` | Thêm ngày giỗ |
| `deceased_form_photo_luu` | Lưu |
| `deceased_form_photo_doi_anh` | Đổi ảnh |
| `deceased_form_photo_canh_khung` | Canh khung |
| `deceased_form_photo_anh_chi_luu_tren_may_nay_co_trong` | Ảnh chỉ lưu trên máy này, có trong file sao lưu. |
| `deceased_form_photo_ho_va_ten` | Họ và tên |
| `deceased_form_photo_quan_he` | Quan hệ |
| `deceased_form_photo_ong_noi` | Ông nội |
| `deceased_form_photo_ba_noi` | Bà nội |
| `deceased_form_photo_ong_ngoai` | Ông ngoại |
| `deceased_form_photo_ba_ngoai` | Bà ngoại |
| `deceased_form_photo_cha` | Cha |
| `deceased_form_photo_me` | Mẹ |
| `deceased_form_photo_khac` | Khác |
| `deceased_form_photo_ngay_mat_am_lich` | Ngày mất (âm lịch) |
| `deceased_form_photo_n_thang_n_nam_mau_dan_n` | {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `deceased_form_photo_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy {n}/{n}/{n} (có dữ liệu) |
| `deceased_form_photo_toi_chi_biet_ngay_duong` | Tôi chỉ biết ngày dương |
| `deceased_form_photo_gio_nam_nay_thu_tu_n_n_n` | Giỗ năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `deceased_form_photo_gio_thuong_nam_thu_n` | Giỗ thường, năm thứ {n} (có dữ liệu) |
| `deceased_form_photo_nhac` | Nhắc |
| `deceased_form_photo_truoc_n_ngay_luc_n_n_va_n_n_hom_tr` | Trước {n} ngày lúc {n}:{n}, và {n}:{n} hôm trước (có dữ liệu) |
| `deceased_form_photo_ghi_chu_tuy_chon` | Ghi chú (tuỳ chọn) |
| `deceased_form_photo_luu_ngay_gio` | Lưu ngày giỗ |
<!-- /auto -->

## Màn 4.11 Canh khung ảnh (`PortraitCropScreen`)

<!-- auto:image 4.11 -->
![4.11 Canh khung ảnh](../design/screens/04.11_PortraitCrop.png)
<!-- /auto -->

<!-- auto:nav 4.11 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 4.4 Thêm ngày giỗ, 4.10 Thêm ngày giỗ · có ảnh, 4.12 Ảnh người đã khuất.
- Đi tới:
  - tap "Huỷ" → 4.4 Thêm ngày giỗ
  - tap "Xong" → 4.10 Thêm ngày giỗ · có ảnh
  - tap "Dùng ảnh này" → 4.10 Thêm ngày giỗ · có ảnh
<!-- /auto -->

**Mục đích.** Đặt khuôn mặt vào khung vòm 4:5 trước khi lưu (F04, tech-design mục 13.3).

<!-- auto:layout 4.11 -->
- "6:30" · `LabelLargeSemiBold` · `#F3EBD8` (cố định)
- **Button/Text** `12,32 · 29×48` · → 4.4 Thêm ngày giỗ
  - "Huỷ" · `BodyMediumBold` · `#F3EBD8` (cố định)
- "Canh khung ảnh" · `TitleLarge` · `#F3EBD8` (cố định)
- **Button/Text** `311,32 · 37×48` · → 4.10 Thêm ngày giỗ · có ảnh
  - "Xong" · `BodyMediumBold` · `Gold/Light`
- "Kéo để đặt khuôn mặt vào giữa vòm. Chụm hai ngón để phóng to." · `BodyMedium` · `#F3EBD8` (cố định)
- **Button** `110,578 · 52×52` · nhãn "Xoay", bo 26
  - icon `arrow-counter-clockwise` 22 dp
- "Xoay" · `LabelLargeSemiBold` · `#F3EBD8` (cố định)
- **Button** `198,578 · 52×52` · nhãn "Đặt lại", bo 26
  - icon `arrow-clockwise` 22 dp
- "Đặt lại" · `LabelLargeSemiBold` · `#F3EBD8` (cố định)
- **Button/Primary** `16,676 · 328×54` · bo 16, → 4.10 Thêm ngày giỗ · có ảnh
  - icon `check` 22 dp
  - "Dùng ảnh này" · `BodyLargeBold` · `Ink/On primary`
- "Ảnh được thu nhỏ, bỏ thông tin vị trí và chỉ lưu trên máy này." · `LabelLarge` · `#F3EBD8` (cố định) @0.75
<!-- /auto -->

**Ghi chú bố cục.** Nền tối: bản v2 là tranh giấy phủ `Ink1C1E16Alpha84`, chữ kem `#F3EBD8` (phụ @0,75), "Xong" `#F6DD79` (bản 14: `Night/Ground`, chữ `Night/Text`); thanh trạng thái chữ sáng; không có thanh tab. Ảnh lớn (320 × 400 ở bản vẽ) dưới lớp che tối 0,66 có lỗ vòm 228 × 285 (bán kính trên 114), viền vòm trắng 2, lưới chia ba trắng 0,35 trong vòm. Thanh trên: nút chữ "Huỷ", tiêu đề "Canh khung ảnh", nút chữ "Xong" (`Primary/Light`). Câu hướng dẫn "Kéo để đặt khuôn mặt vào giữa vòm. Chụm hai ngón để phóng to."; hai nút tròn kính 52 có chữ dưới: "Xoay" (`arrow-counter-clockwise`), "Đặt lại" (`arrow-clockwise`); `AppPrimaryButton` "Dùng ảnh này" (icon `check`); câu nhỏ "Ảnh được thu nhỏ, bỏ thông tin vị trí và chỉ lưu trên máy này."

**Trạng thái và tương tác**

| Phần tử / trạng thái | Quy tắc |
|---|---|
| Đang nạp ảnh | `PortraitManager.loadForCrop(sourcePath)` (cạnh dài ≤ 1 600 px); khung xương tối trong vòm |
| Không đọc được ảnh | Toast "Không mở được ảnh này", quay về form, ảnh cũ giữ nguyên |
| Kéo một ngón | Dời ảnh; thả tay mà ảnh hở khung thì lò xo kéo về (tech-design 13.3) |
| Chụm hai ngón | Phóng 1× (ảnh vừa phủ khung) tới 4×; nhỏ hơn 1× thì lò xo về 1× |
| "Xoay" | Quay 90° ngược chiều kim đồng hồ, giữ ảnh phủ khung (`motion.base`) |
| "Đặt lại" | Về 1×, giữa, không xoay |
| "Xong" / "Dùng ảnh này" | `PortraitManager.saveCropped(sourcePath, CropSpec)` → gửi `PortraitCropped(tmpPath)` qua `ResultEventBus` → về form (4.10) |
| Đang lưu | Hai nút tắt, vòng xoay trong nút "Dùng ảnh này" |
| "Huỷ" / Back | Về form, ảnh cũ giữ nguyên |

**Android / iOS.** Cử chỉ chung (Compose). Bộ chọn ảnh mở trước khi tới màn này: Android Photo Picker (`PickVisualMedia`, `ImageOnly`), iOS `PHPickerViewController`; huỷ chọn thì không tới màn này (shared-platform, `PortraitManager`).

<!-- auto:strings 4.11 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `portrait_crop_huy` | Huỷ |
| `portrait_crop_canh_khung_anh` | Canh khung ảnh |
| `portrait_crop_xong` | Xong |
| `portrait_crop_keo_de_dat_khuon_mat_vao_giua_vom` | Kéo để đặt khuôn mặt vào giữa vòm. Chụm hai ngón để phóng to. |
| `portrait_crop_xoay` | Xoay |
| `portrait_crop_dat_lai` | Đặt lại |
| `portrait_crop_dung_anh_nay` | Dùng ảnh này |
| `portrait_crop_anh_duoc_thu_nho_bo_thong_tin_vi_t` | Ảnh được thu nhỏ, bỏ thông tin vị trí và chỉ lưu trên máy này. |
<!-- /auto -->

<!-- auto:a11y 4.11 -->
- Nhãn trình đọc màn hình: Huỷ (nút); Xong (nút); Xoay (nút); Đặt lại (nút); Dùng ảnh này (nút).
- "Huỷ" 29×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Xong" 37×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Có thêm hành động trợ năng trên ảnh: "Phóng to", "Thu nhỏ", "Dời lên / xuống / trái / phải" (bước 10%), để người không chụm được vẫn canh được.

## Màn 4.12 Ảnh người đã khuất (`PortraitSheet`)

<!-- auto:image 4.12 -->
![4.12 Ảnh người đã khuất](../design/screens/04.12_PortraitSheet.png)
<!-- /auto -->

<!-- auto:nav 4.12 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 4.10 Thêm ngày giỗ · có ảnh.
- Đi tới:
  - tap "Đóng" → 4.10 Thêm ngày giỗ · có ảnh
  - tap "Chọn ảnh khác" → 4.11 Canh khung ảnh
  - tap "Canh lại khung" → 4.11 Canh khung ảnh
  - tap "Gỡ ảnh" → 4.4 Thêm ngày giỗ
- Bước của hệ điều hành: Chọn ảnh khác: như 4.4.
<!-- /auto -->

`AppSheet` của form (cao 330). Đầu sheet "Ảnh của Bà nội" (chưa có quan hệ: "Ảnh") + "Đóng"; nhóm ba hàng:

| Hàng | Việc làm |
|---|---|
| "Chọn ảnh khác" (icon `image`, phụ "Mở thư viện ảnh của máy") | Đóng sheet; `PortraitManager.pickImage()`; có ảnh thì `PortraitCropDestination(sourcePath, deceasedId)`; huỷ thì không đổi |
| "Canh lại khung" (icon `crop`, phụ "Kéo, phóng to, xoay ảnh đang có") | `PortraitCropDestination` với ảnh đang có |
| "Gỡ ảnh" (icon `trash`, chữ `Accent/Red deep`, phụ "Trở về đèn hoa sen mặc định; có Hoàn tác") | Đóng sheet; khung về đèn hoa sen (4.4); toast "Đã gỡ ảnh" + "Hoàn tác" 4 giây; tệp xử lý theo quyết định 14 |

<!-- auto:layout 4.12 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 4.1 Ngày giỗ và sự kiện
    - icon `caret-left` 24 dp
  - "Thêm ngày giỗ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 4.7 Trang ngày giỗ
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Portrait/Photo** `16,92 · 70×93` · nhãn "Ảnh của Bà nội, chạm để đổi", → 4.12 Ảnh người đã khuất
- **Button/Text** `102,96 · 77×48` · → 4.12 Ảnh người đã khuất
  - icon `image` 18 dp
  - "Đổi ảnh" · `BodyMediumBold` · `Primary/Main`
- **Button/Text** `197,96 · 108×48` · → 4.11 Canh khung ảnh
  - icon `crop` 18 dp
  - "Canh khung" · `BodyMediumBold` · `Primary/Main`
- "Ảnh chỉ lưu trên máy này, có trong file sao lưu." · `BodySmall` · `Text/Muted`
- **Field/Text** `16,207 · 328×76`
  - "Họ và tên" · `LabelLargeSemiBold` · `Text/Muted`
- "Quan hệ" · `LabelLargeSemiBold` · `Text/Muted`
- **Chip/Off** `16,327 · 88×40` · bo 14
  - "Ông nội" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `112,327 · 77×40` · đang chọn, bo 14
  - "Bà nội" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `196,327 · 104×40` · bo 14
  - "Ông ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `16,375 · 92×40` · bo 14
  - "Bà ngoại" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `116,375 · 59×40` · bo 14
  - "Cha" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `183,375 · 54×40` · bo 14
  - "Mẹ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `245,375 · 67×40` · bo 14
  - "Khác" · `BodyMediumMedium` · `Text/Body`
- **Field/Select** `16,433 · 328×100`
  - "Ngày mất (âm lịch)" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "8 tháng 11 năm Mậu Dần (1998)" `16,457 · 328×52` · nhãn "Ngày mất (âm lịch)", bo 14, → 4.5 Chọn ngày âm
    - "8 tháng 11 năm Mậu Dần (1998)" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `calendar-blank` 20 dp
  - "Dương lịch: Thứ Bảy 26/12/1998" · `LabelLarge` · `Text/Muted`
- **Button/Text** `16,533 · 183×48`
  - icon `hd-convert` 18 dp
  - "Tôi chỉ biết ngày dương" · `BodyMediumBold` · `Primary/Main`
- **Glass** `16,587 · 328×66` · bo 16
  - icon `calendar-check` 22 dp
  - "Giỗ năm nay: Thứ Tư 16/12/2026" · `BodyMediumBold` · `Text/Primary`
  - "Giỗ thường, năm thứ 28" · `BodySmall` · `Text/Muted`
- **Field/Select** `16,671 · 328×76`
  - "Nhắc" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" `16,695 · 328×52` · nhãn "Nhắc", bo 14, → 4.6 Nhắc ngày giỗ
    - icon `bell-ringing` 22 dp
    - "Trước 7 ngày lúc 9:00, và 18:00 hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- **Field/Area** `16,765 · 328×116`
  - "Ghi chú (tuỳ chọn)" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Primary** `16,903 · 328×54` · bo 16, → 4.7 Trang ngày giỗ
  - "Lưu ngày giỗ" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,470 · 360×330` · bo 28
  - "Ảnh của Bà nội" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `305,498 · 38×48` · → 4.10 Thêm ngày giỗ · có ảnh
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - **Group** `17,546 · 326×207` · bo 20
    - **Row** `34,549 · 292×61` · nhãn "Chọn ảnh khác", → 4.11 Canh khung ảnh
      - **Medal** `34,563 · 32×32` · bo 50%
        - icon `image` 17 dp
      - "Chọn ảnh khác" · `BodyLargeSemiBold` · `Text/Primary`
      - "Mở thư viện ảnh của máy" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
    - **Row** `34,610 · 292×61` · nhãn "Canh lại khung", → 4.11 Canh khung ảnh
      - **Medal** `34,624 · 32×32` · bo 50%
        - icon `crop` 17 dp
      - "Canh lại khung" · `BodyLargeSemiBold` · `Text/Primary`
      - "Kéo, phóng to, xoay ảnh đang có" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
    - **Row** `34,671 · 292×79` · nhãn "Gỡ ảnh", → 4.4 Thêm ngày giỗ
      - icon `trash` 24 dp
      - "Gỡ ảnh" · `BodyLargeSemiBold` · `Accent/Red deep`
      - "Trở về đèn hoa sen mặc định; có Hoàn tác" · `BodySmall` · `Text/Muted`
      - icon `caret-right` 20 dp
<!-- /auto -->

<!-- auto:strings 4.12 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `portrait_sheet_them_ngay_gio` | Thêm ngày giỗ |
| `portrait_sheet_luu` | Lưu |
| `portrait_sheet_doi_anh` | Đổi ảnh |
| `portrait_sheet_canh_khung` | Canh khung |
| `portrait_sheet_anh_chi_luu_tren_may_nay_co_trong` | Ảnh chỉ lưu trên máy này, có trong file sao lưu. |
| `portrait_sheet_ho_va_ten` | Họ và tên |
| `portrait_sheet_quan_he` | Quan hệ |
| `portrait_sheet_ong_noi` | Ông nội |
| `portrait_sheet_ba_noi` | Bà nội |
| `portrait_sheet_ong_ngoai` | Ông ngoại |
| `portrait_sheet_ba_ngoai` | Bà ngoại |
| `portrait_sheet_cha` | Cha |
| `portrait_sheet_me` | Mẹ |
| `portrait_sheet_khac` | Khác |
| `portrait_sheet_ngay_mat_am_lich` | Ngày mất (âm lịch) |
| `portrait_sheet_n_thang_n_nam_mau_dan_n` | {n} tháng {n} năm Mậu Dần ({n}) (có dữ liệu) |
| `portrait_sheet_duong_lich_thu_bay_n_n_n` | Dương lịch: Thứ Bảy {n}/{n}/{n} (có dữ liệu) |
| `portrait_sheet_toi_chi_biet_ngay_duong` | Tôi chỉ biết ngày dương |
| `portrait_sheet_gio_nam_nay_thu_tu_n_n_n` | Giỗ năm nay: Thứ Tư {n}/{n}/{n} (có dữ liệu) |
| `portrait_sheet_gio_thuong_nam_thu_n` | Giỗ thường, năm thứ {n} (có dữ liệu) |
| `portrait_sheet_nhac` | Nhắc |
| `portrait_sheet_truoc_n_ngay_luc_n_n_va_n_n_hom_tr` | Trước {n} ngày lúc {n}:{n}, và {n}:{n} hôm trước (có dữ liệu) |
| `portrait_sheet_ghi_chu_tuy_chon` | Ghi chú (tuỳ chọn) |
| `portrait_sheet_luu_ngay_gio` | Lưu ngày giỗ |
| `portrait_sheet_anh_cua_ba_noi` | Ảnh của Bà nội |
| `portrait_sheet_dong` | Đóng |
| `portrait_sheet_chon_anh_khac` | Chọn ảnh khác |
| `portrait_sheet_mo_thu_vien_anh_cua_may` | Mở thư viện ảnh của máy |
| `portrait_sheet_canh_lai_khung` | Canh lại khung |
| `portrait_sheet_keo_phong_to_xoay_anh_dang_co` | Kéo, phóng to, xoay ảnh đang có |
| `portrait_sheet_go_anh` | Gỡ ảnh |
| `portrait_sheet_tro_ve_den_hoa_sen_mac_dinh_co_hoa` | Trở về đèn hoa sen mặc định; có Hoàn tác |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bản vẽ 4.1 viết dòng ngày hai kiểu ("8/11 âm", "12 tháng Giêng âm" xuống hai dòng) | Thẻ giỗ dùng một kiểu ngắn: `lunarDayMonth` + " âm" ("12/1 âm · Thứ Tư 17/2"; nhuận "8/4 nhuận âm") | Hai trên ba mẫu dùng kiểu ngắn; kiểu dài làm thẻ cao lệch nhau |
| 2 | Triện khi còn 0 ngày | Ghi "Hôm nay" thay "0 ngày nữa" | `VnFormat.daysLeft(0)` là "Hôm nay" (shared-common-ui mục 1.4) |
| 3 | Có sự kiện mà chưa có người đã khuất | Khối trống của 4.2 (không nút "Thêm sự kiện khác") rồi mục "Sự kiện khác" | Không để mất danh sách sự kiện |
| 4 | Quan hệ "Khác" chưa vẽ chỗ nhập | Ô "Gọi là" hiện ngay dưới hàng chip | shared-data mục 7 cần `customRelation` |
| 5 | "Tôi chỉ biết ngày dương" chưa vẽ đích | Mở 4.5 ở chế độ dương, kết quả là ngày âm; ô vẫn lưu ngày âm | PRD F04: chỉ biết ngày dương thì app tự đổi sang âm |
| 6 | Rời form khi chưa lưu | `AppConfirmSheet` "Bỏ thay đổi?" | Tránh mất dữ liệu đã gõ; người lớn tuổi hay bấm Back nhầm |
| 7 | Ngày âm không có trong 4.5 | Như 3.6: chữ đỏ, dòng lỗi, "Xong" tắt | Ngày mất thật phải có; không tự đổi sang 29 |
| 8 | Ô "Giờ nhắc" chưa vẽ cách chọn | `AppTimeWheel` mở ngay trong sheet | Không chồng sheet lên sheet |
| 9 | Nhắc của sự kiện | Dùng 4.6, ẩn hàng "chiều hôm trước"; mặc định trước 1 ngày lúc 9:00 | Bản vẽ 4.8; PRD chỉ nói nhắc chiều hôm trước cho ngày giỗ |
| 10 | Hàng nhắc ở 4.7 có mũi tên | Mở 4.6, "Xong" lưu ngay | Đổi giờ nhắc không cần qua form |
| 11 | 4.7 chưa vẽ ghi chú (user-flow 4.7 có) | Khối "Ghi chú" sau "Sắm lễ" khi có | Theo user-flow |
| 12 | Xoá sự kiện chưa vẽ | Nút xoá ở 4.8 khi sửa, `AppConfirmSheet`, Hoàn tác ở 4.1 | Cùng mẫu 4.9 |
| 13 | Sự kiện không lặp cần năm | Lặp: chọn ngày, tháng; không lặp: chọn đủ năm | Bản vẽ "20 tháng Chạp" là sự kiện lặp |
| 14 | tech-design 13.3: gỡ ảnh thì tệp vào thư mục tạm, xoá hẳn khi toast hết hạn; chưa nói trường hợp rời form không lưu | Gỡ ảnh: tệp vào `portraits/tmp/` (`moveToTrash`); xoá hẳn khi toast hết hạn **và** form đã lưu; rời form không lưu thì `restoreFromTrash`; `cleanTemp()` lúc mở app dọn phần sót | Giữ đúng ý tech-design (có Hoàn tác, ảnh không còn sau khi gỡ) mà không mất ảnh khi người dùng huỷ sửa |
| 15 | Bản vẽ 4.1 ghi tên sự kiện "Sinh nhật mẹ (âm lịch)" còn 4.8 là "Sinh nhật mẹ" | Hiện đúng tên người dùng gõ; âm / dương nằm ở dòng phụ | Không tự thêm chữ vào tên |
| 16 | Xoá ngày giỗ rồi hiện Hoàn tác ở màn khác | 4.7 gửi yêu cầu qua `ResultEventBus`, 4.1 xoá và giữ toast (shared-architecture mục 2.4) | Toast của Aodamn nằm ở từng Screen (`SnackbarHostState` của Screen); màn 4.7 đã đóng thì không hiện được |
| 17 | Gọi người đã khuất ở thông báo, widget, Sắp tới, mốc đếm ngược | Theo quan hệ như bản vẽ ("Còn 7 ngày tới giỗ bà nội", widget "GIỖ BÀ NỘI", "Giỗ bà nội · còn 8 ngày"): `Deceased.callName` ở `core:domain` = nhãn quan hệ viết thường (ông nội, bà nội, ông ngoại, bà ngoại, cha, mẹ); "Khác" lấy quan hệ tự đặt, không có thì họ tên. Văn khấn vẫn điền họ tên thật. Widget dựng "Giỗ …" bằng `anniversaryTitle` ở `core:common` (widget không đọc được `strings.xml`, như `daysLeft`) | Khang chốt 09/12/2026; trước đó mọi nơi dùng họ tên |
| 18 | Tự thêm món sắm lễ cho ngày giỗ (Khang yêu cầu 15/12/2026, sau 5.2) | Như trang dịp lễ (flow-05 quyết định 7): "+ Thêm món" mở sheet nhập tên (`AppInputSheet`, tối đa 60 ký tự); món tự thêm ở cuối, dòng phụ "Món bạn thêm", nút × hỏi lại trước khi xoá; giữ cho mọi lần giỗ của người này (khoá `deceased:<id>`), đánh dấu vẫn theo từng lần giỗ. Khối "Sắm lễ" luôn hiện (kể cả khi bài khấn không có `offerings`) để thêm được món. Xoá người đã khuất thì xoá cả món tự thêm, "Hoàn tác" khôi phục đúng `id` (`DeletedDeceased.customOfferings`) | Mỗi nhà cúng giỗ một khác; không để mất món khi hoàn tác xoá |
