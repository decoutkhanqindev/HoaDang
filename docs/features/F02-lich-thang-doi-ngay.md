# F02. Lịch tháng và đổi ngày

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F02; NFR-04 (vùng chạm, cỡ chữ), NFR-09 (giờ Việt Nam) |
| Bản | 1 |
| Module | `feature:calendar` (+ `core:domain`: âm lịch ở package `calendar`, UseCase; `holidays.json`, `occasions.json` ở `core:content`) |
| Design | [`spec/flow-03-calendar.md`](../spec/flow-03-calendar.md) (màn 3.1–3.7, khung 360dp) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Xem cả tháng âm dương, tra và đổi ngày nhanh; xem ngày lễ và ngày nghỉ lễ trong năm (PRD F02).

## User flow

1. Tab Lịch → `CalendarDestination` (tab `CALENDAR`) → 3.1 cho tháng hiện tại, chọn hôm nay.
2. Chạm ô ngày → chọn ngày (3.1; ngày có giỗ / sự kiện là 3.2). Chạm ô ngoài tháng → sang tháng đó. ‹ / › / vuốt ngang → tháng khác. "Hôm nay" → về tháng này, chọn hôm nay.
3. Chạm tên tháng → 3.3 → cuộn bánh xe → "Xong" (sang tháng đã chọn) / "Về tháng này"; vuốt xuống, chạm lớp tối, Back → đóng, không đổi.
4. Thẻ tóm tắt → 2.5; thẻ giỗ → 4.7; thẻ sự kiện → 4.8; thẻ dịp lễ → 5.2; thẻ việc gần nhất → 4.7 / 4.8.
5. "Ngày giỗ & sự kiện" → tab `MEMORIALS` (4.1).
6. Icon Đổi ngày → 3.4 (Dương → Âm) ⇄ 3.5 (Âm → Dương). Ngày âm không có → 3.6 → "Chọn 29 tháng …" → 3.5. "Tạo ngày giỗ vào ngày này" → 4.4 điền sẵn ngày âm; "Tạo sự kiện" → 4.8 điền sẵn ngày dương.
7. Icon Ngày lễ → 3.7 → dòng dịp truyền thống → 5.2; "Đã qua trong năm" → mở / thu.

## Màn hình và trạng thái

### `CalendarScreen` (3.1, 3.2; sheet 3.3)

`CalendarScreen(backStack, onSelectTab)` như màn tab của Aodamn (shared-common-ui mục `MainTabValue`). `CalendarIntent` có 19 Intent, 3 cụm (`Month`, `Picker`, `Open`), nên State chia cụm (rule `presentation-mvi.md`):

```kotlin
data class CalendarState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val month: CalendarMonthState = CalendarMonthState(),
    val picker: CalendarPickerState = CalendarPickerState(),
)

data class CalendarMonthState(
    val today: LocalDate? = null,
    val displayYear: Int = 0,
    val displayMonth: Int = 0,
    val selectedDate: LocalDate? = null,
    val grid: MonthGridUiModel? = null,
    val selectedDay: DayStubUiModel? = null,
    val dayItems: List<DayItemUiModel> = emptyList(),
    val nearestItem: UpcomingStubUiModel? = null,
)

data class CalendarPickerState(
    val showMonthYearPicker: Boolean = false,
    val month: Int = 1,
    val year: Int = 1900,
    val lunarMonths: List<LunarMonthUiModel> = emptyList(),
)
```

