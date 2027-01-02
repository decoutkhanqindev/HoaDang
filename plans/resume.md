# Điểm dừng (resume)

## Điểm dừng gói 015 (28/12/2026, máy văn phòng → máy nhà)

Mục này mới nhất. Bản 1.0.0 đã xong phần code trên Android và iOS. Không còn việc nào làm dở. Còn lại là việc của Khang, ở mục "Bản 1 còn gì" ngay dưới.

Khi nhận ở máy nhà:

1. Đã push 28/12/2026 từ máy nhà (Khang bảo): `origin/main` = `d8cee9b`. Trước khi push, 31 commit sau `382bbf5` đổi tên tác giả từ `khang-dev` sang `Minh Khang` nên mã commit khác bản ở máy văn phòng (`8968b98` thành `d8cee9b`), nội dung giống hệt. Ở máy văn phòng: không push, không merge `main` cũ; lấy lại theo `origin/main`, và đặt `git config user.name "Minh Khang"` cho riêng repo.
2. Ghi chuyển máy 015 và phần bỏ Kiro trong `CLAUDE.md`, `HANDOFF.md` đi theo gói lúc chưa commit; đã commit, push ở máy nhà 28/12/2026 (Khang bảo). Máy nhà build, test lại cùng ngày: `assembleDebug`, `assembleRelease`, biên dịch iOS đạt, test host 1018, 0 fail.
3. `design-source/x-spiritual-v2` là nguồn bản vẽ v2, lần đầu đi theo gói. `context/canvas/` vẫn là bản 14, trước revamp v2.
4. Máy nhà chạy Windows thì không build, test được iOS.

Đã chạy ở máy nhà 28/12/2026: `/code-review` medium và `/simplify` cho cả đợt 26/12, sửa 1 lỗi nhãn đọc màn hình (`build-log.md` dòng "Trả nợ review đợt 26/12"), đã commit.

### Kiểm lần cuối (máy văn phòng, 28/12/2026, trước khi đóng gói 015)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :androidApp:compileReleaseKotlin :shared:compileKotlinIosSimulatorArm64 testAndroidHostTest :feature:practice:iosSimulatorArm64Test` | Đạt. Test host 1018, 0 fail. Lần đầu hỏng vì đĩa máy đầy, không do code |
| `iosSimulatorArm64Test` cả 20 module | 953 test, 0 fail. Chạy 26/12/2026; hôm nay chỉ chạy lại `feature:practice` vì chỉ module này đổi sau đó |
| `bash tools/check-rules.sh` | 0 vi phạm (56 rule) |
| Bản release (R8) trên AVD `hoadang`, 5 XCUITest trên simulator | Đạt 26/12/2026, chưa chạy lại hôm nay. Chưa thử máy thật |

Thêm ở máy nhà 29/12/2026, đã commit: 8 sự kiện đo lường còn thiếu so với PRD mục 13 (`build-log.md` dòng "8 sự kiện đo lường").

Thêm ở máy nhà 02/01/2027, đã commit: công tắc "Rung khi chạm", ẩn công tắc ẩn danh, nút cập nhật nội dung và nút biểu mẫu khi chưa có gì phía sau, gói nội dung `0.3.1` (`build-log.md` dòng "Công tắc rung, ẩn chỗ chưa dùng được"). Không còn việc code nào của bản 1; còn lại là phần của Khang ở mục dưới. Nguồn bản vẽ sửa cùng đợt nằm ở `design-source` ngoài repo, nên lần chuyển máy tới phải đóng gói lại.

## Trang web (02/01/2027, máy nhà)

Thư mục `website/` có chính sách quyền riêng tư, điều khoản sử dụng và trang chính. Chưa lên mạng. Khang làm theo đúng thứ tự:

1. GitHub, repo `HoaDang`, Settings › Pages › Build and deployment › Source: chọn "GitHub Actions". Làm trước khi push, nếu không lượt chạy đầu sẽ hỏng.
2. Push `main`. Workflow "Deploy website" tự chạy khi `website/` đổi; chạy tay được ở tab Actions.
3. Mở thử `https://decoutkhanqindev.github.io/HoaDang/privacy-policy.html` và `https://decoutkhanqindev.github.io/HoaDang/terms-of-service.html`.
4. Điền địa chỉ chính sách vào App Store Connect và Play Console. Trong app đã điền `PRIVACY_POLICY_URL`, `FEEDBACK_EMAIL` (02/01/2027); nút chính sách báo 404 cho tới khi trang lên mạng.

Email và Telegram trên trang lấy từ trang của Dex Reader. Đây là bản nháp chưa qua luật sư. Phải sửa chính sách trước khi phát hành bản có quảng cáo, đo lường gửi ra ngoài, hoặc tải nội dung từ mạng.

## Bản 1 còn gì (26/12/2026, máy văn phòng)

Code bản 1 xong phần không cần Khang (`build-log.md` dòng "Hoàn thiện bản 1"). Còn lại:

- Khang làm: ký bản phát hành (Android, iOS), bật trang web (mục "Trang web"), `APP_STORE_ID`, link biểu mẫu báo sai chữ, khai báo trên hai store, nghe thử 9 tiếng pháp khí, máy thật, beta.
- Để sau bản 1: nơi đặt gói nội dung cập nhật; kinh Dược Sư, Địa Tạng, Báo Hiếu; sao Ngọc Hạp.
- Đã commit 26/12/2026 (Khang bảo), đã push từ máy nhà 28/12/2026. Máy văn phòng không push được (403: tài khoản GitHub ở máy đó không có quyền ghi vào repo).

## Nhận gói 014 ở máy văn phòng (21/12/2026)

Đã nhận xong, repo ở máy văn phòng là repo của gói (`HEAD` = `origin/main` = `382bbf5`). Bước 1 – 4 của mục dưới đã làm; việc kế tiếp là mục "Việc kế tiếp" bên dưới, trừ hai phần đã xong ở đây (test iOS, biên dịch widget Swift).

- `unpack.sh`: MANIFEST khớp. Bản cũ giữ ở `~/Documents/HoaDang.bak-20261221-093544` (lịch sử cũ mang email công ty, nhánh `a-cleanup`, `revamp-v2` tới `9858070`, hai worktree; không push, không merge), `~/reskin/figma-reskin/x-spiritual.bak-20261221-093544` (chỉ khác bản trong gói ở hai thư mục do `build_handoff.py` sinh ra), `~/Documents/hoadang-context.bak-20261221-093544`. Giữ 3 script pipeline và `env.sh` của máy văn phòng; bản trong gói là bản chạy được trên Windows (`tempfile`, `$HOME`), cùng logic. `x-spiritual-v2` ở máy văn phòng không bị đụng.
- `git config user.email` của repo đặt theo email tác giả commit cuối (bước 2); `user.name` vẫn là `khang-dev`, máy nhà ký "Minh Khang".
- `git fetch`: `origin/main` vẫn là `382bbf5`, máy nhà không push gì sau lúc đóng gói, nên giữ 9 tệp chưa commit của gói (bước 3).
- Tệp riêng máy văn phòng chép lại từ bản cũ, không commit: `gradle.properties` (`org.gradle.tooling.parallel=true`), `gradle/gradle-daemon-jvm.properties`. `local.properties` do `unpack.sh` tạo, giống bản cũ.

