# F07. Thư viện văn khấn

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F07; Phụ lục B (nhóm bài); F08 (màn đọc chung) |
| Bản | 1 |
| Module | `feature:prayer` (5.4–5.9; khung đọc dùng chung với màn kinh ở luồng 6) |
| Design | [`spec/flow-05-rites.md`](../spec/flow-05-rites.md) màn 5.4–5.9; khung đọc ở [`spec/flow-06-reader.md`](../spec/flow-06-reader.md) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Có sẵn ≥ 50 bài khấn chia nhóm, tìm được khi gõ không dấu, tự điền ngày âm, năm can chi, tín chủ (PRD F07).

## User flow

1. Tab Lễ Việt → "Văn khấn" (`PRAYERS`) → 5.4.
2. Ô tìm / kính lúp → 5.5 → gõ (không dấu cũng được) → kết quả → 5.8; không có → 5.6 → chip nhóm → 5.7.
3. Thẻ yêu thích / bài gần đây → 5.8; nhóm → 5.7 → bài → 5.8; tim ở 5.7 → thêm / bỏ yêu thích.
4. 5.8: đọc; "Đổi ngày" → `AppDatePickerSheet` (như 2.4) → điền lại; tim; Aa → 6.2; ba chấm → "Chia sẻ lời khấn" / "Báo sai chữ" (6.6).
5. Chưa có tín chủ → 5.9 → "Thêm" → 10.5 → quay lại thì đã điền.
6. Từ nơi khác: dịp lễ (5.1, 5.2), trang ngày giỗ (4.7, có người đã khuất), Hôm nay (2.5 "Văn khấn" ngày mùng 1 / rằm), thông báo (luồng 11).

## Màn hình và trạng thái

### `PrayersScreen` (5.4)

`PrayersScreen(backStack, onSelectTab)`; 5 Intent, giữ phẳng.

```kotlin
data class PrayersState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val favorites: List<PrayerCardUiModel> = emptyList(),
    val recent: List<RecentPrayerUiModel> = emptyList(),
    val categories: List<PrayerCategoryUiModel> = emptyList(),
)
```

- `PrayerCardUiModel`: `prayerId`, `title`, `categoryName`. `RecentPrayerUiModel`: `prayerId`, `title`, `categoryName`, `lastOpenedAt` (Content ghép "Đọc hôm qua"). `PrayerCategoryUiModel`: `categoryId`, `name`, `count`, `iconKey`.
- Mục rỗng thì ẩn (flow-05 mục 5.4).

### `PrayerSearchScreen` (5.5, 5.6)

```kotlin
data class PrayerSearchState(
    val query: String = "",
    val results: List<PrayerSearchResultUiModel> = emptyList(),
    val hasSearched: Boolean = false,
    val categories: List<PrayerCategoryUiModel> = emptyList(),
)
```

- `PrayerSearchResultUiModel`: `prayerId`, `title`, `subtitle`, `matchRanges: List<IntRange>` (vị trí khớp trên tên có dấu, để tô).
- 5.6 là `hasSearched && results.isEmpty()`; ô trống là `query.isBlank()` (chip nhóm).

### `PrayerCategoryScreen` (5.7)

```kotlin
data class PrayerCategoryState(
    val isLoading: Boolean = true,
    val title: String = "",
    val items: List<PrayerListItemUiModel> = emptyList(),
)
```

- `PrayerListItemUiModel`: `prayerId`, `title`, `whenShort`, `minutes`, `isFavorite`.

### `PrayerScreen` (5.8, 5.9)

Hơn 15 Intent, 3 cụm (`Fill`, `Reader`, `More`): State chia cụm.

```kotlin
data class PrayerState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: PrayerHeaderUiModel? = null,
    val isFavorite: Boolean = false,
    val fill: PrayerFillState = PrayerFillState(),
    val reader: ReaderChromeState = ReaderChromeState(),
    val more: PrayerMoreState = PrayerMoreState(),
)

data class PrayerFillState(
    val date: LocalDate? = null,
    val lunarText: String = "",
    val blocks: List<PrayerBlockUiModel> = emptyList(),
    val showDevoteeCard: Boolean = false,
    val showDatePicker: Boolean = false,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)

data class PrayerMoreState(
    val showMoreSheet: Boolean = false,
    val showReportSheet: Boolean = false,
)
```

