# Kế hoạch kiểm thử và review cuối trước bàn giao

Giai đoạn này chỉ có kế hoạch: danh sách ca nằm trong từng spec (bảng "Test" của `features/Fxx-*.md` và bảng test của `shared-*.md`), chưa viết test code. File này nói mỗi ca chạy ở lớp nào, bằng công cụ gì, ai làm, cách kiểm phía iOS, và bước review cuối sau khi code từng phần.

Tiêu chí chọn lớp (Khang, qua workspace-76, 28/11/2026): **lớp nhanh nhất mà vẫn đúng**. Logic và hành vi giao diện chạy được trên JVM thì không lên máy; máy ảo chỉ cho thứ bắt buộc app thật; iOS phải kiểm được như Android.

Nguồn: `CLAUDE.md` của dự án (mục "Commands", "Skills và agent"), rule `.claude/rules/testing.md`, tech-design mục 15 và 17, skill `just-test` (bản gốc `~/.claude/skills/just-test`: `SKILL.md`, `references/unit-logic.md`, `references/ui-preview.md`, `references/behavior.md`, `scripts/drive.py`, `scripts/ui_compare.py`). Máy này không có skill `test-flow`.

## 1. Lớp kiểm (xếp từ nhanh tới chậm)

Mỗi ca có một lớp chính (cột "Lớp" của bảng test); ca có phần iOS riêng ghi thêm "iOS: …" trong cùng ô. Chạy theo thứ tự trong bảng, lớp trên lỗi thì sửa xong mới chạy lớp dưới.

| Lớp | Kiểm cái gì | Chạy ở đâu, lệnh | Cần | Ai làm |
|---|---|---|---|---|
| `Unit` | Âm lịch, UseCase, mapper, bộ tính lịch nhắc, Prefs, kiểm hợp lệ, ViewModel (Intent → State / Effect) | `commonTest` (`kotlin-test` + `kotlinx-coroutines-test`). Khi lặp chạy riêng class bằng task test host Android của module với `--tests "<Class>"` (tên task xem `./gradlew :<module>:tasks --group verification`); iOS: `:<module>:iosSimulatorArm64Test`; trước khi báo xong `:<module>:allTests` | JVM; iOS cần Mac có Xcode | Kiro viết theo danh sách ca, Claude review và chạy lại |
| `UI JVM` | Hành vi giao diện: bấm thì State / hiển thị đổi, điều hướng giữa màn (back stack thật), cử chỉ (vuốt, kéo), semantics trợ năng, nhánh lỗi của Manager, đo lường qua `FakeAnalytics`, chế độ giảm chuyển động qua `MotionManager` giả | Compose UI test chạy trên JVM bằng Robolectric: kịch bản chung ở `commonTest`, ca chạy ở `androidHostTest` (mục 3). Luồng nhiều màn đặt ở module `shared` (dựng `App()` với Koin thay thế) | JVM, không cần máy | Kiro viết, Claude chạy và review |
| `Preview` | Bố cục, kích thước, màu token, chữ của từng trạng thái; sáng, tối, chữ 200% | `@Preview` trong `commonMain`; `android preview render`; so ảnh bằng `ui_compare.py` (mục 6) | Không cần máy (render qua target Android, tech-design mục 13) | Claude |
| `iOS · sim` | Mọi `Unit` và kịch bản `UI JVM` chung, chạy lại trên iOS; ảnh chụp simulator để so nhanh với bản vẽ | `:<module>:iosSimulatorArm64Test` (gồm test UI chung `runComposeUiTest`); simulator mở bằng Xcode hoặc bảng iOS Simulator của Claude Code | Mac có Xcode | Claude (trên Mac), Kiro viết test |
| `iOS · XCUITest` | Thứ ngoài Compose trên iOS: widget (WidgetKit), thông báo và nút trên thông báo, PHPicker, bảng chia sẻ, chọn tệp sao lưu, mở Cài đặt / email | Target UI test của `iosApp` trong Xcode (Product > Test, hoặc `xcodebuild test` với simulator) | Mac có Xcode | Kiro viết, Claude chạy trên Mac |
| `Máy ảo · class` | Chỉ còn thứ Robolectric không đủ tin: migration Room trên SQLite thật, sao lưu có tệp thật | `androidDeviceTest` của module / `androidTest` của `androidApp`; `ANDROID_SERIAL=$S ./gradlew :<module>:connectedAndroidDeviceTest` (tên task của plugin KMP của AGP 9; đã chạy cho T3 của `core:database` ngày 29/11/2026) | AVD của app | Kiro viết, Claude chạy |
| `Máy ảo · drive` | Thứ bắt buộc app thật trên Android: hộp hỏi quyền của hệ thống, thông báo thật, báo thức đã đặt, Photo Picker, bảng chia sẻ, mở cài đặt máy, giữ màn hình sáng, process death, Android 11 (API 30), một ca khói cập nhật gói nội dung qua mạng, một ca khói dòng log `Analytics` thật | AVD của app; `scripts/drive.py`, công thức của `references/behavior.md` | AVD của app | Claude |
| `Máy thật` | Hãng máy chặn chạy nền, Doze nhiều ngày, độ trễ âm thanh, cảm giác rung, trộn nhạc với app khác, gạt im lặng iPhone, chia sẻ sang app thật (Zalo), VoiceOver / TalkBack nghe thật | Android HyperOS / ColorOS / One UI, iPhone | Người chạy tay | Khang / người kiểm thử |
| `Kiểm rule` | Thứ grep được: tên event, comment, import sai layer | `bash tools/check-rules.sh` (0 vi phạm) | Script của dự án | Claude |

