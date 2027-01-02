# Luồng 6. Màn đọc chung (F08)

| Mục | Nội dung |
|---|---|
| Màn | 6.1–6.7 ([user-flow](../design/user-flow.md) mục 6) |
| Module | `feature:prayer` (`ReaderScreen` cho kinh; `PrayerScreen` 5.8 dùng cùng khung đọc) |
| Destination | `ReaderDestination(contentType = "sutra", contentId)`; sheet 6.2, 6.5, 6.6 và sheet "Thêm" là state của màn đọc |
| Logic, State / Intent / Effect, test | [`features/F08-man-doc.md`](../features/F08-man-doc.md) |
| Dùng chung | `AppTopBar`, `AppIconButton`, `AppGlass`, `AppSheet`, `AppSlider`, `AppChip`, `AppSwitchRow`, `AppTextArea`, `AppPrimaryButton`, `AppSecondaryButton`, `AppTextButton`, `AppToastHost`; mới ở `core:designsystem` vì dùng ở 5.8 và 6.1: `AppReaderPage`, `AppReaderSettingsSheet`, `AppReportTypoSheet`, `AppReaderMoreSheet` |
| Dữ liệu | `GetReadableUseCase(type, id)`, `SaveReadingPositionUseCase`, `ToggleFavoriteUseCase`, `ObserveReadingStateUseCase`; `DataStoreManager` (`DisplayPrefs`), `ScreenAwakeManager`, `ShareManager`, `SystemSettingsManager` (mở email, trình duyệt) |
| Dữ liệu mẫu | "Nghi thức tụng Kinh A Di Đà" 7 phần, đang đọc phần 5 "Bát Nhã Tâm Kinh" (62% bài); mã bài `KADD-05`, bản nội dung `1.0.3` |
| Nội dung | Đoạn kinh, tên phần, mục lục là nội dung từ gói đã duyệt (`CLAUDE.md`); chữ trong bản vẽ là mẫu, đã lọc khỏi bảng chuỗi |

## Màn 6.1 Màn đọc (`ReaderScreen`)

<!-- auto:image 6.1 -->
![6.1 Màn đọc](../design/screens/06.01_Reader.png)
<!-- /auto -->

<!-- auto:nav 6.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 6.2 Cài đặt đọc, 6.5 Mục lục, 6.6 Báo sai chữ, 6.7 Màn đọc · tiếp tục, 8.3 Trang bài kinh, 12.5 Đọc to · đủ biến.
- Đi tới:
  - auto "Mở lại bài đang đọc dở" → 6.7 Màn đọc · tiếp tục
  - tap "Nút Đọc to (bản 2)" → 12.1 Đọc to · đang đọc
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
<!-- /auto -->

**Mục đích.** Đọc kinh dài dễ chịu: chữ to, nền dễ nhìn, nhớ chỗ đang đọc, dùng offline (F08).

**Bố cục (tự trích)**

<!-- auto:layout 6.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy; thanh trên: ‹, tên bài ("Kinh A Di Đà", một dòng, cắt "…"), icon mục lục (`list-bullets`) → 6.5, `text-aa` → 6.2, ba chấm → sheet "Thêm" (quyết định 1).
- Trang (`AppReaderPage`): khối giấy cách mép 10, bo trên 22, liền xuống đáy; đệm 22. Chữ nhỏ "PHẦN 5/7 · KINH A DI ĐÀ" (`Eyebrow`), tên phần (tiêu đề 26), các đoạn (Archivo 500; cỡ, giãn dòng theo 6.2; cách đoạn 16). Cả trang là một danh sách cuộn (`LazyColumn` theo đoạn) để bài dài không nặng: `key` là `"<phần>_<đoạn>"`, hai `contentType` (tiêu đề phần, đoạn); README quyết định 15.
- Thanh tiến độ ở đáy trang: vạch 3 dp (phần đã đọc `Primary/Main`, phần còn lại `Primary/Main` 0,15) + "phần 5/7"; tiến độ tính theo đoạn đang ở đầu khung nhìn trên tổng số đoạn của bài.
- Nền theo 6.2: Sáng (6.1), Ngà (6.3), Tối (6.4).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đọc mới | Chưa có vị trí đọc | Từ đầu bài |
| Đọc dở | Có vị trí đọc (`ReadingState`) | 6.7: thanh "Lần trước đọc tới phần 5: Bát Nhã Tâm Kinh" ở đầu trang |
| Đang tải | Bài dài, chưa có sau 300 ms | Khung xương các đoạn |
| Bài không còn | Gói nội dung mới bỏ bài | Toast "Mục này không còn", về màn trước |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Cuộn | Lưu vị trí (phần, đoạn, độ lệch) khi dừng cuộn 1 giây và khi rời màn | |
| Mục lục | Mở 6.5 | Sheet |
| Aa | Mở 6.2 | Sheet, lớp tối nhẹ (0,2) để thấy trang đổi ngay |
| Ba chấm | Sheet "Thêm": "Chia sẻ đoạn đang đọc", "Báo sai chữ" (6.6) | Sheet |
| ‹ / back | Lưu vị trí, về màn trước | |

