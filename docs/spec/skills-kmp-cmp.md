# Skill Android dùng cho Hoa Đăng (Kotlin Multiplatform + Compose Multiplatform)

Rà 43 skill của bộ `android/skills` (`android skills list`, ngày 28/11/2026) xem skill nào áp được cho dự án KMP + CMP, áp ở source set nào. Dùng cho giai đoạn code, test, review sau này (test-plan mục 9). Chưa code.

Cách kiểm: đọc mô tả và phần đầu `SKILL.md` của từng skill, lấy các API / thư viện skill dựa vào, rồi đối chiếu với mã nguồn hoặc metadata của artifact đa nền tảng trên Maven (mục 3). Skill nào dựa trên API mà Compose Multiplatform cũng có ở `commonMain` thì mới ghi "Dùng ngay"; không kiểm được thì không khẳng định.

| Nhóm | Ý nghĩa |
|---|---|
| Dùng ngay | Áp cho code chung (`commonMain`), kèm phần Android; ghi rõ giới hạn |
| Chỉ phần Android | Chỉ áp cho `androidMain` / `androidApp`; iOS dùng cách tương đương ghi ở cột cuối |
| Không áp dụng | Tính năng không có trong PRD bản 1–2, hoặc chỉ dành cho View, TV, xe, đồng hồ, kính |

## 1. Skill áp được

