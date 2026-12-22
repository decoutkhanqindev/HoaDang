# Luồng 5. Lễ Việt và văn khấn (F06, F07)

| Mục | Nội dung |
|---|---|
| Màn | 5.1–5.9 ([user-flow](../design/user-flow.md) mục 5) |
| Module | `feature:occasion` (5.1–5.3), `feature:prayer` (5.4–5.9; màn đọc ở luồng 6) |
| Destination | `FestivalsDestination` (tab `FESTIVALS`), `FestivalDestination(occasionId)`, `PrayersDestination` (tab `PRAYERS`), `PrayerSearchDestination`, `PrayerCategoryDestination(categoryId)`, `PrayerDestination(prayerId, dateIso, deceasedId)` |
| Logic, State / Intent / Effect, test | [`features/F06-le-viet-theo-dip.md`](../features/F06-le-viet-theo-dip.md) (5.1–5.3), [`features/F07-van-khan.md`](../features/F07-van-khan.md) (5.4–5.9) |
| Dùng chung | `AppTopBar`, `AppSegmentedTabs`, `AppGlass`, `AppSectionLabel`, `AppSeal`, `AppPrimaryButton`, `AppSecondaryButton`, `AppCheckRow`, `AppValueRow`, `AppSwitchRow`, `AppSearchField`, `AppChip`, `AppEmptyState`, `AppFoldRow`, `AppSheet`, `AppIconButton`, `AppTextButton`, `AppToastHost`, `AppDatePickerSheet` (2.4), `AppReaderSettingsSheet` (6.2), `AppReportTypoSheet` (6.6) |
| Dữ liệu | `ObserveOccasionsUseCase`, `ObserveOfferingChecklistUseCase`, `ToggleOfferingItemUseCase`, `GetPrayerUseCase`, `SearchPrayersUseCase`, `ObservePrayerFavoritesUseCase`, `ObserveRecentPrayersUseCase`, `GetPrayerCategoriesUseCase`, `GetPrayersByCategoryUseCase`, `ToggleFavoriteUseCase`; `DataStoreManager` (`NotificationPrefs`, `DevoteePrefs`), `ShareManager` |
| Dữ liệu mẫu | Hôm nay 08/12/2026. Mùng 1 tháng 11 là ngày mai (Thứ Tư 9/12); Rằm tháng 11 23/12 (còn 15 ngày); Tết ông Công ông Táo 30/1/2027 (còn 53 ngày); Tết Nguyên Đán 6/2/2027; Tết Nguyên Tiêu 20/2/2027; Thanh minh 5/4/2027; Tết Hàn Thực 9/4/2027. Tín chủ "Nguyễn Văn An", chưa có địa chỉ |
| Nội dung | Mọi chữ thiêng (lời khấn, sắm lễ, lưu ý, ý nghĩa) lấy từ gói nội dung đã duyệt (`CLAUDE.md`); chữ trong bản vẽ là chữ mẫu, không đưa vào `strings.xml` |

## Màn 5.1 Dịp lễ (`FestivalsScreen`)

<!-- auto:image 5.1 -->
![5.1 Dịp lễ](../design/screens/05.01_Festivals.png)
<!-- /auto -->

<!-- auto:nav 5.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống, 5.1 Dịp lễ, 5.2 Trang dịp lễ, 5.3 Dịp lễ · đã đánh dấu, 5.4 Văn khấn, 7.1 Tu tập.
- Đi tới:
  - tap "Tìm văn khấn" → 5.5 Tìm văn khấn
  - tap "Văn khấn" → 5.4 Văn khấn
  - tap "Văn khấn" → 5.8 Văn khấn mùng 1
  - tap "Sắm lễ" → 5.2 Trang dịp lễ
  - tap "Rằm tháng 11" → 5.2 Trang dịp lễ
  - tap "Tết ông Công ông Táo" → 5.2 Trang dịp lễ
  - tap "Tết Nguyên Đán" → 5.2 Trang dịp lễ
  - tap "Tết Nguyên Tiêu" → 5.2 Trang dịp lễ
  - tap "Thanh minh, tảo mộ" → 5.2 Trang dịp lễ
  - tap "Tết Hàn Thực" → 5.2 Trang dịp lễ
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Dịp lễ trong năm xếp theo gần nhất, nổi bật dịp sắp tới để chuẩn bị văn khấn, sắm lễ (F06).

**Bố cục (tự trích)**

<!-- auto:layout 5.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lễ Việt" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Tìm văn khấn", bo 24, → 5.5 Tìm văn khấn
    - icon `magnifying-glass` 24 dp
- **GlassTabs** `16,86 · 328×50` · bo 20
  - "Dịp lễ" · `BodyLargeBold` · `Primary/Deep`
  - **Link** "Văn khấn" `183,91 · 156×40` · → 5.4 Văn khấn
    - "Văn khấn" · `BodyLargeMedium` · `Text/Muted`
- "Trong 14 ngày tới" · `TitleLarge` · `Text/Primary`
- **Glass** `16,180 · 328×177` · bo 20
  - **Seal** `33,202 · 76×76` · bo 12
    - "1" · `Number44` · `Accent/Red deep`
    - "tháng 11" · `LabelSmallBold` · `Accent/Red deep`
  - "NGÀY MAI · THỨ TƯ 9/12" · `LabelMediumBold` · `Accent/Red deep`
  - "Mùng 1 tháng 11" · `HeadlineSmall` · `Text/Primary`
  - "Văn khấn mùng 1, sắm lễ hương hoa, trầu cau" · `BodySmall` · `Text/Muted`
  - **Button/Primary** `33,294 · 142×46` · bo 16, → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 22 dp
    - "Văn khấn" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,294 · 142×46` · bo 16, → 5.2 Trang dịp lễ
    - icon `hd-tray` 22 dp
    - "Sắm lễ" · `BodyLargeBold` · `Primary/Deep`
- "Cả năm" · `TitleLarge` · `Text/Primary`
- **Link** "T4 23 th 12 Rằm tháng 11 15 tháng 11 âm · còn 15 ngày" `31,407 · 298×67` · nhãn "Rằm tháng 11", → 5.2 Trang dịp lễ
  - "T4" · `LabelSmallBold` · `Text/Muted`
  - "23" · `Number26` · `Primary/Deep`
  - "th 12" · `LabelSmall` · `Text/Muted`
  - "Rằm tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng 11 âm · còn 15 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T7 30 th 1 Tết ông Công ông Táo 23 tháng Chạp âm · còn 53 ngày" `31,474 · 298×67` · nhãn "Tết ông Công ông Táo", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "30" · `Number26` · `Primary/Deep`
  - "th 1" · `LabelSmall` · `Text/Muted`
  - "Tết ông Công ông Táo" · `BodyLargeBold` · `Text/Primary`
  - "23 tháng Chạp âm · còn 53 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T7 6 th 2 Tết Nguyên Đán Mùng 1 tháng Giêng âm · còn 60 ngày" `31,541 · 298×80` · nhãn "Tết Nguyên Đán", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "6" · `Number26` · `Primary/Deep`
  - "th 2" · `LabelSmall` · `Text/Muted`
  - "Tết Nguyên Đán" · `BodyLargeBold` · `Text/Primary`
  - "Mùng 1 tháng Giêng âm · còn 60 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T7 20 th 2 Tết Nguyên Tiêu 15 tháng Giêng âm · còn 74 ngày" `31,621 · 298×67` · nhãn "Tết Nguyên Tiêu", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "20" · `Number26` · `Primary/Deep`
  - "th 2" · `LabelSmall` · `Text/Muted`
  - "Tết Nguyên Tiêu" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng Giêng âm · còn 74 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T2 5 th 4 Thanh minh, tảo mộ Tiết Thanh minh · còn 118 ngày" `31,688 · 298×67` · nhãn "Thanh minh, tảo mộ", → 5.2 Trang dịp lễ
  - "T2" · `LabelSmallBold` · `Text/Muted`
  - "5" · `Number26` · `Primary/Deep`
  - "th 4" · `LabelSmall` · `Text/Muted`
  - "Thanh minh, tảo mộ" · `BodyLargeBold` · `Text/Primary`
  - "Tiết Thanh minh · còn 118 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T6 9 th 4 Tết Hàn Thực 3 tháng 3 âm · còn 122 ngày" `31,755 · 298×66` · nhãn "Tết Hàn Thực", → 5.2 Trang dịp lễ
  - "T6" · `LabelSmallBold` · `Text/Muted`
  - "9" · `Number26` · `Primary/Deep`
  - "th 4" · `LabelSmall` · `Text/Muted`
  - "Tết Hàn Thực" · `BodyLargeBold` · `Text/Primary`
  - "3 tháng 3 âm · còn 122 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **BottomNav/Lễ Việt** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `93,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `179,717 · 85×58` · nhãn "Lễ Việt", bo 18, → 5.1 Dịp lễ
    - icon `hd-rites` 32 dp
    - "Lễ Việt" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Như 3.1: cả màn cuộn dọc, thanh trên ghim, thanh tab nổi ghim đáy, đệm đáy 104 dp. Thanh trên: "Lễ Việt" + icon kính lúp (nhãn "Tìm văn khấn") → 5.5.
