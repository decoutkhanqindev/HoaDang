# Dữ liệu: `core:domain`, `core:database`, `core:datastore`, `core:content`, `core:data`

Tài liệu "sẵn sàng để code", chưa hiện thực. Bám rule [`data.md`](../../.claude/rules/data.md), [`architecture.md`](../../.claude/rules/architecture.md), [`coroutines.md`](../../.claude/rules/coroutines.md), tech-design mục 8 và 10, PRD mục 8, 9, 12.

## 1. Model domain (`core:domain`)

`data class` bất biến, không annotation Room / serialization (rule `data.md`). Kiểu ngày dùng `LocalDate` / `LocalTime` / `LocalDateTime`; ngày âm dùng `LunarDate` của package `calendar` trong `core:domain`.

| Model | Trường | Ghi chú |
|---|---|---|
| `Deceased` | `id: Long`, `fullName: String`, `relation: Relation`, `customRelation: String?`, `deathDate: LunarDate`, `photoPath: String?`, `note: String?`, `reminder: AnniversaryReminder` | `Relation`: `PATERNAL_GRANDFATHER`, `PATERNAL_GRANDMOTHER`, `MATERNAL_GRANDFATHER`, `MATERNAL_GRANDMOTHER`, `FATHER`, `MOTHER`, `OTHER` (chip ở 4.4) |
| `AnniversaryReminder` | `daysBefore: Int = 7` (1–30), `time: LocalTime = 09:00`, `isEveningBeforeEnabled: Boolean = true`, `eveningTime: LocalTime = 18:00` | PRD F04 |
| `Anniversary` | `deceased`, `nextDate: LocalDate`, `nextLunar: LunarDate`, `kind: AnniversaryKind`, `yearNumber: Int`, `daysLeft: Int` | `AnniversaryKind`: `FIRST` (giỗ đầu), `FINAL` (giỗ hết), `REGULAR` (giỗ thường); quy tắc ở mục 1.1 |
| `PersonalEvent` | `id`, `title`, `date: EventDate`, `isYearly: Boolean`, `reminder: EventReminder` | `EventDate` là `Solar(LocalDate)` hoặc `Lunar(LunarDate)`; lặp hằng năm thì chỉ dùng ngày, tháng (năm của `date` là năm tạo) |
| `EventReminder` | `daysBefore: Int = 1` (1–30), `time: LocalTime = 09:00` | Bản vẽ 4.8 "Trước 1 ngày lúc 9:00"; sự kiện không có nhắc chiều hôm trước |
| `PersonalEventInstance` | `event`, `nextDate: LocalDate`, `nextLunar: LunarDate`, `daysLeft: Int`, `isPast: Boolean` | Sự kiện không lặp đã qua: `isPast = true`, `nextDate` là chính ngày đó |
| `DeletedDeceased` | `deceased`, `offeringChecks: List<OfferingCheck>`, `trashPhotoPath: String?`, `customOfferings: List<CustomOffering>` | Bản chụp để Hoàn tác xoá (4.9), gồm món sắm lễ tự thêm (flow-04 quyết định 18) |
| `Occasion` | `id`, `name`, `category` (chữ nhỏ trên tiêu đề 5.2, vd "Tết"), `rule: OccasionDateRule`, `summary`, `offerings: List<OfferingItem>`, `vegetarianOfferings: List<OfferingItem>?` (có thì 5.2 hiện "Mâm mặn / Mâm chay"), `prayerIds: List<String>`, `tips: List<String>`, `isDayOff: Boolean`, `isReminderDefault: Boolean` | Từ gói nội dung; `OfferingItem(text, note: String?)` |
| `OccasionInstance` | `occasion`, `date: LocalDate`, `lunar: LunarDate?`, `daysLeft: Int`, `isPast: Boolean` | Tính cho 12 tháng tới (3.7, 5.1) |
| `OccasionDateRule` | `LunarYearly(month: Int, day: Int)`, `LunarMonthly(day: Int)`, `SolarTermDay(term: SolarTerm)`, `SolarYearly(month: Int, day: Int)` | `LunarMonthly` là mùng 1, rằm hằng tháng. Ngày 30 mà tháng chỉ có 29 ngày thì lấy ngày cuối tháng (Giao thừa là `LunarYearly(12, 30)`) |
| `Prayer` | `id`, `title`, `categoryId`, `minutes`, `whenToUse`, `offerings`, `body: List<PrayerBlock>`, `source`, `reviewedBy`, `reviewedAt` | `PrayerBlock` là `Text(String)` hoặc `Field(PrayerField)`; `PrayerField`: `LUNAR_DATE`, `SOLAR_DATE`, `DEVOTEE_NAME`, `DEVOTEE_ADDRESS`, `DECEASED_NAME`, `DECEASED_RELATION`, … |
| `PrayerCategory` | `id`, `name`, `count`, `iconKey` | 5.4 |
| `Sutra` | `id`, `title`, `categoryId`, `minutes`, `intro`, `parts: List<SutraPart>`, `translator`, `source`, `reviewedBy` | `SutraPart`: `title`, `text`, `role` (`INTRO` / `REPEAT` / `OUTRO`, dùng cho lặp biến bản 2) |
| `ReadingState` | `contentType`, `contentId`, `partIndex`, `offset`, `isFavorite`, `lastOpenedAt` | 6.7, 8.1 |
| `PracticeSession` | `id`, `type: PracticeType`, `startedAt: Instant`, `durationSeconds`, `count` | `PracticeType`: `MO`, `BELL`, `KHANH`, `MALA`, `MEDITATION`; bản 2: `BREATHING`, `READ_ALOUD` |
| `Holiday` | `name`, `from: LocalDate`, `to: LocalDate`, `isDayOff`, `source` | 3.7 |
| `ContentInfo` | `packVersion: Int`, `updatedAt: LocalDate`, `holidaysUpdatedAt: LocalDate`, `holidayYears: List<Int>` (các năm đã có dữ liệu nghỉ lễ), `hasUpdateSource: Boolean` (có nơi tải gói mới) | 3.7 (dòng "Cập nhật ngày …", năm chưa có dữ liệu), 10.8 |
| `HolidayItem` | `date: LocalDate`, `lunar: LunarDate`, `title`, `occasionId: String?`, `isDayOff: Boolean`, `dayOffCount: Int?`, `daysLeft: Int`, `isPast: Boolean` | Một dòng của 3.7: gộp `OccasionInstance` (trừ `LunarMonthly`) và `Holiday` cùng ngày thành một dòng |
| `MonthGrid` | `year`, `month`, `weeks: Int` (4–6), `cells: List<MonthCell>` (`weeks × 7`, bắt đầu từ Thứ Hai của tuần chứa ngày 1), `lunarMonths: List<LunarMonth>` (các tháng âm mà tháng dương chạm tới) | 2.4, 3.1, 3.2, widget tháng |
| `MonthCell` | `day: CalendarDay`, `isInMonth`, `isToday`, `hasAnniversary`, `hasOccasion` (dịp không phải `LunarMonthly`), `isDayOff` | Ô ngoài tháng: các cờ dấu luôn `false` (bản vẽ 3.1: 1/1/2027 không có gạch nghỉ lễ). Ô đang chọn là state của màn, không nằm trong model |
| `LunarConversion` | `Found(day: CalendarDay)`, `DateNotExisting(monthLength: Int)`, `LeapMonthNotInYear(leapMonth: Int?)` | Kết quả của `ConvertLunarToSolarUseCase`; lỗi là giá trị, không ném exception |
| `DailyQuote` | `id`, `text`, `source`, `kind` | 2.1 |
| `UpcomingItem` | `kind` (`MUNG1`, `RAM`, `OCCASION`, `ANNIVERSARY`, `EVENT`), `date`, `title`, `subtitle`, `targetId` | "Sắp tới" ở 2.1, widget |