| Lệnh (máy văn phòng, macOS, Xcode) | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :androidApp:compileReleaseKotlin :shared:compileKotlinIosSimulatorArm64 allTests --continue` | Đạt (10 phút). Test host 1003, test iOS 942, 0 fail, 0 bỏ qua. Lần đầu chạy test iOS từ khi revamp v2 |
| `bash tools/check-rules.sh` | 0 vi phạm (56 rule) |
| `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -destination "platform=iOS Simulator,name=iPhone 18 Pro Max" build` | Đạt. Widget Swift `HoaDangWidget.appex` biên dịch được (lần đầu từ R4) và nằm trong app. 1 cảnh báo link: một tệp ICU trong `Shared.framework` dựng cho iOS simulator 18.5, app nhắm 17.0 |
| Chạy app v2 trên simulator, XCUITest | Chưa chạy |

9 tệp chưa commit của gói đã commit 21/12/2026 (Khang bảo): sửa build release (thêm dependency `lifecycle-runtime-compose` cho `androidApp`) và ghi chuyển máy 014, cùng mục này. Chưa push. `git status` chỉ còn hai tệp riêng máy văn phòng.

## iOS bản v2 trên simulator (21/12/2026, máy văn phòng)

Xong mục "Việc kế tiếp" 1 bên dưới (phần simulator): app v2 chạy, chuyển động mõ, chuông, khánh, chuỗi hạt, nhang, đổi nền trang đọc đạt; widget 11.3 (trừ màn hình khoá) đạt sau khi sửa cắt chữ ở widget "Ngày nhỏ"; XCUITest 5/5 (ca chọn ảnh nâng thời gian chờ). Chi tiết: `build-log.md` dòng "iOS v2 trên simulator". Cùng ngày gọn header `Shared.h` theo 5 mục interop của phiên "Tìm hiểu iOS trên KMP" (dòng "Interop iOS: gọn header"); gỡ comment học tập trong `shared/build.gradle.kts` (Khang đồng ý). Đã commit, chưa push. Chuông, khánh lắc tắt dần theo motion-spec (khoảng 9,5 và 7 giây): Khang chốt giữ, đã sửa câu "dừng sau khoảng 2 giây" ở `revamp-v2/motion.md` mục 4.

## Nội dung thật (21/12/2026, máy văn phòng)

Khang bỏ lớp duyệt nội dung, bảo Claude tự chọn, miễn phí. Gói `0.2.0` có 11 bài kinh, chú (âm Hán Việt, Unlicense; Kim Cang, Di Giáo thêm 22/12/2026), câu niệm thật, 365 câu ca dao, tục ngữ, 50 bài văn khấn (Claude soạn theo khuôn cổ truyền, Khang duyệt dàn ý và 8 bài mẫu; `plans/van-khan-dan-y.md`), tóm tắt, lưu ý và sắm lễ (mặn, chay) của 9 dịp lễ (`plans/dip-le-noi-dung.md`). Tìm kiếm đưa bài khớp tên lên trước. Ngày nghỉ lễ 2026–2027 thật (`plans/ngay-nghi-le-2026-2027.md`; năm 2028 chưa có vì chưa công bố lịch Tết, Quốc khánh). Bản vẽ v2 và spec 5.7 đã đổi "dâng sao giải hạn" thành "ban Phật tại gia". Tất cả đã commit 22/12/2026, chưa push; `RoomRepositoriesTest` bản cuối đạt 13/13 trên máy ảo `hoadang`. Lịch vạn sự bản 2 và quy tắc giỗ có nguồn (`plans/quy-tac-gio-van-su.md`, 22/12/2026); bộ sao Ngọc Hạp chưa làm. Còn: kinh Dược Sư, Địa Tạng, Báo Hiếu (chưa có bản tiếng Việt được phép dùng lại; lượt 3). Chi tiết: `docs/research/nguon-kinh-chu-2026-12.md`.

## Thêm 5 dịp lễ (28/12/2026, máy nhà)

Gói nội dung lên `0.3.0`: 14 dịp lễ (thêm Hàn Thực, Giỗ Tổ, Phật Đản, Trung Thu, Hạ Nguyên), 51 bài văn khấn (thêm VK51 Giỗ Tổ, Khang duyệt). Đã commit. Chi tiết: `build-log.md` dòng "Thêm 5 dịp lễ".

## Kiểm trên máy ảo (25/12/2026, máy văn phòng)

Các mục "chưa xem trên máy" của đợt 22/12 đã kiểm trên AVD `hoadang` headless (`build-log.md` dòng "Kiểm trên máy ảo các mục còn nợ"). 4 chỗ thấy khi kiểm đã sửa cùng ngày (dòng "Sửa 4 chỗ thấy khi kiểm máy ảo"), gồm nút "Đọc" ở 8.3 ghim đáy màn (Khang chọn phương án A). Tiếng pháp khí mới vẫn chờ Khang nghe thử.

## Nguồn bản vẽ v2 (21/12/2026, máy văn phòng)

Nguồn bản vẽ từ nay là `~/reskin/figma-reskin/x-spiritual-v2` (Khang chốt 21/12/2026); `x-spiritual` (bản 14) chỉ để so. Gói chuyển máy kế tiếp mang `design-source/x-spiritual-v2` (đã xong mục "Việc kế tiếp" 5 bên dưới về phía script). Canvas v2 chưa có; muốn publish thì tải ảnh v2 lên canvas trước (ghi chú `CANVAS_LINK.txt`). Chi tiết: `build-log.md` dòng "Chốt nguồn bản vẽ v2".

## Điểm dừng mới nhất (20/12/2026, máy nhà, gói 014)

Gói 014 (máy nhà → máy văn phòng) thay gói 013 (cùng ngày, đóng trước khi sửa lỗi build release). Revamp UI v2 (R0–R6, rà soát cuối, so từng màn với bản vẽ ở 100% và 200%) đã xong, gộp vào `main`. `HEAD` = `origin/main` = `382bbf5`. Chưa commit, đi theo gói: phần sửa build release (`androidApp/build.gradle.kts` và lệnh kiểm trong tài liệu, `build-log.md` dòng "Build bản release") và ghi chuyển máy 014; commit khi Khang bảo. Không còn việc nào làm dở. Mục "Gói handoff 012" bên dưới là lịch sử, "chưa push" ở đó không còn đúng.

Khi nhận ở máy văn phòng:

1. Dùng repo trong gói, không merge với bản cũ: lịch sử git đã đổi tác giả và hash (`6e2c0d5`, `1922644`, `0bb71dc` thay `ab601a4`, `9858070`, `0f219b1`). `unpack.sh` đổi tên bản cũ thành `*.bak-<ngày giờ>`. Không push nhánh từ bản cũ.
2. Trước khi commit, đặt email tác giả cho riêng repo này: `git config user.email "$(git log -1 --format=%ae)"`. Email mặc định của máy văn phòng là email công ty, đã phải viết lại lịch sử một lần vì chỗ này.
3. Không cần `git pull`: gói có đủ. Chỉ khi phần chưa commit đã được push từ máy nhà sau lúc đóng gói thì bỏ bản trong gói (`git restore .`) rồi `git pull --ff-only`.
4. Chạy lệnh ở mục "Kiểm lần cuối (máy nhà, 20/12/2026, trước khi đóng gói 014)".

Việc kế tiếp:

1. Chỉ máy Mac làm được: chạy test iOS (`allTests`); biên dịch widget Swift (sửa ở R4, chưa biên dịch lại); chạy app bản v2 trên simulator, xem chuyển động mõ, chuông, khánh, chuỗi hạt, nhang và widget 11.3.
2. Máy thật: rung, chạm hai ngón, độ trễ gõ mõ; 9.10 trên Android 12 (API 31–32); các ca iPhone ở mục "Việc kế tiếp" bên dưới.
3. Chưa xem trên máy ảo: 11.4 và chuông chánh niệm khi bật (cần Khang bấm cho phép thông báo), khôi phục từ một tệp sao lưu thật.
4. Nợ biết trước: ~~cửa sổ chọn widget chỉ hiện khung chờ~~ (22/12/2026 đã có `previewImage` cho 4 widget, đã xem trên máy ảo; xem trước sinh động Android 15+ chưa làm). 22/12/2026 cũng làm (đã commit, chưa push; đã xem trên máy ảo Android và simulator iPhone): tên trên máy "Lịch Âm Hoa Đăng" (PRD 14.4), dấu sen in chìm trên widget và nền sơn mài ở khung xem trước 11.1 (flow-11 quyết định 21, 22); đổi cỡ chữ hệ thống thì widget chỉ vẽ lại ở lần cập nhật kế tiếp.
5. Gói gửi về nhà lần sau mang thêm `~/reskin/figma-reskin/x-spiritual-v2` (nguồn bản vẽ v2): `pack.sh` chỉ đóng `x-spiritual` (bản 14), nên máy nhà chưa xuất lại được bản vẽ.
6. Ngoài code: gói nội dung đã duyệt, tiếng thật, quy tắc giỗ và lịch vạn sự, `APP_STORE_ID`, nơi đặt gói cập nhật.

## Gói handoff 012 (19/12/2026)

Cập nhật 19/12/2026, **gói handoff 012** (máy văn phòng → máy nhà). Phiên máy văn phòng 19/12 (điều phối qua bridge Lark, chế độ TỰ CHỦ — Khang tạm không duyệt):

**1. Việc A — dọn code (chỉ phần test được trên AVD/simulator): XONG.** 10 commit đã gộp lên `main` (HEAD `6e2c0d5`), CHƯA push. Sửa: chuông thiền mất sau reboot (kiểm `adb reboot` AVD: kêu), receiver có hạn giờ, tim yêu thích kẹt, onboarding Back, "gần đây" thiếu bài, tiếng chuông iOS không chép lại, cài đặt lưu lỗi → hoàn lại + báo, sao lưu báo lỗi ghi, bộ chọn ngày nhầm tháng, `app_open` iOS gửi 2 lần (chi tiết `build-log.md`). Việc chỉ-máy-thật + nội dung/config phát hành: BỎ QUA đợt này (Khang chốt). 2 món treo (gom DatePicker today+prayer về `core:ui`; CompositionLocal trong item lazy) đã GỘP sang phần code revamp, CHƯA làm.

**2. Revamp UI v2 — nhánh `revamp-v2` (tách từ `6e2c0d5`, CHƯA push).** Khang đã duyệt toàn bộ 12 luồng design + icon launcher. Commit trên nhánh:
- `6fb02f9` R0: dev handoff ở `docs/design/revamp-v2/` (README/tokens/components/assets/flows/motion) + regen màn/spec.
- `af99d79` R1: theme `sen-giay` (men ngọc/vàng kim/giấy dó) + font Lora + nền chung + chỉ sáng (bỏ dark + themeMode).
- `0bb71dc` R2: icon màu + huy hiệu + thanh tab mới.
- `1922644` WIP: áp icon launcher + font Lora + app res (androidApp/iosApp) + design assets + spec — **CHƯA build/test** (chụp lúc đóng gói; dừng sau R2 theo lệnh Khang).

**Việc kế tiếp (máy nhà):** tiếp revamp từ `revamp-v2` — build/kiểm lại cụm WIP icon launcher `1922644` trước, rồi R3+ (các màn còn lại theo `docs/design/revamp-v2/`), kèm 2 món gộp (gom DatePicker; CompositionLocal lazy-item). Mở session mới đọc `plans/ui-revamp.md` + `docs/design/revamp-v2/`. Việc A đã trên main. KHÔNG push tới khi Khang bảo. Vận hành bg session (tránh ghost): xem `~/Desktop/lark-claude-bridge/SHARED.md`.

---

Cập nhật 18/12/2026, gói handoff 011 (thay gói 007 – 010 chưa gửi) (máy văn phòng → máy nhà). Gói trước: 006 (08/12/2026, máy nhà → máy văn phòng), 005 (01/12/2026, máy văn phòng → máy nhà), 004 (01/12/2026, máy nhà → máy văn phòng), 003 (30/11/2026, máy văn phòng → máy nhà), 002 (30/11/2026, máy nhà → máy văn phòng), 001 (28/11/2026, máy văn phòng → máy nhà). Quy tắc chuyển máy: [`HANDOFF.md`](../HANDOFF.md). Bản vẽ và canvas ở tài khoản mới: `HANDOFF.md` mục 6. Đổi gì theo từng đợt: [`CHANGELOG.md`](../CHANGELOG.md).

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
| Bộ hoa sen mới (app) + màn chờ chờ xong trình tự | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| M6-5: thẻ nhắc 2.8 | Xong ở máy nhà 30/11/2026, đã review (`/code-review` medium, skill perf, ANR), chạy trên AVD `hoadang`, đã commit |
| Bước shared element: SE-1 khung chuyển màn, SE-2 tờ lịch → 2.5, SE-3 hai hoa sen trôi, SE-4 sheet làm mờ + vuốt lưới tháng | SE-1, SE-2, SE-3 đã commit; SE-4 xong ở máy nhà 01/12/2026, đã review, chạy trên AVD `hoadang`, đã commit; xong cả 4 bước (flow-02 quyết định 32) |
| Đổi kiến trúc theo review (ADR-001 gộp `core:calendar` vào `core:domain`, ADR-002 cài đặt qua domain, ADR-004 test đồ thị Koin, sửa crash iOS màn Hôm nay) | Xong ở máy văn phòng 01/12/2026, đã review (`/code-review` medium, skill perf, ANR), chưa chạy app trên máy, đã commit, push ở máy nhà 01/12/2026 |
| Effect của ViewModel qua `Channel(BUFFERED)` | Xong ở máy văn phòng 01/12/2026, đã review (`/code-review` medium, skill perf, ANR; `/simplify` ở máy nhà), chưa chạy app trên máy, đã commit, push ở máy nhà 01/12/2026 |
| M4 nhóm 2 + spike Android (6 bước, Khang bảo làm ở máy nhà 01/12/2026: 1 spike; 2 `ScreenAwakeManager`, `FileTransferManager`; 3 `SoundManager`; 4 `BellManager`; 5 `PortraitManager`; 6 `WidgetManager`) | Bước 1 spike xong 02/12/2026 (`plans/spike-m4-android.md`; Khang duyệt khai quyền báo thức chính xác và phương án A, shared-platform quyết định 13); bước 2 `ScreenAwakeManager`, `FileTransferManager` xong 02/12/2026 (`build-log.md` dòng "M4 nhóm 2, bước 2"); cả hai đã commit, push; bước 3 `SoundManager` xong 02/12/2026 (`build-log.md` dòng "M4 nhóm 2, bước 3"; tiếng tạm, shared-platform quyết định 14); bước 4 `BellManager` xong 02/12/2026 (`build-log.md` dòng "M4 nhóm 2, bước 4"; quyết định 15); bước 3–4 đã commit, push; bước 5 `PortraitManager` xong 02/12/2026, đã commit, push (`build-log.md` dòng "M4 nhóm 2, bước 5"; quyết định 16); bước 6 `WidgetManager` xong 02/12/2026, đã commit, push (`build-log.md` dòng "M4 nhóm 2, bước 6"; quyết định 17). M4 nhóm 2 xong phần Android; iOS lùi sang M-iOS (danh sách nợ ở mục 14) |
| M7: luồng 3–10 và luồng 1 (11 bước, hai làn; Khang duyệt 02/12/2026, cho tự commit, push mỗi luồng) | Đang làm ở máy nhà từ 02/12/2026: 7-1, 7-7 xong (`build-log.md` dòng "M7-1 + M7-7"), 7-2 (3.3–3.7) xong (dòng "M7-2"), đều đã commit, push; Khang bảo Claude tự viết tiếp (Kiro chưa cài lại); 7-8a (7.1–7.6) và 7-8b (chuỗi hạt 7.7–7.11) xong, đã commit, push (dòng "M7-8a", "M7-8b"; câu niệm trong `phrases.json` là chữ mẫu); 7-3 (4.1–4.3, 4.7, 4.9, kèm 4.6 mở từ 4.7) xong, đã commit, push (dòng "M7-3"); 7-4a (form 4.4–4.6) xong, đã commit, push (dòng "M7-4a"); 7-4b + 7-4c (ảnh 4.10–4.12, sự kiện 4.8) xong, đã commit, push (dòng "M7-4b + M7-4c"); luồng 4 xong; 7-5a (màn đọc 6.1–6.7) xong, đã commit, push (dòng "M7-5a"); 7-5b (văn khấn 5.4–5.7) xong, đã commit, push (dòng "M7-5b"); 7-5c (lời khấn 5.8–5.9) xong, đã commit, push (dòng "M7-5c"); luồng 5 xong; 7-6 (tủ kinh 8.1–8.4) xong, đã commit, push (dòng "M7-6"); làn 1 xong; 7-9 (thiền, chuông chánh niệm 9.1–9.10) xong, đã commit, push (dòng "M7-9"); máy văn phòng 08/12/2026: 7-10a … 7-11 xong, đã commit, chưa push (dòng "M7-10a" … "M7-11"); hết M7; M8-1 xong (dòng "M8-1"), kế tiếp M8-2 (rà toàn app); chi tiết mục "Việc kế tiếp" số 15 |
| M8: widget và rà toàn app (2 bước) | Xong ở máy văn phòng 08/12/2026: M8-1 (`bf64116`), M8-2 (`build-log.md` dòng "M8-2"); đã commit, chưa push |
| M-iOS | Làm ở máy văn phòng 08/12 – 17/12/2026, đã commit, chưa push (40 commit sau `7ff6095`, danh sách ở `CHANGELOG.md` mục 08/12 … 17/12): 12 Manager iOS, chạm thông báo, widget WidgetKit theo 11.3 + 2 widget màn hình khoá, icon + màn khởi động, XCUITest 5 ca; ngoài kế hoạch: nền mờ sau sheet, onboarding 1.3 / 1.6, xem trước widget 11.1, widget Glance theo 11.2, món sắm lễ tự thêm (CSDL bản 2), gọi người đã khuất theo quan hệ; dọn nợ 17/12 (`launchNonCancellable`, xoá dấu sắm lễ cũ). Đạt: test iOS và test host mọi module, spike vuốt back và Room trên iOS, chuông khi app ở nền, đi hết luồng trên simulator. Phần code làm được trên simulator đã xong; còn lại cần máy thật hoặc Khang (mục "Việc kế tiếp") |

Dừng 18/12/2026 ở máy văn phòng để đóng gói 011 mang về máy nhà (thay gói 007 – 010 chưa gửi; Khang bảo làm nốt phần còn lại ở máy văn phòng rồi sửa phát hiện Dynamic Type). `HEAD` = `fb41eca` + commit ghi chuyển máy 011, hơn `origin/main` (`7ff6095`) 53 commit, chưa push. Không có việc nền nào của Hoa Đăng đang chạy: đã `./gradlew --stop`, tắt AVD `hoadang-api30`, không có simulator iOS, Kiro không chạy cho repo này.

Tiếp ở máy văn phòng 19/12/2026 (gói 011 tạm hoãn, Khang bảo sửa thẳng repo máy văn phòng): việc A, dọn code thử được trên AVD / simulator, xong 2 đợt (`build-log.md` dòng "Dọn code đợt 1 (việc A)", "Dọn code đợt 2 (việc A)"): 9 commit sửa + 1 commit tài liệu, làm trong worktree `.claude/worktrees/a-cleanup` (nhánh `a-cleanup`), gộp lên `main` bằng `merge --ff-only` (Khang cho phép), chưa push. Revamp UI do session khác lo, việc A không đụng.

## Việc kế tiếp (theo thứ tự)

Làm trước, khi nhận gói 011 ở máy nhà:

- Kiểm theo mục "Kiểm lần cuối (máy văn phòng, 18/12/2026, trước khi đóng gói 011)". Thay đổi chưa commit từ 09/12/2026 đã review và commit (`db99cad`); `git status` chỉ còn hai tệp riêng máy văn phòng nếu có. `git status` sẽ còn thay đổi chưa commit, không thuộc phiên đóng gói, đọc kỹ trước khi làm:
  - các tệp từ 09/12/2026 (rule back đóng sheet, check đi kèm, `AppNavDisplay.kt`, `MainNavDisplay.kt`, `AppScenario.kt`): Khang bảo review rồi commit (18/12/2026), đã commit `db99cad`;
  - `gradle.properties` (Android Studio thêm `org.gradle.tooling.parallel=true`) và `gradle/gradle-daemon-jvm.properties` (JDK 25 cho daemon) là tệp riêng máy văn phòng, không đưa vào gói (như gói 006).
- Push: 63 commit chưa push (53 tới gói 011 + 10 của việc A 19/12/2026), Khang quyết lúc nào push (`git push origin main`).
- Việc A còn lại, chờ Khang quyết (`build-log.md` dòng "Dọn code đợt 2 (việc A)", đoạn "Không làm trong việc A"): bảng chọn ngày chép giữa `feature:today` và `feature:prayer`, đọc `CompositionLocal` trong item lazy, nợ chuyển động theo motion-spec (code UI, nên gộp vào revamp); tên Effect `ShareImage` / `SaveImage`; ảnh xem trước widget làm ở đợt rà phát hành. Chưa kiểm trên máy: mở nguội iOS bằng chạm thông báo chỉ gửi một `app_open`, onboarding Back trong 600 ms chờ.
- Theo build-plan, M-iOS là mốc cuối. Phần còn lại:
  - ~~lượt kiểm Android 11 (API 30, ca D11)~~: xong 18/12/2026 ở máy văn phòng (`build-log.md` dòng "M8 Android 11 (API 30)"); máy nhà muốn chạy lại thì tải image `system-images/android-30/google_apis/arm64-v8a` rồi `emu.sh up hoadang --api 30`. 3 điểm còn lại (widget góc vuông, thanh hệ thống trên màn nền tối, sheet lộ chữ) đã sửa cùng ngày (dòng "M8 Android 11: 3 điểm còn lại"); thanh trạng thái iOS trên màn nền tối chưa áp (shared-platform quyết định 21), kiểm trên iPhone;
  - iPhone thật (test-plan 4.3), còn: gạt im lặng, độ trễ âm thanh, VoiceOver, widget màn hình khoá (Dynamic Type đổi khi app đang chạy đã sửa 18/12/2026, `build-log.md` dòng "M-iOS Dynamic Type khi đang chạy"; nên kiểm lại trên máy thật). Đã làm trên simulator 18/12/2026: chuông khi khoá máy, chạm thông báo mở đúng màn và nút "Tắt hôm nay" (sửa crash), giảm chuyển động, cỡ chữ lớn nhất (`build-log.md` dòng "M-iOS phần còn lại trên simulator");
  - kiểm tay (XCUITest không tự động được): widget, thông báo;
  - món sắm lễ tự thêm ở trang ngày giỗ chưa thử trên iPhone (đã thử trên AVD).
- Việc ngoài code chặn nghiệm thu (build-plan mục 8): gói nội dung đã duyệt (đang dùng gói mẫu), quy tắc giỗ và lịch vạn sự, ~~tiếng pháp khí thật~~ (9 tiếng CC0 từ 22/12/2026, `docs/research/nguon-tieng-phap-khi-2026-12.md`), tệp Lottie, nơi đặt gói cập nhật. Trước phát hành điền `AppInfoManager.PRIVACY_POLICY_URL`, `FEEDBACK_EMAIL`, `IosAppInfoManager.APP_STORE_ID`.
- Ghi chú phiên máy văn phòng 08/12 – 17/12: `context/notes/may-van-phong-2026-12-08-17.md` (bài học, lệnh Kiro). Bản vẽ không đổi từ canvas bản 14 (09/12/2026); `context/canvas/` là bản dựng mới nhất.

Đã làm khi nhận gói 006 ở máy văn phòng (giữ để tra):

- Kiểm theo mục "Kiểm lần cuối (máy nhà, 08/12/2026, trước khi đóng gói 006)". `HEAD` = `origin/main` = `7ff6095`; mọi code đã push. Chưa commit: `plans/resume.md`, `HANDOFF.md`, `CHANGELOG.md` (ghi chuyển máy 006), commit khi Khang bảo (`docs: record handoff 006`).
- Kế tiếp M7 bước 7-10 (luồng 10, F12 bước 2–4: 10.1–10.9), rồi 7-11 (luồng 1). Hỏi Khang trước khi bắt đầu từng bước; quyền tự commit, push của M7 ghi trong memory `hoadang-m7-auto-commit` (`context/memory/`).
- Máy văn phòng 08/12/2026: 7-10a (`1084de0`), 7-10b (`1dd3242`, sửa đọc cài đặt cũ `5e27850`), 7-10c (`cf66c34`) đã commit; 7-11 (luồng 1) xong (`build-log.md` dòng "M7-11"); chưa push. Hết M7. Khang chốt 08/12/2026: làm liên tục 7-10c → 7-11 → M8 → M-iOS, commit mỗi bước, không push; Kiro phần nền, Claude làm màn; đường dẫn chính sách, email góp ý, mã App Store để trống (`AppInfoManager.PRIVACY_POLICY_URL`, `FEEDBACK_EMAIL`, `IosAppInfoManager.APP_STORE_ID`), điền trước bản phát hành. Trên iOS tới M-iOS: 10.3, 10.4, 10.6, 10.8 chưa dựng được (thiếu `ReminderScheduler`, `BellScheduler`, `FileTransferManager` bản iOS); onboarding chạy được nhưng chưa đặt lại nhắc; chữ bước thêm widget trên iPhone (1.6) là tạm, kiểm trên simulator. M8-1 (4 widget Glance, cập nhật 0:00, 11.1, event mở app) xong (`build-log.md` dòng "M8-1"); 11.1 chưa dựng được trên iOS tới M-iOS. M8-2 (rà toàn app Android) xong (`build-log.md` dòng "M8-2": danh sách chỗ còn giữ chỗ, việc để tới lúc phát hành); chưa chạy được AVD API 30. M-iOS, chia bước (iOS-1, iOS-2, iOS-3 xong, `build-log.md` dòng "M-iOS-1" … "M-iOS-3"; chưa chạy trên simulator vì simulator chưa được cấp quyền lúc làm): iOS-1 `IosScreenAwakeManager`, `IosSoundManager` (9 tiếng chép sang `iosMain/composeResources`), `IosFileTransferManager`; iOS-2 `IosReminderManager`, `IosBellManager`, chạm thông báo mở đúng màn (delegate `UNUserNotificationCenter` viết bằng Kotlin); iOS-3 `IosPortraitManager`; iOS-4 widget WidgetKit (cần App Group và target Widget Extension: thêm entitlement, hỏi Khang trước); lưu ảnh vào Ảnh cần `NSPhotoLibraryAddUsageDescription` (hỏi Khang).
- 7-9 còn chưa kiểm trên máy (`build-log.md` dòng "M7-9"): lúc than tắt khi hết giờ, bật chuông 9.9 khi đã có quyền thông báo, thẻ cảnh báo báo thức chính xác, 9.10, tiếng chuông, TalkBack, iOS.
- Từ gói 004 tới nay máy nhà đã làm (đã commit, push): M4 nhóm 2 (Android), M7 bước 7-1 … 7-9 trừ 7-10, 7-11. Tóm tắt: `context/notes/may-nha-2026-12-01-12-08.md`. Bản vẽ không đổi từ gói 004 (canvas bản 13 vẫn ở tài khoản nhà).
- Kiro ở máy nhà mất CLI từ 02/12/2026; máy văn phòng chạy Kiro được thì giao lại theo `kiro-hands`.

Đã làm khi nhận gói 005 ở máy nhà (giữ để tra):

- Kiểm theo mục "Kiểm lần cuối (máy văn phòng, 01/12/2026, trước khi đóng gói 005)". Module `core:calendar` đã gỡ khỏi `settings.gradle.kts`: Android Studio cần sync lại.
- ~~Commit~~: xong ở máy nhà 01/12/2026 (Khang bảo), 3 commit: đổi kiến trúc theo review; effect qua Channel (chạy `/simplify` trước, `build-log.md` dòng "Effect qua Channel"; hunk lẫn của `TodayViewModel.kt`, `DayDetailViewModel.kt`, `docs/tech-design.md` tách theo việc); tệp chuyển máy 004, 005; đã push. Commit đổi kiến trúc build riêng trong worktree tạm đạt (`assembleDebug`, compile iOS, test host 13 module 469 test); cây sau commit effect đạt `assembleDebug`, compile iOS, test `core:ui`, `feature:today`, `feature:onboarding`, `shared`.
- Chạy app thật cho hai việc trên chưa làm: Khang bảo chưa cần test trên máy ảo (01/12/2026). Gom vào lượt chạy máy chung trên AVD `hoadang`: Splash vào đúng màn, Hôm nay (chia sẻ, lưu ảnh, toast, thẻ nhắc xin quyền và mở cài đặt), bộ chọn ngày âm lịch, Chi tiết ngày, mở màn khác từ Hôm nay.
- Phần xem trên iPhone khi nhận gói 004 (bộ hoa sen, chuyển màn và shared element, sheet làm mờ, vuốt lưới tháng) chưa làm: để lần lên máy văn phòng sau hoặc M-iOS. Test iOS trên simulator đã chạy (mục "Kiểm lần cuối" dưới).
- Canvas ở tài khoản văn phòng còn bản 12; bản 13 ở tài khoản nhà. Bản vẽ không đổi từ gói 004.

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
14. Đang làm M6 (luồng 2 Hôm nay, F01), chia 5 bước (Khang chốt 30/11/2026): ~~M6-1~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-1"); ~~M6-2~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-2"); ~~M6-3~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-3"); ~~M6-4~~ xong 30/11/2026 (đã commit, push, `build-log.md` dòng "M6-4"); ~~M6-5~~ xong 30/11/2026 (`build-log.md` dòng "M6-5"), M6 xong; sau M6 là bước shared element + hoa sen trôi, trước M7: ~~SE-1…SE-4~~ xong 01/12/2026 (`build-log.md` dòng "SE-1" … "SE-4"; nền `AppSheet` đã làm mờ, lưới 2.4 đã vuốt ngang); kế tiếp M4 nhóm 2 + spike. M4 nhóm 2 (`SoundManager`, `BellManager`, `ScreenAwakeManager`, `PortraitManager`, `FileTransferManager`, `WidgetManager`) và spike Android chạy song song với M6, phải xong trước M7. Ghi nhớ:
    - `BellScheduler`, `WidgetUpdater`, `PortraitStorage` chưa có bản cài (nhóm 2): UseCase dùng chúng chưa lấy được từ Koin;
    - iOS: `iosPlatformModule` có 5 Manager (rung, mức chuyển động, quyền thông báo, chia sẻ; `build-log.md` dòng "iOS sớm"; mở cài đặt thêm 01/12/2026). Nợ iOS, Khang bảo lùi sang M-iOS, không bỏ (02/12/2026): `IosReminderManager` (cài `ReminderScheduler`), `IosScreenAwakeManager` (`isIdleTimerDisabled`), `IosFileTransferManager` (`UIDocumentPickerViewController`), `IosSoundManager` (`AVAudioPlayer` + phiên `mixWithOthers` / `playback`, P8), `IosBellManager` (cài `BellScheduler`; thông báo lặp ≤ 32 mốc, tiếng < 30 giây, "Tắt hôm nay" qua action của thông báo, F11-13), `IosPortraitManager` (cài `PortraitStorage`; `PHPickerViewController`), `IosWidgetManager` (cài `WidgetUpdater`; JSON trong App Group, `WidgetCenter`); tệp âm thanh cho iOS (định dạng thông báo, bundle); test iOS của mọi phần trên. `KoinGraphIosTest` (`UNBUILT_ON_IOS`) liệt kê đúng các Manager, UseCase còn thiếu này;
    - `KoinGraphHostTest`, `KoinGraphIosTest` ghi danh sách UseCase "chưa cài": làm nhóm 2, M-iOS thì xoá khỏi danh sách đó;
    - màn Onboarding tạm gọi UseCase từ Screen: thay bằng `OnboardingViewModel` khi làm onboarding thật;
    - `LogAnalytics` đã nối Koin (`commonModule`), `day_view` đã gửi; `notification_open`, `app_open` làm ở M8;
    - hộp xin quyền thật (P6), chia sẻ / lưu ảnh (P11) kiểm khi có màn 1.5, 2.8, 2.6;
    - ~~xoá dòng `offering_check` cũ hơn 1 năm khi mở app chưa có nơi gọi~~ (`PurgeOldOfferingChecksUseCase` gọi lúc mở app, 17/12/2026);
    - dựng sẵn chỉ mục FTS lúc mở app thì gọi trong `Dispatchers.Default`;
    - `ContentPackLoader` chưa có bản tải về (`checkForUpdate` trả `false` tới khi chốt nơi host).

15. Đang làm M7 (luồng 3–10 và luồng 1). Khang duyệt kế hoạch 02/12/2026 ở máy nhà: 11 bước, hai làn song song, Kiro S2 `glm-5`; mỗi luồng đạt review (`/code-review` medium, `/simplify`, skill perf, ANR khi áp) và lượt máy ảo `hoadang` thì Claude tự commit, push rồi làm luồng sau (Khang chọn "tự commit", chỉ cho M7).
    - Làn 1: 7-1 luồng 3 phần 1 (F02 bước 2–4: 3.1, 3.2); 7-2 luồng 3 phần 2 (F02 bước 5–7: 3.3–3.7); 7-3 luồng 4 phần 1 (F04 bước 5, 8: 4.1–4.3, 4.7, 4.9); 7-4 luồng 4 phần 2 (F04 bước 6, 7, 9: 4.4–4.6, 4.8, 4.10–4.12); 7-5 luồng 6 rồi luồng 5 phần văn khấn (F08 bước 3, F07 bước 3–5: 6.1–6.7, 5.4–5.9); 7-6 luồng 8 (F10 bước 2–3: 8.1–8.4).
    - Làn 2: 7-7 luồng 5 phần dịp lễ (F06 bước 2–3: 5.1–5.3); 7-8 luồng 7 (F09 bước 3–5: 7.1–7.11); 7-9 luồng 9 (F11 bước 3–5: 9.1–9.10); 7-10 luồng 10 (F12 bước 2–4: 10.1–10.9); 7-11 luồng 1 (P6-3 bước 2: 1.1–1.6).
    - Tệp dùng chung (UseCase mới, Koin của `shared`, điều hướng, design system) chỉ Claude sửa, làm trước khi giao làn cần. Đã thêm cho 7-7: `ToggleOccasionReminderUseCase` (ghi `occasionEnabled` qua `ReminderSettingsRepository` rồi đặt lại nhắc, thay việc feature ghi `NotificationPrefs` mà F06 ghi, theo ADR-002), `GetPrayersByIdsUseCase`.
    - Kiro ở máy nhà: 02/12/2026 15:34 `kiro-cli.exe` biến mất khỏi `AppData\Local\Kiro-Cli` (hai phiên M7 dừng vì mất mạng); Khang cần cài lại. Tới khi có lại, Claude tự viết (build-plan mục 7 bước 5).
    - Làn 2 trước 7-8, 7-9, 7-10, 7-11: domain mới có hàm đọc cài đặt tu tập, thiền, hiển thị, tín chủ; Claude thêm hàm ghi qua domain (ADR-002) trước khi làm màn.
    - Nợ nhỏ: ~~hàm tính nửa đêm lặp ở ViewModel~~ (gom về `core:common` ở 7-3); ảnh thẻ giỗ nạp lại mỗi lần danh sách đổi; bản sao ảnh gốc ở `portraits/tmp` chờ `cleanTemp`; sự kiện lặp ngày 30 âm khi tháng năm nay thiếu; email, biểu mẫu báo sai chữ chờ Khang; icon thanh trạng thái trên nền đọc Tối; gói nội dung mẫu ghi `category` của dịp là mã (`yearly`) thay vì chữ ("Tết"); bảng chọn ngày chép từ `feature:today` sang `feature:prayer` (7-5c); ~~`launch(NonCancellable)` deprecated ở 8 ViewModel~~ (đổi sang `launchNonCancellable`, 17/12/2026).
    - Không nằm trong M7: widget Glance, giao diện thông báo (M8); iOS (M-iOS); máy thật; nội dung thật (gói mẫu, tiếng tạm).

## Quyết định chờ áp

| Quyết định | Áp ở đâu |
|---|---|
| ~~Âm lịch: thuật toán UTC+7 + ngoại lệ~~ | Đã áp ở M2b (28/11/2026): `core:calendar`, `.claude/rules/calendar.md`, `shared-calendar.md` mục 7, 8, tech-design mục 9, `shared-architecture.md`, `build-plan.md` |

## Câu hỏi đang chờ Khang

- Ai review phần Swift (build-plan mục 10 câu 9). Máy văn phòng đã có Xcode 27.2 (30/11/2026); Khang chưa muốn làm M-iOS sớm.
- ~~Tải system image Android 11 (API 30) cho ca D11~~: Khang cho tải 17/12/2026, đã chạy 18/12/2026.
- ~~M-iOS chờ Khang: cho thêm `NSPhotoLibraryAddUsageDescription`~~: Khang duyệt, đã làm 18/12/2026 (lưu ảnh 2.6, 2.7 chạy trên simulator). Widget iOS: bản đầu và lượt theo bản vẽ 11.3 + 2 widget màn hình khoá xong 09/12/2026 (`build-log.md` dòng "M-iOS widget", "M-iOS widget 11.3"); khung xem trước 11.1 vẽ theo 11.2 / 11.3 xong 09/12/2026 (`build-log.md` dòng "Xem trước widget 11.1 theo bản vẽ"); còn kiểm widget màn hình khoá trên máy thật. ~~Chờ Khang cho publish lại canvas~~: bản 14 đã publish 09/12/2026 sau lần đổi bản vẽ cuối, từ đó bản vẽ không đổi.
- ~~Tiếng pháp khí thật thay 9 tiếng tạm~~: xong 22/12/2026, tiếng CC0 từ Freesound (`docs/research/nguon-tieng-phap-khi-2026-12.md`); Khang nghe thử để chốt. Đo độ trễ gõ mõ (P7, F09-15) cần máy Android thật tầm trung: ở nhà có máy không.
- Cập nhật bảng model trong skill `kiro-hands`: model `gpt-5.6-*` không còn; máy văn phòng chạy Kiro bằng `grok-4.7` (01/12/2026).
- Lưu ảnh trên iOS (2.6, 2.7) cần quyền thêm ảnh trong `Info.plist`: hỏi Khang ở M-iOS.
- ~~Kiro ở máy nhà hết hạn mức tháng~~: 02/12/2026 gọi lại được (tháng mới); M7 giao Kiro `glm-5` theo build-plan mục 7.
- ~~Commit hai việc 01/12/2026~~: đã commit ở máy nhà 01/12/2026.
- Cài bản lọc trong `context/` (HANDOFF mục 5; Khang dặn hỏi trước): `user-global-CLAUDE.md` (máy nhà chỉ có phần "Tra cứu Internet"), 10 memory, skill `android-emulator`, `just-test` (chưa có), `kiro-hands` và agent Kiro `hands` (đã có, khác bản gói).

## Kiểm lần cuối (máy nhà, 20/12/2026, trước khi đóng gói 014)

Chạy trên `382bbf5` cộng phần sửa build release, Windows, không có Xcode.

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :androidApp:assembleRelease :shared:compileKotlinIosSimulatorArm64 testAndroidHostTest --continue` | Đạt. 20 module có test: test host 1003, 0 fail |
| `bash tools/check-rules.sh` | 0 vi phạm (56 rule) |
| AVD `hoadang` (Android 37.0) | Các màn của luồng 1–11 ở 100% và 200%, chạm đúp mở màn, Back nhiều màn: đạt, không crash |
| Review | `/code-review` medium, `/simplify`, skill perf, ANR theo từng mốc: `build-log.md` các dòng "Revamp v2 …", "Mở màn bằng `navigateTo`" |
| Test iOS, XCUITest, widget Swift, app trên iPhone | Chưa chạy từ khi revamp v2: cần máy Mac |