- `AppSegmentedTabs` "Dịp lễ / Văn khấn"; chạm "Văn khấn" gọi `onSelectTab(PRAYERS)`.
- "Trong 14 ngày tới": mỗi dịp trong 14 ngày tới một thẻ kính nhuộm đỏ (bo 20): triện đỏ 76 (ngày âm `Number40` + "tháng 11"), chữ nhỏ "NGÀY MAI · THỨ TƯ 9/12" (`Accent/Red deep`), tên dịp, câu tóm tắt; hai nút cao 46: `AppPrimaryButton` "Văn khấn" (icon `hd-scroll`), `AppSecondaryButton` "Sắm lễ" (icon `hd-tray`). Nhiều dịp thì xếp dọc, cách 10. Không có dịp nào thì ẩn cả mục.
- "Cả năm": một khối kính (bo 20, đệm ngang 14) chứa các dòng cao ≥ 66 có vạch ngăn: tờ lịch nhỏ 44 (thứ viết tắt, CN màu `Accent/Red`; ngày `Number26` `Primary/Deep`; "th 12"), tên dịp, dòng phụ ("15 tháng 11 âm · còn 15 ngày"; dịp theo tiết khí: "Tiết Thanh minh · còn 118 ngày"), mũi tên.
- Dịp đã qua trong năm nằm cuối khối, tên `Text/Muted` chữ thường, dòng phụ "… · đã qua".
- Dịp hằng tháng (mùng 1, rằm) chỉ hiện lần gần nhất của mỗi loại; lần đó đã ở "Trong 14 ngày tới" thì không lặp lại ở "Cả năm" (quyết định 1).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Có dữ liệu | Như bản vẽ |
| Không có dịp trong 14 ngày | | Ẩn mục "Trong 14 ngày tới", "Cả năm" lên đầu |
| Hôm nay là ngày lễ | `daysLeft == 0` | Chữ nhỏ "HÔM NAY · …"; thẻ vẫn ở "Trong 14 ngày tới" tới hết ngày |
| Đang tải / lỗi gói nội dung | | Trạng thái chung (README) |

**Dữ liệu.** `ObserveOccasionsUseCase(today)` (12 tháng tới và phần đã qua của năm nay). Chữ nhỏ của thẻ nổi bật: `daysLeft` viết hoa ("HÔM NAY", "NGÀY MAI", "CÒN 5 NGÀY") + " · " + thứ + " " + ngày/tháng.

**Tương tác**

| Phần tử | Việc làm |
|---|---|
| Thẻ nổi bật | `navigateTo(FestivalDestination(occasionId))` |
| "Văn khấn" | `navigateTo(PrayerDestination(prayerIds.first(), dateIso = ngày lễ, source = "festival"))` |
| "Sắm lễ" | `FestivalDestination(occasionId)` |
| Dòng ở "Cả năm" | `FestivalDestination(occasionId)` |
| Kính lúp | `navigateTo(PrayerSearchDestination)` |
| "Văn khấn" (nút chuyển) | `onSelectTab(PRAYERS)` |

<!-- auto:actions 5.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Tìm văn khấn | IconButton | 48×48 | → 5.5 Tìm văn khấn |
| Văn khấn | Link | 156×40 (mở rộng vùng chạm lên 48) | → 5.4 Văn khấn |
| Văn khấn | Button/Primary | 142×46 (mở rộng vùng chạm lên 48) | → 5.8 Văn khấn mùng 1 |
| Sắm lễ | Button/Secondary | 142×46 (mở rộng vùng chạm lên 48) | → 5.2 Trang dịp lễ |
| Rằm tháng 11 | Link | 298×67 | → 5.2 Trang dịp lễ |
| Tết ông Công ông Táo | Link | 298×67 | → 5.2 Trang dịp lễ |
| Tết Nguyên Đán | Link | 298×80 | → 5.2 Trang dịp lễ |
| Tết Nguyên Tiêu | Link | 298×67 | → 5.2 Trang dịp lễ |
| Thanh minh, tảo mộ | Link | 298×67 | → 5.2 Trang dịp lễ |
| Tết Hàn Thực | Link | 298×66 | → 5.2 Trang dịp lễ |
| Hôm nay | Link | 83×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 85×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
<!-- /auto -->

**Đo lường.** Không có event riêng (5.2 gửi `occasion_view`).

<!-- auto:strings 5.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `festivals_le_viet` | Lễ Việt |
| `festivals_dip_le` | Dịp lễ |
| `festivals_van_khan` | Văn khấn |
| `festivals_trong_n_ngay_toi` | Trong {n} ngày tới (có dữ liệu) |
| `festivals_thang_n` | tháng {n} (có dữ liệu) |
| `festivals_ngay_mai_thu_tu_n_n` | NGÀY MAI · THỨ TƯ {n}/{n} (có dữ liệu) |
| `festivals_mung_n_thang_n` | Mùng {n} tháng {n} (có dữ liệu) |
| `festivals_van_khan_mung_n_sam_le_huong_hoa_t` | Văn khấn mùng {n}, sắm lễ hương hoa, trầu cau (có dữ liệu) |
| `festivals_sam_le` | Sắm lễ |
| `festivals_ca_nam` | Cả năm |
| `festivals_t4` | T4 |
| `festivals_th_n` | th {n} (có dữ liệu) |
| `festivals_ram_thang_n` | Rằm tháng {n} (có dữ liệu) |
| `festivals_n_thang_n_am_con_n_ngay` | {n} tháng {n} âm · còn {n} ngày (có dữ liệu) |
| `festivals_t7` | T7 |
| `festivals_tet_ong_cong_ong_tao` | Tết ông Công ông Táo |
| `festivals_n_thang_chap_am_con_n_ngay` | {n} tháng Chạp âm · còn {n} ngày (có dữ liệu) |
| `festivals_tet_nguyen_dan` | Tết Nguyên Đán |
| `festivals_mung_n_thang_gieng_am_con_n_ngay` | Mùng {n} tháng Giêng âm · còn {n} ngày (có dữ liệu) |
| `festivals_tet_nguyen_tieu` | Tết Nguyên Tiêu |
| `festivals_n_thang_gieng_am_con_n_ngay` | {n} tháng Giêng âm · còn {n} ngày (có dữ liệu) |
| `festivals_t2` | T2 |
| `festivals_thanh_minh_tao_mo` | Thanh minh, tảo mộ |
| `festivals_tiet_thanh_minh_con_n_ngay` | Tiết Thanh minh · còn {n} ngày (có dữ liệu) |
| `festivals_t6` | T6 |
| `festivals_tet_han_thuc` | Tết Hàn Thực |
| `festivals_hom_nay` | Hôm nay |
| `festivals_lich` | Lịch |
| `festivals_tu_tap` | Tu tập |
<!-- /auto -->