- `MonthGridUiModel`: `year`, `month`, `weeks`, `cells: List<DayCellUiModel>`, `lunarMonths: List<LunarMonthUiModel>`, `canGoPrevious`, `canGoNext`.
- `DayCellUiModel`: `date`, `solarDay`, `lunarLabel` ("30", "1/11"), `isInMonth`, `isSunday`, `isToday`, `isSelected`, `moonMark: MoonMarkValue` (`NONE` / `NEW_MOON` / `FULL_MOON`), `hasOccasion`, `hasAnniversary`, `isDayOff`, cùng `weekdayName`, `dayMonthName`, `lunarDateText` (chữ của `VnFormat`) để Content ghép câu trợ năng bằng `stringResource`.
- `LunarMonthUiModel`: `monthName` (`lunarMonthName`, có "nhuận"), `yearCanChi`. Content ghép dòng "Tháng 10 và 11 âm lịch, năm Bính Ngọ" theo số tháng và số năm âm (flow-03 mục 3.1, bảng Dữ liệu).
- `DayStubUiModel`: `date`, `weekdayName`, `day`, `month`, `lunarDateText`, `dayCanChi`, `subtitle: StubSubtitleUiModel`, với `StubSubtitleUiModel` là `Tomorrow(lunarDateText hoặc tên dịp)` ("Mai là mùng 1 tháng 11"), `SolarTerm(name)` ("Tiết Đại tuyết"), `DaysFromToday(days, solarTermName)` ("Còn 8 ngày · tiết Đại tuyết" / "8 ngày trước · tiết …").
- `DayItemUiModel`: `Memorial(card: MemorialCardUiModel)`, `Event(card: EventCardUiModel)`, `Occasion(occasionId, title, lunarDateText)`. `MemorialCardUiModel`: `deceasedId`, `fullName`, `relation`, `photoPath`, `lunarDayMonth` ("8/11"), `weekdayName`, `dayMonth` ("16/12"), `daysLeft`, `kind` (`FIRST` / `FINAL` / `REGULAR`), `yearNumber`. `EventCardUiModel` dùng chung với 4.1 (F04 định nghĩa đủ trường).
- `UpcomingStubUiModel`: `kind` (`ANNIVERSARY` / `EVENT`), `targetId`, `date`, `weekdayName`, `day`, `month`, `relation` / `customRelation` / `title`, `daysLeft`, `lunarDateText`, `anniversaryKind`. Content ghép "Giỗ bà nội · còn 8 ngày", "8 tháng 11 âm · giỗ thường" như thẻ "Sắp tới" của 2.1 (flow-02 mục 2.1).
- Chữ cho người dùng ghép ở Content bằng `stringResource`; ViewModel chỉ đưa số, enum, chữ của `VnFormat` (rule `presentation-mvi.md`).
- 3.2 là `dayItems` khác rỗng; khi đó không hiện `nearestItem`. 3.3 là `picker.showMonthYearPicker`.

### `DateConverterScreen` (3.4, 3.5, 3.6)

```kotlin
data class DateConverterState(
    val direction: ConvertDirectionValue = ConvertDirectionValue.SOLAR_TO_LUNAR,
    val solarInput: LocalDate? = null,
    val lunarInput: LunarInputUiModel = LunarInputUiModel(),
    val result: ConvertResultUiModel? = null,
    val error: ConvertErrorUiModel? = null,
)
```

- `ConvertDirectionValue`: `SOLAR_TO_LUNAR`, `LUNAR_TO_SOLAR` (tham số `direction` của `DateConverterDestination`: `"solar"` / `"lunar"`).
- `LunarInputUiModel`: `day`, `month`, `year`, `yearCanChi`, `isLeapMonth`, `yearLeapMonth: Int?` (tháng nhuận của năm đó, `null` nếu không có). Công tắc "Tháng nhuận" bật được khi `yearLeapMonth == month`; dòng giải thích theo `yearLeapMonth` ("Năm Đinh Mùi không có tháng nhuận" / "Năm Ất Tỵ nhuận tháng 6").
- `ConvertResultUiModel`: `solar: LocalDate`, `weekdayName`, `lunarDateText` (có "nhuận"), `lunarDayName`, `lunarMonthName`, `yearCanChi`, `dayCanChi`, `monthCanChi`.
- `ConvertErrorUiModel`: `DateNotExisting(monthName, yearCanChi, monthLength, isLastMonthOfYear, lastDaySolar, lastDayWeekdayName)`, `LeapMonthNotInYear(month, yearCanChi)`.
- 3.6 là `error != null`; hai nút tạo tắt khi `result == null || error != null`.

### `HolidaysScreen` (3.7)

