# F04. Nhắc giỗ và sổ tưởng niệm

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F04 (gồm ảnh người đã khuất bổ sung 28/11/2026); NFR-04; mục 9.4 (quy tắc giỗ) |
| Bản | 1 (ảnh P0; đen trắng P1, chụp trong app P2: không làm ở đây) |
| Module | `feature:calendar` (+ UseCase ở `core:domain`, `PortraitManager` ở `core:platform`, `AppMemorialCard` / `AppLunarDateSheet` / `AppReminderSheet` ở `core:designsystem`) |
| Design | [`spec/flow-04-memorials.md`](../spec/flow-04-memorials.md) (màn 4.1–4.12, khung 360dp) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Nhập ngày mất âm lịch một lần, năm nào cũng được nhắc trước; tới ngày có sẵn văn khấn đúng loại giỗ và danh sách sắm lễ; giữ ảnh người đã khuất trên máy (PRD F04).

## User flow

1. Tab Lịch → "Ngày giỗ & sự kiện" → 4.1 (trống: 4.2).
2. "+" → 4.3 → "Ngày giỗ" → 4.4; "Sự kiện" → 4.8. Từ 4.2: "Thêm ngày giỗ" → 4.4, "Thêm sự kiện khác" → 4.8. Từ 3.4 / 3.5: "Tạo ngày giỗ vào ngày này" → 4.4 điền sẵn ngày âm.
3. 4.4: ảnh (tuỳ chọn: bộ chọn ảnh của hệ điều hành → 4.11 → 4.10), tên, quan hệ, ngày mất (4.5; hoặc "Tôi chỉ biết ngày dương" → 4.5 chế độ dương), nhắc (4.6), ghi chú → "Lưu" → 4.7 + toast.
4. 4.7: văn khấn → 5.8; đánh dấu sắm lễ; hàng nhắc → 4.6; sửa → 4.4; xoá → 4.9 → 4.1 + toast "Hoàn tác".
5. 4.1: chạm thẻ giỗ → 4.7; chạm sự kiện → 4.8 (sửa, có xoá).
6. 4.10: chạm ảnh / "Đổi ảnh" → 4.12 → chọn ảnh khác / canh lại khung (4.11) / gỡ ảnh (toast "Hoàn tác").

## Màn hình và trạng thái

### `MemorialsScreen` (4.1, 4.2; sheet 4.3)

`MemorialsScreen(backStack, onSelectTab)`, 10 Intent, 2 cụm: giữ phẳng.

```kotlin
data class MemorialsState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val memorials: List<MemorialCardUiModel> = emptyList(),
    val events: List<EventCardUiModel> = emptyList(),
    val showAddSheet: Boolean = false,
)
```

- `MemorialCardUiModel` (dùng chung với F02): `deceasedId`, `relation`, `customRelation`, `fullName`, `photoPath`, `lunarDayMonth`, `isLeapMonth`, `weekdayName`, `dayMonth`, `daysLeft`, `kind`, `yearNumber`. Tông triện tính ở Content: `daysLeft <= 30` đỏ, còn lại xanh.
- `EventCardUiModel`: `eventId`, `title`, `date` (lần tới), `weekdayName`, `day`, `month`, `isLunar`, `lunarDateText`, `dayMonth`, `daysLeft`, `isPast`.
- 4.2 là `memorials` và `events` cùng rỗng; chỉ `memorials` rỗng thì khối trống + mục sự kiện (flow-04 quyết định 3). 4.3 là `showAddSheet`.
- Bản chụp để Hoàn tác (`DeletedDeceased`, `PersonalEvent` vừa xoá) giữ trong biến riêng của ViewModel, không nằm trong State (không vẽ gì từ nó).

### `DeceasedFormScreen` (4.4, 4.10; sheet 4.5, 4.6, 4.12; xác nhận bỏ thay đổi)

Hơn 15 Intent, 5 cụm (`Field`, `Date`, `Reminder`, `Photo`, `Form`): State chia cụm (rule `presentation-mvi.md`).

