# Kiến trúc dùng chung, điều hướng và kế hoạch dựng

Tài liệu "sẵn sàng để code", chưa hiện thực. Bám [`tech-design.md`](../tech-design.md) mục 3–8, 16–17 và `.claude/rules/`. Chỗ tech-design chưa phủ thì suy theo đúng convention đã có và ghi ở mục "Quyết định" cuối file.

## 1. Gói và module

- Gói gốc `com.decoutkhanqindev.hoadang` (đã chốt, tech-design mục 18 việc 9). Gói của module = gói gốc + đường dẫn module (`…hoadang.core.calendar`, `…hoadang.feature.today`), theo `.claude/rules/conventions.md`.
- Cây module như tech-design mục 3.2. Tên feature chốt theo bảng dưới (tech-design mục 3.3 cho phép chốt lúc khởi tạo).

| Module | Màn (mã trong `design/user-flow.md`) | PRD |
|---|---|---|
| `feature:onboarding` | 1.1–1.6 | 6.3 |
| `feature:today` | 2.1–2.8 | F01 |
| `feature:calendar` | 3.1–3.7, 4.1–4.12 | F02, F04 |
| `feature:occasion` | 5.1–5.3, 10.4 | F05 (cài đặt nhắc dịp lễ), F06 |
| `feature:prayer` | 5.4–5.9, 6.1–6.7; bản 2: 12.1–12.5 | F07, F08; F28 |
| `feature:practice` | 7.1–7.11 | F09 |
| `feature:sutra` | 8.1–8.4 | F10 |
| `feature:meditation` | 9.1–9.10; bản 2: 12.6 | F11 |
| `feature:settings` | 10.1–10.3, 10.5–10.9, 11.1 | 6.5, F12, F03 (tuỳ chỉnh widget) |
| `androidApp` / `iosApp` | 9.11, 11.2–11.4 (giao diện của máy: thông báo, widget) | F03, F05 |

`feature:occasion` giữ 10.4 (nhắc dịp lễ) vì tech-design mục 3.3 xếp F05 phần cài đặt nhắc vào module này; Cài đặt (10.3) mở 10.4 bằng destination.

## 2. Destination (`core:navigation`)

Mọi destination là `@Serializable` trong `sealed interface AppDestination : NavKey` (rule `navigation.md`). Không tham số là `data object`, có tham số là `data class` với field primitive. Trạng thái của cùng một màn (vd 2.2 cuộn, 7.9 tạm dừng) không phải destination riêng; sheet, hộp xác nhận là field `showXxx` trong State (rule MVI).

### 2.1 Back stack gốc (`AppNavDisplay`, ở `shared`)

