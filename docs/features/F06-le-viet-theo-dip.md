# F06. Lễ Việt theo dịp

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F06; Phụ lục A (dịp lễ); F05 (nhắc dịp lễ, phần công tắc ở 5.2) |
| Bản | 1 |
| Module | `feature:occasion` (+ `ObserveOccasionsUseCase` ở `core:domain`, `occasions.json` ở `core:content`) |
| Design | [`spec/flow-05-rites.md`](../spec/flow-05-rites.md) màn 5.1–5.3 |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Biết dịp lễ nào sắp tới, chuẩn bị sắm lễ bằng danh sách đánh dấu được, mở đúng bài khấn (PRD F06).

## User flow

1. Tab Lễ Việt → `FestivalsDestination` (tab `FESTIVALS`) → 5.1.
2. Thẻ nổi bật (dịp trong 14 ngày tới): "Văn khấn" → 5.8 điền ngày lễ; "Sắm lễ" hoặc chạm thẻ → 5.2.
3. Dòng ở "Cả năm" → 5.2. Kính lúp → 5.5. "Văn khấn" (nút chuyển) → 5.4.
4. 5.2: đánh dấu sắm lễ (giữ tới hết ngày lễ, 5.3), đổi mâm mặn / chay, mở bài khấn → 5.8, bật / tắt "Nhắc dịp này", chia sẻ chữ.

## Màn hình và trạng thái

### `FestivalsScreen` (5.1)

`FestivalsScreen(backStack, onSelectTab)`; 5 Intent, giữ phẳng.

```kotlin
data class FestivalsState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val upcoming: List<FestivalHighlightUiModel> = emptyList(),
    val yearRows: List<FestivalRowUiModel> = emptyList(),
)
```

- `FestivalHighlightUiModel`: `occasionId`, `name`, `summary`, `date`, `weekdayName`, `dayMonth`, `daysLeft`, `lunarDay`, `lunarMonthName`, `prayerId: String?`.
- `FestivalRowUiModel`: `occasionId`, `name`, `date`, `weekdayShort`, `day`, `month`, `lunarDateText: String?`, `solarTermName: String?`, `daysLeft`, `isPast`.
- Chia mục bằng hàm thuần `buildFestivalSections(instances, today)` đặt cạnh ViewModel (có unit test F06-1, F06-2):
  - `upcoming`: lần có `0 ≤ daysLeft ≤ 14`, sắp theo ngày;
  - dịp `LunarMonthly` (mùng 1, rằm): mỗi loại chỉ giữ lần gần nhất chưa qua, và bỏ nếu lần đó đã ở `upcoming` (flow-05 quyết định 1);
  - `yearRows`: các lần còn lại trong 12 tháng tới, sắp theo ngày; sau đó các dịp đã qua của năm nay (`isPast`, không gồm `LunarMonthly`).

### `FestivalScreen` (5.2, 5.3)

10 Intent, giữ phẳng.

```kotlin
data class FestivalState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val header: FestivalHeaderUiModel? = null,
    val hasVegetarianOption: Boolean = false,
    val isVegetarian: Boolean = false,
    val offerings: List<OfferingItemUiModel> = emptyList(),
    val prayers: List<PrayerLinkUiModel> = emptyList(),
    val tips: List<String> = emptyList(),
    val isReminderEnabled: Boolean = false,
    val reminderDaysBefore: List<Int> = emptyList(),
)
```

- `FestivalHeaderUiModel`: `occasionId`, `category`, `name`, `summary`, `instanceDate`, `weekdayName`, `lunarDateText`, `solarTermName: String?`, `daysLeft`.
- `OfferingItemUiModel` (cùng kiểu với F04): `index`, `text`, `note: String?`, `isChecked`. Số "2/5 đã có" và câu "Đánh dấu được giữ tới hết ngày …" tính ở Content từ `offerings` và `instanceDate`.
- `PrayerLinkUiModel`: `prayerId`, `title`, `minutes`.

## Intent và Effect

### `FestivalsIntent`