Khi nhận ở máy văn phòng: `git status` chỉ có 9 tệp của phần sửa build release và ghi chuyển máy 014. Chạy `./gradlew :androidApp:assembleDebug :androidApp:compileReleaseKotlin :shared:compileKotlinIosSimulatorArm64 allTests --continue`, rồi build app iOS bằng `xcodebuild` (kèm widget).

## Kiểm lần cuối (máy văn phòng, 18/12/2026, trước khi đóng gói 011)

Cây đã commit hết (trừ hai tệp riêng máy văn phòng).

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64 allTests --continue` (Xcode 27.2) | Đạt, 94 giây. 20 module có test: test host 958, test iOS 898, 0 fail |
| `ANDROID_SERIAL=<api30> ./gradlew :core:database:connectedAndroidDeviceTest :core:data:connectedAndroidDeviceTest :shared:connectedAndroidDeviceTest` (AVD `hoadang-api30`, Android 11) | `core:database` 8, `core:data` 21, `shared` 9 đạt (sau khi sửa 2 test chỉ đúng từ Android 13) |
| Đi 11 luồng + D11 trên AVD `hoadang-api30` | Đạt sau khi sửa 5 lỗi (`build-log.md` dòng "M8 Android 11 (API 30)"); không crash |
| `bash tools/check-rules.sh` | 0 vi phạm (56 rule) |
| Review đợt sửa | `/code-review` medium không có phát hiện quan trọng; perf: Kiro READ-ONLY, đã sửa đọc inset trong composition; ANR không áp |
| Sửa 3 điểm còn lại (widget bo góc, thanh hệ thống, sheet đặc) | Kiểm trên AVD `hoadang-api30` đạt; `/code-review` medium không có phát hiện quan trọng; perf và ANR: Kiro READ-ONLY, không có việc cần sửa (`build-log.md` dòng "M8 Android 11: 3 điểm còn lại") |
| iOS trên simulator iPhone 18 Pro Max (iOS 27.2, build bằng `xcodebuild`) | Thanh trạng thái, lưu ảnh, chuông khi khoá máy, chạm thông báo, "Tắt hôm nay" (sau khi sửa crash), giảm chuyển động, cỡ chữ lớn nhất, giao diện tối: đạt; Dynamic Type đổi khi đang chạy: chưa nhận (`build-log.md` dòng "M-iOS phần còn lại trên simulator") |
| Dynamic Type khi đang chạy (iOS, simulator) | Đổi lớn nhất / mặc định khi app đang chạy và khi ở nền: áp ngay; `SystemFontScaleTest` 3/3 |

Khi nhận ở máy nhà: `git status` như ghi ở mục "Việc kế tiếp" (không có `gradle.properties`, `gradle/gradle-daemon-jvm.properties`). Chạy lại dòng đầu bảng; máy Windows không chạy được test iOS và XCUITest.

## Kiểm lần cuối (máy văn phòng, 17/12/2026, trước khi đóng gói 007)

Chạy trên cây có cả thay đổi chưa commit từ 09/12/2026 (mục "Việc kế tiếp").

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64 allTests --continue` (Xcode 27.2) | Đạt, 112 giây (nhiều task test dùng kết quả đã có cùng ngày, đầu vào không đổi). 20 module có test: test host 953, test iOS 890, 0 fail |
| `./gradlew :core:data:connectedAndroidDeviceTest`, `:core:database` (AVD `hoadang`, 17/12 và 09/12/2026) | `core:data` 21/21 (thêm ca xoá dấu sắm lễ theo ngày); `core:database` migration 1→2 đạt |
| `xcodebuild test … -only-testing:iosAppUITests` (simulator iPhone 17, 15/12/2026) | 5/5 đạt |
| `bash tools/check-rules.sh` | 0 vi phạm (56 rule) |
| Kiro review ANR (READ-ONLY) cho bước dọn nợ 17/12 | FINDINGS none |

