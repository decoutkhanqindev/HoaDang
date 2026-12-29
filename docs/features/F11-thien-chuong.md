# F11. Hẹn giờ thiền và chuông chánh niệm

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F11; mục 11.4, 11.6 (chuông khi tắt màn hình) |
| Bản | 1 (âm nền khi thiền là bản 2, cùng F14) |
| Module | `feature:meditation` (+ `PlanBellsUseCase` / `BellPlanner` ở `core:domain`, `BellManager` ở `core:platform`, receiver ở `androidApp`) |
| Design | [`spec/flow-09-meditation.md`](../spec/flow-09-meditation.md) (9.1–9.11); tech-design mục 10 |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Hẹn giờ thiền 5–120 phút có chuông bắt đầu, giữa buổi, kết thúc; chuông chánh niệm theo khoảng, khung giờ, ngày; mọi chuông kêu đúng giờ cả khi khoá máy (PRD F11).

## User flow

1. 7.1 "Thiền" → 9.1 → chỉnh thời lượng (9.2), tiếng chuông (9.3), chuông giữa buổi, chuẩn bị → "Bắt đầu" → 9.4 (10 giây) → 9.5.
2. 9.5: "Tạm dừng" → 9.6 → "Tiếp tục"; X / "Kết thúc" / back → 9.7 → "Kết thúc" → 9.8 → "Xong" → 7.1. Hết giờ → 9.8.
3. 7.1 "Chuông chánh niệm" → 9.9 → bật, chỉnh khoảng, khung giờ, ngày, tiếng; Android thiếu quyền báo thức chính xác → thẻ cảnh báo → 9.10.
4. Thông báo chuông (9.11): chạm → 9.9; "Tắt hôm nay" → tắt tới hết ngày.

## Màn hình và trạng thái

### `MeditationSetupScreen` (9.1; sheet 9.2, 9.3, sheet chuông giữa buổi)

```kotlin
data class MeditationSetupState(
    val durationMinutes: Int = 20,
    val startBell: BellSoundUiModel = BellSoundUiModel(),
    val isIntervalEnabled: Boolean = false,
    val intervalMinutes: Int = 5,
    val intervalBell: BellSoundUiModel = BellSoundUiModel(),
    val endBell: BellSoundUiModel = BellSoundUiModel(),
    val isPrepareEnabled: Boolean = true,
    val sheet: SetupSheetValue? = null,
)
```

- `SetupSheetValue`: `DURATION`, `START_BELL`, `INTERVAL`, `INTERVAL_BELL`, `END_BELL`. `BellSoundUiModel`: `soundId`, `name`, `description`.
- "Buổi ngắn hơn khoảng cách chuông" tính ở Content: `isIntervalEnabled && intervalMinutes >= durationMinutes`.

### `MeditationPrepareScreen` (9.4)

`MeditationPrepareState(secondsLeft: Int = 10)`. Intent: `SkipPrepare`, `CancelPrepare`; Effect `NavigateToMeditation` (thay màn), `NavigateBack`.

### `MeditationScreen` (9.5, 9.6; sheet 9.7)

```kotlin
data class MeditationState(
    val plannedMinutes: Int = 20,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val isPaused: Boolean = false,
    val intervalMinutes: Int? = null,
    val showEndConfirm: Boolean = false,
)
```

- `remainingSeconds`, `elapsedSeconds` tính từ `MeditationPrefs.activeSession` và đồng hồ (giờ thật, trừ thời gian tạm dừng), cập nhật mỗi giây khi màn đang hiện.
- Phần nhang đã cháy = `elapsedSeconds / (plannedMinutes × 60)`.

### `MeditationDoneScreen` (9.8)

`MeditationDoneState(actualMinutes: Int, todayMinutes: Int)` (`actualMinutes` từ tham số destination; `todayMinutes` từ `ObserveTodayPracticeUseCase`). Intent `Finish` → Effect `NavigateToPractice` (bỏ màn thiền khỏi back stack).

### `MindfulnessBellScreen` (9.9; sheet 9.3, sheet giờ) và `ExactAlarmScreen` (9.10)

```kotlin
data class MindfulnessBellState(
    val isEnabled: Boolean = false,
    val nextBellAt: LocalDateTime? = null,
    val intervalMinutes: Int = 30,
    val windowStart: LocalTime = LocalTime(7, 0),
    val windowEnd: LocalTime = LocalTime(21, 0),
    val days: Set<DayOfWeek> = emptySet(),
    val bell: BellSoundUiModel = BellSoundUiModel(),
    val canScheduleExact: Boolean = true,
    val sheet: MindfulnessSheetValue? = null,
)
```

