# F09. Gõ mõ, chuông, chuỗi hạt

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F09; mục 11.6 (iOS gạt im lặng) |
| Bản | 1 (tự gõ khi khoá máy là bản 2, cùng F14) |
| Module | `feature:practice` (+ `SoundManager`, `HapticManager`, `MotionManager`, `ScreenAwakeManager` ở `core:platform`; vật lý ở `core:designsystem/motion`) |
| Design | [`spec/flow-07-practice.md`](../spec/flow-07-practice.md) (7.1–7.11); [motion-spec](../design/motion-spec.md) mục 3, 7, 8, 13; tech-design mục 12 |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Gõ mõ, thỉnh chuông, gõ khánh, lần chuỗi hạt bằng chạm: tiếng, rung, hình cùng lúc, không mất lần đếm, nhớ tiến độ (PRD F09).

## User flow

1. Tab Tu tập → 7.1 → Gõ mõ → 7.2: chạm pháp khí để gõ; đổi pháp khí bằng nút chuyển; loa → 7.4; đích → 7.5; "Tự gõ" → 7.3 → "Dừng tự gõ"; đủ mục tiêu → 7.6.
2. 7.1 → Chuỗi hạt → 7.7 (đang dở thì 7.9): chạm / vuốt trái để lần; tròn chuỗi → 7.8; "Tạm dừng" → 7.9 → "Tiếp tục" / "Kết thúc buổi"; cài đặt → 7.10; câu niệm → 7.11.
3. 7.1 → Tủ kinh (8.1), Thiền (9.1), Chuông chánh niệm (9.9), việc đang dở (7.9, 6.7).

## Màn hình và trạng thái

### `PracticeScreen` (7.1)

`PracticeScreen(backStack, onSelectTab)`; 8 Intent, giữ phẳng.

```kotlin
data class PracticeState(
    val isLoading: Boolean = true,
    val malaInProgress: MalaProgressUiModel? = null,
    val readingInProgress: ReadingProgressUiModel? = null,
    val todayStrikes: Int = 0,
    val todayBeads: Int = 0,
    val sutraCount: Int = 0,
    val mindfulness: MindfulnessSummaryUiModel = MindfulnessSummaryUiModel(),
)
```

- `MalaProgressUiModel`: `bead`, `beadsPerRound`, `round`. `ReadingProgressUiModel`: `contentId`, `title`, `partIndex`, `partCount`. `MindfulnessSummaryUiModel`: `isEnabled`, `intervalMinutes`, `windowStart`, `windowEnd`.

### `InstrumentScreen` (7.2–7.6; sheet 7.4, 7.5)

Hơn 15 Intent, 4 cụm (`Strike`, `Auto`, `Sound`, `Goal`): State chia cụm.

```kotlin
data class InstrumentState(
    val instrument: InstrumentValue = InstrumentValue.MO,
    val todayCount: Int = 0,
    val allTimeCount: Int = 0,
    val goal: Int = 108,
    val isGoalReached: Boolean = false,
    val showResetConfirm: Boolean = false,
    val auto: InstrumentAutoState = InstrumentAutoState(),
    val sound: InstrumentSoundState = InstrumentSoundState(),
    val goalSheet: InstrumentGoalState = InstrumentGoalState(),
)

data class InstrumentAutoState(
    val isRunning: Boolean = false,
    val tempo: Int = 60,
)

data class InstrumentSoundState(
    val showSheet: Boolean = false,
    val sheetInstrument: InstrumentValue = InstrumentValue.MO,
    val options: List<SoundOptionUiModel> = emptyList(),
    val selectedSoundId: String = "",
    val volume: Float = 0.7f,
    val isMuted: Boolean = false,
    val isPlayInSilentMode: Boolean = true,
)

data class InstrumentGoalState(
    val showSheet: Boolean = false,
    val selected: Int = 108,
    val isCustom: Boolean = false,
    val customText: String = "",
)
```

- `InstrumentValue`: `MO`, `BELL`, `KHANH`. `SoundOptionUiModel`: `soundId`, `name`, `description`.
- Vòng chấm tính ở Content: số chấm `min(goal, 108)`, phần đã đủ `min(todayCount / goal, 1)`.