**Giữ màn hình sáng.** Bật trong 6.2 (`DisplayPrefs.isKeepScreenOnWhileReading`, mặc định bật) thì `ScreenAwakeManager.setKeepAwake("reader", true)` khi màn đọc ở trạng thái RESUMED, tắt khi rời màn hay app vào nền (PRD F08: chỉ có tác dụng khi màn đọc đang mở).

<!-- auto:actions 6.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 8.3 Trang bài kinh |
| Mục lục | IconButton | 48×48 | → 6.5 Mục lục |
| Cỡ chữ và nền đọc | IconButton | 48×48 | → 6.2 Cài đặt đọc |
| Thêm, báo sai chữ | IconButton | 48×48 | → 6.6 Báo sai chữ |
<!-- /auto -->

**Đo lường.** `sutra_open` khi bài kinh tải xong, `reading_settings_change` khi đóng sheet cài đặt đọc, `content_report` khi báo sai chữ mở được app email / biểu mẫu ([F08](../features/F08-man-doc.md) mục "Đo lường"); bài khấn gửi `prayer_view` ở 5.8.

<!-- auto:strings 6.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reader_phan_n_n` | phần {n}/{n} (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 6.1 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Mục lục (nút); Cỡ chữ và nền đọc (nút); Thêm, báo sai chữ (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Mỗi đoạn là một mục đọc được của trình đọc màn hình; tên phần là heading để nhảy nhanh.

## Màn 6.2 Cài đặt đọc (`AppReaderSettingsSheet`)

<!-- auto:image 6.2 -->
![6.2 Cài đặt đọc](../design/screens/06.02_ReaderSettingsSheet.png)
<!-- /auto -->

<!-- auto:nav 6.2 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 5.8 Văn khấn mùng 1, 5.9 Văn khấn · chưa có tín chủ, 6.1 Màn đọc, 6.3 Màn đọc · nền ngà, 6.4 Màn đọc · nền tối, 6.7 Màn đọc · tiếp tục, 12.1 Đọc to · đang đọc, 12.4 Đọc to · nghỉ giữa biến, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Xong" → 6.1 Màn đọc
  - tap "Aa Sáng" → 6.1 Màn đọc
  - tap "Aa Ngà" → 6.3 Màn đọc · nền ngà
  - tap "Aa Tối" → 6.4 Màn đọc · nền tối
<!-- /auto -->

`AppSheet` cao 520, lớp tối 0,2. Đầu sheet "Đọc" + "Xong". Mọi thay đổi ghi ngay vào `DisplayPrefs` và áp lên trang phía sau (không cần "Xong"); nhớ cho mọi bài (PRD F08).

| Phần | Quy cách | Giá trị |
|---|---|---|
| "CỠ CHỮ · THÊM VÀO CỠ CHỮ CỦA MÁY" | `AppSlider` 5 nấc giữa chữ "A" nhỏ và "A" lớn; `haptic.tick` mỗi nấc | `readerFontStep` 0–4 → cỡ đoạn 16 / 18 / 20 / 23 / 26 sp (mặc định 2 = 20 sp như bản vẽ); tính bằng `sp` nên cộng thêm cỡ chữ của máy |
| "NỀN" | 3 ô chọn một (`Role.RadioButton`), ô "Aa" mẫu màu nền | Sáng / Ngà / Tối (`readerBackground`) |
| "GIÃN DÒNG" | 3 `AppChip` chọn một | Vừa 1,5 / Rộng 1,8 / Rất rộng 2,1 lần cỡ chữ (mặc định Rộng, bản vẽ 20 / 36) |
| "Giữ màn hình sáng khi đọc" | `AppSwitchRow` (icon `sun`) | `isKeepScreenOnWhileReading` |

<!-- auto:layout 6.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `Text/Muted`
- **Sheet** `0,280 · 360×520` · bo 28
  - "Đọc" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,308 · 37×48` · → 6.1 Màn đọc
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - "CỠ CHỮ · THÊM VÀO CỠ CHỮ CỦA MÁY" · `LabelMediumBold` · `Gold/Text`
  - "A" · `TitleMedium` · `Text/Muted`
  - **Slider** `37,391 · 246×26` · nhãn "Cỡ chữ"
  - "A" · `HeadlineLarge` · `Text/Primary`
  - "NỀN" · `LabelMediumBold` · `Gold/Text`
  - **Link** "Aa Sáng" `17,463 · 102×90` · bật, bo 16, → 6.1 Màn đọc
    - "Aa" · `TitleLarge` · `Text/Primary`
    - "Sáng" · `BodySmallBold` · `Primary/Deep`
  - **Link** "Aa Ngà" `129,463 · 102×90` · tắt, bo 16, → 6.3 Màn đọc · nền ngà
    - "Aa" · `TitleLarge` · `#3B2F1E` (cố định)
    - "Ngà" · `BodySmallMedium` · `Text/Body`
  - **Link** "Aa Tối" `241,463 · 102×90` · tắt, bo 16, → 6.4 Màn đọc · nền tối
    - "Aa" · `TitleLarge` · `#ECE3CB` (cố định)
    - "Tối" · `BodySmallMedium` · `Text/Body`
  - "GIÃN DÒNG" · `LabelMediumBold` · `Gold/Text`
  - **Chip/Off** `17,597 · 100×40` · bo 14
    - "Vừa" · `BodyMediumMedium` · `Text/Body`
  - **Chip/On** `125,597 · 100×40` · đang chọn, bo 14
    - "Rộng" · `BodyMediumBold` · `Primary/Deep`
  - **Chip/Off** `233,597 · 108×40` · bo 14
    - "Rất rộng" · `BodyMediumMedium` · `Text/Body`
  - **Group** `17,653 · 326×68` · bo 20
    - **Row** `34,656 · 292×62`
      - **Medal** `34,671 · 32×32` · bo 50%
        - icon `sun` 17 dp
      - "Giữ màn hình sáng khi đọc" · `BodyLargeSemiBold` · `Text/Primary`
      - **Switch/On** `274,671 · 52×32` · nhãn "Giữ màn hình sáng khi đọc", bật, bo 16
