# Điểm dừng (resume)

Cập nhật 28/11/2026, gói handoff 001 (máy văn phòng → máy nhà). Quy tắc chuyển máy: [`HANDOFF.md`](../HANDOFF.md). Bản vẽ và canvas ở tài khoản mới: `HANDOFF.md` mục 6. Đổi gì theo từng đợt: [`CHANGELOG.md`](../CHANGELOG.md).

## Đang ở đâu

| Mốc ([`build-plan.md`](build-plan.md)) | Trạng thái |
|---|---|
| M0: chốt 10 câu, sửa spec | Xong (build-plan mục 9, 10) |
| M1: repo, khung Gradle 22 module, `androidApp`, spike công cụ | Xong, đã review, đã commit |
| M2a: `core:common`, `core:ui`, `core:navigation` | Xong, đã review (máy nhà 28/11/2026), đã commit |
| M2c-1: theme, chuyển động, `AppModifiers` của `core:designsystem` | Xong, đã review (máy nhà 28/11/2026), đã commit |
| M2b: `core:calendar` + fixture 1900–2100 | Xong ở máy nhà 28/11/2026, đã review (`/code-review`, `/simplify` soát tay), đã commit |
| M3a: `core:domain` (model, Repository, port, hàm thuần, 47 UseCase) | Xong ở máy nhà 29/11/2026, đã review (`/code-review` medium), đã commit (gộp cả dòng luật commit mới của `CLAUDE.md`, Khang chọn) |
| M3b: `core:database`, `core:datastore`, `core:content` | Xong ở máy nhà 29/11/2026, đã review (`/code-review` medium), T3 đạt trên AVD `hoadang`, đã commit |
| M2c-2: component đơn của `core:designsystem` | Xong ở máy nhà 29/11/2026, đã review (`/code-review` medium), đã commit |
| M2c-3: component ghép của `core:designsystem` | Xong ở máy nhà 29/11/2026, đã review (`/code-review` medium), đã commit |
| M2c-4: vật lý | Xong ở máy nhà 29/11/2026, đã review (`/code-review` medium), đã commit |
| M3c: `core:data` | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill ANR), T14 đạt trên AVD `hoadang`, đã commit |
| M5: khung app `shared` | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, skill ANR), chạy trên AVD `hoadang`, đã commit |
| M4 nhóm 1: Manager Android | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR, hai skill bảo mật), chạy trên AVD `hoadang`, đã commit |
| M6-1: Hôm nay 2.1–2.3 | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| M6-2: chọn ngày 2.4 | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| M6-3: chi tiết ngày 2.5 | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| M6-4: chia sẻ 2.6, 2.7 | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| M6-5, M4 nhóm 2 + spike, M7, M8, M-iOS | Chưa làm |

Dừng ngày 28/11/2026 theo lời Khang ("tạm dừng nhé"). Không có việc nền nào đang chạy.

## Việc kế tiếp (theo thứ tự)

1. ~~Review M2a~~: xong 28/11/2026 ở máy nhà, chi tiết trong `build-log.md` (mốc M2).
2. ~~Review M2c-1~~: xong 28/11/2026 ở máy nhà, D3 đã viết lại thành UI test; chi tiết trong `build-log.md`.
3. ~~`git add` phần đã review~~: xong cho M2a, M2c-1.
4. ~~**M2b âm lịch**~~: xong 28/11/2026 ở máy nhà, chi tiết trong `build-log.md` (dòng "M2b"); đã commit (dòng "Commit theo mốc"). Kế hoạch cũ:
   - port thuật toán (`~/reskin/figma-reskin/x-spiritual/amlich.py`, shared-calendar mục 2–4) sang `core:calendar`; `LunarCalendar` là `object`;
   - thêm `CalendarNames.kt` (tên can chi, tiết khí, giờ, `lunarFull`);
   - chép `tools/calendar/lunar-months-1900-2100.csv` vào `core/calendar/src/commonTest/resources/`;
   - test C1–C16, kèm danh sách 31 tháng lệch (sinh lại bằng `tools/calendar/crosscheck.py`);
   - sửa dòng "pass 100%" trong `.claude/rules/calendar.md` (Khang đã duyệt).