```kotlin
data class DeceasedFormState(
    val isLoading: Boolean = false,
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val hasChanges: Boolean = false,
    val showDiscardConfirm: Boolean = false,
    val fields: DeceasedFieldsState = DeceasedFieldsState(),
    val date: DeceasedDateState = DeceasedDateState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(),
    val photo: DeceasedPhotoState = DeceasedPhotoState(),
)

data class DeceasedFieldsState(
    val fullName: String = "",
    val relation: Relation? = null,
    val customRelation: String = "",
    val note: String = "",
    val fullNameError: FieldErrorValue? = null,
    val relationError: FieldErrorValue? = null,
)

data class DeceasedDateState(
    val deathDate: LunarDate? = null,
    val deathSolar: LocalDate? = null,
    val thisYear: AnniversaryPreviewUiModel? = null,
    val dateError: FieldErrorValue? = null,
    val showPicker: Boolean = false,
    val picker: LunarPickerUiModel = LunarPickerUiModel(),
)

data class DeceasedPhotoState(
    val photoPath: String? = null,
    val pendingTmpPath: String? = null,
    val trashPath: String? = null,
    val showPortraitSheet: Boolean = false,
    val isPicking: Boolean = false,
)
```

- `FieldErrorValue`: `REQUIRED`, `TOO_LONG`, `DATE_NOT_EXISTING`; Content đổi thành chuỗi (flow-04 mục 4.4, bảng Form).
- `AnniversaryPreviewUiModel`: `nextDate`, `weekdayName`, `kind`, `yearNumber` ("Giỗ năm nay: Thứ Tư 16/12/2026", "Giỗ thường, năm thứ 28").
- `LunarPickerUiModel` (dùng chung với 4.8): `mode` (`LUNAR` / `SOLAR`), `day`, `month`, `year: Int?` (`null` khi sự kiện lặp), `isLeapMonth`, `yearLeapMonth: Int?`, `result` (ngày lịch kia), `error: LunarConversion?` (`DateNotExisting` / `LeapMonthNotInYear`).
- `ReminderSheetUiModel` (dùng chung 4.4, 4.7, 4.8): `isVisible`, `daysBefore`, `time`, `isTimeWheelOpen`, `isEveningEnabled: Boolean?` (`null` với sự kiện), `nextDate: LocalDate?` (để tính câu tóm tắt). Content ghép câu "Sẽ nhắc lúc …".
- Ảnh hiện tại là `pendingTmpPath ?: photoPath` (trừ khi đã gỡ). 4.10 là có ảnh; 4.12 là `photo.showPortraitSheet`.

### `MemorialScreen` (4.7; sheet 4.6, 4.9)

3 cụm (`Page`, `Reminder`, `Delete`): State chia cụm.

```kotlin
data class MemorialState(
    val isLoading: Boolean = true,
    val page: MemorialPageState = MemorialPageState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(),
    val delete: MemorialDeleteState = MemorialDeleteState(),
)

data class MemorialPageState(
    val header: MemorialHeaderUiModel? = null,
    val prayerId: String? = null,
    val offerings: List<OfferingItemUiModel> = emptyList(),
    val note: String? = null,
)

data class MemorialDeleteState(
    val showDeleteConfirm: Boolean = false,
)
```

- `MemorialHeaderUiModel`: `deceasedId`, `relation`, `customRelation`, `fullName`, `photoPath`, `deathLunarFull` ("8 tháng 11 năm Mậu Dần"), `deathSolarYear`, `kind`, `yearNumber`, `nextLunarText` ("8 tháng 11 âm"), `nextDate`, `weekdayName`, `daysLeft`, `reminderDays`, `reminderTime`, `isEveningEnabled`.
- `OfferingItemUiModel`: `index`, `text`, `isChecked`.

### `EventFormScreen` (4.8; sheet 4.5, 4.6; xác nhận xoá, bỏ thay đổi)

Hơn 15 Intent, 4 cụm (`Field`, `Date`, `Reminder`, `Form`): State chia cụm.

```kotlin
data class EventFormState(
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val hasChanges: Boolean = false,
    val showDiscardConfirm: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val fields: EventFieldsState = EventFieldsState(),
    val date: EventDateState = EventDateState(),
    val reminder: ReminderSheetUiModel = ReminderSheetUiModel(isEveningEnabled = null),
)

data class EventFieldsState(
    val title: String = "",
    val titleError: FieldErrorValue? = null,
    val isYearly: Boolean = true,
)

data class EventDateState(
    val isLunar: Boolean = true,
    val lunarDate: LunarDate? = null,
    val solarDate: LocalDate? = null,
    val nextDate: LocalDate? = null,
    val dateError: FieldErrorValue? = null,
    val showPicker: Boolean = false,
    val picker: LunarPickerUiModel = LunarPickerUiModel(),
)
```