### `MalaScreen` (7.7–7.9; sheet 7.10, 7.11)

4 cụm (`Bead`, `Session`, `Settings`, `Phrase`): State chia cụm.

```kotlin
data class MalaState(
    val bead: Int = 0,
    val round: Int = 1,
    val beadsPerRound: Int = 108,
    val isRoundComplete: Boolean = false,
    val isPaused: Boolean = false,
    val todayBeads: Int = 0,
    val sessionMinutes: Int = 0,
    val todayMinutes: Int = 0,
    val showResetConfirm: Boolean = false,
    val settings: MalaSettingsState = MalaSettingsState(),
    val phrase: MalaPhraseState = MalaPhraseState(),
)

data class MalaSettingsState(
    val showSheet: Boolean = false,
    val isBeadHapticEnabled: Boolean = true,
    val isBeadSoundEnabled: Boolean = false,
    val isRoundBellEnabled: Boolean = true,
    val volume: Float = 0.6f,
    val isKeepScreenOn: Boolean = true,
    val isAntiMistouchEnabled: Boolean = true,
    val pendingBeadsPerRound: Int? = null,
)

data class MalaPhraseState(
    val showSheet: Boolean = false,
    val phraseId: String = "a_di_da",
    val customPhrase: String = "",
    val phraseText: String? = null,
)
```

- 7.8 là `isRoundComplete`; 7.9 là `isPaused`. `pendingBeadsPerRound` khác `null` là đang hỏi "Bắt đầu chuỗi mới với … hạt?".
- `phraseText`: câu của `phraseId` lấy từ gói nội dung (bốn câu có sẵn), `custom` thì `customPhrase`, `none` thì `null` (ẩn khối câu niệm).

## Intent và Effect

### `PracticeIntent`

`NavigateToInstrument`, `NavigateToMala`, `NavigateToSutras`, `NavigateToMeditation`, `NavigateToMindfulnessBell`, `NavigateToReader(contentId)`, `NavigateToToday` (không dùng; tab), `Retry`; Effect cùng tên.

### `InstrumentIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Strike.Strike` | `todayCount + 1`, `allTimeCount + 1`, ghi `PracticePrefs` (gom ghi 300 ms một lần để không ghi mỗi lần gõ); chạm mục tiêu lần đầu trong ngày | `todayCount`, `allTimeCount`; Effect `GoalReached` (một lần) |
| `Strike.SelectInstrument(value)` | Ghi `instrument`; `SoundManager.preload` tiếng của pháp khí đó | `instrument` |
| `Strike.RequestReset` | > 10 lần: hỏi; không thì đặt lại luôn | `showResetConfirm` / `todayCount = 0` |
| `Strike.ConfirmReset` / `Strike.DismissReset` | | `todayCount = 0`, `isGoalReached = false` / đóng hỏi |
| `Strike.ContinueAfterGoal` | Ẩn thẻ 7.6 | `isGoalReached = false` (vẫn không báo lại trong ngày) |
| `Strike.TickClock` | 0:00: về 0 số hôm nay | `todayCount` |
| `Auto.StartAuto` / `Auto.StopAuto` | Vòng lặp nhịp trong `viewModelScope` (khoảng `60 000 / tempo` ms), mỗi nhịp phát Effect `AutoBeat` | `auto.isRunning` |
| `Auto.ChangeTempo(bpm)` | Kẹp 30–180, bước 5; áp từ nhịp sau; ghi `autoTempo` | `auto.tempo` |
| `Auto.AppBackgrounded` | Dừng tự gõ (bản 1) | `auto.isRunning = false` |
| `Sound.ShowSoundSheet` / `DismissSoundSheet` / `SelectSheetInstrument(value)` | | `sound.*` |
| `Sound.SelectSound(soundId)` | Ghi `soundIdByInstrument`; phát thử | `sound.selectedSoundId`; Effect `PreviewSound(soundId)` |
| `Sound.PreviewSound(soundId)` | | Effect `PreviewSound(soundId)` |
| `Sound.ChangeVolume(v)` / `Sound.ToggleMute(isMuted)` / `Sound.TogglePlayInSilentMode(isEnabled)` | Ghi `PracticePrefs`; `SoundManager.setPlayInSilentMode` | `sound.*` |
| `Goal.ShowGoalSheet` / `DismissGoalSheet` / `SelectGoal(n)` / `SelectCustomGoal` / `ChangeCustomGoal(text)` / `ConfirmGoal` | `ConfirmGoal` ghi `goal` (1–9 999) | `goalSheet.*`, `goal` |
| `NavigateBack` | Ghi buổi gõ (`RecordPracticeSessionUseCase`, số lần từ lúc vào màn) | Effect `NavigateBack` |