5. ~~M3a~~: xong 29/11/2026, chi tiết `build-log.md` dòng "M3a"; đã commit, push.
6. ~~M3b~~: xong 29/11/2026, chi tiết `build-log.md` dòng "M3b"; đã commit, push. AVD `hoadang` đã tạo ở máy nhà (Android 37.0).
7. ~~M2c-2~~: xong 29/11/2026, chi tiết `build-log.md` dòng "M2c-2"; đã commit, push. Kiro hết hạn mức tháng: việc code tới khi có lại credit do Claude tự viết (build-plan mục 7 bước 5).
8. ~~M2c-3~~: xong 29/11/2026, chi tiết `build-log.md` dòng "M2c-3"; đã commit, push.
9. ~~M2c-4~~: xong 29/11/2026, chi tiết `build-log.md` dòng "M2c-4"; đã commit, push. M2c xong cả 4 bước.
10. ~~Nợ review perf, ANR~~: rà lại xong 29/11/2026 (Khang duyệt), chi tiết `build-log.md` dòng "Rà lại hai skill review"; đã commit, push.
11. ~~M3c~~: xong 30/11/2026, chi tiết `build-log.md` dòng "M3c"; đã commit, push. Kế hoạch cũ: Repository Impl, mapper (T2), bộ đệm lịch (T15), sao lưu (T14 trên AVD), dữ liệu widget, Koin; dựng lại chỉ mục FTS khi `contentVersion` đổi. Lưu ý từ lượt rà ANR: `ContentPackRepositoryImpl` gọi `ContentPackLoader.pack()` trong `withContextCatching(Dispatchers.Default)` (parse JSON, SHA-256 chạy trên luồng của nơi gọi); Repository / Manager gọi planner, tính lịch nhiều tháng thì cũng chọn dispatcher.
12. ~~M5~~: xong 30/11/2026, chi tiết `build-log.md` dòng "M5"; đã commit, push. Đã nối `platformModule` Android / iOS.
13. ~~M4 nhóm 1~~: xong 30/11/2026, chi tiết `build-log.md` dòng "M4 nhóm 1"; đã commit, push.
14. Đang làm M6 (luồng 2 Hôm nay, F01), chia 5 bước (Khang chốt 30/11/2026): ~~M6-1~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-1"); ~~M6-2~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-2"); ~~M6-3~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-3"); ~~M6-4~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-4"); kế tiếp M6-5 thẻ nhắc 2.8; sau M6 là bước shared element + hoa sen trôi, trước M7 (cùng bước này: nền `AppSheet` chưa mờ phía sau; vuốt ngang lưới đổi tháng ở 2.4 chưa có). M4 nhóm 2 (`SoundManager`, `BellManager`, `ScreenAwakeManager`, `PortraitManager`, `FileTransferManager`, `WidgetManager`) và spike Android chạy song song với M6, phải xong trước M7. Ghi nhớ:
    - `BellScheduler`, `WidgetUpdater`, `PortraitStorage` chưa có bản cài (nhóm 2): UseCase dùng chúng chưa lấy được từ Koin;
    - iOS: `iosPlatformModule` chưa có Manager nào, `App()` sẽ lỗi khi chạy trên iOS tới M-iOS;
    - `LogAnalytics` đã nối Koin (`commonModule`), `day_view` đã gửi; `notification_open`, `app_open` làm ở M8;
    - hộp xin quyền thật (P6), chia sẻ / lưu ảnh (P11) kiểm khi có màn 1.5, 2.8, 2.6;
    - xoá dòng `offering_check` cũ hơn 1 năm khi mở app (`OfferingCheckDao.deleteBefore`) chưa có nơi gọi;
    - dựng sẵn chỉ mục FTS lúc mở app thì gọi trong `Dispatchers.Default`;
    - `ContentPackLoader` chưa có bản tải về (`checkForUpdate` trả `false` tới khi chốt nơi host).

## Quyết định chờ áp

| Quyết định | Áp ở đâu |
|---|---|
| ~~Âm lịch: thuật toán UTC+7 + ngoại lệ~~ | Đã áp ở M2b (28/11/2026): `core:calendar`, `.claude/rules/calendar.md`, `shared-calendar.md` mục 7, 8, tech-design mục 9, `shared-architecture.md`, `build-plan.md` |

## Câu hỏi đang chờ Khang