### 1.1 Quy tắc ngày giỗ (chờ đội nội dung chốt, PRD mục 9.4)

Đề xuất để code chạy được trước khi chốt, đọc từ `anniversary_rules.json` của gói nội dung (không viết cứng):

- Giỗ đầu năm thứ 1, giỗ hết năm thứ 2 sau năm mất (`firstYear = 1`, `finalYear = 2`), còn lại giỗ thường "năm thứ N" (N = năm âm hiện tại − năm âm mất).
- Mất vào tháng nhuận: giỗ tính theo tháng chính cùng số (`leapMonthRule = SAME_MONTH_REGULAR`).
- Mất ngày 30 mà năm đó tháng chỉ có 29 ngày: giỗ ngày 29 (`missingDay30Rule = USE_DAY_29`).
- Đội nội dung đổi các giá trị trong tệp quy tắc; test chạy theo tệp (mục 8).
- `anniversary_rules.json` có thêm `prayerIds` theo loại giỗ (`FIRST`, `FINAL`, `REGULAR`): nút văn khấn và danh sách sắm lễ ở 4.7 lấy từ bài văn khấn đó (`Prayer.offerings`).
- Một hàm thuần ở `core:domain` tính ngày giỗ trong một năm âm theo các quy tắc trên: `anniversaryDate(deathDate: LunarDate, lunarYear: Int, rules: AnniversaryRules): LocalDate`. `ObserveAnniversariesUseCase`, `ObserveDayItemsUseCase`, `ObserveMonthGridUseCase` cùng gọi hàm này, để dấu trên lưới, thẻ "Sắp tới" và trang ngày giỗ không lệch nhau.

## 2. Repository và UseCase (`core:domain`)

Interface `XxxRepository` theo nhu cầu nghiệp vụ, không lộ entity / Prefs (rule `data.md`). UseCase một lần trả `Result<T>` (`suspendRunCatching`), UseCase theo dõi trả `Flow<T>` (rule `architecture.md`). Tên động từ + danh từ.

| Repository | Hàm chính |
|---|---|
| `CalendarRepository` | `day(date): CalendarDay`, `month(year, month): List<CalendarDay>` (bộ đệm), `almanac(date): AlmanacDay` |
| `DeceasedRepository` | `observeAll(): Flow<List<Deceased>>`, `get(id)`, `save(deceased): Long`, `delete(id)`, `restore(deceased)` |
| `PersonalEventRepository` | `observeAll()`, `get(id)`, `save`, `delete` |
| `OccasionRepository` | `occasions(): List<Occasion>`, `offeringChecks(key, instanceDate): Flow<Set<Int>>`, `toggleOffering(key, instanceDate, index)` |
| `PrayerRepository` | `categories()`, `byCategory(id)`, `search(query)`, `get(id)`, `observeFavorites()`, `observeRecent()` |
| `SutraRepository` | `categories()`, `byCategory(id)`, `search(query)`, `get(id)` |
| `ReadingStateRepository` | `observe(contentType, contentId)`, `savePosition(…)`, `toggleFavorite(…)`, `observeInProgress()` |
| `PracticeRepository` | `record(session)`, `observeToday(today): Flow<PracticeStats>` |
| `ContentRepository` | `info(): ContentInfo`, `checkForUpdate(): Result<Boolean>`, `holidays(year)`, `quote(date)`, `anniversaryRules()`, `almanacRules()` |
| `BackupRepository` | `export(includePhotos): Result<BackupFile>`, `import(file): Result<BackupSummary>` |
| `ReminderSettingsRepository`, `MindfulnessSettingsRepository`, `WidgetSettingsRepository` | Đọc, trả model đầu vào của domain (`ReminderSettings`, `MindfulnessSettings`, `WidgetSettings`); Impl ở `core:data` map từ `NotificationPrefs`, `MeditationPrefs`, `WidgetPrefs` (rule `architecture.md`, Khang chốt 28/11/2026). Tín chủ của văn khấn không cần: ViewModel truyền `PrayerFillContext` (F07). Ghi theo việc: `MindfulnessSettingsRepository.skipMindfulnessUntil(date)` ("Tắt hôm nay", M4 nhóm 2 bước 4) |

Interface hạ tầng do domain khai, Manager ở `core:platform` cài (rule `architecture.md`):

| Interface | Hàm | Cài bởi |
|---|---|---|
| `ReminderScheduler` | `reschedule()`: gọi `PlanRemindersUseCase(now)` rồi đặt danh sách | `ReminderManager` |
| `BellScheduler` | `reschedule()`: gọi `PlanBellsUseCase(now)` rồi đặt | `BellManager` |
| `WidgetUpdater` | `refresh()`: gọi `BuildWidgetSnapshotUseCase(today)`, ghi, vẽ lại | `WidgetManager` |
| `PortraitStorage` | `moveToTrash(path): String?`, `restoreFromTrash(trashPath): String?` | `PortraitManager` |

