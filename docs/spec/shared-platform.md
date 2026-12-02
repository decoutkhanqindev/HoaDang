# `core:platform`: Manager theo nền tảng

Tài liệu "sẵn sàng để code", chưa hiện thực. Bám rule [`platform.md`](../../.claude/rules/platform.md) và [`architecture.md`](../../.claude/rules/architecture.md) mục Manager, tech-design mục 10–13, PRD mục 8 và 11.9.

## 1. Quy ước

- `interface XxxManager` ở commonMain; `AndroidXxxManager` ở androidMain, `IosXxxManager` ở iosMain; nối trong `platformModule` của Koin (không dùng `expect` / `actual` class).
- Koin `single`, tự tạo scope `SupervisorJob() + Dispatchers.IO / Default`, expose `StateFlow` nóng, tự xử lý lỗi (log + giá trị dự phòng), không trả `Result`, chỉ primitive / model nhỏ qua biên (rule `architecture.md`).
- Phần cần Activity / UIViewController (xin quyền, bộ chọn ảnh, chia sẻ) lấy qua cầu nối mà `MainActivity` / `MainViewController` gắn vào lúc tạo và gỡ lúc huỷ; không có cầu nối thì trả kết quả "không làm được" và log.

## 2. Hợp đồng

| Manager | Hàm / luồng | Android | iOS | Thiếu thì |
|---|---|---|---|---|
| `HapticManager` | `perform(token: HapticToken)`; `HapticToken` = `TICK`, `TOGGLE`, `CONFIRM`, `REJECT`, `THRESHOLD` (motion-spec mục 3) | `View.performHapticFeedback` với hằng số theo API level (View do `MainActivity` gắn) | `UIImpactFeedbackGenerator` / `UISelectionFeedbackGenerator` / `UINotificationFeedbackGenerator` | `DisplayPrefs.isHapticEnabled = false` hoặc máy tắt rung: không làm gì |
| `MotionManager` | `level: StateFlow<MotionLevel>` | `ANIMATOR_DURATION_SCALE = 0` → `MINIMAL`; Android 11, `isLowRamDevice`, `isPowerSaveMode` → `REDUCED` | `isReduceMotionEnabled` → `REDUCED`; `isLowPowerModeEnabled` → `REDUCED` | Mặc định `FULL` |
| `SoundManager` | `preload(ids)`, `play(id, volume)`, `stopAll()`, `setPlayInSilentMode(isEnabled)` | `SoundPool` nạp sẵn (tech-design mục 12) | `AVAudioPlayer.prepareToPlay`, phiên `mixWithOthers`; `playback` khi "Vẫn kêu khi gạt im lặng" | Tệp lỗi: bỏ qua tiếng, vẫn rung và hình |
| `ReminderManager` | `apply(plan: List<PlannedNotification>)` (đặt mới, huỷ cái không còn trong danh sách, giữ cái trùng `id`), `cancelAll()` | Báo thức không chính xác (`setAndAllowWhileIdle`), receiver dựng thông báo theo kênh: `moon_days`, `occasions`, `anniversaries`, `bells`; khởi động lại máy / đổi giờ → lên lịch lại (`RECEIVE_BOOT_COMPLETED`, `TIME_SET`, `TIMEZONE_CHANGED`) | `UNUserNotificationCenter` với `UNCalendarNotificationTrigger`; định danh = `id` | Chưa có quyền: không đặt; màn Hôm nay vẫn hiện thẻ sắp tới (PRD F04) |
| `BellManager` | `apply(plan: BellPlan)`, `scheduleSessionBells(endAt, intervalMinutes, soundIds)`, `cancelSessionBells()`, `setSessionScreenVisible(isVisible)` (màn thiền đang hiện thì thông báo của mốc không phát tiếng, app tự phát; flow-09 quyết định 5), `canScheduleExact: StateFlow<Boolean>` | Báo thức chính xác (`USE_EXACT_ALARM`, dự phòng `SCHEDULE_EXACT_ALARM`; tech-design mục 18 việc 6), âm thanh của thông báo (tech-design mục 10) | Thông báo lặp hằng ngày theo mốc (≤ 32), âm thanh < 30 giây | Không có báo thức chính xác: thẻ cảnh báo ở 9.9 và màn 9.10 (Android) |
| `PermissionManager` | `notification: StateFlow<PermissionStatus>`, `suspend requestNotification(): PermissionStatus`; `exactAlarm: StateFlow<Boolean>` | `POST_NOTIFICATIONS` từ Android 13 (máy cũ có sẵn); bộ khởi chạy `RequestPermission` do `MainActivity` đăng ký | `requestAuthorization` | Từ chối hai lần (Android không hỏi lại được): mở cài đặt thông báo của app |
| `SystemSettingsManager` | `openNotificationSettings()`, `openExactAlarmSettings()`, `openAppSettings()`, `openEmail(to, subject, body): Boolean`, `openUrl(url): Boolean` (6.6); bản 2: `openTtsSettings()` | Intent cài đặt tương ứng; `ACTION_SENDTO mailto:`, `ACTION_VIEW` | `UIApplication.openSettingsURLString`; `mailto:` / URL qua `UIApplication.open` | Không mở được (máy không có ứng dụng email): trả `false` |
| `ShareManager` | `shareImage(png: ByteArray, text)`, `shareText(text)`, `saveImage(png: ByteArray): Boolean` | Sharesheet; lưu bằng MediaStore (không cần quyền từ Android 10) | Share sheet; lưu vào Ảnh cần khai `NSPhotoLibraryAddUsageDescription` (thêm quyền phải hỏi trước, `CLAUDE.md`; tech-design mục 13.2) | Lưu lỗi: toast "Chưa lưu được ảnh" |
| `ScreenAwakeManager` | `setKeepAwake(owner: String, isEnabled)` | `Modifier.keepScreenOn()` / cờ cửa sổ | `isIdleTimerDisabled` | |
| `WidgetManager` | `refresh()`, `writeSnapshot(snapshot: WidgetSnapshot)`, `installedTypes(): Set<String>` | Glance `updateAll`; `AppWidgetManager` | Ghi JSON vào App Group, `WidgetCenter.reloadAllTimelines()` | |
| `PortraitManager` | `suspend pickImage(): String?` (đường dẫn tệp tạm của ảnh gốc), `suspend loadForCrop(path, maxEdgePx = 1600): ImageBitmap?`, `suspend saveCropped(sourcePath, crop: CropSpec): String?` (ghi `portraits/tmp/<ngẫu nhiên>.jpg`, trả đường dẫn tương đối), `suspend commit(tmpPath, deceasedId): String?` (đổi thành `portraits/<id>.jpg`), `suspend moveToTrash(relativePath): String?`, `suspend restoreFromTrash(trashPath, relativePath)`, `delete(relativePath)`, `suspend load(relativePath): ImageBitmap?`, `suspend cleanTemp()` (lúc mở app: xoá mọi tệp trong `portraits/tmp/`); `CropSpec(rotationQuarterTurns: Int, scale: Float, offsetX: Float, offsetY: Float)` tính trên ảnh đã nạp, khung vòm 4:5 | Photo Picker (`PickVisualMedia`, `ImageOnly`); JPEG 85, 960 × 1 200 | `PHPickerViewController` | Huỷ chọn: `null`, giữ ảnh cũ (tech-design mục 13.3) |
| `FileTransferManager` | `suspend saveBackup(bytes, suggestedName): Boolean`, `suspend pickBackup(): ByteArray?` | `CreateDocument` / `OpenDocument` (SAF) | `UIDocumentPickerViewController` | Huỷ: không đổi gì |
| Bản 2: `SpeechManager`, `PlaybackManager` | tech-design mục 12 | | | |