### `PortraitCropScreen` (4.11)

```kotlin
data class PortraitCropState(
    val isLoading: Boolean = true,
    val image: ImageBitmap? = null,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
)
```

- Kéo, chụm, xoay, đặt lại là state giao diện trong Content (`rememberSaveable` cho `scale`, `offset`, `rotationQuarterTurns`); ViewModel chỉ nhận `CropSpec` khi bấm "Xong" / "Dùng ảnh này".
- Hàm thuần `coverCrop(imageSize, frameSize, rotationQuarterTurns, scale, offset): CropSpec` (kẹp để ảnh luôn phủ khung, `scale` 1–4) đặt cạnh Content, có unit test (F04-12).

## Intent và Effect

### `MemorialsIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `ShowAddSheet` / `DismissAddSheet` | | `showAddSheet` |
| `NavigateToDeceasedForm` / `NavigateToEventForm(eventId?)` | Đóng sheet nếu đang mở | Effect cùng tên |
| `NavigateToMemorial(deceasedId)` | | Effect cùng tên |
| `NavigateToCalendar` | | Effect cùng tên → `onSelectTab(CALENDAR)` |
| `DeleteDeceased(deceasedId)` (từ `ResultEffect<DeceasedDeleteRequested>`) | `DeleteDeceasedUseCase`; giữ bản chụp | Effect `ShowMessage(memorial_deleted, args = [quan hệ], action = undo)` |
| `DeleteEvent(eventId)` (từ `ResultEffect<EventDeleteRequested>`) | `DeletePersonalEventUseCase`; giữ sự kiện | Effect `ShowMessage(event_deleted, action = undo)` |
| `UndoToastResult(isUndone)` | `true`: `RestoreDeceasedUseCase` / `RestorePersonalEventUseCase`; `false`: `PortraitManager.delete(trashPhotoPath)` rồi bỏ bản chụp | Danh sách tự cập nhật (Flow) |
| `Retry` | Theo dõi lại | `isLoading`, `hasError` |

- Screen hiện toast bằng `SnackbarHostState` của mình (như Aodamn), chờ kết quả `showSnackbar` rồi gửi `UndoToastResult`.
- Có toast Hoàn tác mới trong khi toast cũ còn: toast cũ coi như hết hạn (`UndoToastResult(false)` cho bản chụp cũ), toast mới thay (README "Hành vi chung").