- Máy này không có Xcode: mọi ô ghi `iOS · sim`, `iOS · XCUITest` chạy trên một Mac có Xcode (mục 4). Ca chỉ có lớp Android mà không ghi iOS là ca không có hành vi riêng của iOS (logic chung đã có `Unit` chạy cả hai nền tảng).
- Claude không chạy `drive.py` hay test class trên máy thật (quy tắc cứng 1 của just-test).

### 1.1 Chọn lớp: nhanh nhất mà vẫn đúng

| Ca | Lớp | Không dùng | Lý do |
|---|---|---|---|
| Logic thuần, ViewModel, mapper, Prefs | `Unit` | UI test, máy | Vài giây, chạy cả iOS |
| Màn trông thế nào ở một trạng thái | `Preview` | UI test, máy | State giả vào `XxxContent` là đủ |
| Bấm, vuốt, nhập thì màn làm gì; semantics; nhánh lỗi | `UI JVM` | Máy ảo | Robolectric đủ độ tin cho test hành vi (Android, "Robolectric strategies") |
| Đi qua nhiều màn, back stack, kết quả giữa màn (`ResultEventBus`) | `UI JVM` ở `shared` | Máy ảo | Dựng `App()` với Repository giả trong bộ nhớ |
| Đo lường (event, thuộc tính, số lần bắn) | `UI JVM` / `Unit` với `FakeAnalytics` | Đọc logcat | Nhanh, chắc; một ca khói `drive.py` kiểm dòng log thật |
| Migration Room, sao lưu có tệp | `Máy ảo · class`; iOS: `iOS · sim` | Robolectric | SQLite và hệ tệp thật |
| Quyền, thông báo, báo thức, picker, chia sẻ, cài đặt máy, giữ màn hình sáng, process death | `Máy ảo · drive`; iOS: `iOS · XCUITest` | UI test | Hộp thoại, dịch vụ của hệ điều hành |
| Cảm nhận, máy hãng, thời gian dài | `Máy thật` | Máy ảo | Máy ảo không đo được |

## 2. Thư viện test

Khang duyệt thêm thư viện test UI Compose khi giúp test nhanh và chắc hơn `drive.py` (qua workspace-76, 28/11/2026). Thêm ở bước dựng (`gradle/libs.versions.toml`), chỉ vào phạm vi test, không lọt vào bản release. Bản lấy từ Maven Central / Google Maven ngày 28/11/2026.

