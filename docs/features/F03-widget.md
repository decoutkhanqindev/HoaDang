# F03. Widget

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F03 |
| Bản | 1 (widget màn hình khoá Android: không làm ở bản 1) |
| Module | `feature:settings` (11.1); `androidApp` (Glance), `iosApp` (WidgetKit); `BuildWidgetSnapshotUseCase` ở `core:domain`; `WidgetManager` ở `core:platform` |
| Design | [`spec/flow-11-widgets-notifications.md`](../spec/flow-11-widgets-notifications.md) (11.1–11.3); tech-design mục 11 |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Thấy ngày âm mỗi lần mở khoá máy mà không mở app; widget tự sang ngày mới sau 0:00; chỉnh nền, màu chữ, cỡ chữ ngay trong app (PRD F03).

## User flow

1. Thêm widget từ màn hình chính (hướng dẫn ở 1.6 / sheet ở 11.1).
2. 10.1 → "Widget" → 11.1 → chọn loại → chỉnh → widget trên màn hình chính đổi theo.
3. Chạm widget → mở đúng màn (`LaunchTarget`).

## Màn hình và trạng thái

### `WidgetSettingsScreen` (11.1)

```kotlin
data class WidgetSettingsState(
    val selectedType: WidgetTypeValue = WidgetTypeValue.DAY_WIDE,
    val installedTypes: Set<WidgetTypeValue> = emptySet(),
    val style: WidgetStyleUiModel = WidgetStyleUiModel(),
    val wideMode: WideModeValue = WideModeValue.HOURS,
    val countdownOptions: List<CountdownOptionUiModel> = emptyList(),
    val countdownTarget: String = "auto",
    val preview: WidgetPreviewUiModel? = null,
    val isIos: Boolean = false,
    val showHowTo: Boolean = false,
)
```

- `WidgetTypeValue`: `DAY_SMALL`, `DAY_WIDE`, `MONTH`, `COUNTDOWN`. `WidgetStyleUiModel`: `background`, `opacity`, `textColor`, `textSize`, `isEventLineVisible` (shared-data `WidgetStyle`).
- `WidgetPreviewUiModel`: dữ liệu hôm nay cho widget đang chọn (lấy từ `BuildWidgetSnapshotUseCase`), vẽ bằng Compose trong `feature:settings` (bản gần đúng của Glance / SwiftUI, chỉ để xem trước).

## Intent và Effect

| Intent | Xử lý | State / Effect |
|---|---|---|
| `SelectType(type)` | | `selectedType`, `style`, `preview` |
| `SelectBackground(value)` / `ChangeOpacity(v)` / `SelectTextColor(value)` / `SelectTextSize(value)` / `ToggleEventLine(isVisible)` | Ghi `WidgetPrefs.styles[type]`; `BuildWidgetSnapshotUseCase` → `WidgetManager.writeSnapshot` + `refresh()` (gom 300 ms khi kéo thanh độ mờ) | `style`, `preview` |
| `SelectWideMode(value)` | Như trên, `wideMode` | `wideMode` |
| `SelectCountdownTarget(target)` | Như trên, `countdownTarget` | `countdownTarget` |
| `ShowHowTo` / `DismissHowTo` | | `showHowTo` |
| `NavigateBack` | | Effect `NavigateBack` |

## Dữ liệu

- `BuildWidgetSnapshotUseCase(today)` (shared-data): 60 ngày tới, lưới tháng, mốc đếm ngược, kiểu dáng. `WidgetManager` (shared-platform): `writeSnapshot`, `refresh`, `installedTypes`.
- Khi nào dựng lại ảnh chụp: lưu / xoá ngày giỗ, sự kiện; đổi cài đặt widget, nhắc dịp lễ; khôi phục sao lưu; cập nhật gói nội dung; lúc 0:00 (Android: app tự đặt lịch cập nhật lúc nửa đêm vì `updatePeriodMillis` tối thiểu 30 phút; iOS: timeline có sẵn mục cho mỗi nửa đêm) (tech-design mục 11).

## Điều hướng