| UseCase | Dùng ở màn | Trả |
|---|---|---|
| `GetCalendarDayUseCase(date)` | 2.1, 2.3, 2.5, 2.6 | `Result<DayInfo>` (ngày + lịch vạn sự + câu mỗi ngày) |
| `ObserveUpcomingUseCase(today, limit, kinds = mọi loại)` | 2.1, 2.2, 3.1 (`kinds = {ANNIVERSARY, EVENT}`, `limit = 1`), widget | `Flow<List<UpcomingItem>>` |
| `ObserveDayItemsUseCase(date)` | 2.3, 3.1, 3.2 | `Flow<List<UpcomingItem>>`: giỗ (ngày giỗ trong năm âm của `date`), sự kiện, dịp lễ trừ `LunarMonthly` đúng ngày `date`; giỗ đứng trước |
| `ObserveMonthGridUseCase(year, month)` | 2.4, 3.1, 3.2, widget tháng (lấy `first()`) | `Flow<MonthGrid>` (phát lại khi ngày giỗ, dữ liệu nghỉ lễ đổi): `weeks` (4–6, số tuần tháng đó chạm tới, tuần bắt đầu Thứ Hai) × 7 ô; dấu rằm / mùng 1 / dịp lễ / giỗ / nghỉ lễ chỉ cho ô trong tháng |
| `ConvertSolarToLunarUseCase(date)`, `ConvertLunarToSolarUseCase(lunar)` | 3.4–3.6, 4.4 | `Result<CalendarDay>`; `Result<LunarConversion>` (lỗi `DateNotExisting`, `LeapMonthNotInYear` là giá trị trả về, không ném exception riêng) |
| `GetHolidaysUseCase(today, months = 12)` | 3.7 | `Result<List<HolidayItem>>` từ 1/1 năm nay tới hết `months` tháng tới, sắp theo ngày; `isPast` cho ngày đã qua (khối "Đã qua trong năm") |
| `ObserveAnniversariesUseCase(today)` | 4.1, 2.1, widget đếm ngược | `Flow<List<Anniversary>>` sắp theo `daysLeft` |
| `GetDeceasedUseCase(id)`, `ObserveMemorialUseCase(deceasedId, today)`, `SaveDeceasedUseCase(input)`, `DeleteDeceasedUseCase(id)`, `RestoreDeceasedUseCase(deleted)` | 4.4, 4.7, 4.9, 4.10 | `ObserveMemorialUseCase` trả `Flow<Anniversary?>` (null khi đã xoá); `SaveDeceasedUseCase` kiểm hợp lệ (mục 7), ghi, lên lịch nhắc lại qua `ReminderScheduler`, trả `Result<DeceasedSaveResult>` (`Saved(id)` hoặc `Invalid(errors)`, lỗi là giá trị); `DeleteDeceasedUseCase` xoá dòng, đánh dấu sắm lễ, món sắm lễ tự thêm (`customOfferingsOf`, `deleteCustomOfferings`), chuyển ảnh vào `portraits/tmp/` qua `PortraitStorage`, đặt lại nhắc, trả `Result<DeletedDeceased>`; `RestoreDeceasedUseCase` ghi lại đúng id, đánh dấu, món tự thêm (`restoreCustomOfferings`, giữ `id`), ảnh, lịch nhắc |
| `ObservePersonalEventsUseCase(today)`, `GetPersonalEventUseCase(id)`, `SavePersonalEventUseCase`, `DeletePersonalEventUseCase(id)`, `RestorePersonalEventUseCase(event)` | 4.1, 4.8 | `ObservePersonalEventsUseCase` trả `Flow<List<PersonalEventInstance>>` sắp theo `nextDate`, sự kiện đã qua ở cuối; lưu / xoá đặt lại lịch nhắc |
| `ObserveOccasionsUseCase(today)` | 5.1, 3.7, 10.4 | `Flow<List<OccasionInstance>>` |
| `ObserveOfferingChecklistUseCase(key, instanceDate)`, `ToggleOfferingItemUseCase(key, instanceDate, index)` | 4.7, 5.2, 5.3 | Đánh dấu theo từng lần lễ (ngày dương của lần đó), nên giữ tới hết ngày lễ rồi lần sau bắt đầu trống (PRD F06); `key` là `occasionId` (mâm chay: `occasionId:chay`), hoặc `deceased:<id>` cho ngày giỗ; món tự thêm đánh dấu với `index = CustomOffering.checkIndex` (`-id`) |
| `ObserveCustomOfferingsUseCase(key)`, `AddCustomOfferingUseCase(key, text)`, `RemoveCustomOfferingUseCase(key, id)` | 5.2 | Món sắm lễ tự thêm theo `key` (như trên), giữ qua mọi lần lễ; thêm: cắt khoảng trắng, rỗng thì lỗi, tối đa `MAX_LENGTH = 60`; xoá: xoá món và mọi dấu `-id` của `key` (flow-05 quyết định 7) |
| `PurgeOldOfferingChecksUseCase(today)` | Mở app | Xoá dấu sắm lễ có `instance_date` trước `today` trừ `KEEP_YEARS = 1` năm, gồm cả dấu món tự thêm; gọi từ `AndroidEntryPoints.onAppOpened()` và `IosEntryPoints` |
| `GetPrayerUseCase(id, context)` | 5.8, 5.9 | `Result<FilledPrayer>`: điền ngày, tín chủ, người đã khuất; trường thiếu để trống có đánh dấu (5.9) |
| `SearchPrayersUseCase(query)`, `SearchSutrasUseCase(query)` | 5.5, 8.4 | Bỏ dấu (`foldVietnamese`), chỉ mục FTS |
| `GetPrayerCategoriesUseCase`, `GetPrayersByCategoryUseCase(categoryId)`, `ObservePrayerFavoritesUseCase`, `ObserveRecentPrayersUseCase(limit)` | 5.4, 5.7 | Nhóm có `name`, `count`, `iconKey`; bài có `minutes`, `whenToUse` ngắn; yêu thích và gần đây lấy từ `reading_state` (`isFavorite`, `lastOpenedAt`) với `contentType = prayer` |
| `GetSutraCategoriesUseCase`, `GetSutrasByCategoryUseCase(categoryId)`, `GetSutraUseCase(id)`, `ObserveSutraFavoritesUseCase` | 8.1–8.3 | Bài có `minutes`, số phần, `intro`, `translator`, `reviewedBy`, `contentVersion`, ngày bản nội dung; yêu thích từ `reading_state` (`contentType = sutra`) |
| `GetReadableUseCase(type, id)`, `ObserveReadingStateUseCase(type, id)`, `SaveReadingPositionUseCase`, `ToggleFavoriteUseCase(contentType, id)` | 5.7, 5.8, 6.x, 8.x | `GetReadableUseCase` trả tên, các phần, mã bài (`code`), bản nội dung (`contentVersion`) |
| `RecordPracticeSessionUseCase`, `ObserveTodayPracticeUseCase`, `ObserveInProgressUseCase` | 7.x, 9.8, 2.1 | `ObserveTodayPracticeUseCase` trả `Flow<PracticeStats>` (số lần gõ, số hạt, số vòng, phút lần hạt, phút thiền của hôm nay); `ObserveInProgressUseCase` trả bài kinh đọc dở gần nhất (`reading_state` có vị trí, `contentType = sutra`) |
| `PlanRemindersUseCase(now)` | Mở app, lưu ngày giỗ / sự kiện, đổi cài đặt nhắc, khởi động lại máy | `Result<List<PlannedNotification>>` cho `ReminderManager` (mục 6) |
| `PlanBellsUseCase(now)` | 9.9, 9.1 | `Result<BellPlan>` cho `BellManager` |
| `SkipMindfulnessBellsUseCase(until)` | 9.11 ("Tắt hôm nay" trên thông báo) | Ghi `skipUntil`, gọi `BellScheduler.reschedule()`; `Result<Unit>` |
| `BuildWidgetSnapshotUseCase(today)` | Widget (11.x) | `Result<WidgetSnapshot>`: 60 ngày tới (ngày âm, can chi, mùng 1 / rằm, dịp lễ, ngày giỗ, giờ hoàng đạo, câu mỗi ngày), lưới tháng hiện tại và tháng sau, mốc đếm ngược theo `WidgetPrefs.countdownTarget`, kiểu dáng theo `WidgetPrefs.styles` (tech-design mục 11); gọi khi dữ liệu hay cài đặt widget đổi và lúc 0:00 |
| `ExportBackupUseCase(includePhotos)`, `ReadBackupSummaryUseCase(bytes)`, `ImportBackupUseCase(bytes)` | 10.6, 10.7 | `ReadBackupSummaryUseCase` đọc `backup.json` (ngày xuất, số ngày giỗ, số sự kiện, `schemaVersion`) để hiện 10.7 mà chưa ghi gì; `ImportBackupUseCase` thay toàn bộ trong một giao dịch, rồi đặt lại lịch nhắc, chuông, widget qua `ReminderScheduler`, `BellScheduler`, `WidgetUpdater` |
| `CheckContentUpdateUseCase`, `GetContentInfoUseCase` | 3.7, 10.8 | `GetContentInfoUseCase` trả `Result<ContentInfo>` |