| Intent | Effect |
|---|---|
| `NavigateToFestival(occasionId)` | `NavigateToFestival(occasionId)` |
| `NavigateToPrayer(prayerId, date)` | `NavigateToPrayer(prayerId, dateIso, source = festival)` |
| `NavigateToPrayerSearch` | `NavigateToPrayerSearch` |
| `NavigateToPrayers` | `NavigateToPrayers` → Screen gọi `onSelectTab(PRAYERS)` |
| `Retry` | (State) |

### `FestivalIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `ToggleOffering(index)` | `ToggleOfferingItemUseCase(key, instanceDate, index)`; `key` là `occasionId` (mâm chay: `occasionId:chay`) | `offerings` (Flow) |
| `SelectOfferingVariant(isVegetarian)` | Đổi danh sách và khoá đánh dấu | `isVegetarian`, `offerings` |
| `ToggleReminder(isEnabled)` | Ghi `NotificationPrefs.occasionEnabled[occasionId]`; `PlanRemindersUseCase`; bật mà chưa có quyền thông báo | `isReminderEnabled`; Effect `ShowMessage(reminder_needs_permission, action = enable)` |
| `EnableNotifications` (hành động của toast) | Còn hỏi được: xin quyền; không: mở cài đặt (như 2.8) | Effect `RequestNotificationPermission` / `OpenNotificationSettings` |
| `NotificationPermissionResult(isGranted)` | Cho: `PlanRemindersUseCase` | Effect `ShowMessage(reminders_enabled)` |
| `NavigateToPrayer(prayerId)` | | Effect `NavigateToPrayer(prayerId, dateIso = instanceDate, source = festival)` |
| `ShareFestival` | | Effect `ShareFestival(name, weekdayName, date, lunarDateText, items)`; Screen ghép chữ bằng `getString` rồi `ShareManager.shareText` |
| `NavigateBack` | | Effect `NavigateBack` |
| (vào màn) | Gửi `occasion_view` | |

## Dữ liệu

- UseCase: `ObserveOccasionsUseCase(today)`, `ObserveOfferingChecklistUseCase(key, instanceDate)`, `ToggleOfferingItemUseCase`, `PlanRemindersUseCase` ([shared-data](../spec/shared-data.md)).
- Manager: `DataStoreManager` (`NotificationPrefs`), `PermissionManager`, `SystemSettingsManager`, `ShareManager`.
- Nội dung: `occasions.json` (`category`, `summary`, `offerings`, `vegetarianOfferings`, `prayerIds`, `tips`, `isReminderDefault`); cập nhật từ xa qua gói nội dung (PRD F06).
- Room: `offering_check` khoá theo `instance_date` (giữ tới hết ngày lễ).

## Điều hướng

- Destination: `FestivalsDestination` (tab), `FestivalDestination(occasionId)`.
- Mở tới: `PrayerDestination(prayerId, dateIso, deceasedId = null, source)`, `PrayerSearchDestination`; `onSelectTab(PRAYERS)`.
- `LaunchTarget.Festival(occasionId)` từ thông báo dịp lễ (luồng 11).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Chia sẻ chữ | Sharesheet (`ACTION_SEND` text/plain) | `UIActivityViewController` |
| Quyền thông báo | Như 2.8 (Android 13+) | Như 2.8 |
| Rung | `haptic.toggle` khi đánh dấu, đổi mâm, bật nhắc | Như Android |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `occasion_view` | Mở 5.2 | `occasion_id`, `days_to_occasion` |

## Tiêu chí chấp nhận