- Tiếng và rung của lần gõ gọi ngay trong `onStrike` của Screen (`SoundManager.play(soundId, volume)`, `HapticManager.perform(TICK)`), cùng khung hình với hoạt ảnh do Content chạy, rồi mới gửi `Strike.Strike` để đếm; ViewModel không nằm trên đường đi của tiếng (tech-design mục 12: tiếng, rung, hình của một lần chạm trong cùng khung hình). `isMuted` thì không gọi `play`.
- Âm lượng khi gõ dồn: hàm thuần `strikeVolume(previousVolume, sinceLastStrikeMs)` đặt cạnh Screen: dưới 120 ms thì nhân 0,94, không dưới 0,7; từ 120 ms trở lên về 1 (motion-spec mục 13). Có unit test (F09-2).
- `GoalReached` → Screen: `HapticManager.perform(CONFIRM)`, Content hiện 7.6 (State `isGoalReached`).
- `AutoBeat` → Screen gọi như `onStrike` (tiếng, hoạt ảnh có pha giơ dùi), không rung (flow-07 quyết định 3), rồi `Strike.Strike`.
- Giữ màn hình sáng khi `auto.isRunning` (`ScreenAwakeManager.setKeepAwake("instrument", …)`).

### `MalaIntent`

| Intent | Xử lý | State / Effect |
|---|---|---|
| `Bead.Count(isSwipe)` (một chạm hoặc một lần vuốt qua ngưỡng) | Bỏ qua khi `isPaused`; bỏ khi chống chạm nhầm bật và cách lần trước < 300 ms; hạt cuối vòng thì tròn chuỗi; đang `isRoundComplete` thì sang vòng mới, hạt 1; ghi `PracticePrefs` ngay | `bead`, `round`, `isRoundComplete`, `todayBeads`; Effect `BeadFeedback(isRoundEnd)` |
| `Session.Pause` | Ghi buổi (số hạt, phút) | `isPaused = true`; tắt giữ màn hình |
| `Session.Resume` | | `isPaused = false` |
| `Session.EndSession` | Ghi buổi; `isMalaInProgress = false` | Effect `NavigateToPractice` |
| `Session.RequestReset` / `ConfirmReset` / `DismissReset` | > 10 hạt thì hỏi; đặt lại: hạt 0, vòng 1, số hạt hôm nay giữ | `showResetConfirm`, `bead`, `round` |
| `Session.AppBackgrounded` | Như `Pause` (lần sau mở vào 7.9) | `isPaused = true` |
| `Settings.ShowSettingsSheet` / `DismissSettingsSheet` | | `settings.showSheet` |
| `Settings.SelectBeadsPerRound(n)` | Đang giữa chuỗi: hỏi; không: đổi luôn | `settings.pendingBeadsPerRound` / `beadsPerRound` |
| `Settings.ConfirmBeadsPerRound` / `DismissBeadsPerRound` | Chuỗi mới hạt 0 vòng 1 | `beadsPerRound`, `bead`, `round` |
| `Settings.ToggleBeadHaptic` / `ToggleBeadSound` / `ToggleRoundBell` / `ChangeVolume` / `ToggleKeepScreenOn` / `ToggleAntiMistouch` | Ghi `PracticePrefs` ngay | `settings.*` |
| `Phrase.ShowPhraseSheet` / `DismissPhraseSheet` / `SelectPhrase(id)` / `ChangeCustomPhrase(text)` / `ConfirmPhrase` | `custom` trống thì không cho xác nhận | `phrase.*` |
| `NavigateBack` | Như `Pause` rồi về | Effect `NavigateBack` |