- `PrayerHeaderUiModel`: `prayerId`, `title`, `categoryName`, `whenToUse`, `offerings: List<String>`.
- `PrayerBlockUiModel`: `Text(text)` hoặc `Fill(text, isMissing)`; `isMissing` thì `text = "…"` (PRD F07). Content tô nhẹ mọi `Fill`.
- `DatePickerUiModel` cùng kiểu với `AppDatePickerSheet` của 2.4 (F01).
- `ReaderChromeState` (cài đặt đọc, vị trí đọc, giữ màn hình sáng, tiếp tục đọc) định nghĩa ở F08, dùng chung với màn kinh.
- 5.9 là `fill.showDevoteeCard` (`DevoteePrefs.fullName` trống).

## Intent và Effect

### `PrayersIntent`

`NavigateToSearch`, `NavigateToPrayer(prayerId, source)` (`favorite` / `recent`), `NavigateToCategory(categoryId)`, `NavigateToFestivals` (→ `onSelectTab(FESTIVALS)`), `Retry`; Effect cùng tên.

### `PrayerSearchIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `ChangeQuery(text)` | Ghi ô; tìm sau 200 ms dừng gõ (`SearchPrayersUseCase`, huỷ lần tìm trước) | `query`, `results`, `hasSearched` |
| `ClearQuery` | | `query = ""`, `results` rỗng, `hasSearched = false` |
| `NavigateToPrayer(prayerId)` | | Effect `NavigateToPrayer(prayerId, source = search)` |
| `NavigateToCategory(categoryId)` | | Effect cùng tên |
| `NavigateBack` | | Effect cùng tên |

- `search` (`screen = prayers`, `query_length`, `result_count`): gửi khi kết quả đứng yên 1 giây và ô có ≥ 2 ký tự, mỗi chuỗi tìm tối đa một lần; không gửi chữ đã gõ (PRD mục 13).

### `PrayerCategoryIntent`

`NavigateToPrayer(prayerId)` (Effect, `source = category`), `ToggleFavorite(prayerId)` (`ToggleFavoriteUseCase(prayer, id)`; Effect `ShowMessage(favorite_added / favorite_removed)`), `NavigateBack`.

### `PrayerIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| (vào màn) | Đọc `DevoteePrefs`; `GetPrayerUseCase(prayerId, PrayerFillContext(date, devoteeName, devoteeAddress, deceasedId))`; ghi `lastOpenedAt`; gửi `prayer_view` | `header`, `fill`, `isFavorite` |
| `ToggleFavorite` | `ToggleFavoriteUseCase(prayer, id)` | `isFavorite`; Effect `ShowMessage` |
| `Fill.ShowDatePicker` / `Fill.DismissDatePicker` / `Fill.ChangePickerMode` / `Fill.ChangePickerMonth` / `Fill.SelectPickerDate` | Như sheet 2.4 (F01) | `fill.showDatePicker`, `fill.picker` |
| `Fill.ConfirmPickerDate` | Điền lại với ngày mới | `fill.date`, `fill.lunarText`, `fill.blocks` |
| `Fill.NavigateToDevoteeInfo` | | Effect `NavigateToDevoteeInfo` |
| (`DevoteePrefs` đổi, vd quay về từ 10.5) | Điền lại | `fill.blocks`, `fill.showDevoteeCard` |
| `Reader.*` | Theo F08 (cỡ chữ, nền, giãn dòng, giữ màn hình sáng, vị trí đọc, tiếp tục đọc) | `reader` |
| `More.ShowMoreSheet` / `More.DismissMoreSheet` | | `more.showMoreSheet` |
| `More.SharePrayerText` | Ghép tên bài + lời khấn đã điền ("…" giữ nguyên) | Effect `ShareText(text)` → `ShareManager.shareText` |
| `More.ShowReportSheet` / `More.DismissReportSheet` / gửi báo sai | Theo F08 (6.6) | `more.showReportSheet` |
| `NavigateBack` | Lưu vị trí đọc | Effect `NavigateBack` |