### `DeceasedFormIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Field.ChangeFullName(text)`, `Field.SelectRelation(relation)`, `Field.ChangeCustomRelation(text)`, `Field.ChangeNote(text)` | Cắt ở độ dài tối đa (60, 30, 500); xoá lỗi của ô | `fields.*`, `hasChanges` |
| `Date.ShowLunarDatePicker` / `Date.ShowSolarDatePicker` / `Date.DismissDatePicker` | Mở với ngày đang có (hoặc 1 tháng Giêng năm nay) | `date.showPicker`, `date.picker` |
| `Date.ChangePickerDate(day, month, year)` | Gửi khi bánh xe dừng 120 ms; tính lịch kia; tắt nhuận nếu mất điều kiện | `date.picker` |
| `Date.ToggleLeapMonth(isEnabled)` | Chỉ nhận khi `yearLeapMonth == month` | `date.picker` |
| `Date.ConfirmDate` | Chỉ khi `picker.error == null`; ghi `deathDate`, `deathSolar`, tính `thisYear` | `date.*`, `hasChanges` |
| `Reminder.ShowReminderSheet` / `DismissReminderSheet` | | `reminder.isVisible` |
| `Reminder.ChangeReminderDays(days)` | Kẹp 1–30 | `reminder.daysBefore` |
| `Reminder.ToggleReminderTimeWheel` / `Reminder.ChangeReminderTime(time)` | | `reminder.isTimeWheelOpen`, `reminder.time` |
| `Reminder.ToggleEveningReminder(isEnabled)` | | `reminder.isEveningEnabled` |
| `Reminder.ConfirmReminder` | Giữ trong form (lưu cùng form) | `reminder.isVisible = false`, `hasChanges` |
| `Photo.PickPhoto` | | Effect `Photo.RequestPhotoPicker`; `photo.isPicking` |
| `Photo.PhotoPickerResult(sourcePath?)` | `null`: không đổi; có: | Effect `Photo.NavigateToPortraitCrop(sourcePath)` |
| `Photo.PortraitCropResult(tmpPath)` (từ `ResultEffect<PortraitCropped>`) | Bỏ `pendingTmpPath` cũ (xoá tệp) | `photo.pendingTmpPath`, `hasChanges` |
| `Photo.ShowPortraitSheet` / `DismissPortraitSheet` | | `photo.showPortraitSheet` |
| `Photo.NavigateToPortraitCrop` ("Canh khung", "Canh lại khung") | Ảnh đang có làm nguồn | Effect `Photo.NavigateToPortraitCrop(path)` |
| `Photo.RemovePhoto` | Có `pendingTmpPath`: giữ lại để Hoàn tác; có `photoPath` đã lưu: `PortraitManager.moveToTrash` (flow-04 quyết định 14) | `photo.*`; Effect `ShowMessage(photo_removed, action = undo)` |
| `Photo.UndoRemovePhotoResult(isUndone)` | `true`: trả ảnh (`restoreFromTrash` nếu đã chuyển) | `photo.*` |
| `Form.ConfirmSave` | Kiểm hợp lệ (shared-data mục 7); lỗi: đặt lỗi, Effect `Form.ScrollToFirstError`; hợp lệ: `isSaving`, `SaveDeceasedUseCase` (ghi, `commit` ảnh, xoá ảnh cũ / ảnh trong thùng, lên lịch nhắc) | Thành công: Effect `Form.NavigateToMemorial(id, replace = !isEditing)` hoặc `Form.NavigateBack` + `ShowMessage`; gửi `deceased_added` khi thêm mới |
| `Form.NavigateBack` | `hasChanges`: mở xác nhận; không: | `showDiscardConfirm` / Effect `Form.NavigateBack` |
| `Form.ConfirmDiscard` / `Form.DismissDiscard` | Bỏ: xoá `pendingTmpPath`, `restoreFromTrash` nếu đã gỡ ảnh đã lưu | Effect `Form.NavigateBack` / đóng xác nhận |

- Screen: `Photo.RequestPhotoPicker` → `PortraitManager.pickImage()` (`koinInject`, việc một lần theo rule MVI) → gửi `PhotoPickerResult`. `NavigateToPortraitCrop` → `backStack.add(PortraitCropDestination(path, deceasedId))`. `ResultEffect<PortraitCropped>` → `PortraitCropResult`.
- Thêm mới lưu xong: `backStack.removeLast(); backStack.add(MemorialDestination(id))` (bỏ form khỏi back stack). Sửa lưu xong: `navigateBack`.

### `MemorialIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Page.NavigateToPrayer` | | Effect `NavigateToPrayer(prayerId, dateIso = nextDate, deceasedId, source = "memorial")` |
| `Page.ToggleOffering(index)` | `ToggleOfferingItemUseCase("deceased:<id>", nextDate, index)` | `page.offerings` (Flow) |
| `Page.NavigateToEdit` / `Page.NavigateBack` | | Effect cùng tên |
| `Reminder.*` | Như form; `Reminder.ConfirmReminder` lưu ngay (`SaveDeceasedUseCase` chỉ đổi nhắc), lên lịch lại | Effect `ShowMessage(reminder_changed)` |
| `Delete.ShowDeleteConfirm` / `Delete.DismissDeleteConfirm` | | `delete.showDeleteConfirm` |
| `Delete.ConfirmDelete` | Không xoá ở đây (flow-04 quyết định 16) | Effect `Delete.RequestDelete(deceasedId)` → Screen gửi `DeceasedDeleteRequested` rồi `onSelectTab(MEMORIALS)` sau khi đưa back stack gốc về `[Main]` |
| (Flow trả `null`) | Người đã bị xoá ở nơi khác | Effect `NavigateBack` + `ShowMessage(item_missing)` |

### `EventFormIntent`

Như `DeceasedFormIntent` với các cụm `Field` (`ChangeTitle`, `ToggleYearly`), `Date` (`SelectCalendarType(isLunar)`: đổi ngày đang có sang lịch kia; `ShowDatePicker`, `ChangePickerDate`, `ToggleLeapMonth`, `ConfirmDate`, `DismissDatePicker`), `Reminder` (không có `ToggleEveningReminder`), `Form` (`ConfirmSave`, `NavigateBack`, `ConfirmDiscard`, `DismissDiscard`, `ShowDeleteConfirm`, `DismissDeleteConfirm`, `ConfirmDelete` → Effect `RequestDelete(eventId)` → Screen gửi `EventDeleteRequested` rồi về 4.1).

