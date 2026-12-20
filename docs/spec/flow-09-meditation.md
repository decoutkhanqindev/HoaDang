# Luồng 9. Thiền và chuông chánh niệm (F11)

| Mục | Nội dung |
|---|---|
| Màn | 9.1–9.11 ([user-flow](../design/user-flow.md) mục 9) |
| Module | `feature:meditation` |
| Destination | `MeditationSetupDestination` (9.1), `MeditationPrepareDestination` (9.4), `MeditationDestination` (9.5, 9.6; sheet 9.7), `MeditationDoneDestination(actualMinutes)` (9.8), `MindfulnessBellDestination` (9.9), `ExactAlarmDestination` (9.10, chỉ Android); sheet 9.2, 9.3 là state của 9.1 / 9.9. Chuyển 9.4 → 9.5 → 9.8 thay màn trên đỉnh back stack (không chồng) |
| Logic, State / Intent / Effect, test | [`features/F11-thien-chuong.md`](../features/F11-thien-chuong.md) |
| Dùng chung | `AppTopBar`, `AppGlass`, `AppChip`, `AppValueRow`, `AppSwitchRow`, `AppSheet`, `AppConfirmSheet`, `AppDateWheel` (một cột), `AppTimeWheel`, `AppPrimaryButton`, `AppTextButton`, `AppBadge`, `AppSeal`, `AppToastHost`; mới ở `core:designsystem` vì dùng ở 9.1 và 9.9: `AppSoundPickerSheet` (9.3); riêng module: nhang (`IncenseStick`, vật lý khói ở motion-spec mục 13) |
| Dữ liệu | `PlanBellsUseCase`, `RecordPracticeSessionUseCase`, `ObserveTodayPracticeUseCase`; `DataStoreManager` (`MeditationPrefs`), `BellManager`, `SoundManager`, `PermissionManager`, `SystemSettingsManager` |
| Dữ liệu mẫu | Thiền 20 phút, chuông bắt đầu "Chuông gia đình", chuông giữa buổi mỗi 5 phút, chuông kết thúc "Khánh", chuẩn bị 10 giây; đang ở 14:32 còn lại (đã 5 phút 28 giây). Chuông chánh niệm bật, mỗi 30 phút, 7:00–21:00, Thứ Hai–Thứ Bảy, "Chuông nhỏ", chuông kế tiếp 10:30 |
| Nền | Bản v2 (19/12/2026): 9.4–9.8 là bản sáng, tranh giấy phủ lớp `PaperF3E8D2Alpha42`, chữ `Text/*`, thanh trạng thái chữ tối (`design/revamp-v2/flows.md` luồng 9); không có thanh tab. Bản 14: nền đêm (`Night/Ground`, quầng `Night/Glow`, chữ `Night/Text`) |

## Màn 9.1 Thiền (`MeditationSetupScreen`)

<!-- auto:image 9.1 -->
![9.1 Thiền · chuẩn bị](../design/screens/09.01_MeditationSetup.png)
<!-- /auto -->

<!-- auto:nav 9.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 7.1 Tu tập, 9.2 Thời lượng, 9.3 Tiếng chuông, 9.4 Đếm ngược 10 giây, 12.6 Âm nền khi thiền.
- Đi tới:
  - tap "Âm nền (bản 2)" → 12.6 Âm nền khi thiền
  - tap "Quay lại" → 7.1 Tu tập
  - tap "20 phút" → 9.2 Thời lượng
  - tap "Chuông bắt đầu" → 9.3 Tiếng chuông
  - tap "Chuông kết thúc" → 9.3 Tiếng chuông
  - tap "Bắt đầu" → 9.4 Đếm ngược 10 giây
<!-- /auto -->

**Mục đích.** Đặt thời lượng và chuông cho một buổi thiền (F11).

<!-- auto:layout 9.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Thiền" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×216` · bo 22
  - "THỜI LƯỢNG" · `LabelMediumBold` · `Gold/Text`
  - **Link** "20 phút" `33,139 · 190×90` · → 9.2 Thời lượng
    - "20" · `Number92` · `Primary/Deep`
    - "phút" · `BodyXLargeBold` · `Text/Muted`
    - icon `caret-down` 18 dp
  - **Chip/Off** `33,253 · 52×38` · bo 14
    - "10" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `91,253 · 52×38` · bo 14
    - "15" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `149,253 · 52×38` · đang chọn, bo 14
    - "20" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `207,253 · 52×38` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `265,253 · 52×38` · bo 14
    - "45" · `BodyMediumMedium` · `Text/Body`
- **Group** `16,332 · 328×265` · bo 20
  - **Row** `33,335 · 294×63` · nhãn "Chuông bắt đầu", → 9.3 Tiếng chuông
    - **Medal** `33,350 · 32×32` · bo 50%
      - icon `bell` 17 dp
    - "Chuông bắt đầu" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chuông gia đình" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,398 · 294×61`
    - **Medal** `33,412 · 32×32` · bo 50%
      - icon `repeat` 17 dp
    - "Chuông giữa buổi" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mỗi 5 phút" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,412 · 52×32` · nhãn "Chuông giữa buổi", bật, bo 16
  - **Row** `33,459 · 294×56` · nhãn "Chuông kết thúc", → 9.3 Tiếng chuông
    - **Medal** `33,471 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Chuông kết thúc" · `BodyLargeSemiBold` · `Text/Primary`
    - "Khánh" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,515 · 294×79`
    - **Medal** `33,539 · 32×32` · bo 50%
      - icon `hourglass-medium` 17 dp
    - "Chuẩn bị 10 giây" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đếm ngược trước khi bắt đầu" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,539 · 52×32` · nhãn "Chuẩn bị 10 giây", bật, bo 16
- **Button/Primary** `16,690 · 328×54` · bo 16, → 9.4 Đếm ngược 10 giây
  - icon `play` 22 dp
  - "Bắt đầu" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy; thanh trên ‹ + "Thiền".
- Thẻ kính: "THỜI LƯỢNG", số phút (số lớn `Primary/Deep`) + "phút" + mũi tên xuống, cả cụm bấm được → 9.2; nhang nhỏ minh hoạ bên phải; hàng chip nhanh 10 / 15 / 20 / 30 / 45.
- Nhóm hàng: "Chuông bắt đầu" (giá trị tên tiếng, → 9.3), "Chuông giữa buổi" (phụ "Mỗi 5 phút", công tắc), "Chuông kết thúc" (→ 9.3), "Chuẩn bị 10 giây" (phụ "Đếm ngược trước khi bắt đầu", công tắc).
- `AppPrimaryButton` "Bắt đầu" (icon `play`) ở đáy nội dung.

| Tương tác | Việc làm |
|---|---|
| Số phút / mũi tên | Mở 9.2 |
| Chip phút | Đặt thời lượng, `haptic.toggle` |
| "Chuông bắt đầu" / "Chuông kết thúc" | Mở 9.3 cho chuông đó |
| Chữ của hàng "Chuông giữa buổi" | Mở sheet "Chuông giữa buổi": chip 5 / 10 / 15 / 20 / 30 phút + hàng "Tiếng chuông" (→ 9.3) (quyết định 2) |
| Công tắc "Chuông giữa buổi" / "Chuẩn bị 10 giây" | Bật / tắt, ghi `MeditationPrefs` |
| "Bắt đầu" | Bật chuẩn bị: 9.4; tắt: vào thẳng 9.5 (chuông bắt đầu vang ngay) |

