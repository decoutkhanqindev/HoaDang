# F10. Tủ kinh đọc

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F10; mục 9.2 (biên tập và kiểm nội dung); Phụ lục B |
| Bản | 1 |
| Module | `feature:sutra` (đọc ở `ReaderScreen`, F08) |
| Design | [`spec/flow-08-sutras.md`](../spec/flow-08-sutras.md) (8.1–8.4) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Kinh nhật tụng và các chú phổ biến, có giới thiệu, nguồn bản dịch, người dịch, người duyệt; tìm không dấu, yêu thích, nhớ chỗ đọc; đọc offline (PRD F10).

## User flow

1. 7.1 "Tủ kinh" (hoặc nút "Tụng kinh" của thông báo) → 8.1.
2. Ô tìm → 8.4 → kết quả → 8.3. Danh mục → 8.2 → bài → 8.3. Yêu thích → 8.3. Đọc dở → 6.7.
3. 8.3 → "Đọc" / "Đọc tiếp" → 6.1 / 6.7; tim; chia sẻ chữ.

## Màn hình và trạng thái

### `SutrasScreen` (8.1)

```kotlin
data class SutrasState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val inProgress: ReadingProgressUiModel? = null,
    val favorites: List<SutraChipUiModel> = emptyList(),
    val categories: List<SutraCategoryUiModel> = emptyList(),
)
```

- `ReadingProgressUiModel` (cùng kiểu F09): `contentId`, `title`, `partIndex`, `partCount`. `SutraChipUiModel`: `sutraId`, `title`. `SutraCategoryUiModel`: `categoryId`, `name`, `count`, `subtitle`, `iconKey`.

### `SutraListScreen` (8.2)

```kotlin
data class SutraListState(
    val isLoading: Boolean = true,
    val title: String = "",
    val items: List<SutraListItemUiModel> = emptyList(),
)
```

- `SutraListItemUiModel`: `sutraId`, `title`, `minutes`, `partCount`, `partLabelKind` (`PART` "phần" / `CHAPTER` "phẩm"), `isFavorite`.

### `SutraScreen` (8.3)

```kotlin
data class SutraState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val detail: SutraDetailUiModel? = null,
    val isFavorite: Boolean = false,
    val hasProgress: Boolean = false,
)
```

- `SutraDetailUiModel`: `sutraId`, `categoryName`, `title`, `summaryLine` (dữ liệu để ghép "Nghi thức tụng đầy đủ · 7 phần · khoảng 25 phút"), `intro`, `translator`, `reviewer`, `contentVersion`, `contentDate`, `parts: List<String>`.

### `SutraSearchScreen` (8.4)

Cùng mẫu `PrayerSearchState` (F07): `query`, `results` (`sutraId`, `title`, `subtitle`, `matchRanges`, `kind` kinh / chú), `hasSearched`, `categories`.

## Intent và Effect

| Màn | Intent | Xử lý / Effect |
|---|---|---|
| 8.1 | `NavigateToSearch`, `NavigateToSutra(id)`, `NavigateToCategory(id)`, `NavigateToReader(id)`, `NavigateBack`, `Retry` | Effect cùng tên |
| 8.2 | `NavigateToSutra(id)`, `ToggleFavorite(id)`, `NavigateBack` | `ToggleFavoriteUseCase(sutra, id)`; Effect `ShowMessage(favorite_added / removed)` |
| 8.3 | `NavigateToReader`, `ToggleFavorite`, `ShareSutra`, `NavigateBack` | `ShareSutra` → Effect `ShareSutra(title, intro, translator)`; Screen ghép chữ bằng `getString`, gọi `ShareManager.shareText` |
| 8.4 | `ChangeQuery(text)`, `ClearQuery`, `NavigateToSutra(id)`, `NavigateToCategory(id)`, `NavigateBack` | Tìm sau 200 ms (`SearchSutrasUseCase`); gửi `search` như F07 |

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md)): `GetSutraCategoriesUseCase`, `GetSutrasByCategoryUseCase(categoryId)`, `GetSutraUseCase(id)`, `ObserveSutraFavoritesUseCase`, `SearchSutrasUseCase(query)`, `ObserveInProgressUseCase`, `ObserveReadingStateUseCase` (8.3 "Đọc tiếp"), `ToggleFavoriteUseCase`.
- Nội dung: `sutras.json` (bài, phần, giới thiệu, người dịch, nguồn, người duyệt, mã bài, bản nội dung), `sutra_categories.json`; đóng gói trong app để đọc offline; chỉ mục FTS bỏ dấu cho tên và tên khác (vd "Đại Bi" / "Chú Đại Bi").
- Room: `reading_state` (`contentType = sutra`).