Cài đặt đi qua `XxxSettingsRepository` của domain (đọc bằng `Flow` / `suspend`, ghi bằng hàm `suspend` theo việc), Impl ở `core:data` dùng `DataStoreManager`; presentation đi qua UseCase, không thấy `XxxPrefs` (rule `architecture.md`, ADR-002 ngày 01/12/2026). Đã có: `ReminderSettingsRepository`, `MindfulnessSettingsRepository`, `WidgetSettingsRepository`, `AppShellSettingsRepository`, `MeditationSettingsRepository`.

## 3. Room 3 (`core:database`)

Gói `androidx.room3`, `sqlite-bundled`, KSP, `@ConstructedBy`, export schema, không destructive migration (rule `data.md`). Schema bản 2 (`version = 2`; bản 1 → 2 tự chuyển bằng `AutoMigration`, chỉ thêm bảng `custom_offering`):

| Bảng (`XxxEntity`) | Cột | Chỉ mục |
|---|---|---|
| `deceased` | `id` PK tự tăng, `full_name`, `relation`, `custom_relation`, `death_day`, `death_month`, `death_year`, `death_is_leap`, `photo_path`, `note`, `remind_days_before`, `remind_minute_of_day`, `evening_before_enabled`, `evening_minute_of_day`, `created_at`, `updated_at` | `death_month` |
| `personal_event` | `id`, `title`, `calendar_type`, `day`, `month`, `year`, `is_leap`, `is_yearly`, `remind_days_before`, `remind_minute_of_day`, `created_at` | |
| `offering_check` | `occasion_id`, `instance_date` (ngày dương của lần lễ, `yyyy-MM-dd`), `item_index` (PK ghép), `checked_at` | `occasion_id` chứa `deceased:<id>` với ngày giỗ, `<occasionId>:chay` với mâm chay; `item_index` âm (`-id`) là món tự thêm; xoá dòng có `instance_date` trước hôm nay trừ 1 năm khi mở app (`PurgeOldOfferingChecksUseCase`) |
| `custom_offering` | `id` (PK tự tăng), `occasion_key` (index), `text`, `created_at` | Món sắm lễ tự thêm (bản 2); `occasion_key` cùng dạng `occasion_id` ở trên |
| `reading_state` | `content_type`, `content_id` (PK ghép), `part_index`, `char_offset`, `is_favorite`, `last_opened_at` | `last_opened_at` |
| `practice_session` | `id`, `type`, `started_at`, `duration_seconds`, `count` | `started_at` |
| `content_fts` (FTS5) | `content_type`, `content_id`, `title_folded`, `body_folded` | Dựng lại khi `contentVersion` đổi |

DAO chỉ `suspend` và `Flow`. Số có đơn vị ghi đơn vị trong tên (rule `conventions.md`: `remindMinuteOfDay`); mốc thời gian lưu epoch mili giây (`createdAtMillis`, cột `created_at`). Câu MATCH của FTS5 dựng bằng `ftsMatchQuery` (mỗi từ đã bỏ dấu thành `"từ"*`, tìm theo tiền tố).

## 4. DataStore (`core:datastore`)

Một `DataStoreManager` (một instance), mỗi cụm một key JSON (`JsonPrefs`), `@Serializable XxxPrefs` có mặc định và `DEFAULT`, `StateFlow<XxxPrefs?>` + `updateXxx { it.copy(…) }`, enum lưu id cố định viết thường (rule `data.md`). Cụm theo tech-design mục 8.2, thêm `WidgetPrefs`:

