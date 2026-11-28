# F28. Đọc to văn khấn và kinh, có lặp biến (bản 2)

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F28 (gồm lặp biến bổ sung 28/11/2026); F14 (phát nền); F09 (chuỗi hạt); F11 bản 2 (âm nền khi thiền) |
| Bản | **2** (P1). Không vào đợt code bản 1 |
| Module | `feature:prayer` (`ReaderScreen`, `PrayerScreen`), `feature:meditation` (âm nền); `core:designsystem` (`AppReadAloudBar`, `AppVoiceSheet`, `AppRepeatSheet`, `AppSoundOptionRow`); `RepeatController` ở `core:domain`; `SpeechManager`, `PlaybackManager` ở `core:platform` |
| Design | [`spec/flow-12-v2-read-aloud.md`](../spec/flow-12-v2-read-aloud.md) (12.1–12.6, quyết định 1–23); tech-design mục 12 |
| Trạng thái | Nháp, chờ Khang duyệt; làm ở bản 2 |

## Mục tiêu

Nghe đọc văn khấn và kinh, câu đang đọc được tô, màn tự cuộn theo; lặp nhiều biến có nghỉ, đếm vào chuỗi hạt; âm nền khi thiền (PRD F28, F11).

## User flow

1. 6.1 / 5.8 → nút "Đọc to" → đọc từ câu đầu khung nhìn (12.1; flow-12 quyết định 22).
2. "Giọng" → 12.2; "Lặp lại" → 12.3 → "Xong" → 12.1.
3. Hết một biến còn biến sau → 12.4 → hết giờ nghỉ hoặc "Đọc ngay" → biến kế.
4. Đủ biến → 12.5 (hoặc đọc bài kế); "Xong" → 6.1 không còn đọc to.
5. 9.1 → "Âm nền" → 12.6 → chọn → "Xong"; bắt đầu thiền thì âm nền phát cùng chuông.

## Màn hình và trạng thái

`ReadAloudState` là cụm `ReadAloud` trong State của `ReaderScreen` và `PrayerScreen`, cùng cách với `ReaderChromeState` (F08). 12.4 là `restSecondsLeft != null`, 12.5 là `isDone`.

```kotlin
data class ReadAloudState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val voice: VoiceUiModel? = null,
    val speedStep: Int = 1,
    val highlight: SentenceRangeUiModel? = null,
    val repeat: RepeatConfigUiModel = RepeatConfigUiModel(),
    val currentRepeat: Int = 1,
    val paragraphIndex: Int = 0,
    val paragraphCount: Int = 0,
    val repeatProgress: Float = 0f,
    val restSecondsLeft: Int? = null,
    val countedBeads: Int = 0,
    val isDone: Boolean = false,
    val doneMinutes: Int = 0,
    val sleepTimerMinutes: Int? = null,
    val sheet: ReadAloudSheetValue? = null,
)
```

- `speedStep` 0–3 ứng với 0,75 / 1,0 / 1,25 / 1,5× (12.2).
- `SentenceRangeUiModel`: `partIndex`, `paragraphIndex`, `start`, `end` (khoảng chữ của câu trong đoạn).
- `RepeatConfigUiModel`: `count: Int?` (`null` là ∞), `restSeconds` (0 / 2 / 5 / 10), `scope` (`MAIN_PART` / `WHOLE`), `onComplete` (`STOP` / `NEXT`), `isKhanhAfterEach`, `isCountToMala`, `hasMainPart` (bài có đánh dấu phần).
- `VoiceUiModel`: `id`, `label` ("Bắc · nữ"), `source` (`PRERECORDED` / `DEVICE`), `isDownloaded`, `downloadMb`, `downloadPercent: Int?`, `isNetworkRequired`.
- `ReadAloudSheetValue`: `VOICE`, `REPEAT`, `SLEEP_TIMER`.

## Intent và Effect (cụm `ReadAloud`)