| Destination | Tham số | Màn | Ghi chú |
|---|---|---|---|
| `SplashDestination` | | 1.1 | Màn mở app (Compose) nối tiếp màn chờ của hệ thống |
| `OnboardingDestination` | | 1.2–1.6 | Chứa `OnboardingNavDisplay` (back stack riêng, rule `navigation.md`) |
| `MainDestination` | `initialTab: String = "TODAY"` | Thanh tab | Chứa `MainNavDisplay` (mục 2.2); `initialTab` là tên `MainTabValue`, dùng khi mở từ thông báo, widget (mục 2.3) |
| `DayDetailDestination` | `dateIso: String` | 2.5 | `yyyy-MM-dd` |
| `DateConverterDestination` | `direction: String = "solar"` | 3.4–3.6 | `"solar"` (dương → âm) hoặc `"lunar"` |
| `HolidaysDestination` | | 3.7 | |
| `DeceasedFormDestination` | `deceasedId: Long? = null`, `lunarDay: Int? = null`, `lunarMonth: Int? = null`, `lunarYear: Int? = null`, `isLeapMonth: Boolean = false` | 4.4, 4.10 | Sửa khi có `deceasedId`; tạo mới có thể điền sẵn ngày âm từ 3.5 |
| `MemorialDestination` | `deceasedId: Long` | 4.7 | |
| `EventFormDestination` | `eventId: Long? = null`, `dateIso: String? = null` | 4.8 | Điền sẵn ngày từ 3.4 |
| `PortraitCropDestination` | `sourcePath: String`, `deceasedId: Long? = null` | 4.11 | `sourcePath`: tệp tạm do `PortraitManager` chép từ bộ chọn ảnh; kết quả (đường dẫn ảnh đã cắt) trả về form qua `ResultEventBus` (mục 2.4) |
| `FestivalDestination` | `occasionId: String` | 5.2, 5.3 | |
| `PrayerSearchDestination` | | 5.5, 5.6 | |
| `PrayerCategoryDestination` | `categoryId: String` | 5.7 | |
| `PrayerDestination` | `prayerId: String`, `dateIso: String? = null`, `deceasedId: Long? = null`, `source: String = "category"` | 5.8, 5.9 | Ngày và người đã khuất dùng để điền sẵn; `source` cho event `prayer_view` (`festival`, `memorial`, `category`, `search`, `favorite`, `recent`, `today`, `notification`) |
| `ReaderDestination` | `contentType: String`, `contentId: String` | 6.1–6.7; 12.x | `contentType`: `"sutra"`; văn khấn đọc ở 5.8 |
| `InstrumentDestination` | | 7.2–7.6 | |
| `MalaDestination` | | 7.7–7.9 | |
| `SutrasDestination` | | 8.1 | Mở từ Tu tập và từ nút "Tụng kinh" trên thông báo |
| `SutraListDestination` | `categoryId: String` | 8.2 | |
| `SutraDestination` | `sutraId: String` | 8.3 | |
| `SutraSearchDestination` | | 8.4 | |
| `MeditationSetupDestination` | | 9.1 | |
| `MeditationPrepareDestination` | | 9.4 | Cấu hình buổi đọc từ `MeditationPrefs` |
| `MeditationDestination` | | 9.5, 9.6 | |
| `MeditationDoneDestination` | `actualMinutes: Int` | 9.8 | |
| `MindfulnessBellDestination` | | 9.9 | |
| `ExactAlarmDestination` | | 9.10 | Chỉ Android |
| `SettingsDestination` | | 10.1 | |
| `DisplaySettingsDestination` | | 10.2 | |
| `NotificationSettingsDestination` | | 10.3 | |
| `FestivalRemindersDestination` | | 10.4 | |
| `DevoteeInfoDestination` | | 10.5 | |
| `BackupDestination` | | 10.6 | |
| `ContentInfoDestination` | | 10.8 | |
| `AboutDestination` | | 10.9 | |
| `WidgetSettingsDestination` | | 11.1 | |

### 2.2 Back stack tab (`MainNavDisplay`, ở `shared`)

Theo `MainNavDisplay` của Aodamn: `Scaffold` có `AppBottomBar` ở `bottomBar`, `NavDisplay` của back stack tab ở nội dung, không ViewModel; mỗi tab là Screen đủ bộ; tab mở màn chi tiết bằng `navigateTo(dest)` vào back stack gốc (nên màn chi tiết che thanh tab, như Aodamn đẩy `IapDestination`).

| `MainTabValue` | Destination | Mục trên thanh tab | Màn |
|---|---|---|---|
| `TODAY` | `TodayDestination` | Hôm nay | 2.1–2.3, 2.8 |
| `CALENDAR` | `CalendarDestination` | Lịch | 3.1–3.2 |
| `MEMORIALS` | `MemorialsDestination` | Lịch | 4.1–4.2 |
| `FESTIVALS` | `FestivalsDestination` | Lễ Việt | 5.1 |
| `PRAYERS` | `PrayersDestination` | Lễ Việt | 5.4 |
| `PRACTICE` | `PracticeDestination` | Tu tập | 7.1 |