| Thư viện | Bản | Đặt ở | Dùng cho | Nguồn |
|---|---|---|---|---|
| `org.jetbrains.compose.ui:ui-test` | 1.12.2 (khớp CMP 1.12.2) | `commonTest` của module có Compose | API test UI chung `runComposeUiTest` (còn thử nghiệm) | [JetBrains, Testing Compose Multiplatform UI](https://kotlinlang.org/docs/multiplatform/compose-test.html) |
| `org.robolectric:robolectric` | 4.18.1 | `androidHostTest` của module có Compose; `testImplementation` của `androidApp` | Chạy test Compose trên JVM | [Android, Robolectric strategies](https://developer.android.com/training/testing/local-tests/robolectric), [Robolectric 4.18.1](https://github.com/robolectric/robolectric/releases/tag/robolectric-4.18.1) |
| `androidx.compose.ui:ui-test-junit4` | 1.12.1 (bản JetBrains ghi đi cặp CMP 1.12.2) | `androidHostTest`; `androidTestImplementation` của `androidApp` | API test Compose cho Android | [JetBrains, Testing Compose Multiplatform UI](https://kotlinlang.org/docs/multiplatform/compose-test.html) |
| `androidx.compose.ui:ui-test-manifest` | 1.12.1 | `androidHostTest`; `debugImplementation` của `androidApp` (chỉ bản debug) | Activity rỗng để test | Như trên |
| `androidx.test:core` | 1.7.0 | `androidHostTest`, `testImplementation` | `ActivityScenario`, `ApplicationProvider` | [Google Maven, androidx.test:core](https://dl.google.com/android/maven2/androidx/test/core/maven-metadata.xml) |
| `androidx.test.ext:junit` | 1.3.0 | `androidHostTest`, `testImplementation`, `androidTestImplementation` | `AndroidJUnit4` | [Google Maven, androidx.test.ext:junit](https://dl.google.com/android/maven2/androidx/test/ext/junit/maven-metadata.xml) |
| `androidx.test:runner` | 1.7.0 | `androidTestImplementation` của `androidApp`, `androidDeviceTest` | Trình chạy test trên máy | [Google Maven, androidx.test:runner](https://dl.google.com/android/maven2/androidx/test/runner/maven-metadata.xml) |
| `junit:junit` | 4.13.2 | `androidHostTest`, `testImplementation` | Robolectric chạy trên JUnit 4 | [Maven Central, junit:junit](https://repo1.maven.org/maven2/junit/junit/maven-metadata.xml) |

- Cấu hình (plugin Android-KMP): bật `withHostTest { isIncludeAndroidResources = true }` cho test chạy trên JVM, `withDeviceTest { … }` khi cần test trên máy ([Android, Android-KMP plugin](https://developer.android.com/kotlin/multiplatform/plugin)).
- Vẫn không thêm MockK, Turbine (rule `testing.md`): giả tại biên interface Repository / Manager.
- Robolectric 4.18.1 (spike M1, 28/11/2026): SDK 37 chưa chạy (`NoSuchMethodException`); SDK 36 chạy được khi JVM chạy test là Java 21 (Robolectric báo "Android SDK 36 requires Java 21"). Dự án dùng SDK 36: một tệp `config/robolectric/robolectric.properties` cho mọi module, JVM chạy test Java 21 đặt ở convention `hoadang.kmp.compose`; compile vẫn Java 17. Máy dev cần có JDK 21 (Gradle tự tìm trong `~/.gradle/jdks` hoặc JDK đã cài); chưa bật tự tải JDK.

## 3. Kịch bản UI viết một lần cho hai nền tảng

- JetBrains ghi test UI chung (`commonTest`) chưa chạy được bằng cấu hình Android local; chạy được trên iOS simulator và Android trên máy ([JetBrains, Testing Compose Multiplatform UI](https://kotlinlang.org/docs/multiplatform/compose-test.html)). Còn Android cho chạy test Compose của androidx trên JVM bằng Robolectric ([Android, Robolectric strategies](https://developer.android.com/training/testing/local-tests/robolectric)).
- Vì vậy: kịch bản đặt ở `commonTest` dạng hàm mở rộng `fun ComposeUiTest.<tên>Scenario()` (không có `@Test`), chỉ dùng API chung `androidx.compose.ui.test` (tìm node, thao tác, kiểm). Ca `@Test` là lớp bọc mỏng:
  - `androidHostTest`: `@RunWith(AndroidJUnit4::class)`, gọi `runComposeUiTest { <tên>Scenario() }` của androidx, chạy bằng Robolectric (nhanh, máy này chạy được);
  - `iosTest`: gọi `runComposeUiTest { <tên>Scenario() }` của Compose Multiplatform, chạy trên iOS simulator (Mac).
- Spike ở tech-design mục 17 bước 4 (thêm vào danh sách spike): xác nhận kịch bản ở `commonTest` gọi được từ `androidHostTest` dưới Robolectric. Không được thì bản Android viết thẳng trong `androidHostTest` bằng API androidx; bản iOS giữ `commonTest` + `iosTest`.
- Chọn phần tử theo chữ hiện trên màn và `contentDescription` (đã bắt buộc vì trợ năng); thiếu cả hai thì `Modifier.testTag("<Screen>_<Element>")`.
- Đồng hồ, dữ liệu mẫu: mục 5.

## 4. iOS

Tạm hoãn (Khang, 28/11/2026): mọi việc cần Xcode / iOS để sau. Các lớp `iOS · sim`, `iOS · XCUITest` và máy thật iPhone vẫn ghi trong bảng test để làm khi mở lại; hiện chưa chạy.

### 4.1 Giới hạn của máy này

Máy dựng tài liệu này không có Xcode. Compile phần Kotlin cho iOS (`:shared:compileKotlinIosSimulatorArm64`) vẫn chạy được ở đây (spike M1, 28/11/2026, `plans/spike-m1-tooling.md`); còn lại thì không: chạy `iosSimulatorArm64Test`, mở iOS simulator, chạy XCUITest, chạy widget / thông báo iOS. Mọi việc đó làm trên một Mac có Xcode (bản nằm trong bảng tương thích của Kotlin 2.4.21). Báo cáo test ghi rõ phần iOS "chưa chạy" cho tới khi chạy trên Mac.

### 4.2 Chạy gì ở đâu

| Phần | Chạy chung (`commonTest`) | Cần Mac + Xcode |
|---|---|---|
| Logic, ViewModel, âm lịch, lịch nhắc (ngân sách 64 thông báo iOS là hàm thuần, T11) | Có, JVM và iOS | Chạy bản iOS |
| Hành vi màn, luồng nhiều màn | Kịch bản chung (mục 3) | Chạy bản iOS (`iosTest`) |
| Bố cục tĩnh | `Preview` render qua Android | Ảnh chụp simulator so nhanh với bản vẽ cho mỗi màn chính (mục 6) |
| Manager bản iOS (`IosSoundManager`, `IosBellManager`, `IosPortraitManager`…) | Phần tính toán tách ra hàm thuần | Test tích hợp ở `iosTest` khi gọi được trong simulator; còn lại `iOS · XCUITest` / `Máy thật` |
| Widget, thông báo, picker, chia sẻ, tệp | Không | `iOS · XCUITest` |
| Âm thanh, rung, gạt im lặng, VoiceOver, độ mượt kính mờ | Không | `Máy thật` (iPhone) |

### 4.3 Việc phải làm trên Mac trước khi phát hành

1. `./gradlew :shared:compileKotlinIosSimulatorArm64` và `allTests` của mọi module (gồm `iosSimulatorArm64Test`).
2. Chạy `iosApp` trên simulator, đi hết 12 luồng theo journey; chụp màn chính của mỗi luồng, so với ảnh bản vẽ (`ui_compare.py --figma <ảnh bản vẽ> --preview <ảnh simulator>`; khổ iPhone khác 360 dp nên chỉ để soát lệch lớn).
3. XCUITest (target `iosAppUITests`, `iosApp/iosAppUITests/`; chạy: `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination "platform=iOS Simulator,name=iPhone 17" -only-testing:iosAppUITests`, dùng simulator khác máy đang dùng tay): XCUITest đọc được cây trợ năng của Compose (nhãn = chữ / `contentDescription`). Đã tự động (15/12/2026): tab Lễ Việt, bảng chia sẻ của trang dịp lễ (`ActivityListView`), hộp lưu tệp khi xuất sao lưu và hộp chọn tệp khi khôi phục (`Browse View (Picker)`, `DOCPicker.actionButton`), PHPicker ở form ngày giỗ rồi tới màn "Canh khung ảnh" (`photosView_content_scroll_view`, ảnh mẫu của simulator). Hộp hệ thống nhận theo định danh, không theo chữ (chữ đổi theo ngôn ngữ máy). Kiểm tay: widget (thêm, đổi ngày lúc 0:00) vì phải lái màn chỉnh của SpringBoard; thông báo (chạm mở đúng màn, nút "Tắt hôm nay") vì không có cách bắn thông báo trong vài giây (chuông ≥ 15 phút, hết giờ thiền ≥ một buổi).
4. Máy thật iPhone: chuông khi khoá máy (8 giờ, PRD F11), gạt im lặng, trễ âm thanh, VoiceOver, Dynamic Type lớn nhất, giảm chuyển động.

## 5. Dữ liệu và đồng hồ mẫu

- Đồng hồ cố định Thứ Ba 08/12/2026 06:30 giờ Việt Nam (+07:00), đúng ngày của bản vẽ. Unit test và UI test truyền đồng hồ giả (shared-common-ui mục 1.3), không đổi giờ của máy.
- Dữ liệu mẫu lấy đúng như bản vẽ của luồng (vd ngày giỗ Bà nội 8/11 âm, rơi vào Thứ Tư 16/12/2026, năm thứ 28). Mỗi spec luồng ghi dữ liệu mẫu ở bảng đầu.
- Dữ liệu mẫu của preview viết trong file preview của màn; mẫu dùng ở ≥ 2 module mới đưa về `core:ui`.
- UI test luồng nhiều màn dựng `App()` với Koin module thay thế: Repository giả trong bộ nhớ (hoặc Room trong bộ nhớ), đồng hồ cố định, gói nội dung mẫu, `FakeAnalytics` ghi lại event, Manager giả (quyền, âm thanh, rung, chia sẻ, cài đặt máy) trả kết quả theo ca.

## 6. Preview cần có cho mỗi màn

| Preview | Khi nào | So với |
|---|---|---|
| Mỗi dòng trong bảng "Trạng thái" của màn, sáng, `widthDp = 360`, `heightDp` = chiều cao khung của bản vẽ (800, màn cuộn theo khung, vd 3.7 là 1720) | Luôn có | Ảnh `docs/design/screens/<FF.SS>_<Tên>.png` qua `ui_compare.py`; trạng thái không có bản vẽ thì soát bằng mắt theo spec |
| Trạng thái chính, giao diện tối | Luôn có | Token tối (README mục "Token màu"); `docs/design/giao-dien-toi.png` nếu có màn đó |
| Trạng thái chính, `fontScale = 2f` | Màn có chữ | Không cắt chữ, không chồng |
| Trạng thái chính, `widthDp = 320` | Màn có tên dài, chữ người dùng nhập | Không tràn, xuống dòng đúng |

- Lệnh: `android preview render <module> --fqn=<preview> --component-tree --format=json` rồi `python3 .claude/skills/just-test/scripts/ui_compare.py --preview <ảnh> --figma docs/design/screens/<FF.SS>_<Tên>.png --width-dp 360 --figma-crop-top-dp 28` (ảnh bản vẽ có thanh trạng thái 28 dp). Render module KMP là spike của tech-design mục 17 bước 4; không được thì `android studio render-compose-preview`.
- Tên preview `<Màn><TrạngThái>Preview`, `private`, bọc `Theme`, nhận state giả qua `XxxContent`.
- Đạt khi: kích thước, vị trí trong `--component-tree` khớp khối "Bố cục (tự trích)" ±1 dp; màu đúng token; chữ đúng chuỗi; ảnh Diff không còn vùng lệch ngoài phần do font render khác trình duyệt. Chỗ lệch giữ lại ghi lý do. Không đặt ngưỡng % pixel cố định.

## 7. Máy ảo (Android)

- Cài một lần khi dựng repo: chép just-test vào repo (`references/install.md`); `.claude/work/` vào `.gitignore`; AVD `hoadang` qua `emu.sh` (thêm một dòng map vào `app_code`), biến thể `hoadang-api30` cho ca Android 11; `config.json` có `apk_glob` = `androidApp/build/outputs/apk/debug/*.apk` và `first_open.steps` theo 1.2 "Bắt đầu" → 1.3 "Tiếp tục" → 1.4 chọn một mục, "Tiếp tục" → 1.5 "Bật nhắc" (quyền, `optional`) hoặc "Để sau" → 1.6 "Xong".
- Bật máy: `E=~/.claude/skills/android-emulator/scripts/emu.sh; S=$($E up hoadang --headless); [ -n "$S" ] && [ "$(adb -s $S get-state)" = device ] || exit 1`.
- `drive.py`: gom các ca `Máy ảo · drive` của đợt đang làm vào một lượt máy; công thức quyền ba nhánh, mở từ thông báo khi app tắt / đang mở, process death, `dumpsys alarm` / `dumpsys power`. App không có ads, remote config: không dùng `close_ad`, `rc`. Xong lượt: trả quyền, `D screen reset`, `D net full`, `$E down`.
- Đo lường bản 1 ghi log Kermit tag `Analytics` dạng `<event> k=v k=v` (shared-common-ui mục 1.6); ca khói dùng `drive.py act … --grep Analytics`.

## 8. Báo cáo

- `.claude/work/<Fxx>/test-report.md` theo mẫu just-test: `| # | Ca | Lớp | Kết quả | Bằng chứng |`, bằng chứng là `<TestClass>#<method>`, ảnh `ui-<preview>.png`, dòng log.
- "Đạt" chỉ khi đã chạy; đọc code mà suy ra thì ghi "chưa test, đọc code thấy …". Phần iOS chưa chạy (chưa có Mac) và ca máy thật liệt kê riêng.
- Unit test, UI test giữ trong repo làm regression.

## 9. Review cuối trước bàn giao

Chạy sau khi code xong mỗi bước trong bảng "Kế hoạch dựng" của từng `features/Fxx-*.md`, trước khi báo xong hay commit. Cột "Review cuối" của mỗi bước ghi hai review mặc định, và review tuỳ chọn kèm chỗ dễ có vấn đề; lúc chạy thì xét theo diff thật của bước (Khang chỉnh 28/11/2026: perf, ANR là tuỳ chọn).

| Review | Khi nào chạy | Ai chạy | Ghi chú |
|---|---|---|---|
| `/code-review` mức `medium` (bug logic) | Mặc định, mọi bước có code | Claude | `max` / `ultra` chỉ khi Khang yêu cầu |
| `/simplify` (gọn hoá) | Mặc định, mọi bước có code | Claude | |
| Skill `jetpack-compose-performance` (perf), tuỳ chọn | Chỉ khi diff đụng UI Compose: recomposition, danh sách, hoạt ảnh nặng. Diff không đổi Compose thì bỏ | Kiro READ-ONLY (bậc S2), trả `FINDINGS` có file:line | Cột "Review cuối" ghi chỗ cần soát kỹ (vd "42 ô, vẽ dấu") hoặc "khi diff đổi Compose" |
| Skill `anr-audit-and-fix` (ANR), tuỳ chọn | Chỉ khi diff đụng I/O (Room, DataStore, đọc gói nội dung, ảnh, sao lưu), coroutine / dispatcher, khởi động, receiver / service / WorkManager, thông báo / báo thức, âm thanh, widget, hoặc việc nặng có thể nằm trên luồng chính. Thuần logic, màn tĩnh thì bỏ | Kiro READ-ONLY (S2), song song với perf | Code `commonMain` chạy cả trên iOS: việc nặng trên luồng chính cũng làm đơ iOS, nên soát cả phần chung |
| Không review | Diff chỉ có chuỗi, tài liệu, asset | | Ghi một dòng là bỏ qua |

Bảng "Skills và agent" trong `CLAUDE.md` của dự án đã sửa khớp với bảng trên (Khang duyệt, 28/11/2026).

Sau khi chạy:

1. Claude gộp `FINDINGS`, soát chéo (bỏ ca báo sai, ghi lý do), quyết chỗ cần sửa.
2. Giao Kiro sửa bằng brief cụ thể (skill `kiro-hands`), review diff theo checklist của skill.
3. Chạy lại: `./gradlew :androidApp:compileDebugKotlin :androidApp:compileReleaseKotlin`, `./gradlew :shared:compileKotlinIosSimulatorArm64` (cần Mac có Xcode; đang tạm hoãn, mục 4), `bash tools/check-rules.sh` ra 0 vi phạm, test của module đã sửa (`:<module>:allTests`; phần iOS trên Mac), preview của màn đã đụng.
4. Báo cáo bàn giao ghi đã chạy review nào, vì sao, kết quả từng bước (CLAUDE.md: "báo cáo ghi đã chạy bước nào và vì sao"); commit theo quy ước commit của `CLAUDE.md` dự án.

## 10. Android và iOS: rà parity toàn app

Mỗi dòng là một chỗ hai nền tảng làm khác nhau; cột "Màn" chỉ nơi gặp. Spec từng luồng có bảng "Android / iOS" chi tiết.

| Khu vực | Android | iOS | Màn | Test iOS |
|---|---|---|---|---|
| Quay lại | Back của hệ thống, predictive back (`NavDisplay` + `PredictiveBackHandler`) | Vuốt từ mép trái; cách nối cử chỉ iOS với Navigation 3 là spike (tech-design mục 13.2, 17) | Mọi màn đẩy; form có xác nhận bỏ thay đổi | `iOS · sim` (kịch bản back), `Máy thật` (cảm giác vuốt) |
| Chia sẻ chữ / ảnh | Sharesheet | `UIActivityViewController` | 2.6, 2.7, 5.2, 5.8, 6.1, 8.3 | `iOS · XCUITest` |
| Lưu ảnh vào thư viện | MediaStore, không quyền | `PHPhotoLibrary` mức chỉ thêm, hỏi quyền lần đầu (`NSPhotoLibraryAddUsageDescription`, Khang duyệt 18/12/2026) | 2.6, 2.7 | `iOS · sim` (đã kiểm 18/12/2026), `Máy thật` |
| Chọn ảnh | Photo Picker | PHPicker, không quyền | 4.4, 4.12 | `iOS · XCUITest`, `Máy thật` (HEIC, ảnh lớn) |
| Rung | `HapticFeedbackConstants` theo API | `UIFeedbackGenerator` (iPad không rung) | Mọi chạm có `haptic.*` | `Máy thật` |
| Âm thanh pháp khí | `SoundPool` | `AVAudioPlayer` + `mixWithOthers`; tuỳ chọn kêu khi gạt im lặng | 7.2–7.11 | `Máy thật` |
| Chuông khi tắt màn hình | Báo thức chính xác + âm thanh của thông báo (tech-design mục 10) | Thông báo lặp, âm thanh < 30 giây, ngân sách 64 | 9.x, nhắc | `Máy thật` (8 giờ) |
| Quyền thông báo | `POST_NOTIFICATIONS` (13+), không hỏi lại được thì mở cài đặt app | Hỏi một lần, sau đó mở Cài đặt | 1.5, 2.8, 5.2 | `iOS · XCUITest` |
| Báo thức chính xác | Màn 9.10 khi chưa có quyền | Không có | 9.9, 9.10 | Không áp dụng |
| Widget | Glance (`androidApp`) | WidgetKit + App Group (`iosApp`) | 11.x | `iOS · XCUITest`, `Máy thật` |
| Kính mờ | Haze; Android 11 nền đục, không làm mờ (D11) | Haze trên iOS | Mọi màn | `iOS · sim` (render), `Máy thật` (độ mượt) |
| Vùng an toàn, bàn phím | `WindowInsets` edge-to-edge, IME | Vùng an toàn (tai thỏ, vạch home), bàn phím iOS qua `WindowInsets` của Compose | Mọi màn; form 4.4, 4.8, 10.5 | `iOS · sim` |
| Giữ màn hình sáng | `keepScreenOn` | `isIdleTimerDisabled` | 6.x, 7.3, 7.7 | `Máy thật` |
| Tệp sao lưu | SAF (`CreateDocument` / `OpenDocument`) | `UIDocumentPickerViewController` | 10.6, 10.7 | `iOS · XCUITest` |
| Trợ năng | TalkBack | VoiceOver (Compose Multiplatform hỗ trợ, PRD NFR-04) | Mọi màn | `iOS · sim` (semantics), `Máy thật` (VoiceOver) |
| Cỡ chữ | Cỡ chữ máy tới 200% | Dynamic Type | Mọi màn | `iOS · sim` |
| Giảm chuyển động | Tắt hiệu ứng động, tiết kiệm pin → `MotionManager` | Reduce Motion, Low Power | Mọi hoạt ảnh | `Máy thật` (cờ hệ thống); hành vi theo mức: `UI JVM` + `iOS · sim` |
| Mở cài đặt, email, đường dẫn | Intent | `UIApplication.open` | 2.8, 6.6, 9.10 | `iOS · XCUITest` |
| Tài nguyên (font, ảnh, Lottie qua Compottie) | `composeResources` chung | Chung | Mọi màn | `iOS · sim` |
| Phát nền khi khoá máy, đọc to (bản 2) | Media3 | Phiên `playback` | 12.x | Bản 2 |