- `MindfulnessSheetValue`: `BELL`, `WINDOW_START`, `WINDOW_END`. Thẻ cảnh báo hiện khi `isEnabled && !canScheduleExact` (chỉ Android trả `false`).
- `ExactAlarmState(nextBellAt: LocalDateTime?)`; Intent `OpenExactAlarmSettings`, `NavigateBack`, `PermissionRechecked(canScheduleExact)`.

## Intent và Effect

### `MeditationSetupIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `SelectDuration(minutes)` / `ShowSheet(value)` / `DismissSheet` | Kẹp 5–120 bước 5; ghi `MeditationPrefs` | `durationMinutes`, `sheet` |
| `SelectBell(slot, soundId)` | Ghi tiếng; phát thử | `startBell` / `intervalBell` / `endBell`; Effect `PreviewSound(soundId)` |
| `PreviewBell(soundId)` | | Effect `PreviewSound(soundId)` |
| `ToggleInterval(isEnabled)` / `SelectInterval(minutes)` / `TogglePrepare(isEnabled)` | Ghi `MeditationPrefs` | Trường tương ứng |
| `StartMeditation` | Chuẩn bị bật: đi 9.4. Tắt: tạo `activeSession` (`startedAt = now`), `BellManager.scheduleSessionBells`, phát chuông bắt đầu | Effect `NavigateToPrepare` / `NavigateToMeditation` + `PlayBell(startBell)` |

### `MeditationIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| (vào màn) | Có `activeSession`: tính lại; chưa có (từ 9.4): tạo, đặt chuông, phát chuông bắt đầu | State; Effect `PlayBell` |
| `Tick` (mỗi giây khi màn hiện) | Tính lại; tới mốc giữa buổi thì Effect phát chuông; tới `endAt` thì kết thúc | State; Effect `PlayBell(intervalBell)` / `Finish` |
| `PauseMeditation` | `pausedAt = now`; `cancelSessionBells` | `isPaused = true` |
| `ResumeMeditation` | Cộng thời gian dừng; `endAt` mới; đặt lại chuông | `isPaused = false` |
| `ShowEndConfirm` / `DismissEndConfirm` | Back của hệ thống cũng gửi `ShowEndConfirm` | `showEndConfirm` |
| `ConfirmEnd` | Huỷ chuông, ghi buổi (`RecordPracticeSessionUseCase(MEDITATION, elapsed)`), xoá `activeSession` | Effect `NavigateToDone(actualMinutes)` (thay màn) |
| `ScreenVisibilityChanged(isVisible)` | Báo `BellManager` màn thiền đang hiện hay không (để thông báo của mốc không kêu trùng) | |
| (hết giờ) | Phát chuông kết thúc (màn đang hiện), ghi buổi đủ thời lượng, xoá `activeSession` | Effect `NavigateToDone(plannedMinutes)` |

### `MindfulnessBellIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `ToggleEnabled(isEnabled)` | Bật mà chưa có quyền thông báo: Effect xin quyền; có quyền: ghi, `PlanBellsUseCase` → `BellManager.apply` | `isEnabled`, `nextBellAt`; Effect `RequestNotificationPermission` / `OpenNotificationSettings` |
| `NotificationPermissionResult(isGranted)` | Từ chối: giữ tắt | `isEnabled`; Effect `ShowMessage(bell_needs_permission, action = open_settings)` |
| `SelectInterval(minutes)` / `ShowSheet(value)` / `DismissSheet` / `ChangeWindowStart(time)` / `ChangeWindowEnd(time)` / `ToggleDay(day)` / `SelectBell(soundId)` | Ghi, đặt lại lịch; bỏ ngày cuối cùng thì không cho | Trường tương ứng, `nextBellAt`; Effect `ShowMessage(choose_one_day)` |
| `NavigateToExactAlarm` | | Effect cùng tên |
| (`LifecycleResumeEffect`) | Đọc lại `canScheduleExact`, quyền thông báo | `canScheduleExact` |

- "Tắt hôm nay" trên thông báo chạy ở `androidApp` (receiver) / `iosApp` (action của thông báo) qua `KoinComponent`: ghi `MeditationPrefs.skipUntil = hôm nay`, gọi `PlanBellsUseCase` → `BellManager.apply`; không mở app.

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md)): `PlanBellsUseCase(now)` (`BellPlanner`: khoảng, khung giờ, ngày, qua nửa đêm, ≤ 32 mốc lặp trên iOS, bỏ hôm nay khi `skipUntil`), `RecordPracticeSessionUseCase`, `ObserveTodayPracticeUseCase`.
- Hàm thuần đặt cạnh ViewModel (có unit test): `sessionTimes(startedAt, plannedSeconds, pausedTotalSeconds, pausedAt, now)` → còn lại, đã qua; `intervalMarks(plannedMinutes, intervalMinutes)` → các mốc giữa buổi (bỏ mốc trùng giờ kết thúc).
- Prefs: `MeditationPrefs` (gồm `activeSession`, `skipUntil`).
- Manager: `BellManager` (`apply`, `scheduleSessionBells`, `cancelSessionBells`, `canScheduleExact`, thêm `setSessionScreenVisible(isVisible)`), `SoundManager`, `PermissionManager`, `SystemSettingsManager` (`openExactAlarmSettings`).
- Âm thanh: 5 tiếng chuông (gia đình, chùa, nhỏ, khánh, mõ gỗ) đóng gói hai dạng: tệp phát trong app và âm thanh thông báo (Android: mỗi tiếng một kênh thông báo; iOS: tệp < 30 giây trong bundle).