- Khoảng chuông giữa buổi ≥ thời lượng thì hàng ghi "Buổi ngắn hơn khoảng cách chuông" và không đặt chuông giữa buổi (quyết định 3).

<!-- auto:actions 9.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 7.1 Tu tập |
| 20 phút | Link | 190×90 | → 9.2 Thời lượng |
| 10 | Chip/Off | 52×38 (mở rộng vùng chạm lên 48) | trong màn |
| 15 | Chip/Off | 52×38 (mở rộng vùng chạm lên 48) | trong màn |
| 20 | Chip/On | 52×38 (mở rộng vùng chạm lên 48) | trong màn |
| 30 | Chip/Off | 52×38 (mở rộng vùng chạm lên 48) | trong màn |
| 45 | Chip/Off | 52×38 (mở rộng vùng chạm lên 48) | trong màn |
| Chuông bắt đầu | Row | 294×63 | → 9.3 Tiếng chuông |
| Chuông giữa buổi | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
| Chuông kết thúc | Row | 294×56 | → 9.3 Tiếng chuông |
| Chuẩn bị 10 giây | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
| Bắt đầu | Button/Primary | 328×54 | → 9.4 Đếm ngược 10 giây |
<!-- /auto -->

<!-- auto:strings 9.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_setup_thien` | Thiền |
| `meditation_setup_thoi_luong` | THỜI LƯỢNG |
| `meditation_setup_phut` | phút |
| `meditation_setup_chuong_bat_dau` | Chuông bắt đầu |
| `meditation_setup_chuong_gia_dinh` | Chuông gia đình |
| `meditation_setup_chuong_giua_buoi` | Chuông giữa buổi |
| `meditation_setup_moi_n_phut` | Mỗi {n} phút (có dữ liệu) |
| `meditation_setup_chuong_ket_thuc` | Chuông kết thúc |
| `meditation_setup_khanh` | Khánh |
| `meditation_setup_chuan_bi_n_giay` | Chuẩn bị {n} giây (có dữ liệu) |
| `meditation_setup_dem_nguoc_truoc_khi_bat_dau` | Đếm ngược trước khi bắt đầu |
| `meditation_setup_bat_dau` | Bắt đầu |
<!-- /auto -->

<!-- auto:a11y 9.1 -->
- Nhãn trình đọc màn hình: Quay lại (nút); 20 phút (nút); 10 (nút); 15 (nút); 20 (nút); 30 (nút); 45 (nút); Chuông bắt đầu (nút); Chuông giữa buổi (công tắc); Chuông kết thúc (nút); Chuẩn bị 10 giây (công tắc); Bắt đầu (nút).
- "10" 52×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "15" 52×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "20" 52×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "30" 52×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "45" 52×38 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Chuông giữa buổi" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Chuẩn bị 10 giây" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 9.2 Thời lượng (`DurationSheet`)

<!-- auto:image 9.2 -->
![9.2 Thời lượng](../design/screens/09.02_DurationSheet.png)
<!-- /auto -->

<!-- auto:nav 9.2 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 9.1 Thiền · chuẩn bị.
- Đi tới:
  - tap "Xong" → 9.1 Thiền · chuẩn bị
<!-- /auto -->

`AppSheet` cao 520: "Thời lượng" + "Xong", phụ "Từ 5 đến 120 phút"; `AppDateWheel` một cột "5 phút" … "120 phút" bước 5 (`haptic.tick` mỗi nấc); chip 10 / 15 / 20 / 30 / 45 / 60 / 90 / 120 (chạm chip thì bánh xe quay tới giá trị đó). "Xong" ghi `durationMinutes`.

<!-- auto:layout 9.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Thiền" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×216` · bo 22
  - "THỜI LƯỢNG" · `LabelMediumBold` · `Gold/Text`
  - **Link** "20 phút" `33,139 · 190×90` · → 9.2 Thời lượng
    - "20" · `Number92` · `Primary/Deep`
    - "phút" · `BodyXLargeBold` · `Text/Muted`
    - icon `caret-down` 18 dp
  - **Chip/Off** `33,253 · 52×38` · bo 14
    - "10" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `91,253 · 52×38` · bo 14
    - "15" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `149,253 · 52×38` · đang chọn, bo 14
    - "20" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `207,253 · 52×38` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `265,253 · 52×38` · bo 14
    - "45" · `BodyMediumMedium` · `Text/Body`
- **Group** `16,332 · 328×265` · bo 20
  - **Row** `33,335 · 294×63` · nhãn "Chuông bắt đầu", → 9.3 Tiếng chuông
    - **Medal** `33,350 · 32×32` · bo 50%
      - icon `bell` 17 dp
    - "Chuông bắt đầu" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chuông gia đình" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,398 · 294×61`
    - **Medal** `33,412 · 32×32` · bo 50%
      - icon `repeat` 17 dp
    - "Chuông giữa buổi" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mỗi 5 phút" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,412 · 52×32` · nhãn "Chuông giữa buổi", bật, bo 16
  - **Row** `33,459 · 294×56` · nhãn "Chuông kết thúc", → 9.3 Tiếng chuông
    - **Medal** `33,471 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Chuông kết thúc" · `BodyLargeSemiBold` · `Text/Primary`
    - "Khánh" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,515 · 294×79`
    - **Medal** `33,539 · 32×32` · bo 50%
      - icon `hourglass-medium` 17 dp
    - "Chuẩn bị 10 giây" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đếm ngược trước khi bắt đầu" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,539 · 52×32` · nhãn "Chuẩn bị 10 giây", bật, bo 16
