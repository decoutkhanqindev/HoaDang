# F01. Tờ lịch ngày và màn Hôm nay

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, mục 6.4 và F01 |
| Bản | 1 |
| Module | `feature:today` (+ `core:domain`: âm lịch ở package `calendar`, UseCase) |
| Design | [`spec/flow-02-today.md`](../spec/flow-02-today.md) (màn 2.1–2.8, khung 360dp) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Nhìn một lần là biết hôm nay âm lịch ngày nào và có điều gì cần biết; xem lịch vạn sự của một ngày bất kỳ (PRD F01).

## User flow

1. Mở app (đã qua lần đầu) → `MainDestination`, tab `TODAY` → 2.1 cho hôm nay.
2. Vuốt / "Hôm qua" / "Ngày mai" → 2.3 cho ngày khác; chip "Hôm nay" → 2.1.
3. Chạm số ngày → 2.4; chọn ngày (dương hoặc âm) → "Xem ngày này" → 2.1 / 2.3; đóng sheet thì không đổi.
4. "Chi tiết ngày" → 2.5; "Văn khấn" (mùng 1 / rằm) → 5.8; "Tạo sự kiện ngày này" → 4.8; ‹ → về màn trước.
5. Chia sẻ → 2.6 / 2.7 → bảng chia sẻ của hệ điều hành / lưu ảnh.
6. Thẻ "Sắp tới" → 5.8 / 5.2 / 4.7 / 4.8; lối tắt → 7.2 / 8.1 / 9.1; cài đặt → 10.1.
7. Đã từ chối quyền thông báo → thẻ 2.8: "Bật nhắc" → hỏi quyền hoặc mở cài đặt của máy; "Ẩn" → ẩn 30 ngày.

## Màn hình và trạng thái

### `TodayScreen` (2.1, 2.2, 2.3, 2.8; sheet 2.4, 2.6, 2.7)

State chia theo cụm Intent (rule `presentation-mvi.md`: màn ≥ 15 Intent thì State chia `Xxx<Cụm>State`):

```kotlin
data class TodayState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val quote: QuoteUiModel? = null,
    val isPracticeFirst: Boolean = false,
    val day: TodayDayState = TodayDayState(),
    val picker: TodayPickerState = TodayPickerState(),
    val upcoming: TodayUpcomingState = TodayUpcomingState(),
    val reminder: TodayReminderState = TodayReminderState(),
    val share: TodayShareState = TodayShareState(),
)

data class TodayDayState(
    val today: LocalDate? = null,
    val selectedDate: LocalDate? = null,
    val leaf: DayLeafUiModel? = null,
    val dayItems: List<UpcomingUiModel> = emptyList(),
)

data class TodayPickerState(
    val showDatePicker: Boolean = false,
    val picker: DatePickerUiModel = DatePickerUiModel(),
)

data class TodayUpcomingState(
    val items: List<UpcomingUiModel> = emptyList(),
)

data class TodayReminderState(
    val showReminderCard: Boolean = false,
)

data class TodayShareState(
    val showShareDay: Boolean = false,
    val showShareQuote: Boolean = false,
)
```

- `DayLeafUiModel`: `weekday`, `monthYear`, `solarDay`, `sealLabel: StringResource` (`ÂM LỊCH` / `MÙNG 1` / `NGÀY RẰM`), `lunarDay`, `lunarMonth`, `lunarYear`, `dayCanChi`, `monthCanChi`, `solarTerm`, `goodHours: List<Chi>`, `currentHour: Chi?` (chỉ khi là hôm nay), `isToday`, `a11yText`.
- `UpcomingUiModel`: `kind`, `weekday`, `day`, `month`, `title`, `subtitle`, `tone` (`RED` / `BLUE`), `target` (đích điều hướng).
- `DatePickerUiModel`: `mode` (`SOLAR` / `LUNAR`), `displayYear`, `displayMonth`, `isLeapMonth`, `cells: List<PickerCellUiModel>`, `selected: LocalDate`, `summary`.
- 2.2 là trạng thái cuộn (không có field riêng), 2.3 là `day.selectedDate != day.today`, 2.8 là `reminder.showReminderCard`.

### `DayDetailScreen` (2.5; sheet 2.6)

```kotlin
data class DayDetailState(
    val isLoading: Boolean = true,
    val date: LocalDate? = null,
    val header: DayDetailHeaderUiModel? = null,
    val goodHours: List<HourUiModel> = emptyList(),
    val currentHour: Chi? = null,
    val goodFor: List<String> = emptyList(),
    val avoidFor: List<String> = emptyList(),
    val goodStars: List<String> = emptyList(),
    val badStars: List<String> = emptyList(),
    val clashingAges: List<String> = emptyList(),
    val prayerShortcut: PrayerShortcutUiModel? = null,
    val showShareDay: Boolean = false,
    val hasError: Boolean = false,
)
```