## Điều hướng

- Destination: `MeditationSetupDestination`, `MeditationPrepareDestination`, `MeditationDestination`, `MeditationDoneDestination(actualMinutes)`, `MindfulnessBellDestination`, `ExactAlarmDestination`.
- 9.4 → 9.5 → 9.8: thay màn trên đỉnh (`removeLast` + `add`); "Xong" ở 9.8 về 7.1.
- `LaunchTarget.MindfulnessBell` từ thông báo (shared-architecture mục 2.3). Mở app khi có `activeSession`: dựng `[Main(PRACTICE), Meditation]` hoặc `[Main(PRACTICE), MeditationDone]`.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Chuông khi khoá máy / tắt màn hình | Báo thức chính xác + âm thanh của thông báo (tech-design mục 10); quyền theo tech-design mục 18 việc 6 | Thông báo hẹn giờ với âm thanh < 30 giây |
| Chuông chánh niệm lặp | Báo thức chính xác đặt từng mốc, đặt lại sau mỗi mốc và khi khởi động lại máy (`RECEIVE_BOOT_COMPLETED`) | Thông báo lặp theo mốc (`UNCalendarNotificationTrigger` `repeats`), ≤ 32 mốc |
| Doze | Báo thức allow-while-idle không dày hơn 1 lần / 9 phút / app (tech-design mục 10); chuông chánh niệm ≥ 15 phút nên không chạm giới hạn này | Không áp dụng |
| Màn 9.10, thẻ cảnh báo | Có (khi thiếu quyền) | Không có |
| Màn thiền đang hiện | Receiver bỏ tiếng của thông báo mốc, app tự phát | `willPresent` không trả âm thanh, app tự phát |
| "Tắt hôm nay" | Receiver của action | Action của thông báo |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `meditation_end` | Buổi thiền kết thúc: hết giờ, bấm Kết thúc, hoặc mở lại app sau khi đã hết giờ | `planned_min`, `actual_min` (làm tròn xuống), `completed` |
| `bell_schedule_set` | Lưu được lịch chuông đang bật, khi vừa bật hoặc đổi khoảng cách, khung giờ (ở màn chuông và màn cài đặt thông báo). Tắt chuông, đổi ngày, đổi tiếng thì không gửi | `interval_min`, `window_hours` (làm tròn, tính cả khung qua nửa đêm) |

## Tiêu chí chấp nhận

1. Trong thử nghiệm 8 giờ trên ma trận máy, ≥ 95% số chuông kêu lệch không quá 1 phút (PRD F11).
2. Hẹn giờ 60 phút rồi khoá máy, chuông kết thúc vẫn kêu (PRD F11).
3. Tạm dừng thì không có chuông nào kêu; tiếp tục thì chuông đúng mốc mới.
4. Màn thiền đang hiện thì mỗi chuông kêu đúng một lần.
5. Tắt app giữa buổi rồi mở lại: đúng thời gian còn lại; quá giờ thì vào màn xong và buổi được ghi.
6. "Tắt hôm nay" làm im chuông tới hết ngày, hôm sau kêu lại.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `BellPlanner` / `PlanBellsUseCase`, `sessionTimes`, `intervalMarks` | `core:domain` | T12, F11-1 … F11-4 | `/code-review`, `/simplify` |
| 2 | `BellManager` Android (báo thức chính xác, kênh theo tiếng chuông, receiver, khởi động lại máy, action "Tắt hôm nay") và iOS | `core:platform`, `androidApp`, `iosApp` | P5, F11-10 … F11-14 | `/code-review`, `/simplify`; tuỳ chọn: ANR (receiver, báo thức, đặt lại khi khởi động) |
| 3 | `MeditationSetupScreen`, sheet 9.2, `AppSoundPickerSheet` | `core:designsystem` | F11-5, F11-8 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 4 | `MeditationPrepareScreen`, `MeditationScreen` (nhang, khói), `MeditationDoneScreen`, `activeSession` | 1, 2 | F11-6, F11-7, F11-9 | `/code-review`, `/simplify`; tuỳ chọn: perf (khói, nhang chạy lâu), ANR (ghi Prefs, phát chuông) |
| 5 | `MindfulnessBellScreen`, `ExactAlarmScreen` | 1, 2 | F11-5, F11-10, F11-11 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