- **Button/Primary** `16,690 · 328×54` · bo 16, → 9.4 Đếm ngược 10 giây
  - icon `play` 22 dp
  - "Bắt đầu" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,280 · 360×520` · bo 28
  - "Thời lượng" · `HeadlineSmall` · `Text/Primary`
  - "Từ 5 đến 120 phút" · `BodySmall` · `Text/Muted`
  - **Button/Text** `306,308 · 37×48` · → 9.1 Thiền · chuẩn bị
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Wheel** `17,366 · 326×220`
    - "10 phút" · `BodySmallMedium` · `Text/Muted`
    - "15 phút" · `BodyLargeMedium` · `Text/Muted`
    - "20 phút" · `BodyXLargeBold` · `Text/Primary`
    - "25 phút" · `BodyLargeMedium` · `Text/Muted`
    - "30 phút" · `BodySmallMedium` · `Text/Muted`
  - **Chip/Off** `17,600 · 70×38` · bo 14
    - "10" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `95,600 · 70×38` · bo 14
    - "15" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `173,600 · 70×38` · đang chọn, bo 14
    - "20" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `251,600 · 70×38` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `17,646 · 70×38` · bo 14
    - "45" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `95,646 · 70×38` · bo 14
    - "60" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `173,646 · 70×38` · bo 14
    - "90" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `251,646 · 70×38` · bo 14
    - "120" · `BodyMediumMedium` · `Text/Body`
<!-- /auto -->

<!-- auto:strings 9.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `duration_sheet_thien` | Thiền |
| `duration_sheet_thoi_luong` | THỜI LƯỢNG |
| `duration_sheet_phut` | phút |
| `duration_sheet_chuong_bat_dau` | Chuông bắt đầu |
| `duration_sheet_chuong_gia_dinh` | Chuông gia đình |
| `duration_sheet_chuong_giua_buoi` | Chuông giữa buổi |
| `duration_sheet_moi_n_phut` | Mỗi {n} phút (có dữ liệu) |
| `duration_sheet_chuong_ket_thuc` | Chuông kết thúc |
| `duration_sheet_khanh` | Khánh |
| `duration_sheet_chuan_bi_n_giay` | Chuẩn bị {n} giây (có dữ liệu) |
| `duration_sheet_dem_nguoc_truoc_khi_bat_dau` | Đếm ngược trước khi bắt đầu |
| `duration_sheet_bat_dau` | Bắt đầu |
| `duration_sheet_thoi_luong` | Thời lượng |
| `duration_sheet_tu_n_den_n_phut` | Từ {n} đến {n} phút (có dữ liệu) |
| `duration_sheet_xong` | Xong |
| `duration_sheet_n_phut` | {n} phút (có dữ liệu) |
<!-- /auto -->

## Màn 9.3 Tiếng chuông (`AppSoundPickerSheet`)

<!-- auto:image 9.3 -->
![9.3 Tiếng chuông](../design/screens/09.03_BellSoundSheet.png)
<!-- /auto -->

<!-- auto:nav 9.3 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 9.1 Thiền · chuẩn bị, 9.9 Chuông chánh niệm.
- Đi tới:
  - tap "Xong" → 9.1 Thiền · chuẩn bị
  - tap "Chuông gia đình Ấm, ngân vừa" → 9.1 Thiền · chuẩn bị
  - tap "Chuông chùa Trầm, ngân dài" → 9.1 Thiền · chuẩn bị
  - tap "Chuông nhỏ Trong, ngắn" → 9.1 Thiền · chuẩn bị
  - tap "Khánh Vang cao" → 9.1 Thiền · chuẩn bị
  - tap "Mõ gỗ Ba tiếng mõ" → 9.1 Thiền · chuẩn bị
<!-- /auto -->

`AppSheet` cao 460, dùng chung cho chuông bắt đầu, giữa buổi, kết thúc (9.1) và chuông chánh niệm (9.9). Tiêu đề theo chỗ gọi ("Tiếng chuông bắt đầu", "Tiếng chuông giữa buổi", "Tiếng chuông kết thúc", "Tiếng chuông chánh niệm") + "Xong", phụ "Chạm nút tròn để nghe thử"; các hàng chọn một: "Chuông gia đình" (Ấm, ngân vừa), "Chuông chùa" (Trầm, ngân dài), "Chuông nhỏ" (Trong, ngắn), "Khánh" (Vang cao), "Mõ gỗ" (Ba tiếng mõ), mỗi hàng có nút tròn 44 "Nghe thử …". Chọn hàng thì phát thử một lần và ghi ngay.

<!-- auto:layout 9.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Thiền" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×216` · bo 22
  - "THỜI LƯỢNG" · `LabelMediumBold` · `Gold/Text`
  - **Link** "20 phút" `33,139 · 190×90` · → 9.2 Thời lượng
    - "20" · `Number92` · `Primary/Deep`
    - "phút" · `BodyXLargeBold` · `Text/Muted`
    - icon `caret-down` 18 dp
  - **Chip/Off** `33,253 · 52×38` · bo 14
    - "10" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `91,253 · 52×38` · bo 14
    - "15" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `149,253 · 52×38` · đang chọn, bo 14
    - "20" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `207,253 · 52×38` · bo 14
    - "30" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `265,253 · 52×38` · bo 14
    - "45" · `BodyMediumMedium` · `Text/Body`
- **Group** `16,332 · 328×265` · bo 20
  - **Row** `33,335 · 294×63` · nhãn "Chuông bắt đầu", → 9.3 Tiếng chuông
    - **Medal** `33,350 · 32×32` · bo 50%
      - icon `bell` 17 dp
    - "Chuông bắt đầu" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chuông gia đình" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,398 · 294×61`
    - **Medal** `33,412 · 32×32` · bo 50%
      - icon `repeat` 17 dp
    - "Chuông giữa buổi" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mỗi 5 phút" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,412 · 52×32` · nhãn "Chuông giữa buổi", bật, bo 16
  - **Row** `33,459 · 294×56` · nhãn "Chuông kết thúc", → 9.3 Tiếng chuông
    - **Medal** `33,471 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Chuông kết thúc" · `BodyLargeSemiBold` · `Text/Primary`
    - "Khánh" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,515 · 294×79`
    - **Medal** `33,539 · 32×32` · bo 50%
      - icon `hourglass-medium` 17 dp
    - "Chuẩn bị 10 giây" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đếm ngược trước khi bắt đầu" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,539 · 52×32` · nhãn "Chuẩn bị 10 giây", bật, bo 16
- **Button/Primary** `16,690 · 328×54` · bo 16, → 9.4 Đếm ngược 10 giây
  - icon `play` 22 dp
  - "Bắt đầu" · `BodyLargeBold` · `Ink/On primary`
- **Sheet** `0,340 · 360×460` · bo 28
  - "Tiếng chuông bắt đầu" · `HeadlineSmall` · `Text/Primary`
  - "Chạm nút tròn để nghe thử" · `BodySmall` · `Text/Muted`
  - **Button/Text** `306,368 · 37×48` · → 9.1 Thiền · chuẩn bị
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Link** "Chuông gia đình Ấm, ngân vừa" `17,422 · 326×59` · bật, → 9.1 Thiền · chuẩn bị
    - "Chuông gia đình" · `BodyLargeBold` · `Primary/Deep`
    - "Ấm, ngân vừa" · `LabelLarge` · `Text/Muted`
    - **Button** `299,429 · 44×44` · nhãn "Nghe thử Chuông gia đình", bo 22
      - icon `play` 18 dp
  - **Link** "Chuông chùa Trầm, ngân dài" `17,481 · 326×59` · tắt, → 9.1 Thiền · chuẩn bị
    - "Chuông chùa" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trầm, ngân dài" · `LabelLarge` · `Text/Muted`
    - **Button** `299,488 · 44×44` · nhãn "Nghe thử Chuông chùa", bo 22
      - icon `play` 18 dp
  - **Link** "Chuông nhỏ Trong, ngắn" `17,540 · 326×59` · tắt, → 9.1 Thiền · chuẩn bị
    - "Chuông nhỏ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trong, ngắn" · `LabelLarge` · `Text/Muted`
    - **Button** `299,547 · 44×44` · nhãn "Nghe thử Chuông nhỏ", bo 22
      - icon `play` 18 dp
  - **Link** "Khánh Vang cao" `17,599 · 326×59` · tắt, → 9.1 Thiền · chuẩn bị
    - "Khánh" · `BodyLargeSemiBold` · `Text/Primary`
    - "Vang cao" · `LabelLarge` · `Text/Muted`
    - **Button** `299,606 · 44×44` · nhãn "Nghe thử Khánh", bo 22
      - icon `play` 18 dp
  - **Link** "Mõ gỗ Ba tiếng mõ" `17,658 · 326×58` · tắt, → 9.1 Thiền · chuẩn bị
    - "Mõ gỗ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ba tiếng mõ" · `LabelLarge` · `Text/Muted`
    - **Button** `299,665 · 44×44` · nhãn "Nghe thử Mõ gỗ", bo 22
      - icon `play` 18 dp
<!-- /auto -->