<!-- /auto -->

<!-- auto:strings 6.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reader_settings_sheet_phan_n_n` | phần {n}/{n} (có dữ liệu) |
| `reader_settings_sheet_doc` | Đọc |
| `reader_settings_sheet_xong` | Xong |
| `reader_settings_sheet_co_chu_them_vao_co_chu_cua_may` | CỠ CHỮ · THÊM VÀO CỠ CHỮ CỦA MÁY |
| `reader_settings_sheet_a` | A |
| `reader_settings_sheet_nen` | NỀN |
| `reader_settings_sheet_aa` | Aa |
| `reader_settings_sheet_sang` | Sáng |
| `reader_settings_sheet_nga` | Ngà |
| `reader_settings_sheet_toi` | Tối |
| `reader_settings_sheet_gian_dong` | GIÃN DÒNG |
| `reader_settings_sheet_vua` | Vừa |
| `reader_settings_sheet_rong` | Rộng |
| `reader_settings_sheet_rat_rong` | Rất rộng |
| `reader_settings_sheet_giu_man_hinh_sang_khi_doc` | Giữ màn hình sáng khi đọc |
<!-- /auto -->

## Màn 6.3 Màn đọc · nền ngà

<!-- auto:image 6.3 -->
![6.3 Màn đọc · nền ngà](../design/screens/06.03_ReaderIvory.png)
<!-- /auto -->

<!-- auto:nav 6.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 6.2 Cài đặt đọc.
- Đi tới:
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
<!-- /auto -->

Cùng `ReaderScreen`, `readerBackground = ivory`. Nền màn chuyển `#EFE6D2` → `Reader/Paper`; trang `Reader/Paper` viền trắng 0,7; chữ đoạn và thanh trên `Brown2E2414`, chữ phụ `Brown6E5E46` (đã có ở shared-designsystem mục 1.1, dòng `Reader/Paper`), vạch tiến độ `Brown7A6A52Alpha20` (`rgba(122, 106, 82, 0.2)`, thêm vào `Colors.kt`, quyết định 2).