```kotlin
data class HolidaysState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val updatedAt: LocalDate? = null,
    val yearsWithoutDayOffData: List<Int> = emptyList(),
    val groups: List<HolidayGroupUiModel> = emptyList(),
    val pastRows: List<HolidayRowUiModel> = emptyList(),
    val isPastExpanded: Boolean = false,
)
```

- `HolidayGroupUiModel`: `year`, `month`, `rows: List<HolidayRowUiModel>`.
- `HolidayRowUiModel`: `date`, `weekdayShort`, `day`, `title`, `occasionId: String?` (`null` thì không bấm được), `subtitle: HolidaySubtitleValue` (`LUNAR` / `SOLAR_TERM` / `NONE`) + `lunarDateText` / `solarTermName`, `dayOffCount: Int?`, `isDayOff`, `daysLeft`, `isPast`.

## Intent và Effect

### `CalendarIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Month.SelectDay(date)` | Trong tháng đang xem: đổi ô chọn trên lưới hiện có, không tải lại lưới. Ngoài tháng: như đổi tháng rồi chọn đúng ngày đó | `month.selectedDate`, `month.grid` (`isSelected`), `month.selectedDay`, `month.dayItems` (theo dõi lại `ObserveDayItemsUseCase`) |
| `Month.ShowPreviousMonth`, `Month.ShowNextMonth` | Tháng ± 1 trong 1/1900 … 12/2100; chọn ngày 1, hoặc hôm nay nếu là tháng hiện tại | `month.displayYear`, `month.displayMonth`, theo dõi lại `ObserveMonthGridUseCase`, `month.selectedDate`; ở biên không đổi |
| `Month.SelectToday` | Về tháng hiện tại, chọn hôm nay; đang ở hôm nay thì không đổi | Như trên |
| `Month.TickClock` (bộ hẹn giờ trong ViewModel, lúc nửa đêm) | Cập nhật `today`; ô hôm nay, số ngày còn lại tính lại | `month.today`, `month.grid`, `month.nearestItem` |
| `Picker.ShowMonthYearPicker` / `Picker.DismissMonthYearPicker` | Mở với tháng đang xem / đóng, không đổi | `picker.showMonthYearPicker`, `picker.month`, `picker.year` |
| `Picker.ChangePickerMonth(month)`, `Picker.ChangePickerYear(year)` | Gửi khi bánh xe dừng; tính tháng âm của tháng đã chọn | `picker.month`, `picker.year`, `picker.lunarMonths` |
| `Picker.SelectCurrentMonth` | Bánh xe về tháng hiện tại | `picker.month`, `picker.year` |
| `Picker.ConfirmMonthYear` | Như đổi tháng tới `picker.month / year`, đóng sheet | `month.*`, `picker.showMonthYearPicker = false` |
| `Open.NavigateToDayDetail` | | Effect `Open.NavigateToDayDetail(dateIso)`; gửi `day_view` (`source = calendar`) |
| `Open.NavigateToMemorial(deceasedId)`, `Open.NavigateToEventForm(eventId)`, `Open.NavigateToFestival(occasionId)` | | Effect cùng tên |
| `Open.NavigateToHolidays`, `Open.NavigateToDateConverter`, `Open.NavigateToMemorials` | | Effect cùng tên |
| `Retry` | Theo dõi lại lưới và việc của ngày | `isLoading`, `hasError` |

- Effect chỉ có cụm `CalendarEffect.Open`. Screen: `NavigateToMemorials` → `onSelectTab(MainTabValue.MEMORIALS)`; các Effect khác → `backStack.add(...)` theo shared-architecture mục 2.1.
- Vuốt ngang: Content xử lý cử chỉ (lưới đi theo tay), nhả quá 30% chiều ngang thì gửi `ShowPreviousMonth` / `ShowNextMonth`; chưa tới thì trả về.
- Đổi tháng huỷ việc theo dõi lưới cũ (`flatMapLatest` theo `displayYear / displayMonth`), không để lưới tháng trước ghi đè lưới mới.

### `DateConverterIntent`

8 Intent, 2 cụm: giữ phẳng.