Khi nhận ở máy nhà: `git status` như ghi ở mục "Việc kế tiếp" (không có `gradle.properties`, `gradle/gradle-daemon-jvm.properties`). Chạy lại dòng đầu bảng; máy Windows không chạy được test iOS và XCUITest.

## Kiểm lần cuối (máy nhà, 08/12/2026, trước khi đóng gói 006)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64 :feature:meditation:allTests :core:designsystem:allTests :core:ui:allTests :shared:allTests` (Windows, không chạy được test iOS) | Đạt, 49 giây |
| Test host 4 module đã đụng ở 7-9 | Đạt: 181 test, 0 fail (`feature:meditation` 40, `core:designsystem` 80, `core:ui` 20, `shared` 41) |
| Test host các module còn lại (`core:common`, `core:domain`, `core:data`, `feature:onboarding`, `feature:practice`, `feature:calendar`, `feature:today`), 07/12/2026 trong lúc làm 7-9 | Đạt |
| `bash tools/check-rules.sh` | 0 vi phạm (50 rule) |
| AVD `hoadang` | Luồng 9 chạy thử 07–08/12/2026 (`build-log.md` dòng "M7-9"); máy ảo đã tắt trước khi đóng gói |

Khi nhận ở máy văn phòng: `HEAD` = `origin/main` = `7ff6095`; `git status` chỉ có `CHANGELOG.md`, `HANDOFF.md`, `plans/resume.md` (ghi chuyển máy 006). Chạy lại bảng trên kèm test iOS (`iosSimulatorArm64Test`) của các module đã đụng từ gói 005.

