# Review kiến trúc, 01/12/2026

Máy văn phòng, sau khi nhận gói 004 (code ở `33b1459`, SE-4). Đọc code và Gradle thật, chạy `tools/check-rules.sh` (47 rule, 0 vi phạm). Chưa chạy app iOS để xác nhận mục 1.1; các mục khác lấy từ code.

## 1. Vấn đề, xếp theo mức

### 1.1 Cao: màn Hôm nay crash trên iOS

- `TodayScreen` inject `SystemSettingsManager` không điều kiện ([TodayScreen.kt:54](../feature/today/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/feature/today/presentation/screens/today/TodayScreen.kt)).
- Module Koin của iOS không có binding này, và `core:platform` chưa có `IosSystemSettingsManager` ([MainViewController.kt:37–54](../shared/src/iosMain/kotlin/com/decoutkhanqindev/hoadang/shared/MainViewController.kt)). Android có ([AndroidApp.kt:60](../shared/src/androidMain/kotlin/com/decoutkhanqindev/hoadang/shared/AndroidApp.kt)).
- Hệ quả: mở app trên iOS, qua màn chờ vào Hôm nay thì `koinInject` ném lỗi không tìm thấy định nghĩa. Lỗi này lọt vì từ gói 003 máy nhà không chạy được iOS (resume.md, "Việc kế tiếp").
- iOS cũng chưa bind `ReminderManager` / `ReminderScheduler`, nên `SaveDeceasedUseCase`, `SavePersonalEventUseCase`… sẽ hỏng tương tự khi M7 dùng tới.
- Sửa: thêm `IosSystemSettingsManager` (mở `UIApplicationOpenSettingsURLString`) và bind trong `iosPlatformModule`; thêm test ở ADR-004.

### 1.2 Cao (tiềm ẩn): UseCase đã đăng ký nhưng thiếu cổng

- `domainModule` đăng ký đủ 48 UseCase ([DomainModule.kt:54](../shared/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/shared/di/DomainModule.kt)).
- Ba cổng của domain chưa có bản cài trên nền tảng nào, nên các UseCase dưới đây hỏng ngay lần đầu được lấy:

  | Cổng | UseCase cần nó |
  |---|---|
  | `BellScheduler` | `ImportBackupUseCase` |
  | `WidgetUpdater` | `ImportBackupUseCase`, `CheckContentUpdateUseCase` |
  | `PortraitStorage` | `DeleteDeceasedUseCase`, `RestoreDeceasedUseCase` |

- Hiện chưa ViewModel nào dùng các UseCase này nên chưa lộ. Bản cài nằm trong kế hoạch M4 nhóm 2 (`BellManager`, `WidgetManager`, `PortraitManager`).
- Không có gì chặn trước: `KoinGraphTest` chỉ chạy trên máy Android (`androidDeviceTest`), chỉ kiểm một phần UseCase và không có bản iOS.

### 1.3 Trung bình: feature đọc, ghi thẳng `DataStoreManager`

- Nơi gọi: `SplashViewModel` ([SplashViewModel.kt:19](../feature/onboarding/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/feature/onboarding/presentation/screens/splash/SplashViewModel.kt)) và `TodayViewModel` ([TodayViewModel.kt:71](../feature/today/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/feature/today/presentation/screens/today/TodayViewModel.kt), ghi ở dòng 201).
- Rule hiện cho phép, nhưng đây là chỗ presentation chạm thẳng nguồn dữ liệu. Hệ quả:
  - `XxxPrefs` lộ lên UI;
  - test phải dùng `DataStoreManager` thật;
  - `core:datastore` khai `api(datastore-preferences-core)` ([build.gradle.kts:11](../core/datastore/build.gradle.kts)), nên mọi feature thấy cả API DataStore qua `KmpFeatureConventionPlugin`.
- Hướng sửa: ADR-002.

### 1.4 Trung bình: hai đường lấy dữ liệu âm lịch

- `TodayViewModel` gọi thẳng `LunarCalendar` (dòng 77, 248, 326, 339–340, 445), `DayDetailViewModel` cũng vậy (dòng 107), mapper `DatePickerUiModel.kt` cũng vậy (dòng 83, 91, 112).
- Lưới tháng thì đi qua `ObserveMonthGridUseCase` → `CalendarRepositoryImpl`, chỗ có bộ đệm theo tháng (tech-design mục 9). Lưới của bộ chọn ngày lại tự dựng bằng `LunarCalendar.dayOf`.
- Hệ quả: dữ liệu âm lịch đi theo hai đường, một đường không có bộ đệm. Mỗi lần vuốt tháng trong bộ chọn, `toPickerCells()` tính lại 35–42 ngày bằng `LunarCalendar.dayOf` trong `viewModelScope` (luồng chính; `TodayViewModel.kt` dòng 304, 329).
- Hướng sửa: ADR-001, phần quy tắc gọi.