- Định dạng chỗ điền ngày: `lunarDayName` + " " + `lunarMonthName` + " năm " + can chi năm ("mùng 1 tháng 11 năm Bính Ngọ", "rằm tháng 11 năm Bính Ngọ", "23 tháng Chạp năm Bính Ngọ"); ngày dương `solarDate` ("9/12/2026"). Hàng "Điền theo ngày" hiện ngày dương và `lunarDayName` + `lunarMonthName` + ", " + can chi năm.

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md)): `GetPrayerCategoriesUseCase`, `GetPrayersByCategoryUseCase(categoryId)`, `ObservePrayerFavoritesUseCase`, `ObserveRecentPrayersUseCase(limit = 3)`, `SearchPrayersUseCase(query)`, `GetPrayerUseCase(id, context)`, `ToggleFavoriteUseCase(contentType, id)`, `SaveReadingPositionUseCase`.
- `PrayerFillContext(date, devoteeName: String?, devoteeAddress: String?, deceasedId: Long?)`: ViewModel đọc `DevoteePrefs` qua `DataStoreManager` rồi truyền vào (rule `architecture.md`: cài đặt không có UseCase). `GetPrayerUseCase` tự đọc người đã khuất theo `deceasedId`.
- Nội dung: `prayers.json`, `prayer_categories.json` (≥ 50 bài, 8 nhóm theo Phụ lục B); chỗ điền viết `{{lunar_date}}`, `{{solar_date}}`, `{{devotee_name}}`, `{{devotee_address}}`, `{{deceased_name}}`, `{{deceased_relation}}` (shared-data mục 5). Chữ thiêng chỉ lấy từ gói đã duyệt (`CLAUDE.md`).
- Tìm kiếm: chỉ mục FTS trên tên và `whenToUse` đã bỏ dấu (`foldVietnamese`), sắp: khớp đầu tên trước, rồi khớp cả cụm, rồi khớp từng từ.
- Room: `reading_state` (`contentType = prayer`) cho yêu thích, gần đây, vị trí đọc.

## Điều hướng

- Destination: `PrayersDestination` (tab), `PrayerSearchDestination`, `PrayerCategoryDestination(categoryId)`, `PrayerDestination(prayerId, dateIso, deceasedId, source)`.
- Mở tới: `DevoteeInfoDestination` (10.5); `onSelectTab(FESTIVALS)`.
- `LaunchTarget.Prayer(prayerId, dateIso)` từ thông báo mùng 1 / rằm (luồng 11).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Bàn phím ở 5.5 | Mở sẵn khi vào màn; nút tìm trên bàn phím ẩn bàn phím | Như Android |
| Chia sẻ chữ | Sharesheet | `UIActivityViewController` |
| Giữ màn hình sáng khi đọc | Theo F08 (`ScreenAwakeManager`) | Như Android |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `prayer_view` | Mở 5.8 | `prayer_id`, `source` |
| `search` | 5.5, kết quả đứng yên 1 giây, ô ≥ 2 ký tự | `screen = prayers`, `query_length`, `result_count` |

## Tiêu chí chấp nhận