## Kiểm khi nhận gói 006 (máy văn phòng, 08/12/2026)

Gói đến dạng 6 phần cắt theo byte (`.zip.001` … `.006`), ghép bằng `cat` thành một zip, `unzip -t` không lỗi; `unpack.sh` báo `MANIFEST` khớp. `HEAD` = `origin/main` = `7ff6095`; `git status` như ghi ở trên (thêm `tools/handoff/*.sh` đổi quyền 644 → 755 do `unpack.sh` chạy `chmod +x`). Ghi chú `context/notes/ios-dispatcher-2026-12-02.md` (máy văn phòng, sau gói 005) chép lại vào `context/` mới.

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64 allTests --continue` (Xcode 27.2) | `assembleDebug`, compile iOS đạt; test host 19 module đạt: 762 test, 0 fail. Test iOS lỗi hai chỗ, máy nhà không chạy được nên chưa thấy |
| Lỗi 1: 7 tên test ở `commonTest` có dấu phẩy, Kotlin/Native không compile được (`SettingsRepositoriesTest`, `CoverCropTest`, `PrayerSearchViewModelTest`, `PrayersViewModelTest`, `ReaderViewModelTest` ×3) | Sửa: đổi dấu phẩy thành "and" / "then". Thêm rule `testing.md` + một check trong `tools/check-rules.sh` (51 rule) để máy nhà bắt được |
| Lỗi 2: `KoinGraphIosTest` thiếu `ToggleOccasionReminderUseCase` (thêm ở 7-7, cần `ReminderScheduler` mà iOS chưa có) trong `UNBUILT_ON_IOS` | Sửa: thêm vào danh sách |
| Sau khi sửa: `iosSimulatorArm64Test` của `core:data`, `feature:calendar`, `feature:prayer`, `shared` + test host của 3 module có test đổi tên | Đạt. Test iOS 19 module: 682 test, 0 fail |
| `bash tools/check-rules.sh` | 0 vi phạm (51 rule) |

## Kiểm lần cuối (máy văn phòng, 01/12/2026, trước khi đóng gói 005)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosSimulatorArm64 allTests --continue` (Xcode 27.2) | Đạt, 5 phút 23 giây |
| Test host 13 module | Đạt: 469 test, 0 fail (`core:common` 38, `core:domain` 168, `core:database` 7, `core:datastore` 7, `core:content` 21, `core:data` 37, `core:platform` 10, `core:designsystem` 74, `core:ui` 18, `core:navigation` 4, `feature:onboarding` 8, `feature:today` 57, `shared` 20) |
| Test iOS `iosSimulatorArm64Test` 13 module | Đạt: 410 test, 0 fail (`core:common` 38, `core:domain` 168, `core:database` 7, `core:datastore` 7, `core:content` 17, `core:data` 37, `core:platform` 10, `core:designsystem` 25, `core:ui` 18, `core:navigation` 4, `feature:onboarding` 8, `feature:today` 52, `shared` 19) |
| `bash tools/check-rules.sh` | 0 vi phạm (49 rule) |
| Chạy app trên AVD `hoadang`, simulator iOS | Không chạy (Khang bảo chưa cần, 01/12/2026) |