- Content xử lý cử chỉ: chạm (một ngón), vuốt trái (ngưỡng 24 dp hoặc 40% nấc, lò xo về khi chưa tới; motion-spec mục 7), cử chỉ vừa chạm vừa vuốt chỉ gửi một `Bead.Count`, chạm hai ngón không gửi.
- `PlayBeadFeedback(isRoundEnd, isSwipe)` → Screen: rung `TICK` khi chạm, `THRESHOLD` khi vuốt (hoặc `CONFIRM` khi tròn chuỗi) nếu bật; tiếng hạt gỗ nếu bật; chuông nhỏ khi tròn chuỗi nếu bật.
- Thời gian đang lần đo bằng `TimeSource.Monotonic` khi không tạm dừng; `sessionMinutes`, `todayMinutes` cập nhật mỗi phút.
- Giữ màn hình sáng khi ở 7.7, không tạm dừng, `isKeepScreenOn` (`ScreenAwakeManager.setKeepAwake("mala", …)`).

## Dữ liệu

- UseCase ([shared-data](../spec/shared-data.md)): `ObserveTodayPracticeUseCase` (`PracticeStats`), `RecordPracticeSessionUseCase` (`PracticeType` `MO` / `BELL` / `KHANH` / `MALA`), `ObserveInProgressUseCase`.
- Prefs: `PracticePrefs` (pháp khí, tiếng theo pháp khí, âm lượng, tắt tiếng, gạt im lặng, mục tiêu, nhịp, số lần hôm nay, tổng cộng; chuỗi hạt: số hạt, rung, tiếng, chuông, âm lượng, giữ màn hình, chống chạm nhầm, câu niệm, hạt, vòng, đang dở), `MeditationPrefs` (thẻ chuông chánh niệm ở 7.1).
- Tệp âm thanh: mõ 3, chuông 3, khánh 1, hạt gỗ, chuông nhỏ tròn chuỗi (`design/assets.md`, tech-design mục 12); tên và mô tả tiếng nằm cùng tệp kê khai âm thanh.
- Câu niệm: bốn câu có sẵn lấy từ gói nội dung đã duyệt (`CLAUDE.md`).

## Điều hướng

- Destination: `PracticeDestination` (tab), `InstrumentDestination`, `MalaDestination`.
- Mở tới: `SutrasDestination`, `MeditationSetupDestination`, `MindfulnessBellDestination`, `ReaderDestination("sutra", id)`.
- Lối tắt "Gõ mõ" trên Hôm nay (2.1) và nút "Tụng kinh" trên thông báo mở các màn này (luồng 2, 11).

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Phát tiếng nhanh | `SoundPool` nạp sẵn, đủ luồng phát cho tiếng chồng nhau (tech-design mục 12) | `AVAudioPlayer` nạp sẵn, nhiều bản cho tiếng chồng |
| Trộn với nhạc app khác | `SoundPool` (tech-design mục 12); kiểm trên máy thật rằng nhạc của app khác không dừng (F09-16) | `AVAudioPlayer` + `mixWithOthers`; bật "Vẫn kêu khi gạt im lặng" thì category `playback` (tech-design mục 12, PRD 11.6) |
| Rung | `HapticFeedbackConstants` theo API (motion-spec mục 3) | `UIImpactFeedbackGenerator` / `UINotificationFeedbackGenerator` |
| Hàng "Vẫn kêu khi gạt im lặng" (7.4) | Ẩn | Hiện |
| Giữ màn hình sáng | `keepScreenOn` | `isIdleTimerDisabled` |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `mo_session_end` | Lúc ghi một buổi có ít nhất một lần gõ / một hạt: rời màn, app vào nền, đổi pháp khí, tạm dừng hoặc kết thúc chuỗi hạt | `tool` (`mo` / `bell` / `khanh` / `mala`), `taps`, `duration_s`, `auto` (buổi có lần gõ tự động; chuỗi hạt luôn `false`) |