| Prefs | Trường (mặc định) | Màn |
|---|---|---|
| `AppShellPrefs` | `isOnboardingDone = false`, `interest = "both"` (`calendar` / `practice` / `both`), `isAnalyticsEnabled = true`, `lastOpenedVersion`, `reminderCardHiddenUntil: LocalDate? = null`, `lastExportedAt: LocalDate? = null` (10.1, 10.6) | 1.x, 2.8, 10.1 |
| `DisplayPrefs` | `fontLevel = "normal"` (`normal` / `large` / `xlarge` ↔ "Vừa" / "Lớn" / "Rất lớn"; nhân cỡ chữ của máy 1,0 / 1,15 / 1,3 qua `LocalDensity` của `Theme`, shared-designsystem mục 1.2; "Vừa" là theo đúng cỡ chữ của máy), `themeMode = "system"` (`light` / `dark` / `system`), `readerBackground = "light"` (`light` / `ivory` / `dark`), `readerFontStep = 2` (0–4), `readerLineSpacing = "wide"`, `isKeepScreenOnWhileReading = true`, `isHapticEnabled = true` | 1.3, 10.2, 6.2 |
| `NotificationPrefs` | `isMoonDaysEnabled = true`, `moonDayTime = 18:00` (hôm trước), `isMoonDayMorningEnabled = false` (6:00 trong ngày), `isOccasionsEnabled = true`, `occasionEnabled: Map<String, Boolean>` (mặc định theo gói nội dung), `occasionDaysBefore = [7, 1]`, `occasionTime = 09:00`, `isAnniversariesEnabled = true` | 1.5, 10.3, 10.4 |
| `DevoteePrefs` | `fullName = ""`, `address = ""`, `familyMembers: List<String> = []` | 10.5, 5.8, 5.9 |
| `PracticePrefs` | `instrument = "mo"` (`mo` / `bell` / `khanh`), `soundIdByInstrument = {mo: "mo_small", bell: "bell_small", khanh: "khanh"}`, `volume = 0.7`, `isMuted = false`, `isPlayInSilentMode = true` (iOS), `goal = 108`, `autoTempo = 60` (30–180, bước 5), `todayCount = 0`, `todayDate: LocalDate? = null` (khác hôm nay thì `todayCount` về 0), `allTimeCount = 0`; chuỗi hạt: `beadsPerRound = 108`, `isBeadHapticEnabled = true`, `isBeadSoundEnabled = false`, `isRoundBellEnabled = true`, `malaVolume = 0.6`, `isKeepScreenOn = true`, `isAntiMistouchEnabled = true`, `phraseId = "a_di_da"` (`a_di_da` / `quan_the_am` / `thich_ca` / `om_mani` / `custom` / `none`), `customPhrase = ""`, `currentBead = 0`, `currentRound = 1`, `isMalaInProgress = false` | 7.x |
| `MeditationPrefs` | `durationMinutes = 20` (5–120, bước 5), `startBellId = "bell_family"`, `isIntervalBellEnabled = false`, `intervalBellMinutes = 5` (5 / 10 / 15 / 20 / 30), `intervalBellId = "bell_small"`, `endBellId = "khanh"`, `isPrepareEnabled = true`, `activeSession: ActiveMeditation? = null` (`startedAt: Instant`, `plannedSeconds`, `pausedAt: Instant?`, `pausedTotalSeconds`; để mở lại đúng buổi khi app bị tắt); chuông chánh niệm: `isMindfulnessEnabled = false`, `mindfulnessIntervalMinutes = 30` (15 / 30 / 45 / 60), `windowStart = 07:00`, `windowEnd = 21:00`, `days = [1..7]`, `mindfulnessBellId = "bell_small"`, `skipUntil: LocalDate? = null` ("Tắt hôm nay" trên thông báo) | 9.x, 7.1, 11.x |
| `WidgetPrefs` | `styles: Map<String, WidgetStyle>` theo loại widget (`day_small`, `day_wide`, `month`, `countdown`); `WidgetStyle(background = "glass" (`clear` "Trong suốt" / `glass` "Kính mờ" / `solid` "Trắng" / `dark` "Tối"; chỉ Android), opacity = 0.6, textColor = "system" (`light` / `dark` / `system`), textSize = "large" (`normal` / `large` / `xlarge`), isEventLineVisible = true)`; `wideMode = "hours"` (`hours` / `quote`, chỉ ngày ngang); `countdownTarget = "auto"` (`auto` = việc gần nhất, hoặc `deceased:<id>` / `occasion:<id>` / `moon_day`) | 11.1 |

Đọc một lần: `.value ?: XxxPrefs.DEFAULT` hoặc `filterNotNull().first()`.

## 5. Gói nội dung (`core:content`)

JSON có phiên bản trong `core/content/src/commonMain/composeResources/files/content/`, đọc bằng `Res.readBytes`; bản cập nhật tải về (Ktor) ghi vào bộ nhớ app, được ưu tiên nếu hợp lệ và `packVersion` mới hơn; lỗi thì giữ bản đang có, không bao giờ để trống; chữ đã NFC từ lúc dựng gói; DTO (`XxxContentDto`) chỉ ở module này (rule `data.md`). Khuôn từng tệp: DTO ở `core/content/.../dto/`; gói mẫu cho dev, test (chữ thiêng là "Đoạn mẫu N"); sửa tệp nào thì chạy `python tools/content/update_manifest.py` để tính lại SHA-256 trong manifest.

| Tệp | Nội dung chính |
|---|---|
| `manifest.json` | `schemaVersion`, `packVersion` (số nguyên tăng dần, `ContentInfo.packVersion`), `contentVersion` (vd `1.0.3`), `publishedAt`, `minAppVersion`, `files` (`name`, `sha256`) |
| `prayers.json`, `prayer_categories.json` | Văn khấn (≥ 50 bài, PRD 9.1); chỗ điền viết `{{lunar_date}}`, `{{devotee_name}}`, `{{devotee_address}}`, `{{deceased_name}}`, `{{deceased_relation}}`… |
| `sutras.json`, `sutra_categories.json` | Kinh, chú (≈ 15 bài), mỗi phần có `role` |
| `occasions.json` | Dịp lễ (Phụ lục A của PRD): quy tắc ngày, ý nghĩa, sắm lễ, bài khấn, `defaultReminder` |
| `holidays.json` | Ngày nghỉ lễ theo năm, có nguồn văn bản |
| `quotes.json` | 365 câu, có nguồn |
| `almanac.json` | `AlmanacRules` (shared-calendar mục 4) |
| `anniversary_rules.json` | Mục 1.1 |

- Kiểm hợp lệ trước khi dùng bản tải về: đúng `schemaVersion`, SHA-256 khớp, parse được hết, số bài không giảm quá 10% so với bản đang có (chống gói hỏng); không đạt thì bỏ, ghi log.
- Chỉ mục FTS dựng lại khi `contentVersion` đổi (chạy nền, không chặn màn).
- Nơi host gói cập nhật: chờ chốt (tech-design mục 18 việc 8); trước khi chốt, `checkForUpdate` trả "không có bản mới".

## 6. Bộ lập lịch nhắc (`core:domain`, hàm thuần)

Theo tech-design mục 10 và PRD mục 8. `ReminderPlanner.plan(input): List<PlannedNotification>`; `BellPlanner.plan(input): BellPlan`. Manager của nền tảng chỉ đặt danh sách (shared-platform).