## Intent và Effect

`TodayIntent` có hơn 15 Intent và 4 cụm thao tác độc lập, nên chia cụm (rule `presentation-mvi.md`): `TodayIntent.Day`, `TodayIntent.Picker`, `TodayIntent.Upcoming`, `TodayIntent.Reminder`, `TodayIntent.Share`.

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Day.SelectPreviousDay`, `Day.SelectNextDay` | `selectedDate ± 1` trong 1900-01-31 … 2100-12-31 | `day.selectedDate`, `day.leaf`, `day.dayItems`; ở biên thì không đổi |
| `Day.SelectToday` | `selectedDate = today` | Như trên |
| `Day.TickClock` (từ bộ hẹn giờ trong ViewModel: nửa đêm và mỗi mốc giờ chẵn) | Cập nhật `today`, `currentHour`; đang xem hôm nay cũ thì sang hôm nay mới | |
| `Day.NavigateToDayDetail` | | Effect `NavigateToDayDetail(date)` |
| `Picker.ShowDatePicker` / `Picker.DismissDatePicker` | | `picker.showDatePicker` |
| `Picker.ChangePickerMode(mode)`, `Picker.ChangePickerMonth(offset)`, `Picker.SelectPickerDate(date)` | Tính lưới (`ObserveMonthGridUseCase` / `lunarYearMonths`) | `picker.picker` |
| `Picker.ConfirmPickerDate` | `day.selectedDate = picker.picker.selected`, đóng sheet | `day.selectedDate`, `picker.showDatePicker = false` |
| `Upcoming.OpenUpcomingItem(item)` | Theo `item.target` | Effect `NavigateToPrayer` / `NavigateToFestival` / `NavigateToMemorial` / `NavigateToEventForm` |
| `Upcoming.NavigateToInstrument`, `NavigateToSutras`, `NavigateToMeditationSetup`, `NavigateToSettings`, `NavigateToEventForm` | | Effect cùng tên |
| `Reminder.ConfirmEnableReminders` | Còn hỏi được: Effect `RequestNotificationPermission`; không: Effect `OpenNotificationSettings` | |
| `Reminder.NotificationPermissionResult(isGranted)` | Cho: `ReminderManager` tự đặt lại nhắc khi quyền đổi (flow-02 quyết định 29) | Thẻ thu lại theo luồng quyền; Effect `ShowMessage(reminders_enabled)` |
| `Reminder.DismissReminderCard` | `AppShellPrefs.reminderCardHiddenUntil = today + 30` | `reminder.showReminderCard = false` |
| `Share.ShowShareDay` / `DismissShareDay`, `ShowShareQuote` / `DismissShareQuote` | | `share.showShareDay` / `share.showShareQuote` |
| `Share.ImageSaved(isSuccess)` | | Effect `ShowMessage(image_saved / image_save_failed)` |

- Effect chia cùng cụm (`TodayEffect.Day`, `.Upcoming`, `.Reminder`, `.Share`); `ShowMessage(message)` nằm thẳng dưới `TodayEffect` vì nhiều cụm cùng dùng. Screen thu effect theo cụm bằng `filterIsInstance`.
- Chia sẻ, lưu ảnh: Content giữ `GraphicsLayer` của ảnh xem trước; Screen chụp, đổi PNG (`ImageBitmap.toPngBytes()` của `core:designsystem`, hàm `expect` / `actual`) rồi gọi `ShareManager` (`koinInject`, việc một lần theo rule MVI), báo kết quả lưu bằng `Share.ImageSaved`.
- Quyền: Screen chạy `PermissionManager.requestNotification()` khi nhận Effect, gửi `NotificationPermissionResult`; quay lại từ cài đặt của máy thì `LifecycleResumeEffect` đọc lại quyền.

`DayDetailIntent`: `NavigateBack`, `ShowShareDay` / `DismissShareDay`, `OpenPrayer`, `NavigateToEventForm`; Effect cùng tên.

## Dữ liệu

- UseCase: `GetCalendarDayUseCase(date)`, `ObserveUpcomingUseCase(today, limit = 3)`, `ObserveDayItemsUseCase(selectedDate)` (`dayItems`, khối "Ngày này" của 2.3), `ObserveMonthGridUseCase`, `PlanRemindersUseCase` ([shared-data](../spec/shared-data.md) mục 2); nội dung: câu mỗi ngày, quy tắc lịch vạn sự (shared-calendar mục 4).
- Manager: `DataStoreManager` (`AppShellPrefs`, `NotificationPrefs`, `DisplayPrefs`), `PermissionManager`, `SystemSettingsManager`, `ShareManager`, `MotionManager` (qua `Theme`).
- Entity / Prefs mới: `AppShellPrefs.reminderCardHiddenUntil`.
- Nội dung: `quotes.json` (365 câu), `almanac.json`; quy tắc đội nội dung phải chốt: lịch vạn sự (PRD 9.4).

## Điều hướng

- Destination: `TodayDestination` (tab), `DayDetailDestination(dateIso: String)`.
- Mở tới: `PrayerDestination(prayerId, dateIso)`, `FestivalDestination`, `MemorialDestination`, `EventFormDestination(dateIso)`, `InstrumentDestination`, `SutrasDestination`, `MeditationSetupDestination`, `SettingsDestination` bằng `backStack.add` (shared-architecture mục 2).
- `LaunchTarget` từ widget ngày → tab `TODAY` (shared-architecture mục 2.3).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Chia sẻ ảnh | Sharesheet | Share sheet |
| Lưu ảnh | MediaStore, không cần quyền | Cần quyền thêm ảnh (chờ duyệt thêm quyền) |
| Hỏi quyền thông báo (2.8) | Android 13+; không hỏi lại được thì mở cài đặt thông báo của app | Hỏi một lần; sau đó mở Cài đặt |
| Haptic | `haptic.toggle` khi chọn ngày ở 2.4 | Như Android (shared-platform) |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `day_view` | Đổi ngày đang xem, mở 2.5 | `source` (`today` / `swipe` / `picker` / `detail` / `widget`), `offset_days` |
| `app_open` | Màn là điểm vào | `source`, `tab` |
| `share_day` (đề xuất) | Bấm Chia sẻ / Lưu ảnh ở 2.6, 2.7 | `kind` (`day` / `quote`), `action` (`share` / `save`) |

## Tiêu chí chấp nhận

1. Ngày âm, can chi, tháng nhuận đúng với fixture 1900–2100 (shared-calendar C1–C3).
2. App đang mở lúc 0:00 thì tờ lịch sang ngày mới trong vòng 1 phút (PRD F01).
3. Cỡ chữ hệ thống lớn nhất: ngày dương, ngày âm hiện đủ, không cắt (PRD F01).
4. "Sắp tới" tối đa 3 thẻ, đúng cửa sổ 14 / 30 ngày, đúng thứ tự, chạm đúng đích.
5. Vuốt đổi ngày, nút Hôm qua / Ngày mai, chip Hôm nay đúng ngày; ở biên 1900 / 2100 không vượt.
6. Thẻ 2.8 chỉ hiện đúng điều kiện; "Ẩn" giữ 30 ngày.
7. Thiếu quy tắc lịch vạn sự thì ẩn khối tương ứng, không hiện chữ mẫu.
8. Ảnh chia sẻ 1080×1350 đúng nội dung ngày đang xem.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | Mapper `CalendarDay` + `AlmanacDay` → `DayLeafUiModel`, `DayDetailHeaderUiModel` | `core:domain` (package `calendar`), `core:common` (`VnFormat`) | F01-1 | `/code-review`, `/simplify` |
| 2 | `AppDayLeaf` ở `core:designsystem` (dùng ở 2.1 và ảnh 2.6 của hai màn) + preview (sáng, tối, cỡ chữ 200%, ngày rằm, tháng nhuận, thiếu giờ hoàng đạo) | `AppHourDial`, `AppSeal` | F01-13, F01-17 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 3 | `TodayViewModel` + `TodayScreen` / `TodayContent` (2.1, 2.2, 2.3) | 1, 2, `ObserveUpcomingUseCase` | F01-2 … F01-6, F01-9, F01-11, F01-14, F01-16 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (bộ hẹn giờ nửa đêm, tính lịch không chạy trên luồng chính) |
| 4 | `DatePickerSheet` (2.4): nối `AppDatePickerSheet` (dùng `AppMonthGrid` bản gọn, README quyết định 17) với State của `TodayScreen` | `ObserveMonthGridUseCase`, `AppDatePickerSheet`, `AppMonthGrid`, `AppSegmentedTabs` | F01-8, F01-12 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 5 | `DayDetailScreen` (2.5) | 1 | F01-10, F01-18 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 6 | Chia sẻ (2.6, 2.7), `toPngBytes()` | `ShareManager` | F01-15 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (mã hoá PNG, ghi ảnh) |
| 7 | Thẻ 2.8 | `PermissionManager`, `PlanRemindersUseCase` | F01-6, F01-7, F01-19 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (đặt báo thức) |

Rủi ro: chuyển cảnh shared element tờ lịch → 2.5 trên iOS (Compose Multiplatform có shared element từ 1.7, kiểm sớm); vuốt ngang trên tờ lịch tranh với cuộn dọc (khoá hướng sau 8 dp đầu); chụp `GraphicsLayer` thành ảnh trên iOS.

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F01-1 | `Unit` (mapper) | 08/12/2026; 09/12/2026 (mùng 1); 23/12/2026 (rằm); ngày trong tháng nhuận 2025 | Đúng chữ, `sealLabel` `ÂM LỊCH` / `MÙNG 1` / `NGÀY RẰM`, `tháng 6 nhuận` |
| F01-2 | `Unit` (`ObserveUpcomingUseCase`) | Mai là mùng 1; dịp lễ cách 14 và 15 ngày; giỗ cách 30 và 31 ngày; 5 việc cùng lúc; hai việc cùng ngày | Đúng cửa sổ; tối đa 3; sắp theo ngày, cùng ngày giỗ trước |
| F01-3 | `Unit` (ViewModel) | `SelectNextDay` ở 2100-12-31; `SelectPreviousDay` ở 1900-01-31 | Không đổi ngày |
| F01-4 | `Unit` (ViewModel, đồng hồ giả) | Đang xem hôm nay, qua 0:00; đang xem ngày khác, qua 0:00 | Sang ngày mới trong 1 phút; giữ ngày khác |
| F01-5 | `Unit` (ViewModel) | Qua mốc 5:00 | `currentHour` từ Dần sang Mão |
| F01-6 | `Unit` (ViewModel) | Quyền: từ chối + nhắc bật + chưa ẩn; đã ẩn 10 ngày trước; đã ẩn 31 ngày trước; có quyền | Hiện; ẩn; hiện; ẩn |
| F01-7 | `Unit` (ViewModel) | `ConfirmEnableReminders` khi còn hỏi được / không hỏi lại được | Effect `RequestNotificationPermission` / `OpenNotificationSettings` |
| F01-8 | `Unit` (picker) | Chế độ âm, tháng 12/2026 (29 ngày); tháng nhuận 6/2025; chuyển tháng ở 1900 / 2100 | 29 ô; tiêu đề có "nhuận"; nút tháng tắt ở biên |
| F01-9 | `Unit` (ViewModel) | Interest = `practice` | `isPracticeFirst = true` |
| F01-10 | `Unit` (2.5) | Quy tắc đủ; thiếu từng khối; ngày rằm | Hiện đủ; ẩn khối thiếu; có nút "Văn khấn rằm" |
| F01-11 | `UI JVM`; iOS: `iOS · sim` | Vuốt trái hai lần rồi chạm chip "Hôm nay" | Ngày +2 rồi về hôm nay |
| F01-12 | `UI JVM`; iOS: `iOS · sim` | Mở 2.4, chọn 23/12, "Xem ngày này" | Ở 2.3 với 23/12 |
| F01-13 | `Preview` (`fontScale = 2f`) | Cỡ chữ 200% trên khung 360 dp | Không cắt chữ số ngày và ngày âm |
| F01-14 | `UI JVM` (semantics gộp); iOS: `iOS · sim`; VoiceOver / TalkBack nghe thật: `Máy thật` | TalkBack / VoiceOver đọc tờ lịch | Một câu gộp như flow-02 mục trợ năng |
| F01-15 | `Máy thật` (Android, iPhone) | Chia sẻ qua Zalo, lưu ảnh | Ảnh đúng, toast đúng |
| F01-16 | `UI JVM` (`MotionManager` giả mức `REDUCED`); cờ hệ thống hai nền tảng: `Máy thật` | Bật giảm chuyển động | Đổi ngày bằng mờ chéo 150 ms |
| F01-17 | `Preview` | Mỗi trạng thái 2.1–2.8 (sáng, 360 × khung); 2.1 tối; 2.1 và 2.5 ở `fontScale = 2f`; 2.3 với tên dịp lễ dài ở `widthDp = 320` | Khớp ảnh `02.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp ([test-plan](../spec/test-plan.md) mục 6) |
| F01-18 | `UI JVM` (`FakeAnalytics`) | Vuốt đổi ngày một lần; mở 2.4 chọn ngày; mở 2.5 | Mỗi thao tác đúng một event `day_view` với `source` `swipe` / `picker` / `detail` và `offset_days` đúng |
| F01-19 | `Máy ảo · drive` (công thức quyền ba nhánh); iOS: `iOS · XCUITest` | Thẻ 2.8: quyền thông báo cho phép; từ chối một lần; từ chối hẳn (công thức quyền của just-test) | Thẻ ẩn, nhắc được đặt; còn hỏi lại được; "Bật nhắc" mở cài đặt thông báo của app |

## Câu hỏi mở

- Quy tắc lịch vạn sự (PRD 9.4) chưa chốt: bản 1 ẩn khối thiếu.
- Thêm quyền ghi ảnh trên iOS cho "Lưu ảnh": chờ Khang duyệt (`CLAUDE.md`).