`core:ui`, `feature:today` lấy kết quả lần chạy 18:35 ngay sau lần sửa cuối (lần chạy chung báo đã cập nhật). `core:domain` 168 gồm 29 test âm lịch chuyển từ `core:calendar`.

Khi nhận ở máy nhà:

- `HEAD` = `origin/main` = `33b1459`; `git status` có khoảng 150 mục chưa commit của hai việc ở máy văn phòng cùng tệp chuyển máy 004, 005. Lệch thì `git diff` trước khi sửa.
- Máy nhà là Windows: chạy lại bảng trên trừ test iOS; sync Gradle trong Android Studio vì đã gỡ `core:calendar`.
- Đã nhận ở máy nhà 01/12/2026: `MANIFEST.sha256` khớp; `git status` trùng `git status` trong gói; `:androidApp:assembleDebug`, `:shared:compileKotlinIosSimulatorArm64`, test host 13 module (`--rerun-tasks`) đạt 469 test, 0 fail, cùng số với bảng trên; check-rules 0 (49 rule).

## Kiểm lần cuối (máy nhà, 01/12/2026, trước khi đóng gói 004)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug`, `:shared:compileKotlinIosSimulatorArm64` | Đạt |
| Test host 14 module (như bảng dưới, chạy `--rerun-tasks`) | Đạt: 463 test, 0 fail (`core:common` 38, `core:calendar` 29, `core:domain` 139, `core:database` 7, `core:datastore` 7, `core:content` 21, `core:data` 33, `core:platform` 10, `core:designsystem` 74, `core:ui` 18, `core:navigation` 4, `feature:onboarding` 7, `feature:today` 57, `shared` 19) |
| `bash tools/check-rules.sh` | 0 vi phạm (47 rule) |
| AVD `hoadang` (Android 37.0 x86_64) | Mỗi việc từ gói 003 đều chạy và xem trên máy ảo (từng dòng `build-log.md`); `:shared:connectedAndroidDeviceTest` không chạy lại lần này |
| iOS: `iosSimulatorArm64Test`, `xcodebuild` `iosApp` | Không chạy được ở máy nhà (Windows); chỉ compile Kotlin cho iOS |

