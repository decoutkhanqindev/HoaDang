# Luồng 7. Tu tập: gõ mõ, chuông, chuỗi hạt (F09)

| Mục | Nội dung |
|---|---|
| Màn | 7.1–7.11 ([user-flow](../design/user-flow.md) mục 7) |
| Module | `feature:practice` |
| Destination | `PracticeDestination` (tab `PRACTICE`), `InstrumentDestination`, `MalaDestination`; sheet 7.4, 7.5, 7.10, 7.11 là state của màn chứa nó |
| Logic, State / Intent / Effect, test | [`features/F09-go-mo-chuoi-hat.md`](../features/F09-go-mo-chuoi-hat.md) |
| Dùng chung | `AppTopBar`, `AppIconButton`, `AppGlass`, `AppSectionLabel`, `AppValueRow`, `AppSegmentedTabs`, `AppSecondaryButton`, `AppPrimaryButton`, `AppTextButton`, `AppSheet`, `AppConfirmSheet`, `AppChip`, `AppSwitchRow`, `AppSliderRow`, `AppSlider`, `AppOptionRow`, `AppSeal`, `AppTextField`, `AppToastHost`; riêng module: `PracticeCard` (chỉ 7.1), `BeadsRing` (chỉ `InstrumentScreen`), `MalaString` (chỉ `MalaScreen`) |
| Chuyển động, rung, tiếng | [motion-spec](../design/motion-spec.md) mục 3 (rung), 7 (chuỗi hạt), 8 (phản hồi chạm), 13 (chuyển động vật lý: mõ, chuông, hạt); tech-design mục 12 (âm thanh: `SoundPool` / `AVAudioPlayer`, trộn với app khác, mục tiêu trễ) |
| Dữ liệu | `ObserveTodayPracticeUseCase`, `RecordPracticeSessionUseCase`, `ObserveInProgressUseCase` (bài đọc dở); `DataStoreManager` (`PracticePrefs`, `MeditationPrefs`), `SoundManager`, `HapticManager`, `MotionManager`, `ScreenAwakeManager` |
| Dữ liệu mẫu | Hôm nay đã gõ 54 lần, tổng cộng 12.480 lần, mục tiêu 108; chuỗi hạt đang ở hạt 42 / 108, vòng 2, hôm nay 258 hạt, 14 phút; đang đọc dở Kinh A Di Đà phần 5/7; chuông chánh niệm bật, mỗi 30 phút, 7:00–21:00 |

## Màn 7.1 Tu tập (`PracticeScreen`)

<!-- auto:image 7.1 -->
![7.1 Tu tập](../design/screens/07.01_Practice.png)
<!-- /auto -->

<!-- auto:nav 7.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống, 5.1 Dịp lễ, 5.4 Văn khấn, 7.1 Tu tập, 7.2 Gõ mõ, 7.3 Gõ mõ · tự gõ, 7.6 Gõ mõ · đạt mục tiêu, 7.7 Chuỗi hạt, 7.8 Chuỗi hạt · tròn chuỗi, 7.9 Chuỗi hạt · tạm dừng, 8.1 Tủ kinh, 9.1 Thiền · chuẩn bị, 9.8 Xong buổi thiền, 9.9 Chuông chánh niệm.
- Đi tới:
  - tap "Chuỗi hạt" → 7.9 Chuỗi hạt · tạm dừng
  - tap "Kinh A Di Đà" → 6.7 Màn đọc · tiếp tục
  - tap "Gõ mõ" → 7.2 Gõ mõ
  - tap "Chuỗi hạt" → 7.7 Chuỗi hạt
  - tap "Tủ kinh" → 8.1 Tủ kinh
  - tap "Thiền" → 9.1 Thiền · chuẩn bị
  - tap "Chuông chánh niệm" → 9.9 Chuông chánh niệm
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Lối vào các việc tu tập, có trạng thái hôm nay và việc đang làm dở (F09, F10, F11).

<!-- auto:layout 7.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Tu tập" · `HeadlineLarge` · `Text/Primary`
- "Đang làm dở" · `TitleLarge` · `Text/Primary`
- **Group** `16,127 · 328×146` · bo 20
  - **Row** `33,130 · 294×80` · nhãn "Chuỗi hạt", → 7.9 Chuỗi hạt · tạm dừng
    - icon `hd-mala` 32 dp
    - "Chuỗi hạt" · `BodyLargeSemiBold` · `Text/Primary`
    - "Hạt 42/108 · vòng 2 · đang tạm dừng" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,210 · 294×60` · nhãn "Kinh A Di Đà", → 6.7 Màn đọc · tiếp tục
    - icon `hd-sutra` 32 dp
    - "Kinh A Di Đà" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đang đọc phần 5/7" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- **PracticeCard** `16,291 · 159×132` · nhãn "Gõ mõ", bo 18, → 7.2 Gõ mõ
  - icon `hd-mo` 52 dp
  - "Gõ mõ" · `BodyLargeBold` · `Text/Primary`
  - "Hôm nay 54 lần" · `LabelLarge` · `Text/Muted`
- **PracticeCard** `185,291 · 159×132` · nhãn "Chuỗi hạt", bo 18, → 7.7 Chuỗi hạt
  - icon `hd-mala` 52 dp
  - "Chuỗi hạt" · `BodyLargeBold` · `Text/Primary`
  - "Hôm nay 258 hạt" · `LabelLarge` · `Text/Muted`
- **PracticeCard** `16,433 · 159×132` · nhãn "Tủ kinh", bo 18, → 8.1 Tủ kinh
  - icon `hd-sutra` 52 dp
  - "Tủ kinh" · `BodyLargeBold` · `Text/Primary`
  - "14 bài, chạy offline" · `LabelLarge` · `Text/Muted`
- **PracticeCard** `185,433 · 159×132` · nhãn "Thiền", bo 18, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 52 dp
  - "Thiền" · `BodyLargeBold` · `Text/Primary`
  - "Hẹn giờ có chuông" · `LabelLarge` · `Text/Muted`
- **PracticeCard** `16,575 · 328×82` · nhãn "Chuông chánh niệm", bo 18, → 9.9 Chuông chánh niệm
  - icon `hd-bell` 52 dp
  - "Chuông chánh niệm" · `BodyLargeBold` · `Text/Primary`
  - "Đang bật · mỗi 30 phút, 7:00–21:00" · `LabelLarge` · `Text/Muted`
- **BottomNav/Tu tập** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `93,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `176,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `262,717 · 85×58` · nhãn "Tu tập", bo 18, → 7.1 Tu tập
    - icon `hd-practice` 32 dp
    - "Tu tập" · `LabelLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú bố cục**

- Như 2.1: cuộn dọc, thanh trên "Tu tập" ghim, thanh tab nổi ghim đáy, đệm đáy 104 dp.
- "Đang làm dở": nhóm hàng (chuỗi hạt đang tạm dừng: icon tràng hạt, "Chuỗi hạt", "Hạt 42/108 · vòng 2 · đang tạm dừng"; bài đang đọc dở: icon `hd-sutra`, tên bài, "Đang đọc phần 5/7"). Không có việc dở thì ẩn cả mục.
- Lưới 2 cột cách 10: `PracticeCard` (bản v2: thẻ giấy bo 18, icon màu 52, tên `BodyLargeBold`, trạng thái `LabelLarge` `Text/Muted`; bỏ viền đỏ trên và lỗ treo của bản 14): Gõ mõ ("Hôm nay 54 lần"), Chuỗi hạt ("Hôm nay 258 hạt"), Tủ kinh ("14 bài, chạy offline"), Thiền ("Hẹn giờ có chuông"); Chuông chánh niệm chiếm cả hàng, xếp ngang cao 82 (icon trái, chữ phải; "Đang bật · mỗi 30 phút, 7:00–21:00" / "Đang tắt").

**Trạng thái và dữ liệu**

| Phần | Nguồn | Quy tắc |
|---|---|---|
| Chuỗi hạt dở | `PracticePrefs.isMalaInProgress`, `currentBead`, `currentRound`, `beadsPerRound` | Hiện khi `isMalaInProgress` |
| Bài đọc dở | `ObserveInProgressUseCase` (`reading_state` có vị trí, kinh) | Bài mở gần nhất, tối đa 1 |
| Gõ mõ | `PracticePrefs.todayCount` | "Hôm nay {n} lần"; 0 lần: "Chạm để gõ" |
| Chuỗi hạt | `ObserveTodayPracticeUseCase` (hạt hôm nay) | "Hôm nay {n} hạt"; 0: "Lần hạt, đếm theo vòng" |
| Tủ kinh | Số bài trong gói | "{n} bài, chạy offline" |
| Thiền | Cố định | "Hẹn giờ có chuông" |
| Chuông chánh niệm | `MeditationPrefs` | Bật: "Đang bật · mỗi {n} phút, {giờ}–{giờ}"; tắt: "Đang tắt" |