## 3. Quyền và khai báo (PRD mục 11.9)

| Quyền | Khi xin | Cho | Từ chối |
|---|---|---|---|
| Thông báo (Android 13+, iOS) | Sau màn giải thích 1.5 (lần đầu mở app), hoặc nút "Bật" ở 2.8 / 10.3 | Lên lịch nhắc ngay (`PlanRemindersUseCase`) | Hôm nay hiện thẻ 2.8; 10.3 hiện thẻ "Thông báo đang tắt trong cài đặt máy" + "Mở cài đặt" |
| Báo thức chính xác (Android) | Bật chuông chánh niệm (9.9) hoặc chuông giữa buổi thiền | Đặt chuông | Thẻ cảnh báo ở 9.9; màn 9.10 giải thích, "Mở cài đặt" |
| `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `INTERNET` (Android) | Khai trong manifest, không hỏi | | |
| Ghi ảnh (iOS, lưu ảnh tờ lịch) | Lần đầu bấm "Lưu ảnh" ở 2.6 / 2.7 | Lưu | Toast hướng dẫn mở cài đặt; vẫn chia sẻ được |
| Chọn ảnh người đã khuất | Không cần quyền (tech-design mục 13.3) | | |

## 4. Kế hoạch test

| # | Ca | Lớp | Kỳ vọng |
|---|---|---|---|
| P1 | `ReminderManager.apply` với danh sách mới có 1 thêm, 1 bỏ, 1 giữ | `Unit` (tách hàm thuần so khác danh sách) | Đặt 1, huỷ 1, không đụng cái giữ |
| P2 | Thông báo tới đúng giờ | `Máy thật`: Android HyperOS, ColorOS, One UI và iPhone, chạy 7 ngày (PRD mục 15) | ≥ 99% đúng ngày |
| P3 | Khởi động lại máy, đổi giờ, đổi múi giờ | `Máy ảo · drive`: khởi động lại, đổi múi giờ; `Máy thật`: đổi giờ, iOS | Lịch nhắc đặt lại đủ |
| P4 | iOS có 20 giỗ + chuông 30 phút | `Máy thật` (iPhone) | Không quá 64 yêu cầu chờ; giỗ gần nhất của mỗi người có mặt |
| P5 | Chuông chánh niệm khi màn tắt, Doze | `Máy thật` (Android, màn tắt, Doze) | Kêu đúng mốc, khoảng cách ≥ 15 phút |
| P6 | Từ chối quyền thông báo hai lần | `Máy ảo · drive` (Android 13+, công thức quyền ba nhánh của just-test); iOS: `iOS · XCUITest` | Nút "Bật" mở cài đặt thông báo của app |
| P7 | Gõ mõ 8 lần / giây | `Máy thật` (máy tầm trung) | Không mất tiếng, trễ ≤ 50 ms (tech-design mục 12) |
| P8 | Gạt im lặng (iOS) với "Vẫn kêu khi gạt im lặng" bật / tắt | `Máy thật` (iPhone) | Kêu / không kêu |
| P9 | `MotionManager` khi bật giảm chuyển động, tiết kiệm pin | `Máy ảo · drive` (Android: tiết kiệm pin, tắt hiệu ứng động bằng `adb shell settings`); iOS: `Máy thật` | `REDUCED`; tắt hiệu ứng động Android → `MINIMAL` |
| P10 | Chọn ảnh, huỷ chọn, ảnh HEIC, ảnh rất lớn | `Máy ảo · drive` (Android: `drive.py push` ảnh HEIC, ảnh rất lớn rồi chọn); iOS: `Máy thật` | Ảnh vào 4.11; huỷ giữ ảnh cũ; HEIC đọc được; không tràn bộ nhớ |
| P11 | Lưu ảnh tờ lịch | `Máy ảo · drive` (Android); iOS: `Máy thật` | Ảnh có trong thư viện; iOS từ chối quyền thì có hướng dẫn |
| P12 | Widget sau khi lưu ngày giỗ / qua nửa đêm | `Máy thật` | Widget cập nhật đúng ngày |

## 5. Quyết định

| # | Chỗ chưa phủ | Quyết định | Lý do |
|---|---|---|---|
| 1 | `MotionLevel` nằm ở đâu | Chuyển từ `core:designsystem` sang `core:common` (cùng chỗ `HapticToken`) | `core:platform` không phụ thuộc `core:designsystem`. Khang chốt 30/11/2026 |
| 2 | Chữ của thông báo | Compose resources ở `core:platform` (plugin Compose + `components-resources`, không có `@Composable`); `ReminderStrings.load()` đọc mẫu chữ, `contentOf(plan)` ghép chữ ở `commonMain` | Android và iOS dùng chung chữ. Khang chốt 30/11/2026 |
| 3 | Cầu nối với Activity | `AndroidActivityBridge` (View cho rung, `NotificationPermissionRequester` cho xin quyền, tín hiệu `onResume`); `MainActivity` gắn ở `onCreate`, gỡ ở `onDestroy` qua `AndroidEntryPoints` (`shared/androidMain`) | `androidApp` không phụ thuộc Koin; Manager không giữ Activity |
| 4 | `PermissionStatus` | `GRANTED` / `DENIED` (hỏi được) / `BLOCKED` (đã hỏi mà hệ thống không hiện hộp nữa, hoặc tắt trong cài đặt: mở cài đặt). Lần đã hỏi lưu ở SharedPreferences của `core:platform` | Android không báo thẳng "từ chối hai lần" |
| 5 | Đã đặt lời nhắc nào | Mỗi lời nhắc có dấu (`id` + giờ + chữ + kênh + đích) lưu ở SharedPreferences; chỉ coi là đã đặt khi còn `PendingIntent` (mất khi khởi động lại máy, force stop, cập nhật app) | Bắt được ở P3 trên AVD: khởi động lại xong không đặt lại lời nhắc nào |
| 6 | Chưa có quyền thông báo | `apply` huỷ hết, không đặt; khi quyền chuyển sang `GRANTED` (`PermissionManager.notification`), `ReminderManager` tự đặt lại | Mục 2 "Chưa có quyền: không đặt" |
| 7 | Lên lịch lại khi mở app | `MainActivity.onCreate` (chỉ lần tạo mới) → `AndroidEntryPoints.onAppOpened()`; không chạy lại khi xoay màn hình | Code review M4 |
| 8 | Đích khi chạm thông báo | Extra `notification_link` (`NotificationLink`: `prayer` / `festival` / `memorial` / `event` / `sutras`); `shared` đổi sang `LaunchTarget`. Sự kiện cá nhân mở `EventForm`. `MainActivity` `singleTop`, xử lý cả `onNewIntent` | `core:platform` không phụ thuộc `core:navigation`; chỉ `shared` đẩy destination (rule `navigation.md`) |
| 9 | Đích nhận từ ngoài app | Chỉ giữ `Memorial`, `Festival`, `Prayer`, `EventForm`, `Sutras`, `MindfulnessBell`; đích khác bị bỏ, chỉ mở tab | Skill `android-intent-security`: `MainActivity` export, extra là dữ liệu ngoài (vd chặn mở `PortraitCrop` với đường dẫn tệp riêng của app) |
| 10 | Kênh của sự kiện cá nhân | Chung kênh `anniversaries` ("Nhắc giỗ") | F05 chỉ có 3 kênh nhắc |
| 11 | `ScreenAwakeManager` trên Android | `View.keepScreenOn` của `decorView` (`MainActivity` gắn qua `AndroidActivityBridge`); giữ tập chủ (`owner`), còn chủ nào thì còn sáng; áp lại mỗi lần `onResume` (activity tạo lại). Scope `Dispatchers.Main.immediate` vì chỉ đổi cờ của View (khác mục Manager của rule `architecture.md`) | Không cần quyền `WAKE_LOCK`; nhiều màn cùng giữ (đọc, thiền) không tắt nhầm của nhau |
| 12 | `FileTransferManager` trên Android | `BackupFileRequester` do `MainActivity` cài: `CreateDocument("application/zip")`, `OpenDocument` nhận `application/zip`, `application/x-zip-compressed`, `application/octet-stream` (bên chia sẻ hay gán sai loại); đọc / ghi trên `Dispatchers.IO`; tệp lớn hơn 64 MB không đọc (trả `null`, log); ghi lỗi thì xoá tệp vừa tạo; không có bộ chọn tệp (`ActivityNotFoundException`) hay activity bị huỷ lúc đang chọn thì coi như huỷ | Spec chỉ có "Huỷ: không đổi gì"; giới hạn 64 MB chặn tràn bộ nhớ khi chọn nhầm tệp lớn (ảnh trong sao lưu ~200 KB mỗi người). Ghi lỗi và huỷ cùng trả `false` |
| 13 | Báo thức chính xác, chuông khi màn tắt (spike M4) | Khai `USE_EXACT_ALARM` + `SCHEDULE_EXACT_ALARM` (`maxSdkVersion="32"`); chuông khi màn tắt là thông báo hẹn giờ `setExactAndAllowWhileIdle`, âm thanh do kênh thông báo phát; không dùng foreground service trừ khi P5 trên máy thật cho thấy trễ | Kết quả và nguồn: `plans/spike-m4-android.md`. Khang duyệt 02/12/2026 |