<!-- auto:strings 9.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `bell_sound_sheet_thien` | Thiền |
| `bell_sound_sheet_thoi_luong` | THỜI LƯỢNG |
| `bell_sound_sheet_phut` | phút |
| `bell_sound_sheet_chuong_bat_dau` | Chuông bắt đầu |
| `bell_sound_sheet_chuong_gia_dinh` | Chuông gia đình |
| `bell_sound_sheet_chuong_giua_buoi` | Chuông giữa buổi |
| `bell_sound_sheet_moi_n_phut` | Mỗi {n} phút (có dữ liệu) |
| `bell_sound_sheet_chuong_ket_thuc` | Chuông kết thúc |
| `bell_sound_sheet_khanh` | Khánh |
| `bell_sound_sheet_chuan_bi_n_giay` | Chuẩn bị {n} giây (có dữ liệu) |
| `bell_sound_sheet_dem_nguoc_truoc_khi_bat_dau` | Đếm ngược trước khi bắt đầu |
| `bell_sound_sheet_bat_dau` | Bắt đầu |
| `bell_sound_sheet_tieng_chuong_bat_dau` | Tiếng chuông bắt đầu |
| `bell_sound_sheet_cham_nut_tron_de_nghe_thu` | Chạm nút tròn để nghe thử |
| `bell_sound_sheet_xong` | Xong |
| `bell_sound_sheet_am_ngan_vua` | Ấm, ngân vừa |
| `bell_sound_sheet_chuong_chua` | Chuông chùa |
| `bell_sound_sheet_tram_ngan_dai` | Trầm, ngân dài |
| `bell_sound_sheet_chuong_nho` | Chuông nhỏ |
| `bell_sound_sheet_trong_ngan` | Trong, ngắn |
| `bell_sound_sheet_vang_cao` | Vang cao |
| `bell_sound_sheet_mo_go` | Mõ gỗ |
| `bell_sound_sheet_ba_tieng_mo` | Ba tiếng mõ |
<!-- /auto -->

## Màn 9.4 Chuẩn bị (`MeditationPrepareScreen`)

<!-- auto:image 9.4 -->
![9.4 Đếm ngược 10 giây](../design/screens/09.04_MeditationPrepare.png)
<!-- /auto -->

<!-- auto:nav 9.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.1 Thiền · chuẩn bị.
- Đi tới:
  - auto "Hết 10 giây" → 9.5 Đang thiền
  - tap "Huỷ" → 9.1 Thiền · chuẩn bị
  - tap "Bỏ qua" → 9.5 Đang thiền
<!-- /auto -->

Nền đêm. Góc trên: nút X "Huỷ" + "Chuẩn bị"; vòng kính 200 với số giây đếm ngược 10 → 1 (số lớn) + "giây"; "Ngồi thẳng lưng, thả lỏng vai" (tiêu đề 22); "Chuông sẽ vang khi bắt đầu"; nút chữ "Bỏ qua" ở đáy.

- Đếm theo đồng hồ, mỗi giây số đổi (mờ chéo 200 ms; giảm chuyển động: đổi ngay).
- Hết 10 giây hoặc "Bỏ qua": chuông bắt đầu vang (phát trong app), sang 9.5.
- "Huỷ" / back: về 9.1, không ghi gì.

<!-- auto:layout 9.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,28 · 48×48` · nhãn "Huỷ", bo 24, → 9.1 Thiền · chuẩn bị
  - icon `x` 24 dp
- "Chuẩn bị" · `BodyLargeSemiBold` · `Text/Primary`
- "7" · `Number100` · `Primary/Deep`
- "giây" · `BodySmall` · `Text/Muted`
- "Ngồi thẳng lưng, thả lỏng vai" · `HeadlineMedium` · `Text/Primary`
- "Chuông sẽ vang khi bắt đầu" · `BodySmall` · `Text/Muted`
- **Button/Text** `156,720 · 48×48` · → 9.5 Đang thiền
  - "Bỏ qua" · `BodyMediumBold` · `Text/Primary`
<!-- /auto -->

<!-- auto:strings 9.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_prepare_chuan_bi` | Chuẩn bị |
| `meditation_prepare_giay` | giây |
| `meditation_prepare_ngoi_thang_lung_tha_long_vai` | Ngồi thẳng lưng, thả lỏng vai |
| `meditation_prepare_chuong_se_vang_khi_bat_dau` | Chuông sẽ vang khi bắt đầu |
| `meditation_prepare_bo_qua` | Bỏ qua |
<!-- /auto -->

## Màn 9.5 Đang thiền (`MeditationScreen`)

<!-- auto:image 9.5 -->
![9.5 Đang thiền](../design/screens/09.05_Meditation.png)
<!-- /auto -->

<!-- auto:nav 9.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.4 Đếm ngược 10 giây, 9.6 Thiền · tạm dừng, 9.7 Kết thúc buổi thiền.
- Đi tới:
  - auto "Hết giờ" → 9.8 Xong buổi thiền
  - tap "Kết thúc buổi thiền" → 9.7 Kết thúc buổi thiền
  - tap "Tạm dừng" → 9.6 Thiền · tạm dừng
  - tap "Kết thúc" → 9.7 Kết thúc buổi thiền
<!-- /auto -->

**Mục đích.** Thời gian còn lại rõ, không có gì gây phân tâm; chuông kêu đúng cả khi khoá máy (F11).