- Khi nào có Mac có Xcode; ai review phần Swift (build-plan mục 10 câu 9).
- Tải system image Android 11 (API 30) cho ca D11, khoảng cuối M2 (hỏi trước khi tải).
- Cập nhật bảng model trong skill `kiro-hands`: model `gpt-5.6-*` không còn; tạm dùng bảng ở build-plan mục 7.
- Cài bản lọc trong `context/` (HANDOFF mục 5; Khang dặn hỏi trước): `user-global-CLAUDE.md` (máy nhà chỉ có phần "Tra cứu Internet"), 10 memory, skill `android-emulator`, `just-test` (chưa có), `kiro-hands` và agent Kiro `hands` (đã có, khác bản gói).
## Kiểm lần cuối (máy văn phòng, 28/11/2026, sau khi chép M2c-1 về repo)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug` | Đạt |
| `./gradlew :core:common:testAndroidHostTest :core:ui:testAndroidHostTest :core:navigation:testAndroidHostTest :core:designsystem:testAndroidHostTest :shared:testAndroidHostTest` | Đạt: 66 test, 0 fail (`core:common` 36, `core:ui` 9, `core:navigation` 9, `core:designsystem` 11, `shared` 1) |
| `./gradlew :shared:compileKotlinIosSimulatorArm64` | Đạt |
| `bash tools/check-rules.sh` | 0 vi phạm (45 rule) |

Sau lần kiểm này chỉ sửa tài liệu (`HANDOFF.md`, `CHANGELOG.md`, `docs/spec/README.md` mục "Công cụ", `plans/`), `tools/handoff/`, thư mục ngữ cảnh và docstring của nguồn bản vẽ; code Kotlin, Gradle không đổi.

## Kiểm ở máy nhà (28/11/2026, sau khi nhận gói 001)