### 1.5 Thấp

- **`core:content` khai phụ thuộc `core:calendar` nhưng không import file nào** ([build.gradle.kts:19](../core/content/build.gradle.kts)). Gỡ được ngay, hoặc giải quyết theo ADR-001.
- **`core:domain` khai `api(project(":core:calendar"))`** ([build.gradle.kts:10](../core/domain/build.gradle.kts)). Mọi bên dùng domain đều thấy calendar, feature đang import kiểu của calendar ở 11 file. Trên thực tế calendar đã là một phần API của domain; xem ADR-001.
- **Effect dùng `MutableSharedFlow(extraBufferCapacity = 1)`** ([BaseViewModel.kt:18](../core/ui/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/core/ui/BaseViewModel.kt)), và `TodayScreen` có 5 bên nghe (`filterIsInstance` theo cụm).
  - Mất effect khi không có ai nghe là cố ý, rule đã ghi.
  - Điều chưa ghi: một bên nghe chậm (chia sẻ ảnh) làm `emit` chờ, nên các effect khác tới trễ. Hiện chấp nhận được; cần ghi lại nếu sau này thấy điều hướng bị trễ.

### 1.6 Ghi nhận, không phải lỗi

- **Kiến trúc mới được chứng minh trên 3/41 màn** (Splash, Today, DayDetail). 7/9 module feature chỉ có `TemporaryScreen`. Các mẫu chưa ai dùng thật:
  - form có kiểm hợp lệ;
  - trả kết quả qua `ResultEventBus` (đã nối, chưa có `sendResult` / `ResultEffect`);
  - danh sách dài;
  - thao tác Hoàn tác.

  Nên chọn luồng 4 (ngày giỗ: form 4.10 + cắt ảnh 4.11 + xoá 4.7) làm mẫu tham chiếu thứ hai trước khi làm song song nhiều feature.
- **`AppDestination` gom 42 màn trong `core:navigation`.** Thêm hoặc đổi một destination thì build lại mọi feature. Với một người làm thì chấp nhận được, lợi là điều hướng giữa feature không cần module trung gian.

## 2. Điểm làm tốt

- **Ranh giới module do Gradle chặn,** thêm `check-rules.sh`: không feature nào import feature khác, `core:data`, `core:database` hay `core:content`.
- **`core:domain` thuần Kotlin.** Chỉ import `kotlinx.datetime`, `kotlinx.coroutines`, `kotlin.time`, `kotlin.math`; không Koin; UseCase đăng ký ở `shared`.
- **DIP đúng chỗ cần:**
  - `ReminderScheduler` do domain khai, `AndroidReminderManager` cài, `SaveDeceasedUseCase` chỉ biết interface.
  - Cài đặt mà nghiệp vụ cần đọc đi qua Repository chỉ đọc (`ReminderSettingsRepository`, `MindfulnessSettingsRepository`, `WidgetSettingsRepository`).
- **`commonMain` sạch:** không import `android.*`, `java.*`, `platform.*`. `expect` duy nhất là `AppDatabaseConstructor` mà Room bắt buộc.
- **MVI theo rule.** `BaseViewModel` gọn. `TodayViewModel` chia cụm (Day, Picker, Share, Reminder, Upcoming) đúng ngưỡng ≥ 15 Intent. Screen thu effect qua `LaunchedWithLifecycleEffect` + `collectCatching`. Manager cho việc một lần lấy ở Screen.
- **Test dày ở lõi:** `core:domain` 44 tệp, `core:designsystem` 16, `core:data` 9, `shared` 8, `feature:today` 7.
- **Convention plugin:** `hoadang.kmp.library` / `compose` / `feature` / `android.application` giữ 22 module cùng một cấu hình.

## 3. Quyết định kiến trúc (ADR)

### ADR-001: Gộp `core:calendar` vào `core:domain`

**Trạng thái:** Đã áp dụng 01/12/2026 (Khang bảo áp) · **Người duyệt:** Khang

**Bối cảnh:** Âm lịch là luật nghiệp vụ lõi. Domain đã khai `api(core:calendar)`, feature dùng kiểu của calendar trực tiếp, và `core:content` khai phụ thuộc mà không dùng. Bên dùng thật chỉ là domain, data, shared, feature (qua domain).

**Các phương án:**

| | A: giữ module riêng | B: gộp thành package `core.domain.calendar` |
|---|---|---|
| Độ phức tạp | Thêm một module và một cạnh phụ thuộc | Bớt một module |
| Build, test | Fixture 1900–2100 chạy riêng | `:core:domain:allTests` chạy thêm fixture (module 708 dòng, không đáng kể) |
| Ranh giới | Gradle chặn calendar dùng domain | Chỉ còn ranh giới package |
| Chi phí đổi | 0 | Đổi package khoảng 67 tệp main + test; sửa khoảng 20 tài liệu và rule (`calendar.md` đổi phạm vi đường dẫn, `check-rules.sh` dòng 151) |