### `PortraitCropIntent`

`ConfirmCrop(crop: CropSpec)` → `isSaving`, `PortraitManager.saveCropped` → Effect `CropSaved(tmpPath)` (Screen gửi `PortraitCropped(tmpPath)` rồi `navigateBack`) hoặc `ShowMessage(photo_open_failed)` + `NavigateBack`; `NavigateBack`; nạp ảnh khi vào màn (`loadForCrop`), lỗi thì `hasError` → Effect `ShowMessage(photo_open_failed)` + `NavigateBack`.

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md) mục 1, 2): `ObserveAnniversariesUseCase(today)`, `ObservePersonalEventsUseCase(today)`, `ObserveMemorialUseCase(deceasedId, today)`, `GetDeceasedUseCase(id)`, `SaveDeceasedUseCase(input)`, `DeleteDeceasedUseCase(id)`, `RestoreDeceasedUseCase(deleted)`, `GetPersonalEventUseCase(id)`, `SavePersonalEventUseCase`, `DeletePersonalEventUseCase(id)`, `RestorePersonalEventUseCase(event)`, `ConvertLunarToSolarUseCase`, `ConvertSolarToLunarUseCase`, `ObserveOfferingChecklistUseCase`, `ToggleOfferingItemUseCase`, `PlanRemindersUseCase` (gọi trong Save / Delete / Restore).
- Hàm thuần: `anniversaryDate` (shared-data mục 1.1), `LunarCalendar.lunarYearMonths` (tháng nhuận, số ngày của tháng), `VnFormat` (`lunarDayMonth`, `lunarDateText`, `lunarFull`, `weekdayName`, `dayMonth`, `daysLeft`).
- Manager: `PortraitManager` (shared-platform), `PermissionManager` (chỉ đọc quyền thông báo để chọn chữ toast), `DataStoreManager` không dùng.
- Nội dung: `anniversary_rules.json` (`firstYear`, `finalYear`, `leapMonthRule`, `missingDay30Rule`, `prayerIds`), bài văn khấn giỗ (`prayers.json`, `offerings`).
- Room: `deceased`, `personal_event`, `offering_check` (khoá `deceased:<id>` + ngày của lần giỗ). Tệp: `portraits/<id>.jpg`, `portraits/tmp/`.
- Entity / Prefs mới so với shared-data: không (đã thêm `EventReminder`, `PersonalEventInstance`, `DeletedDeceased` vào shared-data).

## Điều hướng

- Destination: `MemorialsDestination` (tab), `DeceasedFormDestination(deceasedId?, lunarDay?, lunarMonth?, lunarYear?, isLeapMonth)`, `MemorialDestination(deceasedId)`, `EventFormDestination(eventId?, dateIso?)`, `PortraitCropDestination(sourcePath, deceasedId?)`.
- Mở tới: `PrayerDestination(prayerId, dateIso, deceasedId, source = "memorial")` (5.8).
- Kết quả giữa màn qua `ResultEventBus` (shared-architecture mục 2.4): `PortraitCropped`, `DeceasedDeleteRequested`, `EventDeleteRequested`.
- `LaunchTarget.Memorial(deceasedId)` từ thông báo giỗ → `[Main(MEMORIALS), Memorial]` (shared-architecture mục 2.3, luồng 11).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Chọn ảnh | Photo Picker `PickVisualMedia(ImageOnly)`, không quyền; máy thiếu Photo Picker thì thư viện tự dùng `ACTION_OPEN_DOCUMENT` (tech-design 13.3) | `PHPickerViewController`, không quyền, không khai `NSPhotoLibraryUsageDescription` |
| Ảnh HEIC | Giải mã bằng API của máy (Android 9+ có HEIF) | Giải mã sẵn |
| Lịch nhắc | Báo thức không chính xác (`setAndAllowWhileIdle`, shared-platform mục 2; tech-design mục 10): chỉ chuông mới dùng báo thức chính xác | Ngân sách 64 thông báo, giữ chỗ giỗ (shared-data T11) |
| Rung | `haptic.toggle` ở chip, sắm lễ, công tắc; `haptic.reject` khi lỗi; `haptic.confirm` khi lưu xong | Như Android |
| Back khi form có thay đổi | Back / cử chỉ back mở "Bỏ thay đổi?" (`BackHandler` của Compose Multiplatform, bật khi `hasChanges`; tech-design mục 13.2, dòng "Quay lại") | Vuốt mép trái cũng mở xác nhận (cách nối cử chỉ iOS làm thử ở bước dựng `AppNavDisplay`, tech-design mục 17) |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `deceased_added` | Lưu thành công một người mới (không gửi khi sửa) | `has_photo` (`true` / `false`), `reminder_days` (1–30) |

