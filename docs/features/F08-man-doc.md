# F08. Màn đọc chung (văn khấn, kinh)

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F08; NFR-04 (cỡ chữ) |
| Bản | 1 |
| Module | `feature:prayer` (`ReaderScreen` cho kinh, khung đọc dùng ở `PrayerScreen`); component ở `core:designsystem`: `AppReaderPage`, `AppReaderSettingsSheet`, `AppReportTypoSheet`, `AppReaderMoreSheet` |
| Design | [`spec/flow-06-reader.md`](../spec/flow-06-reader.md) (6.1–6.7) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Một khung đọc cho văn khấn và kinh: chỉnh cỡ chữ, nền, giãn dòng; giữ màn hình sáng; mục lục; nhớ chỗ đọc; báo sai chữ không cần tài khoản (PRD F08).

## User flow

1. Tủ kinh (8.x) → `ReaderDestination("sutra", id)` → 6.1 (đọc dở: 6.7 → "Tiếp tục" / "Đọc từ đầu").
2. Aa → 6.2 (đổi là áp ngay) → "Xong" / vuốt xuống.
3. Mục lục → 6.5 → chạm phần → nhảy tới.
4. Ba chấm → sheet "Thêm" → "Chia sẻ đoạn đang đọc" / "Báo sai chữ" → 6.6 → "Gửi email" / "Biểu mẫu" → [ứng dụng email / trình duyệt].
5. Văn khấn (5.8) dùng cùng khung: Aa, ba chấm, tiếp tục đọc; không có mục lục.

## Màn hình và trạng thái

### Khung đọc dùng chung

`ReaderChromeState` là cụm `Reader` trong State của `ReaderScreen` và `PrayerScreen` (F07):

```kotlin
data class ReaderChromeState(
    val fontStep: Int = 2,
    val background: ReaderBackgroundValue = ReaderBackgroundValue.LIGHT,
    val lineSpacing: LineSpacingValue = LineSpacingValue.WIDE,
    val isKeepScreenOn: Boolean = true,
    val showSettingsSheet: Boolean = false,
    val resume: ResumeUiModel? = null,
    val scrollTarget: ReadingPositionUiModel? = null,
)
```

- `ReaderBackgroundValue`: `LIGHT`, `IVORY`, `DARK` (lưu `light` / `ivory` / `dark`). `LineSpacingValue`: `NORMAL` 1,5, `WIDE` 1,8, `EXTRA_WIDE` 2,1. Cỡ đoạn theo `fontStep` 0–4: 16 / 18 / 20 / 23 / 26 sp (flow-06 quyết định 4, 5).
- `ResumeUiModel`: `partIndex`, `partTitle`, `paragraphIndex`, `offset` (thẻ 6.7). `scrollTarget`: vị trí Content cần cuộn tới một lần (sau "Tiếp tục" hay chọn mục lục), Content đặt về `null` qua Intent sau khi cuộn.
- Giá trị đọc từ `DisplayPrefs` (`readerFontStep`, `readerBackground`, `readerLineSpacing`, `isKeepScreenOnWhileReading`), chung cho mọi bài (PRD F08).

### `ReaderScreen` (6.1–6.7)

3 cụm (`Reader`, `Toc`, `More`): State chia cụm.

```kotlin
data class ReaderState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: ReadableHeaderUiModel? = null,
    val parts: List<ReadablePartUiModel> = emptyList(),
    val currentPartIndex: Int = 0,
    val progress: Float = 0f,
    val reader: ReaderChromeState = ReaderChromeState(),
    val toc: ReaderTocState = ReaderTocState(),
    val more: ReaderMoreState = ReaderMoreState(),
)

data class ReaderTocState(
    val showToc: Boolean = false,
)

data class ReaderMoreState(
    val showMoreSheet: Boolean = false,
    val showReportSheet: Boolean = false,
    val reportNote: String = "",
    val reportExcerpt: ReportExcerptUiModel? = null,
)
```

- `ReadableHeaderUiModel`: `contentType`, `contentId`, `title`, `code` (mã bài, vd `KADD-05`), `contentVersion` (vd `1.0.3`), `isFavorite`.
- `ReadablePartUiModel`: `index`, `title`, `paragraphs: List<String>`.
- `ReportExcerptUiModel`: `partTitle`, `paragraphIndex`, `excerpt` (≤ 160 ký tự).

## Intent và Effect