Khi nhận ở máy văn phòng:

- `git status` phải sạch trừ 4 tệp chuyển máy chưa commit (`HANDOFF.md`, `CHANGELOG.md`, `plans/resume.md`, `plans/build-log.md`). Gói giữ đuôi dòng LF, `gradle.properties` bản đã commit và quyền 755 như trong index; còn lệch thì `git diff` trước khi sửa.
- `git fetch` rồi so `origin/main` với `33b1459`: khớp thì repo trong gói đủ code.
- Chạy lại bảng trên, thêm `iosSimulatorArm64Test` và `xcodebuild` `iosApp`, rồi xem trên iPhone những phần mới chỉ xem trên Android: bộ hoa sen và vòng giờ, màn chờ, thẻ nhắc 2.8, chuyển màn (tờ lịch bay sang Chi tiết ngày, hai hoa sen trôi, màn dưới tối nhẹ), sheet làm mờ nền (kéo xuống, chạm lớp tối, Back đều đóng), vuốt ngang lưới tháng 2.4.
- Build có cảnh báo cần opt-in `ExperimentalSerializationApi` ở `core/navigation/.../AppSavedStateConfiguration.kt:11` (có từ M2a, chưa sửa).

## Kiểm lần cuối (máy văn phòng, 30/11/2026, trước khi đóng gói 003)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug`, `:shared:compileKotlinIosSimulatorArm64` | Đạt |
| Test host 14 module (lệnh như bảng dưới, thêm `core:calendar`, `core:content`, `core:database`, `core:datastore`, `core:navigation`) | Đạt: 431 test, 0 fail (`core:common` 38, `core:calendar` 29, `core:domain` 139, `core:database` 7, `core:datastore` 7, `core:content` 21, `core:data` 33, `core:platform` 10, `core:designsystem` 71, `core:ui` 13, `core:navigation` 4, `feature:onboarding` 6, `feature:today` 45, `shared` 8) |
| `iosSimulatorArm64Test` (Xcode 27.2) | Đạt 376 test lúc nhận gói 002; sau đó chỉ đổi giao diện và `iosMain`, chưa chạy lại |
| `xcodebuild` `iosApp` + chạy trên iPhone 18 Pro (iOS 27.2) | Đạt, lần cuối sau "Mọi kính 0,4 có làm mờ" |
| `bash tools/check-rules.sh` | 0 vi phạm (47 rule) |
| Android trên máy ảo | Chưa xem hai thanh kính, kính 0,4 (việc C) |