Không gửi tên, quan hệ, ghi chú (PRD mục 13).

## Tiêu chí chấp nhận

1. Ngày giỗ dương lịch của 10 năm tới khớp bảng tham chiếu, kể cả người mất vào tháng nhuận hoặc ngày 30 (theo quy tắc đang dùng; PRD F04).
2. Lời nhắc tới đúng ngày ≥ 99% trong thử nghiệm 7 ngày (PRD mục 15). Tắt quyền thông báo thì Hôm nay vẫn hiện thẻ ngày giỗ sắp tới (PRD F04).
3. Chọn, canh, đổi, gỡ ảnh chạy trên Android 11+ và iOS 17+ mà app không xin quyền ảnh hay camera; ảnh còn nguyên sau sao lưu rồi khôi phục (PRD F04).
4. Ảnh lưu 960 × 1 200, JPEG, không còn EXIF vị trí (tech-design 13.3).
5. Xoá ngày giỗ rồi "Hoàn tác" trong 4 giây: người, ảnh, đánh dấu sắm lễ, lịch nhắc như cũ.
6. Rời form có thay đổi chưa lưu luôn hỏi trước; huỷ thì ảnh cũ còn nguyên.
7. Cỡ chữ 200%: thẻ giỗ, form, trang ngày giỗ không cắt chữ; nút Lưu luôn bấm được.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `anniversaryDate`, quy tắc loại giỗ, `ObserveAnniversariesUseCase`, `ObserveMemorialUseCase`, `ObservePersonalEventsUseCase` | `core:domain` (package `calendar`), `anniversary_rules.json` | F04-1, F04-2, T4, T16 | `/code-review`, `/simplify` |
| 2 | Room `deceased`, `personal_event`, `offering_check`; Save / Delete / Restore; kiểm hợp lệ; gọi `PlanRemindersUseCase` | 1, `core:database` | F04-3, F04-8, T3, T5 | `/code-review`, `/simplify`; tuỳ chọn: ANR (Room, đặt báo thức) |
| 3 | `PortraitManager` Android / iOS: chọn, nạp thu nhỏ, cắt, ghi, `commit`, thùng tạm, `cleanTemp` | `core:platform` | F04-12, F04-18, P10 | `/code-review`, `/simplify`; tuỳ chọn: ANR (giải mã, mã hoá ảnh, ghi tệp ngoài luồng chính) |
| 4 | Component: `AppMemorialCard`, `AppLunarDateSheet`, `AppReminderSheet` + preview | `core:designsystem` (`AppPortraitFrame`, `AppSeal`, `AppDateWheel`, `AppTimeWheel`, `AppStepper`) | F04-13, F04-14 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 5 | `MemorialsViewModel` + màn (4.1–4.3), Hoàn tác qua `ResultEffect` | 1, 2, 4 | F04-9, F04-16 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 6 | `DeceasedFormViewModel` + màn (4.4, 4.5, 4.6, 4.10, 4.12) | 2, 3, 4 | F04-4 … F04-6, F04-15, F04-17, F04-20 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (ảnh, lưu) |
| 7 | `PortraitCropScreen` (4.11): cử chỉ, xoay, kẹp phủ khung | 3 | F04-12, F04-18 | `/code-review`, `/simplify`; tuỳ chọn: perf (ảnh lớn khi kéo, chụm) |
| 8 | `MemorialViewModel` + màn (4.7, 4.9) | 1, 2, 4 | F04-10, F04-16 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 9 | `EventFormViewModel` + màn (4.8) | 2, 4 | F04-11 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