1. Gói nội dung có ≥ 50 bài, đủ 8 nhóm; mỗi bài có tên, dùng khi nào, sắm lễ, lời khấn (PRD F07).
2. Tìm "van khan ram" thì bài khấn rằm nằm trong 3 kết quả đầu (PRD F07).
3. Lời khấn điền đúng ngày âm của ngày đã chọn; thiếu dữ liệu hiện "…" (PRD F07).
4. Họ tên, địa chỉ tín chủ chỉ lưu trên máy; nhập ở 10.5 xong thì bài đang mở điền ngay.
5. Cỡ chữ 200% và mọi mức cỡ chữ đọc của F08: lời khấn không cắt chữ, cuộn được tới hết.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | Đọc `prayers.json`, nhóm; chỉ mục FTS bỏ dấu; `SearchPrayersUseCase` | `core:content`, `core:database` (FTS5) | F07-1, F07-13, T10 | `/code-review`, `/simplify`; tuỳ chọn: ANR (dựng chỉ mục lần đầu) |
| 2 | `GetPrayerUseCase` điền ngày, tín chủ, người đã khuất | 1, `VnFormat` | F07-2 … F07-4, T9 | `/code-review`, `/simplify` |
| 3 | `PrayersViewModel` + 5.4; `PrayerCategoryViewModel` + 5.7 | 1 | F07-5, F07-7, F07-8 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 4 | `PrayerSearchViewModel` + 5.5 / 5.6 | 1 | F07-6, F07-9 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 5 | `PrayerViewModel` + 5.8 / 5.9 (khung đọc từ F08, `AppDatePickerSheet`) | 2, F08 bước 1–2 | F07-10 … F07-12, F07-14 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F07-1 | `Unit` | `SearchPrayersUseCase`: "van khan ram", "VĂN KHẤN RẰM", "khan ram", "van khan nha moi", "" | Bài khấn rằm trong 3 kết quả đầu với ba cách gõ; rỗng; rỗng |
| F07-2 | `Unit` | `GetPrayerUseCase` ngày 9/12/2026; 23/12/2026; 30/1/2027 | "mùng 1 tháng 11 năm Bính Ngọ"; "rằm tháng 11 năm Bính Ngọ"; "23 tháng Chạp năm Bính Ngọ" |
| F07-3 | `Unit` | Tín chủ đủ; chỉ có tên; không có | Điền đủ; địa chỉ `isMissing` "…"; cả hai "…" và `showDevoteeCard` |
| F07-4 | `Unit` | Mở với `deceasedId` của Bà nội | Điền tên, quan hệ người đã khuất |
| F07-5 | `Unit` (ViewModel 5.4) | Chưa có yêu thích, chưa đọc bài nào; có 3 bài gần đây | Hai mục ẩn; tối đa 3 hàng, mới nhất trước |
| F07-6 | `Unit` (ViewModel 5.5, đồng hồ coroutine giả) | Gõ "v", "va", "van" cách nhau 100 ms; dừng 1 giây | Chỉ tìm một lần sau 200 ms; gửi `search` một lần với `query_length = 3` |
| F07-7 | `Unit` (ViewModel 5.7) | `ToggleFavorite` hai lần | Bật rồi tắt; mỗi lần một toast |
| F07-8 | `Preview` | 5.4–5.9 (sáng, 360 × 800); 5.4 tối; 5.8 ở `fontScale = 2f` và mức chữ lớn nhất của F08; 5.7 tên bài 60 ký tự ở `widthDp = 320` | Khớp ảnh `05.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F07-9 | `UI JVM`; iOS: `iOS · sim` | 5.5 gõ "van khan ram" không dấu, chọn kết quả đầu | Mở 5.8 "Văn khấn rằm", điền ngày hôm nay |
| F07-10 | `UI JVM`; iOS: `iOS · sim` | 5.8 "Đổi ngày" → chọn 23/12/2026 → "Xem ngày này" | Lời khấn "rằm tháng 11 năm Bính Ngọ" (PRD F07, tiêu chí 2) |
| F07-11 | `UI JVM` (module `shared`); iOS: `iOS · sim` | 5.9 "Thêm" → 10.5 nhập tên → quay lại | Thẻ biến mất, tên đã điền |
| F07-12 | `UI JVM` (`FakeAnalytics`) | Mở 5.8 từ 5.7, từ 5.5, từ thông báo | `prayer_view` với `source` `category` / `search` / `notification`; event `search` không có chữ đã gõ |
| F07-13 | `Unit` (kiểm gói nội dung) | Gói nội dung mẫu và gói thật | ≥ 50 bài, 8 nhóm, mỗi bài đủ 4 phần, chỗ điền chỉ dùng tên trong danh sách cho phép |
| F07-14 | `Máy ảo · drive` (bảng chia sẻ); iOS: `iOS · XCUITest` | Ba chấm → "Chia sẻ lời khấn" | Bảng chia sẻ của máy có chữ đã điền, "…" ở chỗ thiếu |

## Câu hỏi mở

- Gói nội dung 50 bài (Phụ lục B) do đội nội dung chuẩn bị và duyệt; chưa có thì dựng bằng tệp mẫu đánh dấu rõ là mẫu.
- Dạng chữ điền ngày ("ngày mùng 1 tháng 11 năm Bính Ngọ" hay "mùng 1 tháng 11 năm Bính Ngọ") phụ thuộc câu trong bài: bài viết "Hôm nay là ngày {{lunar_date}}", nên chỗ điền không có chữ "ngày" ở đầu; đội nội dung giữ thống nhất khi soạn.