## Tiêu chí chấp nhận

1. Chạm 10 lần mỗi giây không mất lần đếm nào (PRD F09).
2. Độ trễ âm thanh đo trên máy tầm trung, ghi vào báo cáo kiểm thử; mục tiêu ≤ 50 ms từ lúc chạm (tech-design mục 12).
3. Gõ nhanh liên tục không mất tiếng, tiếng chồng tự nhiên; tiếng trộn với nhạc app khác, không làm app kia dừng (PRD F09).
4. Chuỗi hạt: mỗi hạt rung nhẹ, tròn chuỗi rung khác; tắt riêng rung, tiếng hạt, chuông tròn chuỗi được (PRD F09).
5. Rời chuỗi hạt giữa chừng (về màn chính, khoá máy, tắt app) thì mở lại đúng hạt, đúng vòng, ở trạng thái tạm dừng (user-flow mục 7).
6. Giữ màn hình sáng chỉ khi đang lần hạt (7.7) hoặc đang tự gõ.
7. Đủ mục tiêu thì báo một lần (rung dài, thẻ 7.6), đếm vẫn chạy tiếp (PRD F09).

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `SoundManager` hai nền tảng (nạp sẵn, phát chồng, trộn, gạt im lặng); `HapticManager` | `core:platform`, tệp âm thanh | P7, P8, F09-15, F09-16 | `/code-review`, `/simplify`; tuỳ chọn: ANR (nạp tệp, phiên âm thanh, không chặn luồng chính) |
| 2 | Vật lý mõ, chuông, hạt (`DampedOscillator`, `Pendulum`, lò xo hạt) | `core:designsystem/motion` | D5, D6 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 3 | `PracticeViewModel` + 7.1, `PracticeCard` | `ObserveTodayPracticeUseCase`, `ObserveInProgressUseCase` | F09-11 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 4 | `InstrumentViewModel` + 7.2–7.6, `BeadsRing`, `strikeVolume` | 1, 2 | F09-1 … F09-6, F09-17 | `/code-review`, `/simplify`; tuỳ chọn: perf (gõ liên tục, vòng 108 chấm), ANR (ghi Prefs gom, tự gõ) |
| 5 | `MalaViewModel` + 7.7–7.11, `MalaString`, cử chỉ | 1, 2 | F09-7 … F09-10, F09-12 … F09-14, F09-18 | `/code-review`, `/simplify`; tuỳ chọn: perf (hạt trượt, cử chỉ), ANR (ghi sau mỗi hạt, vào nền) |