| Skill | Nhóm | Source set | Giới hạn / ghi chú; cách tương đương cho iOS |
|---|---|---|---|
| `jetpack-compose-performance` | Dùng ngay | `commonMain` (composable, modifier, theme), `androidMain` | Nguyên tắc ổn định, bỏ qua recompose, `remember` / `derivedStateOf`, khoá của danh sách lười, lambda ổn định áp cho Compose Multiplatform vì cùng runtime Compose. Phần đo bằng Layout Inspector, Perfetto, baseline profile chỉ có ở Android; iOS đo bằng Instruments của Xcode (Time Profiler) trên Mac. Là bước review "perf" trong test-plan mục 9 |
| `navigation-3` | Dùng ngay, trừ phần Android | `commonMain` (`AppDestination`, `AppNavDisplay`, `MainNavDisplay`, `entryProvider`, decorator, `ResultEventBus`) | Runtime `androidx.navigation3` 1.2.0 có bản iOS, UI dùng `org.jetbrains.androidx.navigation3:navigation3-ui` (shared-architecture mục 2.4). Không áp: phần Hilt (dự án dùng Koin), `setContent` / Activity, deep link bằng Intent (chỉ `androidApp`). Scene nhiều ô (list-detail) có `org.jetbrains.compose.material3.adaptive:adaptive-navigation3` 1.3.0 nhưng app bản 1 không dùng |
| `navigation-event` | Dùng ngay, trừ phần Activity | `commonMain` (`NavigationBackHandler`, `NavigationEventHandler`) | `androidx.navigationevent:navigationevent-compose` 1.2.0 có bản iOS và hai hàm trên nằm ở `commonMain`. Phần nối dispatcher với Activity, hộp thoại là `androidMain`. Tech-design mục 13.2 đang ghi `BackHandler` / `PredictiveBackHandler` của Compose Multiplatform: chọn một cách khi làm spike Navigation 3 trên iOS (tech-design mục 17), không trộn hai cách |
| `edge-to-edge` | Dùng ngay phần insets | `commonMain` (`WindowInsets.safeDrawing`, `ime`, `systemBars`…, `imePadding`), `androidApp` (`enableEdgeToEdge()` trong `MainActivity`) | Compose Multiplatform 1.12.2 có `WindowInsets` ở `commonMain` và bản iOS (vùng an toàn, bàn phím qua `UIKitWindowInsetsManager`). `enableEdgeToEdge`, màu thanh hệ thống chỉ có ở Android; iOS kiểm vùng an toàn bằng ảnh simulator (test-plan mục 4) |
| `adaptive` | Dùng được phần API chung, chưa cần ở bản 1 | `commonMain` | `FlexBox` (`@ExperimentalFlexBoxApi`), `Grid` (`@ExperimentalGridApi`), `MediaQuery` (`UiMediaScope`, `derivedMediaQuery`; phải bật `ComposeUiFlags.isMediaQueryIntegrationEnabled`) có trong mã `commonMain` của Compose Multiplatform 1.12.2, đều ở mức thử nghiệm. App bản 1 làm cho điện thoại dọc; phần giữ state khi xoay / gập máy (cấu hình Android) chỉ `androidApp`. Skill `compose-uptodate` của máy nói khi nào dùng layout mới |
| `anr-audit-and-fix` | Dùng ngay cho Android; nguyên tắc áp cả code chung | `androidMain`, `androidApp` (receiver, service, khởi động); `commonMain` (coroutine, dispatcher) | ANR là khái niệm của Android. Việc nặng trên luồng chính trong `commonMain` cũng làm đơ iOS, nên soát cả phần chung (test-plan mục 9). iOS: Instruments (Hangs, Time Profiler) trên Mac |
| `testing-setup` | Chỉ một phần | `androidHostTest` (Robolectric, Compose UI test), `androidApp` | Phần Robolectric + Compose UI test khớp test-plan mục 2, 3. Không áp: Hilt test, Espresso, screenshot test (just-test: không thêm khi project chưa có). Test chung đặt ở `commonTest` theo trang JetBrains, không theo skill này |
| `android-cli` | Chỉ phần Android | Công cụ (không phải code) | `android preview render` cho preview của module KMP là spike (tech-design mục 17); `android docs search` cho câu hỏi về Android; quản lý SDK, AVD, cài APK. Không có gì cho iOS: dùng Xcode, `xcodebuild`, bảng iOS Simulator của Claude Code trên Mac |
| `android-profiler` | Chỉ phần Android | `androidApp` khi chạy | Perfetto, heap, giật khung. iOS: Instruments |
| `r8-analyzer` | Chỉ phần Android | `androidApp` (bản release) | Soát keep rule khi bật R8 cho bản release (Koin, Room, kotlinx-serialization có consumer rule riêng). iOS không có R8 |
| `play-policy-insights` | Chỉ phần Android | `androidApp` (manifest, quyền), trước khi lên Play | Đúng các điểm nhạy của app: báo thức chính xác (`USE_EXACT_ALARM` / `SCHEDULE_EXACT_ALARM`, tech-design mục 18 việc 6), foreground service (chuông giữa buổi thiền), thông báo, Photo Picker. iOS: soát App Store Review Guidelines bằng tay |
| `android-permissions-security` | Chỉ phần Android | `androidApp` (`AndroidManifest.xml`, receiver), `androidMain` (`AndroidPermissionManager`) | Soát `POST_NOTIFICATIONS`, quyền báo thức, `RECEIVE_BOOT_COMPLETED`, receiver `exported`. iOS: khoá mô tả trong `Info.plist` (chỉ cần khi thêm quyền lưu ảnh, đang chờ duyệt) |
| `android-intent-security` | Chỉ phần Android | `androidApp` (PendingIntent của thông báo, widget, `LaunchTarget`) | Intent nhận từ thông báo / widget phải kiểm extra như dữ liệu ngoài (shared-architecture mục 2.3). iOS: kiểm `userInfo` của thông báo và đường dẫn mở app theo cùng luật |
| `glance-appwidget-updates-and-memory`, `glance-canonical-layouts` | Chỉ phần Android | `androidApp` (widget Glance) | Glance chỉ có ở Android (`androidx.glance:glance-appwidget`). iOS: WidgetKit bằng SwiftUI trong `iosApp`, đọc dữ liệu từ App Group (tech-design mục 11) |

## 2. Skill không áp dụng

| Skill | Lý do |
|---|---|
| `agp-9-upgrade` | Skill ghi rõ không dùng cho dự án KMP; dự án dựng mới trên AGP 9.3.1 |
| `android-for-cars-parked-apps`, `leanback-to-compose-tv-migration`, `wear-compose-m3`, `wear-widgets`, `display-glasses-with-jetpack-compose-glimmer`, `projected-hardware` | Xe, TV, đồng hồ, kính: không có trong PRD |
| `android-jni-security` | Không có mã C/C++ |
| `appfunctions` | Tính năng riêng của Android, PRD không có |
| `camerax` | Chụp ảnh trong app là P2 (PRD F04); khi làm thì chỉ `androidMain`, iOS dùng AVFoundation |
| `credential-holder`, `credential-issuer`, `credential-verifier`, `restore-credentials`, `verified-email`, `phone-number-verification` | App không có tài khoản (PRD F12) |
| `engage-sdk-integration` | Không dùng Play Engage |
| `ink-app-builder`, `ink-custom-brush-builder` | Không có vẽ tay |
| `ios-to-android` | Dự án dùng chung code bằng KMP, không chuyển mã Swift sang Android |
| `litert-lm`, `litert-runtime`, `ml-kit-genai-prompt-api`, `mlkit-agent-api` | Không có học máy trên máy |
| `media3-cast-integration` | Không truyền lên TV; phát nền bản 2 dùng Media3 nhưng không cần Cast |
| `migrate-xml-views-to-jetpack-compose` | Không có XML View |
| `play-billing-library-version-upgrade` | Không bán trong app |