| Intent | Xử lý | State / Effect |
|---|---|---|
| `ReadAloud.Start` (nút "Đọc to") | Nguồn giọng theo loại bài: kinh, chú dùng audio đọc sẵn, văn khấn dùng giọng máy (PRD F28); có `ActiveReadAloud` của bài này thì tiếp đúng chỗ, không thì đọc từ câu đầu khung nhìn | `isActive`, `isPlaying`, `highlight`, `voice`, `repeat` |
| `ReadAloud.TogglePlay` / `ReadAloud.Pause` ("Dừng" ở 12.4) | Dừng / tiếp bộ đọc hoặc trình phát | `isPlaying`; dừng thì `restSecondsLeft = null` |
| `ReadAloud.PreviousParagraph` / `ReadAloud.NextParagraph` | Đọc từ đầu đoạn trước / sau | `highlight`, `paragraphIndex` |
| `ReadAloud.ShowSheet(value)` / `ReadAloud.DismissSheet` | | `sheet` |
| `ReadAloud.SelectVoice(id)` | Giọng chưa tải thì tải, xong thì chọn; mất mạng: Effect `ShowMessage(voice_download_failed)`; áp từ câu kế (flow-12 quyết định 6, 8) | `voice` |
| `ReadAloud.ChangeSpeed(step)` | Ghi `ReadAloudPrefs`; áp từ câu kế | `speedStep` |
| `ReadAloud.ChangeRepeat(config)` | Ghi `ReadAloudPrefs`; áp từ biến kế; số biến mới không lớn hơn biến đang đọc thì dừng sau biến này (flow-12 quyết định 13) | `repeat` |
| `ReadAloud.SkipRest` ("Đọc ngay") | Bỏ phần nghỉ còn lại | `restSecondsLeft = null` |
| `ReadAloud.SetSleepTimer(minutes)` (`null` là không hẹn) | Hết giờ giữa biến thì đọc hết biến rồi dừng (tech-design mục 12) | `sleepTimerMinutes` |
| `ReadAloud.ReadAgain` | Từ đầu bài, cùng cấu hình (flow-12 quyết định 16) | `currentRepeat = 1`, `countedBeads = 0`, `isDone = false` |
| `ReadAloud.Finish` ("Xong" ở 12.5, chạm lại nút "Đọc to") | Dừng; có hạt thì ghi phiên chuỗi hạt; xoá `ActiveReadAloud` | `isActive = false` |
| `ReadAloud.OpenTtsSettings` | | Effect `OpenTtsSettings` |
| `ReadAloud.SpeechEvent(event)` (từ Manager: `RangeStarted`, `UtteranceDone`, `Interrupted`, `InterruptionEnded`) | `RepeatController` tính bước kế; hết biến thì cộng hạt (khi bật) và lưu `ActiveReadAloud` | `highlight`, `currentRepeat`, `repeatProgress`, `restSecondsLeft`, `countedBeads`, `isDone`, `doneMinutes`; Effect `AnnounceRepeat(current, total)` |

- `AnnounceRepeat` → Screen gửi thông báo trợ năng "Biến 4 / 7"; không thông báo từng câu (user-flow mục 12).
- `OpenTtsSettings` → Screen gọi hàm mới của `SystemSettingsManager` (câu hỏi mở).
- "Đọc bài kế" thay bài ở đỉnh back stack, không chồng thêm destination (flow-12 quyết định 23).
- Âm nền (12.6) là cụm của màn 9.1 (F11): `Ambient.Select(id)`, `Ambient.Preview(id)`, `Ambient.PickFile` (Effect mở bộ chọn tệp), `Ambient.FilePicked(uri, name)`, `Ambient.ChangeVolume(v)`, `Ambient.ToggleFadeOut`; ghi `MeditationPrefs`.

## Dữ liệu

- `RepeatController` (`core:domain`, thuần Kotlin, không I/O): giữ cấu hình và trạng thái (biến, phần, câu), nhận sự kiện của bộ đọc, trả bước kế (`ReadNext(sentence)`, `Rest(seconds)`, `PlayKhanh`, `RepeatCompleted(n)`, `Finished`). Bài có `SutraPart.role` `INTRO` / `REPEAT` / `OUTRO` (shared-data) thì đọc phần đầu một lần, lặp phần giữa, đọc phần cuối sau biến cuối; bài không đánh dấu thì lặp cả bài (tech-design mục 12).
- `ReadAloudPrefs` (bản 2): `voiceId`, `speedStep`, cấu hình lặp mặc định, `activeSession: ActiveReadAloud?` (`contentType`, `contentId`, cấu hình, `repeatIndex`, `partIndex`, `sentenceIndex`, `countedBeads`), cùng cách `MeditationPrefs.activeSession`. ViewModel lưu sau mỗi biến, nên gián đoạn hay mở lại app thì tiếp đúng biến (tech-design mục 12).
- Đếm vào chuỗi hạt. Tech-design mục 12 yêu cầu "cùng use case cộng hạt mà màn 7.7 dùng"; ở bản 1, bước cộng hạt nằm trong `MalaViewModel` (`Bead.Count` ghi `PracticePrefs`, F09). Đề xuất cho bản 2:
  - tách bước này thành `AddMalaBeadUseCase` ở `core:domain` (hạt +1, tròn vòng thì sang vòng mới, ghi `PracticePrefs.currentBead`, `currentRound`, `isMalaInProgress`); 7.7 và đọc to cùng gọi;
  - `MalaViewModel` đọc lại tiến độ từ `PracticePrefs` mỗi khi màn trở lại, để không ghi đè hạt do đọc to cộng;
  - kết thúc phiên đọc to có hạt thì ghi một phiên `RecordPracticeSessionUseCase` loại `MALA` với số hạt đã cộng, số phút 0 (thời gian đọc không tính là lần hạt), để số hạt hôm nay (`PracticeStats`) tăng đúng.