Khi nhận ở máy nhà:

- `git status` có các tệp chưa commit của máy văn phòng (việc A); `HEAD` = `origin/main` = `33b40c2`.
- Máy nhà là Windows: không build được `iosApp`, không chạy được test iOS; compile Kotlin cho iOS vẫn chạy (`build-log.md` dòng "Nhận gói 001").
- Chạy lại bảng trên (trừ phần iOS), rồi làm việc B theo `plans/lotus-redesign.md`.

## Kiểm lần cuối (máy nhà, 30/11/2026, trước khi đóng gói 002)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug` | Đạt |
| `./gradlew :shared:compileKotlinIosSimulatorArm64` | Đạt (`iosSimulatorArm64Test` chỉ chạy trên macOS) |
| `./gradlew :core:common:testAndroidHostTest :core:domain:testAndroidHostTest :core:designsystem:testAndroidHostTest :core:ui:testAndroidHostTest :core:platform:testAndroidHostTest :core:data:testAndroidHostTest :feature:today:testAndroidHostTest :feature:onboarding:testAndroidHostTest :shared:testAndroidHostTest` | Đạt: `core:common` 38, `core:domain` 139, `core:designsystem` 71, `core:ui` 13, `core:platform` 10, `core:data` 33, `feature:today` 45, `feature:onboarding` 6, `shared` 8; 0 fail |
| Module không đổi từ lần chạy trước ở máy nhà | `core:calendar` 29, `core:content` 21, `core:database` 7, `core:datastore` 7, `core:navigation` 4; 0 fail |
| `./gradlew :shared:connectedAndroidDeviceTest` (AVD `hoadang`, lần cuối ở M6-1) | Đạt 3/3 |
| `bash tools/check-rules.sh` | 0 vi phạm (47 rule) |

Khi nhận ở máy văn phòng:

- `git status` phải sạch trừ 3 tệp chuyển máy chưa commit (`HANDOFF.md`, `CHANGELOG.md`, `plans/resume.md`). Gói đã trả đuôi dòng LF cho 16 tệp Windows đổi sang CRLF, trả `gradle.properties` về bản đã commit và giữ quyền 755 cho `gradlew`, `tools/check-rules.sh` như trong index; còn lệch thì `git diff` trước khi sửa.
- `git fetch` rồi so `origin/main` với `33b40c2`: khớp thì repo trong gói đủ code.
- Chạy lại bảng trên; trên Mac thêm `./gradlew :feature:today:iosSimulatorArm64Test` (chưa chạy được ở máy nhà).
- AVD `hoadang` ở máy nhà là Android 37.0 x86_64 (tạo tay); máy văn phòng dùng AVD của `emu.sh`.

## Kiểm ở máy văn phòng (30/11/2026, sau khi nhận gói 002)

| Lệnh | Kết quả |
|---|---|
| `./gradlew :androidApp:assembleDebug`, `:shared:compileKotlinIosSimulatorArm64` | Đạt |
| Test host 14 module (bảng trên) | Đạt: 431 test, 0 fail, số từng module khớp máy nhà |
| `DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer ./gradlew iosSimulatorArm64Test` (Xcode 27.2, simulator iOS 27.2) | Đạt lần đầu: 376 test, 0 fail (`core:common` 38, `core:calendar` 29, `core:domain` 139, `core:database` 7, `core:datastore` 7, `core:content` 17, `core:data` 33, `core:platform` 10, `core:designsystem` 25, `core:ui` 13, `core:navigation` 4, `feature:onboarding` 6, `feature:today` 41, `shared` 7); ít hơn host vì một số test chỉ ở `androidHostTest` |
| `bash tools/check-rules.sh` | 0 vi phạm (47 rule) |
| `:shared:connectedAndroidDeviceTest` | Không chạy lần này (Khang muốn kiểm nhanh) |

- `xcode-select` của máy văn phòng vẫn trỏ Command Line Tools: lệnh cần Xcode thêm `DEVELOPER_DIR` như trên, hoặc Khang chạy `sudo xcode-select -s /Applications/Xcode.app/Contents/Developer`.
- Sau đó Khang muốn xem giao diện iOS: đã thêm `iosApp/` và bản iOS của 4 Manager (`build-log.md` dòng "iOS sớm"), app mở trên iPhone 18 Pro (iOS 27.2), xem qua DeviceHub của Xcode 27 (không còn Simulator.app). Chưa commit (Khang tự commit, push ở nhà).
- Cũng ngày 30/11/2026 ở máy văn phòng: một font Archivo cho toàn app (`build-log.md` dòng "Một font Archivo") và hai thanh (trên, tab) thành dải kính tràn viền cùng chất liệu, nội dung cuộn dưới và bị làm mờ (dòng "Thanh tab nổi, làm mờ", "Thanh trên, thanh tab cùng kính"). Bản vẽ, ảnh màn, spec, canvas bản 10 đã đồng bộ (dòng "Đồng bộ bản vẽ, canvas bản 10"). Còn: xem hai thanh trên Android (mới kiểm trên iOS).
- Android Studio lại sinh dòng `org.gradle.tooling.parallel=true` trong `gradle.properties` và `gradle/gradle-daemon-jvm.properties`: không commit.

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

- Đã review: mọi tệp đã commit (`git log`).
- Chưa review, chưa commit: thay đổi từ 09/12/2026 của một phiên khác (`navigation.md`, `check-rules.sh` phần check back đóng sheet, `AppNavDisplay.kt`, `MainNavDisplay.kt`, `AppScenario.kt`), xem mục "Việc kế tiếp".
- Việc đổi kiến trúc theo review, effect qua Channel và tệp chuyển máy 004, 005: đã commit, push ở máy nhà 01/12/2026.
- Không commit `gradle.properties` (dòng Android Studio) và `gradle/gradle-daemon-jvm.properties`. Git báo `tools/handoff/pack.sh`, `unpack.sh` đổi quyền 644 → 755: bản trong index mất bit thực thi khi commit ở máy nhà, nội dung không đổi.