## 3. Đã kiểm trên Compose Multiplatform

| Điều kiểm | Kết quả | Nguồn |
|---|---|---|
| `FlexBox`, `Grid` có ở code chung không | Có, `commonMain` của `org.jetbrains.compose.foundation:foundation-layout` 1.12.2 (`FlexBox.kt`, `Grid.kt`), đánh dấu thử nghiệm | [foundation-layout 1.12.2](https://repo1.maven.org/maven2/org/jetbrains/compose/foundation/foundation-layout/1.12.2/) (tệp `-sources.jar`) |
| `MediaQuery` có ở code chung không | Có, `commonMain` của `org.jetbrains.compose.ui:ui` 1.12.2 (`MediaQuery.kt`: `UiMediaScope`, `LocalUiMediaScope`, `derivedMediaQuery`); cờ `isMediaQueryIntegrationEnabled` mặc định `false` | [ui 1.12.2](https://repo1.maven.org/maven2/org/jetbrains/compose/ui/ui/1.12.2/) |
| `WindowInsets` (an toàn, bàn phím) trên iOS | Có: `commonMain` + `skikoMain` của foundation-layout 1.12.2, `UIKitWindowInsetsManager.ios.kt` trong ui 1.12.2 | Như hai dòng trên |
| `NavigationBackHandler` có bản iOS | Có: `androidx.navigationevent:navigationevent-compose` 1.2.0 có biến thể `iosArm64`, `iosSimulatorArm64`; hàm nằm ở `commonMain/…/NavigationEventHandler.kt` | [navigationevent-compose 1.2.0](https://dl.google.com/android/maven2/androidx/navigationevent/navigationevent-compose/1.2.0/navigationevent-compose-1.2.0.module) |
| `ResultEventBus` của Navigation 3 trên iOS | Có ở `commonMain` của `androidx.navigation3:navigation3-runtime` 1.2.0 (shared-architecture mục 2.4) | [navigation3-runtime 1.2.0](https://dl.google.com/android/maven2/androidx/navigation3/navigation3-runtime/1.2.0/navigation3-runtime-1.2.0.module) |
| Material 3 adaptive cho Compose Multiplatform | Có: `org.jetbrains.compose.material3.adaptive:adaptive`, `adaptive-navigation3` 1.3.0 | [adaptive-navigation3](https://repo1.maven.org/maven2/org/jetbrains/compose/material3/adaptive/adaptive-navigation3/maven-metadata.xml) |
| Glance có bản đa nền tảng không | Không: `androidx.glance:glance-appwidget` 1.2.0 là thư viện Android | [glance-appwidget](https://dl.google.com/android/maven2/androidx/glance/glance-appwidget/maven-metadata.xml) |

## 4. Skill riêng của máy này (không thuộc `android/skills`)

| Skill | Dùng cho Hoa Đăng |
|---|---|
| `just-test` | Đã chỉnh cho KMP trong test-plan (lớp, công cụ, `drive.py`, `ui_compare.py`) |
| `android-emulator` | AVD `hoadang` cho phần Android (test-plan mục 7) |
| `kiro-hands` | Giao Kiro code, viết test, chạy build; review READ-ONLY (test-plan mục 9) |
| `crash-anr-guard`, agent `crash-anr-fixer` | Mẫu chống crash / ANR cho `androidMain`, `androidApp`; nguyên tắc coroutine áp cả code chung |
| `compose-uptodate` | Viết cho BOM Compose của app Android thuần; với dự án này chỉ dùng phần chọn layout API mới (đã kiểm có trong CMP 1.12.2, mục 3), phiên bản theo `libs.versions.toml` của CMP |
| `localize-android` | Bản 1 chỉ tiếng Việt; khi thêm ngôn ngữ thì chuỗi nằm ở `composeResources/values-<mã>/strings.xml` của Compose Multiplatform, không phải `res/values` |