- Nội dung: audio đọc sẵn theo giọng cho kinh, chú, tải một lần, dùng chung kho với F13, F14 (PRD F28).
- Âm nền: `MeditationPrefs` thêm `ambientSoundId` (`silence` / `rain` / `stream` / `wind_chime` / `temple` / `file`), `ambientFileUri`, `ambientFileName`, `ambientVolume`, `isAmbientFadeOut` (bản 2).

## Điều hướng

Không thêm destination: đọc to là trạng thái của `ReaderDestination` / `PrayerDestination`; 12.2, 12.3, hẹn giờ tắt là sheet; 12.6 là sheet của 9.1.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Giọng máy (văn khấn) | `TextToSpeech`: `setSpeechRate`, `setVoice`; `onRangeStart` (API 26) để tô câu; `playSilentUtterance` cho khoảng nghỉ; `onDone` để đếm biến | `AVSpeechSynthesizer`: `rate`, `voice` trên `AVSpeechUtterance`; `willSpeakRangeOfSpeechString` để tô câu; `postUtteranceDelay` cho khoảng nghỉ; `didFinish` để đếm biến |
| Audio đọc sẵn (kinh, chú) | Trình phát của F14 (Media3) xếp tệp của biến và một đoạn im lặng vào hàng đợi | Trình phát của F14, phiên `playback` |
| Phát nền khi khoá máy (F14) | Media3 `MediaSessionService`, foreground service loại `mediaPlayback` | Phiên `playback`, background mode Audio; chỉ phát nền khi đang thật sự phát (App Review Guideline 2.5.4) |
| Cuộc gọi | Dừng; hết cuộc gọi thì tiếp tục được (PRD F28) | Như Android |
| Chọn tệp âm nền | `ACTION_OPEN_DOCUMENT` | `UIDocumentPickerViewController` |

Nguồn: tech-design mục 12.

## Đo lường

PRD mục 13 chưa có event cho đọc to. Đề xuất, chưa gửi cho tới khi Khang chốt:

| Event | Khi | Thuộc tính |
|---|---|---|
| `read_aloud_start` | Bắt đầu đọc to | `content_type`, `voice_source` (`prerecorded` / `device`), `repeat_count` (∞ là `0`) |
| `read_aloud_complete` | Đủ số biến | `content_type`, `repeats`, `is_mala_counted` |

## Tiêu chí chấp nhận (PRD F28)

1. Câu được tô không lệch quá một câu so với tiếng.
2. Số biến đếm đúng kể cả khi tạm dừng, có cuộc gọi hay mở lại app; khoảng nghỉ lệch không quá 0,5 giây; bật đếm vào chuỗi hạt thì mỗi biến cộng đúng 1 hạt.
3. Mọi bài trong danh mục bản 1 đọc đúng dấu, đội nội dung đã nghe soát.
4. Có cuộc gọi thì dừng, xong thì tiếp tục được.

## Kế hoạch dựng (bản 2)

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `RepeatController`, `ReadAloudPrefs` (`ActiveReadAloud`) | `core:domain`, `core:datastore` | F28-1 … F28-4 | `/code-review`, `/simplify` |
| 2 | `AddMalaBeadUseCase` tách từ 7.7; ghi phiên `MALA` khi kết thúc | F09 | F28-5; chạy lại F09-7 … F09-10 | `/code-review`, `/simplify`; tuỳ chọn ANR (ghi DataStore sau mỗi hạt) |
| 3 | `SpeechManager` Android / iOS; nhánh audio đọc sẵn trên `PlaybackManager` (F14) | F14 | F28-9, F28-10 | `/code-review`, `/simplify`; tuỳ chọn ANR (bộ đọc, phiên âm thanh, phát nền) |
| 4 | `AppReadAloudBar`, `AppVoiceSheet`, `AppRepeatSheet`, `AppSoundOptionRow`; 12.1–12.5 trên `ReaderScreen` / `PrayerScreen` | 1–3 | F28-6 … F28-8 | `/code-review`, `/simplify`; tuỳ chọn perf (tô câu, tự cuộn, vòng đếm ngược) |
| 5 | Âm nền khi thiền (12.6, hàng "Âm nền" trên 9.1) | 3, F11 | F28-11, F28-12 | `/code-review`, `/simplify`; tuỳ chọn ANR (phát nền, đọc tệp), perf (khi đổi 9.1) |