1. Danh sách xếp theo dịp gần nhất, có đếm ngược và ngày âm / dương của năm nay (PRD F06).
2. Dịp trong 14 ngày tới nằm ở "Trong 14 ngày tới" đúng từ 14 ngày trước (cùng cửa sổ với thẻ ở Hôm nay, PRD F06).
3. Danh sách sắm lễ giữ trạng thái đã đánh dấu tới hết ngày lễ; lần sau bắt đầu trống (PRD F06).
4. Nội dung dịp lễ đổi trên máy chủ thì thấy ở lần mở app có mạng kế tiếp.
5. Cỡ chữ 200%: tên dịp, danh sách sắm lễ xuống dòng, không cắt.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `ObserveOccasionsUseCase` (12 tháng tới + đã qua trong năm), đọc `occasions.json` | `core:content`, `OccasionDateRule` | T8, F06-1 | `/code-review`, `/simplify`; tuỳ chọn: ANR (đọc gói nội dung) |
| 2 | `buildFestivalSections` + `FestivalsViewModel` + màn 5.1 | 1 | F06-1, F06-2, F06-6 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 3 | `FestivalViewModel` + màn 5.2 / 5.3: sắm lễ, mâm chay, bài khấn, lưu ý, nhắc, chia sẻ | 1, `AppCheckRow`, `AppSegmentedTabs` | F06-3 … F06-5, F06-7, F06-8, F06-10 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (đặt lại lịch nhắc) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F06-1 | `Unit` | `buildFestivalSections` ngày 08/12/2026 với `occasions.json` mẫu | `upcoming`: Mùng 1 tháng 11 (9/12, còn 1). `yearRows` mở đầu: Rằm tháng 11 (23/12, còn 15), Tết ông Công ông Táo (30/1/2027, còn 53), Tết Nguyên Đán (6/2), Tết Nguyên Tiêu (20/2), Thanh minh (5/4), Tết Hàn Thực (9/4); không có mùng 1 / rằm tháng Chạp; dịp đã qua của 2026 ở cuối, `isPast` |
| F06-2 | `Unit` | Dịp cách 14 ngày; cách 15 ngày; hôm nay | Ở `upcoming`; ở `yearRows`; ở `upcoming` với `daysLeft = 0` |
| F06-3 | `Unit` (ViewModel) | Đánh 2 món Tết ông Công ông Táo; đồng hồ sang 31/1/2027; đổi sang mâm chay | 2/5; trang là lần 2028, 0 món; danh sách chay với khoá riêng |
| F06-4 | `Unit` (ViewModel) | Bật nhắc khi có quyền; khi chưa có quyền | `NotificationPrefs` đổi + lên lịch; thêm toast có hành động "Bật" |
| F06-5 | `Unit` (ViewModel) | `ShareFestival` khi đang xem mâm chay | Effect có đúng tên, ngày, danh sách chay |
| F06-6 | `Preview` | 5.1, 5.2, 5.3 (sáng, 360 × khung); 5.1 tối; 5.2 ở `fontScale = 2f`; 5.1 với tên dịp dài ở `widthDp = 320`; 5.2 sau khi vẽ lại (bỏ nút tim) | Khớp ảnh `05.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F06-7 | `UI JVM` (module `shared`); iOS: `iOS · sim` | 5.1 bấm "Văn khấn" ở thẻ Mùng 1 tháng 11 | 5.8 điền "mùng 1 tháng 11 năm Bính Ngọ" |
| F06-8 | `UI JVM` (`FakeAnalytics`) | Mở Tết ông Công ông Táo từ 5.1 | Đúng một event `occasion_view` (`days_to_occasion = 53`) |
| F06-9 | `Unit` (nguồn gói nội dung giả); khói qua mạng thật: `Máy ảo · drive` | Đổi `tips` của một dịp trên máy chủ thử, mở app có mạng rồi mở 5.2 | Thấy lưu ý mới (PRD F06: nội dung cập nhật từ xa); iOS: `Máy thật` |
| F06-10 | `UI JVM` (Room trong bộ nhớ, tạo lại Activity bằng `ActivityScenario.recreate`); iOS: `iOS · sim`; process death thật: `Máy ảo · drive` | Đánh 2 món, rời màn, mở lại; rồi dừng app (process death) và mở lại | Vẫn 2/5 |

## Câu hỏi mở

- Danh sách dịp, sắm lễ, lưu ý, bài khấn đi kèm lấy từ gói nội dung đã duyệt (Phụ lục A của PRD); chưa có gói thì dùng tệp mẫu để dựng, không tự viết chữ thiêng (`CLAUDE.md`).
- Vẽ lại 5.2, 5.3 bỏ nút tim (flow-05 quyết định 5).