Rủi ro: nhà sản xuất Android chặn chạy nền (kiểm HyperOS, ColorOS, One UI); quyền báo thức chính xác chưa chốt; chuông chánh niệm trên iOS bị giới hạn 32 mốc lặp (khoảng 15 phút trong khung 14 giờ là 56 mốc: hết chỗ, xem T12 và quyết định của shared-data).

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F11-1 | `Unit` | `sessionTimes`: bắt đầu 6:30 kế hoạch 20 phút; tạm dừng 6:35 đến 6:38; bây giờ 6:40 | Còn lại 13 phút; đã qua 7 phút |
| F11-2 | `Unit` | `intervalMarks(20, 5)`; `(20, 30)`; `(60, 15)` | 5, 10, 15; không có; 15, 30, 45 (bỏ mốc 60 trùng kết thúc) |
| F11-3 | `Unit` | `BellPlanner` khoảng 30 phút, 7:00–21:00, Thứ Hai–Thứ Bảy, bây giờ Thứ Ba 10:12; `skipUntil` hôm nay; khung 21:00–6:00 | Mốc kế 10:30; mốc kế là 7:00 ngày mai; qua nửa đêm đúng (cùng T12) |
| F11-4 | `Unit` | 15 phút, 7:00–21:00 trên iOS | Không quá 32 mốc lặp; ưu tiên theo quyết định của shared-data |
| F11-5 | `UI JVM` | 9.1: chọn chip 30, bật chuông giữa buổi 30 phút; 9.9: bỏ chọn hết ngày | Hàng ghi "Buổi ngắn hơn khoảng cách chuông"; toast "Chọn ít nhất một ngày", vẫn còn 1 ngày. iOS: `iOS · sim` |
| F11-6 | `UI JVM` (đồng hồ giả, `BellManager`, `SoundManager` giả) | Bắt đầu 20 phút, chuẩn bị bật → "Bỏ qua" → tạm dừng → tiếp tục → X → "Kết thúc" | Chuông bắt đầu phát một lần; `cancelSessionBells` khi tạm dừng, đặt lại khi tiếp tục; buổi ghi đúng số phút; tới 9.8. iOS: `iOS · sim` |
| F11-7 | `UI JVM` | Màn thiền hiện tới mốc 5 phút | `SoundManager` phát chuông giữa buổi đúng một lần; `BellManager` được báo màn đang hiện |
| F11-8 | `Preview` | 9.1–9.11 (sáng / đêm, 360 × 800); 9.1, 9.9 ở `fontScale = 2f`; 9.7 sau khi vẽ lại | Khớp ảnh `09.xx_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F11-9 | `UI JVM` (module `shared`) | Có `activeSession` còn 10 phút / đã quá giờ khi mở app | Vào 9.5 đúng còn lại / vào 9.8 và buổi được ghi |
| F11-10 | `Máy ảo · drive` | Bật chuông chánh niệm; `adb shell dumpsys alarm` | Có báo thức chính xác của app ở mốc kế |
| F11-11 | `Máy ảo · drive` | Thiếu quyền báo thức chính xác (Android 14+, `SCHEDULE_EXACT_ALARM`): thẻ cảnh báo → 9.10 → "Mở cài đặt" → bật → quay lại | Tự về 9.9, toast, thẻ cảnh báo mất |
| F11-12 | `Máy ảo · drive` | Hẹn 5 phút, tắt màn hình (`input keyevent 26`), chờ | Thông báo chuông kết thúc được đăng đúng giờ (`dumpsys notification`) |
| F11-13 | `Máy ảo · drive` | Mở ngăn thông báo, bấm "Tắt hôm nay" (`drive.py tap`) | `skipUntil` hôm nay; báo thức kế là ngày mai. iOS: `iOS · XCUITest` |
| F11-14 | `Máy thật` | 8 giờ chuông chánh niệm 15 phút trên ma trận máy Android và iPhone; hẹn 60 phút rồi khoá máy | ≥ 95% chuông lệch ≤ 1 phút; chuông kết thúc kêu (PRD F11) |

## Câu hỏi mở

- `USE_EXACT_ALARM` hay `SCHEDULE_EXACT_ALARM` (tech-design mục 18 việc 6): quyết định có cần màn 9.10 thường xuyên không.
- Chuông chánh niệm 15 phút trên iOS vượt 32 mốc lặp: chọn giữa giới hạn khung giờ, hay chỉ đặt mốc của 1–2 ngày tới và đặt lại khi mở app (chờ Khang chốt cùng quyết định của shared-data).
- 5 tệp tiếng chuông cần nguồn có quyền dùng.