<!-- auto:a11y 5.1 -->
- Nhãn trình đọc màn hình: Tìm văn khấn (nút); Văn khấn (nút); Văn khấn (nút); Sắm lễ (nút); Rằm tháng 11 (nút); Tết ông Công ông Táo (nút); Tết Nguyên Đán (nút); Tết Nguyên Tiêu (nút); Thanh minh, tảo mộ (nút); Tết Hàn Thực (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- "Văn khấn" 156×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Văn khấn" 142×46 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Sắm lễ" 142×46 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Dòng dịp đọc một câu: "Tết ông Công ông Táo, Thứ Bảy 30 tháng 1, 23 tháng Chạp âm, còn 53 ngày".

## Màn 5.2 Trang dịp lễ (`FestivalScreen`)

<!-- auto:image 5.2 -->
![5.2 Trang dịp lễ](../design/screens/05.02_Festival.png)
<!-- /auto -->

<!-- auto:nav 5.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1110 dp, cuộn dọc.
- Vào từ: 3.7 Ngày lễ trong năm, 5.1 Dịp lễ, 11.4 Thông báo mẫu.
- Đi tới:
  - tap "Đánh dấu sắm lễ" → 5.3 Dịp lễ · đã đánh dấu
  - tap "Quay lại" → 5.1 Dịp lễ
  - tap "Văn khấn ông Công ông Táo" → 5.8 Văn khấn mùng 1
<!-- /auto -->

**Mục đích.** Ý nghĩa, thời gian, sắm lễ đánh dấu được, bài khấn, lưu ý và công tắc nhắc của một dịp (F06).

**Bố cục (tự trích)**

<!-- auto:layout 5.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 5.1 Dịp lễ
    - icon `caret-left` 24 dp
  - "Dịp lễ" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Chia sẻ", bo 24
    - icon `share-network` 24 dp
- **Glass** `16,92 · 328×225` · bo 20
  - "TẾT · 23 THÁNG CHẠP" · `LabelMediumBold` · `Accent/Red deep`
  - "Tết ông Công ông Táo" · `HeadlineLarge` · `Text/Primary`
  - "Thứ Bảy, 30/1/2027" · `BodyLargeSemiBold` · `Text/Body`
  - **Seal** `255,109 · 72×72` · bo 12
    - "53" · `Number30` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
  - "Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm …" · `BodyMedium` · `Text/Body`
- **Glass** `16,331 · 328×377` · bo 20
  - "Sắm lễ" · `TitleLarge` · `Text/Primary`
  - "0/5 đã có" · `LabelLargeSemiBold` · `Text/Muted`
  - **GlassTabs** `33,383 · 296×50` · bo 20
    - "Mâm mặn" · `BodyLargeBold` · `Primary/Deep`
    - "Mâm chay" · `BodyLargeMedium` · `Text/Muted`
  - **CheckRow** `33,437 · 294×53` · tắt
    - "Mũ ông Công, áo, hia (giấy)" · `BodyLargeMedium` · `Text/Primary`
    - "Một bộ cho mỗi vị" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,490 · 294×53` · tắt
    - "Cá chép" · `BodyLargeMedium` · `Text/Primary`
    - "Cá sống thả ở ao hồ sạch, hoặc cá giấy" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,543 · 294×51` · tắt
    - "Hương, hoa, nến, trầu cau" · `BodyLargeMedium` · `Text/Primary`
  - **CheckRow** `33,594 · 294×53` · tắt
    - "Mâm cỗ mặn: gà luộc, xôi, canh" · `BodyLargeMedium` · `Text/Primary`
    - "Chuyển sang mâm chay nếu nhà ăn chay" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,647 · 294×50` · tắt
    - "Rượu, nước, hoa quả" · `BodyLargeMedium` · `Text/Primary`
- "BÀI KHẤN" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,750 · 328×85` · bo 20
  - **Row** `33,753 · 294×79` · nhãn "Văn khấn ông Công ông Táo", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn ông Công ông Táo" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đọc trước mâm cúng, khoảng 4 phút" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- **Glass** `16,849 · 328×169` · bo 20
  - "Lưu ý" · `TitleLarge` · `Text/Primary`
  - icon `info` 18 dp
  - "Cúng trước 12 giờ trưa ngày 23 tháng Chạp." · `BodyMedium` · `Text/Body`
  - icon `info` 18 dp
  - "Thả cá ở nơi nước sạch, không thả cả túi ni lông." · `BodyMedium` · `Text/Body`
- **Group** `16,1032 · 328×85` · bo 20
  - **Row** `33,1035 · 294×79`
    - **Medal** `33,1059 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Nhắc dịp này" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trước 7 ngày và trước 1 ngày" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,1059 · 52×32` · nhãn "Nhắc dịp này", bật, bo 16
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy, cuộn dọc (khung 1110); thanh trên "Dịp lễ" + nút chia sẻ (`share-network`). Cuộn qua khối đầu thì thanh trên đổi nền kính và tiêu đề thành tên dịp (5.3).
- Khối đầu (kính): chữ nhỏ đỏ "TẾT · 23 THÁNG CHẠP" (`category` + ngày âm, viết hoa), tên dịp (tiêu đề 25), "Thứ Bảy, 30/1/2027", triện xanh 72 "53 ngày nữa" bên phải (≤ 30 ngày thì đỏ, như 4.1); câu ý nghĩa.
- Khối "Sắm lễ": tiêu đề + "0/5 đã có" bên phải (trong thẻ, luôn hiện khi có món); có `vegetarianOfferings` thì `AppSegmentedTabs` "Mâm mặn / Mâm chay"; các `AppCheckRow` (chữ + dòng ghi chú); cuối danh sách nút chữ "+ Thêm món" (quyết định 7); có ít nhất một món đã đánh thì thêm câu "Đánh dấu được giữ tới hết ngày 30/1/2027." (5.3).
- Khoảng cách theo bản vẽ (`festival_body` của nguồn bản vẽ): khối đầu đệm 16, câu ý nghĩa cách hàng trên 12 và chiếm cả bề ngang; các thẻ cách nhau 14, riêng thẻ sắm lễ tới nhãn "BÀI KHẤN" 18; nhãn nhóm cách thẻ 8; nhóm hàng (bài khấn, nhắc) đệm ngang 16 dọc 2; thẻ sắm lễ đệm 16 (đáy 10); thẻ "Lưu ý" có tiêu đề trong thẻ, mỗi dòng cách 5 trên dưới, icon 18 cách chữ 10 (quyết định 9).
- "BÀI KHẤN" (`AppSectionLabel`) + nhóm hàng: tên bài, "Đọc trước mâm cúng, khoảng 4 phút" (`minutes` của bài), icon `hd-scroll`, mũi tên.
- "Lưu ý" (kính): mỗi ý một hàng có icon `info`. Không có `tips` thì ẩn.
- `AppSwitchRow` "Nhắc dịp này" (chuông), dòng phụ theo `NotificationPrefs.occasionDaysBefore` ("Trước 7 ngày và trước 1 ngày").

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Chưa đánh dấu | Lần lễ này chưa đánh món nào | Như 5.2 |
| Đã đánh dấu | ≥ 1 món | Như 5.3: đếm "2/5 đã có", câu giữ tới hết ngày |
| Hôm nay là ngày lễ | `daysLeft == 0` | Triện "Hôm nay" |
| Ngày lễ đã qua trong năm | Mở từ dòng "đã qua" | Trang hiện lần tới (năm sau), danh sách đánh dấu trống |
| Không có quyền thông báo | Bật "Nhắc dịp này" khi chưa có quyền | Công tắc vẫn bật (lưu cài đặt); toast "Bật thông báo để được nhắc" + hành động "Bật" (xin quyền / mở cài đặt, như 2.8) |

**Dữ liệu**

| Phần | Nguồn |
|---|---|
| Dịp, lần tới | `ObserveOccasionsUseCase(today)` lọc theo `occasionId` |
| Đánh dấu | `ObserveOfferingChecklistUseCase(occasionId hoặc "occasionId:chay", instanceDate = ngày của lần tới)` |
| Bài khấn | `prayerIds` → tên, `minutes` của từng bài |
| Nhắc | `NotificationPrefs.occasionEnabled[occasionId]` (mặc định `isReminderDefault`), `occasionDaysBefore` |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Hàng sắm lễ | `ToggleOfferingItemUseCase` | Triện đỏ đóng xuống, gạch ngang (motion-spec mục 8), `haptic.toggle` |
| "Mâm mặn / Mâm chay" | Đổi danh sách đang xem (nhớ lựa chọn cho dịp này trong lần mở màn) | Kính chọn trượt |
| Hàng bài khấn | `PrayerDestination(prayerId, dateIso = ngày lễ)` | Đẩy màn |
| "Nhắc dịp này" | Ghi `NotificationPrefs`, `PlanRemindersUseCase` | `haptic.toggle` |
| Chia sẻ | Chia sẻ chữ: tên dịp, thứ ngày, ngày âm, danh sách sắm lễ đang xem (quyết định 3) | Bảng chia sẻ của hệ điều hành |

**Đo lường.** `occasion_view` (`occasion_id`, `days_to_occasion`) khi mở màn.

<!-- auto:actions 5.2 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 5.1 Dịp lễ |
| Chia sẻ | IconButton | 48×48 | trong màn |
| Mũ ông Công, áo, hia (giấy) | CheckRow | 294×53 | trong màn |
| Cá chép | CheckRow | 294×53 | trong màn |
| Hương, hoa, nến, trầu cau | CheckRow | 294×51 | trong màn |
| Mâm cỗ mặn: gà luộc, xôi, canh | CheckRow | 294×53 | trong màn |
| Rượu, nước, hoa quả | CheckRow | 294×50 | trong màn |
| Văn khấn ông Công ông Táo | Row | 294×79 | → 5.8 Văn khấn mùng 1 |
| Nhắc dịp này | Switch/On | 52×32 (mở rộng vùng chạm lên 48) | trong màn |
<!-- /auto -->

<!-- auto:strings 5.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `festival_dip_le` | Dịp lễ |
| `festival_tet_n_thang_chap` | TẾT · {n} THÁNG CHẠP (có dữ liệu) |
| `festival_tet_ong_cong_ong_tao` | Tết ông Công ông Táo |
| `festival_thu_bay_n_n_n` | Thứ Bảy, {n}/{n}/{n} (có dữ liệu) |
| `festival_ngay_nua` | ngày nữa |
| `festival_ngay_tien_tao_quan_ve_troi_gia_din` | Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm cúng trước giờ Ngọ. |
| `festival_sam_le` | Sắm lễ |
| `festival_n_n_da_co` | {n}/{n} đã có (có dữ liệu) |
| `festival_mam_man` | Mâm mặn |
| `festival_mam_chay` | Mâm chay |
| `festival_mu_ong_cong_ao_hia_giay` | Mũ ông Công, áo, hia (giấy) |
| `festival_mot_bo_cho_moi_vi` | Một bộ cho mỗi vị |
| `festival_ca_chep` | Cá chép |
| `festival_ca_song_tha_o_ao_ho_sach_hoac_ca_g` | Cá sống thả ở ao hồ sạch, hoặc cá giấy |
| `festival_huong_hoa_nen_trau_cau` | Hương, hoa, nến, trầu cau |
| `festival_mam_co_man_ga_luoc_xoi_canh` | Mâm cỗ mặn: gà luộc, xôi, canh |
| `festival_chuyen_sang_mam_chay_neu_nha_an_ch` | Chuyển sang mâm chay nếu nhà ăn chay |
| `festival_ruou_nuoc_hoa_qua` | Rượu, nước, hoa quả |
| `festival_bai_khan` | BÀI KHẤN |
| `festival_van_khan_ong_cong_ong_tao` | Văn khấn ông Công ông Táo |
| `festival_doc_truoc_mam_cung_khoang_n_phut` | Đọc trước mâm cúng, khoảng {n} phút (có dữ liệu) |
| `festival_luu_y` | Lưu ý |
| `festival_cung_truoc_n_gio_trua_ngay_n_thang` | Cúng trước {n} giờ trưa ngày {n} tháng Chạp. (có dữ liệu) |
| `festival_tha_ca_o_noi_nuoc_sach_khong_tha_c` | Thả cá ở nơi nước sạch, không thả cả túi ni lông. |
| `festival_nhac_dip_nay` | Nhắc dịp này |
| `festival_truoc_n_ngay_va_truoc_n_ngay` | Trước {n} ngày và trước {n} ngày (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 5.2 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Chia sẻ (nút); Mũ ông Công, áo, hia (giấy) (ô đánh dấu); Cá chép (ô đánh dấu); Hương, hoa, nến, trầu cau (ô đánh dấu); Mâm cỗ mặn: gà luộc, xôi, canh (ô đánh dấu); Rượu, nước, hoa quả (ô đánh dấu); Văn khấn ông Công ông Táo (nút); Nhắc dịp này (công tắc).
- "Nhắc dịp này" 52×32 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 5.3 Dịp lễ · đã đánh dấu

<!-- auto:image 5.3 -->
![5.3 Dịp lễ · đã đánh dấu](../design/screens/05.03_FestivalChecked.png)
<!-- /auto -->

<!-- auto:nav 5.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.2 Trang dịp lễ.
- Đi tới:
  - tap "Văn khấn ông Công ông Táo" → 5.8 Văn khấn mùng 1
  - tap "Quay lại" → 5.1 Dịp lễ
<!-- /auto -->

Cùng `FestivalScreen`, đã cuộn tới khối sắm lễ và có 2 món đã đánh. Thanh trên đổi nền kính, tiêu đề là tên dịp. Câu dưới danh sách: "Đánh dấu được giữ tới hết ngày 30/1/2027." (ngày của lần lễ; PRD F06: giữ tới hết ngày lễ).

<!-- auto:layout 5.3 -->
- **Glass** `16,-158 · 328×225` · bo 20
  - "TẾT · 23 THÁNG CHẠP" · `LabelMediumBold` · `Accent/Red deep`
  - "Tết ông Công ông Táo" · `HeadlineLarge` · `Text/Primary`
  - "Thứ Bảy, 30/1/2027" · `BodyLargeSemiBold` · `Text/Body`
  - **Seal** `255,-141 · 72×72` · bo 12
    - "53" · `Number30` · `Primary/Deep`
    - "ngày nữa" · `LabelSmallBold` · `Primary/Deep`
  - "Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm …" · `BodyMedium` · `Text/Body`
- **Glass** `16,81 · 328×403` · bo 20
  - "Sắm lễ" · `TitleLarge` · `Text/Primary`
  - "2/5 đã có" · `LabelLargeSemiBold` · `Text/Muted`
  - **GlassTabs** `33,133 · 296×50` · bo 20
    - "Mâm mặn" · `BodyLargeBold` · `Primary/Deep`
    - "Mâm chay" · `BodyLargeMedium` · `Text/Muted`
  - **CheckRow** `33,187 · 294×53` · tắt
    - "Mũ ông Công, áo, hia (giấy)" · `BodyLargeMedium` · `Text/Primary`
    - "Một bộ cho mỗi vị" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,240 · 294×53` · tắt
    - "Cá chép" · `BodyLargeMedium` · `Text/Primary`
    - "Cá sống thả ở ao hồ sạch, hoặc cá giấy" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,293 · 294×51` · bật
    - **Seal** `33,304 · 28×28` · bo 12
      - icon `check` 15 dp
    - "Hương, hoa, nến, trầu cau" · `BodyLargeMedium` · `Text/Muted`
  - **CheckRow** `33,344 · 294×53` · tắt
    - "Mâm cỗ mặn: gà luộc, xôi, canh" · `BodyLargeMedium` · `Text/Primary`
    - "Chuyển sang mâm chay nếu nhà ăn chay" · `BodySmall` · `Text/Muted`
  - **CheckRow** `33,397 · 294×50` · bật
    - **Seal** `33,408 · 28×28` · bo 12
      - icon `check` 15 dp
    - "Rượu, nước, hoa quả" · `BodyLargeMedium` · `Text/Muted`
  - "Đánh dấu được giữ tới hết ngày 30/1/2027." · `LabelLarge` · `Text/Muted`
- "BÀI KHẤN" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,526 · 328×85` · bo 20
  - **Row** `33,529 · 294×79` · nhãn "Văn khấn ông Công ông Táo", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn ông Công ông Táo" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đọc trước mâm cúng, khoảng 4 phút" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- **Glass** `16,625 · 328×169` · bo 20
  - "Lưu ý" · `TitleLarge` · `Text/Primary`
  - icon `info` 18 dp
  - "Cúng trước 12 giờ trưa ngày 23 tháng Chạp." · `BodyMedium` · `Text/Body`
  - icon `info` 18 dp
  - "Thả cá ở nơi nước sạch, không thả cả túi ni lông." · `BodyMedium` · `Text/Body`
- **Group** `16,808 · 328×85` · bo 20
  - **Row** `33,811 · 294×79`
    - **Medal** `33,835 · 32×32` · bo 50%
      - icon `bell-ringing` 17 dp
    - "Nhắc dịp này" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trước 7 ngày và trước 1 ngày" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,835 · 52×32` · nhãn "Nhắc dịp này", bật, bo 16
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 5.1 Dịp lễ
    - icon `caret-left` 24 dp
  - "Tết ông Công ông Táo" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Chia sẻ", bo 24
    - icon `share-network` 24 dp
<!-- /auto -->

<!-- auto:strings 5.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `festival_checked_tet_n_thang_chap` | TẾT · {n} THÁNG CHẠP (có dữ liệu) |
| `festival_checked_tet_ong_cong_ong_tao` | Tết ông Công ông Táo |
| `festival_checked_thu_bay_n_n_n` | Thứ Bảy, {n}/{n}/{n} (có dữ liệu) |
| `festival_checked_ngay_nua` | ngày nữa |
| `festival_checked_ngay_tien_tao_quan_ve_troi_gia_din` | Ngày tiễn Táo quân về trời. Gia đình dọn dẹp gian bếp, làm mâm cúng trước giờ Ngọ. |
| `festival_checked_sam_le` | Sắm lễ |
| `festival_checked_n_n_da_co` | {n}/{n} đã có (có dữ liệu) |
| `festival_checked_mam_man` | Mâm mặn |
| `festival_checked_mam_chay` | Mâm chay |
| `festival_checked_mu_ong_cong_ao_hia_giay` | Mũ ông Công, áo, hia (giấy) |
| `festival_checked_mot_bo_cho_moi_vi` | Một bộ cho mỗi vị |
| `festival_checked_ca_chep` | Cá chép |
| `festival_checked_ca_song_tha_o_ao_ho_sach_hoac_ca_g` | Cá sống thả ở ao hồ sạch, hoặc cá giấy |
| `festival_checked_huong_hoa_nen_trau_cau` | Hương, hoa, nến, trầu cau |
| `festival_checked_mam_co_man_ga_luoc_xoi_canh` | Mâm cỗ mặn: gà luộc, xôi, canh |
| `festival_checked_chuyen_sang_mam_chay_neu_nha_an_ch` | Chuyển sang mâm chay nếu nhà ăn chay |
| `festival_checked_ruou_nuoc_hoa_qua` | Rượu, nước, hoa quả |
| `festival_checked_danh_dau_duoc_giu_toi_het_ngay_n_n` | Đánh dấu được giữ tới hết ngày {n}/{n}/{n}. (có dữ liệu) |
| `festival_checked_bai_khan` | BÀI KHẤN |
| `festival_checked_van_khan_ong_cong_ong_tao` | Văn khấn ông Công ông Táo |
| `festival_checked_doc_truoc_mam_cung_khoang_n_phut` | Đọc trước mâm cúng, khoảng {n} phút (có dữ liệu) |
| `festival_checked_luu_y` | Lưu ý |
| `festival_checked_cung_truoc_n_gio_trua_ngay_n_thang` | Cúng trước {n} giờ trưa ngày {n} tháng Chạp. (có dữ liệu) |
| `festival_checked_tha_ca_o_noi_nuoc_sach_khong_tha_c` | Thả cá ở nơi nước sạch, không thả cả túi ni lông. |
| `festival_checked_nhac_dip_nay` | Nhắc dịp này |
| `festival_checked_truoc_n_ngay_va_truoc_n_ngay` | Trước {n} ngày và trước {n} ngày (có dữ liệu) |
<!-- /auto -->

## Màn 5.4 Văn khấn (`PrayersScreen`)

<!-- auto:image 5.4 -->
![5.4 Văn khấn](../design/screens/05.04_Prayers.png)
<!-- /auto -->

<!-- auto:nav 5.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.1 Dịp lễ, 5.5 Tìm văn khấn, 5.6 Tìm · không có kết quả, 5.7 Nhóm văn khấn, 5.8 Văn khấn mùng 1, 5.9 Văn khấn · chưa có tín chủ.
- Đi tới:
  - tap "Tìm văn khấn" → 5.5 Tìm văn khấn
  - tap "Dịp lễ" → 5.1 Dịp lễ
  - tap "Văn khấn mùng 1" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thần Tài" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn giỗ thường" → 5.8 Văn khấn mùng 1
  - tap "Mùng 1 và rằm" → 5.7 Nhóm văn khấn
  - tap "Tết" → 5.7 Nhóm văn khấn
  - tap "Tiết lễ trong năm" → 5.7 Nhóm văn khấn
  - tap "Giỗ" → 5.7 Nhóm văn khấn
  - tap "Nhà cửa và làm ăn" → 5.7 Nhóm văn khấn
  - tap "Gia đình" → 5.7 Nhóm văn khấn
  - tap "Thần linh trong nhà" → 5.7 Nhóm văn khấn
  - tap "Đi lễ chùa, đình, đền" → 5.7 Nhóm văn khấn
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Tìm, mở nhanh bài khấn yêu thích, bài vừa xem, hoặc theo nhóm (F07).

<!-- auto:layout 5.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lễ Việt" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Tìm văn khấn", bo 24, → 5.5 Tìm văn khấn
    - icon `magnifying-glass` 24 dp
- **GlassTabs** `16,86 · 328×50` · bo 20
  - **Link** "Dịp lễ" `21,91 · 156×40` · → 5.1 Dịp lễ
    - "Dịp lễ" · `BodyLargeMedium` · `Text/Muted`
  - "Văn khấn" · `BodyLargeBold` · `Primary/Deep`
- **Search** `16,146 · 328×52` · nhãn "Tìm văn khấn", bo 26, → 5.5 Tìm văn khấn
  - icon `magnifying-glass` 22 dp
  - "Tìm văn khấn" · `BodyLarge` · `Text/Muted`
- "Yêu thích" · `TitleLarge` · `Text/Primary`
- **Link** "Văn khấn mùng 1 Mùng 1 và rằm" `16,251 · 159×114` · nhãn "Văn khấn mùng 1", bo 18, → 5.8 Văn khấn mùng 1
  - icon `heart` 20 dp
  - "Văn khấn mùng 1" · `BodyMediumBold` · `Text/Primary`
  - "Mùng 1 và rằm" · `LabelLarge` · `Text/Muted`
- **Link** "Văn khấn Thần Tài Thần linh trong nhà" `185,251 · 159×114` · nhãn "Văn khấn Thần Tài", bo 18, → 5.8 Văn khấn mùng 1
  - icon `heart` 20 dp
  - "Văn khấn Thần Tài" · `BodyMediumBold` · `Text/Primary`
  - "Thần linh trong nhà" · `LabelLarge` · `Text/Muted`
- "Xem gần đây" · `TitleLarge` · `Text/Primary`
- **Group** `16,418 · 328×66` · bo 20
  - **Row** `33,421 · 294×60` · nhãn "Văn khấn giỗ thường", → 5.8 Văn khấn mùng 1
    - **Medal** `33,435 · 32×32` · bo 50%
      - icon `clock` 17 dp
    - "Văn khấn giỗ thường" · `BodyLargeSemiBold` · `Text/Primary`
    - "Đọc hôm qua · Giỗ" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "Theo nhóm" · `TitleLarge` · `Text/Primary`
- **Group** `16,537 · 328×422` · bo 20
  - **Row** `33,540 · 294×52` · nhãn "Mùng 1 và rằm", → 5.7 Nhóm văn khấn
    - icon `hd-moon-full` 32 dp
    - "Mùng 1 và rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - "8 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,592 · 294×52` · nhãn "Tết", → 5.7 Nhóm văn khấn
    - icon `hd-tray` 32 dp
    - "Tết" · `BodyLargeSemiBold` · `Text/Primary`
    - "10 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,644 · 294×52` · nhãn "Tiết lễ trong năm", → 5.7 Nhóm văn khấn
    - icon `hd-festival` 32 dp
    - "Tiết lễ trong năm" · `BodyLargeSemiBold` · `Text/Primary`
    - "9 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,696 · 294×52` · nhãn "Giỗ", → 5.7 Nhóm văn khấn
    - icon `hd-portrait` 32 dp
    - "Giỗ" · `BodyLargeSemiBold` · `Text/Primary`
    - "3 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,748 · 294×52` · nhãn "Nhà cửa và làm ăn", → 5.7 Nhóm văn khấn
    - **Medal** `33,758 · 32×32` · bo 50%
      - icon `shield-check` 17 dp
    - "Nhà cửa và làm ăn" · `BodyLargeSemiBold` · `Text/Primary`
    - "5 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,800 · 294×52` · nhãn "Gia đình", → 5.7 Nhóm văn khấn
    - **Medal** `33,810 · 32×32` · bo 50%
      - icon `heart` 17 dp
    - "Gia đình" · `BodyLargeSemiBold` · `Text/Primary`
    - "5 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,852 · 294×52` · nhãn "Thần linh trong nhà", → 5.7 Nhóm văn khấn
    - icon `hd-incense` 32 dp
    - "Thần linh trong nhà" · `BodyLargeSemiBold` · `Text/Primary`
    - "4 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,904 · 294×52` · nhãn "Đi lễ chùa, đình, đền", → 5.7 Nhóm văn khấn
    - icon `hd-bell` 32 dp
    - "Đi lễ chùa, đình, đền" · `BodyLargeSemiBold` · `Text/Primary`
    - "6 bài" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
- **BottomNav/Lễ Việt** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `93,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `179,717 · 85×58` · nhãn "Lễ Việt", bo 18, → 5.1 Dịp lễ
    - icon `hd-rites` 32 dp
    - "Lễ Việt" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Như 5.1 (cuộn, thanh trên "Lễ Việt" + kính lúp, nút chuyển "Dịp lễ / Văn khấn"; chạm "Dịp lễ" gọi `onSelectTab(FESTIVALS)`).
- `AppSearchField` chỉ để bấm (không gõ ở đây) → 5.5.
- "Yêu thích": thẻ kính bo 18 cao ≥ 96 (tim đỏ, tên bài, nhóm), hai thẻ một hàng; nhiều hơn thì thêm hàng (lưới 2 cột). Chưa có bài yêu thích thì ẩn mục.
- "Xem gần đây": nhóm hàng (icon đồng hồ, tên bài, "Đọc hôm qua · Giỗ"), tối đa 3 bài. Chưa có thì ẩn mục.
- "Theo nhóm": 8 nhóm theo Phụ lục B của PRD, mỗi hàng icon + tên + "8 bài" + mũi tên, cao ≥ 52.

**Dữ liệu.** `ObservePrayerFavoritesUseCase`, `ObserveRecentPrayersUseCase(limit = 3)` (thời điểm đọc hiện "Đọc hôm nay" / "Đọc hôm qua" / "Đọc 3 ngày trước" / "Đọc ngày 1/12"), `GetPrayerCategoriesUseCase` (tên, số bài, icon).

| Phần tử | Việc làm |
|---|---|
| Ô tìm / kính lúp | `PrayerSearchDestination` |
| Thẻ yêu thích, hàng gần đây | `PrayerDestination(prayerId)` (ngày điền mặc định là hôm nay) |
| Nhóm | `PrayerCategoryDestination(categoryId)` |

<!-- auto:actions 5.4 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Tìm văn khấn | IconButton | 48×48 | → 5.5 Tìm văn khấn |
| Dịp lễ | Link | 156×40 (mở rộng vùng chạm lên 48) | → 5.1 Dịp lễ |
| Tìm văn khấn | Search | 328×52 | → 5.5 Tìm văn khấn |
| Văn khấn mùng 1 | Link | 159×114 | → 5.8 Văn khấn mùng 1 |
| Văn khấn Thần Tài | Link | 159×114 | → 5.8 Văn khấn mùng 1 |
| Văn khấn giỗ thường | Row | 294×60 | → 5.8 Văn khấn mùng 1 |
| Mùng 1 và rằm | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Tết | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Tiết lễ trong năm | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Giỗ | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Nhà cửa và làm ăn | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Gia đình | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Thần linh trong nhà | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Đi lễ chùa, đình, đền | Row | 294×52 | → 5.7 Nhóm văn khấn |
| Hôm nay | Link | 83×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 85×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
<!-- /auto -->

<!-- auto:strings 5.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayers_le_viet` | Lễ Việt |
| `prayers_dip_le` | Dịp lễ |
| `prayers_van_khan` | Văn khấn |
| `prayers_tim_van_khan` | Tìm văn khấn |
| `prayers_yeu_thich` | Yêu thích |
| `prayers_van_khan_mung_n` | Văn khấn mùng {n} (có dữ liệu) |
| `prayers_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `prayers_van_khan_than_tai` | Văn khấn Thần Tài |
| `prayers_than_linh_trong_nha` | Thần linh trong nhà |
| `prayers_xem_gan_day` | Xem gần đây |
| `prayers_van_khan_gio_thuong` | Văn khấn giỗ thường |
| `prayers_doc_hom_qua_gio` | Đọc hôm qua · Giỗ |
| `prayers_theo_nhom` | Theo nhóm |
| `prayers_n_bai` | {n} bài (có dữ liệu) |
| `prayers_tet` | Tết |
| `prayers_tiet_le_trong_nam` | Tiết lễ trong năm |
| `prayers_gio` | Giỗ |
| `prayers_nha_cua_va_lam_an` | Nhà cửa và làm ăn |
| `prayers_gia_dinh` | Gia đình |
| `prayers_di_le_chua_dinh_den` | Đi lễ chùa, đình, đền |
| `prayers_hom_nay` | Hôm nay |
| `prayers_lich` | Lịch |
| `prayers_tu_tap` | Tu tập |
<!-- /auto -->

<!-- auto:a11y 5.4 -->
- Nhãn trình đọc màn hình: Tìm văn khấn (nút); Dịp lễ (nút); Tìm văn khấn (nút); Văn khấn mùng 1 (nút); Văn khấn Thần Tài (nút); Văn khấn giỗ thường (nút); Mùng 1 và rằm (nút); Tết (nút); Tiết lễ trong năm (nút); Giỗ (nút); Nhà cửa và làm ăn (nút); Gia đình (nút); Thần linh trong nhà (nút); Đi lễ chùa, đình, đền (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- "Dịp lễ" 156×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 5.5 Tìm văn khấn (`PrayerSearchScreen`)

<!-- auto:image 5.5 -->
![5.5 Tìm văn khấn](../design/screens/05.05_PrayerSearch.png)
<!-- /auto -->

<!-- auto:nav 5.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.1 Dịp lễ, 5.4 Văn khấn.
- Đi tới:
  - auto "Không có kết quả" → 5.6 Tìm · không có kết quả
  - tap "Quay lại" → 5.4 Văn khấn
  - tap "Văn khấn rằm" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn rằm tháng Giêng" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn rằm tháng 7" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thần Tài ngày rằm" → 5.8 Văn khấn mùng 1
<!-- /auto -->

**Mục đích.** Tìm cả khi gõ không dấu (F07: "van khan ram" ra bài khấn rằm trong 3 kết quả đầu).

<!-- auto:layout 5.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,34 · 45×48` · nhãn "Quay lại", bo 24, → 5.4 Văn khấn
  - icon `caret-left` 24 dp
- **Search** `51,32 · 293×52` · bo 26
  - icon `magnifying-glass` 22 dp
  - **Button** `297,38 · 40×40` · nhãn "Xoá chữ đã nhập"
    - icon `x` 18 dp
- "4 bài · tìm cả khi gõ không dấu" · `BodySmall` · `Text/Muted`
- **Group** `16,132 · 328×271` · bo 20
  - **Row** `33,135 · 294×61` · nhãn "Văn khấn rằm", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn rằm" · `BodyLargeBold` · `Primary/Deep`
    - "Mùng 1 và rằm · gia tiên" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,196 · 294×61` · nhãn "Văn khấn rằm tháng Giêng", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn rằm tháng Giêng" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tiết lễ trong năm" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,257 · 294×61` · nhãn "Văn khấn rằm tháng 7", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn rằm tháng 7" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tiết lễ trong năm · Vu Lan" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,318 · 294×82` · nhãn "Văn khấn Thần Tài ngày rằm", → 5.8 Văn khấn mùng 1
    - icon `hd-scroll` 32 dp
    - "Văn khấn Thần Tài ngày rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Thần linh trong nhà" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy không có tiêu đề: nút ‹ và `AppSearchField` cùng hàng (bàn phím mở sẵn khi vào màn); dòng "4 bài · tìm cả khi gõ không dấu"; nhóm hàng kết quả (icon `hd-scroll`, tên bài với phần khớp tô `Primary/Deep` trên nền `Primary/Main` nhạt, dòng phụ là nhóm).

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Chưa gõ | Ô trống | Không có danh sách; dưới ô là "Theo nhóm" dạng chip như 5.6 (quyết định 4) |
| Có kết quả | `SearchPrayersUseCase(query)` trả ≥ 1 | Như 5.5 |
| Không có kết quả | Trả rỗng | 5.6 |
| Đang tìm | Gõ xong 200 ms mới tìm; kết quả cũ giữ tới khi có kết quả mới | Không vòng xoay |

| Tương tác | Việc làm |
|---|---|
| Gõ | Tìm lại sau 200 ms dừng gõ; bỏ dấu, không phân biệt hoa thường (`foldVietnamese`, chỉ mục FTS) |
| Nút xoá chữ | Xoá ô, giữ bàn phím |
| Hàng kết quả | `PrayerDestination(prayerId)`; ẩn bàn phím |

**Đo lường.** `search` (`screen = prayers`, `query_length`, `result_count`) khi kết quả đứng yên 1 giây với ô có ≥ 2 ký tự, tối đa một lần cho mỗi chuỗi tìm (không gửi chữ đã gõ, PRD mục 13).

<!-- auto:actions 5.5 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 45×48 (mở rộng vùng chạm lên 48) | → 5.4 Văn khấn |
| Xoá chữ đã nhập | Button | 40×40 (mở rộng vùng chạm lên 48) | trong màn |
| Văn khấn rằm | Row | 294×61 | → 5.8 Văn khấn mùng 1 |
| Văn khấn rằm tháng Giêng | Row | 294×61 | → 5.8 Văn khấn mùng 1 |
| Văn khấn rằm tháng 7 | Row | 294×61 | → 5.8 Văn khấn mùng 1 |
| Văn khấn Thần Tài ngày rằm | Row | 294×82 | → 5.8 Văn khấn mùng 1 |
<!-- /auto -->

<!-- auto:strings 5.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayer_search_n_bai_tim_ca_khi_go_khong_dau` | {n} bài · tìm cả khi gõ không dấu (có dữ liệu) |
| `prayer_search_van_khan_ram` | Văn khấn rằm |
| `prayer_search_mung_n_va_ram_gia_tien` | Mùng {n} và rằm · gia tiên (có dữ liệu) |
| `prayer_search_van_khan_ram_thang_gieng` | Văn khấn rằm tháng Giêng |
| `prayer_search_tiet_le_trong_nam` | Tiết lễ trong năm |
| `prayer_search_van_khan_ram_thang_n` | Văn khấn rằm tháng {n} (có dữ liệu) |
| `prayer_search_tiet_le_trong_nam_vu_lan` | Tiết lễ trong năm · Vu Lan |
| `prayer_search_van_khan_than_tai_ngay_ram` | Văn khấn Thần Tài ngày rằm |
| `prayer_search_than_linh_trong_nha` | Thần linh trong nhà |
<!-- /auto -->

<!-- auto:a11y 5.5 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Xoá chữ đã nhập (nút); Văn khấn rằm (nút); Văn khấn rằm tháng Giêng (nút); Văn khấn rằm tháng 7 (nút); Văn khấn Thần Tài ngày rằm (nút).
- "Quay lại" 45×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Xoá chữ đã nhập" 40×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Số kết quả đọc lại sau mỗi lần đổi ("4 bài") bằng `liveRegion` lịch sự.

## Màn 5.6 Tìm · không có kết quả

<!-- auto:image 5.6 -->
![5.6 Tìm · không có kết quả](../design/screens/05.06_PrayerSearchEmpty.png)
<!-- /auto -->

<!-- auto:nav 5.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.5 Tìm văn khấn.
- Đi tới:
  - tap "Quay lại" → 5.4 Văn khấn
  - tap "Mùng 1 và rằm" → 5.7 Nhóm văn khấn
  - tap "Tết" → 5.7 Nhóm văn khấn
  - tap "Tiết lễ trong năm" → 5.7 Nhóm văn khấn
  - tap "Giỗ" → 5.7 Nhóm văn khấn
  - tap "Nhà cửa và làm ăn" → 5.7 Nhóm văn khấn
  - tap "Gia đình" → 5.7 Nhóm văn khấn
<!-- /auto -->

Cùng `PrayerSearchScreen`. `AppEmptyState` trong khối kính: kính lúp 44 `Primary/Main`, "Chưa có bài phù hợp", "Thử từ khác, hoặc xem theo nhóm bên dưới.", chip 6 nhóm đầu (cao 38, vùng chạm 48) → `PrayerCategoryDestination`.

<!-- auto:layout 5.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **IconButton** `4,34 · 45×48` · nhãn "Quay lại", bo 24, → 5.4 Văn khấn
  - icon `caret-left` 24 dp
- **Search** `51,32 · 293×52` · bo 26
  - icon `magnifying-glass` 22 dp
  - **Button** `297,38 · 40×40` · nhãn "Xoá chữ đã nhập"
    - icon `x` 18 dp
- **Glass** `16,130 · 328×341` · bo 24
  - **Empty** `39,153 · 282×295`
    - icon `magnifying-glass` 44 dp
    - "Chưa có bài phù hợp" · `HeadlineMedium` · `Text/Primary`
    - "Thử từ khác, hoặc xem theo nhóm bên dưới." · `BodyMedium` · `Text/Muted`
    - **Chip/Off** `86,318 · 127×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Mùng 1 và rằm" · `BodySmallMedium` · `Text/Body`
    - **Chip/Off** `220,318 · 54×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Tết" · `BodySmallMedium` · `Text/Body`
    - **Chip/Off** `76,364 · 146×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Tiết lễ trong năm" · `BodySmallMedium` · `Text/Body`
    - **Chip/Off** `229,364 · 55×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Giỗ" · `BodySmallMedium` · `Text/Body`
    - **Chip/Off** `57,410 · 150×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Nhà cửa và làm ăn" · `BodySmallMedium` · `Text/Body`
    - **Chip/Off** `216,410 · 87×38` · bo 14, → 5.7 Nhóm văn khấn
      - "Gia đình" · `BodySmallMedium` · `Text/Body`
<!-- /auto -->

<!-- auto:strings 5.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayer_search_empty_chua_co_bai_phu_hop` | Chưa có bài phù hợp |
| `prayer_search_empty_thu_tu_khac_hoac_xem_theo_nhom_ben` | Thử từ khác, hoặc xem theo nhóm bên dưới. |
| `prayer_search_empty_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `prayer_search_empty_tet` | Tết |
| `prayer_search_empty_tiet_le_trong_nam` | Tiết lễ trong năm |
| `prayer_search_empty_gio` | Giỗ |
| `prayer_search_empty_nha_cua_va_lam_an` | Nhà cửa và làm ăn |
| `prayer_search_empty_gia_dinh` | Gia đình |
<!-- /auto -->

## Màn 5.7 Nhóm văn khấn (`PrayerCategoryScreen`)

<!-- auto:image 5.7 -->
![5.7 Nhóm văn khấn](../design/screens/05.07_PrayerCategory.png)
<!-- /auto -->

<!-- auto:nav 5.7 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.4 Văn khấn, 5.6 Tìm · không có kết quả.
- Đi tới:
  - tap "Quay lại" → 5.4 Văn khấn
  - tap "Văn khấn mùng 1 (gia tiên)" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn rằm (gia tiên)" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thổ Công mùng 1" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thần Tài mùng 1" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thổ Công ngày rằm" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn Thần Tài ngày rằm" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn cúng chúng sinh" → 5.8 Văn khấn mùng 1
  - tap "Văn khấn dâng sao giải hạn" → 5.8 Văn khấn mùng 1
<!-- /auto -->

Màn đẩy; tiêu đề là tên nhóm; dòng "8 bài · chạm tim để thêm vào Yêu thích"; nhóm hàng: tên bài, dòng phụ "Sáng mùng 1 · 3 phút" (`whenToUse` ngắn + `minutes`), tim bên phải (đỏ khi yêu thích, `Text/Faint` khi không). Chạm hàng → `PrayerDestination(prayerId)`; chạm tim → `ToggleFavoriteUseCase`, tim nảy (phóng 1,2 → 1, 200 ms), `haptic.toggle`, toast "Đã thêm vào Yêu thích" / "Đã bỏ khỏi Yêu thích".

Dữ liệu thật (gói nội dung `0.2.0`, Khang chốt 22/12/2026): hàng cuối nhóm "Mùng 1 và rằm" là "Văn khấn ban Phật tại gia" (dòng phụ "Mùng 1 và rằm, ở ban Phật · 3 phút"), thay cho "Văn khấn dâng sao giải hạn" của bản vẽ, vì văn bản 033/CV-HĐTS của Giáo hội Phật giáo Việt Nam nói dâng sao không phải nghi lễ Phật giáo (`plans/van-khan-dan-y.md` mục 6). Các khối tự trích bên dưới còn chữ cũ tới lần sửa nguồn bản vẽ và chạy lại pipeline.

<!-- auto:layout 5.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 5.4 Văn khấn
    - icon `caret-left` 24 dp
  - "Mùng 1 và rằm" · `HeadlineSmall` · `Text/Primary`
- "8 bài · chạm tim để thêm vào Yêu thích" · `BodySmall` · `Text/Muted`
- **Group** `16,118 · 328×493` · bo 20
  - **Row** `33,121 · 294×61` · nhãn "Văn khấn mùng 1 (gia tiên)", → 5.8 Văn khấn mùng 1
    - "Văn khấn mùng 1 (gia tiên)" · `BodyLargeSemiBold` · `Text/Primary`
    - "Sáng mùng 1 · 3 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,182 · 294×61` · nhãn "Văn khấn rằm (gia tiên)", → 5.8 Văn khấn mùng 1
    - "Văn khấn rằm (gia tiên)" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ngày rằm · 3 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,243 · 294×61` · nhãn "Văn khấn Thổ Công mùng 1", → 5.8 Văn khấn mùng 1
    - "Văn khấn Thổ Công mùng 1" · `BodyLargeSemiBold` · `Text/Primary`
    - "Sáng mùng 1 · 2 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,304 · 294×61` · nhãn "Văn khấn Thần Tài mùng 1", → 5.8 Văn khấn mùng 1
    - "Văn khấn Thần Tài mùng 1" · `BodyLargeSemiBold` · `Text/Primary`
    - "Sáng mùng 1 · 2 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,365 · 294×61` · nhãn "Văn khấn Thổ Công ngày rằm", → 5.8 Văn khấn mùng 1
    - "Văn khấn Thổ Công ngày rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ngày rằm · 2 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,426 · 294×61` · nhãn "Văn khấn Thần Tài ngày rằm", → 5.8 Văn khấn mùng 1
    - "Văn khấn Thần Tài ngày rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ngày rằm · 2 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,487 · 294×61` · nhãn "Văn khấn cúng chúng sinh", → 5.8 Văn khấn mùng 1
    - "Văn khấn cúng chúng sinh" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mùng 2 và 16 · 4 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
  - **Row** `33,548 · 294×60` · nhãn "Văn khấn dâng sao giải hạn", → 5.8 Văn khấn mùng 1
    - "Văn khấn dâng sao giải hạn" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tuỳ tháng · 5 phút" · `BodySmall` · `Text/Muted`
    - icon `heart` 20 dp
<!-- /auto -->

<!-- auto:strings 5.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayer_category_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `prayer_category_n_bai_cham_tim_de_them_vao_yeu_thi` | {n} bài · chạm tim để thêm vào Yêu thích (có dữ liệu) |
| `prayer_category_van_khan_mung_n_gia_tien` | Văn khấn mùng {n} (gia tiên) (có dữ liệu) |
| `prayer_category_sang_mung_n_n_phut` | Sáng mùng {n} · {n} phút (có dữ liệu) |
| `prayer_category_van_khan_ram_gia_tien` | Văn khấn rằm (gia tiên) |
| `prayer_category_ngay_ram_n_phut` | Ngày rằm · {n} phút (có dữ liệu) |
| `prayer_category_van_khan_tho_cong_mung_n` | Văn khấn Thổ Công mùng {n} (có dữ liệu) |
| `prayer_category_van_khan_than_tai_mung_n` | Văn khấn Thần Tài mùng {n} (có dữ liệu) |
| `prayer_category_van_khan_tho_cong_ngay_ram` | Văn khấn Thổ Công ngày rằm |
| `prayer_category_van_khan_than_tai_ngay_ram` | Văn khấn Thần Tài ngày rằm |
| `prayer_category_van_khan_cung_chung_sinh` | Văn khấn cúng chúng sinh |
| `prayer_category_mung_n_va_n_n_phut` | Mùng {n} và {n} · {n} phút (có dữ liệu) |
| `prayer_category_van_khan_dang_sao_giai_han` | Văn khấn dâng sao giải hạn |
| `prayer_category_tuy_thang_n_phut` | Tuỳ tháng · {n} phút (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 5.7 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Văn khấn mùng 1 (gia tiên) (nút); Văn khấn rằm (gia tiên) (nút); Văn khấn Thổ Công mùng 1 (nút); Văn khấn Thần Tài mùng 1 (nút); Văn khấn Thổ Công ngày rằm (nút); Văn khấn Thần Tài ngày rằm (nút); Văn khấn cúng chúng sinh (nút); Văn khấn dâng sao giải hạn (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Tim là nút riêng (vùng chạm 48), nhãn "Thêm Văn khấn mùng 1 vào Yêu thích" / "Bỏ … khỏi Yêu thích", trạng thái `selected`.

## Màn 5.8 Văn khấn (`PrayerScreen`)

<!-- auto:image 5.8 -->
![5.8 Văn khấn mùng 1](../design/screens/05.08_Prayer.png)
<!-- /auto -->

<!-- auto:nav 5.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 4.7 Trang ngày giỗ, 5.1 Dịp lễ, 5.2 Trang dịp lễ, 5.3 Dịp lễ · đã đánh dấu, 5.4 Văn khấn, 5.5 Tìm văn khấn, 5.7 Nhóm văn khấn, 11.4 Thông báo mẫu.
- Đi tới:
  - auto "Chưa nhập tín chủ" → 5.9 Văn khấn · chưa có tín chủ
  - tap "Quay lại" → 5.4 Văn khấn
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm" → 6.6 Báo sai chữ
  - tap "Đổi ngày" → 2.4 Chọn ngày
<!-- /auto -->

**Mục đích.** Đọc bài khấn đã điền sẵn ngày âm, năm can chi, tín chủ (F07), trong khung đọc chung (F08, luồng 6).

<!-- auto:layout 5.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 5.4 Văn khấn
    - icon `caret-left` 24 dp
  - **IconButton** `212,32 · 48×48` · nhãn "Yêu thích", bo 24
    - icon `heart` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "Văn khấn mùng 1" · `HeadlineLarge` · `Text/Primary`
- "Mùng 1 và rằm" · `BodySmallSemiBold` · `Text/Muted`
- icon `calendar-blank` 22 dp
- "Điền theo ngày mùng 1 tháng 11, Bính Ngọ" · `BodySmall` · `Text/Body`
  - "9/12/2026" · `BodySmallBold` · `Text/Primary`
- **Button/Text** `267,181 · 62×48` · → 2.4 Chọn ngày
  - "Đổi ngày" · `BodyMediumBold` · `Primary/Main`
- **Fold** `31,240 · 298×50`
  - "Dùng khi nào" · `BodyLargeBold` · `Text/Primary`
  - icon `caret-down` 20 dp
- **Fold** `31,290 · 298×50`
  - "Sắm lễ" · `BodyLargeBold` · `Text/Primary`
  - icon `caret-down` 20 dp
- "Lời khấn" · `TitleLarge` · `Primary/Deep`
- "Nam mô A Di Đà Phật!" · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "(3 lần)" · `BodySmallMedium` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Con kính lạy chín phương Trời, mười phương chư Phật, chư Phật m…" · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Hôm nay là ngày ." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "mùng 1 tháng 11 năm Bính Ngọ" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
- "Tín chủ con là , ngụ tại ." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "Nguyễn Văn An" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
  - "…" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
- "Thành tâm sửa biện hương hoa lễ vật, kính dâng trước án." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
<!-- /auto -->

**Ghi chú bố cục**

- Màn đẩy; thanh trên không tiêu đề: ‹, tim (yêu thích), `text-aa` (→ 6.2 `AppReaderSettingsSheet`), dấu ba chấm (→ sheet "Thêm", quyết định 2).
- Trang giấy (kính 0,8 bo trên 22, viền trong `Primary/Main` 0,16) liền xuống đáy, cuộn trong trang: tên bài (giữa, tiêu đề 27), nhóm; hàng "Điền theo ngày 9/12/2026 / mùng 1 tháng 11, Bính Ngọ" (icon lịch, nút chữ "Đổi ngày" → `AppDatePickerSheet` của 2.4); hai `AppFoldRow` "Dùng khi nào", "Sắm lễ" (thu gọn sẵn); nhãn "Lời khấn"; lời khấn theo cài đặt đọc (cỡ chữ, nền, giãn dòng của luồng 6).
- Chỗ đã điền (ngày âm, năm can chi, tên tín chủ, địa chỉ, tên người đã khuất) tô nhẹ nền `Primary/Main` 0,12 bo 4; chỗ thiếu dữ liệu là "…" cùng kiểu tô (PRD F07).
- Ngày điền mặc định: `dateIso` của destination nếu có (mở từ dịp lễ, ngày giỗ), không thì hôm nay.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đủ tín chủ | `DevoteePrefs` có họ tên | Như 5.8 (địa chỉ thiếu thì "…") |
| Chưa có tín chủ | `DevoteePrefs.fullName` trống | 5.9: thẻ "Thêm họ tên, địa chỉ…" + "Thêm" dưới hàng ngày |
| Có người đã khuất | Mở từ 4.7 (`deceasedId`) | Điền tên, quan hệ người đã khuất vào chỗ của bài |
| Tiếp tục đọc | Đã đọc dở bài này | Thanh "Tiếp tục từ đoạn …" (6.7) |
| Bài không còn | Gói nội dung mới bỏ bài | Toast "Mục này không còn", về màn trước |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Tim | `ToggleFavoriteUseCase(prayer, id)` | Tim nảy, toast như 5.7 |
| "Đổi ngày" | Mở `AppDatePickerSheet` (chọn dương hoặc âm như 2.4); "Xem ngày này" điền lại lời khấn | Chỗ điền mờ chéo 150 ms |
| "Thêm" (5.9) | `navigateTo(DevoteeInfoDestination)` (10.5); quay lại thì điền ngay | |
| Fold "Dùng khi nào", "Sắm lễ" | Mở / thu | `motion.base` |
| Aa | 6.2 | Sheet |
| Ba chấm | Sheet "Thêm": "Chia sẻ lời khấn" (chữ đã điền), "Báo sai chữ" (6.6) | Sheet |

**Đo lường.** `prayer_view` (`prayer_id`, `source`: `festival` / `memorial` / `category` / `search` / `favorite` / `recent` / `today` / `notification`) khi mở màn.

<!-- auto:actions 5.8 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 5.4 Văn khấn |
| Yêu thích | IconButton | 48×48 | trong màn |
| Cỡ chữ và nền đọc | IconButton | 48×48 | → 6.2 Cài đặt đọc |
| Thêm | IconButton | 48×48 | → 6.6 Báo sai chữ |
| Đổi ngày | Button/Text | 62×48 | → 2.4 Chọn ngày |
| Dùng khi nào | Fold | 298×50 | trong màn |
| Sắm lễ | Fold | 298×50 | trong màn |
<!-- /auto -->

<!-- auto:strings 5.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayer_van_khan_mung_n` | Văn khấn mùng {n} (có dữ liệu) |
| `prayer_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `prayer_dien_theo_ngay_mung_n_thang_n_binh` | Điền theo ngày mùng {n} tháng {n}, Bính Ngọ (có dữ liệu) |
| `prayer_doi_ngay` | Đổi ngày |
| `prayer_dung_khi_nao` | Dùng khi nào |
| `prayer_sam_le` | Sắm lễ |
| `prayer_loi_khan` | Lời khấn |
<!-- /auto -->

<!-- auto:a11y 5.8 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Yêu thích (nút); Cỡ chữ và nền đọc (nút); Thêm (nút); Đổi ngày (nút); Dùng khi nào (nút); Sắm lễ (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Chỗ đã điền đọc liền trong câu (không tách nút); "…" đọc là "chưa có".

## Màn 5.9 Văn khấn · chưa có tín chủ

<!-- auto:image 5.9 -->
![5.9 Văn khấn · chưa có tín chủ](../design/screens/05.09_PrayerNoDevotee.png)
<!-- /auto -->

<!-- auto:nav 5.9 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.8 Văn khấn mùng 1.
- Đi tới:
  - tap "Quay lại" → 5.4 Văn khấn
  - tap "Cỡ chữ và nền đọc" → 6.2 Cài đặt đọc
  - tap "Thêm" → 6.6 Báo sai chữ
  - tap "Đổi ngày" → 2.4 Chọn ngày
  - tap "Thêm" → 10.5 Thông tin tín chủ
<!-- /auto -->

Cùng `PrayerScreen`, `DevoteePrefs.fullName` trống. Thẻ kính xanh (icon `user`, "Thêm họ tên, địa chỉ để điền sẵn vào lời khấn", nút chữ "Thêm" → 10.5) dưới hàng "Điền theo ngày"; chỗ tên, địa chỉ trong lời khấn là "…". Thẻ không có nút đóng; nhập xong ở 10.5 thì thẻ biến mất.

<!-- auto:layout 5.9 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 5.4 Văn khấn
    - icon `caret-left` 24 dp
  - **IconButton** `212,32 · 48×48` · nhãn "Yêu thích", bo 24
    - icon `heart` 24 dp
  - **IconButton** `260,32 · 48×48` · nhãn "Cỡ chữ và nền đọc", bo 24, → 6.2 Cài đặt đọc
    - icon `text-aa` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Thêm", bo 24, → 6.6 Báo sai chữ
    - icon `dots-three-vertical` 24 dp
- "Văn khấn mùng 1" · `HeadlineLarge` · `Text/Primary`
- "Mùng 1 và rằm" · `BodySmallSemiBold` · `Text/Muted`
- icon `calendar-blank` 22 dp
- "Điền theo ngày mùng 1 tháng 11, Bính Ngọ" · `BodySmall` · `Text/Body`
  - "9/12/2026" · `BodySmallBold` · `Text/Primary`
- **Button/Text** `267,181 · 62×48` · → 2.4 Chọn ngày
  - "Đổi ngày" · `BodyMediumBold` · `Primary/Main`
- icon `user` 22 dp
- "Thêm họ tên, địa chỉ để điền sẵn vào lời khấn" · `BodySmallSemiBold` · `Text/Primary`
- **Button/Text** `275,257 · 41×48` · → 10.5 Thông tin tín chủ
  - "Thêm" · `BodyMediumBold` · `Primary/Main`
- **Fold** `31,320 · 298×50`
  - "Dùng khi nào" · `BodyLargeBold` · `Text/Primary`
  - icon `caret-down` 20 dp
- **Fold** `31,370 · 298×50`
  - "Sắm lễ" · `BodyLargeBold` · `Text/Primary`
  - icon `caret-down` 20 dp
- "Lời khấn" · `TitleLarge` · `Primary/Deep`
- "Nam mô A Di Đà Phật!" · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "(3 lần)" · `BodySmallMedium` · `Text/Muted` · nội dung từ gói (chữ mẫu)
- "Con kính lạy chín phương Trời, mười phương chư Phật, chư Phật m…" · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
- "Hôm nay là ngày ." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "mùng 1 tháng 11 năm Bính Ngọ" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
- "Tín chủ con là , ngụ tại ." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
  - "…" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
  - "…" · `TitleLarge` · `Primary/Deep` · nội dung từ gói (chữ mẫu)
- "Thành tâm sửa biện hương hoa lễ vật, kính dâng trước án." · `ReadingMedium` · `Text/Primary` · nội dung từ gói (chữ mẫu)
<!-- /auto -->

<!-- auto:strings 5.9 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `prayer_no_devotee_van_khan_mung_n` | Văn khấn mùng {n} (có dữ liệu) |
| `prayer_no_devotee_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `prayer_no_devotee_dien_theo_ngay_mung_n_thang_n_binh` | Điền theo ngày mùng {n} tháng {n}, Bính Ngọ (có dữ liệu) |
| `prayer_no_devotee_doi_ngay` | Đổi ngày |
| `prayer_no_devotee_them_ho_ten_dia_chi_de_dien_san_va` | Thêm họ tên, địa chỉ để điền sẵn vào lời khấn |
| `prayer_no_devotee_them` | Thêm |
| `prayer_no_devotee_dung_khi_nao` | Dùng khi nào |
| `prayer_no_devotee_sam_le` | Sắm lễ |
| `prayer_no_devotee_loi_khan` | Lời khấn |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Mùng 1, rằm là dịp hằng tháng; liệt kê cả 24 lần thì danh sách "Cả năm" ngập | Mỗi loại chỉ hiện lần gần nhất; lần đã ở "Trong 14 ngày tới" thì không lặp lại | Đúng bản vẽ 5.1 (sau "Rằm tháng 11" là Tết ông Công ông Táo, không có mùng 1, rằm tháng Chạp) |
| 2 | 5.8 cần "chia sẻ dạng chữ" (user-flow) mà bản vẽ chỉ có nút ba chấm dẫn tới 6.6 | Ba chấm mở sheet "Thêm" hai hàng: "Chia sẻ lời khấn", "Báo sai chữ" | Giữ thanh trên gọn như bản vẽ; dùng chung cho màn đọc kinh (luồng 6) |
| 3 | 5.2 có nút chia sẻ, PRD không nói chia sẻ gì | Chia sẻ chữ: tên dịp, ngày, sắm lễ đang xem | Người dùng hay gửi danh sách sắm lễ cho người nhà |
| 4 | 5.5 khi ô còn trống chưa vẽ | Hiện chip các nhóm như 5.6 | Không để màn trống |
| 5 | 5.2 có nút tim "Lưu dịp này" nhưng không có yêu cầu và không có nơi hiện dịp đã lưu | Bỏ nút tim; giữ chia sẻ. **Vẽ lại 5.2, 5.3** (đã vẽ lại 28/11/2026) | Nút không có tác dụng thì gây hiểu lầm; nhắc dịp đã có công tắc "Nhắc dịp này" |
| 6 | Bật nhắc dịp khi chưa có quyền thông báo | Lưu cài đặt, toast "Bật thông báo để được nhắc" + "Bật" | Cùng cách 2.8 |
| 7 | Người dùng muốn thêm món riêng vào danh sách sắm lễ (Khang yêu cầu 09/12/2026) | Cuối danh sách có "+ Thêm món" mở sheet "Thêm món sắm lễ" (một ô "Tên món", tối đa 60 ký tự, nút "Thêm" trên thanh sheet); món tự thêm nằm cuối danh sách, dòng phụ "Món bạn thêm", có nút × mở hộp xác nhận "Xoá món …?". Món giữ theo dịp và theo mâm đang xem (mâm mặn / mâm chay riêng), qua mọi lần lễ; đánh dấu vẫn theo từng lần lễ như món có sẵn; đếm "x/y đã có", chia sẻ và sao lưu gồm cả món tự thêm. Lưu trong Room (bảng `custom_offering`, CSDL bản 2, tự chuyển từ bản 1); đánh dấu món tự thêm dùng chung bảng `offering_check` với chỉ số `-id` | Mỗi nhà sắm lễ một khác; món của gói nội dung là chữ đã duyệt, không cho sửa, chỉ cho thêm món riêng bên cạnh |
| 8 | Dòng nhỏ đầu khối hiện mã nhóm của gói nội dung ("MONTHLY") | Mã nhóm đổi sang chữ: `monthly` → "Hằng tháng", `yearly` → "Hằng năm"; mã lạ thì chỉ hiện ngày âm | Không để lộ mã tiếng Anh |
| 9 | Màn chạy thật lệch bản vẽ 5.2: tiêu đề "Sắm lễ", "Lưu ý" nằm ngoài thẻ, nhãn "BÀI KHẤN" sát thẻ trên, hàng "Nhắc dịp này" dính thẻ "Lưu ý", công tắc chạm mép thẻ, khối đầu nhuộm đỏ (Khang yêu cầu rà khoảng cách 09/12/2026) | Theo bản vẽ (ghi chú bố cục ở trên); khối đầu là kính thường, chỉ triện đổi màu theo số ngày | Bản vẽ là nguồn số đo |