- `PlannedNotification(id: String, at: LocalDateTime, kind: NotificationKind, date: LocalDate, lunar: LunarDate, name: String?, daysBefore: Int, target: NotificationTarget, isExact = false)`; `id` ổn định theo (loại, đối tượng, ngày) để đặt lại không tạo trùng. `date`, `lunar` là ngày được nhắc; `name` là tên dịp lễ / người đã khuất / sự kiện. `NotificationTarget` là kiểu của domain (`Prayer(prayerId, date)`, `Festival(occasionId)`, `Memorial(deceasedId)`, `PersonalEvent(eventId)`); `ReminderManager` đổi sang `LaunchTarget`, chọn kênh, nút và ghép chữ (F05). Domain không biết `LaunchTarget`, kênh, chuỗi giao diện (thay bản cũ có `titleArgs`, `bodyArgs`, `launchTarget`).
- Nguồn: mùng 1 / rằm (18:00 hôm trước; thêm 6:00 trong ngày nếu bật); dịp lễ (trước 7 ngày và 1 ngày lúc 9:00, từng dịp bật / tắt); giỗ (trước `daysBefore` ngày lúc `time`, và 18:00 hôm trước nếu bật); sự kiện cá nhân (như giỗ).
- Khung thời gian: Android 60 ngày tới; iOS theo ngân sách.
- **Ngân sách iOS 64** (PRD 8.2): chuông chánh niệm là thông báo lặp hằng ngày theo từng mốc giờ (`UNCalendarNotificationTrigger` với `repeats`), dùng tối đa 32 chỗ; phần còn lại cho nhắc một lần:
  1. giữ trước một chỗ cho lần nhắc gần nhất của mỗi ngày giỗ đang bật (tối đa 16);
  2. lấp các chỗ còn lại theo thời gian tăng dần với mọi nhắc khác; cùng thời điểm thì ưu tiên giỗ → dịp lễ → mùng 1 / rằm;
  3. tổng không vượt 64; chuông dùng ít hơn 32 thì nhường chỗ cho nhắc.
- Lên lịch lại khi: mở app, lưu / xoá ngày giỗ hoặc sự kiện, đổi cài đặt nhắc, khởi động lại máy, đổi giờ / múi giờ (PRD 8.2).
- `BellPlanner`: khoảng cách ≥ 15 phút (Doze, PRD 8.2); mốc chuông trong khung giờ, đúng ngày trong tuần; Android đặt báo thức chính xác cho mốc kế tiếp rồi nối tiếp; iOS tạo các mốc lặp hằng ngày (tối đa 32).

## 7. Kiểm hợp lệ khi lưu

| Dữ liệu | Ràng buộc | Lỗi (chuỗi ở flow-04) |
|---|---|---|
| `Deceased.fullName` | Bắt buộc, cắt khoảng trắng, 1–60 ký tự | "Nhập họ tên" |
| `Deceased.relation` | Bắt buộc (mặc định chưa chọn); `OTHER` thì `customRelation` 1–30 ký tự | "Chọn quan hệ" |
| `Deceased.deathDate` | Bắt buộc; năm âm 1900–năm nay; ngày phải tồn tại (`toSolar != null`) | "Ngày này không có trong năm …" |
| `AnniversaryReminder.daysBefore` | 1–30 | Không lỗi: bánh xe chỉ cho chọn trong khoảng |
| `Deceased.note` | Tối đa 500 ký tự | Đếm ký tự dưới ô khi còn 50 |
| `PersonalEvent.title` | Bắt buộc, 1–60 ký tự | "Nhập tên sự kiện" |
| `DevoteePrefs.fullName`, `address` | Tuỳ chọn, tối đa 80 / 150 ký tự | |

## 8. Sao lưu (`core:data`)

- Tệp `hoadang-YYYYMMDD.zip` gồm `backup.json` (`schemaVersion`, `exportedAt`, `appVersion`, `deceased`, `personalEvents`, `offeringChecks`, `customOfferings` (giữ nguyên `id`; tệp cũ không có thì coi là rỗng), `readingStates`, `practiceSessions`, `prefs` trừ `AppShellPrefs.isOnboardingDone`) và `portraits/<id>.jpg` khi bật "Kèm ảnh" (tech-design mục 13.3).
- Nhập: kiểm `schemaVersion` (cũ hơn thì chuyển đổi, mới hơn bản app thì báo cập nhật app), thay toàn bộ dữ liệu hiện có (quyết định đã chốt số 2 của user-flow), rồi lên lịch nhắc lại và làm mới widget.
- `kotlinx-serialization` chỉ dùng ở phần sao lưu của `core:data` (rule `data.md`).

## 9. Kế hoạch test