- Đổi tab bằng `selectTab(tab)` port nguyên từ Aodamn: tab đang mở thì không làm gì; tab khác thì `navigateTo(TODAY)` rồi `navigateTo(tab.destination)`. Back stack tab luôn là `[Today]` hoặc `[Today, tab]`, nên Back ở tab khác về Hôm nay; Back ở Hôm nay thoát app (Android).
- Nút chuyển trên cùng của Lịch (Lịch tháng / Ngày giỗ & sự kiện) và Lễ Việt (Dịp lễ / Văn khấn) gọi `selectTab` với giá trị tương ứng; thanh tab tô cùng một mục cho hai giá trị. Chạm mục "Lịch" trên thanh tab mở `CALENDAR`, "Lễ Việt" mở `FESTIVALS`.
- Như Aodamn, rời một tab thì màn của tab đó mất state (vd tháng đang xem về tháng hiện tại khi quay lại).
- Chọn lại tab đang mở: màn gốc cuộn lên đầu (Effect của màn), không tạo màn mới.
- Bản 2 thêm `LISTEN` (F13, F14), không đổi cấu trúc.

### 2.3 Mở app từ thông báo, widget (`LaunchTarget`)

Nền tảng đổi Intent extra (Android) / URL, payload thông báo (iOS) thành `LaunchTarget`, truyền vào `App(launchTarget)`; chỉ `shared` đẩy destination (rule `navigation.md`). Bảng theo user-flow mục "Điểm vào từ ngoài app".

| Nguồn | `LaunchTarget` | Back stack sau khi mở |
|---|---|---|
| Widget ngày nhỏ, ngày ngang, màn hình khoá | `Today` | `[Main]`, tab `TODAY` |
| Widget tháng | `Calendar` | `[Main]`, tab `CALENDAR` |
| Widget đếm ngược giỗ | `Memorial(deceasedId)` | `[Main, Memorial]` |
| Widget đếm ngược dịp lễ | `Festival(occasionId)` | `[Main, Festival]`, tab `FESTIVALS` |
| Thông báo mùng 1, rằm | `Prayer(prayerId, dateIso)` | `[Main, Prayer]` |
| Nút "Tụng kinh" trên thông báo | `Sutras` | `[Main, Sutras]` |
| Thông báo dịp lễ | `Festival(occasionId)` | `[Main, Festival]`, tab `FESTIVALS` |
| Thông báo giỗ | `Memorial(deceasedId)` | `[Main, Memorial]`, tab `MEMORIALS` |
| Thông báo chuông chánh niệm | `MindfulnessBell` | `[Main, MindfulnessBell]`, tab `PRACTICE` |

- Lần đầu mở app chưa xong onboarding: bỏ `LaunchTarget`, vào onboarding (không có thông báo nào trước onboarding).
- Đích không còn (người đã khuất bị xoá, dịp lễ không có trong gói nội dung): mở tab gốc tương ứng và toast "Mục này không còn".
- `app_open` gửi `source` = `icon` / `widget` / `notification` (PRD mục 13).

### 2.4 Trả kết quả giữa màn (`ResultEventBus`)