Rủi ro: giải mã ảnh rất lớn trên máy yếu (nạp thu nhỏ 1 600 px trước khi vào 4.11, không giữ ảnh gốc trong bộ nhớ); HEIC trên Android cũ; xoay 90° với ảnh có EXIF orientation (đọc hướng khi nạp, rồi bỏ EXIF khi ghi); `ResultEventBus` không sống qua process death (ảnh vừa cắt mất thì người dùng chọn lại; tệp tạm dọn khi mở app).

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F04-1 | `Unit` | `anniversaryDate` của người mất 8/11 âm 1998, các năm âm 2026–2035 | Khớp fixture sinh từ bản tham chiếu; mốc: 16/12/2026, 5/12/2027, 23/12/2028; 2033 có tháng 11 nhuận nên lấy tháng 11 thường: 29/11/2033 |
| F04-2 | `Unit` | Loại giỗ: mất năm âm 2025, xem 2026, 2027, 2028; mất 1998, xem 2026 | `FIRST`; `FINAL`; `REGULAR` năm thứ 3; `REGULAR` năm thứ 28 |
| F04-3 | `Unit` | `SaveDeceasedUseCase` từng dòng bảng kiểm hợp lệ (shared-data mục 7): tên rỗng, 61 ký tự; chưa chọn quan hệ; "Khác" không gọi là; 30/11/1998; năm âm sau năm nay | Trả lỗi đúng ô, không ghi |
| F04-4 | `Unit` (ViewModel form) | Mở với `lunarDay = 8, lunarMonth = 11, lunarYear = 1998`; `ConfirmSave` hai lần liên tiếp; lưu thêm mới thành công; sửa thành công; lưu khi thiếu tên và ngày | Ngày điền sẵn, có "Giỗ năm nay"; chỉ ghi một lần; Effect thay form bằng 4.7 + toast; Effect về 4.7; lỗi ở hai ô, Effect cuộn tới ô tên |
| F04-5 | `Unit` (bộ chọn ngày) | Năm Mậu Dần 1998: tháng 5 bật nhuận được, tháng 11 không; 30/11/1998; chế độ dương 26/12/1998 | Bật được / không; `DateNotExisting(29)`, "Xong" tắt; kết quả "8 tháng 11 năm Mậu Dần" |
| F04-6 | `Unit` (sheet nhắc) | Giỗ 16/12/2026: mặc định; tắt chiều hôm trước; `ChangeReminderDays(0)` và `(31)`; sự kiện | Tóm tắt 9:00 Thứ Tư 9/12 và 18:00 Thứ Ba 15/12; chỉ còn 9:00 9/12; kẹp 1 và 30; không có hàng chiều hôm trước |
| F04-7 | `Unit` | Lưu người mới khi có quyền thông báo / không có quyền | Lịch nhắc có 2 mốc của lần giỗ tới; toast "Đã lưu, sẽ nhắc trước 7 ngày" / "Đã lưu" |
| F04-8 | `Unit` | Xoá người có ảnh và 2 món sắm lễ đã đánh; Hoàn tác; hết hạn | Bản chụp đủ; Hoàn tác: cùng id, ảnh, 2 món, lịch nhắc; hết hạn: tệp trong thùng bị xoá |
| F04-9 | `Unit` (ViewModel danh sách) | Dữ liệu mẫu; 0 người + 2 sự kiện; 0 người + 0 sự kiện; sự kiện không lặp đã qua | Thứ tự Bà nội (8), Ông nội (71), Ông ngoại (144), triện đỏ / xanh / xanh; khối trống + sự kiện; 4.2; sự kiện đã qua ở cuối |
| F04-10 | `Unit` (ViewModel trang giỗ) | `FIRST`, `FINAL`, `REGULAR`; đánh món 1 ở lần giỗ 16/12/2026 rồi đồng hồ sang 17/12/2026; hôm nay là ngày giỗ; Flow trả `null` | `prayerId` đúng loại; năm sau chưa đánh món nào; triện "Hôm nay"; Effect về + toast "Mục này không còn" |
| F04-11 | `Unit` (ViewModel sự kiện) | Lặp, âm lịch 20 tháng Chạp; tắt lặp; đổi sang dương lịch khi đã có ngày; tên rỗng | Không cần năm, lần tới 27/1/2027; bắt chọn năm; ngày đổi sang 27/1; lỗi "Nhập tên sự kiện" |
| F04-12 | `Unit` | `coverCrop`: ảnh dọc 3000 × 4000 và ảnh ngang 4000 × 3000, xoay 0 / 1 / 2 / 3 lần, `scale` 0,5 / 1 / 5, kéo lệch hẳn ra ngoài | Ảnh luôn phủ khung 4:5; `scale` kẹp 1–4; vùng cắt nằm trong ảnh |
| F04-13 | `Preview` | Mọi trạng thái 4.1–4.12 (sáng, 360 × khung); 4.1 tối; 4.4, 4.7 ở `fontScale = 2f`; 4.1 tên 40 ký tự ở `widthDp = 320`; 4.9 sau khi vẽ lại thành sheet | Khớp ảnh `04.xx_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F04-14 | `Preview` (`--component-tree`) | Chip quan hệ, nút stepper, nút "Xoay" / "Đặt lại", hàng sắm lễ | Vùng chạm ≥ 48 dp |
| F04-15 | `UI JVM` (module `shared`); iOS: `iOS · sim` | 4.2 → "Thêm ngày giỗ" → nhập tên, chọn "Bà nội", chọn 8/11/1998 ở 4.5, giữ nhắc mặc định → "Lưu" | Ở 4.7 đúng dữ liệu; back về 4.1 có thẻ, không còn form trong back stack |
| F04-16 | `UI JVM` (module `shared`, `ResultEventBus` thật); iOS: `iOS · sim` | Ở 4.7 xoá → 4.1 có toast → "Hoàn tác" | Thẻ hiện lại; mở lại 4.7 thấy món sắm lễ đã đánh |
| F04-17 | `UI JVM`; iOS: `iOS · sim`; vuốt mép trái: `Máy thật` | Sửa tên ở 4.4 rồi back; chọn "Ở lại"; back lại chọn "Bỏ" | Hỏi; ở lại form; về màn trước, dữ liệu cũ |
| F04-18 | `Máy ảo · drive`; iOS: `iOS · XCUITest`; HEIC, ảnh lớn: `Máy thật` | `drive.py push` một JPEG 4000 × 3000 có GPS và một ảnh HEIC; chọn qua Photo Picker → canh → "Dùng ảnh này" → lưu; mở lại bộ chọn rồi huỷ | Tệp `portraits/<id>.jpg` 960 × 1 200, không còn EXIF (đọc bằng `run-as`); huỷ thì ảnh giữ nguyên; không có hộp hỏi quyền. iOS: `Máy thật` |
| F04-19 | `Máy ảo · drive` (SAF); iOS: `iOS · XCUITest` | Sao lưu có ảnh → xoá dữ liệu app → khôi phục | Người và ảnh còn nguyên (PRD F04, tiêu chí 3; F12) |
| F04-20 | `UI JVM` (`FakeAnalytics`) | Lưu người mới có ảnh, nhắc 7 ngày; sửa người đó | Đúng một event `deceased_added` (`has_photo = true`, `reminder_days = 7`); sửa không gửi event |
| F04-21 | `UI JVM` (module `shared`, `PermissionManager` giả trả từ chối); iOS: `iOS · sim` | Từ chối quyền thông báo rồi thêm ngày giỗ trong 30 ngày tới | Hôm nay (2.1) hiện thẻ ngày giỗ (PRD F04, tiêu chí 2) |
| F04-22 | `Máy thật` (Android, iPhone) | Nhắc giỗ thật trong 7 ngày trên Android (HyperOS, ColorOS, One UI) và iPhone | ≥ 99% tới đúng ngày (shared-platform P2) |

## Câu hỏi mở

- Quy tắc giỗ đầu / giỗ hết, tháng nhuận, ngày 30 đang theo đề xuất ở shared-data mục 1.1, chờ đội nội dung chốt (PRD 9.4).
- Bài văn khấn cho từng loại giỗ và danh sách sắm lễ của chúng lấy từ gói nội dung đã duyệt (`CLAUDE.md`: nội dung thiêng chỉ lấy từ gói đã duyệt); chưa có gói thì khối "Sắm lễ" ẩn, nút văn khấn mở bài chung.
- Vẽ lại 4.9 thành `AppConfirmSheet` (README quyết định 1).
- Báo thức chính xác trên Android (tech-design mục 18 việc 6) chưa chốt; ảnh hưởng độ đúng giờ của nhắc.