| Tương tác | Việc làm |
|---|---|
| Hàng chuỗi hạt dở | `navigateTo(MalaDestination)` (mở thẳng 7.9) |
| Hàng bài đọc dở | `navigateTo(ReaderDestination("sutra", id))` (6.7) |
| Gõ mõ / Chuỗi hạt / Tủ kinh / Thiền / Chuông chánh niệm | `InstrumentDestination` / `MalaDestination` / `SutrasDestination` / `MeditationSetupDestination` / `MindfulnessBellDestination` |

<!-- auto:actions 7.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Chuỗi hạt | Row | 294×80 | → 7.9 Chuỗi hạt · tạm dừng |
| Kinh A Di Đà | Row | 294×60 | → 6.7 Màn đọc · tiếp tục |
| Gõ mõ | PracticeCard | 159×132 | → 7.2 Gõ mõ |
| Chuỗi hạt | PracticeCard | 159×132 | → 7.7 Chuỗi hạt |
| Tủ kinh | PracticeCard | 159×132 | → 8.1 Tủ kinh |
| Thiền | PracticeCard | 159×132 | → 9.1 Thiền · chuẩn bị |
| Chuông chánh niệm | PracticeCard | 328×82 | → 9.9 Chuông chánh niệm |
| Hôm nay | Link | 83×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 85×58 | → 7.1 Tu tập |
<!-- /auto -->

<!-- auto:strings 7.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `practice_tu_tap` | Tu tập |
| `practice_dang_lam_do` | Đang làm dở |
| `practice_chuoi_hat` | Chuỗi hạt |
| `practice_hat_n_n_vong_n_dang_tam_dung` | Hạt {n}/{n} · vòng {n} · đang tạm dừng (có dữ liệu) |
| `practice_kinh_a_di_da` | Kinh A Di Đà |
| `practice_dang_doc_phan_n_n` | Đang đọc phần {n}/{n} (có dữ liệu) |
| `practice_go_mo` | Gõ mõ |
| `practice_hom_nay_n_lan` | Hôm nay {n} lần (có dữ liệu) |
| `practice_hom_nay_n_hat` | Hôm nay {n} hạt (có dữ liệu) |
| `practice_tu_kinh` | Tủ kinh |
| `practice_n_bai_chay_offline` | {n} bài, chạy offline (có dữ liệu) |
| `practice_thien` | Thiền |
| `practice_hen_gio_co_chuong` | Hẹn giờ có chuông |
| `practice_chuong_chanh_niem` | Chuông chánh niệm |
| `practice_dang_bat_moi_n_phut_n_n_n_n` | Đang bật · mỗi {n} phút, {n}:{n}–{n}:{n} (có dữ liệu) |
| `practice_hom_nay` | Hôm nay |
| `practice_lich` | Lịch |
| `practice_le_viet` | Lễ Việt |
<!-- /auto -->