<!-- auto:layout 9.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,28 · 48×48` · nhãn "Kết thúc buổi thiền", bo 24, → 9.7 Kết thúc buổi thiền
  - icon `x` 24 dp
- "Thiền · 20 phút" · `BodyLargeSemiBold` · `Text/Primary`
- "14:32" · `Number72` · `Primary/Deep`
- "còn lại · nhang đã cháy 5 phút 28 giây" · `BodySmall` · `Text/Muted`
- "Chuông giữa buổi mỗi 5 phút" · `BodySmall` · `Text/Muted`
- **Link** `142,646 · 80×80` · nhãn "Tạm dừng", bo 38, → 9.6 Thiền · tạm dừng
  - icon `pause` 32 dp
- **Button/Text** `149,732 · 61×48` · → 9.7 Kết thúc buổi thiền
  - "Kết thúc" · `BodyMediumBold` · `Primary/Main`
<!-- /auto -->

**Ghi chú bố cục**

- Nền đêm, không thanh tab. Góc trên: X "Kết thúc buổi thiền" + "Thiền · 20 phút".
- Thời gian còn lại `mm:ss` (số rất lớn `Night/Text`); dòng "còn lại · nhang đã cháy 5 phút 28 giây".
- Nhang giữa màn (300 × 360): phần đã cháy tỉ lệ với thời gian đã thiền, đốm lửa `Night/Ember` có quầng, khói (motion-spec mục 13; giảm chuyển động: khói đứng yên, đốm không lập loè).
- Dòng trạng thái "Chuông giữa buổi mỗi 5 phút" (tắt chuông giữa buổi thì "Chuông kết thúc khi hết giờ"); nút tròn kính "Tạm dừng" (icon `pause`); nút chữ "Kết thúc" ở đáy.
- Nền tối dần trong 10 giây đầu (độ sáng của lớp nền giảm 30%, không đổi độ sáng màn hình máy).

**Chuông và đồng hồ** (tech-design mục 10)

- Lúc bắt đầu: `BellManager.scheduleSessionBells(endAt, durationMinutes, intervalMinutes, intervalBellId, endBellId)` (shared-platform quyết định 15) đặt chuông giữa buổi và chuông kết thúc thành thông báo hẹn giờ (báo thức chính xác trên Android), nên vẫn kêu khi khoá máy hay tắt màn hình (PRD F11).
- Khi màn 9.5 đang hiện: app tự phát chuông bằng `SoundManager` đúng mốc, và thông báo của mốc đó không phát tiếng (Android: receiver hỏi `BellManager` màn thiền có đang hiện; iOS: `willPresent` không trả âm thanh) để không kêu hai lần.
- Thời gian còn lại tính từ `activeSession` (giờ thật), không đếm theo vòng lặp trong app; quay lại app (từ nền, mở khoá máy) thì tính lại ngay.
- Không giữ màn hình sáng (người dùng khoá máy khi thiền được; chuông vẫn kêu).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đang thiền | Mặc định | 9.5 |
| Tạm dừng | "Tạm dừng" | 9.6 |
| Hỏi kết thúc | X, "Kết thúc", back | 9.7 |
| Hết giờ | `now ≥ endAt` | Chuông kết thúc, sang 9.8 |
| Hết giờ khi app ở nền / bị tắt | Mở lại sau `endAt` | Vào thẳng 9.8 với đủ thời lượng, ghi buổi |
| Mở lại khi buổi còn chạy | `activeSession` còn, chưa tới `endAt` | Vào thẳng 9.5 (hoặc 9.6 nếu đang tạm dừng) |
| App mở lạnh khi có `activeSession` | `App()` đọc `MeditationPrefs` lúc khởi động | Back stack `[Main(PRACTICE), Meditation]`; đã quá `endAt` thì `[Main(PRACTICE), MeditationDone(planned)]` (như `LaunchTarget`, shared-architecture mục 2.3) |

<!-- auto:actions 9.5 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Kết thúc buổi thiền | IconButton | 48×48 | → 9.7 Kết thúc buổi thiền |
| Tạm dừng | Link | 80×80 | → 9.6 Thiền · tạm dừng |
| Kết thúc | Button/Text | 61×48 | → 9.7 Kết thúc buổi thiền |
<!-- /auto -->

<!-- auto:strings 9.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_thien_n_phut` | Thiền · {n} phút (có dữ liệu) |
| `meditation_con_lai_nhang_da_chay_n_phut_n_gia` | còn lại · nhang đã cháy {n} phút {n} giây (có dữ liệu) |
| `meditation_chuong_giua_buoi_moi_n_phut` | Chuông giữa buổi mỗi {n} phút (có dữ liệu) |
| `meditation_ket_thuc` | Kết thúc |
<!-- /auto -->

