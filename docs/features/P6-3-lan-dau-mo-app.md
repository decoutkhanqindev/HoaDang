# PRD 6.3. Lần đầu mở app

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, mục 6.3; mục 13 (`onboarding_step`, `onboarding_complete`) |
| Bản | 1 |
| Module | `feature:onboarding` (+ `shared` cho `SplashScreen` và việc chọn đích lúc mở app) |
| Design | [`spec/flow-01-onboarding.md`](../spec/flow-01-onboarding.md) (1.1–1.6) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Tối đa 5 bước, bước nào cũng bỏ qua được, không đăng ký; chọn cỡ chữ, điều quan tâm, bật nhắc có giải thích trước, gợi ý widget (PRD 6.3).

## User flow

1. Mở app → 1.1 → lần đầu: 1.2; đã xong: 2.1 (hoặc đích của thông báo / widget).
2. 1.2 "Bắt đầu" → 1.3 → 1.4 → 1.5 → 1.6 → "Xong" → 2.1. Mỗi bước "Bỏ qua": 1.2 → 2.1; 1.3 → 1.4; 1.4 → 1.5; 1.5 → 1.6; 1.6 → 2.1.
3. 1.5 "Bật nhắc" → hỏi quyền → cho / từ chối đều sang 1.6; "Để sau" → 1.6.
4. Back / vuốt: về bước trước; ở 1.2 thoát app (Android).

## Màn hình và trạng thái

### `SplashScreen` (1.1, ở `shared`)

`SplashViewModel` đọc song song: `AppShellPrefs`, `MeditationPrefs.activeSession`, `LaunchTarget` đang chờ (nếu có), và nạp trước dữ liệu hôm nay (`GetCalendarDayUseCase(today)`). Màn báo trình tự 960 ms đã chạy xong (`SplashIntent.EntranceShown`), đợi thêm 500 ms, và có đủ dữ liệu (hoặc quá 1,6 giây) thì phát Effect `NavigateTo(backStack)` theo bảng đích của flow-01 mục 1.1.

```kotlin
data class SplashState(
    val isAnimationDone: Boolean = false,
    val isDataReady: Boolean = false,
)
```

### `OnboardingScreen` (1.2–1.6, một ViewModel cho cả 5 bước)

5 bước, mỗi bước 1–3 Intent; tổng hơn 15 Intent và 5 cụm (theo bước): State chia cụm.

```kotlin
data class OnboardingState(
    val step: OnboardingStepValue = OnboardingStepValue.WELCOME,
    val fontLevel: FontLevelValue = FontLevelValue.NORMAL,
    val preview: DayLeafUiModel? = null,
    val interest: InterestValue = InterestValue.BOTH,
    val reminder: OnboardingReminderState = OnboardingReminderState(),
    val platform: PlatformValue = PlatformValue.ANDROID,
)

data class OnboardingReminderState(
    val isRequesting: Boolean = false,
    val isGranted: Boolean? = null,
    val moonDayTime: LocalTime = LocalTime(18, 0),
    val occasionDaysBefore: List<Int> = listOf(7, 1),
    val anniversaryDaysBefore: Int = 7,
    val anniversaryTime: LocalTime = LocalTime(9, 0),
)
```

- `OnboardingStepValue`: `WELCOME`, `TEXT_SIZE`, `INTERESTS`, `REMINDERS`, `WIDGET`. Back stack riêng của `OnboardingNavDisplay` đi theo `step` (rule `navigation.md`).
- `FontLevelValue`: `NORMAL`, `LARGE`, `XLARGE` (shared-data `DisplayPrefs.fontLevel`). `InterestValue`: `CALENDAR`, `PRACTICE`, `BOTH`. `PlatformValue` chọn tab mở sẵn ở 1.6.
- `preview`: tờ lịch hôm nay cho 1.2, 1.3 (`DayLeafUiModel` như F01, map ở ViewModel này).