| Intent | Xử lý | State / Effect |
|---|---|---|
| `SelectDirection(direction)` | Đổi hướng, giữ cùng một ngày: bánh xe mới đặt ở ngày của kết quả hiện tại (đang lỗi thì ở ngày 1 cùng tháng) | `direction`, `solarInput` / `lunarInput`, `result`, `error` |
| `ChangeSolarDate(day, month, year)` | Gửi khi bánh xe dừng 120 ms; ngày vượt số ngày của tháng thì về ngày cuối tháng; `ConvertSolarToLunarUseCase` | `solarInput`, `result` |
| `ChangeLunarDate(day, month, year)` | Gửi khi bánh xe dừng 120 ms; năm hay tháng đổi mà mất điều kiện nhuận thì tắt nhuận; `ConvertLunarToSolarUseCase` | `lunarInput`, `result` hoặc `error` |
| `ToggleLeapMonth(isEnabled)` | Chỉ nhận khi `yearLeapMonth == lunarInput.month` | `lunarInput.isLeapMonth`, `result` / `error` |
| `SelectLastDayOfMonth` | Nút "Chọn 29 tháng …" của 3.6: ngày = `monthLength` | `lunarInput.day`, `result`, `error = null` |
| `NavigateToDeceasedForm` | Ngày âm của kết quả (hướng Dương → Âm) hoặc ngày âm đang nhập (Âm → Dương) | Effect `NavigateToDeceasedForm(lunarDay, lunarMonth, lunarYear, isLeapMonth)` |
| `NavigateToEventForm` | Ngày dương của kết quả hoặc ngày dương đang nhập | Effect `NavigateToEventForm(dateIso)` |
| `NavigateBack` | | Effect `NavigateBack` |

- Đo lường: `date_convert` (`direction` = `solar` / `lunar`) gửi khi người dùng đổi ngày và kết quả hiện (không gửi lúc mở màn), tối đa một lần cho mỗi hướng trong một lần mở màn (quyết định 11 của flow-03).
- Lỗi chỉ hiện khi bánh xe đã dừng; trong lúc cuộn giữ kết quả cũ (motion-spec mục 10).

### `HolidaysIntent`

`TogglePastHolidays(isExpanded)` → `isPastExpanded`; `NavigateToFestival(occasionId)` → Effect cùng tên (chỉ dòng có `occasionId`); `NavigateBack`; `Retry`.

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md) mục 1, 2):
  - `ObserveMonthGridUseCase(year, month)`: lưới, dấu, tháng âm;
  - `GetCalendarDayUseCase(date)`: thẻ tóm tắt;
  - `ObserveDayItemsUseCase(date)`: việc của ngày chọn;
  - `ObserveUpcomingUseCase(today, limit = 1, kinds = {ANNIVERSARY, EVENT})`: thẻ việc gần nhất;
  - `ConvertSolarToLunarUseCase(date)`, `ConvertLunarToSolarUseCase(lunar)`;
  - `GetHolidaysUseCase(today, months = 12)`, `GetContentInfoUseCase` (ngày cập nhật, năm đã có dữ liệu nghỉ).
- Hàm thuần dùng chung: `anniversaryDate` (shared-data mục 1.1), `LunarCalendar.lunarYearMonths` (tháng nhuận của năm, số ngày của tháng âm, shared-calendar mục 3), `VnFormat` (`lunarDateText`, `lunarDayName`, `lunarMonthName`, `canChiName`, `weekdayName`, `weekdayShort`, `dayMonth`, `daysLeft`).
- Nội dung: `occasions.json` (dịp lễ, `OccasionDateRule`), `holidays.json` (ngày nghỉ theo năm, ngày cập nhật). Bản mới của gói nội dung tải qua `CheckContentUpdateUseCase` khi mở app có mạng (PRD F02, tiêu chí 2), không cần ra bản app.
- Entity / Prefs mới: không.

## Điều hướng