Rủi ro: độ trễ âm thanh trên máy Android tầm thấp (spike tech-design mục 17); ghi `PracticePrefs` sau mỗi hạt khi lần nhanh (DataStore ghi tuần tự, gom ghi 300 ms vẫn giữ "lưu ngay" theo nghĩa người dùng không mất hạt khi vào nền vì `AppBackgrounded` ghi ngay); cử chỉ vuốt hạt tranh với cử chỉ back ở mép trái (chừa 24 dp mép).

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F09-1 | `Unit` (ViewModel) | 100 lần `Strike.Strike` cách nhau 100 ms (đồng hồ coroutine giả) | `todayCount` +100, `allTimeCount` +100 (PRD F09, tiêu chí 1) |
| F09-2 | `Unit` | `strikeVolume`: gõ cách 100 ms liên tiếp 10 lần; rồi cách 150 ms | 1,0; 0,94; 0,88… dừng ở 0,7; về 1,0 |
| F09-3 | `Unit` (ViewModel) | Qua 0:00 khi đang mở | `todayCount` 0, `allTimeCount` giữ |
| F09-4 | `Unit` (ViewModel) | Gõ tới 108 với mục tiêu 108; gõ thêm 5; đổi mục tiêu thành 54 | `GoalReached` một lần; đếm 113; không báo lại |
| F09-5 | `Unit` (ViewModel) | `RequestReset` khi 8 lần; khi 54 lần | Đặt lại luôn; hỏi trước |
| F09-6 | `Unit` (ViewModel) | Tự gõ 60 nhịp mỗi phút trong 5 giây; đổi sang 120 ở giây thứ 3; `AppBackgrounded` | 5 `AutoBeat` (rồi nhịp nhanh hơn từ nhịp sau); dừng |
| F09-7 | `Unit` (ViewModel chuỗi hạt) | 108 lần `Count` cách 400 ms; thêm 1 lần; hai lần cách 250 ms khi bật / tắt chống chạm nhầm; `Count` khi tạm dừng | Tròn chuỗi vòng 1, `PlayBeadFeedback(isRoundEnd = true)`; vòng 2 hạt 1; bỏ / đếm lần hai; không đếm |
| F09-8 | `Unit` (ViewModel) | Đổi 108 → 54 khi đang ở hạt 42 | Hỏi; đồng ý thì hạt 0 vòng 1, `todayBeads` giữ |
| F09-9 | `Unit` (ViewModel) | Sau mỗi hạt; mở lại khi `isMalaInProgress` | `PracticePrefs` có hạt mới; vào thẳng `isPaused` |
| F09-10 | `Unit` (ViewModel, `TimeSource` giả) | Lần 5 phút, tạm dừng 3 phút, lần 2 phút | `sessionMinutes` 7 |
| F09-11 | `Preview` | 7.1–7.11 (sáng, 360 × 800); 7.2 và 7.7 tối; 7.1, 7.7 ở `fontScale = 2f`; 7.7 câu niệm tự nhập 60 ký tự ở `widthDp = 320` | Khớp ảnh `07.xx_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F09-12 | `UI JVM` (`performTouchInput`); iOS: `iOS · sim` | Vuốt trái 30 dp; 15 dp; chạm hai ngón; chạm rồi vuốt trong một cử chỉ | +1; không đếm, hạt về chỗ; không đếm; +1 |
| F09-13 | `UI JVM` (tạo lại Activity); iOS: `iOS · sim` | Lần tới hạt 42, về màn chính, mở lại | 7.9 "hạt 42, vòng 2" |
| F09-14 | `Máy ảo · drive`; iOS: `Máy thật` | Bật giữ màn hình sáng: ở 7.7; tạm dừng; tự gõ ở 7.3 | `dumpsys power` có giữ sáng ở 7.7 và 7.3, không có khi tạm dừng |
| F09-15 | `Máy thật` | Đo trễ từ lúc chạm tới lúc có tiếng (quay 240 fps hoặc thu âm cùng tiếng chạm) trên máy Android tầm trung và iPhone | Ghi số vào báo cáo; mục tiêu ≤ 50 ms (PRD F09, tiêu chí 2) |
| F09-16 | `Máy thật` | Mở nhạc ở app khác rồi gõ mõ; iPhone gạt im lặng với "Vẫn kêu" bật / tắt | Nhạc không dừng; kêu / không kêu (shared-platform P8) |
| F09-17 | `UI JVM`; iOS: `iOS · sim` | 100 lần chạm pháp khí trong 10 giây bằng `performTouchInput` | Số đếm đúng 100 |
| F09-18 | `UI JVM` (`MotionManager` giả `MINIMAL`); cờ hệ thống: `Máy thật` | Mức chuyển động `MINIMAL`, lần hạt | Hạt đổi chỗ không hoạt ảnh (khung hình kế tiếp đã ở vị trí mới), số đếm đúng |

## Câu hỏi mở

- Tệp âm thanh (mõ 3, chuông 3, khánh 1, hạt gỗ, chuông nhỏ) cần nguồn có quyền dùng; chưa có thì dùng tệp mẫu đánh dấu rõ.
- Bản 2 (F28, đọc to đếm vào chuỗi hạt): bước cộng hạt của `Bead.Count` tách thành `AddMalaBeadUseCase` dùng chung, `MalaViewModel` đọc lại tiến độ khi màn trở lại ([F28](F28-doc-to-lap-bien.md) mục "Dữ liệu"). Bản 1 giữ bước này gọn trong một hàm để tách dễ.