## Intent và Effect

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Welcome.Start` | | `step = TEXT_SIZE` |
| `Welcome.SkipAll` | Ghi `isOnboardingDone = true` (mặc định đang có) | Effect `NavigateToToday`; `onboarding_step(1, skip)` |
| `TextSize.SelectFontLevel(level)` | Ghi `DisplayPrefs.fontLevel` ngay | `fontLevel` |
| `TextSize.Continue` / `TextSize.Skip` | | `step = INTERESTS`; `onboarding_step(2, next / skip)` |
| `Interests.SelectInterest(value)` | Ghi `AppShellPrefs.interest` ngay | `interest` |
| `Interests.Continue` / `Interests.Skip` | | `step = REMINDERS`; `onboarding_step(3, …)` |
| `Reminders.EnableReminders` | Cần hỏi: Effect xin quyền; không cần (Android < 13): `PlanRemindersUseCase`, coi như cho | `reminder.isRequesting`; Effect `RequestNotificationPermission` |
| `Reminders.NotificationPermissionResult(isGranted)` | Cho: `PlanRemindersUseCase` | `reminder.isGranted`; cho thì chờ 600 ms (hoạt cảnh triện) rồi `step = WIDGET`, từ chối thì sang ngay |
| `Reminders.Later` / `Reminders.Skip` | Không hỏi quyền | `step = WIDGET`; `onboarding_step(4, skip)` |
| `Widget.SelectPlatformTab(value)` | | `platform` |
| `Widget.Finish` / `Widget.Skip` | Ghi `isOnboardingDone = true`; gửi `onboarding_complete(font_level, interest, notif_granted)` | Effect `NavigateToToday` |
| `NavigateBack` | `step` lùi một bước; ở `WELCOME` thì Effect thoát | `step` / Effect `ExitApp` (Android) |

- Effect `NavigateToToday` → Screen: `backStack` gốc thay bằng `[Main(TODAY)]` (không giữ onboarding).
- `onboarding_step` gửi khi rời bước, `step` là số bước 1–5 theo thứ tự 1.2–1.6.

## Dữ liệu

- Prefs: `AppShellPrefs` (`isOnboardingDone`, `interest`), `DisplayPrefs` (`fontLevel`), `NotificationPrefs` (mặc định bật nhắc mùng 1, rằm 18:00 hôm trước; dịp lễ 7 và 1 ngày trước).
- UseCase: `GetCalendarDayUseCase(today)`, `PlanRemindersUseCase(now)`.
- Manager: `DataStoreManager`, `PermissionManager`, `Analytics`.

## Điều hướng

- `SplashDestination` → `OnboardingDestination` (lần đầu) / `MainDestination` / back stack của `LaunchTarget` / buổi thiền đang chạy.
- `OnboardingDestination` → `MainDestination(TODAY)`; Splash và onboarding không ở lại back stack.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Màn chờ trước 1.1 | Splash của hệ thống (Android 12+), nền `Background/Ground`, dấu app | Launch screen tĩnh cùng nền, dấu app |
| Quyền thông báo (1.5) | Android 13+ hỏi `POST_NOTIFICATIONS`; dưới 13 không hỏi | Hỏi một lần |
| Back ở 1.2 | Thoát app | Không có |
| Tab mở sẵn ở 1.6 | "Android" | "iPhone" |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `onboarding_step` | Rời mỗi bước | `step` (1–5), `action` (`next` / `skip`) |
| `onboarding_complete` | "Xong" / "Bỏ qua" ở 1.6 | `font_level` (`normal` / `large` / `xlarge`), `interest`, `notif_granted` |
| `app_open` | Mở app (từ 1.1) | `source` (`icon` / `widget` / `notification`), `tab` |

## Tiêu chí chấp nhận

1. Tối đa 5 bước, bước nào cũng có "Bỏ qua"; không đăng ký, không hỏi số điện thoại (PRD 6.3).
2. Từ chối quyền thông báo vẫn dùng app bình thường; Hôm nay hiện thẻ "Bật nhắc" (PRD 6.3, F01 thẻ 2.8).
3. Chọn cỡ chữ ở 1.3 thì cả app (kể cả tờ lịch xem trước) đổi ngay, vẫn theo cỡ chữ của máy.
4. Lần mở sau không vào onboarding; mở từ thông báo đi thẳng đích.
5. Màn 1.1 không giữ người dùng quá 1,6 giây.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `SplashScreen` + chọn đích lúc mở app (`LaunchTarget`, buổi thiền đang chạy) | `shared`, `core:datastore` | P63-1, P63-2, P63-8 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (khởi động: đọc Prefs, nạp dữ liệu song song, không chặn luồng chính) |
| 2 | `OnboardingViewModel` + 5 bước, `OnboardingNavDisplay` | `AppStepIndicator`, `AppDayLeaf` | P63-3 … P63-7, P63-9 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| P63-1 | `Unit` (Splash ViewModel) | Chưa xong lần đầu; đã xong; đã xong + `LaunchTarget.Prayer`; chưa xong + `LaunchTarget`; có `activeSession` | 1.2; `[Main(TODAY)]`; back stack của đích; 1.2; `[Main(PRACTICE), Meditation]` |
| P63-2 | `Unit` (đồng hồ coroutine giả) | Chưa báo xong trình tự; dữ liệu về sau 50 ms, báo xong ở 960 ms; dữ liệu về sau 3 giây | Không đi; đi 500 ms sau khi báo xong; đi ở 1,6 giây |
| P63-3 | `Unit` (ViewModel) | "Bỏ qua" ở từng bước | 1.2 → Hôm nay, `isOnboardingDone`; 1.3 → 1.4; 1.4 → 1.5; 1.5 → 1.6 không hỏi quyền; 1.6 → Hôm nay |
| P63-4 | `Unit` (ViewModel) | "Bật nhắc" khi cho; từ chối; Android 12 | `PlanRemindersUseCase` gọi, sang 1.6 sau 600 ms; sang 1.6 ngay, không gọi; gọi, không hỏi quyền |
| P63-5 | `UI JVM` (`FakeAnalytics`) | Đi hết 5 bước, bỏ qua bước 4 | `onboarding_step` 5 lần đúng `step` / `action`; `onboarding_complete` một lần với `notif_granted = false` |
| P63-6 | `UI JVM` | Chọn "Rất lớn" ở 1.3 | Tờ lịch xem trước to lên; `DisplayPrefs.fontLevel = xlarge`; mật độ chữ của `Theme` nhân 1,3. iOS: `iOS · sim` |
| P63-7 | `Preview` | 1.1–1.6 (sáng, 360 × 800); 1.2 tối; 1.3, 1.5 ở `fontScale = 2f` | Khớp ảnh `01.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| P63-8 | `Máy ảo · drive` | Mở lạnh lần đầu và lần sau (`am start -W`) | Thời gian tới màn đầu ghi vào báo cáo (just-test, công thức khởi động); lần sau vào thẳng 2.1 |
| P63-9 | `Máy ảo · drive` | Hộp hỏi quyền ở 1.5: cho; từ chối (công thức quyền của just-test) | Sang 1.6 cả hai; từ chối thì 2.1 có thẻ 2.8. iOS: `iOS · XCUITest` |

## Câu hỏi mở

- Câu chữ các bước thêm widget trên iPhone (flow-01 quyết định 2).