| # | Lớp | Khu vực | Ca | Kỳ vọng |
|---|---|---|---|---|
| T1 | `Unit` | `XxxPrefs` | Mặc định; ghi rồi đọc lại; JSON hỏng; thiếu trường mới (bản cũ) | Đúng `DEFAULT`; hai chiều khớp; hỏng thì về `DEFAULT` có log; trường thiếu lấy mặc định |
| T2 | `Unit` | Mapper `toDomain` / `toEntity` | Mọi entity, kể cả trường null, tháng nhuận | Hai chiều khớp |
| T3 | `Máy ảo · class` (`androidDeviceTest` của `core:database`); iOS: `iOS · sim` (`iosTest`) | Room | Mở database phiên bản 1; test migration cho mọi phiên bản sau (rule `testing.md`) | Không mất dữ liệu |
| T4 | `Unit` | `ObserveAnniversariesUseCase` | Hôm nay đúng ngày giỗ; ngày giỗ đã qua trong năm; mất tháng nhuận; mất ngày 30 mà năm nay tháng thiếu; năm thứ 1, 2, 28 | `daysLeft` 0; sang năm sau; theo `leapMonthRule`; ngày 29; `FIRST`, `FINAL`, `REGULAR` năm thứ 28 |
| T5 | `Unit` | `SaveDeceasedUseCase` | Từng dòng bảng mục 7 | Trả lỗi đúng trường, không lưu |
| T6 | `Unit` | `ConvertLunarToSolarUseCase` | 30/12/2026; tháng nhuận không có | `DateNotExisting(29)`; `LeapMonthNotInYear` |
| T7 | `Unit` | `ObserveMonthGridUseCase` | Tháng 12/2026; tháng 8/2026; tháng 2/2027; xoá ngày giỗ Bà nội khi đang theo dõi tháng 12/2026 | 35 ô (5 tuần, từ 30/11/2026), dấu mùng 1 ở 9/12, dấu rằm ở 23/12, giỗ mẫu 16/12, ô 1/1/2027 (ngoài tháng) không dấu nghỉ lễ; 42 ô (6 tuần); 28 ô (4 tuần); phát lại lưới không còn dấu giỗ 16/12 |
| T8 | `Unit` | `ObserveOccasionsUseCase` | Ngày 08/12/2026 | Dịp gần nhất là Mùng 1 tháng 11 (còn 1 ngày); dịp đã qua đánh dấu |
| T9 | `Unit` | `GetPrayerUseCase` | Đủ tín chủ; thiếu tín chủ; có người đã khuất | Điền đủ; trường trống đánh dấu (5.9); điền tên, quan hệ |
| T10 | `Unit` | Tìm kiếm | "chu dai bi", "CHÚ ĐẠI BI", "dai bi", chuỗi rỗng, không có kết quả | Cùng kết quả cho ba cách gõ; rỗng trả danh sách trống; không kết quả trả trống |
| T11 | `Unit` | `ReminderPlanner` | 1 giỗ, 2 dịp, mùng 1 / rằm 6 tháng; ngân sách 64; 20 giỗ; giờ đã qua trong hôm nay; đổi múi giờ | Sắp theo thời gian; ≤ 64; giỗ được giữ chỗ; không đặt mốc đã qua; tính lại theo múi giờ mới |
| T12 | `Unit` | `BellPlanner` | Khoảng 15, 30, 60 phút; khung 7:00–21:00; chỉ thứ Hai–Sáu; khung qua nửa đêm | Đúng mốc; ≥ 15 phút; ≤ 32 mốc lặp trên iOS |
| T13 | `Unit` | Gói nội dung | Bản tải về hỏng SHA; thiếu tệp; số bài giảm 50% | Giữ bản đang có |
| T14 | `Máy ảo · class` (Room thật + tệp ảnh); iOS: `iOS · sim` | Sao lưu | Xuất rồi nhập (có ảnh, không ảnh); `schemaVersion` mới hơn app; tệp không phải sao lưu | Đủ dữ liệu (rule `testing.md`); báo cập nhật app; báo tệp không hợp lệ, không đụng dữ liệu |
| T15 | `Unit` | `CalendarRepositoryImpl` | Gọi cùng tháng hai lần; 30 tháng khác nhau | Lần hai lấy bộ đệm; bộ đệm giữ tối đa 24 tháng |
| T16 | `Unit` | `anniversaryDate` | Mất 8/11 âm 1998, năm âm 2026; mất 30 tháng Chạp, năm âm 2026 (tháng Chạp 29 ngày); mất 15/4 nhuận 2020, năm âm 2026 | 16/12/2026; 29 tháng Chạp = 5/2/2027; 15/4 thường = 31/5/2026 |
| T17 | `Unit` | `ObserveDayItemsUseCase` | 16/12/2026 có giỗ Bà nội và một sự kiện; 9/12/2026 (mùng 1 tháng 11); 6/2/2027 | Giỗ đứng trước sự kiện; rỗng (dịp `LunarMonthly` không tính); dịp Tết Nguyên Đán |
| T18 | `Unit` | `GetHolidaysUseCase` | Hôm nay 08/12/2026, `months = 12`, `holidays.json` mẫu có Tết 2027 nghỉ 5 ngày, chưa có năm 2028 | Dòng chưa qua đầu tiên: Tết ông Công ông Táo 30/1/2027 (23 tháng Chạp), `daysLeft` 53; Tết Nguyên Đán `dayOffCount = 5`; dịp trước 08/12/2026 trong năm 2026 có `isPast`; không có dòng `LunarMonthly` |

## 10. Quyết định