- Navigation 3 từ bản 1.2.0 có `ResultEventBus` để trả kết quả từ một destination ([Android, Return results](https://developer.android.com/guide/navigation/navigation-3/return-results)). `navigation3-ui` 1.2.0 của JetBrains kéo theo `androidx.navigation3:navigation3-runtime` 1.2.0; mã nguồn bản này có `ResultEventBus`, `ResultEffect`, `ResultEventBusNavEntryDecorator` trong `commonMain` và có bản iOS, nên dùng chung được, không tự viết bus.
- Một bus cho cả app: `AppNavDisplay` tạo `rememberResultEventBus()`, truyền cùng bus đó vào `rememberResultEventBusNavEntryDecorator(bus)` của `AppNavDisplay` và `MainNavDisplay`. Nếu `MainNavDisplay` tạo bus riêng thì màn tab sẽ không nhận được kết quả gửi từ màn ở back stack gốc.
- Kết quả là sự kiện một lần (`ResultEffect<T>`), kênh có bộ đệm: gửi trước khi màn nhận kịp hiện thì vẫn tới khi màn đó bắt đầu thu. Không sống qua process death (tài liệu của Android ghi rõ), nên chỉ dùng cho việc ngắn: ảnh vừa cắt, yêu cầu xoá kèm Hoàn tác.
- Theo tài liệu: Screen không đọc `LocalResultEventBus` trong UI, mà mở callback; `entry<…>` gửi kết quả rồi điều hướng. Bên nhận đặt `ResultEffect` ở Screen, chuyển thành Intent cho ViewModel.

| Kết quả | Gửi từ | Nhận ở | Dùng cho |
|---|---|---|---|
| `PortraitCropped(tmpPath)` | 4.11 | `DeceasedFormScreen` | Ảnh vừa cắt (luồng 4) |
| `DeceasedDeleteRequested(deceasedId)` | 4.7 (sau khi xác nhận 4.9) | `MemorialsScreen` | 4.1 xoá và hiện toast Hoàn tác (luồng 4) |
| `EventDeleteRequested(eventId)` | 4.8 (sửa, sau khi xác nhận) | `MemorialsScreen` | Như trên cho sự kiện |

## 3. Koin

Mỗi module một `xxxModule` (rule `conventions.md`), gom ở `initKoin()` của `shared`; `platformModule` riêng cho androidMain / iosMain (tech-design mục 7, rule `architecture.md`).

| Module Koin | Nội dung |
|---|---|
| `commonModule` | Không có (Kotlin thuần) |
| `databaseModule` | Database Room, các DAO |
| `datastoreModule` | `DataStoreManager` (`single`, một instance) |
| `contentModule` | Bộ đọc gói nội dung, chỉ mục tìm |
| `dataModule` | `single<XxxRepository> { XxxRepositoryImpl(…) }`, mapper |
| `domainModule` (ở `shared`) | `factory { XxxUseCase(…) }`; `core:domain` không dùng Koin (rule `architecture.md`, tech-design mục 18 việc 12) |
| `platformModule` (androidMain / iosMain) | `single<XxxManager> { AndroidXxxManager(…) }` / `IosXxxManager` |
| `featureXxxModule` | `viewModel { XxxViewModel(…) }` |

## 4. Manager

Hạ tầng app-shell đi qua `XxxManager` inject thẳng nơi dùng (rule `architecture.md`). Manager cần API của nền tảng là `interface` ở commonMain + bản `Android…` / `Ios…`. Hợp đồng chi tiết: [`shared-platform.md`](shared-platform.md).

| Manager | Module | Dùng ở |
|---|---|---|
| `DataStoreManager` | `core:datastore` | Mọi cài đặt (`XxxPrefs`); chỉ Impl của `XxxSettingsRepository` ở `core:data` và `shared` dùng |
| `HapticManager` | `core:platform` | Token `haptic.*` |
| `MotionManager` | `core:platform` | Mức chuyển động (Đầy đủ / Giảm / Tối thiểu) |
| `SoundManager` | `core:platform` | Tiếng pháp khí, chuông |
| `ReminderManager` | `core:platform` | Đặt, huỷ thông báo nhắc (mùng 1, rằm, dịp lễ, giỗ) theo kế hoạch của `ReminderPlanner` (`core:domain`) |
| `BellManager` | `core:platform` | Chuông chánh niệm, chuông giữa buổi thiền (báo thức chính xác trên Android) |
| `PermissionManager` | `core:platform` | Quyền thông báo, quyền báo thức chính xác |
| `SystemSettingsManager` | `core:platform` | Mở cài đặt thông báo / báo thức / giọng đọc của máy |
| `ShareManager` | `core:platform` | Chia sẻ ảnh, chữ; lưu ảnh |
| `ScreenAwakeManager` | `core:platform` | Giữ màn hình sáng |
| `WidgetManager` | `core:platform` | Làm mới widget, ghi ảnh chụp dữ liệu cho widget |
| `PortraitManager` | `core:platform` | Chọn ảnh, ghi ảnh đã cắt (tech-design mục 13.3) |
| `FileTransferManager` | `core:platform` | Chọn nơi lưu / chọn tệp sao lưu (F12) |
| `SpeechManager`, `PlaybackManager` | `core:platform` | Bản 2 (F28, F14) |

## 5. Thứ tự dựng (kế hoạch)

Mỗi bước có đặc tả riêng; bước sau dựa trên bước trước. Bước có cùng số chạy song song được vì không đụng cùng file.

| Bước | Việc | Đặc tả | Phụ thuộc | Xong khi |
|---|---|---|---|---|
| 0 | Chốt tech-design mục 18 việc 1, 2, 3, 4, 5, 6, 9 | | | Đã chốt 28/11/2026 ([build-plan](../../plans/build-plan.md) mục 10) |
| 1 | Khung Gradle, `build-logic`, module rỗng, `androidApp`, `iosApp` (tech-design mục 17 bước 2) | Mục 6 dưới | 0 | `:androidApp:assembleDebug` pass; `iosApp` và lệnh compile iOS ở mốc M-iOS (build-plan, README quyết định 12) |
| 2a | `core:common`, `core:ui`, `core:navigation` (port Aodamn, tech-design mục 16) | [`shared-common-ui.md`](shared-common-ui.md) | 1 | Test `core:common` pass |
| 2b | `core:calendar` + bộ test 1900–2100 | [`shared-calendar.md`](shared-calendar.md) | 1 | Test so fixture: khớp mọi tháng trừ 31 tháng lệch đã liệt kê |
| 2c | `core:designsystem`: theme, component, motion | [`shared-designsystem.md`](shared-designsystem.md) | 1 | Preview mọi component, so ảnh với bản vẽ |
| 3 | `core:domain`, `core:database`, `core:datastore`, `core:content`, `core:data` | [`shared-data.md`](shared-data.md) | 2a, 2b | Test UseCase, mapper, Prefs, migration pass |
| 4 | `core:platform`: Manager và bản cài đặt hai nền tảng | [`shared-platform.md`](shared-platform.md) | 2a, 3 | Spike Android của tech-design mục 17 bước 4 xong trước luồng cần nó (build-plan M4); spike iOS ở M-iOS |
| 5 | `shared`: `App()`, `AppNavDisplay`, `MainNavDisplay`, `OnboardingNavDisplay`, `initKoin()` | Mục 2, 3 | 2–4 | Mở được mọi tab với màn rỗng |
| 6 | Feature theo luồng: 2 → 3 → 4 → 5 → 6 → 7 → 8 → 9 → 10 → 1 → 11 | `flow-*.md` + `features/F*.md` | 5 | Tiêu chí chấp nhận của từng spec tính năng |

Luồng 1 (lần đầu mở app) làm sau luồng 10 vì dùng lại cài đặt cỡ chữ, nhắc và widget; luồng 11 (widget, thông báo của máy) cuối cùng vì cần mọi dữ liệu.

Kế hoạch thực thi chi tiết (mốc, làn song song, Android / iOS, test và review xen vào, người làm): [`plans/build-plan.md`](../../plans/build-plan.md), chờ Khang duyệt.

## 6. Khung Gradle (bước 1)

Theo tech-design mục 2–3 và rule `dependencies.md`:

- `settings.gradle.kts`: `includeBuild("build-logic")`, khai mọi module ở mục 1; version catalog `gradle/libs.versions.toml`.
- Convention plugin trong `build-logic` (cấu hình chung chỉ khai ở đây):
  - `hoadang.kmp.library`: Kotlin Multiplatform + `com.android.kotlin.multiplatform.library` (khối `android { }`), target `iosArm64`, `iosSimulatorArm64`, JVM 17, compileSdk / minSdk theo catalog;
  - `hoadang.kmp.compose`: thêm Compose Multiplatform + compose compiler + `components.resources`, bật `androidResources.enable = true` để `composeResources` vào APK và test Robolectric đọc được (M2c-2, shared-designsystem quyết định 12);
  - `hoadang.kmp.feature`: compose + phụ thuộc chuẩn của feature (`core:domain`, `core:ui`, `core:designsystem`, `core:navigation`, `core:common`, Koin compose viewmodel);
  - `hoadang.android.application`: cho `androidApp`.
- `shared` xuất framework iOS (`baseName = "Shared"`, static); chỉ `shared` xuất framework (rule `dependencies.md`).
- Room 3 cần KSP cho `kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64` ở `core:database`.
- Lệnh kiểm theo `CLAUDE.md`: `:androidApp:compileDebugKotlin`, `:androidApp:compileReleaseKotlin`, `:shared:compileKotlinIosSimulatorArm64`, `bash tools/check-rules.sh`.

## 7. Rủi ro và spike

| Rủi ro | Ảnh hưởng | Giảm thiểu |
|---|---|---|
| Máy dựng tài liệu không có Xcode | Không kiểm được phần iOS ở đây | Khang hoãn iOS (README quyết định 12): Android làm trọn trước; code iOS viết sau rồi build khi có Mac có Xcode (build-plan M-iOS) |
| Navigation 3 trên iOS (`SavedStateConfiguration`, cử chỉ vuốt back) | Màn không lưu state, back không đúng | Spike ở tech-design mục 17 bước 4 trước bước 5 |
| Ngân sách 64 thông báo hẹn giờ trên iOS | Nhắc xa bị rơi | `ReminderPlanner` xếp ưu tiên và chỉ đặt 64 cái gần nhất (shared-data mục nhắc) |
| Báo thức chính xác Android (quyền, nhà sản xuất chặn chạy nền) | Chuông kêu trễ | Màn 9.10, thẻ cảnh báo ở 9.9; kiểm trên HyperOS, ColorOS, One UI |
| Độ trễ âm thanh gõ mõ | Cảm giác trễ | Nạp sẵn `SoundPool` / `AVAudioPlayer`; đo trên máy tầm trung (mục tiêu ≤ 50 ms) |
| Room 3 với driver đóng gói trên iOS | Lỗi build hoặc lỗi chạy | Spike riêng |
| Kính mờ (Haze) trên máy yếu | Giật | Giới hạn 3 lớp làm mờ (motion-spec mục 4) |
| Quy tắc tôn giáo (giỗ đầu / giỗ hết, tháng nhuận, ngày 30) chưa chốt | Tính sai ngày giỗ | Đội nội dung chốt PRD mục 9.4 trước luồng 4 |
| Kịch bản UI chung (`commonTest`) chạy qua `androidHostTest` + Robolectric chưa được JetBrains xác nhận | Phải viết hai bản test UI | Spike cùng đợt tech-design mục 17 bước 4; không được thì bản Android viết thẳng ở `androidHostTest` ([test-plan](test-plan.md) mục 3) |
| Robolectric 4.18.1 và target 37 | Test JVM không chạy ở mức SDK của app | Chạy ở mức SDK cao nhất Robolectric hỗ trợ (`robolectric.properties`), kiểm trong spike |

## 8. Quyết định

| # | Chỗ chưa phủ | Quyết định | Lý do |
|---|---|---|---|
| 1 | Tên module feature (tech-design mục 3.3 cho chốt lúc khởi tạo) | Theo bảng mục 1 | Theo nhóm PRD đã có ở tech-design mục 3.3 |
| 2 | Màn chi tiết đẩy vào back stack nào | Back stack gốc (che thanh tab), như `MainNavDisplay` của Aodamn đẩy `IapDestination` vào back stack gốc | Giữ đúng pattern của Aodamn |
| 3 | Hai màn chung một tab (Lịch, Lễ Việt) | Hai giá trị `MainTabValue` chung một mục trên thanh tab, đổi bằng `selectTab` | Giữ đúng `selectTab` của Aodamn; mỗi màn đủ bộ MVI riêng, không gộp hai ViewModel |
| 4 | Composable dùng ở nhiều màn (tờ lịch 2.1 / 2.6, thẻ giỗ 3.2 / 4.1, chọn ngày âm 4.5, nhắc 4.6, cài đặt đọc 6.2) | Dùng ≥ 2 màn, kể cả cùng một feature, thì đưa về `core:designsystem` với tên `AppXxx`, nhận tham số thuần (chữ, số, ảnh), không nhận UiModel của feature; State và Intent vẫn ở từng màn | Rule `presentation-mvi.md`: "Màn khác không import từ `screens/<màn khác>/`… Dùng ≥ 2 màn → `core:designsystem`"; `conventions.md`: dùng ≥ 2 nơi thì đưa về module chung |
| 5 | API back | Chỉ `onBack` của `NavDisplay` (Navigation 3 tự nối back của hệ thống); không thêm `BackHandler`, `PredictiveBackHandler`, `navigation-event` | Một cách duy nhất, không thêm thư viện; back stack một phần tử thì `NavDisplay` nhả back cho hệ thống (thoát app). Spike iOS ở M-iOS kiểm lại cử chỉ vuốt |
| 6 | Khung tab không dùng `Scaffold` | `MainNavDisplay` là `Box`: `NavDisplay` của tab phủ cả màn, `AppBottomBar` (dải kính tràn viền) đè ở đáy và tự lo inset thanh điều hướng; nội dung cuộn xuống dưới thanh tab và bị làm mờ (nguồn làm mờ do từng màn gắn, shared-designsystem mục "Làm mờ"). Màn của tab cộng `LocalBottomBarInset` (`core:ui`, 68 dp + inset thanh điều hướng) vào đệm đáy của nội dung cuộn và toast (Khang chốt 30/11/2026; trước đó là `Column`, nội dung dừng trên thanh tab nên kính không có gì để làm mờ) | `shared` không có material3 (rule `navigation.md`) |
| 7 | Màn tạm M5 | 39 Screen tạm gọi `TemporaryScreen` (`core:ui`, có `// TODO:`), đúng chữ ký cuối (`backStack` + tham số của destination; tab Lịch, Ngày giỗ, Dịp lễ, Văn khấn thêm `onSelectTab`); `OnboardingScreen` tạm ghi `isOnboardingDone` rồi vào `Main` | Build-plan M5; `OnboardingNavDisplay` + 5 bước làm ở P6-3 bước 2 (M7); M8-2 xoá `TemporaryScreen` vì không còn màn tạm |
| 8 | `LaunchTarget` qua Intent | Extra `launch_target` là JSON của `LaunchTarget` (`LaunchTarget.encode()` / `decode()` ở `core:navigation`); Android đọc ở `App(intent)` (`shared/androidMain`), iOS nhận chuỗi ở `MainViewController(launchTarget)` | Một định dạng cho mọi nguồn (thông báo, widget); feature không đọc Intent |
| 9 | Ưu tiên lúc mở app | Chưa xong onboarding → onboarding; có buổi thiền đang chạy → `[Main(PRACTICE), Meditation]` (bỏ `LaunchTarget`); còn lại → back stack của `LaunchTarget` hoặc `[Main(TODAY)]` | Khang chốt 30/11/2026 |
| 10 | Đích của `LaunchTarget` không còn | Màn đích (`MemorialScreen`, `FestivalScreen`) tự kiểm, quay lại tab gốc và hiện toast "Mục này không còn" (M7); M5 chỉ dựng back stack | Khang chốt 30/11/2026; U11 phần "đích không còn" chuyển sang M7 |
| 11 | Koin trên Android | `initKoin(context)` ở `shared/androidMain` dựng `platformModule` bằng `Context` truyền tay; không dùng `koin-android` | Không thêm thư viện; `androidApp` chỉ gọi `initKoin(this)` và `App(intent)` |