Máy Windows 11 x86_64; `JAVA_HOME` là JBR 25.0.4 của Android Studio; có JDK 17, JDK 21. Gói giải nén tay vào `C:\Android Development\hoa_dang\` (`HoaDang/`, `context/`, `design-source/`), không qua `unpack.sh`. Đã tạo `local.properties` (`sdk.dir`).

Gói 001 có hai bản cùng số:

| Bản | Nhận lúc | Kết quả |
|---|---|---|
| 17:05 | Đầu phiên máy nhà | 1473 tệp khớp `MANIFEST.sha256` |
| 17:48: bản lọc, bỏ transcript và phần công ty, thêm `context/canvas-b9/` | 19:53, sau khi review xong M2a, M2c-1 | 1673 tệp khớp `MANIFEST.sha256`. Code, Gradle, `.git` giống hệt bản 17:05 nên không chạy lại lệnh kiểm. Chép 5 tệp chỉ bên gửi sửa (`HANDOFF.md`, `CHANGELOG.md`, `docs/spec/README.md`, `tools/handoff/pack.sh`, `unpack.sh`); gộp tay `plans/resume.md`, `plans/build-log.md`. `context/`, `design-source/` thay bằng bản mới; bản cũ và `MANIFEST.sha256` cũ (HANDOFF mục 1: không đặt ở máy nhận) đổi tên thành `*.bak-20261128-195352`, rồi chuyển vào Thùng rác lúc 20:05 cùng tệp zip 17:05 ở `Downloads` (Khang duyệt) |

Lệnh kiểm:

| Lệnh | Đầu phiên, bản 17:05 | 19:59, sau review M2a, M2c-1 và gộp bản 17:48 |
|---|---|---|
| `./gradlew :androidApp:assembleDebug` | Đạt | Đạt |
| Test 5 module (lệnh như bảng trên) | Đạt: 66 test, 0 fail, số từng module khớp máy văn phòng | Đạt, chạy lại bằng `--rerun`: 65 test, 0 fail (`core:common` 38, `core:ui` 12, `core:navigation` 2, `core:designsystem` 12, `shared` 1) |
| `./gradlew :shared:compileKotlinIosSimulatorArm64` | Đạt, ra klib của 14 module. `iosSimulatorArm64Test` bị tắt: "simulator tests require macOS" | Đạt |
| `bash tools/check-rules.sh` | 0 vi phạm (45 rule) | 0 vi phạm (45 rule) |

Số test lúc 19:59 khác máy văn phòng do review: `core:navigation` 9 → 2 (2 test mới duyệt đủ 42 destination, thay bộ test serialization cũ); `core:common` +2, `core:ui` +3, `core:designsystem` +1 (ca thêm khi review, `build-log.md` dòng "M2a review", "M2c-1 review").

Môi trường theo HANDOFF mục 4 (kiểm 19:59):

| Thứ | Máy nhà |
|---|---|
| Hệ điều hành | Windows 11 x86_64; mục 4 ghi macOS Apple Silicon |
| JDK 17, JDK 21 | Có, Gradle thấy nhiều bản (`./gradlew -q javaToolchains`) |
| Android SDK | Platform `android-37.0` có; build-tools cao nhất 36.0.0; image `android-37.0` `google_apis_playstore_ps16k` x86_64, mục 4 ghi `android-37.2`; AVD chỉ có `Pixel_7_Pro`, chưa có `hoadang` |
| `android` CLI | 1.1.16717390 |
| Python, Node | Python 3.14.0 (lệnh `python`, không có `python3`), Node 24.12.0 |
| `kiro-cli` | 3.5.0; `~/.kiro/agents/` đã có agent `hands` |
| Xcode | Không có |
| Pipeline bản vẽ | Có `pillow`, `numpy`; chưa có `websockets`; chưa kiểm Chrome for Testing |

Lệch so với máy văn phòng:

| Chỗ | Lệch | Xử lý |
|---|---|---|
| `gradle/gradle-daemon-jvm.properties` | Android Studio tự sinh lúc sync (`updateDaemonJvm`, `toolchainVersion=25`); M1 đã bỏ tệp này | Đã xoá theo M1 (Khang duyệt 28/11/2026). Android Studio có thể sinh lại khi sync: soát `git status` trước khi `git add` |
| `gradle.properties` | Android Studio thêm dòng `org.gradle.tooling.parallel=true` | Đã trả về bản trong index, khớp `MANIFEST.sha256` (Khang duyệt 28/11/2026). Android Studio thêm lại lúc 17:40 khi sync; đã trả về lần hai. Còn mở dự án bằng Android Studio thì soát `git status` trước khi `git add` và trước khi đóng gói. Lúc commit theo mốc dòng này lại có: không commit, để nguyên ở thư mục làm việc |
| `gradlew`, `tools/check-rules.sh` | Git báo đổi quyền 755 → 644 vì Windows không giữ bit thực thi; nội dung không đổi | Không `git add` hai tệp này ở máy nhà; commit theo mốc lấy bản trong index nên giữ quyền 755. Về Mac chạy `chmod +x` nếu mất quyền |
| Máy ảo | Chưa có AVD `hoadang`; `emu.sh` chỉ tìm image arm64 và đường dẫn Mac. Máy có image `android-37.0` `google_apis_playstore_ps16k` x86_64 và AVD `Pixel_7_Pro` (không dùng: chỉ test trên `hoadang`) | Sửa `emu.sh` hoặc tạo AVD tay trước khi test trên máy ảo |
| JDK 21 chạy test | Gradle dùng bản Azul Zulu 21 tự tải (auto-provisioning), trong khi project không khai toolchain repository. Gradle 9.7.0 báo deprecated: "This will fail with an error in Gradle 10" | Chưa sửa. Chọn JDK là cấu hình máy: hỏi Khang trước khi đổi |
| Python | Lệnh trong docs ghi `python3`; máy nhà chỉ có `python` | Gõ `python` thay `python3`. Pipeline bản vẽ cần `websockets` thì cài (hỏi trước) |
| build-tools 37.0.0 | Máy chưa cài; `assembleDebug` vẫn đạt, SDK không tải thêm gì | Chỉ cài khi build báo thiếu |
| `tools/handoff/pack.sh` | Cần `rsync`, `zip`, Git Bash máy nhà không có (có `unzip`, `shasum`, `perl`). Đường dẫn mặc định theo Mac (`~/Documents/…`, `~/reskin/…`) | Trước khi gửi gói về: cài `rsync`, `zip` (hỏi Khang trước) hoặc sửa script; đặt `DESIGN_DIR`, `PIPELINE_DIR`, `RESKIN_ENV`, `CONTEXT_DIR` theo thư mục máy nhà |

Cảnh báo lúc build, soát khi review:

- ~~`core/designsystem/build.gradle.kts:21`: `val androidHostTest by getting` dùng API Gradle báo deprecated từ 9.6~~. Hết: review M2c-1 đã trả build file về bản gốc.
- `shared/src/androidHostTest/…/AppScenarioTest.kt:13`: `runComposeUiTest` báo deprecated, compiler gợi ý `androidx.compose.ui.test.v2.runComposeUiTest`. Còn: test D3 (M2c-1) đã dùng bản `v2`; test này đổi theo khi sửa `shared`.

## Tệp đã review / chưa review

- Đã review: mọi tệp đã commit (`git log`). Trước lần commit theo mốc (28/11/2026), tệp đã review được `git add`.
- Chưa review: thay đổi chưa commit (`git status --short`).
