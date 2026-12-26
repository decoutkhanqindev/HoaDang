# Tài liệu kỹ thuật: Hoa Đăng, app Phật pháp, lịch âm và Lễ Việt (Android + iOS)

| Mục | Nội dung |
|---|---|
| Phiên bản | 0.1, bản nháp chờ duyệt |
| Ngày | 27/11/2026 |
| Dự án | Cá nhân (Khang) |
| Tên app | Hoa Đăng (PRD mục 14.4); package `com.decoutkhanqindev.hoadang` (đã chốt, mục 18 việc 9) |
| Đầu vào | [prd.md](prd.md) (PRD 0.1); repo tham chiếu [Aodamn](https://github.com/decoutkhanqindev/Aodamn) ở commit `1815a6c` (21/11/2026) |
| Phạm vi | Kiến trúc, module, quy ước chung, dependency, quyết định kỹ thuật. Chưa có module ads. Chi tiết từng tính năng viết riêng ở `docs/features/` sau khi có UI và user flow |

## Cách đọc

- Tài liệu này giải thích kiến trúc và lý do chọn. Bản thi hành cho agent là `CLAUDE.md` và `.claude/rules/` ở gốc repo; hai chỗ phải luôn khớp nhau.
- Nhận định về thư viện và nền tảng có link nguồn ngay cạnh (đọc ngày 27/11/2026). Phần còn lại là thiết kế đề xuất.
- Mọi pattern, quy ước và cách tổ chức code lấy theo Aodamn. Chỗ nào phải khác vì dự án dùng KMP hoặc nhiều module thì ghi rõ "khác Aodamn" kèm lý do.

## 1. Tóm tắt

- Một codebase Kotlin Multiplatform cho Android và iOS. UI viết chung bằng Compose Multiplatform.
- Clean Architecture + MVI theo Aodamn: `XxxScreen` / `XxxContent` / `XxxViewModel` và `state/{XxxState, XxxIntent, XxxEffect}`; dữ liệu nghiệp vụ đi ViewModel → UseCase → Repository; hạ tầng đi qua `XxxManager`.
- **Khác Aodamn:** ranh giới layer là module Gradle, nên compiler tự chặn import sai. Aodamn chỉ có một module `:app` và ranh giới là package.
- Thư viện: Navigation 3 (bản đa nền tảng của JetBrains), Koin, Coroutines / Flow, Room 3, DataStore, kotlinx-serialization, kotlinx-datetime. Log dùng Kermit thay Timber, vì Timber chỉ chạy trên Android.
- Phần viết riêng cho từng nền tảng: widget, thông báo và báo thức, âm thanh ngắn, phát nền (bản 2).

## 2. Stack và version

Version kiểm trên Maven Central / Google Maven và trang tài liệu ngày 27/11/2026. Bản thi hành nằm ở `gradle/libs.versions.toml`.

| Thành phần | Version | Ghi chú | Nguồn |
|---|---|---|---|
| Kotlin (KGP, Compose Compiler plugin) | 2.4.21 | KGP 2.4.20–2.4.21 được kiểm đầy đủ với Gradle 7.6.3–9.7.0 và AGP 8.5.2–9.3.1 | [Kotlin](https://kotlinlang.org/docs/gradle-configure-project.html) |
| Android Gradle Plugin | 9.3.1 | Bản cao nhất trong dải KGP 2.4.21 kiểm đầy đủ. API 37 cần AGP ≥ 9.1.1; AGP 9.3 cần Gradle ≥ 9.5.0. Aodamn dùng AGP 9.5.1 nhưng không dùng KGP | [Android](https://developer.android.com/build/releases/about-agp) |
| Gradle | 9.7.0 | Bản cao nhất trong dải KGP 2.4.21 | [Kotlin](https://kotlinlang.org/docs/gradle-configure-project.html) |
| JDK | 17 | Như Aodamn (`jvmToolchain(17)`) | [Aodamn](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/build.gradle.kts) |
| compileSdk / targetSdk | 37 | Như Aodamn. Google Play yêu cầu app mới target ≥ 36 từ 31/08/2026 | [Google Play](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en) |
| minSdk | 30 | Như Aodamn. PRD đề xuất 26 vì người dùng lớn tuổi có thể còn dùng máy cũ; đã chốt 30 (mục 18) | [prd.md](prd.md) |
| iOS tối thiểu | 17 | Theo PRD. Compose Multiplatform 1.12.2 hỗ trợ từ iOS 14 | [JetBrains](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html) |
| Compose Multiplatform | 1.12.2 | Kèm lifecycle 2.11.0, navigation3 1.2.0, savedstate 1.4.0. Từ 1.10, alias `compose.ui`… trong Gradle plugin bị deprecated: khai báo tọa độ thư viện trực tiếp trong version catalog | [JetBrains changelog](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md) |
| Material3 (CMP) | 1.9.0 | Bản ổn định mới nhất. Bản đi cặp với CMP 1.12.2 là 1.12.0-alpha03 (alpha). JetBrains cho alias `compose.material3` trỏ tới bản ổn định mới nhất. Đã chốt 1.9.0 (mục 18) | [JetBrains changelog](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md), [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/compose/material3/material3/maven-metadata.xml) |
| Navigation 3 (JetBrains) | 1.2.0 | `org.jetbrains.androidx.navigation3:navigation3-ui` | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/androidx/navigation3/navigation3-ui/maven-metadata.xml), [JetBrains](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html) |
| Lifecycle (JetBrains) | 2.11.0 | `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-navigation3` | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/androidx/lifecycle/lifecycle-viewmodel-navigation3/maven-metadata.xml) |
| Koin | 4.2.2 | Như Aodamn; có hướng dẫn cho KMP, kể cả gọi Koin từ Swift | [Koin](https://insert-koin.io/docs/reference/koin-mp/kmp), [Maven Central](https://repo1.maven.org/maven2/io/insert-koin/koin-bom/maven-metadata.xml) |
| kotlinx-coroutines | 1.11.0 | Như Aodamn | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-core/maven-metadata.xml) |
| kotlinx-serialization | 1.13.0 | Aodamn đang ở 1.11.0 | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-serialization-json/maven-metadata.xml) |
| kotlinx-datetime | 0.8.0 | Thay `java.time` (chỉ có trên JVM) | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-datetime/maven-metadata.xml) |
| Room 3 | 3.0.3 | Gói `androidx.room3`, tập trung KMP, bắt buộc KSP, chỉ API coroutine, có FTS5; bản 3.0.0 ra 01/07/2026 | [Android](https://developer.android.com/jetpack/androidx/releases/room3), [Android](https://developer.android.com/kotlin/multiplatform/room) |
| SQLite bundled | 2.7.1 | Driver SQLite đóng gói cùng app, Google khuyên dùng để hai nền tảng chạy giống nhau | [Android](https://developer.android.com/kotlin/multiplatform/room) |
| DataStore | 1.3.0 | `datastore-preferences-core` cho commonMain | [Android](https://developer.android.com/kotlin/multiplatform/datastore) |
| KSP | 2.3.14 | Cho Room | [Maven Central](https://repo1.maven.org/maven2/com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin/maven-metadata.xml) |
| Room testing | 3.0.3 | `room3-testing` (`MigrationTestHelper`) ở `androidDeviceTest` của `core:database`, cho T3 | [Google Maven](https://dl.google.com/android/maven2/androidx/room3/room3-testing/maven-metadata.xml), [Android](https://developer.android.com/training/data-storage/room/migrating-db-versions) |
| okio | 3.18.2 | SHA-256 của gói nội dung tải về (`ByteString.sha256()`) ở `core:content`. DataStore 1.3.0 đã kéo okio 3.17.0 vào app; Khang chốt khai thẳng ngày 29/11/2026 | [Maven Central](https://repo1.maven.org/maven2/com/squareup/okio/okio/maven-metadata.xml) |
| Kermit | 2.2.0 | Log đa nền tảng, thay Timber | [Maven Central](https://repo1.maven.org/maven2/co/touchlab/kermit/maven-metadata.xml) |
| Ktor client | 3.6.2 | Chỉ dùng để tải gói nội dung cập nhật | [Maven Central](https://repo1.maven.org/maven2/io/ktor/ktor-client-core/maven-metadata.xml) |
| AndroidX cho `androidApp` | activity-compose 1.13.0, core-ktx 1.19.1, glance-appwidget 1.2.0, work-runtime-ktx 2.12.0 | activity, core như Aodamn | [activity](https://dl.google.com/android/maven2/androidx/activity/activity-compose/maven-metadata.xml), [core](https://dl.google.com/android/maven2/androidx/core/core-ktx/maven-metadata.xml), [glance](https://dl.google.com/android/maven2/androidx/glance/glance-appwidget/maven-metadata.xml), [work](https://dl.google.com/android/maven2/androidx/work/work-runtime-ktx/maven-metadata.xml) |
| Compottie (Lottie) | 2.3.3 | Module `compottie-lite` (MIT): Lottie trên Compose Multiplatform bằng bộ vẽ riêng viết bằng Kotlin, chạy Android và iOS; bản lite bỏ expressions, nhỏ khoảng một nửa bản đầy đủ ([README 2.3.3](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md)). Bảng tương thích ghi Compose Multiplatform 1.12 đi với bản mới nhất; 2.3.3 được build với Compose Multiplatform 1.12.1, Kotlin 2.4.0 ([libs.versions.toml của Compottie 2.3.3](https://github.com/alexzhirkevich/compottie/blob/2.3.3/gradle/libs.versions.toml)). Dùng ở `core:designsystem` (mục 13.5). Khang chốt thêm ở bản 1 ngày 28/11/2026 | [Maven Central](https://repo1.maven.org/maven2/io/github/alexzhirkevich/compottie-lite/maven-metadata.xml), [README 2.3.3](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md) |
| Haze (kính mờ) | 2.1.0 | Module `haze` + `haze-blur` cho `AppGlass` ở `core:designsystem` (mục 13.2). Bản 2.1.0 được build với Compose Multiplatform 1.12.2, Kotlin 2.4.21, material3 1.9.0, khớp dự án. Khang duyệt ngày 28/11/2026 | [Maven Central](https://repo1.maven.org/maven2/dev/chrisbanes/haze/haze-blur/maven-metadata.xml), [libs.versions.toml của Haze 2.1.0](https://github.com/chrisbanes/haze/blob/2.1.0/gradle/libs.versions.toml) |
| Media3 (bản 2) | 1.11.1 | Phát nền | [Google Maven](https://dl.google.com/android/maven2/androidx/media3/media3-session/maven-metadata.xml) |
| Test | kotlin-test, kotlinx-coroutines-test 1.11.0 | Như Aodamn, chưa thêm MockK / Turbine (thêm phải hỏi) | [Aodamn CLAUDE.md](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/CLAUDE.md) |

## 3. Cấu trúc module

### 3.1 Vì sao tách `androidApp` riêng

Khi dùng AGP 9.0 trở lên, plugin Kotlin Multiplatform không dùng chung được với `com.android.application` hay `com.android.library` trong cùng module. Điểm vào Android phải tách thành module riêng; module code chung dùng plugin mới `com.android.kotlin.multiplatform.library` ([JetBrains](https://kotlinlang.org/docs/multiplatform/multiplatform-project-agp-9-migration.html), [Android](https://developer.android.com/kotlin/multiplatform/plugin)).

### 3.2 Cây module

```
<repo>/
├── androidApp/          điểm vào Android: Application, MainActivity, receiver, Glance widget, (bản 2) MediaSessionService
├── iosApp/              Xcode: SwiftUI App gọi MainViewController(), Widget Extension (WidgetKit), xử lý thông báo
├── shared/              composition root: App(), AppNavDisplay, initKoin(), framework iOS
├── build-logic/         convention plugin Gradle
├── core/
│   ├── common/          tiện ích Kotlin thuần: CoroutineExt, Tag + log, thời gian, chuẩn hoá chuỗi
│   ├── domain/          model nghiệp vụ, interface Repository, UseCase; calendar/: âm lịch, can chi, tiết khí, lịch vạn sự
│   ├── database/        Room 3: entity, DAO, migration
│   ├── datastore/       DataStoreManager + XxxPrefs
│   ├── content/         gói nội dung (văn khấn, kinh, dịp lễ, ngày nghỉ, câu mỗi ngày, quy tắc lịch vạn sự)
│   ├── data/            RepositoryImpl + mapper
│   ├── platform/        Manager phụ thuộc nền tảng: nhắc, âm thanh, rung, chia sẻ, mở cài đặt, quyền thông báo, widget
│   ├── designsystem/    theme, AppXxx, AppModifiers, icon, font
│   ├── ui/              BaseViewModel, LaunchedWithLifecycleEffect, LocalTag, NavExt
│   └── navigation/      AppDestination (mọi màn)
└── feature/             mỗi module là phần presentation của một nhóm màn
```

### 3.3 Module tính năng theo PRD

| Module | Tính năng PRD | Bản |
|---|---|---|
| `feature:onboarding` | Lần đầu mở app (PRD 6.3) | 1 |
| `feature:today` | Màn Hôm nay, F01 | 1 |
| `feature:calendar` | F02, F04, (bản 2) F17 | 1 |
| `feature:occasion` | F05 (phần cài đặt nhắc), F06 | 1 |
| `feature:prayer` | F07, F08 | 1 |
| `feature:practice` | F09, (bản 2) F16 | 1 |
| `feature:sutra` | F10, (bản 2) F13 | 1 |
| `feature:meditation` | F11, (bản 2) F15 | 1 |
| `feature:settings` | Cài đặt, F12 | 1 |
| `feature:listen` | F14 | 2 |
| `feature:fortune` | F19 | 2 |

Tên module chốt lúc khởi tạo; bảng này để chia việc, không phải danh sách cứng.

### 3.4 Quy tắc phụ thuộc

| Module | Được phụ thuộc vào |
|---|---|
| `core:common` | Không module nào của app |
| `core:domain` | `core:common` |
| `core:database`, `core:datastore` | `core:common` |
| `core:content` | `core:common` |
| `core:data` | `core:domain`, `core:database`, `core:datastore`, `core:content`, `core:common` |
| `core:platform` | `core:domain`, `core:common` |
| `core:designsystem` | `core:common` |
| `core:ui` | `core:domain` (bảng chọn ngày dùng chung), `core:designsystem`, `core:navigation`, `core:common` |
| `core:navigation` | Không module nào của app |
| `feature:*` | `core:domain`, `core:ui`, `core:designsystem`, `core:navigation`, `core:common`; Manager của `core:platform` (inject thẳng như Aodamn). **Không** `core:data`, `core:database`, `core:content`, không feature khác |
| `shared` | Mọi module ở trên |
| `androidApp` | `shared`; thêm `core:data`, `core:platform` cho receiver và widget |

Hai feature không gọi thẳng nhau. Muốn mở màn của feature khác thì phát Effect, rồi Screen đẩy `AppDestination` tương ứng (mục 6).

## 4. Layer và luồng dữ liệu

```
Content (UI thuần) ──onIntent──▶ ViewModel ──▶ UseCase ──▶ Repository (interface, core:domain)
      ▲                              │                          ▲
      └──────── state / effect ──────┘          RepositoryImpl (core:data) ──▶ DAO · DataStore · gói nội dung
```

- **Dữ liệu nghiệp vụ** (âm lịch, ngày giỗ, sự kiện, nội dung, phiên tu tập): ViewModel → UseCase → Repository. Interface ở `core:domain`, bản cài đặt ở `core:data`, nối bằng Koin.
- **Hạ tầng** (nhắc, âm thanh, rung, chia sẻ, mở cài đặt hệ thống, quyền, widget): đi qua `XxxManager`, inject thẳng vào nơi dùng, không bọc UseCase / Repository (như Aodamn).
- **Cài đặt** (khác Aodamn từ 01/12/2026, ADR-002 trong `plans/architecture-review-2026-12-01.md`): domain khai `XxxSettingsRepository` (đọc bằng `Flow` / `suspend`, ghi bằng hàm `suspend` theo việc), Impl ở `core:data` dùng `DataStoreManager`; presentation đi qua UseCase. Feature không phụ thuộc `core:datastore`.
- **Qua biên layer phải map**: entity / DTO / nội dung → model domain (mapper ở `core:data`) → `XxxUiModel` (`toUiModel()` ở `feature:*/presentation/model/`).
- **Manager phụ thuộc nền tảng (khác Aodamn):** Aodamn dùng một class `XxxManager`, không tách interface + Impl. Với KMP, Manager cần API của từng nền tảng thì khai interface `XxxManager` ở commonMain, viết bản Android ở androidMain và bản iOS ở iosMain, nối bằng Koin. Lý do: tài liệu Kotlin khuyên dùng interface với DI thay cho `expect` / `actual` class, vì `expect` / `actual` class còn Beta ([Kotlin](https://kotlinlang.org/docs/multiplatform/multiplatform-expect-actual.html)). Manager không phụ thuộc nền tảng (vd `DataStoreManager`) vẫn là một class như Aodamn.

## 5. Presentation: MVI

Giữ nguyên MVI của Aodamn ([CLAUDE.md của Aodamn](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/CLAUDE.md), màn mẫu [`screens/language/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/screens/language)):

- `BaseViewModel<S, I, E>`: `state: StateFlow<S>`, `effect: Flow<E>` (`Channel(BUFFERED)` + `receiveAsFlow()`, ViewModel phát bằng `sendEffect` dùng `trySend`), `onIntent(intent)` là cửa duy nhất; đổi state qua `updateState { copy(...) }`; ViewModel đã implement `Tag`.
- `XxxScreen` lấy ViewModel (`koinViewModel()`), collect `state` bằng `collectAsStateWithLifecycle()`, collect `effect` trong `LaunchedWithLifecycleEffect` bằng `collectCatching`, xử lý điều hướng. `XxxContent` là UI thuần, chỉ nhận `state` và `onIntent`.
- State là `data class` có giá trị mặc định cho mọi field; danh sách là `List` thường, không gắn `@Immutable` / `@Stable`, không dùng `ImmutableList` (khác Aodamn, Khang chốt 28/11/2026). Lý do: strong skipping (mặc định từ Kotlin 2.0.20) đã cho composable có tham số không ổn định được skip khi cùng instance (so `===`), còn `@Immutable` / `ImmutableList` buộc so `.equals()` từng phần tử, có khi hai lần khi truyền list con xuống (skill `jetpack-compose-performance` mục 1; `references/state-and-stability.md` mục 4). Effect chỉ cho việc một lần; lúc chưa có ai collect thì nằm chờ trong Channel tới khi Screen collect lại.
- Quy tắc đặt tên Intent / Effect, chia cụm cho màn lớn (≥ 3 cụm thao tác hoặc ≥ 15 Intent), chỗ đặt component: như Aodamn (xem `.claude/rules/presentation-mvi.md`).
- Text cho người dùng lấy từ Compose resources (`Res.string.xxx`) thay cho `@StringRes` của Android.

Mỗi màn mới có đủ: `XxxScreen.kt`, `XxxContent.kt`, `XxxViewModel.kt`, `state/XxxState.kt`, `state/XxxIntent.kt`, `state/XxxEffect.kt`, và `model/XxxUiModel.kt` khi cần.

## 6. Navigation 3 trên KMP

- Dùng `org.jetbrains.androidx.navigation3:navigation3-ui`. Trên iOS không có serialization bằng reflection, nên phải tạo back stack bằng `rememberNavBackStack(config, start)` với `SavedStateConfiguration` khai `SerializersModule` đăng ký đa hình các `NavKey`. Với dự án nhiều module, JetBrains gợi ý mỗi module một sealed type rồi gom lại bằng `subclassesOfSealed()` ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html)).
- **Lựa chọn của dự án:** mọi destination nằm chung trong một sealed interface `AppDestination : NavKey` ở `core:navigation`, giống file `AppDestinations.kt` của Aodamn. `shared` chỉ cần `subclassesOfSealed<AppDestination>()`. Feature chỉ phụ thuộc `core:navigation`, không phụ thuộc feature khác.
- `NavDisplay` có đủ 2 decorator: saveable state holder và ViewModel store, lấy từ `lifecycle-viewmodel-navigation3` (như Aodamn).
- Hàm bọc `screen<K>` cấp `LocalTag` cho mỗi màn, như [`AppNavDisplay` của Aodamn](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/navigation/AppNavDisplay.kt). Khác Aodamn: `K::class.java.simpleName` đổi thành `K::class.simpleName` vì `java` không có ở commonMain.
- Điều hướng bằng `navigateTo` / `navigateBack` (port từ [`NavExt.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/NavExt.kt)); không `backStack.remove…`, vì back stack rỗng làm `NavDisplay` crash.
- Tab chính (Hôm nay, Lịch, Lễ Việt, Tu tập; bản 2 thêm Nghe) theo `MainNavDisplay` của Aodamn; lần đầu mở app theo `OnboardingNavDisplay`.
- Mở app từ thông báo hoặc widget: Android đọc extra của Intent, iOS đọc URL hoặc payload thông báo. Cả hai đổi thành `LaunchTarget` (destination + tham số) và truyền vào `App(launchTarget)`; `shared` đẩy destination vào back stack.

## 7. Dependency injection (Koin)

- Mỗi module Gradle có một Koin module tên `xxxModule`, trừ module không có gì để nối (`core:common`) và `core:domain` (rule `architecture.md` cấm Koin ở đây): factory của UseCase khai ở `domainModule` trong `shared` (mục 18 việc 12). `shared` gom tất cả trong `initKoin(platformModule)`. Android gọi trong `Application.onCreate` (kèm `androidContext`), iOS gọi từ Swift trước khi hiện UI ([Koin](https://insert-koin.io/docs/reference/koin-mp/kmp)).
- Như Aodamn: Manager là `single`, UseCase là `factory`, Repository là `single<XxxRepository> { XxxRepositoryImpl(...) }`, ViewModel là `viewModel { (arg) -> ... }` và lấy bằng `koinViewModel { parametersOf(arg) }`.
- Manager theo nền tảng khai ở `platformModule` (androidMain / iosMain).

## 8. Dữ liệu

### 8.1 Room 3 (`core:database`)

- Lưu dữ liệu người dùng có quan hệ: người đã khuất và ngày giỗ, sự kiện cá nhân, phiên tu tập, trạng thái đọc (yêu thích, vị trí đang đọc).
- Dùng driver SQLite đóng gói (`sqlite-bundled`) và KSP. Database khai `@ConstructedBy`, file database đặt theo nền tảng ([Android](https://developer.android.com/kotlin/multiplatform/room)).
- Export schema; mọi migration có test (PRD F12: cập nhật không mất dữ liệu).
- FTS5 của Room 3 ([Android](https://developer.android.com/jetpack/androidx/releases/room3)) là lựa chọn cho tìm kiếm văn khấn và kinh. Cột đánh chỉ mục lưu chữ đã bỏ dấu (mục 8.3).

### 8.2 DataStore (`core:datastore`)

- Giữ pattern của [`DataStoreManager`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/data/local/datastore/DataStoreManager.kt) và [`PrefsJson`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/data/local/datastore/PrefsJson.kt):
  - mỗi cụm cài đặt là 1 key chứa JSON (`JsonPrefs`), model `@Serializable XxxPrefs` có `DEFAULT`;
  - expose `StateFlow<XxxPrefs?>` (`null` = chưa đọc xong) và `updateXxx { it.copy(...) }`;
  - ghi chạy trên scope của manager.
- Khác Aodamn: tạo DataStore bằng API đa nền tảng với đường dẫn file theo nền tảng, thay cho `preferencesDataStore` gắn với `Context` ([Android](https://developer.android.com/kotlin/multiplatform/datastore)).
- Cụm cài đặt dự kiến: `AppShellPrefs` (lần đầu mở, điều quan tâm), `DisplayPrefs` (cỡ chữ, giao diện, nền màn đọc), `NotificationPrefs`, `DevoteePrefs` (tín chủ), `MeditationPrefs`, `PracticePrefs`.

### 8.3 Nội dung (`core:content`)

- Văn khấn, kinh, dịp lễ, ngày nghỉ lễ, câu mỗi ngày và quy tắc lịch vạn sự là file JSON có phiên bản, đóng gói trong `core/content/src/commonMain/composeResources/files/content/` và đọc bằng API resources của Compose Multiplatform ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html)). `core:content` có plugin Compose, compose compiler và `components-resources` chỉ để đọc tệp, không có UI (Khang chốt 29/11/2026). Plugin Compose bắt áp cả compose compiler, compose compiler bắt có Compose runtime trên classpath (đã thử ở M3b).
- `manifest.json` ghi SHA-256 của từng tệp; gói tải về chỉ dùng khi đúng `schemaVersion`, SHA-256 khớp (okio), parse được hết, số bài không giảm quá 10% và `packVersion` mới hơn gói đóng gói (shared-data mục 5).
- Cập nhật từ xa (PRD 9.3): Ktor tải gói mới khi có mạng, ghi vào bộ nhớ của app, tải lỗi thì giữ bản cũ. Nơi host gói nội dung chờ chốt (mục 18).
- Văn bản được chuẩn hoá NFC ngay lúc dựng gói nội dung (PRD NFR-08), không chuẩn hoá lúc chạy.
- Tìm không dấu: bỏ dấu tiếng Việt bằng bảng ánh xạ trong `core:common`, vì Kotlin commonMain không có `java.text.Normalizer`.

### 8.4 Sao lưu

- Xuất / nhập file JSON có phiên bản schema, dùng để chuyển máy giữa Android và iOS (PRD F12).
- Android Auto Backup cho tối đa 25 MB mỗi app ([Android](https://developer.android.com/identity/data/autobackup)).

## 9. Âm lịch và lịch vạn sự (package `calendar` của `core:domain`)

Trước 01/12/2026 là module riêng `core:calendar`; gộp vào `core:domain` vì domain đã lộ trọn API của nó và không bên nào cần âm lịch mà không cần domain (`plans/architecture-review-2026-12-01.md`, ADR-001).

- Thuật toán Hồ Ngọc Đức: lịch Việt Nam tính theo kinh tuyến 105° Đông (`timeZone = 7.0`); lịch Trung Quốc tính theo GMT+8 nên có tháng lệch một ngày ([Hồ Ngọc Đức](https://www.xemamlich.uhm.vn/calrules.html)). Không dùng thư viện âm lịch Trung Quốc.
- Code Kotlin thuần trong commonMain, không phụ thuộc nền tảng; dùng `LocalDate` của kotlinx-datetime.
- API dự kiến: đổi dương → âm và âm → dương (có tháng nhuận), can chi ngày / tháng / năm, tiết khí. Tiết khí tính theo kinh độ Mặt Trời (hàm `getSunLongitude` trong bài của tác giả).
- Lịch vạn sự (hoàng đạo, sao, trực, việc nên / kiêng, tuổi xung) đọc quy tắc dạng dữ liệu từ gói nội dung, không viết cứng trong code.
- **Test:** chương trình JavaScript của tác giả dùng bảng tính sẵn cho 1800–2199 ([Hồ Ngọc Đức](https://www.xemamlich.uhm.vn/calrules.html)). Dùng nó sinh fixture để so mọi ngày từ 1900 đến 2100 (PRD F01, F02). App tính bằng thuật toán UTC+7, không nhúng bảng (tệp JS chỉ cho dùng phi thương mại); bảng lệch thuật toán 31 / 2486 tháng (28 tháng trước 1968, 3 tháng ở 2054, 2072, 2077), test liệt kê rõ từng tháng (Khang chọn 28/11/2026, [`shared-calendar.md`](spec/shared-calendar.md) mục 7).
- Tính trước theo tháng / năm và lưu đệm; không tính âm lịch trong composition.

## 10. Thông báo, báo thức và chuông

- **Bộ tính lịch nhắc:** chạy ở commonMain, không phụ thuộc nền tảng. Đầu vào là ngày giỗ, dịp lễ, mùng 1 / rằm, chuông và cài đặt; đầu ra là danh sách (thời điểm, loại, nội dung, có cần đúng phút không). Manager của từng nền tảng chỉ việc đặt danh sách này. Ưu tiên theo PRD 8.2: giỗ → dịp lễ → mùng 1 / rằm → chuông chánh niệm.
- **Android:**
  - Từ Android 13 phải xin `POST_NOTIFICATIONS` lúc chạy ([Android](https://developer.android.com/develop/ui/views/notifications/notification-permission)).
  - Nhắc thường dùng báo thức không chính xác. Chuông cần đúng phút dùng báo thức chính xác: Google Play cho phép `USE_EXACT_ALARM` với "a calendar app that shows event notifications" nếu qua duyệt ([Google Play](https://support.google.com/googleplay/android-developer/answer/9888170?hl=en)); nếu không thì `SCHEDULE_EXACT_ALARM`, quyền này từ Android 14 bị từ chối mặc định với app mới cài ([Android](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)).
  - Ở chế độ Doze, báo thức allow-while-idle không kêu dày hơn 1 lần / 9 phút / app ([Android](https://developer.android.com/training/monitoring-device-state/doze-standby)).
  - Báo thức bị huỷ khi tắt máy; đặt lại sau khi khởi động bằng `RECEIVE_BOOT_COMPLETED` ([Android](https://developer.android.com/develop/background-work/services/alarms)).
  - Receiver khai trong `androidApp`.
- **iOS:**
  - Hệ thống chỉ giữ 64 thông báo cục bộ sắp tới nhất của app; thông báo tự lặp tính là 1 ([Apple](https://developer.apple.com/documentation/uikit/uilocalnotification)).
  - Thông báo lặp dùng `UNCalendarNotificationTrigger` với `repeats` ([Apple](https://developer.apple.com/documentation/usernotifications/uncalendarnotificationtrigger)).
  - Âm thanh thông báo phải ngắn hơn 30 giây ([Apple](https://developer.apple.com/documentation/usernotifications/unnotificationsound)).
- **Chuông khi tắt màn hình phát bằng âm thanh của thông báo, không phát bằng player của app.** Lý do: từ Android 17, mọi app muốn phát âm thanh từ nền phải có activity đang hiện hoặc foreground service (không phải loại `SHORT_SERVICE`). App target API 37 còn cần foreground service có quyền while-in-use; yêu cầu này được miễn nếu app có quyền báo thức chính xác và phát luồng âm thanh `USAGE_ALARM` ([Android](https://developer.android.com/about/versions/17/changes/bg-audio)). Phát qua thông báo thì hệ thống tự phát (kênh thông báo trên Android, `UNNotificationSound` trên iOS) và chạy giống nhau trên hai nền tảng. Khi màn hình đang mở, âm thanh do app phát. Phương án dùng foreground service cho chuông giữa buổi thiền thì làm thử ở bước spike (mục 17).

## 11. Widget

- `core:data` tính sẵn "ảnh chụp dữ liệu" cho khoảng 60 ngày tới (ngày âm, can chi, mùng 1 / rằm, dịp lễ, ngày giỗ). Widget chỉ đọc và vẽ.
- **Android:** Glance trong `androidApp` ([Android](https://developer.android.com/develop/ui/compose/glance/create-app-widget)). `updatePeriodMillis` chỉ cập nhật tối đa 30 phút một lần, nên app tự đặt lịch cập nhật lúc nửa đêm ([Android](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)).
- **iOS:**
  - WidgetKit viết bằng SwiftUI ([Apple](https://developer.apple.com/documentation/widgetkit/creating-a-widget-extension)); Kotlin ở iosMain ghi ảnh chụp dữ liệu (JSON) vào App Group để widget đọc ([Apple](https://developer.apple.com/documentation/xcode/configuring-app-groups)).
  - Timeline dựng sẵn một mục cho mỗi nửa đêm; widget hay được xem có ngân sách khoảng 40–70 lần làm mới mỗi ngày ([Apple](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date)).
  - Widget màn hình khoá là accessory widget ([Apple](https://developer.apple.com/documentation/widgetkit/creating-accessory-widgets-and-watch-complications)); nút trong widget (`Button(intent:)`) có từ iOS 17 ([Apple](https://developer.apple.com/documentation/swiftui/button/init%28intent:label:%29)).
- Mỗi khi dữ liệu đổi (thêm giỗ, đổi cài đặt widget), app ghi lại ảnh chụp và yêu cầu widget cập nhật.

## 12. Âm thanh

- **Âm thanh ngắn** (mõ, chuông, khánh, tiếng hạt, chuông tròn chuỗi): `SoundManager` theo nền tảng, nạp trước, phát chồng nhiều tiếng được, độ trễ thấp (PRD F09).
  - Android: `SoundPool` giải mã trước vào bộ nhớ thành PCM, phát độ trễ thấp và tự quản số luồng phát cùng lúc ([Android, SoundPool](https://developer.android.com/reference/android/media/SoundPool)).
  - iOS: `AVAudioPlayer` gọi `prepareToPlay()` để nạp sẵn ([Apple, prepareToPlay](https://developer.apple.com/documentation/avfaudio/avaudioplayer/preparetoplay%28%29)). Phiên âm thanh bật `mixWithOthers` để tiếng pháp khí trộn chung với nhạc của app khác, không làm app kia dừng ([Apple, mixWithOthers](https://developer.apple.com/documentation/avfaudio/avaudiosession/categoryoptions-swift.struct/mixwithothers)).
  - Âm lượng riêng của pháp khí nhân vào từng lần phát; âm lượng tổng theo phím âm lượng (luồng media).
  - Mục tiêu từ lúc chạm tới lúc có tiếng: không quá 50 ms trên máy tầm trung, đo ở kiểm thử (PRD F09). Tiếng, rung và hoạt ảnh của một lần chạm được gọi trong cùng một khung hình.
- **iOS:** phiên âm thanh mặc định bị tắt tiếng khi gạt công tắc im lặng. Category `playback` thì không bị tắt tiếng, và phát nền được nếu bật background mode "Audio, AirPlay, and Picture in Picture" ([Apple](https://developer.apple.com/documentation/avfoundation/configuring-your-app-for-media-playback)). Đây là cơ sở cho tuỳ chọn "kêu cả khi gạt im lặng".
- **Đọc to (bản 2, PRD F28):** `SpeechManager` (interface ở commonMain, bản Android và iOS), vì cần mốc vị trí chữ để tô câu đang đọc.
  - Android `TextToSpeech`: chỉnh tốc độ (`setSpeechRate`), cao độ (`setPitch`), chọn giọng (`getVoices`, `setVoice`) ([Android, TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech)). `onRangeStart` (API 26) báo đoạn chữ sắp đọc để tô ([Android, UtteranceProgressListener](https://developer.android.com/reference/android/speech/tts/UtteranceProgressListener)). `Voice.isNetworkConnectionRequired()` cho biết giọng nào cần mạng ([Android, Voice](https://developer.android.com/reference/android/speech/tts/Voice)). Số giọng tiếng Việt tuỳ engine và máy, app liệt kê lúc chạy.
  - iOS `AVSpeechSynthesizer` ([Apple, AVSpeechSynthesizer](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizer)): tốc độ, cao độ, giọng đặt trên `AVSpeechUtterance` (`rate`, `pitchMultiplier`, `voice`) ([Apple, AVSpeechUtterance](https://developer.apple.com/documentation/avfaudio/avspeechutterance)). Delegate `willSpeakRangeOfSpeechString` báo đoạn sắp đọc ([Apple, willSpeakRange](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizerdelegate/speechsynthesizer%28_:willspeakrangeofspeechstring:utterance:%29)). macOS trên máy dev có giọng tiếng Việt "Linh" (kiểm bằng `say -v '?'`); iPhone cần kiểm trên máy thật.
  - Lặp biến (màn 12.3, PRD F28): `RepeatController` ở commonMain giữ cấu hình (số biến 1 / 3 / 7 / 21 / 108, tuỳ chỉnh tới 1 080, hoặc không giới hạn; nghỉ 0–10 giây; phần lặp; khi đủ thì dừng hay đọc bài kế; tiếng khánh; đếm vào chuỗi hạt) và trạng thái (biến đang đọc, câu đang đọc). Lưu sau mỗi biến, nên bị gián đoạn thì mở lại tiếp đúng biến.
    - Một biến là một lượt đọc phần lặp. Bài có đánh dấu phần đầu, phần lặp, phần cuối trong gói nội dung (đội nội dung đánh dấu, PRD mục 9.4) thì đọc phần đầu một lần, lặp phần giữa, đọc phần cuối một lần sau biến cuối; bài không đánh dấu thì lặp cả bài.
    - Khoảng nghỉ nằm trong hàng đợi của chính bộ đọc, để luồng âm thanh không đứt giữa hai biến: Android `playSilentUtterance(durationInMs, queueMode, utteranceId)` ([Android, TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech)); iOS `postUtteranceDelay` đặt trên câu cuối của biến, là khoảng bộ đọc dừng sau câu đó trước khi đọc câu tiếp theo trong hàng đợi ([Apple, postUtteranceDelay](https://developer.apple.com/documentation/avfaudio/avspeechutterance/postutterancedelay)). Audio đọc sẵn (giọng vùng miền) thì trình phát của F14 xếp tệp của biến và một đoạn im lặng vào hàng đợi.
    - Đếm biến khi bộ đọc báo xong câu cuối của biến: `UtteranceProgressListener.onDone` trên Android, `speechSynthesizer(_:didFinish:)` của delegate trên iOS ([Apple, AVSpeechSynthesizerDelegate](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizerdelegate)).
    - Đếm vào chuỗi hạt: mỗi biến xong gọi cùng use case cộng hạt mà màn 7.7 dùng, nên số hạt hôm nay và vòng hiện tại khớp nhau.
    - Hẹn giờ tắt rơi giữa một biến: đọc hết biến đó rồi dừng.
  - Thư viện KMP [TextToSpeechKt](https://github.com/Marc-JB/TextToSpeechKt) (MIT) bọc TTS của Android, iOS, có tốc độ, cao độ, chọn giọng. README không nêu mốc vị trí chữ, nên không dùng; tự viết Manager như trên.
  - Giọng vùng miền cho kinh, chú (chữ cố định): sinh sẵn audio bằng dịch vụ đọc rồi đóng gói hoặc cho tải về, nghe offline như audio của F14. FPT.AI có các giọng banmai, thuminh, leminh (Bắc), myan, giahuy (Trung), lannhi, linhsan (Nam), chỉnh tốc độ từ -3 tới +3 ([FPT.AI, Text to Speech](https://docs.fpt.ai/docs/vi/speech/api/text-to-speech)). Trả phí một lần lúc sinh audio, không theo số người dùng. Phải đọc điều khoản dùng lại audio trước khi mua (PRD mục 17, việc 12).
  - Không gọi dịch vụ đọc lúc chạy: cần mạng và cần khoá API nằm trong app hoặc máy chủ trung gian, trái DP3. Để so sánh:
    - Google Cloud có 40 giọng vi-VN: 30 Chirp 3 HD, 4 Standard, 4 WaveNet, 2 Neural2 ([Google Cloud, voices](https://cloud.google.com/text-to-speech/docs/list-voices-and-types)).
    - Giá Google Cloud: Standard, WaveNet 4 USD / 1 triệu ký tự sau 4 triệu ký tự miễn phí; Neural2 16 USD; Chirp 3 HD 30 USD, sau 1 triệu ký tự miễn phí ([Google Cloud, pricing](https://cloud.google.com/text-to-speech/pricing)).
    - Azure có 2 giọng neural vi-VN, HoaiMy (nữ) và NamMinh (nam) ([Azure, language support](https://learn.microsoft.com/en-us/azure/ai-services/speech-service/language-support?tabs=tts)).
    - Tài liệu của Google và Azure không nêu giọng theo vùng miền.
  - Mô hình đọc chạy trên máy (P2, khi máy không có giọng tiếng Việt):
    - sherpa-onnx (Apache-2.0) chạy TTS offline trên Android và iOS ([sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)).
    - Giọng Piper `vi_VN-vais1000` học từ bộ dữ liệu CC BY 4.0, phải ghi công ([Piper, vais1000](https://huggingface.co/rhasspy/piper-voices/blob/main/vi/vi_VN/vais1000/medium/MODEL_CARD)).
    - Giọng `vivos` theo CC BY-NC-SA 4.0, không dùng thương mại được ([Piper, vivos](https://huggingface.co/rhasspy/piper-voices/blob/main/vi/vi_VN/vivos/x_low/MODEL_CARD)).
    - Mô hình làm app nặng thêm và chỉ có một giọng.
- **Nhạc nền và tệp trên máy (bản 2):** phát bằng trình phát của F14 (Media3 trên Android, phiên `playback` trên iOS, mục dưới). Người dùng chọn tệp bằng bộ chọn của hệ thống, không cần quyền đọc bộ nhớ:
  - Android: `ACTION_OPEN_DOCUMENT` ([Android, Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files));
  - iOS: `UIDocumentPickerViewController` ([Apple, UIDocumentPickerViewController](https://developer.apple.com/documentation/uikit/uidocumentpickerviewcontroller)).

  App lưu quyền truy cập tệp đã chọn, không chép tệp đi đâu. Nguồn nhạc đóng gói theo PRD mục 9.5; không lấy từ YouTube.
- **Phát nền (bản 2):**
  - Android dùng Media3 `MediaSessionService` ([Android](https://developer.android.com/media/media3/session/background-playback)) với foreground service loại `mediaPlayback` ([Android](https://developer.android.com/about/versions/14/changes/fgs-types-required)), và theo quy định âm thanh nền của Android 17 (mục 10).
  - iOS chỉ phát nền khi thật sự đang phát âm thanh, theo App Review Guideline 2.5.4 ([Apple](https://developer.apple.com/app-store/review/guidelines/)).

## 13. Giao diện, theme, tài nguyên

- **Theme theo Aodamn:** `core:designsystem/theme/` chỉ có `Colors.kt`, `Typography.kt`, `Shapes.kt`, `Theme.kt`, toàn `val` cấp file. UI import từng tên rồi đọc thẳng; không `MaterialTheme.*`, không mã hex hay `RoundedCornerShape(...)` ngoài theme ([theme của Aodamn](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/theme)).
- **Khác Aodamn (đã chốt, mục 18 việc 1; bản v2 chốt lại 19/12/2026):** Aodamn luôn dùng nền tối. Bản v2 "sen giấy dó" chỉ còn giao diện sáng (Khang chốt bỏ giao diện tối): `AppColors` một bản `LightAppColors`, trang đọc nền Tối dùng `ReaderDarkAppColors`; tầng `AppColors` vẫn giữ để đổi màu theo vai trò ở một chỗ. Trước v2: PRD cần giao diện sáng / tối / theo máy và nền giấy ngà cho màn đọc. Cách làm: bảng màu gốc vẫn là `val` phẳng trong `Colors.kt`; riêng màu theo vai trò (nền, chữ, viền, nhấn) gom vào `AppColors` có bản sáng và bản tối, cấp qua `LocalAppColors` trong `Theme`. Đây là tầng trung gian mà Aodamn đã bỏ; dự án cần vì có ba chế độ giao diện.
- **Cỡ chữ:** `Typography` dùng `sp` theo cỡ chữ hệ thống, không khoá cỡ chữ. Android 14 trở lên cho phóng chữ tới 200% ([Android](https://developer.android.com/about/versions/14/features)). Vùng chạm tối thiểu 48×48 dp trên Android ([Android](https://developer.android.com/guide/topics/ui/accessibility/apps)). Trên iOS, Apple ghi kích thước mặc định của nút là 44×44 pt và tối thiểu 28×28 pt ([Apple](https://developer.apple.com/design/human-interface-guidelines/accessibility)); app dùng 44×44 pt cho mọi nút.
- **Resources của Compose Multiplatform:**
  - chuỗi tiếng Việt ở `composeResources/values/strings.xml`;
  - icon Phosphor dạng vector XML vẫn dùng được, nên script sinh icon của Aodamn dùng lại được ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html)); Phosphor dùng cho thao tác chung, còn icon đồ vật gian thờ là bộ riêng `ic_hd_*` (mục 13.4);
  - font TTF tĩnh từng độ đậm, có đủ dấu tiếng Việt (theo quy trình `tools/fonts/` của Aodamn).
- **Preview:** từ Compose Multiplatform 1.10.0, annotation `@Preview` của AndroidX chạy được trong commonMain, cần target Android để xem ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-previews.html)). Preview `private`, bọc `Theme`, khung 360dp như Aodamn.
- **Trợ năng trên iOS:** Compose Multiplatform cho VoiceOver đọc được UI ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html)).

### 13.1 Bộ thiết kế đã chốt (28/11/2026)

- Bản v2 "sen giấy dó" (Khang duyệt 19/12/2026, thay theme bên dưới): nền là tranh giấy dó vẽ tay (`paper_backdrop.webp`, đứng yên khi chuyển màn), thẻ giấy khung vàng kim, men ngọc `#4A7550` làm màu chính, sen hồng `#B4574A` làm màu nhấn, 21 icon màu `hd_*`; một font Lora 400–700 (số Lora 700); chỉ giao diện sáng. Bàn giao, token, component, chuyển động: [`design/revamp-v2/`](design/revamp-v2/README.md); nguồn bản vẽ `~/reskin/figma-reskin/x-spiritual-v2`.
- Bản 14 (trước v2): theme "Lịch bloc xanh đỏ": kính mờ làm ngôn ngữ chính; hai hoa sen sau kính (sen hồng đỏ là dương lịch, súng xanh là âm lịch; vẽ vector chân thực có chuyển màu từ 30/11/2026, `plans/lotus-redesign.md`). Một font Archivo cho toàn app: Archivo 400–700 cho chữ, Archivo ExtraCondensed 800 cho số lịch, bộ đếm (Khang chốt 30/11/2026; trước đó Anton cho số, Spectral cho tiêu đề và lời khấn).
- 88 màn bản 1 và 6 màn mẫu bản 2, sơ đồ luồng, `flow.json`, quyết định thiết kế: [`design/user-flow.md`](design/user-flow.md). Icon và tài nguyên hình: [`design/assets.md`](design/assets.md). Chuyển động, rung, mức giảm chuyển động: [`design/motion-spec.md`](design/motion-spec.md).
- Token màu theo vai trò (Background, Surface, Primary, Accent, Text, Gold) nằm trong `THEMES['sen-giay']` của file nguồn thiết kế `~/reskin/figma-reskin/x-spiritual-v2/lib.py` (bản 14: `TOKENS` của `x-spiritual/lib.py`). Khi dựng `Colors.kt`, `AppColors` thì lấy từ đó, cách dùng ở `design/revamp-v2/tokens.md`.
- Token chuyển động (`motion.*`, `ease.*`, `spring.*`) và token rung (`haptic.*`) ở `design/motion-spec.md` mục 2–3. Chuyển động đặt ở `core:designsystem`; rung và mức chuyển động của hệ thống đi qua Manager ở `core:platform`.

### 13.2 Khác nhau giữa Android và iOS ở giao diện

Một bộ UI chung trong commonMain. Chỗ hai nền tảng khác nhau đi qua Manager (interface ở commonMain, bản cài đặt ở androidMain / iosMain, như mục "Manager" của `.claude/rules/architecture.md`):

| Việc | Chung | Android | iOS | Thiếu thì |
|---|---|---|---|---|
| Quay lại | `NavDisplay` + `PredictiveBackHandler`; Compose Multiplatform có `BackHandler`, `PredictiveBackHandler` đa nền tảng từ 1.8.0 ([CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)) | Back của hệ thống; từ Android 15, hoạt ảnh hệ thống của predictive back hiện cho app đã bật ([Android](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)) | Vuốt từ mép trái (cử chỉ của UIKit) | Tài liệu Navigation 3 của JetBrains không nêu cách nối cử chỉ iOS ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html)): làm thử ở bước dựng `AppNavDisplay` (mục 17) |
| Kính mờ | Một composable `AppGlass` | `Modifier.blur` chỉ chạy từ Android 12 ([Android](https://developer.android.com/develop/ui/compose/graphics/images/customize)); làm mờ phía sau tấm kính cần thư viện, đề xuất Haze, mặc định làm mờ từ Android 12 và vẽ lớp đục ở Android 11 trở xuống ([Haze](https://github.com/chrisbanes/haze/blob/2.1.0/docs/blur/index.md)) | Haze làm mờ trên iOS ([Haze](https://github.com/chrisbanes/haze/blob/2.1.0/README.md)) | Khang đã duyệt Haze ngày 28/11/2026 (mục 2, mục 18). Android 11 trở xuống dùng lớp đục mặc định của Haze |
| Rung | `HapticManager` với các token `haptic.*` | `HapticFeedbackConstants` chọn theo API level ([Android](https://developer.android.com/reference/android/view/HapticFeedbackConstants)) | `UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator` ([Apple](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator)) | Hằng số API 34 thay bằng `CLOCK_TICK` trên máy cũ |
| Mức chuyển động | `MotionManager` phát `StateFlow` mức chuyển động | `Settings.Global.ANIMATOR_DURATION_SCALE` ([Android](https://developer.android.com/reference/android/provider/Settings.Global#ANIMATOR_DURATION_SCALE)) | `UIAccessibility.isReduceMotionEnabled` ([Apple](https://developer.apple.com/documentation/uikit/uiaccessibility/isreducemotionenabled)) | Android 11 luôn ở mức Giảm (không có kính làm mờ) |
| Giữ màn hình sáng (chuỗi hạt, màn đọc) | `ScreenAwakeManager` | `keepScreenOn` ([Android](https://developer.android.com/develop/background-work/background-tasks/awake/screen-on)) | `UIApplication.isIdleTimerDisabled` ([Apple](https://developer.apple.com/documentation/uikit/uiapplication/isidletimerdisabled)) | |
| Chọn ngày âm, tháng năm, giờ | Bánh xe của app (`AppTimeWheel` từ Aodamn, thêm bánh xe ngày âm) | Như chung | Như chung | Hệ điều hành không có bộ chọn ngày âm; dùng một kiểu bánh xe cho cả giờ để hai nền tảng và mọi màn giống nhau |
| Chia sẻ ảnh, chữ | `ShareManager` | Sharesheet của Android | Share sheet của iOS | |
| Âm thanh pháp khí | `SoundManager`, âm lượng riêng, tắt tiếng | `SoundPool` | `AVAudioPlayer` + `mixWithOthers`; tuỳ chọn vẫn kêu khi gạt im lặng | |
| Đọc to (bản 2) | `SpeechManager`, tô câu theo mốc vị trí chữ | `TextToSpeech`, `onRangeStart` từ API 26 | `AVSpeechSynthesizer`, `willSpeakRangeOfSpeechString` | Máy không có giọng tiếng Việt: báo và mở cài đặt giọng đọc. Giọng vùng miền dùng audio đọc sẵn |
| Chọn tệp nhạc trên máy (bản 2) | Lưu đường dẫn tệp đã cấp quyền | `ACTION_OPEN_DOCUMENT` | `UIDocumentPickerViewController` | |
| Lưu ảnh tờ lịch, câu mỗi ngày | `ShareManager` | Ghi vào thư viện ảnh | Ghi vào Ảnh | iOS cần khai quyền ghi ảnh trong Info.plist: thêm quyền phải hỏi trước (`CLAUDE.md`) |
| Chọn ảnh người đã khuất (4.4, 4.12) | `PortraitManager` (mục 13.3), canh khung bằng Compose | Photo Picker (`PickVisualMedia`), không cần quyền | `PHPickerViewController`, không cần quyền thư viện ảnh | Không chụp ảnh trong app ở bản 1, nên không thêm quyền camera |
| Shader (quầng lửa) | Một hiệu ứng, hai bản shader (mục 13.5); lật trang làm bằng Lottie | AGSL `RuntimeShader`, Android 13 trở lên | Skia `RuntimeEffect` qua Skiko | Android 11, 12: gradient tròn, không shader |
| Icon app, màn chờ, icon thông báo | Một nguồn SVG, xuất bằng script (mục 13.4) | Adaptive icon có lớp đơn sắc; icon màn chờ 288 dp; icon thông báo một màu | AppIcon 1024 sáng, tối, tô màu; ảnh LaunchScreen | Kiểm đủ cặp bằng `design/assets/check_assets.py` |
| Màn mở app | Màn 1.1 (Compose) nối tiếp màn của hệ thống, cùng màu nền | Màn splash của hệ thống từ Android 12 ([Android](https://developer.android.com/develop/ui/views/launch/splash-screen)) | Launch screen tĩnh ([Apple](https://developer.apple.com/documentation/xcode/specifying-your-apps-launch-screen)) | |
| Vùng an toàn | `WindowInsets` của Compose; thanh tab nổi đặt trên thanh điều hướng / vạch home | | | |
| Thông báo, báo thức chính xác, widget, âm thanh | Bộ tính lịch nhắc, ảnh chụp dữ liệu widget | Mục 10–12 | Mục 10–12 | Màn 9.10 (quyền báo thức chính xác) chỉ có trên Android |

### 13.3 Ảnh người đã khuất (4.4, 4.10–4.12)

- `PortraitManager` (interface ở commonMain, bản Android và iOS như mục "Manager" của `.claude/rules/architecture.md`): mở bộ chọn ảnh, trả ảnh đã giải mã thu nhỏ (cạnh dài tối đa 1 600 px để không tràn bộ nhớ), nhận khung cắt và ghi tệp.
- Bộ chọn ảnh, không cần quyền:
  - Android: Photo Picker qua `ActivityResultContracts.PickVisualMedia` với `ImageOnly`. Photo Picker cho app truy cập đúng ảnh người dùng chọn thay vì cả thư viện; có trên Android 11 trở lên khi máy nhận cập nhật thành phần hệ thống; thiếu thì thư viện tự mở `ACTION_OPEN_DOCUMENT` ([Android, Photo picker](https://developer.android.com/training/data-storage/shared/photo-picker)).
  - iOS: `PHPickerViewController`, lọc ảnh, chọn 1. App không cần xin quyền thư viện ảnh khi dùng picker này ([Apple, Selecting photos and videos in iOS](https://developer.apple.com/documentation/photokit/selecting-photos-and-videos-in-ios)), nên không thêm `NSPhotoLibraryUsageDescription`.
- Canh khung (4.11): Compose chung cho hai nền tảng: kéo, chụm phóng to, xoay 90°; khung vòm tỉ lệ 4:5; ảnh luôn phủ kín khung (thả tay mà hở thì lò xo kéo về).
- Ghi tệp: vẽ phần đã cắt ra ảnh 960 × 1 200 px, JPEG chất lượng 85, vào thư mục riêng của app (`portraits/<id>.jpg`); Room chỉ lưu đường dẫn tương đối (`Deceased.photoPath`). Ảnh được mã hoá lại từ điểm ảnh nên không mang theo EXIF (vị trí, máy chụp).
- Quyền truy cập ảnh gốc: Android cấp tới khi khởi động lại máy nếu không giữ quyền lâu dài ([Android, Photo picker](https://developer.android.com/training/data-storage/shared/photo-picker)); app chép ảnh ngay sau khi chọn nên không cần giữ quyền.
- Đen trắng (P1): lọc khi vẽ bằng `ColorMatrix.setToSaturation(0f)` của Compose, chạy chung hai nền tảng ([Android, ColorMatrix](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/ColorMatrix)); lưu kèm cờ, không ghi đè ảnh.
- Sao lưu (F12): file sao lưu có thư mục `portraits/`, công tắc "Kèm ảnh" bật sẵn; khôi phục thay toàn bộ như dữ liệu khác (quyết định đã chốt số 2 trong `design/user-flow.md`).
- Gỡ ảnh: tệp chuyển vào thư mục tạm, xoá hẳn khi toast "Hoàn tác" hết hạn; xoá người đã khuất thì xoá luôn ảnh.

### 13.4 Icon và tài nguyên hình

Chi tiết, danh sách và nơi dùng: [`design/assets.md`](design/assets.md); tệp xuất sẵn ở [`design/assets/`](design/assets/).

- 21 icon màu `hd_*.webp` (từ 20 dp), bộ nét `ic_hd_*` (vector XML, dưới 20 dp), tranh nền `paper_backdrop.webp` và dấu app `ill_app_mark.webp` (bản v2, `design/revamp-v2/assets.md`) đặt ở `core:designsystem/src/commonMain/composeResources/drawable/`; bản 14 dùng thêm hình vector `ill_lotus_red`, `ill_lotus_blue`, `ill_lotus_lamp`, `ill_portrait_lantern` (đã gỡ). Compose Multiplatform đọc vector XML của Android trên cả hai nền tảng ([Kotlin, resources setup](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html)), nên một tệp phục vụ cả Android và iOS.
- Phần riêng từng nền tảng nằm ngoài `composeResources`:
  - Android: adaptive icon có lớp đơn sắc, icon màn chờ, icon thông báo, icon cho widget Glance, ảnh xem trước widget cho Android 11;
  - iOS: AppIcon sáng, tối, tô màu; ảnh LaunchScreen; icon trong Widget Extension.
- Kiểm đủ cặp: `python3 docs/design/assets/check_assets.py` (manifest, kích thước ảnh, XML hợp lệ). Đề xuất gọi script này trong `tools/check-rules.sh` khi dựng dự án.

### 13.5 Chuyển động vật lý (motion-spec mục 13)

| Kỹ thuật | Dùng cho | Android | iOS | Ghi chú |
|---|---|---|---|---|
| Vòng khung hình `withFrameNanos` + tích phân tự viết ở commonMain | Khói, tàn rơi, con lắc (tua, chuông), mõ nảy khi gõ dồn (cộng xung vào lò xo) | Chung | Chung | `withFrameNanos` cho thời gian của khung hình ([Android, Value-based animations](https://developer.android.com/develop/ui/compose/animation/value-based)) |
| `Animatable` + `spring()`; `animateDecay` với `VelocityTracker` | Hạt về nấc, dùi, cánh sen, trang kinh nhả tay | Chung | Chung | Tham số damping, stiffness ([Android, Customize animations](https://developer.android.com/develop/ui/compose/animation/customize)); vận tốc lúc nhả tay đưa vào hoạt ảnh tiếp theo ([Android, Advanced animation: gestures](https://developer.android.com/develop/ui/compose/animation/advanced)) |
| Shader (tuỳ chọn) | Quầng lửa sáng hắt lên vật gần | AGSL `RuntimeShader`, dùng từ Android 13 ([Android, AGSL](https://developer.android.com/develop/ui/views/graphics/agsl)) | `org.jetbrains.skia.RuntimeEffect.makeForShader` + `RuntimeShaderBuilder` của Skiko ([Skiko v0.157.0, RuntimeEffect.kt](https://github.com/JetBrains/skiko/blob/v0.157.0/skiko/src/commonMain/kotlin/org/jetbrains/skia/RuntimeEffect.kt)) | Hai bản shader viết theo cùng thuật toán. Android 11, 12 không có AGSL: quầng lửa bằng gradient tròn. Lật trang dùng Lottie (dòng dưới), không dùng shader |
| Lottie qua Compottie (bản 1) | Chuyển động vector có kịch bản cố định do người thiết kế làm sẵn: hoa sen nở, khép (1.1, vào màn, thiền), đèn hoa sen thắp ở màn mở app, triện đóng dấu (sắm lễ, đủ mục tiêu), lật trang (chế độ Lật trang, progress theo ngón tay), thắp hoa đăng (P2) | `compottie-lite` | `compottie-lite` | MIT, bản 2.3.3 ngày 05/10/2026 ([Compottie](https://github.com/alexzhirkevich/compottie)). Cách dùng, quy tắc làm tệp, bản giảm: dưới bảng. Khang chốt thêm ở bản 1 ngày 28/11/2026 (mục 18, việc 11) |

- Lottie hay code:
  - Lottie (Compottie): chuyển động có kịch bản cố định, người thiết kế làm và chỉnh được mà không sửa code.
  - Code (vật lý ở motion-spec mục 13): chuyển động phản hồi thao tác hoặc chạy theo thời gian thật: mõ nảy và dùi (cộng xung khi gõ dồn), chuỗi hạt và tua, khói, tàn nhang theo thời lượng thiền, chuông theo đường bao âm, gió thổi lửa.
- Cách dùng Compottie: tệp JSON đặt ở `composeResources/files/lottie/`, dùng chung cho Android và iOS; đọc bằng `Res.readBytes(...)` rồi `rememberLottieComposition { LottieCompositionSpec.JsonString(...) }`, vẽ bằng `rememberLottiePainter(composition, progress = { ... })`; chạy theo thời gian bằng `animateLottieCompositionAsState` hoặc `LottieAnimatable`, hoặc tự đưa progress vào (lật trang theo ngón tay, nhả tay thì `spring.page` đẩy progress về 0 hoặc 1) ([README 2.3.3](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md)). Cách đọc tệp này không cần module `compottie-resources`.
- Quy tắc làm tệp Lottie (gợi ý của người viết): chỉ dùng tính năng có trong bảng hỗ trợ của Compottie ([supported_features.md](https://github.com/alexzhirkevich/compottie/blob/2.3.3/supported_features.md)); không dùng expressions vì dùng bản lite; chỉ vector, không nhúng ảnh raster; khung đầu và khung cuối là trạng thái đứng yên dùng được làm ảnh tĩnh.
- Bản giảm và máy yếu cho Lottie:
  - mức Giảm và Tối thiểu (motion-spec mục 4): không chạy, vẽ khung cuối (trạng thái đứng yên); lật trang đổi sang trượt ngang 150 ms (mức Giảm) hoặc đổi trang ngay (Tối thiểu);
  - máy báo bộ nhớ thấp, Android 11, chế độ tiết kiệm pin: như mức Giảm;
  - mỗi màn chỉ một Lottie chạy cùng lúc; dừng khi ra khỏi màn hình hoặc app vào nền;
  - đọc tệp lỗi (`rememberLottieComposition` trả null hoặc `isFailure`): vẽ hình tĩnh tương ứng (icon màu `hd_*`, dấu app), không để trống.
- Hiệu năng: đọc trạng thái hoạt ảnh trong lambda vẽ (`drawBehind`, `Canvas`, `graphicsLayer`) để không dựng lại composable mỗi khung ([Android, Compose performance](https://developer.android.com/develop/ui/compose/performance/bestpractices)); ngân sách và cách đo ở motion-spec mục 12, 13.6.
- Mức chuyển động (Đầy đủ / Giảm / Tối thiểu) lấy từ `MotionManager` (mục 13.2), thêm cờ tiết kiệm pin; bảng bản giảm của từng vật ở motion-spec mục 13.5.

## 14. Log, analytics, báo crash

- **Log:** giữ interface `Tag` của Aodamn; `Timber.tag(tag)` đổi thành logger Kermit gắn tag. Composable lấy tag từ `LocalTag.current`. Không `println`.
- **Analytics và báo crash:** interface ở `core:common`, bản đầu chỉ ghi log. SDK chờ chốt (PRD câu hỏi 9). Stack trace Kotlin trên iOS phải đọc được trong báo cáo crash.
- Không gửi thông tin định danh, không gửi nội dung người dùng tự nhập (PRD mục 13).

## 15. Kiểm thử và kiểm tra rule

- **Theo Aodamn:**
  - unit test ở `commonTest`, dùng fake tại biên interface Repository, không mock UseCase hay class final;
  - ưu tiên UseCase, ViewModel (Intent → State / Effect), mapper, quy tắc thuần;
  - logic test được thì viết test cùng lúc với code.
- **Bộ test bắt buộc riêng của dự án:**
  - âm lịch 1900–2100 so với fixture;
  - bộ tính lịch nhắc, gồm ngân sách 64 thông báo của iOS;
  - Prefs JSON: mặc định, đọc ghi hai chiều, JSON hỏng;
  - migration của Room.
- **Kiểm rule:** `tools/check-rules.sh` port từ [Aodamn](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/tools/check-rules.sh), đường dẫn đổi sang nhiều module, thêm các check của KMP. Lệnh phải ra 0 vi phạm.
- **Code do agent viết** (kể cả Claude tự viết): trước khi báo xong, chạy bước review khớp với phần code đã đụng, không mặc định chạy cả 4:
  - code Compose → skill `jetpack-compose-performance`;
  - I/O, luồng, việc nền (receiver, thông báo, báo thức, âm thanh, widget) → skill `anr-audit-and-fix`;
  - logic (ViewModel, UseCase, Repository, mapper, âm lịch, lịch nhắc) → `/code-review`;
  - thêm hoặc sửa code đáng kể → `/simplify`;
  - chỉ tài liệu, chuỗi, asset → bỏ qua.

  Bảng thi hành nằm trong `CLAUDE.md` mục "Skills và agent".

## 16. Tái sử dụng từ Aodamn

Link trỏ tới commit `1815a6c`.

| Aodamn | Đích | Cách mang sang |
|---|---|---|
| [`utils/CoroutineExt.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/CoroutineExt.kt) | `core:common` | Giữ nguyên (Kotlin thuần) |
| [`utils/Tag.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/Tag.kt) | `core:common` | Giữ nguyên |
| [`presentation/base/BaseViewModel.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/base/BaseViewModel.kt) | `core:ui` | Giữ nguyên (ViewModel của lifecycle có bản KMP) |
| [`presentation/effects/LaunchedWithLifecycleEffect.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/effects/LaunchedWithLifecycleEffect.kt) | `core:ui` | Giữ nguyên (lifecycle-runtime-compose có bản KMP) |
| [`presentation/components/AppTagProvider.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components/AppTagProvider.kt) | `core:ui` | Giữ nguyên |
| [`utils/NavExt.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/NavExt.kt) | `core:ui` | Timber → Kermit |
| [`presentation/navigation/AppNavDisplay.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/navigation/AppNavDisplay.kt) | `shared` | Thêm `SavedStateConfiguration`; `K::class.java.simpleName` → `K::class.simpleName`; bỏ hộp thoại mất mạng |
| [`presentation/components/AppModifiers.kt`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components/AppModifiers.kt) | `core:designsystem` | `System.currentTimeMillis()` (chỉ có trên JVM) → `TimeSource.Monotonic` |
| [`data/local/datastore/`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/data/local/datastore/DataStoreManager.kt) | `core:datastore` | Giữ `JsonPrefs`, `PrefsJson`; đổi cách tạo DataStore sang API đa nền tảng |
| [`presentation/theme/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/theme) | `core:designsystem` | Giữ cách tổ chức; thay bảng màu, font; thêm sáng / tối nếu được duyệt |
| [`presentation/components/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components) (AppButton, AppTopBar, AppSheet, AppToast, AppOptionRow, AppTimeWheel, AppSlider) | `core:designsystem` | `R.drawable` → `Res.drawable`; `stringResource` của Compose Multiplatform; bỏ phần chỉ có trên Android |
| [`screens/language/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/screens/language) | Mọi `feature:*` | Khung mẫu cho màn mới |
| [`tools/check-rules.sh`](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/tools/check-rules.sh) | `tools/` | Đã port sẵn trong bộ khởi tạo |
| [`tools/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/tools) (icons, fonts) | `tools/` | Đổi đích xuất sang `composeResources/` |
| [`.claude/skills/`](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/.claude/skills) (unit-testing, kotlin-review, compose-optimizer, design-tokens, gradle-module) | `.claude/skills/` | Chép rồi sửa mục ghi chú dự án cho KMP và nhiều module |

**Không mang sang:**

- `ads/` (chưa cần module ads).
- `AodActivity` và phần chạy AOD.
- Manager thiết bị (pin, cảm biến, ánh sáng…).
- `LanguageManager` / `AppLanguageProvider` (app chỉ có tiếng Việt).
- `NetworkManager` + hộp thoại mất mạng (app chạy offline).
- Retrofit (thay bằng Ktor).
- Các trang quyền riêng của Xiaomi trong `ContextExt.kt` (mang sang khi cần).

## 17. Thứ tự khởi tạo dự án

1. Tạo repo; chép bộ khởi tạo này vào gốc repo (`CLAUDE.md`, `.claude/rules/`, `docs/`, `gradle/libs.versions.toml`, `tools/`, `.gitignore`).
2. Dựng khung Gradle: `settings.gradle.kts`, `build-logic` (convention plugin cho module KMP library, module có Compose, module feature, `androidApp`), các module rỗng theo mục 3, `androidApp`, `iosApp`.
3. Port phần nền từ Aodamn theo bảng mục 16.
4. **Spike kỹ thuật** trước khi làm tính năng, mỗi spike là một nhánh nhỏ:
   - Navigation 3 trên iOS với `SavedStateConfiguration`;
   - widget iOS đọc App Group và widget Android đổi ngày lúc 0:00;
   - thông báo: ngân sách 64 thông báo trên iOS, báo thức chính xác trên Android, chuông bằng âm thanh thông báo, foreground service cho chuông giữa buổi thiền;
   - độ trễ âm thanh gõ mõ trên máy tầm trung;
   - Room 3 với driver đóng gói trên iOS;
   - render `@Preview` của module KMP.
5. Âm lịch (lúc đó là `core:calendar`, nay là package `calendar` của `core:domain`) cùng bộ test 1900–2100.
6. Làm tính năng theo PRD; mỗi tính năng có spec riêng ở `docs/features/` (khung ở `docs/features/README.md`).

## 18. Quyết định chờ chốt

Việc 1–6, 9, 12 chốt ngày 28/11/2026: Khang uỷ quyền Claude chọn phương án tốt nhất (`plans/build-plan.md` mục 10).

| # | Câu hỏi | Đề xuất của người viết |
|---|---|---|
| 1 | Giao diện sáng / tối (khác Aodamn) | **Đã chốt:** `AppColors` sáng / tối qua `LocalAppColors`; bảng màu gốc vẫn là `val` phẳng. Lý do: PRD cần sáng / tối / theo máy và nền ngà cho màn đọc. **Chốt lại 19/12/2026 (bản v2):** bỏ giao diện tối, `AppColors` chỉ còn bản sáng (+ `ReaderDarkAppColors` cho trang đọc nền Tối) |
| 2 | minSdk 30 (Aodamn) hay 26 (PRD) | **Đã chốt:** 30. Lý do: spec, AVD kiểm và bản thay thế (Android 11 nền đục) đều tính từ API 30; hạ xuống 26 thì thêm quyền ghi ảnh cho Android 8–9 (lưu ảnh không cần quyền chỉ từ Android 10, shared-platform mục 2) và AVD API 26. Xem lại khi có số liệu thiết bị của người dùng |
| 3 | Material3 1.9.0 (ổn định) hay 1.12.0-alpha03 (đi cặp CMP 1.12.2) | **Đã chốt:** 1.9.0; như Aodamn, hạn chế dùng component Material trực tiếp. Lý do: bản ổn định; Haze 2.1.0 build với material3 1.9.0 (mục 2) |
| 4 | AGP 9.3.1 (trong dải KGP) hay 9.5.x như Aodamn | **Đã chốt:** 9.3.1, nâng khi bảng tương thích của Kotlin có 9.5 |
| 5 | Có dùng `internal` không (Aodamn cấm `internal`) | **Đã chốt:** cho phép `internal` với class cài đặt trong module (RepositoryImpl, DAO, entity), vì nhiều module thì `internal` mới có tác dụng; composable và giá trị theme vẫn chỉ `private` / public (rule `conventions.md`) |
| 6 | `USE_EXACT_ALARM` hay `SCHEDULE_EXACT_ALARM` | **Đã chốt:** `USE_EXACT_ALARM`; dự phòng `SCHEDULE_EXACT_ALARM` + màn 9.10 nếu Google Play không duyệt. Cách khai cụ thể chốt ở spike báo thức chính xác (`plans/build-plan.md` M4) |
| 7 | SDK analytics và báo crash | Chưa thêm ở bản 1 |
| 8 | Nơi host gói nội dung cập nhật | **Để sau bản 1 (26/12/2026):** chưa có nơi đặt gói, `checkForUpdate` trả "không có bản mới", app dùng gói đóng sẵn `0.2.0` (đã có ngày nghỉ lễ 2026, 2027). Trước Tết 2028 cần gói mới hoặc bản app mới |
| 9 | Package (`com.decoutkhanqindev.<app>`) | **Đã chốt:** `com.decoutkhanqindev.hoadang` (tên app "Hoa Đăng", PRD mục 14.4) |
| 10 | Thêm thư viện Haze cho kính mờ đa nền tảng | Đã duyệt ngày 28/11/2026: Haze 2.1.0 (Apache-2.0), module `haze` + `haze-blur` (mục 2, mục 13.2) |
| 11 | Thêm Compottie (Lottie đa nền tảng) | Đã chốt 28/11/2026 (Khang): thêm ở bản 1. Compottie 2.3.3 (MIT), module `compottie-lite`, đã ghi vào `gradle/libs.versions.toml` (mục 2, mục 13.5) |
| 12 | Koin cho UseCase: mục 7 ghi mỗi module một Koin module, rule `architecture.md` cấm Koin trong `core:domain` | **Đã chốt:** `core:domain` không có Koin module; `domainModule` (factory UseCase) đặt ở `shared`, composition root. Test luồng ở `shared` thay `dataModule` bằng Repository giả mà vẫn dùng UseCase thật |

## Nguồn

Repo tham chiếu (commit `1815a6c`, 21/11/2026):

- [Aodamn](https://github.com/decoutkhanqindev/Aodamn)
- [Aodamn: CLAUDE.md](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/CLAUDE.md)
- [Aodamn: app/build.gradle.kts](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/build.gradle.kts)
- [Aodamn: CoroutineExt.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/CoroutineExt.kt)
- [Aodamn: Tag.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/Tag.kt)
- [Aodamn: NavExt.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/utils/NavExt.kt)
- [Aodamn: BaseViewModel.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/base/BaseViewModel.kt)
- [Aodamn: LaunchedWithLifecycleEffect.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/effects/LaunchedWithLifecycleEffect.kt)
- [Aodamn: AppTagProvider.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components/AppTagProvider.kt)
- [Aodamn: AppNavDisplay.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/navigation/AppNavDisplay.kt)
- [Aodamn: AppModifiers.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components/AppModifiers.kt)
- [Aodamn: DataStoreManager.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/data/local/datastore/DataStoreManager.kt)
- [Aodamn: PrefsJson.kt](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/data/local/datastore/PrefsJson.kt)
- [Aodamn: presentation/theme/](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/theme)
- [Aodamn: presentation/components/](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/components)
- [Aodamn: screens/language/](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/app/src/main/java/com/decoutkhanqindev/aodamn/presentation/screens/language)
- [Aodamn: tools/check-rules.sh](https://github.com/decoutkhanqindev/Aodamn/blob/1815a6c6ad207abeed6192b72190cdf002ec10ee/tools/check-rules.sh)
- [Aodamn: tools/](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/tools)
- [Aodamn: .claude/skills/](https://github.com/decoutkhanqindev/Aodamn/tree/1815a6c6ad207abeed6192b72190cdf002ec10ee/.claude/skills)

Kotlin, Compose Multiplatform, Koin (đọc ngày 27/11/2026):

- [Kotlin: Configure a Gradle project (bảng tương thích KGP)](https://kotlinlang.org/docs/gradle-configure-project.html)
- [Updating multiplatform projects with Android apps to use AGP 9](https://kotlinlang.org/docs/multiplatform/multiplatform-project-agp-9-migration.html)
- [Compose Multiplatform compatibility and versioning](https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html)
- [Compose Multiplatform CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)
- [Navigation 3 in Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html)
- [Compose Multiplatform resources usage](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-usage.html)
- [Compose Multiplatform previews](https://kotlinlang.org/docs/multiplatform/compose-previews.html)
- [Support for iOS accessibility features](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html)
- [Expected and actual declarations](https://kotlinlang.org/docs/multiplatform/multiplatform-expect-actual.html)
- [Koin: KMP Platform Integration](https://insert-koin.io/docs/reference/koin-mp/kmp)

Maven (metadata đọc ngày 27/11/2026):

- [org.jetbrains.compose.material3:material3](https://repo1.maven.org/maven2/org/jetbrains/compose/material3/material3/maven-metadata.xml)
- [org.jetbrains.androidx.navigation3:navigation3-ui](https://repo1.maven.org/maven2/org/jetbrains/androidx/navigation3/navigation3-ui/maven-metadata.xml)
- [org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-navigation3](https://repo1.maven.org/maven2/org/jetbrains/androidx/lifecycle/lifecycle-viewmodel-navigation3/maven-metadata.xml)
- [io.insert-koin:koin-bom](https://repo1.maven.org/maven2/io/insert-koin/koin-bom/maven-metadata.xml)
- [kotlinx-coroutines-core](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-coroutines-core/maven-metadata.xml)
- [kotlinx-serialization-json](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-serialization-json/maven-metadata.xml)
- [kotlinx-datetime](https://repo1.maven.org/maven2/org/jetbrains/kotlinx/kotlinx-datetime/maven-metadata.xml)
- [KSP Gradle plugin](https://repo1.maven.org/maven2/com/google/devtools/ksp/com.google.devtools.ksp.gradle.plugin/maven-metadata.xml)
- [Kermit](https://repo1.maven.org/maven2/co/touchlab/kermit/maven-metadata.xml)
- [Ktor client core](https://repo1.maven.org/maven2/io/ktor/ktor-client-core/maven-metadata.xml)
- [androidx.activity:activity-compose](https://dl.google.com/android/maven2/androidx/activity/activity-compose/maven-metadata.xml)
- [androidx.core:core-ktx](https://dl.google.com/android/maven2/androidx/core/core-ktx/maven-metadata.xml)
- [androidx.glance:glance-appwidget](https://dl.google.com/android/maven2/androidx/glance/glance-appwidget/maven-metadata.xml)
- [androidx.work:work-runtime-ktx](https://dl.google.com/android/maven2/androidx/work/work-runtime-ktx/maven-metadata.xml)
- [androidx.media3:media3-session](https://dl.google.com/android/maven2/androidx/media3/media3-session/maven-metadata.xml)

Android và Google Play (đọc ngày 27/11/2026):

- [About Android Gradle plugin (bảng API level, Gradle tối thiểu)](https://developer.android.com/build/releases/about-agp)
- [The Android-KMP Library Gradle Plugin](https://developer.android.com/kotlin/multiplatform/plugin)
- [Room 3.0 release notes](https://developer.android.com/jetpack/androidx/releases/room3)
- [Room: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/room)
- [DataStore: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/datastore)
- [Auto Backup for Apps](https://developer.android.com/identity/data/autobackup)
- [Notification runtime permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)
- [Changes to SCHEDULE_EXACT_ALARM in Android 14](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- [Optimize for Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
- [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms)
- [Android 17: Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- [Create an app widget with Glance](https://developer.android.com/develop/ui/compose/glance/create-app-widget)
- [Manage and update GlanceAppWidget](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)
- [Media3: Background playback](https://developer.android.com/media/media3/session/background-playback)
- [Foreground service types are required](https://developer.android.com/about/versions/14/changes/fgs-types-required)
- [Android 14 features (phóng chữ 200%)](https://developer.android.com/about/versions/14/features)
- [Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Google Play: Exact Alarm Permission policy](https://support.google.com/googleplay/android-developer/answer/9888170?hl=en)
- [Google Play: Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Add support for the predictive back gesture](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture) (đọc ngày 28/11/2026)
- [Customize an image: blur (Compose)](https://developer.android.com/develop/ui/compose/graphics/images/customize) (28/11/2026)
- [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants) (28/11/2026)
- [Settings.Global, ANIMATOR_DURATION_SCALE](https://developer.android.com/reference/android/provider/Settings.Global#ANIMATOR_DURATION_SCALE) (28/11/2026)
- [Keep the screen on](https://developer.android.com/develop/background-work/background-tasks/awake/screen-on) (28/11/2026)
- [Splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen) (28/11/2026)

Apple (đọc ngày 27/11/2026):

- [UILocalNotification (giới hạn 64 thông báo)](https://developer.apple.com/documentation/uikit/uilocalnotification)
- [UNCalendarNotificationTrigger](https://developer.apple.com/documentation/usernotifications/uncalendarnotificationtrigger)
- [UNNotificationSound](https://developer.apple.com/documentation/usernotifications/unnotificationsound)
- [Creating a widget extension](https://developer.apple.com/documentation/widgetkit/creating-a-widget-extension)
- [Keeping a widget up to date](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date)
- [Creating accessory widgets and watch complications](https://developer.apple.com/documentation/widgetkit/creating-accessory-widgets-and-watch-complications)
- [Button init(intent:label:)](https://developer.apple.com/documentation/swiftui/button/init%28intent:label:%29)
- [Configuring app groups](https://developer.apple.com/documentation/xcode/configuring-app-groups)
- [Configuring your app for media playback](https://developer.apple.com/documentation/avfoundation/configuring-your-app-for-media-playback)
- [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/)
- [Human Interface Guidelines: Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)
- [UIImpactFeedbackGenerator](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator) (đọc ngày 28/11/2026)
- [isReduceMotionEnabled](https://developer.apple.com/documentation/uikit/uiaccessibility/isreducemotionenabled) (28/11/2026)
- [isIdleTimerDisabled](https://developer.apple.com/documentation/uikit/uiapplication/isidletimerdisabled) (28/11/2026)
- [Specifying your app's launch screen](https://developer.apple.com/documentation/xcode/specifying-your-apps-launch-screen) (28/11/2026)

Âm lịch:

- [Hồ Ngọc Đức, Thuật toán tính âm lịch (bản đăng tại xemamlich.uhm.vn)](https://www.xemamlich.uhm.vn/calrules.html)

Thư viện Haze, bản 2.1.0 (đọc ngày 28/11/2026):

- [Haze README](https://github.com/chrisbanes/haze/blob/2.1.0/README.md)
- [Haze, Blur](https://github.com/chrisbanes/haze/blob/2.1.0/docs/blur/index.md)
- [libs.versions.toml của Haze 2.1.0](https://github.com/chrisbanes/haze/blob/2.1.0/gradle/libs.versions.toml)
- [Maven Central: haze-blur](https://repo1.maven.org/maven2/dev/chrisbanes/haze/haze-blur/maven-metadata.xml)

Âm thanh và đọc to (đọc ngày 28/11/2026):

- [Android, SoundPool](https://developer.android.com/reference/android/media/SoundPool)
- [Apple, prepareToPlay](https://developer.apple.com/documentation/avfaudio/avaudioplayer/preparetoplay%28%29)
- [Apple, mixWithOthers](https://developer.apple.com/documentation/avfaudio/avaudiosession/categoryoptions-swift.struct/mixwithothers)
- [Android, TextToSpeech](https://developer.android.com/reference/android/speech/tts/TextToSpeech)
- [Android, UtteranceProgressListener](https://developer.android.com/reference/android/speech/tts/UtteranceProgressListener)
- [Android, Voice](https://developer.android.com/reference/android/speech/tts/Voice)
- [Apple, AVSpeechSynthesizer](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizer)
- [Apple, AVSpeechUtterance](https://developer.apple.com/documentation/avfaudio/avspeechutterance)
- [Apple, willSpeakRange](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizerdelegate/speechsynthesizer%28_:willspeakrangeofspeechstring:utterance:%29)
- [TextToSpeechKt](https://github.com/Marc-JB/TextToSpeechKt)
- [FPT.AI, Text to Speech](https://docs.fpt.ai/docs/vi/speech/api/text-to-speech)
- [Google Cloud, voices](https://cloud.google.com/text-to-speech/docs/list-voices-and-types)
- [Google Cloud, pricing](https://cloud.google.com/text-to-speech/pricing)
- [Azure, language support](https://learn.microsoft.com/en-us/azure/ai-services/speech-service/language-support?tabs=tts)
- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)
- [Piper, vais1000](https://huggingface.co/rhasspy/piper-voices/blob/main/vi/vi_VN/vais1000/medium/MODEL_CARD)
- [Piper, vivos](https://huggingface.co/rhasspy/piper-voices/blob/main/vi/vi_VN/vivos/x_low/MODEL_CARD)
- [Android, Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files)
- [Apple, UIDocumentPickerViewController](https://developer.apple.com/documentation/uikit/uidocumentpickerviewcontroller)
- [Apple, postUtteranceDelay](https://developer.apple.com/documentation/avfaudio/avspeechutterance/postutterancedelay)
- [Apple, AVSpeechSynthesizerDelegate](https://developer.apple.com/documentation/avfaudio/avspeechsynthesizerdelegate)

Ảnh, tài nguyên hình, chuyển động vật lý (đọc ngày 28/11/2026):

- [Android, Photo picker](https://developer.android.com/training/data-storage/shared/photo-picker)
- [Apple, Selecting photos and videos in iOS](https://developer.apple.com/documentation/photokit/selecting-photos-and-videos-in-ios)
- [Android, ColorMatrix (Compose)](https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/ColorMatrix)
- [Kotlin, Compose Multiplatform resources setup](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html)
- [Android, Value-based animations](https://developer.android.com/develop/ui/compose/animation/value-based)
- [Android, Customize animations](https://developer.android.com/develop/ui/compose/animation/customize)
- [Android, Advanced animation: gestures](https://developer.android.com/develop/ui/compose/animation/advanced)
- [Android, AGSL](https://developer.android.com/develop/ui/views/graphics/agsl)
- [Skiko v0.157.0, RuntimeEffect.kt](https://github.com/JetBrains/skiko/blob/v0.157.0/skiko/src/commonMain/kotlin/org/jetbrains/skia/RuntimeEffect.kt)
- [Compottie](https://github.com/alexzhirkevich/compottie)
- [Compottie 2.3.3, README](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md)
- [Compottie 2.3.3, libs.versions.toml](https://github.com/alexzhirkevich/compottie/blob/2.3.3/gradle/libs.versions.toml)
- [Compottie 2.3.3, supported_features.md](https://github.com/alexzhirkevich/compottie/blob/2.3.3/supported_features.md)
- [Maven Central: compottie-lite](https://repo1.maven.org/maven2/io/github/alexzhirkevich/compottie-lite/maven-metadata.xml)
- [Android, Compose performance best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)