<!-- auto:layout 6.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `#6E5E46` (cố định) · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `#2E2414` (cố định) · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `#2E2414` (cố định) · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `#2E2414` (cố định) · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `#2E2414` (cố định) · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `#2E2414` (cố định) · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `#6E5E46` (cố định)
<!-- /auto -->

## Màn 6.4 Màn đọc · nền tối

<!-- auto:image 6.4 -->
![6.4 Màn đọc · nền tối](../design/screens/06.04_ReaderDark.png)
<!-- /auto -->

<!-- auto:nav 6.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 6.2 Cài đặt đọc.
- Đi tới:
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
<!-- /auto -->

Cùng `ReaderScreen`, `readerBackground = dark`. Bản v2 (19/12/2026): nền màn vẫn là tranh giấy như mọi màn, chỉ trang đọc tối: dọc `#2A2C22` @0,97 → `#1E2018` @0,98, viền 1 dp `#C09423` @0,4, bóng `0 10 28` đen @0,3; chữ kem `#ECE3CB`, phụ `#ECE3CB` @0,68, kẻ `#ECE3CB` @0,16, đánh dấu / tiến độ `#A9C29A` (`design/revamp-v2/tokens.md` mục 4.6); thanh trạng thái chữ tối (nền màn sáng). Bản 14: nền màn quầng đêm `Night/Glow` → `Night/Ground`, chữ `Night/Text`, thanh trạng thái chữ sáng.

<!-- auto:layout 6.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `#ECE3CB` (cố định) @0.68 · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `#ECE3CB` (cố định) · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `#ECE3CB` (cố định) · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `#ECE3CB` (cố định) · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `#ECE3CB` (cố định) · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `#ECE3CB` (cố định) · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `#ECE3CB` (cố định) @0.68
<!-- /auto -->

## Màn 6.5 Mục lục (`TocSheet`)

<!-- auto:image 6.5 -->
![6.5 Mục lục](../design/screens/06.05_TocSheet.png)
<!-- /auto -->

<!-- auto:nav 6.5 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 6.1 Màn đọc, 6.3 Màn đọc · nền ngà, 6.4 Màn đọc · nền tối, 6.7 Màn đọc · tiếp tục, 12.1 Đọc to · đang đọc, 12.4 Đọc to · nghỉ giữa biến, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Đóng" → 6.1 Màn đọc
  - tap "1 Niệm hương" → 6.1 Màn đọc
  - tap "2 Tán Phật" → 6.1 Màn đọc
  - tap "3 Khai kinh kệ" → 6.1 Màn đọc
  - tap "4 Phật thuyết A Di Đà Kinh" → 6.1 Màn đọc
  - tap "5 Bát Nhã Tâm Kinh đang đọc" → 6.1 Màn đọc
  - tap "6 Vãng sanh thần chú" → 6.1 Màn đọc
  - tap "7 Hồi hướng" → 6.1 Màn đọc
<!-- /auto -->

`AppSheet` cao 520 của `ReaderScreen` (chỉ bài có ≥ 2 phần; bài một phần thì ẩn icon mục lục). Đầu sheet "Mục lục" + "Đóng", dòng phụ "Nghi thức tụng Kinh A Di Đà · 7 phần". Mỗi hàng cao ≥ 52: số thứ tự (`Number20`), tên phần; phần đang đọc có kính chọn xanh, chữ `Primary/Deep` đậm, chữ "đang đọc". Chạm hàng → đóng sheet, cuộn tới đầu phần đó (`motion.enter`), lưu vị trí.

