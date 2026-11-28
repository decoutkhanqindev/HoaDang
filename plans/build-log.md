# Nhật ký dựng (build log)

Ghi tiến độ theo mốc của [`build-plan.md`](build-plan.md), id phiên Kiro theo làn, tệp đã tải, quyết định nhỏ trong lúc code. Chưa commit tới khi Khang yêu cầu; bước đã review được `git add` làm mốc so diff.

## Mốc

| Mốc | Trạng thái | Ghi chú |
|---|---|---|
| M0 | Xong 28/11/2026 | 10 quyết định ở build-plan mục 10; sửa 7 chỗ lệch spec (build-plan mục 9) |
| M1 | Xong 28/11/2026 (chưa commit) | Repo `~/Documents/HoaDang`, 22 module, 4 convention plugin, `androidApp` chạy trên AVD `hoadang`; spike công cụ: [`spike-m1-tooling.md`](spike-m1-tooling.md). Review: `/code-review` (2 phát hiện: thêm yêu cầu JDK 21 vào test-plan; test mẫu để tới M5), `/simplify` soát tay 4 góc, không còn gì sửa; perf, ANR bỏ qua vì không có Compose logic, I/O |
| M2 | Chưa | |

## Tệp đã tải

| Ngày | Tệp | Nguồn | Dung lượng | Vì sao |
|---|---|---|---|---|
| 28/11/2026 | Gradle 9.7.0 (`gradle-9.7.0-bin.zip`) | services.gradle.org | 163 MB sau khi giải nén | Bản Gradle của tech-design mục 2 |
| 28/11/2026 | Plugin Gradle: AGP 9.3.1, Kotlin 2.4.21, Compose Multiplatform 1.12.2, KSP 2.3.14, Room 3.0.3 | Google Maven, Maven Central, Gradle Plugin Portal | 485 MB cache | Cache Gradle của máy đã bị xoá; tải lại một lần |
| 28/11/2026 | Kotlin/Native 2.4.21 (prebuilt, LLVM, libffi) | download.jetbrains.com (Kotlin Gradle plugin tự tải) | 1,6 GB ở `~/.konan` | Thử compile iOS ở M1 |
| 28/11/2026 | Robolectric `android-all-instrumented` cho SDK 35, 36, 37 | Maven Central (Robolectric tự tải lúc chạy test) | 3 bản mới hôm nay; cả thư mục `~/.m2/repository/org/robolectric` 1,1 GB, gồm bản cũ từ 27/10/2026 | Spike mức SDK của Robolectric |
| 28/11/2026 | Mã Aodamn ở commit `1815a6c` (`aodamn-1815a6c.tar.gz`) | codeload.github.com/decoutkhanqindev/Aodamn | 24 MB nén, 49 MB giải nén | Port phần nền ở M2 (tech-design mục 16); để ở thư mục nháp ngoài repo, chỉ đọc |

## Phiên Kiro

| Làn / việc | Bậc, cờ | Id phiên | Ghi chú |
|---|---|---|---|
| M1 khung Gradle | S2, `gpt-5.6-terra` | `sess_34b1d619-8864-4f2c-aa6e-61a1bec6f87e` | Lỗi: model không còn trên Kiro |
| M1 khung Gradle | S2, `glm-5` | `sess_636512f9-f0bf-4037-a9a0-0f3df1ae26b4` | Xong; Claude sửa sau review: bỏ catalog thứ hai trong `build-logic`, bỏ ép version Kotlin, bỏ `gradle-daemon-jvm.properties` (JDK 25), thêm `packageOfResClass`, `publicResClass`, tooling cho preview, cấu hình Robolectric chung |

## Quyết định nhỏ trong lúc code

| Ngày | Chỗ | Quyết định | Lý do |
|---|---|---|---|
| 28/11/2026 | Wrapper Gradle | Chép `gradlew`, `gradle-wrapper.jar` từ một dự án Android sẵn có trên máy, đặt `distributionUrl` 9.7.0 | Máy không cài Gradle; wrapper không phụ thuộc phiên bản |
| 28/11/2026 | Koin | Mỗi thư viện Koin ghi `version.ref = "koin"`, bỏ `koin-bom` | `platform()` của BOM không khai được trong source set của KMP; cùng một bản 4.2.2 |
| 28/11/2026 | Robolectric | SDK 36, JVM chạy test Java 21, một tệp `config/robolectric/robolectric.properties` | SDK 37 chưa chạy với Robolectric 4.18.1 ([`spike-m1-tooling.md`](spike-m1-tooling.md)) |
| 28/11/2026 | Preview | Render qua `androidApp` (`android preview render androidApp --fqn=…`); `ui-tooling` ở `debugImplementation` của app | android CLI không render module dùng plugin Android-KMP |
| 28/11/2026 | Lệnh verify iOS | Giữ trong vòng kiểm mỗi bước | `compileKotlinIosSimulatorArm64` chạy được khi chưa có Xcode |
| 28/11/2026 | Máy ảo | Chỉ test trên AVD `hoadang` tạo bằng `emu.sh`, mọi lệnh `adb -s <serial>`; không dùng máy thật đang cắm (Khang dặn) | Skill `android-emulator` |
| 28/11/2026 | Room, KSP, serialization | Chưa khai ở M1; thêm ở M2 (`core:navigation`) và M3 (dữ liệu) khi có code dùng | Có code thật để kiểm cấu hình, tránh lỗi KSP khi chưa có `@Database` |