Chạm widget: bảng `LaunchTarget` (shared-architecture mục 2.3): ngày nhỏ, ngày ngang, màn hình khoá → `Today`; tháng → `Calendar`; đếm ngược → `Memorial(id)` / `Festival(id)` / `Prayer` (mốc mùng 1, rằm).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Công nghệ | Glance (`androidx.glance:glance-appwidget`), khai receiver trong `androidApp` | WidgetKit, SwiftUI, Widget Extension trong `iosApp` |
| Dữ liệu cho widget | Đọc ảnh chụp do app ghi (DataStore / tệp riêng của app) | JSON trong App Group |
| Sang ngày mới | App đặt lịch cập nhật lúc 0:00 (báo thức không chính xác, đủ "trong 5 phút") + cập nhật khi mở app | Timeline mỗi nửa đêm; ngân sách làm mới khoảng 40–70 lần / ngày (PRD F03) |
| Nền | 4 kiểu + độ mờ | Theo hệ thống |
| Màn hình khoá | Không làm ở bản 1 | Accessory (inline, chữ nhật) |
| Cỡ chữ | Theo `WidgetStyle.textSize` và cỡ chữ của máy | Theo `textSize` và Dynamic Type |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `widget_added` / `widget_removed` | Hệ điều hành báo thêm / bỏ widget (Android: receiver `onEnabled` / `onDeleted`; iOS: so `installedTypes` khi mở app) | `type` |
| `widget_tap` | Mở app từ widget | `type`, `target` |

## Tiêu chí chấp nhận

1. Sau 0:00, widget hiện ngày mới trong vòng 5 phút trên mọi máy của ma trận kiểm thử, kể cả khi không mở app 3 ngày liền (PRD F03).
2. Ở cỡ chữ lớn nhất, widget nhỏ vẫn đọc được ngày dương và ngày âm (PRD F03).
3. Tuỳ chỉnh nền và màu chữ chạy đúng trên Samsung, Xiaomi (HyperOS), Oppo, Pixel và iPhone (PRD F03).
4. Chạm widget mở đúng màn.
5. Đổi cài đặt ở 11.1 thì widget trên màn hình chính đổi trong vài giây.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `BuildWidgetSnapshotUseCase` | `core:domain` (package `calendar`), Repository | F03-1, F03-2 | `/code-review`, `/simplify` |
| 2 | `WidgetManager` Android + 4 widget Glance + lịch cập nhật 0:00 | 1, `androidApp` | F03-5, F03-6, F03-8 | `/code-review`, `/simplify`; tuỳ chọn: ANR (receiver, cập nhật nền); khi làm dùng skill `glance-appwidget-updates-and-memory`, `glance-canonical-layouts` (spec/skills-kmp-cmp.md) |
| 3 | `WidgetManager` iOS + Widget Extension (SwiftUI) + App Group | 1, `iosApp` | F03-7, F03-9 | `/code-review`, `/simplify` (Swift: review tay; perf, ANR là skill Android, không áp) |
| 4 | `WidgetSettingsScreen` (11.1), `AppWidgetHowTo` | 1, 2 | F03-3, F03-4 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F03-1 | `Unit` | `BuildWidgetSnapshotUseCase` ngày 08/12/2026 | 60 ngày từ 08/12/2026; ngày 09/12 là mùng 1 tháng 11; lưới tháng 12 có 35 ô; mốc đếm ngược "auto" là giỗ Bà nội còn 8 ngày |
| F03-2 | `Unit` | `countdownTarget` là dịp lễ đã tắt nhắc; là người đã khuất bị xoá | Rơi về "auto" |
| F03-3 | `UI JVM` | 11.1: chọn "Tối", độ mờ 80%; chọn "Đếm ngược" | Xem trước đổi; `WidgetManager.refresh` được gọi (giả); hiện "MỐC ĐẾM NGƯỢC", ẩn "Hiện dòng sự kiện". iOS: `iOS · sim` (ẩn mục nền) |
| F03-4 | `Preview` | 11.1 (sáng, 360 × 1060), từng loại widget; 11.1 trên iOS (không có mục nền) | Khớp ảnh `11.01_WidgetSettings.png` ±1 dp |
| F03-5 | `Máy ảo · drive` | Thêm widget ngày ngang (bằng tay một lần), đổi giờ máy ảo qua 0:00 không mở app | Widget đổi ngày trong 5 phút (`drive.py shot`) |
| F03-6 | `Máy ảo · drive` | Chạm từng widget | Mở đúng màn (`LaunchTarget`) |
| F03-7 | `iOS · XCUITest` | Widget small / medium / large / accessory trên simulator; chạm mở đúng màn | Đúng nội dung, đúng đích |
| F03-8 | `Máy thật` | Ma trận Samsung, Xiaomi, Oppo, Pixel: 3 ngày không mở app | Ngày đổi sau 0:00 trong 5 phút; nền, màu chữ đúng (PRD F03) |
| F03-9 | `Máy thật` (iPhone) | Như F03-8; cỡ chữ lớn nhất | Như trên; đọc được ngày dương, âm |

## Câu hỏi mở

- Đổi giờ máy ảo cho F03-5 cần quyền thay đổi giờ hệ thống của máy ảo; nếu ảnh máy ảo không cho thì kiểm bằng máy thật.