| # | Chỗ chưa phủ | Quyết định | Lý do |
|---|---|---|---|
| 1 | Cài đặt widget | Thêm `WidgetPrefs` | Màn 11.1 cần lưu tuỳ chọn; theo pattern một cụm một key |
| 2 | Đánh dấu sắm lễ lưu ở đâu | Room `offering_check` theo từng lần lễ (`instance_date`) | Dữ liệu người dùng có khoá theo dịp và lần lễ, không phải cài đặt; mùng 1, rằm có 12 lần một năm nên không khoá theo năm âm được |
| 3 | Bật / tắt từng dịp lễ | `NotificationPrefs.occasionEnabled` | Là cài đặt thông báo (PRD 8.2: tắt được từng loại) |
| 4 | Giữ chỗ giỗ trong ngân sách iOS | Giữ một chỗ cho lần gần nhất mỗi giỗ, tối đa 16 | PRD 8.2 "ưu tiên giỗ" mà vẫn không bỏ sót mùng 1 sắp tới |
| 5 | Quy tắc giỗ khi chưa chốt | Đọc từ `anniversary_rules.json` với giá trị đề xuất | Rule `calendar.md`: quy tắc là dữ liệu; đội nội dung chốt rồi đổi tệp, không sửa code |
| 6 | Domain cần cài đặt, cần kích hạ tầng | `XxxSettingsRepository` chỉ đọc; port `ReminderScheduler`, `BellScheduler`, `WidgetUpdater`, `PortraitStorage` do domain khai, Manager cài | Quy tắc phụ thuộc của Clean Architecture (rule `architecture.md`, Khang chốt 28/11/2026) |
| 7 | Đích khi chạm thông báo | `NotificationTarget` của domain; `ReminderManager` đổi sang `LaunchTarget`, chọn kênh, ghép chữ | Domain không biết `core:navigation`, chuỗi giao diện |
| 8 | Lỗi khi lưu | `DeceasedSaveResult` / `PersonalEventSaveResult` (`Saved(id)` / `Invalid(errors)`) | Lỗi kiểm hợp lệ là giá trị, không exception |
| 9 | Thứ tự cùng ngày (Hôm nay, màn ngày) | Giỗ, sự kiện, dịp lễ, mùng 1 / rằm (`UpcomingKind.sameDayOrder`); mùng 1 / rằm trùng ngày dịp lễ thì bỏ khi danh sách có dịp lễ | F01 ưu tiên giỗ; tránh hai dòng cho một ngày |
| 10 | Cửa sổ "sắp tới" | Dịp lễ, mùng 1 / rằm 14 ngày; giỗ, sự kiện 30 ngày | F01-2 |
| 11 | Danh sách ngày lễ (3.7) | Từ 1/1 năm nay tới hết tháng thứ `months`; ngày nghỉ trùng dịp lễ gộp vào dòng dịp lễ; ngày nghỉ ngoài khoảng không hiện | T18; tránh dòng trùng |
| 12 | Sự kiện lặp ngày 29/2, sự kiện đã qua | Năm thường lấy 28/2; sự kiện không lặp đã qua ở cuối, ngày giảm dần | Không mất nhắc; sự kiện gần nhất đã qua lên trước |
| 13 | Planner nhắc | Gộp rằm với dịp lễ theo mọi mục dịp lễ trước bộ lọc giờ; mỗi ngày đặt tối đa 2 mục nhóm mùng 1 / rằm / dịp lễ, dịp lễ trước; iOS giữ chỗ giỗ (quyết định 4) rồi lấp bằng mọi mục còn lại theo giờ | Lập lại lịch giữa ngày không tạo nhắc trùng; giỗ là ưu tiên cao nhất |
| 14 | Chuông iOS | Thưa bớt `k` nhỏ nhất sao cho `ceil(số mốc / k) × số ngày ≤ 32`; mốc sau 0:00 thuộc thứ kế tiếp; `skipUntil` không áp vào `dailyMarks` | Không vượt 32 chỗ lặp; chuông đúng ngày |
| 15 | Văn khấn ở màn đọc | `ReadableContent` của văn khấn không có `parts`, thân lấy qua `GetPrayerUseCase`; dòng ngày âm dạng "mùng 1 tháng 11 năm Bính Ngọ" | Thân có chỗ điền theo tín chủ, người đã khuất (F07, T9) |
| 16 | Đếm ngược widget | `countdownTarget`: `auto`, `moon_day`, `deceased:<id>`, `occasion:<id>`; `auto` lấy mốc gần nhất, cùng ngày thì giỗ trước | Tech-design mục 11 |
| 17 | Phụ thuộc của `core:domain` | `api` cho coroutines, kotlinx-datetime (âm lịch đã là package `calendar` của domain từ 01/12/2026) | Kiểu của chúng nằm trong API công khai của domain |
| 18 | Gói nội dung đóng gói ở đâu | `core:content` giữ JSON trong `composeResources/files/content/`, có plugin Compose + compose compiler + Compose runtime + `components-resources` chỉ để đọc tệp | Khang chốt 29/11/2026; khớp tech-design 8.3; rule `architecture.md` sửa thành "không Compose UI" |
| 19 | SHA-256 của gói tải về | okio `ByteString.sha256()` | Khang chốt 29/11/2026; Kotlin common không có SHA-256; okio đã có trong app qua DataStore |
| 20 | Cột vị trí đọc | `reading_state.char_offset` thay `offset` | OFFSET là từ khoá SQL |
| 21 | `expect object` của Room | `AppDatabaseConstructor` là ngoại lệ duy nhất của luật không dùng `expect` / `actual` class; `check-rules.sh` bỏ qua dòng `: RoomDatabaseConstructor<` | Room 3 bắt `@ConstructedBy` (rule `data.md`) |
| 22 | `@Fts5` | Ghi rõ `contentEntity = Any::class` | Bỏ đi thì KSP của Room cho iOS báo "Cannot find external content entity class" (thử ở máy nhà, Windows); SQL sinh ra giống hệt bản mặc định |
| 23 | Dòng mới của gói nội dung | `.gitattributes`: `*.json` của gói giữ `eol=lf` | SHA-256 trong manifest tính trên byte; Git đổi CRLF trên Windows sẽ làm lệch |
| 24 | Id trong Prefs | Lưu `String` (vd `interest = "both"`), không enum; presentation map sang `XxxValue` | Model cài đặt của domain cũng dùng `String`; giá trị lạ không làm hỏng cả cụm |
| 25 | Gói tải về cũ hơn gói đóng gói | Bỏ, dùng gói đóng gói khi `packVersion` không lớn hơn | Bản app mới có thể mang gói mới hơn gói đã tải |
| 26 | Log ở module dữ liệu | `core:common` để Kermit là `api` | `log(tag)` trả `co.touchlab.kermit.Logger`, nơi gọi phải thấy kiểu này |
| 27 | Schema Room cho test migration | `core:database` bật `androidResources`, thêm `schemas/` vào assets của `androidDeviceTest` qua `androidComponents.onVariants` | Plugin Room không tự thêm khi dùng plugin KMP của AGP; `MigrationTestHelper` đọc schema từ assets |
| 28 | Tệp DataStore hỏng | `ReplaceFileCorruptionHandler { emptyPreferences() }` khi tạo DataStore | Không có thì `data` báo lỗi một lần rồi dừng, StateFlow đứng ở `DEFAULT` dù ghi sau đó vẫn được |
| 29 | Tệp zip của sao lưu | `StoredZip` tự viết ở `core:data`: zip không nén (stored) + CRC-32, tên tệp UTF-8; chỉ đọc zip do app tạo, tệp nén hay hỏng là "không phải sao lưu" | Kotlin chung không có bộ ghi zip (okio chỉ đọc, iOS không có API); ảnh JPEG đã nén sẵn. Khang chốt 30/11/2026 |
| 30 | Chỉ mục FTS đã dựng cho bản nào | Một dòng `content_type = "meta"`, `content_id = contentVersion` trong `content_fts`, ghi cùng giao dịch với chỉ mục (`ContentFtsDao.replaceAll(rows, contentVersion)`); `ContentIndexer` kiểm trước mỗi lần tìm | Luôn khớp chỉ mục, không đổi schema, không đi theo bản sao lưu. Khang chốt 30/11/2026 |
| 31 | `PracticeStats.roundCount` | Tổng hạt `MALA` hôm nay / `PracticePrefs.beadsPerRound` hiện tại | Bảng `practice_session` không có số vòng; không đổi schema. Khang chốt 30/11/2026 |
| 32 | Lỗi ở Repository Impl | Đọc danh sách, nội dung: log + giá trị dự phòng (rỗng, quy tắc đề xuất); đọc một bản ghi và ghi: log rồi ném tiếp để UseCase trả `Result.failure` | Không nuốt lỗi lưu; không trả `null` để báo lỗi |
| 33 | Câu mỗi ngày | `quotes[(ngày trong năm − 1) mod số câu]` | flow-02: "theo ngày trong năm" |
| 34 | Ảnh trong sao lưu | Tên trong zip và đường dẫn sau khi nhập đều là `portraits/<id>.jpg`; nhập xoá ảnh `.jpg` cũ ở `portraits/` (giữ `portraits/tmp/`); Prefs và ảnh ghi sau giao dịch, lỗi chỉ log | Dữ liệu chính đã thay thì vẫn báo thành công để UseCase đặt lại nhắc, chuông, widget |
| 35 | `isOnboardingDone` khi sao lưu | Xuất ghi giá trị mặc định; nhập giữ giá trị của máy | Mục 8: Prefs trừ `isOnboardingDone` |
| 36 | "Đang đọc dở" | `observeLatestOpened` chỉ lấy dòng có `part_index > 0` hoặc `char_offset > 0` | Mục 2: `reading_state` có vị trí |
| 37 | Thư mục tệp của app cho `core:data` | `dataModule` lấy `okio.Path` gắn `filesDirQualifier`, `platformModule` (M5) cấp | Sao lưu đọc, ghi `portraits/`; `core:data` không biết API nền tảng |