<!-- auto:a11y 9.5 -->
- Nhãn trình đọc màn hình: Kết thúc buổi thiền (nút); Tạm dừng (nút); Kết thúc (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Thời gian còn lại đọc mỗi phút (không đọc mỗi giây); nhang là trang trí.

## Màn 9.6 Đang thiền · tạm dừng

<!-- auto:image 9.6 -->
![9.6 Thiền · tạm dừng](../design/screens/09.06_MeditationPaused.png)
<!-- /auto -->

<!-- auto:nav 9.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.5 Đang thiền.
- Đi tới:
  - tap "Kết thúc buổi thiền" → 9.7 Kết thúc buổi thiền
  - tap "Tiếp tục" → 9.5 Đang thiền
  - tap "Kết thúc" → 9.7 Kết thúc buổi thiền
<!-- /auto -->

Cùng `MeditationScreen`. Số và dòng phụ mờ 0,55; dòng phụ "còn lại · đã dừng ở 5 phút 28 giây"; dòng trạng thái "Đã tạm dừng" (`Night/Text` đậm); nút tròn "Tiếp tục" (icon `play`). Tạm dừng thì huỷ chuông đã đặt (`cancelSessionBells`), nhang dừng cháy; tiếp tục thì đặt lại với `endAt` mới.

<!-- auto:layout 9.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,28 · 48×48` · nhãn "Kết thúc buổi thiền", bo 24, → 9.7 Kết thúc buổi thiền
  - icon `x` 24 dp
- "Thiền · 20 phút" · `BodyLargeSemiBold` · `Text/Primary`
- "14:32" · `Number72` · `Primary/Deep`
- "còn lại · đã dừng ở 5 phút 28 giây" · `BodySmall` · `Text/Muted`
- "Đã tạm dừng" · `BodySmallSemiBold` · `Text/Primary`
- **Link** `142,646 · 80×80` · nhãn "Tiếp tục", bo 38, → 9.5 Đang thiền
  - icon `play` 32 dp
- **Button/Text** `149,732 · 61×48` · → 9.7 Kết thúc buổi thiền
  - "Kết thúc" · `BodyMediumBold` · `Primary/Main`
<!-- /auto -->

<!-- auto:strings 9.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_paused_thien_n_phut` | Thiền · {n} phút (có dữ liệu) |
| `meditation_paused_con_lai_da_dung_o_n_phut_n_giay` | còn lại · đã dừng ở {n} phút {n} giây (có dữ liệu) |
| `meditation_paused_da_tam_dung` | Đã tạm dừng |
| `meditation_paused_ket_thuc` | Kết thúc |
<!-- /auto -->

## Màn 9.7 Kết thúc buổi thiền (`EndMeditationConfirmSheet`)

<!-- auto:image 9.7 -->
![9.7 Kết thúc buổi thiền](../design/screens/09.07_EndMeditationSheet.png)
<!-- /auto -->

<!-- auto:nav 9.7 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 9.5 Đang thiền, 9.6 Thiền · tạm dừng.
- Đi tới:
  - tap "Tiếp tục" → 9.5 Đang thiền
  - tap "Kết thúc" → 9.8 Xong buổi thiền
<!-- /auto -->

Theo README quyết định 1, bản vẽ đã đổi từ hộp thoại giữa màn thành `AppConfirmSheet` (lớp phủ đáy, phối màu đêm: nền chuyển `rgba(36, 50, 78, 0.92)` → `rgba(20, 30, 50, 0.94)`, viền `NightTextAlpha18`). Nội dung giữ: "Kết thúc buổi thiền?", "Đã thiền 5 phút 28 giây. Thời gian này vẫn được tính cho hôm nay.", nút chữ "Tiếp tục" (`Night/Text`) và "Kết thúc" (`Night/Ember`). Đồng hồ vẫn chạy khi sheet mở.

| Tương tác | Việc làm |
|---|---|
| "Kết thúc" | Huỷ chuông còn lại, ghi buổi với số phút đã thiền, sang 9.8 |
| "Tiếp tục" / vuốt xuống / back | Đóng sheet, vẫn ở 9.5 |

<!-- auto:layout 9.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,28 · 48×48` · nhãn "Kết thúc buổi thiền", bo 24, → 9.7 Kết thúc buổi thiền
  - icon `x` 24 dp
- "Thiền · 20 phút" · `BodyLargeSemiBold` · `Text/Primary`
- "14:32" · `Number72` · `Primary/Deep`
- "còn lại · nhang đã cháy 5 phút 28 giây" · `BodySmall` · `Text/Muted`
- "Chuông giữa buổi mỗi 5 phút" · `BodySmall` · `Text/Muted`
- **Link** `142,646 · 80×80` · nhãn "Tạm dừng", bo 38, → 9.6 Thiền · tạm dừng
  - icon `pause` 32 dp
- **Button/Text** `149,732 · 61×48` · → 9.7 Kết thúc buổi thiền
  - "Kết thúc" · `BodyMediumBold` · `Primary/Main`
- **ConfirmSheet/Night** `0,580 · 360×220` · nhãn "Kết thúc buổi thiền?", bo 28
  - "Kết thúc buổi thiền?" · `HeadlineSmall` · `Text/Primary`
  - "Đã thiền 5 phút 28 giây. Thời gian này vẫn được tính cho hôm na…" · `BodyMedium` · `Text/Muted`
  - **Button/Text** `207,699 · 59×48` · → 9.5 Đang thiền
    - "Tiếp tục" · `BodyMediumBold` · `Text/Primary`
  - **Button/Text** `282,699 · 61×48` · → 9.8 Xong buổi thiền
    - "Kết thúc" · `BodyMediumBold` · `Accent/Red deep`
<!-- /auto -->

<!-- auto:strings 9.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `end_meditation_sheet_thien_n_phut` | Thiền · {n} phút (có dữ liệu) |
| `end_meditation_sheet_con_lai_nhang_da_chay_n_phut_n_gia` | còn lại · nhang đã cháy {n} phút {n} giây (có dữ liệu) |
| `end_meditation_sheet_chuong_giua_buoi_moi_n_phut` | Chuông giữa buổi mỗi {n} phút (có dữ liệu) |
| `end_meditation_sheet_ket_thuc` | Kết thúc |
| `end_meditation_sheet_ket_thuc_buoi_thien` | Kết thúc buổi thiền? |
| `end_meditation_sheet_da_thien_n_phut_n_giay_thoi_gian_n` | Đã thiền {n} phút {n} giây. Thời gian này vẫn được tính cho hôm nay. (có dữ liệu) |
| `end_meditation_sheet_tiep_tuc` | Tiếp tục |
<!-- /auto -->

## Màn 9.8 Xong buổi thiền (`MeditationDoneScreen`)

<!-- auto:image 9.8 -->
![9.8 Xong buổi thiền](../design/screens/09.08_MeditationDone.png)
<!-- /auto -->

<!-- auto:nav 9.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.5 Đang thiền, 9.7 Kết thúc buổi thiền.
- Đi tới:
  - tap "Xong" → 7.1 Tu tập
<!-- /auto -->

Nền đêm; nhang cháy gần hết; "Đã thiền 20 phút" (tiêu đề 28; kết thúc sớm thì số phút đã thiền, làm tròn xuống, dưới 1 phút ghi "Đã thiền dưới 1 phút"); câu "Hơi thở chậm lại, lòng cũng lắng lại."; "Hôm nay: 20 phút thiền" (tổng trong ngày); nút kính "Xong" → về 7.1 (bỏ màn thiền khỏi back stack). Hoa sen khép (Lottie, motion-spec mục 13.5). Buổi đã ghi vào `RecordPracticeSessionUseCase` (`MEDITATION`) trước khi hiện màn này.

<!-- auto:layout 9.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- "Đã thiền 20 phút" · `DisplayMedium` · `Text/Primary`
- "Hơi thở chậm lại, lòng cũng lắng lại." · `BodyLarge` · `Text/Muted`
- "Hôm nay: 20 phút thiền" · `BodySmall` · `Text/Muted`
- **Button/Primary** `24,700 · 312×54` · bo 16, → 7.1 Tu tập
  - "Xong" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

<!-- auto:strings 9.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `meditation_done_da_thien_n_phut` | Đã thiền {n} phút (có dữ liệu) |
| `meditation_done_hoi_tho_cham_lai_long_cung_lang_la` | Hơi thở chậm lại, lòng cũng lắng lại. |
| `meditation_done_hom_nay_n_phut_thien` | Hôm nay: {n} phút thiền (có dữ liệu) |
| `meditation_done_xong` | Xong |
<!-- /auto -->

## Màn 9.9 Chuông chánh niệm (`MindfulnessBellScreen`)

<!-- auto:image 9.9 -->
![9.9 Chuông chánh niệm](../design/screens/09.09_MindfulnessBell.png)
<!-- /auto -->

<!-- auto:nav 9.9 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.1 Tu tập, 9.10 Quyền báo thức chính xác, 9.11 Thông báo chuông.
- Đi tới:
  - auto "Tới giờ chuông" → 9.11 Thông báo chuông
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Chuông có thể kêu trễ Android chưa cho phép báo thức chính x" → 9.10 Quyền báo thức chính xác
  - tap "Tiếng chuông" → 9.3 Tiếng chuông
<!-- /auto -->

**Mục đích.** Chuông nhắc dừng lại thở theo khoảng cách, trong khung giờ và ngày đã chọn, kêu cả khi tắt màn hình (F11).

<!-- auto:layout 9.9 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuông chánh niệm" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×77` · bo 20
  - icon `hd-bell` 26 dp
  - "Bật chuông" · `BodyXLargeBold` · `Text/Primary`
  - "Chuông kế tiếp lúc 10:30" · `BodySmallSemiBold` · `Primary/Deep`
  - **Switch/On** `275,115 · 52×32` · nhãn "Bật chuông chánh niệm", bật, bo 16
- **Link** "Chuông có thể kêu trễ Android chưa cho phép báo thức chính xác.…" `16,181 · 328×89` · bo 18, → 9.10 Quyền báo thức chính xác
  - icon `info` 24 dp
  - "Chuông có thể kêu trễ" · `BodyMediumBold` · `Text/Primary`
  - "Android chưa cho phép báo thức chính xác. Chạm để bật." · `BodySmall` · `Text/Body`
  - icon `caret-right` 20 dp
- "KHOẢNG CÁCH" · `LabelMediumBold` · `Gold/Text`
- **Chip/Off** `16,314 · 76×40` · bo 14
  - "15 phút" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `100,314 · 76×40` · đang chọn, bo 14
  - "30 phút" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `184,314 · 76×40` · bo 14
  - "45 phút" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `268,314 · 76×40` · bo 14
  - "60 phút" · `BodyMediumMedium` · `Text/Body`
- "KHUNG GIỜ" · `LabelMediumBold` · `Gold/Text`
- **Field/Select** `16,392 · 159×76`
  - "Từ" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "7:00" `16,416 · 159×52` · nhãn "Từ", bo 14
    - icon `sun-horizon` 22 dp
    - "7:00" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-down` 20 dp
- **Field/Select** `185,392 · 159×76`
  - "Đến" · `LabelLargeSemiBold` · `Text/Muted`
  - **Link** "21:00" `185,416 · 159×52` · nhãn "Đến", bo 14
    - icon `moon` 22 dp
    - "21:00" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-down` 20 dp
- "NGÀY TRONG TUẦN" · `LabelMediumBold` · `Gold/Text`
- **Chip/On** `16,512 · 40×40` · đang chọn, bo 14
  - "T2" · `BodySmallBold` · `Primary/Deep`
- **Chip/On** `62,512 · 40×40` · đang chọn, bo 14
  - "T3" · `BodySmallBold` · `Primary/Deep`
- **Chip/On** `108,512 · 40×40` · đang chọn, bo 14
  - "T4" · `BodySmallBold` · `Primary/Deep`
- **Chip/On** `154,512 · 40×40` · đang chọn, bo 14
  - "T5" · `BodySmallBold` · `Primary/Deep`
- **Chip/On** `200,512 · 40×40` · đang chọn, bo 14
  - "T6" · `BodySmallBold` · `Primary/Deep`
- **Chip/On** `246,512 · 40×40` · đang chọn, bo 14
  - "T7" · `BodySmallBold` · `Primary/Deep`
- **Chip/Off** `292,512 · 40×40` · bo 14
  - "CN" · `BodySmallMedium` · `Text/Body`
- **Group** `16,570 · 328×62` · bo 20
  - **Row** `33,573 · 294×56` · nhãn "Tiếng chuông", → 9.3 Tiếng chuông
    - icon `hd-bell` 32 dp
    - "Tiếng chuông" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chuông nhỏ" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
- "Chuông kêu cả khi màn hình tắt, chỉ trong khung giờ đã chọn." · `BodySmall` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy; thanh trên ‹ + "Chuông chánh niệm".
- Thẻ kính: icon `hd-bell`, "Bật chuông", dòng "Chuông kế tiếp lúc 10:30" (`Primary/Deep`; tắt thì "Đang tắt"), công tắc.
- Thẻ cảnh báo nhuộm đỏ (chỉ Android, khi đang bật mà `BellManager.canScheduleExact == false`): icon `info`, "Chuông có thể kêu trễ", "Android chưa cho phép báo thức chính xác. Chạm để bật.", mũi tên → 9.10.
- "KHOẢNG CÁCH": chip 15 / 30 / 45 / 60 phút.
- "KHUNG GIỜ": hai ô "Từ" (icon `sun-horizon`) / "Đến" (icon `moon`), chạm mở sheet `AppTimeWheel` (giờ, phút bước 5) (quyết định 4).
- "NGÀY TRONG TUẦN": 7 chip T2 … CN chọn nhiều.
- Nhóm một hàng "Tiếng chuông" (giá trị tên tiếng) → 9.3.
- Câu cuối `Text/Muted`: "Chuông kêu cả khi màn hình tắt, chỉ trong khung giờ đã chọn."

**Trạng thái và luật**

| Trạng thái / luật | Quy tắc |
|---|---|
| Tắt | Các phần dưới công tắc vẫn chỉnh được (mờ 0,6); không đặt chuông |
| Bật khi chưa có quyền thông báo | Hỏi quyền như 2.8; từ chối thì công tắc về tắt, toast "Cần bật thông báo để chuông kêu" + "Mở cài đặt" |
| Đổi bất kỳ cài đặt | Ghi `MeditationPrefs` ngay, `PlanBellsUseCase` → `BellManager.apply`; dòng "Chuông kế tiếp" tính lại |
| Bỏ chọn ngày cuối cùng | Không cho; toast "Chọn ít nhất một ngày" |
| Khung giờ "Từ" sau "Đến" | Hiểu là qua nửa đêm (vd 21:00–6:00), như bộ tính lịch chuông (shared-data T12) |
| "Tắt hôm nay" (từ thông báo 9.11) | `skipUntil = hôm nay`; dòng "Chuông kế tiếp" là mốc đầu của ngày mai |
| iOS | Chuông lặp theo mốc, tối đa 32 mốc lặp (shared-data, ngân sách 64 thông báo); không có thẻ cảnh báo, không có 9.10 |

<!-- auto:actions 9.9 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 7.1 Tu tập |
| Bật chuông chánh niệm | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
| Chuông có thể kêu trễ Android chưa cho phép báo… | Link | 328×89 | → 9.10 Quyền báo thức chính xác |
| 15 phút | Chip/Off | 76×40 (mở rộng vùng chạm lên 48) | trong màn |
| 30 phút | Chip/On | 76×40 (mở rộng vùng chạm lên 48) | trong màn |
| 45 phút | Chip/Off | 76×40 (mở rộng vùng chạm lên 48) | trong màn |
| 60 phút | Chip/Off | 76×40 (mở rộng vùng chạm lên 48) | trong màn |
| Từ | Link | 159×52 | trong màn |
| Đến | Link | 159×52 | trong màn |
| T2 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| T3 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| T4 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| T5 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| T6 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| T7 | Chip/On | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| CN | Chip/Off | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| Tiếng chuông | Row | 294×56 | → 9.3 Tiếng chuông |
<!-- /auto -->

<!-- auto:strings 9.9 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mindfulness_bell_chuong_chanh_niem` | Chuông chánh niệm |
| `mindfulness_bell_bat_chuong` | Bật chuông |
| `mindfulness_bell_chuong_ke_tiep_luc_n_n` | Chuông kế tiếp lúc {n}:{n} (có dữ liệu) |
| `mindfulness_bell_chuong_co_the_keu_tre` | Chuông có thể kêu trễ |
| `mindfulness_bell_android_chua_cho_phep_bao_thuc_chi` | Android chưa cho phép báo thức chính xác. Chạm để bật. |
| `mindfulness_bell_khoang_cach` | KHOẢNG CÁCH |
| `mindfulness_bell_n_phut` | {n} phút (có dữ liệu) |
| `mindfulness_bell_khung_gio` | KHUNG GIỜ |
| `mindfulness_bell_tu` | Từ |
| `mindfulness_bell_den` | Đến |
| `mindfulness_bell_ngay_trong_tuan` | NGÀY TRONG TUẦN |
| `mindfulness_bell_t2` | T2 |
| `mindfulness_bell_t3` | T3 |
| `mindfulness_bell_t4` | T4 |
| `mindfulness_bell_t5` | T5 |
| `mindfulness_bell_t6` | T6 |
| `mindfulness_bell_t7` | T7 |
| `mindfulness_bell_cn` | CN |
| `mindfulness_bell_tieng_chuong` | Tiếng chuông |
| `mindfulness_bell_chuong_nho` | Chuông nhỏ |
| `mindfulness_bell_chuong_keu_ca_khi_man_hinh_tat_chi` | Chuông kêu cả khi màn hình tắt, chỉ trong khung giờ đã chọn. |
<!-- /auto -->

<!-- auto:a11y 9.9 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Bật chuông chánh niệm (công tắc); Chuông có thể kêu trễ Android chưa cho … (nút); 15 phút (nút); 30 phút (nút); 45 phút (nút); 60 phút (nút); Từ (nút); Đến (nút); T2 (nút); T3 (nút); T4 (nút); T5 (nút); T6 (nút); T7 (nút); CN (nút); Tiếng chuông (nút).
- "Bật chuông chánh niệm" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "15 phút" 76×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "30 phút" 76×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "45 phút" 76×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "60 phút" 76×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T2" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T3" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T4" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T5" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T6" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "T7" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "CN" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 9.10 Báo thức chính xác (`ExactAlarmScreen`, chỉ Android)

<!-- auto:image 9.10 -->
![9.10 Quyền báo thức chính xác](../design/screens/09.10_ExactAlarm.png)
<!-- /auto -->

<!-- auto:nav 9.10 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.9 Chuông chánh niệm.
- Đi tới:
  - tap "Quay lại" → 9.9 Chuông chánh niệm
  - tap "Để sau" → 9.9 Chuông chánh niệm
- Bước của hệ điều hành: Android: mở màn Báo thức và lời nhắc của hệ thống (quyền SCHEDULE_EXACT_ALARM).
<!-- /auto -->

Màn đẩy (chỉ Android, chỉ khi app cần xin quyền báo thức chính xác; tech-design mục 18 việc 6 đã chốt `USE_EXACT_ALARM`, dự phòng `SCHEDULE_EXACT_ALARM`: với `USE_EXACT_ALARM` màn này gần như không hiện, chỉ hiện khi phải dùng quyền dự phòng). Hình triện chuông + thẻ "10:30" (mốc chuông kế tiếp); nhãn "Chỉ trên Android"; "Cho chuông kêu đúng giờ"; câu giải thích có giờ của mốc kế tiếp; thẻ 3 bước ("Chạm Mở cài đặt", "Bật “Cho phép đặt báo thức và lời nhắc”", "Quay lại app"); `AppPrimaryButton` "Mở cài đặt" (`SystemSettingsManager.openExactAlarmSettings()`); nút chữ "Để sau" → về 9.9. Quay lại app (`LifecycleResumeEffect`) mà đã có quyền thì tự về 9.9, toast "Đã bật báo thức chính xác".

<!-- auto:layout 9.10 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 9.9 Chuông chánh niệm
    - icon `caret-left` 24 dp
- **Seal** `115,96 · 96×96` · bo 12
  - icon `bell-ringing` 44 dp
- **Glass** `183,148 · 85×50` · bo 14
  - "10:30" · `Number26` · `Primary/Deep`
- **Badge** "Chỉ trên Android" `117,226 · 125×28` · bo 10
- "Cho chuông kêu đúng giờ" · `HeadlineLarge` · `Text/Primary`
- "Để chuông chánh niệm kêu đúng 10:30, kể cả khi màn hình đang tắ…" · `BodyLarge` · `Text/Body`
- **Glass** `16,393 · 328×162` · bo 18
  - "1" · `Number26` · `Primary/Main`
  - "Chạm Mở cài đặt" · `BodyMediumMedium` · `Text/Primary`
  - "2" · `Number26` · `Primary/Main`
  - "Bật “Cho phép đặt báo thức và lời nhắc”" · `BodyMediumMedium` · `Text/Primary`
  - "3" · `Number26` · `Primary/Main`
  - "Quay lại app" · `BodyMediumMedium` · `Text/Primary`
- **Button/Primary** `16,650 · 328×54` · bo 16
  - icon `gear-six` 22 dp
  - "Mở cài đặt" · `BodyLargeBold` · `Ink/On primary`
- **Button/Text** `156,712 · 48×48` · → 9.9 Chuông chánh niệm
  - "Để sau" · `BodyMediumBold` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 9.10 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `exact_alarm_cho_chuong_keu_dung_gio` | Cho chuông kêu đúng giờ |
| `exact_alarm_de_chuong_chanh_niem_keu_dung_n_n` | Để chuông chánh niệm kêu đúng {n}:{n}, kể cả khi màn hình đang tắt, Android cần quyền Báo thức và lời nhắc. (có dữ liệu) |
| `exact_alarm_cham_mo_cai_dat` | Chạm Mở cài đặt |
| `exact_alarm_bat_cho_phep_dat_bao_thuc_va_loi_n` | Bật “Cho phép đặt báo thức và lời nhắc” |
| `exact_alarm_quay_lai_app` | Quay lại app |
| `exact_alarm_mo_cai_dat` | Mở cài đặt |
| `exact_alarm_de_sau` | Để sau |
<!-- /auto -->

## Màn 9.11 Thông báo chuông chánh niệm (mẫu)

<!-- auto:image 9.11 -->
![9.11 Thông báo chuông](../design/screens/09.11_BellNotification.png)
<!-- /auto -->

<!-- auto:nav 9.11 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 9.9 Chuông chánh niệm.
- Đi tới:
  - tap "Mở chuông chánh niệm" → 9.9 Chuông chánh niệm
<!-- /auto -->

Thông báo của máy, không phải màn của app. Tiêu đề "Chuông chánh niệm · 10:30", nội dung "Dừng lại một chút, thở ba hơi thật chậm.", một nút "Tắt hôm nay". Âm thanh là tiếng chuông đã chọn (âm thanh của thông báo: Android mỗi tiếng chuông một kênh, vì sau khi tạo kênh thì không đổi được âm thanh của kênh ([Android, Create and manage notification channels](https://developer.android.com/develop/ui/views/notifications/channels)); iOS tệp âm thanh < 30 giây, tech-design mục 10). Chạm thông báo → `LaunchTarget.MindfulnessBell` (`[Main(PRACTICE), MindfulnessBell]`, shared-architecture mục 2.3). "Tắt hôm nay" chạy không cần mở app (receiver / action của thông báo) → `skipUntil`, đặt lại lịch chuông.

<!-- auto:layout 9.11 -->
- "6:30" · `LabelLargeSemiBold` · `#FFFFFF` (cố định)
- "10:30" · `System` · `#FFFFFF` (cố định)
- "Thứ Ba, 8 tháng 12" · `System` · `#FFFFFF` (cố định) @0.9
- **Link** "Hoa Đăng · 10:30 Chuông chánh niệm · 10:30 Dừng lại một chút, t…" `16,230 · 328×128` · nhãn "Mở chuông chánh niệm", → 9.9 Chuông chánh niệm
  - **Notification** `16,230 · 328×128` · bo 24
    - **AppMark** `32,244 · 20×20` · bo 5
    - "Hoa Đăng · 10:30" · `System` · `#4A505C` (cố định)
    - "Chuông chánh niệm · 10:30" · `System` · `#171A20` (cố định)
    - "Dừng lại một chút, thở ba hơi thật chậm." · `System` · `#3D424C` (cố định)
    - "Tắt hôm nay" · `System` · `Primary/Main`
<!-- /auto -->

<!-- auto:strings 9.11 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `bell_notification_thu_ba_n_thang_n` | Thứ Ba, {n} tháng {n} (có dữ liệu) |
| `bell_notification_hoa_dang_n_n` | Hoa Đăng · {n}:{n} (có dữ liệu) |
| `bell_notification_chuong_chanh_niem_n_n` | Chuông chánh niệm · {n}:{n} (có dữ liệu) |
| `bell_notification_dung_lai_mot_chut_tho_ba_hoi_that` | Dừng lại một chút, thở ba hơi thật chậm. |
| `bell_notification_tat_hom_nay` | Tắt hôm nay |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | 9.7 là hộp thoại giữa màn | `AppConfirmSheet` phối màu đêm; **vẽ lại 9.7** (đã vẽ lại 28/11/2026) | README quyết định 1 (rule `compose-ui.md`) |
| 2 | Chọn khoảng và tiếng của chuông giữa buổi chưa vẽ | Chạm chữ của hàng mở sheet nhỏ (chip phút + hàng tiếng chuông); công tắc chỉ bật / tắt | user-flow 9.1: mỗi loại chuông chọn tiếng |
| 3 | Khoảng chuông ≥ thời lượng | Không đặt chuông giữa buổi, hàng ghi lý do | Tránh chuông giữa buổi trùng chuông kết thúc |
| 4 | Chọn giờ "Từ / Đến" chưa vẽ | Sheet `AppTimeWheel` | Cùng component giờ của app |
| 5 | Chuông kêu hai lần khi màn thiền đang hiện (app phát + thông báo phát) | Màn đang hiện thì app phát, thông báo im | Đúng tech-design mục 10 (khi tắt màn hình phát bằng âm thanh thông báo) mà không trùng tiếng |
| 6 | Giữ màn hình sáng khi thiền | Không giữ | Người thiền thường khoá máy; chuông vẫn kêu nhờ thông báo hẹn giờ |