- Destination: `CalendarDestination` (tab `CALENDAR`), `DateConverterDestination(direction: String = "solar")`, `HolidaysDestination` (shared-architecture mục 2.1, 2.2).
- Mở tới bằng `backStack.add`: `DayDetailDestination(dateIso)`, `MemorialDestination(deceasedId)`, `EventFormDestination(eventId / dateIso)`, `DeceasedFormDestination(lunarDay, lunarMonth, lunarYear, isLeapMonth)`, `FestivalDestination(occasionId)`, `DateConverterDestination`, `HolidaysDestination`. Đổi sang 4.1 bằng `onSelectTab(MEMORIALS)`.
- Widget lịch tháng (luồng 11) mở `MainDestination(initialTab = "CALENDAR")`.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Vuốt đổi tháng | Chừa 24 dp hai mép cho cử chỉ back của hệ điều hành | Chừa mép trái cho cử chỉ vuốt về |
| Bánh xe (3.3, 3.4, 3.5) | `haptic.tick` mỗi nấc (tối đa 1 lần / 40 ms) | `UISelectionFeedbackGenerator` (motion-spec mục 3) |
| Lỗi ngày (3.6) | `haptic.reject` | Như Android (shared-platform) |
| Back | Back đóng sheet 3.3 trước; ở 3.4 / 3.7 về màn trước | Vuốt mép trái về màn trước |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `date_convert` | Đổi ngày ở 3.4 / 3.5 và kết quả hiện, tối đa một lần mỗi hướng mỗi lần mở màn | `direction` (`solar` / `lunar`) |
| `day_view` | Mở 2.5 từ thẻ tóm tắt | `source = calendar` (giá trị mới, thêm vào danh sách của F01), `offset_days` |

## Tiêu chí chấp nhận

1. Đổi ngày khớp bảng tham chiếu 1900–2100 (shared-calendar C1–C3) ở cả hai chiều (PRD F02).
2. Ngày âm không tồn tại (ngày 30 của tháng thiếu, tháng nhuận không có trong năm) báo lỗi rõ ràng, có lối sửa (PRD F02).
3. Dữ liệu ngày nghỉ lễ trên máy chủ thay đổi thì người dùng thấy ở lần mở app có mạng kế tiếp (PRD F02).
4. Lưới: số dương to, số âm nhỏ, mùng 1 ghi kèm tháng âm ("1/11"); dấu rằm, mùng 1, ngày lễ, ngày giỗ, ngày nghỉ lễ có hình riêng và có chú thích (PRD F02; quyết định 5 của flow-03).
5. Ô ngày có vùng chạm 48 × 48 dp (NFR-04; quyết định 6 của flow-03).
6. Xoá hay thêm ngày giỗ ở màn khác rồi quay lại 3.1: dấu giỗ trên lưới đúng ngay, không cần đổi tháng.
7. Cỡ chữ 200%: tiêu đề tháng, chú thích, thẻ tóm tắt xuống dòng, không cắt; lưới giữ 7 cột.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `anniversaryDate`, `ObserveMonthGridUseCase`, `ObserveDayItemsUseCase`, `kinds` của `ObserveUpcomingUseCase`, `GetHolidaysUseCase`, `ConvertSolarToLunarUseCase`, `ConvertLunarToSolarUseCase` | `core:domain` (package `calendar`), `core:data` (repository) | T6, T7, T16–T18, F02-1 | `/code-review`, `/simplify`; tuỳ chọn: ANR (đọc Room, gói nội dung) |
| 2 | Mapper domain → `MonthGridUiModel`, `DayStubUiModel`, `MemorialCardUiModel`, `HolidayRowUiModel`, `ConvertResultUiModel` | 1, `VnFormat` | F02-2, F02-3 | `/code-review`, `/simplify` |
| 3 | Khối tháng của 3.1: `AppMonthGrid` (ô ngày, dấu; ở `core:designsystem`, dùng cả 2.4, README quyết định 17), chú thích (chỉ 3.1, ở feature) + preview; `AppMemorialCard` ở `core:designsystem` (dùng cả 4.1) | `AppGlass`, `AppMonthGrid`, `AppDateStub`, `AppPortraitFrame` | F02-12, F02-13 | `/code-review`, `/simplify`; tuỳ chọn: perf (42 ô, vẽ dấu, kính chọn trượt) |
| 4 | `CalendarViewModel` + `CalendarScreen` / `CalendarContent` (3.1, 3.2), vuốt đổi tháng | 1–3 | F02-4 … F02-7, F02-14, F02-15, F02-18, F02-19 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (đổi tháng liên tục, tính lịch không chạy trên luồng chính) |
| 5 | `MonthYearPickerSheet` (3.3) | `AppSheet`, `AppDateWheel` | F02-8, F02-16 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 6 | `DateConverterViewModel` + màn (3.4–3.6) | 1, `AppDateWheel`, `AppSwitchRow` | F02-9, F02-10, F02-17, F02-20 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 7 | `HolidaysViewModel` + màn (3.7) | 1, `AppFoldRow`, `AppBadge` | F02-11, F02-21 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