### Cụm `Reader` (dùng chung)

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Reader.ShowSettingsSheet` / `Reader.DismissSettingsSheet` | | `reader.showSettingsSheet` |
| `Reader.ChangeFontStep(step)` | Kẹp 0–4; ghi `DisplayPrefs` | `reader.fontStep` |
| `Reader.SelectBackground(value)` / `Reader.SelectLineSpacing(value)` | Ghi `DisplayPrefs` | `reader.background` / `reader.lineSpacing` |
| `Reader.ToggleKeepScreenOn(isEnabled)` | Ghi `DisplayPrefs` | `reader.isKeepScreenOn` (Screen bật / tắt `ScreenAwakeManager` theo giá trị này khi RESUMED) |
| `Reader.ChangePosition(partIndex, paragraphIndex, offset)` | Gửi khi dừng cuộn 1 giây; `SaveReadingPositionUseCase`; tính `progress`, `currentPartIndex` | `progress`, `currentPartIndex`; ẩn `resume` nếu đang hiện |
| `Reader.ContinueReading` | | `reader.scrollTarget = vị trí cũ`, `resume = null` |
| `Reader.ReadFromStart` | Xoá vị trí cũ | `reader.scrollTarget = đầu bài`, `resume = null` |
| `Reader.ScrollTargetConsumed` | | `reader.scrollTarget = null` |

### Cụm `Toc`, `More` và chung

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Toc.ShowToc` / `Toc.DismissToc` | | `toc.showToc` |
| `Toc.SelectPart(index)` | | `reader.scrollTarget = đầu phần`, `toc.showToc = false` |
| `More.ShowMoreSheet` / `More.DismissMoreSheet` | | `more.showMoreSheet` |
| `More.ShareCurrentParagraph` | Đoạn ở đầu khung nhìn + tên bài | Effect `ShareText(text)` |
| `More.ShowReportSheet` | Lấy đoạn ở đầu khung nhìn | `more.showReportSheet`, `more.reportExcerpt` |
| `More.ChangeReportNote(text)` | Tối đa 500 ký tự | `more.reportNote` |
| `More.SendReportByEmail` / `More.SendReportByForm` | Ghép thư / đường dẫn từ cấu hình (flow-06 quyết định 3) | Effect `OpenEmail(to, subject, body)` / `OpenUrl(url)` |
| `More.ReportSendResult(isOpened)` | `false`: không có ứng dụng email | Đóng sheet; hoặc Effect `ShowMessage(no_email_app)` |
| `NavigateBack` | Lưu vị trí | Effect `NavigateBack` |

- Screen: `OpenEmail` / `OpenUrl` gọi `SystemSettingsManager` (mở ứng dụng ngoài; thêm hàm `openEmail(to, subject, body): Boolean`, `openUrl(url): Boolean` vào hợp đồng của Manager này), gửi lại `ReportSendResult`.
- Đường dẫn biểu mẫu chỉ mang `code` và `contentVersion`; đoạn trích và ghi chú chỉ đi qua email (không đặt chữ người dùng gõ vào đường dẫn).

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md)): `GetReadableUseCase(type, id)` (bài, các phần, mã bài, bản nội dung), `ObserveReadingStateUseCase(type, id)` (vị trí, yêu thích), `SaveReadingPositionUseCase`, `ToggleFavoriteUseCase`.
- Manager: `DataStoreManager` (`DisplayPrefs`), `ScreenAwakeManager` (`setKeepAwake("reader", …)`), `ShareManager`, `SystemSettingsManager`.
- Room: `reading_state` (vị trí theo `part_index`, `offset`; `offset` là chỉ số đoạn × 10 000 + độ lệch px của đoạn, đủ để quay lại đúng chỗ khi đổi cỡ chữ).
- Nội dung: kinh, văn khấn từ gói đã duyệt; `code`, `contentVersion` có trong gói (shared-data mục 5).

## Điều hướng

- Destination: `ReaderDestination(contentType, contentId)` (kinh); văn khấn dùng `PrayerDestination` (F07).
- Không mở destination khác của app; email / biểu mẫu là ứng dụng ngoài.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Giữ màn hình sáng | `keepScreenOn` của cửa sổ khi màn đọc RESUMED (tech-design mục 13.2) | `UIApplication.isIdleTimerDisabled` (như trên) |
| Mở email | `ACTION_SENDTO` `mailto:` | `mailto:` qua `UIApplication.open` |
| Thanh trạng thái nền tối / ngà | Chữ sáng ở nền tối, chữ tối ở nền ngà (edge-to-edge) | Như Android |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `reading_settings_change` | Đóng sheet cài đặt đọc (hoặc rời màn), mỗi mục khác lúc mở một event; đổi rồi trả lại như cũ thì không gửi. Màn 10.2 gửi khi lưu được nền đọc mới | `setting` (`font_step` / `background` / `line_spacing` / `keep_screen_on`), `value` |
| `content_report` | Báo sai chữ mở được app email hoặc biểu mẫu; không biết người dùng có gửi thật hay không | `content_id`, `content_version`; không gửi ghi chú |