## Test (bản 2)

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F28-1 | `Unit` | `RepeatController`: 7 biến, "Phần chính", bài có `INTRO` / `REPEAT` / `OUTRO` | Phần đầu một lần trước biến 1, phần cuối sau biến 7; `RepeatCompleted` đủ 7 lần |
| F28-2 | `Unit` | Gián đoạn ở biến 4 câu 3; khôi phục từ `ActiveReadAloud` | Tiếp từ biến 4 câu 3, không đếm lại biến 1–3 |
| F28-3 | `Unit` | Hẹn giờ hết giữa biến 5; chọn ∞ | Đọc hết biến 5 rồi `Finished`; ∞ không có tổng, đếm tăng tới khi dừng |
| F28-4 | `Unit` | Đang biến 3: đổi 7 → 3; đổi 7 → 21; nghỉ "Không" và bật khánh | Dừng sau biến 3; đọc tới biến 21; khánh xong mới đọc biến kế, không có `Rest` |
| F28-5 | `Unit` | Chuỗi dở hạt 106 / 108, đọc 3 biến có đếm vào chuỗi hạt, rồi kết thúc | Hạt 107, 108 (tròn vòng), vòng 2 hạt 1; một phiên `MALA` 3 hạt |
| F28-6 | `UI JVM` (`SpeechManager` giả) | 3 biến, nghỉ 2 giây, đếm vào chuỗi hạt; "Đọc ngay" ở lần nghỉ thứ hai | 12.4 giữa các biến với "+1 hạt", "+2 hạt"; lần nghỉ thứ hai bị bỏ; 12.5 "Đã đủ 3 biến". iOS: `iOS · sim` |
| F28-7 | `UI JVM` (semantics) | Sang biến mới | Một thông báo trợ năng "Biến 2 / 3", không thông báo từng câu. TalkBack, VoiceOver: `Máy thật` |
| F28-8 | `Preview` | 12.1–12.6 sáng, tối, `fontScale = 2f`, 320 dp | Bản sáng 360 dp khớp ảnh `12.0x_*.png` ±1 dp |
| F28-9 | `Máy thật` | Tô câu so với tiếng trên Android và iPhone, cả giọng máy và audio đọc sẵn | Lệch không quá một câu |
| F28-10 | `Máy thật` | Cuộc gọi khi đang đọc; khoảng nghỉ đo bằng ghi âm | Dừng, hết cuộc gọi tiếp được; lệch ≤ 0,5 giây |
| F28-11 | `Máy thật` | Âm nền + khoá máy 20 phút | Âm nền chạy suốt buổi, nhỏ dần trong 10 giây cuối, chuông kết thúc kêu |
| F28-12 | `Máy ảo · drive` | Chọn tệp âm nền qua bộ chọn của hệ thống (tệp mẫu đẩy sẵn vào máy ảo); tắt app rồi mở lại | Vẫn phát được tệp đã chọn |

## Câu hỏi mở

- Nguồn giọng đọc sẵn (FPT.AI hay thu âm người thật), điều khoản dùng lại audio, chi phí (PRD mục 17 việc 12; tech-design mục 12).
- Audio đọc sẵn cần mốc thời gian từng câu để tô câu và biết lúc xong biến; tech-design mục 12 chưa nêu. Đề xuất của người viết: sinh audio theo từng câu (mỗi câu một tệp, hoặc một tệp kèm bảng mốc thời gian).
- "Mở cài đặt giọng đọc của máy" (PRD F28): khi làm bản 2, đọc tài liệu Android, iOS xem mở thẳng được tới đâu, rồi thêm hàm vào `SystemSettingsManager`.
- Văn khấn chưa có trường đánh dấu phần (shared-data chỉ có `SutraPart.role` cho kinh), nên văn khấn lặp cả bài; danh sách bài có đánh dấu do đội nội dung lập (PRD mục 9.4).
- Hai event đề xuất ở mục "Đo lường".