<!-- auto:a11y 7.1 -->
- Nhãn trình đọc màn hình: Chuỗi hạt (nút); Kinh A Di Đà (nút); Gõ mõ (nút); Chuỗi hạt (nút); Tủ kinh (nút); Thiền (nút); Chuông chánh niệm (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 7.2 Gõ mõ (`InstrumentScreen`)

<!-- auto:image 7.2 -->
![7.2 Gõ mõ](../design/screens/07.02_Instrument.png)
<!-- /auto -->

<!-- auto:nav 7.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 7.1 Tu tập, 7.3 Gõ mõ · tự gõ, 7.4 Chọn tiếng pháp khí, 7.5 Mục tiêu, 7.6 Gõ mõ · đạt mục tiêu.
- Đi tới:
  - auto "Gõ đủ mục tiêu" → 7.6 Gõ mõ · đạt mục tiêu
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Chọn tiếng" → 7.4 Chọn tiếng pháp khí
  - tap "Mục tiêu" → 7.5 Mục tiêu
  - tap "Tự gõ" → 7.3 Gõ mõ · tự gõ
<!-- /auto -->

**Mục đích.** Gõ mõ, thỉnh chuông, gõ khánh bằng cách chạm, đếm số lần, báo khi đủ mục tiêu (F09).

<!-- auto:layout 7.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Gõ mõ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chọn tiếng", bo 24, → 7.4 Chọn tiếng pháp khí
    - icon `speaker-high` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Mục tiêu", bo 24, → 7.5 Mục tiêu
    - icon `target` 24 dp
- "54" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Hôm nay · tổng cộng 12.480 lần" · `BodySmallMedium` · `Text/Muted`
- **BeadsRing** `30,196 · 300×300`
- **Button** `80,246 · 200×200` · nhãn "Gõ mõ"
- "Chạm vào mõ để gõ · mỗi hạt là một lần" · `BodySmallMedium` · `Text/Muted`
- **GlassTabs** `16,546 · 328×50` · bo 20
  - "Mõ gỗ" · `BodyLargeBold` · `Primary/Deep`
  - "Chuông" · `BodyLargeMedium` · `Text/Muted`
  - "Khánh" · `BodyLargeMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.3 Gõ mõ · tự gõ
  - icon `play` 22 dp
  - "Tự gõ" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy, không cuộn (nội dung vừa khung 800; cỡ chữ lớn thì cuộn được). Thanh trên: ‹, tên theo pháp khí ("Gõ mõ", "Thỉnh chuông", "Gõ khánh"; quyết định 1), icon loa "Chọn tiếng" → 7.4, icon đích "Mục tiêu" → 7.5.
- Số lần hôm nay (số lớn `Primary/Deep`) + "/ 108"; dòng "Hôm nay · tổng cộng 12.480 lần".
- `BeadsRing` đường kính 300 quanh pháp khí: số chấm = mục tiêu nếu ≤ 108, còn lại 108 chấm (mỗi chấm một phần bằng nhau của mục tiêu); chấm đã đủ `Primary/Main` đặc, chưa đủ vòng trắng viền; chấm đỏ đánh dấu điểm bắt đầu ở đỉnh. Đủ mục tiêu thì vòng đầy.
- Pháp khí 200 × 200 ở giữa vòng (mõ gỗ, chuông, khánh; hình vẽ ở `design/assets.md`), cả khối là một nút.
- Dòng nhắc "Chạm vào mõ để gõ · mỗi hạt là một lần" (mục tiêu > 108 thì bỏ "· mỗi hạt là một lần"). Đang ở chuông: "Chạm vào chuông để thỉnh…"; khánh: "Chạm vào khánh để gõ…" (bản vẽ chỉ vẽ mõ, thêm 26/12/2026).
- `AppSegmentedTabs` "Mõ gỗ / Chuông / Khánh" đổi pháp khí ngay trên màn.
- Hai nút kính cao 54: "Tự gõ" (icon `play`) → 7.3; "Đặt lại" (icon `arrow-counter-clockwise`, chữ `Text/Muted`).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đang gõ tay | Mặc định | Như 7.2 |
| Tự gõ | Bấm "Tự gõ" | 7.3 |
| Đủ mục tiêu | `todayCount` vừa chạm mục tiêu | 7.6 |
| Tắt tiếng | `PracticePrefs.isMuted` | Icon loa có gạch; vẫn rung và hình |
| Qua ngày mới khi đang mở | 0:00 | `todayCount` về 0, tổng cộng giữ |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Chạm pháp khí | `todayCount + 1`, `allTimeCount + 1` | Tiếng, rung `haptic.tick`, hoạt ảnh gõ (motion-spec mục 8 và 13: mõ nén 4% rồi nảy, vòng sóng; chuông lắc theo con lắc) trong cùng một khung hình; chấm kế tiếp sáng lên |
| Chạm hai ngón cùng lúc | Tính 1 lần | |
| Gõ dồn nhanh hơn 120 ms một lần | Vẫn đếm đủ; mỗi tiếng sau nhỏ hơn tiếng trước 6%, không dưới 70% (motion-spec mục 13) | |
| Tab pháp khí | Đổi pháp khí, tiếng theo `soundIdByInstrument` | Pháp khí mờ chéo, `haptic.toggle` |
| "Tự gõ" | 7.3 | |
| "Đặt lại" | `todayCount = 0` (tổng cộng giữ); đã gõ > 10 lần thì hỏi trước bằng `AppConfirmSheet` "Đặt lại số lần hôm nay?" (quyết định 2) | Số về 0, vòng trống dần (`motion.base`) |
| Loa / Mục tiêu | 7.4 / 7.5 | Sheet |

<!-- auto:actions 7.2 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 7.1 Tu tập |
| Chọn tiếng | IconButton | 48×48 | → 7.4 Chọn tiếng pháp khí |
| Mục tiêu | IconButton | 48×48 | → 7.5 Mục tiêu |
| Gõ mõ | Button | 200×200 | trong màn |
| Tự gõ | Button/Secondary | 156×54 | → 7.3 Gõ mõ · tự gõ |
| Đặt lại | Button/Secondary | 162×54 | trong màn |
<!-- /auto -->

<!-- auto:strings 7.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `instrument_go_mo` | Gõ mõ |
| `instrument_hom_nay_tong_cong_n_lan` | Hôm nay · tổng cộng {n} lần (có dữ liệu) |
| `instrument_cham_vao_mo_de_go_moi_hat_la_mot_l` | Chạm vào mõ để gõ · mỗi hạt là một lần |
| `instrument_mo_go` | Mõ gỗ |
| `instrument_chuong` | Chuông |
| `instrument_khanh` | Khánh |
| `instrument_tu_go` | Tự gõ |
| `instrument_dat_lai` | Đặt lại |
<!-- /auto -->

<!-- auto:a11y 7.2 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Chọn tiếng (nút); Mục tiêu (nút); Gõ mõ (nút); Tự gõ (nút); Đặt lại (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Pháp khí là một nút "Gõ mõ" / "Thỉnh chuông" / "Gõ khánh"; mỗi 10 lần và khi đủ mục tiêu thì đọc số đếm (`liveRegion` lịch sự), không đọc mỗi lần gõ.

## Màn 7.3 Gõ mõ · tự gõ

<!-- auto:image 7.3 -->
![7.3 Gõ mõ · tự gõ](../design/screens/07.03_InstrumentAuto.png)
<!-- /auto -->

<!-- auto:nav 7.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.2 Gõ mõ.
- Đi tới:
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Chọn tiếng" → 7.4 Chọn tiếng pháp khí
  - tap "Mục tiêu" → 7.5 Mục tiêu
  - tap "Dừng tự gõ" → 7.2 Gõ mõ
<!-- /auto -->

Cùng `InstrumentScreen`, đang tự gõ. Khác 7.2: dòng nhắc "Đang tự gõ · chỉ gõ khi màn hình đang mở"; thay hai nút bằng thẻ kính "NHỊP TỰ GÕ" + "60 lần mỗi phút" (`Primary/Deep`), `AppSlider` 30–180 lần mỗi phút bước 5 (nhãn "Rất chậm" / "Rất nhanh"), và `AppPrimaryButton` "Dừng tự gõ" (icon `pause`, cao 50).

- Mỗi nhịp như một lần chạm (đếm, tiếng, hoạt ảnh có pha giơ dùi 120 ms trước nhịp; motion-spec mục 13); không rung mỗi nhịp để đỡ mỏi tay (quyết định 3).
- Đổi nhịp có tác dụng từ nhịp kế tiếp; lưu `autoTempo`.
- Màn hình giữ sáng khi đang tự gõ; app vào nền hay màn hình tắt thì dừng tự gõ, về 7.2 (bản 1, PRD F09).
- Chạm pháp khí khi đang tự gõ: vẫn đếm như gõ tay.
- Đủ mục tiêu khi đang tự gõ: vẫn gõ tiếp, hiện thẻ 7.6 phía trên thẻ nhịp.

<!-- auto:layout 7.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Gõ mõ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chọn tiếng", bo 24, → 7.4 Chọn tiếng pháp khí
    - icon `speaker-high` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Mục tiêu", bo 24, → 7.5 Mục tiêu
    - icon `target` 24 dp
- "61" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Hôm nay · tổng cộng 12.480 lần" · `BodySmallMedium` · `Text/Muted`
- **BeadsRing** `30,196 · 300×300`
- **Button** `80,246 · 200×200` · nhãn "Gõ mõ"
- "Đang tự gõ · chỉ gõ khi màn hình đang mở" · `BodySmallMedium` · `Text/Muted`
- **GlassTabs** `16,546 · 328×50` · bo 20
  - "Mõ gỗ" · `BodyLargeBold` · `Primary/Deep`
  - "Chuông" · `BodyLargeMedium` · `Text/Muted`
  - "Khánh" · `BodyLargeMedium` · `Text/Muted`
- **Glass** `16,626 · 328×103` · bo 18
  - "NHỊP TỰ GÕ" · `LabelMediumBold` · `Gold/Text`
  - "60 lần mỗi phút" · `BodySmallBold` · `Primary/Deep`
  - **Slider** `31,669 · 296×26` · nhãn "Nhịp tự gõ"
  - "Rất chậm" · `LabelMedium` · `Text/Muted`
  - "Rất nhanh" · `LabelMedium` · `Text/Muted`
- **Button/Primary** `16,739 · 328×50` · bo 16, → 7.2 Gõ mõ
  - icon `pause` 22 dp
  - "Dừng tự gõ" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

<!-- auto:strings 7.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `instrument_auto_go_mo` | Gõ mõ |
| `instrument_auto_hom_nay_tong_cong_n_lan` | Hôm nay · tổng cộng {n} lần (có dữ liệu) |
| `instrument_auto_dang_tu_go_chi_go_khi_man_hinh_dan` | Đang tự gõ · chỉ gõ khi màn hình đang mở |
| `instrument_auto_mo_go` | Mõ gỗ |
| `instrument_auto_chuong` | Chuông |
| `instrument_auto_khanh` | Khánh |
| `instrument_auto_nhip_tu_go` | NHỊP TỰ GÕ |
| `instrument_auto_n_lan_moi_phut` | {n} lần mỗi phút (có dữ liệu) |
| `instrument_auto_rat_cham` | Rất chậm |
| `instrument_auto_rat_nhanh` | Rất nhanh |
| `instrument_auto_dung_tu_go` | Dừng tự gõ |
<!-- /auto -->

## Màn 7.4 Chọn tiếng (`InstrumentPickerSheet`)

<!-- auto:image 7.4 -->
![7.4 Chọn tiếng pháp khí](../design/screens/07.04_InstrumentPickerSheet.png)
<!-- /auto -->

<!-- auto:nav 7.4 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 7.2 Gõ mõ, 7.3 Gõ mõ · tự gõ, 7.6 Gõ mõ · đạt mục tiêu.
- Đi tới:
  - tap "Xong" → 7.2 Gõ mõ
<!-- /auto -->

`AppSheet` cao 640. Đầu sheet "Chọn tiếng" + "Xong"; `AppSegmentedTabs` "Mõ / Chuông / Khánh" (mở ở pháp khí đang dùng); danh sách tiếng của pháp khí đó (mõ: "Mõ gỗ nhỏ · Tiếng gọn, vang ngắn", "Mõ gỗ lớn · Trầm, vang dài", "Mõ tre · Tiếng khô, nhẹ"; chuông 3 tiếng, khánh 1 tiếng, tên và mô tả từ tệp âm thanh của gói), mỗi hàng chọn một (`AppOptionRow`) + nút tròn 44 "Nghe thử {tên}"; nhóm: `AppSliderRow` "Âm lượng pháp khí", `AppSwitchRow` "Tắt tiếng" ("Chỉ còn rung và hình; không đổi âm lượng của máy"), `AppSwitchRow` "Vẫn kêu khi gạt im lặng" chỉ hiện trên iOS, không có dòng phụ (bản vẽ là bản Android nên không có dòng này; quyết định 7).

- Chọn tiếng: ghi `soundIdByInstrument[pháp khí]`, phát thử tiếng đó một lần.
- Kéo âm lượng: phát thử khi thả tay; âm lượng này nhân với âm lượng của máy (PRD F09: âm lượng tổng theo phím của máy).
- Đổi tab trong sheet không đổi pháp khí đang gõ trên màn (chỉ để chọn tiếng cho pháp khí đó).

<!-- auto:layout 7.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Gõ mõ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chọn tiếng", bo 24, → 7.4 Chọn tiếng pháp khí
    - icon `speaker-high` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Mục tiêu", bo 24, → 7.5 Mục tiêu
    - icon `target` 24 dp
- "54" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Hôm nay · tổng cộng 12.480 lần" · `BodySmallMedium` · `Text/Muted`
- **BeadsRing** `30,196 · 300×300`
- **Button** `80,246 · 200×200` · nhãn "Gõ mõ"
- "Chạm vào mõ để gõ · mỗi hạt là một lần" · `BodySmallMedium` · `Text/Muted`
- **GlassTabs** `16,546 · 328×50` · bo 20
  - "Mõ gỗ" · `BodyLargeBold` · `Primary/Deep`
  - "Chuông" · `BodyLargeMedium` · `Text/Muted`
  - "Khánh" · `BodyLargeMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.3 Gõ mõ · tự gõ
  - icon `play` 22 dp
  - "Tự gõ" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
- **Sheet** `0,160 · 360×640` · bo 28
  - "Chọn tiếng" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,188 · 37×48` · → 7.2 Gõ mõ
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **GlassTabs** `17,242 · 328×50` · bo 20
    - "Mõ" · `BodyLargeBold` · `Primary/Deep`
    - "Chuông" · `BodyLargeMedium` · `Text/Muted`
    - "Khánh" · `BodyLargeMedium` · `Text/Muted`
  - **Button** "Mõ gỗ nhỏ Tiếng gọn, vang ngắn" `17,300 · 326×59` · bật
    - "Mõ gỗ nhỏ" · `BodyLargeBold` · `Primary/Deep`
    - "Tiếng gọn, vang ngắn" · `LabelLarge` · `Text/Muted`
    - **Button** `299,307 · 44×44` · nhãn "Nghe thử Mõ gỗ nhỏ", bo 22
      - icon `play` 18 dp
  - **Button** "Mõ gỗ lớn Trầm, vang dài" `17,359 · 326×59` · tắt
    - "Mõ gỗ lớn" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trầm, vang dài" · `LabelLarge` · `Text/Muted`
    - **Button** `299,366 · 44×44` · nhãn "Nghe thử Mõ gỗ lớn", bo 22
      - icon `play` 18 dp
  - **Button** "Mõ tre Tiếng khô, nhẹ" `17,418 · 326×58` · tắt
    - "Mõ tre" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tiếng khô, nhẹ" · `LabelLarge` · `Text/Muted`
    - **Button** `299,425 · 44×44` · nhãn "Nghe thử Mõ tre", bo 22
      - icon `play` 18 dp
  - **Group** `17,488 · 326×176` · bo 20
    - **VolumeRow** `34,491 · 292×71`
      - "Âm lượng pháp khí" · `BodyMediumSemiBold` · `Text/Primary`
      - icon `speaker-low` 22 dp
      - **Slider** `66,526 · 228×26` · nhãn "Âm lượng pháp khí"
      - icon `speaker-high` 22 dp
    - **Row** `34,563 · 292×98`
      - **Medal** `34,596 · 32×32` · bo 50%
        - icon `speaker-slash` 17 dp
      - "Tắt tiếng" · `BodyLargeSemiBold` · `Text/Primary`
      - "Chỉ còn rung và hình; không đổi âm lượng của máy" · `BodySmall` · `Text/Muted`
      - **Switch/Off** `274,596 · 52×32` · nhãn "Tắt tiếng pháp khí", tắt, bo 16
<!-- /auto -->

<!-- auto:strings 7.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `instrument_picker_sheet_go_mo` | Gõ mõ |
| `instrument_picker_sheet_hom_nay_tong_cong_n_lan` | Hôm nay · tổng cộng {n} lần (có dữ liệu) |
| `instrument_picker_sheet_cham_vao_mo_de_go_moi_hat_la_mot_l` | Chạm vào mõ để gõ · mỗi hạt là một lần |
| `instrument_picker_sheet_mo_go` | Mõ gỗ |
| `instrument_picker_sheet_chuong` | Chuông |
| `instrument_picker_sheet_khanh` | Khánh |
| `instrument_picker_sheet_tu_go` | Tự gõ |
| `instrument_picker_sheet_dat_lai` | Đặt lại |
| `instrument_picker_sheet_chon_tieng` | Chọn tiếng |
| `instrument_picker_sheet_xong` | Xong |
| `instrument_picker_sheet_mo` | Mõ |
| `instrument_picker_sheet_mo_go_nho` | Mõ gỗ nhỏ |
| `instrument_picker_sheet_tieng_gon_vang_ngan` | Tiếng gọn, vang ngắn |
| `instrument_picker_sheet_mo_go_lon` | Mõ gỗ lớn |
| `instrument_picker_sheet_tram_vang_dai` | Trầm, vang dài |
| `instrument_picker_sheet_mo_tre` | Mõ tre |
| `instrument_picker_sheet_tieng_kho_nhe` | Tiếng khô, nhẹ |
| `instrument_picker_sheet_am_luong_phap_khi` | Âm lượng pháp khí |
| `instrument_picker_sheet_tat_tieng` | Tắt tiếng |
| `instrument_picker_sheet_chi_con_rung_va_hinh_khong_doi_am` | Chỉ còn rung và hình; không đổi âm lượng của máy |
<!-- /auto -->

## Màn 7.5 Mục tiêu (`GoalSheet`)

<!-- auto:image 7.5 -->
![7.5 Mục tiêu](../design/screens/07.05_GoalSheet.png)
<!-- /auto -->

<!-- auto:nav 7.5 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 7.2 Gõ mõ, 7.3 Gõ mõ · tự gõ, 7.6 Gõ mõ · đạt mục tiêu.
- Đi tới:
  - tap "Xong" → 7.2 Gõ mõ
  - tap "21" → 7.2 Gõ mõ
  - tap "54" → 7.2 Gõ mõ
  - tap "108" → 7.2 Gõ mõ
  - tap "1080" → 7.2 Gõ mõ
<!-- /auto -->

`AppSheet` cao 270. "Mục tiêu mỗi lần" + "Xong"; chip 21 / 54 / 108 / 1080 / "Tuỳ chỉnh"; câu "Đủ mục tiêu thì rung một hồi dài và hiện lời nhắc nhẹ. Đếm vẫn chạy tiếp nếu bạn gõ thêm." Chọn "Tuỳ chỉnh" thì hiện `AppTextField` số (1–9 999) ngay dưới hàng chip, bàn phím số (quyết định 4). "Xong" ghi `goal`; số lần hôm nay đã vượt mục tiêu mới thì không báo lại.

<!-- auto:layout 7.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Gõ mõ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chọn tiếng", bo 24, → 7.4 Chọn tiếng pháp khí
    - icon `speaker-high` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Mục tiêu", bo 24, → 7.5 Mục tiêu
    - icon `target` 24 dp
- "54" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Hôm nay · tổng cộng 12.480 lần" · `BodySmallMedium` · `Text/Muted`
- **BeadsRing** `30,196 · 300×300`
- **Button** `80,246 · 200×200` · nhãn "Gõ mõ"
- "Chạm vào mõ để gõ · mỗi hạt là một lần" · `BodySmallMedium` · `Text/Muted`
- **GlassTabs** `16,546 · 328×50` · bo 20
  - "Mõ gỗ" · `BodyLargeBold` · `Primary/Deep`
  - "Chuông" · `BodyLargeMedium` · `Text/Muted`
  - "Khánh" · `BodyLargeMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.3 Gõ mõ · tự gõ
  - icon `play` 22 dp
  - "Tự gõ" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
- **Sheet** `0,530 · 360×270` · bo 28
  - "Mục tiêu mỗi lần" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,558 · 37×48` · → 7.2 Gõ mõ
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Chip/Off** `17,616 · 54×40` · bo 14, → 7.2 Gõ mõ
    - "21" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `77,616 · 54×40` · bo 14, → 7.2 Gõ mõ
    - "54" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `137,616 · 54×40` · đang chọn, bo 14, → 7.2 Gõ mõ
    - "108" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `197,616 · 54×40` · bo 14, → 7.2 Gõ mõ
    - "1080" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `257,616 · 86×40` · bo 14
    - "Tuỳ chỉnh" · `BodyMediumMedium` · `Text/Body`
  - "Đủ mục tiêu thì rung một hồi dài và hiện lời nhắc nhẹ. Đếm vẫn …" · `BodySmall` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 7.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `goal_sheet_go_mo` | Gõ mõ |
| `goal_sheet_hom_nay_tong_cong_n_lan` | Hôm nay · tổng cộng {n} lần (có dữ liệu) |
| `goal_sheet_cham_vao_mo_de_go_moi_hat_la_mot_l` | Chạm vào mõ để gõ · mỗi hạt là một lần |
| `goal_sheet_mo_go` | Mõ gỗ |
| `goal_sheet_chuong` | Chuông |
| `goal_sheet_khanh` | Khánh |
| `goal_sheet_tu_go` | Tự gõ |
| `goal_sheet_dat_lai` | Đặt lại |
| `goal_sheet_muc_tieu_moi_lan` | Mục tiêu mỗi lần |
| `goal_sheet_xong` | Xong |
| `goal_sheet_tuy_chinh` | Tuỳ chỉnh |
| `goal_sheet_du_muc_tieu_thi_rung_mot_hoi_dai_v` | Đủ mục tiêu thì rung một hồi dài và hiện lời nhắc nhẹ. Đếm vẫn chạy tiếp nếu bạn gõ thêm. |
<!-- /auto -->

## Màn 7.6 Gõ mõ · đạt mục tiêu

<!-- auto:image 7.6 -->
![7.6 Gõ mõ · đạt mục tiêu](../design/screens/07.06_InstrumentGoalDone.png)
<!-- /auto -->

<!-- auto:nav 7.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.2 Gõ mõ.
- Đi tới:
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Chọn tiếng" → 7.4 Chọn tiếng pháp khí
  - tap "Mục tiêu" → 7.5 Mục tiêu
  - tap "Gõ tiếp" → 7.2 Gõ mõ
  - tap "Đặt lại" → 7.2 Gõ mõ
<!-- /auto -->

Cùng `InstrumentScreen`, `todayCount` vừa chạm mục tiêu. Thẻ kính nằm dưới nút chuyển pháp khí (nút chuyển vẫn hiện), thay chỗ hai nút; đang tự gõ thì thẻ nhịp và nút dừng nằm dưới thẻ này: triện đỏ 44 có dấu tích, "Đã đủ 108 lần", "Hôm nay · tổng cộng 12.534 lần"; `AppPrimaryButton` "Gõ tiếp" và nút kính "Đặt lại". Thẻ trôi lên, mờ dần vào 300 ms; `haptic.confirm` (rung một hồi dài, motion-spec mục 8). Vẫn chạm pháp khí để gõ tiếp được; "Gõ tiếp" ẩn thẻ. Dòng nhắc "Mỗi hạt là một lần · đã tròn vòng".

<!-- auto:layout 7.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Gõ mõ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chọn tiếng", bo 24, → 7.4 Chọn tiếng pháp khí
    - icon `speaker-high` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Mục tiêu", bo 24, → 7.5 Mục tiêu
    - icon `target` 24 dp
- "108" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Hôm nay · tổng cộng 12.480 lần" · `BodySmallMedium` · `Text/Muted`
- **BeadsRing** `30,196 · 300×300`
- **Button** `80,246 · 200×200` · nhãn "Gõ mõ"
- "Mỗi hạt là một lần · đã tròn vòng" · `BodySmallMedium` · `Text/Muted`
- **GlassTabs** `16,546 · 328×50` · bo 20
  - "Mõ gỗ" · `BodyLargeBold` · `Primary/Deep`
  - "Chuông" · `BodyLargeMedium` · `Text/Muted`
  - "Khánh" · `BodyLargeMedium` · `Text/Muted`
- **Glass** `16,626 · 328×133` · bo 18
  - **Seal** `31,642 · 44×44` · bo 12
    - icon `check` 20 dp
  - "Đã đủ 108 lần" · `TitleLarge` · `Text/Primary`
  - "Hôm nay · tổng cộng 12.534 lần" · `BodySmall` · `Text/Muted`
  - **Button/Primary** `31,698 · 144×46` · bo 16, → 7.2 Gõ mõ
    - "Gõ tiếp" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,698 · 144×46` · bo 16, → 7.2 Gõ mõ
    - icon `arrow-counter-clockwise` 22 dp
    - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 7.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `instrument_goal_done_go_mo` | Gõ mõ |
| `instrument_goal_done_hom_nay_tong_cong_n_lan` | Hôm nay · tổng cộng {n} lần (có dữ liệu) |
| `instrument_goal_done_moi_hat_la_mot_lan_da_tron_vong` | Mỗi hạt là một lần · đã tròn vòng |
| `instrument_goal_done_mo_go` | Mõ gỗ |
| `instrument_goal_done_chuong` | Chuông |
| `instrument_goal_done_khanh` | Khánh |
| `instrument_goal_done_da_du_n_lan` | Đã đủ {n} lần (có dữ liệu) |
| `instrument_goal_done_go_tiep` | Gõ tiếp |
| `instrument_goal_done_dat_lai` | Đặt lại |
<!-- /auto -->

## Màn 7.7 Chuỗi hạt (`MalaScreen`)

<!-- auto:image 7.7 -->
![7.7 Chuỗi hạt](../design/screens/07.07_Mala.png)
<!-- /auto -->

<!-- auto:nav 7.7 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.1 Tu tập, 7.8 Chuỗi hạt · tròn chuỗi, 7.9 Chuỗi hạt · tạm dừng, 7.10 Cài đặt chuỗi hạt, 7.11 Câu niệm.
- Đi tới:
  - gesture "Lần tới hạt mẫu châu" → 7.8 Chuỗi hạt · tròn chuỗi
  - auto "Rời màn giữa chừng, mở lại" → 7.9 Chuỗi hạt · tạm dừng
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Câu niệm" → 7.11 Câu niệm
  - tap "Cài đặt chuỗi hạt" → 7.10 Cài đặt chuỗi hạt
  - tap "Đổi câu niệm" → 7.11 Câu niệm
  - tap "Tạm dừng" → 7.9 Chuỗi hạt · tạm dừng
<!-- /auto -->

**Mục đích.** Lần chuỗi hạt như tràng hạt thật, đếm hạt và vòng, không đếm nhầm (F09; user-flow mục 7 "Chuỗi hạt, cách đếm và trạng thái").

<!-- auto:layout 7.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Câu niệm", bo 24, → 7.11 Câu niệm
    - icon `hd-scroll` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt chuỗi hạt", bo 24, → 7.10 Cài đặt chuỗi hạt
    - icon `gear-six` 24 dp
- **Link** "CÂU NIỆM Nam mô A Di Đà Phật" `16,96 · 328×47` · nhãn "Đổi câu niệm", → 7.11 Câu niệm
  - "CÂU NIỆM" · `LabelMediumBold` · `Text/Muted`
  - "Nam mô A Di Đà Phật" · `HeadlineMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "42" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Vòng 2 · hôm nay 258 hạt, 14 phút" · `BodySmallMedium` · `Text/Muted`
- **Button** `0,300 · 360×250` · nhãn "Lần một hạt"
- "Chạm, hoặc vuốt sang trái, để lần một hạt" · `BodySmallMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.9 Chuỗi hạt · tạm dừng
  - icon `pause` 22 dp
  - "Tạm dừng" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy, không cuộn. Thanh trên: ‹, "Chuỗi hạt", icon `hd-scroll` "Câu niệm" → 7.11, icon `gear-six` "Cài đặt chuỗi hạt" → 7.10.
- Đầu màn (giữa): "CÂU NIỆM" (`Eyebrow`) + câu niệm (tiêu đề 22), cả khối bấm được → 7.11; `phraseId = none` thì ẩn. Số hạt (số lớn `Primary/Deep`) + "/ 108"; dòng "Vòng 2 · hôm nay 258 hạt, 14 phút".
- `MalaString` (360 × 250 ở y 300): dây cung (tâm phía trên màn, bán kính 300), 19 hạt cách 7° dọc cung; hạt giữa 40 có quầng kính 66 (hạt đang lần); hạt bên trái đã lần (xanh), bên phải sắp tới (trắng); hạt mẫu châu đỏ 38 có tua xuất hiện ở đúng vị trí theo số hạt còn lại. Cả vùng là một nút "Lần một hạt".
- Dòng nhắc "Chạm, hoặc vuốt sang trái, để lần một hạt"; hai nút kính "Tạm dừng" (icon `pause`), "Đặt lại".

**Cách đếm** (user-flow mục 7; motion-spec mục 7)

- Mỗi lần chạm vùng hạt, hoặc vuốt sang trái quá 24 dp (hoặc quá 40% một nấc), là 1 hạt; cả chuỗi trượt sang trái một nấc. Chưa tới ngưỡng thì nhả tay là về chỗ, không đếm.
- Chống đếm nhầm (bật sẵn): bỏ lần chạm cách lần trước dưới 0,3 giây; một cử chỉ vừa chạm vừa vuốt chỉ tính 1; chạm hai ngón không tính; đang tạm dừng không đếm.
- Mỗi hạt: `haptic.tick` (nếu bật), tiếng hạt gỗ (nếu bật). Hạt thứ `beadsPerRound` → 7.8.
- Lưu ngay sau mỗi hạt (`PracticePrefs.currentBead`, `currentRound`, `isMalaInProgress = true`) và khi app vào nền.
- Giữ màn hình sáng chỉ khi đang ở 7.7 (bật trong 7.10).
- Giảm chuyển động: vẫn đếm; hạt đổi chỗ ngay, không trượt; số đổi ngay.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đang lần | Mặc định | 7.7 |
| Tròn chuỗi | Hạt cuối của vòng | 7.8 |
| Tạm dừng | "Tạm dừng"; hoặc mở lại khi `isMalaInProgress` (rời màn giữa chừng) | 7.9 |
| Chuỗi mới | `isMalaInProgress = false` | Hạt 0 / 108, vòng 1 |

| Tương tác | Việc làm |
|---|---|
| "Tạm dừng" | 7.9; ghi buổi đang lần (số hạt, số phút) vào thống kê hôm nay |
| "Đặt lại" | Về hạt 0, vòng 1; đã lần > 10 hạt thì hỏi trước (`AppConfirmSheet` "Đặt lại chuỗi đang lần?"); số hạt hôm nay giữ nguyên |
| ‹ / back | Như "Tạm dừng" rồi về màn trước (lần sau mở vào 7.9) |

<!-- auto:actions 7.7 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 7.1 Tu tập |
| Câu niệm | IconButton | 48×48 | → 7.11 Câu niệm |
| Cài đặt chuỗi hạt | IconButton | 48×48 | → 7.10 Cài đặt chuỗi hạt |
| Đổi câu niệm | Link | 328×47 (mở rộng vùng chạm lên 48) | → 7.11 Câu niệm |
| Lần một hạt | Button | 360×250 | trong màn |
| Tạm dừng | Button/Secondary | 156×54 | → 7.9 Chuỗi hạt · tạm dừng |
| Đặt lại | Button/Secondary | 162×54 | trong màn |
<!-- /auto -->

<!-- auto:strings 7.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mala_chuoi_hat` | Chuỗi hạt |
| `mala_cau_niem` | CÂU NIỆM |
| `mala_vong_n_hom_nay_n_hat_n_phut` | Vòng {n} · hôm nay {n} hạt, {n} phút (có dữ liệu) |
| `mala_cham_hoac_vuot_sang_trai_de_lan_mo` | Chạm, hoặc vuốt sang trái, để lần một hạt |
| `mala_tam_dung` | Tạm dừng |
| `mala_dat_lai` | Đặt lại |
<!-- /auto -->

<!-- auto:a11y 7.7 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Câu niệm (nút); Cài đặt chuỗi hạt (nút); Đổi câu niệm (nút); Lần một hạt (nút); Tạm dừng (nút); Đặt lại (nút).
- "Đổi câu niệm" 328×47 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Vùng hạt là một nút "Lần một hạt" (hành động mặc định đếm 1 hạt); đọc số đếm mỗi 10 hạt và khi tròn chuỗi, không đọc mỗi hạt (user-flow mục 7).

## Màn 7.8 Chuỗi hạt · tròn chuỗi

<!-- auto:image 7.8 -->
![7.8 Chuỗi hạt · tròn chuỗi](../design/screens/07.08_MalaRound.png)
<!-- /auto -->

<!-- auto:nav 7.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.7 Chuỗi hạt.
- Đi tới:
  - tap "Chạm để lần vòng tiếp" → 7.7 Chuỗi hạt
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Câu niệm" → 7.11 Câu niệm
  - tap "Cài đặt chuỗi hạt" → 7.10 Cài đặt chuỗi hạt
  - tap "Đổi câu niệm" → 7.11 Câu niệm
  - tap "Tạm dừng" → 7.9 Chuỗi hạt · tạm dừng
<!-- /auto -->

Cùng `MalaScreen`. Hạt mẫu châu đỏ 46 có tua về giữa, hai vòng sóng đỏ (52, 72) lan ra; số "108 / 108"; dòng "Tròn vòng 2 · hôm nay 216 hạt"; chữ "Tròn một chuỗi" (`Accent/Red deep`) + "Chạm để lần vòng thứ 3"; `haptic.confirm`, chuông nhỏ nếu bật (motion-spec mục 7). Chạm hoặc vuốt tiếp: sang vòng 3, hạt 1 (lần chạm đó được đếm; hạt mẫu châu không đếm).

<!-- auto:layout 7.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Câu niệm", bo 24, → 7.11 Câu niệm
    - icon `hd-scroll` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt chuỗi hạt", bo 24, → 7.10 Cài đặt chuỗi hạt
    - icon `gear-six` 24 dp
- **Link** "CÂU NIỆM Nam mô A Di Đà Phật" `16,96 · 328×47` · nhãn "Đổi câu niệm", → 7.11 Câu niệm
  - "CÂU NIỆM" · `LabelMediumBold` · `Text/Muted`
  - "Nam mô A Di Đà Phật" · `HeadlineMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "108" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Tròn vòng 2 · hôm nay 216 hạt" · `BodySmallMedium` · `Text/Muted`
- **Button** `0,300 · 360×250` · nhãn "Lần một hạt"
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.9 Chuỗi hạt · tạm dừng
  - icon `pause` 22 dp
  - "Tạm dừng" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
- "Tròn một chuỗi" · `HeadlineMedium` · `Accent/Red deep`
- "Chạm để lần vòng thứ 3" · `BodySmall` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 7.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mala_round_chuoi_hat` | Chuỗi hạt |
| `mala_round_cau_niem` | CÂU NIỆM |
| `mala_round_tron_vong_n_hom_nay_n_hat` | Tròn vòng {n} · hôm nay {n} hạt (có dữ liệu) |
| `mala_round_tam_dung` | Tạm dừng |
| `mala_round_dat_lai` | Đặt lại |
| `mala_round_tron_mot_chuoi` | Tròn một chuỗi |
| `mala_round_cham_de_lan_vong_thu_n` | Chạm để lần vòng thứ {n} (có dữ liệu) |
<!-- /auto -->

## Màn 7.9 Chuỗi hạt · tạm dừng

<!-- auto:image 7.9 -->
![7.9 Chuỗi hạt · tạm dừng](../design/screens/07.09_MalaPaused.png)
<!-- /auto -->

<!-- auto:nav 7.9 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 7.1 Tu tập, 7.7 Chuỗi hạt, 7.8 Chuỗi hạt · tròn chuỗi.
- Đi tới:
  - tap "Quay lại" → 7.1 Tu tập
  - tap "Câu niệm" → 7.11 Câu niệm
  - tap "Cài đặt chuỗi hạt" → 7.10 Cài đặt chuỗi hạt
  - tap "Đổi câu niệm" → 7.11 Câu niệm
  - tap "Tiếp tục" → 7.7 Chuỗi hạt
  - tap "Kết thúc buổi" → 7.1 Tu tập
<!-- /auto -->

Cùng `MalaScreen`. Hạt mờ 0,38, chạm không đếm; thẻ kính giữa màn: icon `pause` 30, "Đang tạm dừng", "Đã lưu chỗ đang lần: hạt 42, vòng 2. Thoát ra rồi mở lại vẫn tiếp tục từ đây."; `AppPrimaryButton` "Tiếp tục" (icon `play`, cao 50) → 7.7; nút chữ "Kết thúc buổi" → ghi buổi vào thống kê, `isMalaInProgress = false`, về 7.1. Dòng dưới số: "Vòng 2 · 14 phút" (phút đã lần của buổi, không tính lúc tạm dừng). Không giữ màn hình sáng.

<!-- auto:layout 7.9 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Câu niệm", bo 24, → 7.11 Câu niệm
    - icon `hd-scroll` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt chuỗi hạt", bo 24, → 7.10 Cài đặt chuỗi hạt
    - icon `gear-six` 24 dp
- **Link** "CÂU NIỆM Nam mô A Di Đà Phật" `16,96 · 328×47` · nhãn "Đổi câu niệm", → 7.11 Câu niệm
  - "CÂU NIỆM" · `LabelMediumBold` · `Text/Muted`
  - "Nam mô A Di Đà Phật" · `HeadlineMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "42" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Vòng 2 · 14 phút" · `BodySmallMedium` · `Text/Muted`
- **Button** `0,300 · 360×250` · nhãn "Lần một hạt"
- **Glass** `30,300 · 300×265` · bo 22
  - icon `pause` 30 dp
  - "Đang tạm dừng" · `HeadlineSmall` · `Text/Primary`
  - "Đã lưu chỗ đang lần: hạt 42, vòng 2. Thoát ra rồi mở lại vẫn ti…" · `BodySmall` · `Text/Muted`
  - **Button/Primary** `49,442 · 262×50` · bo 16, → 7.7 Chuỗi hạt
    - icon `play` 22 dp
    - "Tiếp tục" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Text** `132,498 · 97×48` · → 7.1 Tu tập
    - "Kết thúc buổi" · `BodyMediumBold` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 7.9 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mala_paused_chuoi_hat` | Chuỗi hạt |
| `mala_paused_cau_niem` | CÂU NIỆM |
| `mala_paused_vong_n_n_phut` | Vòng {n} · {n} phút (có dữ liệu) |
| `mala_paused_dang_tam_dung` | Đang tạm dừng |
| `mala_paused_da_luu_cho_dang_lan_hat_n_vong_n_t` | Đã lưu chỗ đang lần: hạt {n}, vòng {n}. Thoát ra rồi mở lại vẫn tiếp tục từ đây. (có dữ liệu) |
| `mala_paused_tiep_tuc` | Tiếp tục |
| `mala_paused_ket_thuc_buoi` | Kết thúc buổi |
<!-- /auto -->

## Màn 7.10 Cài đặt chuỗi hạt (`MalaSettingsSheet`)

<!-- auto:image 7.10 -->
![7.10 Cài đặt chuỗi hạt](../design/screens/07.10_MalaSettingsSheet.png)
<!-- /auto -->

<!-- auto:nav 7.10 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 7.7 Chuỗi hạt, 7.8 Chuỗi hạt · tròn chuỗi, 7.9 Chuỗi hạt · tạm dừng.
- Đi tới:
  - tap "Xong" → 7.7 Chuỗi hạt
  - tap "18" → 7.7 Chuỗi hạt
  - tap "27" → 7.7 Chuỗi hạt
  - tap "54" → 7.7 Chuỗi hạt
  - tap "108" → 7.7 Chuỗi hạt
<!-- /auto -->

`AppSheet` cao 730. "Cài đặt chuỗi hạt" + "Xong". "SỐ HẠT MỖI CHUỖI": chip 18 / 27 / 54 / 108 + câu "Đổi số hạt thì bắt đầu chuỗi mới; số hạt hôm nay vẫn giữ."; nhóm: "Rung mỗi hạt" (bật; "Rung nhẹ; tròn chuỗi thì rung mạnh hơn"), "Tiếng mỗi hạt" (tắt; "Tiếng hạt gỗ chạm nhau, rất nhỏ"), "Chuông khi tròn chuỗi" (bật; "Một tiếng chuông nhỏ"), `AppSliderRow` "Âm lượng chuỗi hạt", "Giữ màn hình sáng" (bật; "Khi đang lần hạt"), "Chống chạm nhầm" (bật; "Bỏ qua hai lần chạm cách nhau dưới 0,3 giây"). Mọi thay đổi ghi ngay vào `PracticePrefs`.

- Đổi số hạt khi đang ở giữa chuỗi: hỏi "Bắt đầu chuỗi mới với 54 hạt?" (`AppConfirmSheet`) rồi về hạt 0, vòng 1.

<!-- auto:layout 7.10 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Câu niệm", bo 24, → 7.11 Câu niệm
    - icon `hd-scroll` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt chuỗi hạt", bo 24, → 7.10 Cài đặt chuỗi hạt
    - icon `gear-six` 24 dp
- **Link** "CÂU NIỆM Nam mô A Di Đà Phật" `16,96 · 328×47` · nhãn "Đổi câu niệm", → 7.11 Câu niệm
  - "CÂU NIỆM" · `LabelMediumBold` · `Text/Muted`
  - "Nam mô A Di Đà Phật" · `HeadlineMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "42" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Vòng 2 · hôm nay 258 hạt, 14 phút" · `BodySmallMedium` · `Text/Muted`
- **Button** `0,300 · 360×250` · nhãn "Lần một hạt"
- "Chạm, hoặc vuốt sang trái, để lần một hạt" · `BodySmallMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.9 Chuỗi hạt · tạm dừng
  - icon `pause` 22 dp
  - "Tạm dừng" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
- **Sheet** `0,70 · 360×730` · bo 28
  - "Cài đặt chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,98 · 37×48` · → 7.7 Chuỗi hạt
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - "SỐ HẠT MỖI CHUỖI" · `LabelMediumBold` · `Gold/Text`
  - **Chip/Off** `17,178 · 64×40` · bo 14, → 7.7 Chuỗi hạt
    - "18" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `89,178 · 64×40` · bo 14, → 7.7 Chuỗi hạt
    - "27" · `BodyMediumMedium` · `Text/Body`
  - **Chip/Off** `161,178 · 64×40` · bo 14, → 7.7 Chuỗi hạt
    - "54" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `233,178 · 64×40` · đang chọn, bo 14, → 7.7 Chuỗi hạt
    - "108" · `BodyMediumBold` · `Primary/Deep`
  - "Đổi số hạt thì bắt đầu chuỗi mới; số hạt hôm nay vẫn giữ." · `LabelLarge` · `Text/Muted`
  - **Group** `17,276 · 326×439` · bo 20
    - **Row** `34,279 · 292×80`
      - **Medal** `34,303 · 32×32` · bo 50%
        - icon `vibrate` 17 dp
      - "Rung mỗi hạt" · `BodyLargeSemiBold` · `Text/Primary`
      - "Rung nhẹ; tròn chuỗi thì rung mạnh hơn" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,303 · 52×32` · nhãn "Rung mỗi hạt", bật, bo 16
    - **Row** `34,359 · 292×80`
      - **Medal** `34,383 · 32×32` · bo 50%
        - icon `waveform` 17 dp
      - "Tiếng mỗi hạt" · `BodyLargeSemiBold` · `Text/Primary`
      - "Tiếng hạt gỗ chạm nhau, rất nhỏ" · `BodySmall` · `Text/Muted`
      - **Switch/Off** `274,383 · 52×32` · nhãn "Tiếng mỗi hạt", tắt, bo 16
    - **Row** `34,439 · 292×61`
      - icon `hd-bell` 32 dp
      - "Chuông khi tròn chuỗi" · `BodyLargeSemiBold` · `Text/Primary`
      - "Một tiếng chuông nhỏ" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,453 · 52×32` · nhãn "Chuông khi tròn chuỗi", bật, bo 16
    - **VolumeRow** `34,500 · 292×71`
      - "Âm lượng" · `BodyMediumSemiBold` · `Text/Primary`
      - icon `speaker-low` 22 dp
      - **Slider** `66,535 · 228×26` · nhãn "Âm lượng chuỗi hạt"
      - icon `speaker-high` 22 dp
    - **Row** `34,572 · 292×61`
      - **Medal** `34,586 · 32×32` · bo 50%
        - icon `sun` 17 dp
      - "Giữ màn hình sáng" · `BodyLargeSemiBold` · `Text/Primary`
      - "Khi đang lần hạt" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,586 · 52×32` · nhãn "Giữ màn hình sáng", bật, bo 16
    - **Row** `34,633 · 292×79`
      - **Medal** `34,657 · 32×32` · bo 50%
        - icon `shield-check` 17 dp
      - "Chống chạm nhầm" · `BodyLargeSemiBold` · `Text/Primary`
      - "Bỏ qua hai lần chạm cách nhau dưới 0,3 giây" · `BodySmall` · `Text/Muted`
      - **Switch/On** `274,657 · 52×32` · nhãn "Chống chạm nhầm", bật, bo 16
<!-- /auto -->

<!-- auto:strings 7.10 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mala_settings_sheet_chuoi_hat` | Chuỗi hạt |
| `mala_settings_sheet_cau_niem` | CÂU NIỆM |
| `mala_settings_sheet_vong_n_hom_nay_n_hat_n_phut` | Vòng {n} · hôm nay {n} hạt, {n} phút (có dữ liệu) |
| `mala_settings_sheet_cham_hoac_vuot_sang_trai_de_lan_mo` | Chạm, hoặc vuốt sang trái, để lần một hạt |
| `mala_settings_sheet_tam_dung` | Tạm dừng |
| `mala_settings_sheet_dat_lai` | Đặt lại |
| `mala_settings_sheet_cai_dat_chuoi_hat` | Cài đặt chuỗi hạt |
| `mala_settings_sheet_xong` | Xong |
| `mala_settings_sheet_so_hat_moi_chuoi` | SỐ HẠT MỖI CHUỖI |
| `mala_settings_sheet_doi_so_hat_thi_bat_dau_chuoi_moi_s` | Đổi số hạt thì bắt đầu chuỗi mới; số hạt hôm nay vẫn giữ. |
| `mala_settings_sheet_rung_moi_hat` | Rung mỗi hạt |
| `mala_settings_sheet_rung_nhe_tron_chuoi_thi_rung_manh` | Rung nhẹ; tròn chuỗi thì rung mạnh hơn |
| `mala_settings_sheet_tieng_moi_hat` | Tiếng mỗi hạt |
| `mala_settings_sheet_tieng_hat_go_cham_nhau_rat_nho` | Tiếng hạt gỗ chạm nhau, rất nhỏ |
| `mala_settings_sheet_chuong_khi_tron_chuoi` | Chuông khi tròn chuỗi |
| `mala_settings_sheet_mot_tieng_chuong_nho` | Một tiếng chuông nhỏ |
| `mala_settings_sheet_am_luong` | Âm lượng |
| `mala_settings_sheet_giu_man_hinh_sang` | Giữ màn hình sáng |
| `mala_settings_sheet_khi_dang_lan_hat` | Khi đang lần hạt |
| `mala_settings_sheet_chong_cham_nham` | Chống chạm nhầm |
| `mala_settings_sheet_bo_qua_hai_lan_cham_cach_nhau_duoi` | Bỏ qua hai lần chạm cách nhau dưới {n} giây (có dữ liệu) |
<!-- /auto -->

## Màn 7.11 Câu niệm (`MalaPhraseSheet`)

<!-- auto:image 7.11 -->
![7.11 Câu niệm](../design/screens/07.11_MalaPhraseSheet.png)
<!-- /auto -->

<!-- auto:nav 7.11 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 7.7 Chuỗi hạt, 7.8 Chuỗi hạt · tròn chuỗi, 7.9 Chuỗi hạt · tạm dừng.
- Đi tới:
  - tap "Xong" → 7.7 Chuỗi hạt
  - tap "Nam mô A Di Đà Phật" → 7.7 Chuỗi hạt
  - tap "Nam mô Quán Thế Âm Bồ Tát" → 7.7 Chuỗi hạt
  - tap "Nam mô Bổn Sư Thích Ca Mâu Ni Phật" → 7.7 Chuỗi hạt
  - tap "Án ma ni bát di hồng Lục tự đại minh chú" → 7.7 Chuỗi hạt
  - tap "Tự nhập câu niệm Câu của riêng bạn" → 7.7 Chuỗi hạt
  - tap "Không hiện câu niệm Màn chỉ còn hạt và số đếm" → 7.7 Chuỗi hạt
<!-- /auto -->

`AppSheet` cao 520. "Câu niệm" + "Xong", phụ "Hiện phía trên chuỗi hạt"; các hàng chọn một: "Nam mô A Di Đà Phật", "Nam mô Quán Thế Âm Bồ Tát", "Nam mô Bổn Sư Thích Ca Mâu Ni Phật", "Án ma ni bát di hồng" (phụ "Lục tự đại minh chú") (bốn câu Spectral, lấy từ gói nội dung), "Tự nhập câu niệm" ("Câu của riêng bạn"), "Không hiện câu niệm" ("Màn chỉ còn hạt và số đếm"). Chọn "Tự nhập" thì hiện `AppTextField` dưới hàng đó (1–60 ký tự; trống thì không cho "Xong") (quyết định 5).

<!-- auto:layout 7.11 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 7.1 Tu tập
    - icon `caret-left` 24 dp
  - "Chuỗi hạt" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Câu niệm", bo 24, → 7.11 Câu niệm
    - icon `hd-scroll` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt chuỗi hạt", bo 24, → 7.10 Cài đặt chuỗi hạt
    - icon `gear-six` 24 dp
- **Link** "CÂU NIỆM Nam mô A Di Đà Phật" `16,96 · 328×47` · nhãn "Đổi câu niệm", → 7.11 Câu niệm
  - "CÂU NIỆM" · `LabelMediumBold` · `Text/Muted`
  - "Nam mô A Di Đà Phật" · `HeadlineMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "42" · `Number80` · `Primary/Deep`
- "/ 108" · `BodyXLargeBold` · `Text/Muted`
- "Vòng 2 · hôm nay 258 hạt, 14 phút" · `BodySmallMedium` · `Text/Muted`
- **Button** `0,300 · 360×250` · nhãn "Lần một hạt"
- "Chạm, hoặc vuốt sang trái, để lần một hạt" · `BodySmallMedium` · `Text/Muted`
- **Button/Secondary** `16,626 · 156×54` · bo 16, → 7.9 Chuỗi hạt · tạm dừng
  - icon `pause` 22 dp
  - "Tạm dừng" · `BodyLargeBold` · `Primary/Deep`
- **Button/Secondary** `182,626 · 162×54` · bo 16
  - icon `arrow-counter-clockwise` 22 dp
  - "Đặt lại" · `BodyLargeBold` · `Text/Muted`
- **Sheet** `0,280 · 360×520` · bo 28
  - "Câu niệm" · `HeadlineSmall` · `Text/Primary`
  - "Hiện phía trên chuỗi hạt" · `BodySmall` · `Text/Muted`
  - **Button/Text** `306,308 · 37×48` · → 7.7 Chuỗi hạt
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Link** "Nam mô A Di Đà Phật" `17,362 · 326×55` · bật, → 7.7 Chuỗi hạt
    - "Nam mô A Di Đà Phật" · `TitleMedium` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
  - **Link** "Nam mô Quán Thế Âm Bồ Tát" `17,417 · 326×55` · tắt, → 7.7 Chuỗi hạt
    - "Nam mô Quán Thế Âm Bồ Tát" · `TitleMediumSemiBold` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "Nam mô Bổn Sư Thích Ca Mâu Ni Phật" `17,472 · 326×55` · tắt, → 7.7 Chuỗi hạt
    - "Nam mô Bổn Sư Thích Ca Mâu Ni Phật" · `TitleMediumSemiBold` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "Án ma ni bát di hồng Lục tự đại minh chú" `17,527 · 326×55` · tắt, → 7.7 Chuỗi hạt
    - "Án ma ni bát di hồng" · `TitleMediumSemiBold` · `Text/Primary` · nội dung từ gói (chữ mẫu)
    - "Lục tự đại minh chú" · `LabelLarge` · `Text/Muted` · nội dung từ gói (chữ mẫu)
  - **Link** "Tự nhập câu niệm Câu của riêng bạn" `17,582 · 326×55` · tắt, → 7.7 Chuỗi hạt
    - "Tự nhập câu niệm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Câu của riêng bạn" · `LabelLarge` · `Text/Muted`
  - **Link** "Không hiện câu niệm Màn chỉ còn hạt và số đếm" `17,637 · 326×54` · tắt, → 7.7 Chuỗi hạt
    - "Không hiện câu niệm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Màn chỉ còn hạt và số đếm" · `LabelLarge` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 7.11 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `mala_phrase_sheet_chuoi_hat` | Chuỗi hạt |
| `mala_phrase_sheet_cau_niem` | CÂU NIỆM |
| `mala_phrase_sheet_vong_n_hom_nay_n_hat_n_phut` | Vòng {n} · hôm nay {n} hạt, {n} phút (có dữ liệu) |
| `mala_phrase_sheet_cham_hoac_vuot_sang_trai_de_lan_mo` | Chạm, hoặc vuốt sang trái, để lần một hạt |
| `mala_phrase_sheet_tam_dung` | Tạm dừng |
| `mala_phrase_sheet_dat_lai` | Đặt lại |
| `mala_phrase_sheet_cau_niem` | Câu niệm |
| `mala_phrase_sheet_hien_phia_tren_chuoi_hat` | Hiện phía trên chuỗi hạt |
| `mala_phrase_sheet_xong` | Xong |
| `mala_phrase_sheet_tu_nhap_cau_niem` | Tự nhập câu niệm |
| `mala_phrase_sheet_cau_cua_rieng_ban` | Câu của riêng bạn |
| `mala_phrase_sheet_khong_hien_cau_niem` | Không hiện câu niệm |
| `mala_phrase_sheet_man_chi_con_hat_va_so_dem` | Màn chỉ còn hạt và số đếm |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bản vẽ chỉ có tiêu đề "Gõ mõ" | Tiêu đề theo pháp khí: "Gõ mõ", "Thỉnh chuông", "Gõ khánh" | Đúng cách gọi việc với từng pháp khí |
| 2 | "Đặt lại" ở 7.2 chưa nói có hỏi lại không | Như chuỗi hạt: đã gõ > 10 lần thì hỏi bằng `AppConfirmSheet` | user-flow 7.7 hỏi lại khi > 10 hạt; một cách cho cả hai màn |
| 3 | Tự gõ có rung mỗi nhịp không | Không rung khi tự gõ (vẫn tiếng, hình) | Rung liên tục 60 lần mỗi phút gây mỏi và tốn pin; người dùng không chạm |
| 4 | "Tuỳ chỉnh" mục tiêu chưa vẽ chỗ nhập | Ô số dưới hàng chip, 1–9 999 | Không chồng sheet |
| 5 | "Tự nhập câu niệm" chưa vẽ chỗ nhập | Ô chữ dưới hàng đó, 1–60 ký tự | Như trên |
| 6 | Số lớn ở 7.2 là số gì | Số lần hôm nay (PRD F09 "số lần hôm nay và tổng số"); "Đặt lại" đưa số hôm nay về 0, tổng cộng giữ | Khớp hai bản vẽ 7.2 và 7.6 (12.480 + 54 = 12.534) |
| 7 | "Vẫn kêu khi gạt im lặng" trên Android | Ẩn (Android không có nút gạt im lặng); iOS hiện, bỏ dòng phụ "Chỉ có trên iPhone". Chỉ hiện tuỳ chọn, chữ của hệ điều hành đang chạy (Khang chốt 09/12/2026: chọn hệ điều hành kia không có ích gì) | Bản vẽ 7.4 bỏ dòng này, "Tắt tiếng" thành dòng cuối |