Rủi ro: vuốt ngang trên lưới tranh với cuộn dọc của màn (khoá hướng sau 8 dp đầu, như tờ lịch của F01); bánh xe 3 cột trên iOS (cảm giác cuộn, rung qua nấc) cần chạy thử trên máy thật; khung 6 tuần làm màn dài thêm 62 dp khi đổi tháng (nội dung dưới nhảy, nên kiểm trên máy).

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F02-1 | `Unit` (đổi ngày) | Dương → âm: 16/12/2026; 20/2/2027; 8/12/2026. Âm → dương: rằm tháng Giêng Đinh Mùi; 30 tháng Chạp Bính Ngọ; 1/4 nhuận 2026; 1/6 nhuận 2025 | 8 tháng 11 Bính Ngọ (ngày Giáp Tý, tháng Canh Tý); rằm tháng Giêng; 30 tháng 10; 20/2/2027 Thứ Bảy; `DateNotExisting(29)`; `LeapMonthNotInYear`; 25/7/2025 |
| F02-2 | `Unit` (mapper lưới) | Tháng 12/2026 chọn 8/12; tháng 1/2027; tháng 2/2027 | 35 ô; ô 9/12 `lunarLabel` "1/11", `NEW_MOON`; ô 23/12 `FULL_MOON`; ô 16/12 `hasAnniversary`; ô 1/1/2027 không dấu. Tháng 1/2027: một năm âm, tháng 11 và tháng Chạp Bính Ngọ. Tháng 2/2027: 28 ô, hai năm âm (tháng Chạp Bính Ngọ và tháng Giêng Đinh Mùi) |
| F02-3 | `Unit` (dòng phụ tóm tắt) | Chọn 8/12 (mai mùng 1); chọn 16/12; chọn 1/12; chọn hôm nay khi mai không có gì | `Tomorrow`; `DaysFromToday(8, Đại tuyết)`; `DaysFromToday(-7, …)`; `SolarTerm` |
| F02-4 | `Unit` (ViewModel) | `ShowNextMonth` ở 12/2100; `ShowPreviousMonth` ở 1/1900; `ShowNextMonth` từ 12/2026 | Không đổi; không đổi; 1/2027, chọn 1/1/2027 |
| F02-5 | `Unit` (ViewModel) | `SelectDay` ô ngoài tháng 1/1/2027 khi đang xem 12/2026 | Sang 1/2027, chọn 1/1/2027 |
| F02-6 | `Unit` (ViewModel) | Ngày chọn không có việc, có giỗ 16/12; có cả sự kiện 10/12 | `nearestItem` là giỗ 16/12; là sự kiện 10/12 (gần hơn) |
| F02-7 | `Unit` (ViewModel, đồng hồ giả) | Đang mở 3.1 qua 0:00 sang 9/12 | `today` 9/12; ô hôm nay đổi; `daysLeft` giảm 1 |
| F02-8 | `Unit` (ViewModel) | Mở 3.3, đổi sang 2/2027, `ConfirmMonthYear`; mở lại, `DismissMonthYearPicker` | Lưới 2/2027 (28 ô); không đổi |
| F02-9 | `Unit` (ViewModel) | Âm → Dương: chọn năm Ất Tỵ tháng 6, bật nhuận; đổi sang tháng 7 | Bật được; nhuận tự tắt, kết quả tháng 7 thường |
| F02-10 | `Unit` (ViewModel) | 30 tháng Chạp Bính Ngọ → `SelectLastDayOfMonth`; Dương → Âm 31/2 | `error` rồi 29 tháng Chạp = 5/2/2027, `error = null`; bánh xe về 28/2 |
| F02-11 | `Unit` (ViewModel) | 3.7 với dữ liệu mẫu; năm 2028 chưa có dữ liệu nghỉ | Nhóm theo tháng, dòng Tết Dương lịch `occasionId = null`; `yearsWithoutDayOffData` có 2028 |
| F02-12 | `Preview` | Mọi trạng thái 3.1–3.7 (sáng, 360 × khung); 3.1 tối; 3.1, 3.4, 3.7 ở `fontScale = 2f`; 3.2 với tên người 40 ký tự ở `widthDp = 320`; tháng 6 tuần (8/2026) | Khớp ảnh `03.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp (sau khi vẽ lại theo quyết định 5, 6) |
| F02-13 | `Preview` (`--component-tree`) | Ô ngày, nút ‹ ›, "Về tháng này", "Chọn 29 tháng Chạp" | Vùng chạm ≥ 48 dp |
| F02-14 | `UI JVM`; iOS: `iOS · sim` | Vuốt trái hai lần trên lưới rồi chạm "Hôm nay" | 2/2027 rồi về 12/2026, chọn hôm nay |
| F02-15 | `UI JVM` (module `shared`, `App()` với dữ liệu trong bộ nhớ); iOS: `iOS · sim` | Chạm ô 16/12 → thẻ giỗ → 4.7 → xoá ngày giỗ → quay lại | 3.1 không còn dấu giỗ 16/12 (tiêu chí 6) |
| F02-16 | `UI JVM`; iOS: `iOS · sim` | Chạm tên tháng, cuộn bánh xe sang 2/2027, "Xong" | Lưới 2/2027 |
| F02-17 | `UI JVM` (module `shared`); iOS: `iOS · sim` | 3.4 đổi sang 16/12/2026 → "Tạo ngày giỗ vào ngày này" | 4.4 điền sẵn 8 tháng 11 Bính Ngọ |
| F02-18 | `UI JVM` (semantics); iOS: `iOS · sim`; VoiceOver: `Máy thật` | TalkBack / semantics ô 16/12 | Đọc "Thứ Tư 16 tháng 12, 8 tháng 11 âm, có ngày giỗ" |
| F02-19 | `UI JVM` (`FakeAnalytics`) | Mở 2.5 từ thẻ tóm tắt | Đúng một event `day_view` (`offset_days = 0`, `source = calendar`) |
| F02-20 | `UI JVM` (`FakeAnalytics`) | 3.4: cuộn tới ba ngày khác nhau; chuyển sang 3.5 cuộn một lần | Đúng một event `date_convert` với `direction = solar` và một với `direction = lunar` |
| F02-21 | `Unit` (nguồn gói nội dung giả trả bản mới); khói qua mạng thật: `Máy ảo · drive` (test-plan mục 1) | Đổi `holidays.json` trên máy chủ thử (thêm một ngày nghỉ), mở app có mạng rồi mở 3.7 | Dòng mới có nhãn "Nghỉ lễ", ngày "Cập nhật" mới (PRD F02, tiêu chí 2); iOS: `Máy thật` |

## Câu hỏi mở

- Vẽ lại 2.4, 3.1, 3.2 theo quyết định 5 (dấu "Ngày lễ") và 6 (cột 48 dp) của flow-03: đã đưa vào việc vẽ lại, chờ Khang xem bản vẽ mới.
- Máy chủ thử cho gói nội dung (F02-21) chưa có: cần khi dựng `core:content` (tech-design mục 10).
- Quy tắc ngày giỗ (tháng nhuận, ngày 30) đang theo đề xuất ở shared-data mục 1.1, chờ đội nội dung chốt (PRD 9.4).