Bài khấn gửi `prayer_view` (F07), bài kinh gửi `sutra_open` (F10).

## Tiêu chí chấp nhận

1. Cài đặt đọc nhớ cho mọi bài, cả sau khi tắt mở app (PRD F08).
2. Giữ màn hình sáng chỉ có tác dụng khi màn đọc đang mở; rời màn, vào nền thì máy tắt màn hình bình thường (PRD F08).
3. Mở lại bài đọc dở hiện 6.7 và "Tiếp tục" về đúng đoạn, kể cả khi đã đổi cỡ chữ.
4. Báo sai chữ gửi đủ mã bài, bản nội dung, đoạn trích; không cần tài khoản (PRD F08).
5. Cỡ chữ máy 200% cộng nấc lớn nhất (26 sp): chữ xuống dòng, không cắt, cuộn mượt.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `GetReadableUseCase`, `ObserveReadingStateUseCase`, `SaveReadingPositionUseCase`, mã vị trí | `core:content`, `core:database` | F08-1, F08-2 | `/code-review`, `/simplify`; tuỳ chọn: ANR (đọc bài dài, ghi vị trí) |
| 2 | `AppReaderPage`, `AppReaderSettingsSheet`, `AppReportTypoSheet`, `AppReaderMoreSheet` + preview 3 nền, 5 cỡ | `core:designsystem` | F08-6, F08-7 | `/code-review`, `/simplify`; tuỳ chọn: perf (danh sách đoạn dài, đổi cỡ chữ) |
| 3 | `ReaderViewModel` + `ReaderScreen` (6.1–6.7), giữ màn hình sáng | 1, 2, `ScreenAwakeManager` | F08-3 … F08-5, F08-8 … F08-10 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (`ScreenAwakeManager`, lưu vị trí khi vào nền) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F08-1 | `Unit` | Mã vị trí: đoạn 12 lệch 340 px; đổi cỡ chữ rồi giải mã | Về đúng đoạn 12 (độ lệch tính lại theo tỉ lệ) |
| F08-2 | `Unit` | `ObserveReadingStateUseCase` cho bài chưa đọc / đọc dở | `null`; vị trí đã lưu |
| F08-3 | `Unit` (ViewModel) | Đổi cỡ chữ, nền, giãn dòng, giữ màn hình; mở bài khác | `DisplayPrefs` đổi; bài khác dùng cùng giá trị (PRD F08) |
| F08-4 | `Unit` (ViewModel) | Mở bài đọc dở; `ContinueReading`; `ReadFromStart`; cuộn khi thẻ đang hiện | `resume` có; `scrollTarget` là vị trí cũ; vị trí bị xoá; thẻ ẩn, vị trí mới ghi đè |
| F08-5 | `Unit` (ViewModel) | `SendReportByEmail` với ghi chú; `SendReportByForm` | Thư có mã bài, bản nội dung, đoạn trích, ghi chú; đường dẫn chỉ có mã bài và bản nội dung |
| F08-6 | `Preview` | 6.1, 6.3, 6.4 với `fontStep` 0 và 4; 6.2, 6.5, 6.6, 6.7; `fontScale = 2f` với `fontStep = 4` | Khớp ảnh `06.0x_*.png` ở nấc mặc định; nấc lớn không cắt chữ |
| F08-7 | `Preview` (`--component-tree`) | Ô nền, chip giãn dòng, hàng mục lục | Vùng chạm ≥ 48 dp |
| F08-8 | `UI JVM`; iOS: `iOS · sim` | Đọc tới phần 5, thoát, mở lại → "Tiếp tục" | Về đúng đoạn |
| F08-9 | `Máy ảo · drive`; iOS: `Máy thật` | Bật giữ màn hình sáng, mở 6.1, chờ quá thời gian tắt màn hình của máy (đặt 15 giây); rồi về màn khác và chờ | Màn hình còn sáng khi ở 6.1; tắt bình thường ở màn khác (`adb shell dumpsys power` thấy wake lock của cửa sổ chỉ khi ở 6.1) |
| F08-10 | `UI JVM` (`SystemSettingsManager` giả) | 6.6 "Gửi email" khi `openEmail` trả `false`; "Biểu mẫu" | Toast "Máy chưa có ứng dụng email…"; `openUrl` nhận đúng đường dẫn (chỉ mã bài, bản nội dung) |

## Câu hỏi mở

- Email nhận báo sai chữ và đường dẫn biểu mẫu (flow-06 quyết định 3).
- Thêm `openEmail`, `openUrl` vào hợp đồng `SystemSettingsManager` (shared-platform) để mở ứng dụng ngoài.