**Quyết định đề xuất:** B.

**Quy tắc gọi đi kèm (mục 1.4):**
- ViewModel được gọi hàm thuần rẻ của calendar: tên can chi, giờ hiện tại, `yearCanChi`.
- Lưới tháng hoặc năm phải đi qua UseCase, để dùng bộ đệm ở `CalendarRepositoryImpl`. Bộ chọn ngày chuyển sang UseCase.

**Hệ quả:** đồ thị module gọn hơn và đúng nghĩa "nghiệp vụ ở domain". Cái mất là không còn Gradle chặn calendar phụ thuộc vào phần còn lại của domain, nên cần thêm một rule grep trong `check-rules.sh`.

### ADR-002: Cài đặt đi qua Repository của domain, feature bỏ `core:datastore`

**Trạng thái:** Đã áp dụng 01/12/2026 (phương án C; giữ `api` DataStore ở `core:datastore` vì feature không còn phụ thuộc module này) · **Người duyệt:** Khang

**Bối cảnh:** Mục 1.3. Rule hiện tại: cài đặt không có model domain thì presentation đọc, ghi thẳng `DataStoreManager`; Repository cài đặt của domain chỉ có hàm đọc.

**Các phương án:**

| | A: giữ như hiện tại | B: tách interface cho `DataStoreManager` | C: `XxxSettingsRepository` ở domain có cả đọc lẫn ghi |
|---|---|---|---|
| Độ phức tạp | Thấp nhất | Thấp | Trung bình: thêm interface, Impl, model |
| Cách ly presentation | Không | Một phần: vẫn thấy `XxxPrefs` | Có: feature chỉ thấy domain |
| Test | `DataStoreManager` thật | Dùng bản giả được | Dùng bản giả được |
| Đổi rule | Không | Ít | Bỏ câu "Không có hàm ghi" trong `architecture.md` |

**Quyết định đề xuất:** C cho ba nhóm feature đang dùng là AppShell, Meditation, Notification. Gỡ `core:datastore` khỏi `KmpFeatureConventionPlugin`. Đổi `api(datastore-preferences-core)` thành `implementation`, và để `shared` tự khai phụ thuộc DataStore cho `createPreferencesDataStore`.

**Hệ quả:** feature chỉ còn trỏ vào `core:domain`, `core:ui`, `core:designsystem`, `core:navigation`, `core:platform`. Cái giá là thêm khoảng 3 interface + 3 Impl + model.

### ADR-003: Dịch vụ UI ở `core:platform`, feature dùng thẳng; domain chỉ khai cổng cho nghiệp vụ

**Trạng thái:** Chấp nhận (Khang chốt 01/12/2026) · **Người duyệt:** Khang

**Bối cảnh:** Đã cân nhắc hai hướng khác. Đưa `HapticManager`, `ShareManager`… vào domain thì kéo chuyện UI vào lõi và sinh UseCase chuyển tiếp. Đưa interface sang `core:ui` thì `core:platform` phải phụ thuộc thêm module Compose.

**Quyết định:**
- Giữ interface dịch vụ UI ở `commonMain` của `core:platform`; feature chỉ thấy interface.
- Domain chỉ khai cổng khi UseCase cần hạ tầng (`ReminderScheduler`, `BellScheduler`, `WidgetUpdater`, `PortraitStorage`), và platform cài cổng đó.

**Hệ quả:** giữ đúng như code hiện tại, không phải đổi gì. Tách ranh giới giữa "dịch vụ UI" và "cổng nghiệp vụ" bằng câu hỏi: UseCase có cần nó không.

### ADR-004: Kiểm đồ thị Koin trên cả hai nền tảng

**Trạng thái:** Đã áp dụng 01/12/2026 (phương án B) · **Người duyệt:** Khang

**Bối cảnh:** Mục 1.1 và 1.2. Lỗi thiếu binding chỉ lộ lúc chạy, và chỉ trên nền tảng thiếu.

**Các phương án:**
- **A:** kiểm tay khi chạy app.
- **B:** test resolve mọi Manager, UseCase, ViewModel với module thật của từng nền tảng:
  - Android: mở rộng `KoinGraphTest`, hoặc chuyển sang `androidHostTest` dùng Robolectric;
  - iOS: thêm `iosSimulatorArm64Test` gọi `initKoin(iosPlatformModule())`.
- **C:** chỉ đăng ký UseCase vào `domainModule` khi cổng của nó đã có bản cài.

**Quyết định đề xuất:** B, kèm danh sách "chưa cài" được phép bỏ qua cho tới M4 nhóm 2. Danh sách này viết ngay trong test, để mỗi lần cài thêm cổng là test tự kiểm thêm.