<!-- auto:layout 6.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `Text/Muted`
- **Sheet** `0,280 · 360×520` · bo 28
  - "Mục lục" · `HeadlineSmall` · `Text/Primary`
  - "Nghi thức tụng Kinh A Di Đà · 7 phần" · `BodySmall` · `Text/Muted`
  - **Button/Text** `305,308 · 38×48` · → 6.1 Màn đọc
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - **Link** "1 Niệm hương" `17,366 · 326×53` · → 6.1 Màn đọc
    - "1" · `Number20` · `Text/Muted`
    - "Niệm hương" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "2 Tán Phật" `17,419 · 326×53` · → 6.1 Màn đọc
    - "2" · `Number20` · `Text/Muted`
    - "Tán Phật" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "3 Khai kinh kệ" `17,472 · 326×53` · → 6.1 Màn đọc
    - "3" · `Number20` · `Text/Muted`
    - "Khai kinh kệ" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "4 Phật thuyết A Di Đà Kinh" `17,525 · 326×53` · → 6.1 Màn đọc
    - "4" · `Number20` · `Text/Muted`
    - "Phật thuyết A Di Đà Kinh" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "5 Bát Nhã Tâm Kinh đang đọc" `17,578 · 326×54` · bo 14, → 6.1 Màn đọc
    - "5" · `Number20` · `Primary/Deep`
    - "Bát Nhã Tâm Kinh" · `BodyLargeBold` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
    - "đang đọc" · `LabelLarge` · `Primary/Deep`
  - **Link** "6 Vãng sanh thần chú" `17,632 · 326×53` · → 6.1 Màn đọc
    - "6" · `Number20` · `Text/Muted`
    - "Vãng sanh thần chú" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **Link** "7 Hồi hướng" `17,685 · 326×53` · → 6.1 Màn đọc
    - "7" · `Number20` · `Text/Muted`
    - "Hồi hướng" · `BodyLargeMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
<!-- /auto -->

<!-- auto:strings 6.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `toc_sheet_phan_n_n` | phần {n}/{n} (có dữ liệu) |
| `toc_sheet_muc_luc` | Mục lục |
| `toc_sheet_nghi_thuc_tung_kinh_a_di_da_n_phan` | Nghi thức tụng Kinh A Di Đà · {n} phần (có dữ liệu) |
| `toc_sheet_dong` | Đóng |
| `toc_sheet_dang_doc` | đang đọc |
<!-- /auto -->

## Màn 6.6 Báo sai chữ (`AppReportTypoSheet`)

<!-- auto:image 6.6 -->
![6.6 Báo sai chữ](../design/screens/06.06_ReportTypoSheet.png)
<!-- /auto -->

<!-- auto:nav 6.6 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 5.8 Văn khấn mùng 1, 5.9 Văn khấn · chưa có tín chủ, 6.1 Màn đọc, 6.3 Màn đọc · nền ngà, 6.4 Màn đọc · nền tối, 6.7 Màn đọc · tiếp tục, 12.1 Đọc to · đang đọc, 12.4 Đọc to · nghỉ giữa biến, 12.5 Đọc to · đủ biến.
- Đi tới:
  - tap "Đóng" → 6.1 Màn đọc
- Bước của hệ điều hành: Mở app email, hoặc biểu mẫu trên trình duyệt.
<!-- /auto -->

`AppSheet` cao 560 (mở từ sheet "Thêm" của 6.1 và 5.8).

- Thẻ trích: dấu “ đỏ, đoạn đang ở đầu khung nhìn (cắt còn tối đa 160 ký tự, có "…" ở đầu nếu cắt), dòng "Bát Nhã Tâm Kinh · đoạn 1" (tên phần · số đoạn).
- `AppTextArea` "Chỗ sai và chữ đúng" (gợi ý "Ví dụ: chữ “khổ ách” bị in thành “khổ ác”", tối đa 500 ký tự, không bắt buộc).
- Câu "Gửi kèm mã bài KADD-05 và bản nội dung 1.0.3. Không cần tài khoản."
- `AppPrimaryButton` "Gửi email" (`envelope-simple`): mở ứng dụng email với người nhận, tiêu đề "[Hoa Đăng] Báo sai chữ KADD-05", thân thư gồm mã bài, bản nội dung, đoạn trích, ghi chú. `AppSecondaryButton` "Biểu mẫu" (`export`): mở biểu mẫu trên trình duyệt, điền sẵn mã bài và bản nội dung (không gửi đoạn trích qua đường dẫn); chưa có đường dẫn biểu mẫu thì ẩn nút này, "Gửi email" rộng hết hàng.
- Không có ứng dụng email: toast "Máy chưa có ứng dụng email để gửi". Gửi xong (đã mở được ứng dụng khác) thì đóng sheet.
- Địa chỉ email và đường dẫn biểu mẫu là cấu hình của app (chờ Khang cung cấp, quyết định 3).

<!-- auto:layout 6.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `Text/Muted`
- **Sheet** `0,240 · 360×560` · bo 28
  - "Báo sai chữ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `305,268 · 38×48` · → 6.1 Màn đọc
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - **Glass** `17,322 · 326×126` · bo 16
    - "…chiếu kiến ngũ uẩn giai không, độ nhất thiết khổ ách." · `ReadingSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
    - "Bát Nhã Tâm Kinh · đoạn 1" · `LabelLargeSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
  - **Field/Area** `17,462 · 326×112`
    - "Chỗ sai và chữ đúng" · `LabelLargeSemiBold` · `Text/Muted`
  - "Gửi kèm mã bài KADD-05 và bản nội dung 1.0.3. Không cần tài kho…" · `LabelLarge` · `Text/Muted`
  - **Button/Primary** `17,634 · 158×54` · bo 16
    - icon `envelope-simple` 22 dp
    - "Gửi email" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,634 · 158×54` · bo 16
    - icon `export` 22 dp
    - "Biểu mẫu" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