## Điều hướng

- Destination: `SutrasDestination`, `SutraListDestination(categoryId)`, `SutraDestination(sutraId)`, `SutraSearchDestination`.
- Mở tới: `ReaderDestination("sutra", sutraId)` (F08).

## Riêng từng nền tảng

Không có chỗ khác nhau ngoài chia sẻ chữ (Sharesheet / `UIActivityViewController`) và bàn phím ở 8.4 (như 5.5).

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `search` | 8.4, kết quả đứng yên 1 giây, ô ≥ 2 ký tự | `screen = sutras`, `query_length`, `result_count` |
| `sutra_open` | Màn đọc tải xong bài kinh, chú, mở từ 8.3 hay từ thẻ đọc dở; trang giới thiệu 8.3 không gửi | `sutra_id` |

## Tiêu chí chấp nhận

1. 100% bài có nguồn bản dịch được phép dùng và đã đối chiếu với nguồn; bản 1 không có người duyệt, `reviewedBy` để trống thì trang bài không hiện dòng "Người duyệt" (PRD F10, mục 9.2).
2. Mở bài bất kỳ không cần mạng (PRD F10).
3. Tìm "chu dai bi" ra "Chú Đại Bi" đầu danh sách; tìm có dấu, không dấu, hoa thường cho cùng kết quả.
4. Mở lại bài đọc dở về đúng đoạn (F08).

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | Đọc `sutras.json`, danh mục; FTS; các UseCase | `core:content`, `core:database` | F10-1, F10-2, F10-6 | `/code-review`, `/simplify`; tuỳ chọn: ANR (đọc gói lớn, dựng chỉ mục) |
| 2 | 8.1, 8.2, 8.3 + ViewModel | 1 | F10-3, F10-4, F10-7, F10-8 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 3 | 8.4 (dùng chung cách làm với 5.5) | 1 | F10-5, F10-9 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F10-1 | `Unit` (kiểm gói nội dung) | Mọi bài trong gói mẫu và gói thật | Có `reviewedBy`, `translator` hoặc nguồn, ít nhất một phần; mã bài không trùng (PRD F10, tiêu chí 1) |
| F10-2 | `Unit` | `SearchSutrasUseCase`: "chu dai bi", "CHÚ ĐẠI BI", "dai bi", "kinh a di da", "" | "Chú Đại Bi" đầu; cùng kết quả; có; Kinh A Di Đà đầu; rỗng |
| F10-3 | `Unit` (ViewModel 8.1) | Chưa có yêu thích, chưa đọc dở | Hai mục ẩn |
| F10-4 | `Unit` (ViewModel 8.3) | Bài chưa đọc / đã đọc dở | Nút "Đọc" / "Đọc tiếp" (`hasProgress`) |
| F10-5 | `Unit` (ViewModel 8.4, đồng hồ coroutine giả) | Gõ nhanh 3 ký tự | Tìm một lần; `search` một lần, không có chữ đã gõ |
| F10-6 | `Unit` | `GetSutrasByCategoryUseCase("kinh_nhat_tung")` | 9 bài đúng thứ tự trong gói |
| F10-7 | `Preview` | 8.1–8.4 (sáng, 360 × khung); 8.1 tối; 8.3 ở `fontScale = 2f`; 8.2 tên bài dài ở `widthDp = 320` | Khớp ảnh `08.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F10-8 | `Máy ảo · drive` (`drive.py net off`); iOS: `Máy thật` (chế độ máy bay) | Bật chế độ máy bay (`drive.py net off`), mở 3 bài bất kỳ | Mở và đọc được (PRD F10, tiêu chí 2) |
| F10-9 | `UI JVM`; iOS: `iOS · sim` | 8.4 gõ "chu dai bi" → kết quả đầu → "Đọc" | Mở 6.1 Chú Đại Bi |

## Câu hỏi mở

- Danh sách bài bản đầu (Phụ lục B), người dịch, người duyệt: bản 1 có 11 bài, nguồn ở `docs/research/nguon-kinh-chu-2026-12.md`; Dược Sư, Địa Tạng, Báo Hiếu chưa có nguồn được dùng lại.