**Hệ quả:** lỗi kiểu 1.1 bị chặn trước khi chạy máy. Cái giá là thêm một test iOS chạy trên simulator, chậm hơn test host.

## 4. Việc nên làm, theo thứ tự

1. [ ] Sửa mục 1.1 (`IosSystemSettingsManager` + binding), chạy thử Hôm nay trên simulator iOS.
2. [ ] ADR-004: test đồ thị Koin Android + iOS.
3. [ ] Khang chốt ADR-001, ADR-002; làm ở đợt riêng, trước M7 (M7 sẽ thêm nhiều ViewModel dùng cài đặt và âm lịch).
4. [ ] Bộ chọn ngày lấy lưới qua UseCase (mục 1.4), làm cùng ADR-001.
5. [ ] Gỡ phụ thuộc thừa `core:content` → `core:calendar` (hoặc gộp vào việc 3).
6. [ ] Chọn luồng ngày giỗ làm màn mẫu thứ hai trước khi làm song song các feature (mục 1.6).

## 5. Review lại sau khi áp (01/12/2026, máy văn phòng)

Đã áp: sửa mục 1.1, ADR-001, ADR-002, ADR-004, mục 1.4, gỡ phụ thuộc thừa ở mục 1.5. Chi tiết, review code và kết quả kiểm: `build-log.md` dòng "Đổi kiến trúc theo review 01/12". Chưa commit.

### Trạng thái từng mục

| Mục | Trạng thái | Bằng chứng |
|---|---|---|
| 1.1 Hôm nay crash trên iOS | Đã sửa | `IosSystemSettingsManager` + binding; `KoinGraphIosTest` resolve `SystemSettingsManager`, `TodayViewModel` |
| 1.2 UseCase thiếu cổng | Còn, nay có test canh | `KoinGraphHostTest` (4 UseCase) và `KoinGraphIosTest` (8 UseCase) ghi đúng danh sách chưa cài; cài thêm cổng thì test báo gỡ khỏi danh sách |
| 1.3 Feature ghi thẳng DataStore | Đã sửa | Feature chỉ import `core:common`, `core:designsystem`, `core:domain`, `core:navigation`, `core:platform`, `core:ui`; check-rules chặn import và phụ thuộc Gradle tới `core:datastore` |
| 1.4 Hai đường âm lịch | Đã sửa | Lưới và tra tháng âm qua `GetLunarMonthGridUseCase`; feature chỉ còn gọi hàm một ngày / một giá trị (`hourChi`, `yearCanChi`, `dayOf`); check-rules chặn `monthDays`, `lunarYearMonths`, `toLunar`, `lunarMonthContaining` ở feature |
| 1.5 `content` → `calendar`, `api(calendar)` | Đã sửa | Module `core:calendar` không còn; 21 module Gradle |
| 1.5 Effect `SharedFlow` | Giữ | Không đổi, như đã ghi |
| 1.6 Mới chứng minh trên 3/41 màn | Giữ | Việc của M7 |

### Đánh giá lại

- **Chiều phụ thuộc giờ đúng mô hình đã chốt:**
  - feature → `core:domain` (UseCase) và `core:platform` (chỉ interface dịch vụ UI);
  - `core:data` và `core:platform` cài interface của domain;
  - chỉ `core:data` và `shared` thấy `core:datastore`;
  - domain không phụ thuộc gì ngoài `core:common`.
- **Lỗi thiếu binding giờ bị test chặn trước khi chạy máy,** trên cả hai nền tảng. Đây là loại lỗi đã lọt ở gói 004.

Còn lại, xếp theo mức:

1. **Trung bình:** màn Onboarding tạm gọi `CompleteOnboardingUseCase` từ Screen qua `rememberCoroutineScope`, trái rule MVI. Chấp nhận tới khi làm onboarding thật (P6-3 bước 2), lúc đó thay bằng `OnboardingViewModel`.
2. **Thấp:** `shared/App.kt` đọc `DataStoreManager` (giao diện sáng / tối, cỡ chữ). Rule mới cho phép vì `shared` là composition root; nếu sau này màn Cài đặt đổi các cài đặt này qua UseCase thì nên cho `App` đọc qua cùng Repository để có một nguồn.
3. **Thấp:** mỗi nhóm cài đặt sẽ thêm một `XxxSettingsRepository` + UseCase. Đây là cái giá đã chấp nhận ở ADR-002. Khi làm màn Cài đặt (8 nhóm Prefs), cân nhắc gom theo màn thay vì theo nhóm Prefs.
4. **Chưa kiểm:** chạy app thật trên simulator iOS và AVD `hoadang` (màn chờ → Hôm nay, bộ chọn âm lịch vuốt tháng, ẩn thẻ nhắc).