<!-- auto:strings 6.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `report_typo_sheet_phan_n_n` | phần {n}/{n} (có dữ liệu) |
| `report_typo_sheet_bao_sai_chu` | Báo sai chữ |
| `report_typo_sheet_dong` | Đóng |
| `report_typo_sheet_cho_sai_va_chu_dung` | Chỗ sai và chữ đúng |
| `report_typo_sheet_gui_kem_ma_bai_kadd_n_va_ban_noi_d` | Gửi kèm mã bài KADD-{n} và bản nội dung {n}. Không cần tài khoản. (có dữ liệu) |
| `report_typo_sheet_gui_email` | Gửi email |
| `report_typo_sheet_bieu_mau` | Biểu mẫu |
<!-- /auto -->

## Màn 6.7 Màn đọc · tiếp tục đọc

<!-- auto:image 6.7 -->
![6.7 Màn đọc · tiếp tục](../design/screens/06.07_ReaderResume.png)
<!-- /auto -->

<!-- auto:nav 6.7 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 6.1 Màn đọc, 7.1 Tu tập, 8.1 Tủ kinh.
- Đi tới:
  - tap "Quay lại" → 8.3 Trang bài kinh
  - tap "Mục lục" → 6.5 Mục lục
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm, báo sai chữ" → 6.6 Báo sai chữ
  - tap "Đọc từ đầu" → 6.1 Màn đọc
  - tap "Tiếp tục" → 6.1 Màn đọc
<!-- /auto -->

Cùng `ReaderScreen`, có vị trí đọc cũ. Thẻ kính xanh ở đầu trang: icon `bookmark-simple`, "Lần trước đọc tới phần 5: Bát Nhã Tâm Kinh"; nút chữ "Đọc từ đầu" và `AppPrimaryButton` nhỏ "Tiếp tục" (112 × 40). "Tiếp tục" → cuộn tới vị trí cũ, ẩn thẻ; "Đọc từ đầu" → ẩn thẻ, ở đầu bài, xoá vị trí cũ. Cuộn trang mà chưa chọn thì thẻ tự ẩn và vị trí mới ghi đè.

<!-- auto:layout 6.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 8.3 Trang bài kinh
    - icon `caret-left` 24 dp
  - "Kinh A Di Đà" · `HeadlineSmall` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - **IconButton** `212,32 · 48×48` · nhãn "Mục lục", bo 24, → 6.5 Mục lục
    - icon `list-bullets` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm, báo sai chữ", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- icon `bookmark-simple` 22 dp
- "Lần trước đọc tới phần 5: Bát Nhã Tâm Kinh" · `BodyMediumSemiBold` · `Text/Primary`
- **Button/Text** `118,164 · 72×48` · → 6.1 Màn đọc
  - "Đọc từ đầu" · `BodySmallBold` · `Text/Body`
- **Button/Primary** `204,164 · 112×40` · bo 16, → 6.1 Màn đọc
  - "Tiếp tục" · `BodyLargeBold` · `Ink/On primary`
- "PHẦN 5/7 · KINH A DI ĐÀ" · `LabelMediumSemiBold` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Bát Nhã Tâm Kinh" · `HeadlineLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Quán Tự Tại Bồ Tát hành thâm Bát nhã Ba la mật đa thời, chiếu k…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, sắc bất dị không, không bất dị sắc, sắc tức thị khôn…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Xá Lợi Tử, thị chư pháp không tướng, bất sanh bất diệt, bất cấu…" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Thị cố không trung vô sắc, vô thọ tưởng hành thức, vô nhãn nhĩ …" · `ReadingLarge` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "phần 5/7" · `LabelLarge` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 6.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reader_resume_lan_truoc_doc_toi_phan_n_bat_nha_t` | Lần trước đọc tới phần {n}: Bát Nhã Tâm Kinh (có dữ liệu) |
| `reader_resume_doc_tu_dau` | Đọc từ đầu |
| `reader_resume_tiep_tuc` | Tiếp tục |
| `reader_resume_phan_n_n` | phần {n}/{n} (có dữ liệu) |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Nút ba chấm của bản vẽ mở thẳng 6.6, trong khi 5.8 cần thêm "chia sẻ dạng chữ" | Ba chấm mở sheet "Thêm" (`AppReaderMoreSheet`) cho cả 5.8 và 6.1: "Chia sẻ …", "Báo sai chữ" | Một hành vi cho cả hai màn đọc; giữ thanh trên gọn như bản vẽ (flow-05 quyết định 2) |
| 2 | Vài màu của nền ngà, nền tối nằm thẳng trong bản vẽ | Dùng màu đã có (`Brown2E2414`, `Brown6E5E46`, `Night/Text`); thêm biến thể độ trong `Brown7A6A52Alpha20`, `NightTextAlpha78`, `NightTextAlpha16` vào `Colors.kt` (giá trị đúng nguồn bản vẽ) | Rule `compose-ui.md`: màu là `val` ở theme, độ trong là `<Màu>Alpha<NN>` |
| 3 | Email nhận báo sai chữ và đường dẫn biểu mẫu chưa có | Để trong cấu hình app; **chờ Khang cung cấp**. Chưa có đường dẫn biểu mẫu thì ẩn nút "Biểu mẫu" (02/01/2027) | Không tự đặt địa chỉ của người khác |
| 4 | Cỡ chữ đọc 5 nấc chưa có số | 16 / 18 / 20 / 23 / 26 sp, mặc định 20 sp (bản vẽ); bước lớn dần ở hai nấc trên | Người lớn tuổi thường cần nấc lớn; giữ đúng cỡ của bản vẽ ở mặc định |
| 5 | Giãn dòng 3 mức chưa có số | 1,5 / 1,8 / 2,1 lần cỡ chữ, mặc định 1,8 (bản vẽ 20 / 36) | Theo bản vẽ ở mặc định |
| 6 | Chữ cuộn tới đáy trang, bài nhiều phần (25/12/2026) | Vạch tiến độ và "phần x/y" có vùng riêng ở đáy trang, chữ cuộn dừng phía trên như bản vẽ; "phần x/y" và chỗ đọc đã lưu tính theo `firstVisibleItemIndex` (không tính đoạn còn nằm trong lề trên); mục lục là danh sách lazy, mở ở phần đang đọc, thấy thêm một phần phía trước; cột số rộng hơn khi có từ 10 phần | Kinh Kim Cang 39 phần: chữ đè vạch tiến độ, chạm phần 8 ghi "phần 7", tên phần lệch hàng |
