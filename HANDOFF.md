# Chuyển máy / tài khoản (handoff)

Dùng khi mang Hoa Đăng sang máy hoặc tài khoản Claude khác (vd máy ở nhà) rồi mang về. Gói zip là "gậy tiếp sức": **một lúc chỉ một bên làm**. Bên nào đang cầm gói mới được sửa repo.

Điểm dừng nằm ở [`plans/resume.md`](plans/resume.md). Đọc file đó trước mọi việc khác. Đã đổi gì qua từng đợt: [`CHANGELOG.md`](CHANGELOG.md).

## 1. Gói gồm gì

| Trong zip | Đặt ở máy nhận | Nội dung |
|---|---|---|
| `HoaDang/` | `~/Documents/HoaDang` | Repo: code, `docs/` (PRD, tech-design, spec, bản vẽ, user flow), `plans/`, `tools/`, `.claude/rules/`, `CLAUDE.md`, `CHANGELOG.md`, `.git` |
| `design-source/x-spiritual-v2/` | `~/reskin/figma-reskin/x-spiritual-v2` | Nguồn bản vẽ v2 (từ 19/12/2026; bản 14 ở `x-spiritual` không đi theo gói): sinh ảnh màn, `flow.json`, phần "(tự trích)" của spec, canvas. Có cả `_preview/` (ảnh render từng module) và `_backup/` (bản vẽ cũ) |
| `design-source/pipeline/` | `~/reskin/.claude/skills/app-reskin/scripts/` | 3 script của pipeline bản vẽ: `build_handoff.py`, `flow_map.py`, `contrast_audit.py`. Chỉ đặt khi máy nhận chưa có tệp cùng tên |
| `design-source/env.sh` | `~/reskin/env.sh` | Biến môi trường của pipeline (`CHROME`, `SSL_CERT_FILE`), đường dẫn ghi theo `$HOME`. Chỉ đặt khi máy nhận chưa có |
| `context/` | `~/Documents/hoadang-context` | Ngữ cảnh làm việc: tóm tắt quá trình, ghi chú các phiên, memory, `CLAUDE.md` chung của Khang, skill, nghiên cứu gốc, lịch sử đồng bộ rule. `canvas/` là canvas dựng sẵn từ bản vẽ mới nhất (bản ghi ở `CANVAS_LINK.txt`) để publish ở tài khoản mới (mục 6). Chi tiết: `context/README.md` |
| `MANIFEST.sha256` | (không đặt) | Mã SHA-256 của mọi tệp trong gói |

- Đặt đúng đường dẫn trên thì lệnh trong tài liệu chạy được nguyên văn. Tên người dùng máy khác nhau không sao, vì tài liệu ghi dạng `~/…`.
- Gói chỉ mang phần của Hoa Đăng. Bản chép skill, memory, `CLAUDE.md` chung trong `context/` đã bỏ phần riêng công việc ở công ty (mục 7).

## 2. Bên nhận làm gì

1. Giải nén bằng `bash tools/handoff/unpack.sh <tệp zip>`, script nằm trong gói ở `HoaDang/tools/handoff/unpack.sh`. Lần đầu thì giải nén tay rồi chạy script từ bản vừa giải. Script:
   - kiểm `MANIFEST.sha256`;
   - đặt các thư mục vào đúng chỗ, đổi tên thư mục cũ thành `*.bak-<ngày giờ>` chứ không ghi đè;
   - với 3 script pipeline và `env.sh`: giữ bản đang có trên máy, in lệnh `diff` nếu khác bản trong gói.
2. Đọc lần lượt `plans/resume.md`, `CHANGELOG.md` (mục mới nhất), `CLAUDE.md`, `plans/build-plan.md`, `plans/build-log.md`. Ngữ cảnh dài hơn ở `~/Documents/hoadang-context/session-summary.md`.
3. Kiểm môi trường (mục 4).
4. Chạy lệnh kiểm ở mục "Kiểm lần cuối" của `resume.md`, so với kết quả ghi ở đó. Lệch thì ghi vào `resume.md` trước khi làm tiếp.
5. Làm tiếp từ mục "Việc kế tiếp" của `resume.md`. Không làm lại bước đã ghi "đã review".
6. Ghi tiến độ vào `plans/build-log.md` như trước.

## 3. Bên gửi làm gì trước khi zip

1. Dừng mọi việc nền: `./gradlew --stop`, `emu.sh down`.
2. Cập nhật `plans/resume.md`:
   - mốc và bước đang làm;
   - việc đã xong và đã review;
   - việc đã làm nhưng chưa review;
   - câu hỏi đang chờ Khang;
   - quyết định mới;
   - lệnh kiểm và kết quả lần cuối, ghi thật cả chỗ lỗi.
3. Cập nhật `plans/build-log.md`: mốc, quyết định nhỏ, tệp đã tải.
4. Thêm mục vào `CHANGELOG.md`: đã đổi gì từ gói trước, xem chi tiết ở đâu.
5. Đã đổi bản vẽ thì chạy lại chuỗi pipeline và cập nhật `CANVAS_LINK.txt` (mục 6).
6. Chạy kiểm: `./gradlew :androidApp:assembleDebug`, `./gradlew :androidApp:compileReleaseKotlin`, `./gradlew :shared:compileKotlinIosSimulatorArm64`, test Android của các module đã đụng, `bash tools/check-rules.sh`. Ghi kết quả vào `resume.md`.
7. Thêm một dòng vào bảng "Lịch sử chuyển" (mục 8).
8. Đóng gói: `bash tools/handoff/pack.sh <số thứ tự 3 chữ số> <mốc>`, vd `bash tools/handoff/pack.sh 002 M3`. Gói ra ở `~/Documents/hoadang-handoff/hoadang-handoff-<số>-<yyyymmdd-hhmm>-<mốc>.zip`. Script dừng nếu thấy tệp nghi chứa khoá bí mật hoặc chữ thuộc công việc ở công ty: sửa ở nguồn rồi chạy lại.
9. Từ lúc gửi gói đi, bên gửi không sửa repo nữa cho tới khi nhận gói quay về. Lỡ sửa thì giữ thành một bản patch (`git diff > ~/Documents/hoadang-handoff/lo-sua-<ngày>.patch`) và gộp tay sau khi nhận gói về.

## 4. Môi trường cần ở máy nhận

| Thứ | Bản | Dùng cho |
|---|---|---|
| macOS Apple Silicon | | Như máy gửi; máy khác thì đường dẫn SDK, Chrome trong `env.sh` phải sửa |
| JDK 17 | | Compile (`jvmToolchain(17)`) |
| JDK 21 | | JVM chạy test Robolectric SDK 36 (`plans/spike-m1-tooling.md`); Gradle tự tìm JDK đã cài |
| Android SDK | platform `android-37.0`, build-tools 37.0.0, system image `android-37.2` `google_apis_playstore_ps16k` | Build, máy ảo |
| `android` CLI | 1.1 trở lên | Render preview (`android preview render androidApp --fqn=…`) |
| Python 3, Node | | Script trong `tools/`, pipeline bản vẽ |
| Xcode | Tuỳ chọn | Mốc M-iOS (build, test iOS). Compile Kotlin cho iOS chạy được cả khi không có Xcode |

- Lần build đầu tự tải Gradle 9.7.0 và thư viện (khoảng 2 GB cache). Compile iOS tự tải Kotlin/Native (khoảng 1,6 GB ở `~/.konan`).
- Máy ảo: tạo AVD `hoadang` bằng skill `android-emulator` (`emu.sh up hoadang`; map `HoaDang|hoadang` phải có trong `emu.sh`). Chỉ test trên máy ảo này, không dùng máy thật đang cắm (Khang dặn).
- Pipeline bản vẽ (chỉ khi sửa bản vẽ):
  - Python: `pip install pillow numpy websockets`.
  - Chrome: máy văn phòng dùng Chrome for Testing 158.0.8127.36 ở `~/reskin/.browsers/` (ghi trong `env.sh`). Máy nhận cài cùng bản vào chỗ đó, hoặc sửa `CHROME` trong `~/reskin/env.sh` trỏ tới Chrome đã có. `preview.py`, `flow_map.py` tự dùng Google Chrome khi không có `CHROME`; `spec_build.py`, `contrast_audit.py` bắt buộc có biến này.
  - Lệnh: `docs/spec/README.md` mục "Công cụ".

## 5. Thứ không đi theo gói

| Thứ | Vì sao | Bên nhận làm gì |
|---|---|---|
| Canvas bản vẽ trên claude.ai (`CANVAS_LINK.txt`) | Artifact thuộc tài khoản đã publish nó, mặc định riêng tư | Theo mục 6 |
| Memory của Claude Code, `~/.claude/CLAUDE.md`, skill ở `~/.claude/skills` | Theo máy và tài khoản | Bản chép đã lọc ở `context/` (`memory/`, `user-global-CLAUDE.md`, `skills/`); tự cài lại nếu muốn |
| Phiên Claude, transcript | Theo máy; transcript không đi theo gói (Khang chọn 28/11/2026) | Ngữ cảnh đã tóm ở `context/session-summary.md`, `context/notes/`, `CHANGELOG.md` |
| Skill `app-reskin` đầy đủ, phần công việc ở công ty trong skill, memory, `CLAUDE.md` chung | Gói chỉ mang phần của Hoa Đăng (Khang chọn 28/11/2026) | Không cần: pipeline bản vẽ chạy được với 3 script trong `design-source/pipeline/` |
| `~/reskin/.env` (khoá API của pipeline) | Khoá bí mật | Pipeline của Hoa Đăng không cần khoá này |
| Cache Gradle, Kotlin/Native, máy ảo, Chrome for Testing, `local.properties` | Theo máy | Tự tạo lại (mục 4); `local.properties` ghi `sdk.dir` của máy mình |
| Mã Aodamn, chương trình âm lịch của Hồ Ngọc Đức | Tải lại được; tệp JS của tác giả chỉ cho dùng phi thương mại nên không đưa vào gói | Aodamn: commit `1815a6c` trên GitHub. JS: `https://www.xemamlich.uhm.vn/JavaScript/amlich-hnd.js`, chỉ đọc như dữ liệu (`tools/calendar/gen_fixture.py`) |

## 6. Bản vẽ và canvas

- Code bản vẽ ở `design-source/x-spiritual-v2` (`lib.py`, `screens_*.py`, `app.json`) là nguồn duy nhất. Canvas trên claude.ai, ảnh `docs/design/screens/`, `docs/design/flow.json` và phần "(tự trích)" của spec đều sinh từ code này; canvas chỉ là bản xem.
- Link canvas ghi ở `CANVAS_LINK.txt` là canvas bản 14 (09/12/2026), trước revamp v2, không còn khớp app. Bản v2 chưa có canvas: Khang chọn xem ảnh PNG (19/12/2026); ảnh màn ở `docs/design/screens/`, ảnh so sánh ở `x-spiritual-v2/_review/`. Tài khoản khác chỉ mở được khi Khang chia sẻ link; muốn sửa thì phải được cấp quyền sửa.
- Tài khoản mới cần canvas để xem hoặc chỉnh thì dựng canvas riêng:
  1. `Artifact` quickstart `intent: "design"`, tạo từ type Design.
  2. Publish với `root` = thư mục canvas, `file_path` = `project/canvas.json`, `files` = mọi `*.dc.html`. Thư mục canvas lấy bản dựng sẵn `~/Documents/hoadang-context/canvas/`, hoặc dựng lại bằng `python3 ~/reskin/figma-reskin/x-spiritual-v2/gen.py <thư mục>`.
  3. Thêm link mới vào `CANVAS_LINK.txt` (ghi tài khoản, ngày, bản), giữ dòng link cũ.
- Sửa bản vẽ: sửa code rồi chạy lại chuỗi `preview.py` → `build_handoff.py` → chép `flow.json` và ảnh màn vào `docs/design/` → `flow_map.py` → `spec_build.py` → `gen.py` → publish lại canvas. Lệnh đủ ở `docs/spec/README.md` mục "Công cụ".
- Không sửa tay trên canvas rồi để đó: chỉnh trên canvas (tay hoặc Claude Design) không tự về code, và zip không mang artifact theo. Lỡ sửa trên canvas thì chép thay đổi vào code trước khi zip, ghi vào `build-log.md`.
- Nhận gói về mà bản vẽ đã đổi: chạy `gen.py` rồi publish lên canvas của tài khoản mình (link cũ giữ nguyên), ghi bản mới vào `CANVAS_LINK.txt`.

## 7. Quy tắc chung

- Repo là nguồn sự thật: `plans/resume.md` là điểm dừng, `plans/build-log.md` là nhật ký, `CHANGELOG.md` là lịch sử theo đợt, `plans/build-plan.md` là kế hoạch, `docs/` là đặc tả.
- Chưa commit cho tới khi Khang yêu cầu (build-plan mục 10 câu 3). Phần đã review được `git add`; `.git` đi theo gói để giữ dấu này.
- Không đưa vào gói: `local.properties`, keystore, token, khoá API, thư mục `build/`, transcript phiên Claude.
- Không mang thông tin công việc ở công ty (tên app, SDK, dashboard, tài khoản, người, quy ước nội bộ) vào gói, kể cả trong bản chép skill, memory, ghi chú. `pack.sh` chặn các chữ ghi trong `~/.config/hoadang-handoff/company-words.txt`. Tệp này chỉ có ở máy văn phòng, không đưa vào repo hay gói (chính danh sách đó là thông tin công ty); gặp chữ mới thì sửa ở nguồn và thêm vào tệp. Máy không có tệp thì `pack.sh` bỏ qua bước chặn.
- Tài liệu, ghi chú viết tiếng Việt; đường dẫn ghi dạng `~/…`.
- Mọi quy tắc khác vẫn theo `CLAUDE.md` và `.claude/rules/` như trên máy cũ.

## 8. Lịch sử chuyển

| # | Ngày giờ | Từ → đến | Mốc lúc gửi | Ghi chú |
|---|---|---|---|---|
| 001 | 28/11/2026 | Máy văn phòng → máy nhà (tài khoản Claude khác) | M2 tạm dừng | Gói đầu tiên: chỉ phần của Hoa Đăng, không transcript; kèm canvas dựng sẵn bản 9 (`context/canvas-b9/`) |
| 002 | 30/11/2026 | Máy nhà → máy văn phòng | M6 đang làm (xong M6-1 … M6-4) | Mọi code đã push lên `origin/main` (`33b40c2`). Máy nhà (Windows) thiếu `rsync`, `zip` nên đóng gói bằng script Python làm đúng các bước của `pack.sh` (loại tệp, quét khoá bí mật cả lịch sử git, `MANIFEST.sha256`); không có danh sách chữ công ty nên bỏ bước chặn đó. Trong gói: trả LF cho tệp CRLF, trả `gradle.properties` về bản đã commit, giữ quyền 755. Không transcript; bản vẽ không đổi nên không cập nhật canvas. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-11-28-30.md`; memory máy nhà: `context/memory/` |
| 003 | 30/11/2026 | Máy văn phòng → máy nhà | M6 (xong M6-1 … M6-4) | Việc làm ở máy văn phòng chưa commit (iOS sớm, font Archivo, kính, bộ hoa sen bản vẽ): Khang commit, push ở nhà. Phần app của bộ hoa sen: `plans/lotus-redesign.md`. Canvas bản 12 (tài khoản văn phòng); canvas dựng sẵn `context/canvas/`; canvas duyệt hoa sen riêng ghi trong `plans/lotus-redesign.md` |
| 004 | 01/12/2026 | Máy nhà → máy văn phòng | M6 xong, bước shared element xong (SE-1 … SE-4); kế tiếp M4 nhóm 2 + spike | Mọi code đã push lên `origin/main` (`33b1459`). Đóng gói bằng script Python như gói 002 (máy nhà thiếu `rsync`, `zip`); không có danh sách chữ công ty nên bỏ bước chặn đó. Trong gói: trả LF cho tệp CRLF, trả `gradle.properties` về bản đã commit, giữ quyền 755. Không transcript. Bản vẽ đổi ở máy nhà (chữ vòng giờ): `design-source/`, `context/canvas/` là bản mới; canvas bản 13 ở tài khoản nhà (`CANVAS_LINK.txt`). Ghi chú phiên máy nhà: `context/notes/may-nha-2026-11-30-12-01.md` |
| 005 | 01/12/2026 | Máy văn phòng → máy nhà | M6 xong, SE xong; thêm đổi kiến trúc theo review và effect qua Channel (chưa commit); kế tiếp commit rồi M4 nhóm 2 + spike | `HEAD` = `origin/main` = `33b1459`; hai việc ở máy văn phòng chưa commit, Khang commit ở nhà theo `plans/resume.md` (tách 3 commit). Đóng gói bằng `pack.sh` trên Mac. Bản vẽ, `context/` không đổi từ gói 004 (canvas bản 13 vẫn ở tài khoản nhà). Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-01.md` |
| 006 | 08/12/2026 | Máy nhà → máy văn phòng | M7 đang làm (xong 7-1 … 7-9 trừ 7-10, 7-11); kế tiếp 7-10 | Mọi code đã push lên `origin/main` (`7ff6095`); chỉ tài liệu chuyển máy 006 chưa commit. Đóng gói bằng script Python như gói 002, 004 (máy nhà thiếu `rsync`, `zip`); không có danh sách chữ công ty nên bỏ bước chặn đó. Trong gói: trả LF cho tệp CRLF, trả `gradle.properties` về bản đã commit, giữ quyền 755, bỏ `gradle/gradle-daemon-jvm.properties` (tệp riêng máy, chưa commit). Không transcript. Bản vẽ không đổi từ gói 004. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-12-01-12-08.md` |
| 007 | 17/12/2026 | Máy văn phòng → máy nhà | M7, M8 xong; M-iOS: phần làm được trên simulator xong, còn máy thật và việc chờ Khang | 41 commit sau `7ff6095` chưa push (Khang quyết). Đóng gói bằng `pack.sh` trên Mac, chạy từ một bản chép tạm của repo để trả `gradle.properties` về bản đã commit và bỏ `gradle/gradle-daemon-jvm.properties` (tệp riêng máy, như gói 006) mà không đụng repo thật. Thay đổi chưa commit từ 09/12/2026 của một phiên khác (`navigation.md`, `check-rules.sh`, `AppNavDisplay.kt`, `MainNavDisplay.kt`, `AppScenario.kt`) đi theo gói, ghi ở `plans/resume.md`. Bản vẽ không đổi từ canvas bản 14 (09/12/2026). Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md`. Commit ở máy văn phòng mang email công ty ở dòng tác giả (`user.email` của máy); Khang chọn giữ (17/12/2026), không viết lại lịch sử. `pack.sh` chặn vì dòng tác giả, nên chạy với danh sách chữ công ty bỏ mẫu khớp email đó; mẫu đó quét riêng trên cả gói (tệp, index, `git log --all -p` trừ dòng tác giả), không thấy chỗ nào khác. Không gửi: thay bằng gói 008 (18/12/2026) |
| 008 | 18/12/2026 | Máy văn phòng → máy nhà | Như gói 007, thêm lượt kiểm Android 11 (API 30, D11) và 5 lỗi giao diện tìm được trong lượt đó | 44 commit sau `7ff6095` chưa push (41 của gói 007 + 2 commit API 30 + commit ghi chuyển máy 008). Gói 007 đã đóng nhưng chưa gửi: Khang chọn làm tiếp ở máy văn phòng rồi đóng lại (18/12/2026). Đóng gói như gói 007: `pack.sh` chạy từ bản chép tạm (trả `gradle.properties`, bỏ `gradle/gradle-daemon-jvm.properties`), danh sách chữ công ty bỏ mẫu khớp email tác giả, mẫu đó quét riêng trên cả gói. Thay đổi chưa commit từ 09/12/2026 của phiên khác vẫn đi theo gói như 007. Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md` (thêm mục 18/12). Không gửi: thay bằng gói 009 (cùng ngày) |
| 009 | 18/12/2026 | Máy văn phòng → máy nhà | Như gói 008, thêm sửa 3 điểm còn lại của lượt Android 11 (widget bo góc, thanh hệ thống trên màn nền tối, sheet nền đặc) | 46 commit sau `7ff6095` chưa push (44 của gói 008 + commit sửa 3 điểm + commit ghi chuyển máy 009). Khang bảo sửa nốt rồi đóng lại (18/12/2026). Đóng gói như gói 007, 008 (bản chép tạm, danh sách chữ công ty bỏ mẫu email tác giả, mẫu đó quét riêng). Thay đổi chưa commit từ 09/12/2026 của phiên khác vẫn đi theo gói. Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md` (mục 18/12). Không gửi: thay bằng gói 010 (cùng ngày) |
| 010 | 18/12/2026 | Máy văn phòng → máy nhà | Như gói 009, thêm phần còn lại làm được ở máy văn phòng: thanh trạng thái iOS, lưu ảnh iOS (quyền mới), sửa crash "Tắt hôm nay", đi simulator các ca của máy thật; 5 file 09/12 đã commit | 51 commit sau `7ff6095` chưa push. Khang bảo làm nốt ở máy văn phòng (18/12/2026). Đóng gói như gói 007–009. Không còn thay đổi chưa commit của phiên khác. Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md` (mục 18/12). Không gửi: thay bằng gói 011 (cùng ngày) |
| 011 | 18/12/2026 | Máy văn phòng → máy nhà | Như gói 010, thêm sửa Dynamic Type đổi khi app đang chạy trên iOS | 53 commit sau `7ff6095` chưa push. Khang bảo sửa phát hiện mới (18/12/2026). Đóng gói như gói 007 – 010. Không còn thay đổi chưa commit của phiên khác. Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md` (mục 18/12) |
| 012 | 19/12/2026 | Máy văn phòng → máy nhà | Việc A (dọn code) xong trên `main` `6e2c0d5`; revamp UI v2 trên nhánh `revamp-v2` tới R2 + WIP icon launcher; mốc kế R3+ | Phiên máy văn phòng 19/12 điều phối qua bridge Lark, chế độ TỰ CHỦ (Khang tạm không duyệt). `main` = `6e2c0d5` (63 commit sau `7ff6095`, gồm 10 commit việc A dọn code), chưa push. Nhánh `revamp-v2` tách từ `6e2c0d5`, chưa push: `6fb02f9` R0 dev handoff (`docs/design/revamp-v2/`), `af99d79` R1 theme sen-giấy + Lora + chỉ sáng, `0bb71dc` R2 icon màu + huy hiệu + tab, `1922644` WIP áp icon launcher/font/app-res/design-assets (CHƯA build/test). Dừng sau R2 theo lệnh Khang. Đóng gói bằng `pack.sh` trên Mac (nếu chặn vì email tác giả thì xử như gói 007–011). Không transcript. Chi tiết: `plans/resume.md` mục gói 012, `plans/ui-revamp.md`, `~/Desktop/lark-claude-bridge/SHARED.md` |
| 013 | 20/12/2026 | Máy nhà → máy văn phòng | Revamp UI v2 xong (R0–R6), gộp vào `main`; kế tiếp phần iOS cần máy Mac | Mọi code đã push lên `origin/main` (`f76e059`, 15 commit sau `1922644`); ba tệp ghi chuyển máy 013 commit sau khi đóng gói, trong gói còn là thay đổi chưa commit. Lịch sử git đã đổi tác giả sang email cá nhân nên hash khác bản đang có ở máy văn phòng: dùng repo trong gói, không merge với bản cũ. Đóng gói bằng script Python như gói 002, 004, 006 (máy nhà thiếu `rsync`, `zip`); không có danh sách chữ công ty nên bỏ bước chặn đó. Trong gói: các tệp có sửa riêng của máy nhà trả về bản đã commit, giữ quyền 755, bỏ `gradle/gradle-daemon-jvm.properties`. Không transcript. Bản vẽ không đổi từ gói 012; nguồn bản vẽ v2 chỉ có ở máy văn phòng. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-12-19-20.md`; memory máy nhà: `context/memory/`. Thay bằng gói 014 (cùng ngày) |
| 014 | 20/12/2026 | Máy nhà → máy văn phòng | Như gói 013, thêm sửa lỗi build release | `HEAD` = `origin/main` = `382bbf5`. Chưa commit, đi theo gói: phần sửa build release (`build-log.md` dòng "Build bản release") và ghi chuyển máy 014. Các điểm khác (lịch sử git mới, cách đóng gói, ghi chú phiên, memory) như gói 013 |
| 015 | 28/12/2026 | Máy văn phòng → máy nhà | Bản 1.0.0 xong phần code; còn việc của Khang | 31 commit sau `382bbf5` đã push từ máy nhà 28/12/2026, sau khi đổi tên tác giả nên mã commit khác bản ở máy văn phòng (`plans/resume.md` mục "Điểm dừng gói 015"); tài khoản GitHub ở máy văn phòng không có quyền ghi vào repo (403). Ghi chuyển máy 015 và phần bỏ Kiro trong `CLAUDE.md`, `HANDOFF.md` đi theo gói lúc chưa commit, commit ở máy nhà cùng ngày. Lần đầu gói mang nguồn bản vẽ v2 (`design-source/x-spiritual-v2`). `context/canvas/` vẫn là bản 14, trước revamp v2. Đóng gói bằng `pack.sh` từ bản chép tạm của repo: trả `gradle.properties` về bản đã commit, bỏ `gradle/gradle-daemon-jvm.properties`, dọn reflog và object thừa trong `.git`. Quét chữ công ty đủ danh sách. Không transcript. Ghi chú phiên: `context/notes/may-van-phong-2026-12-21-28.md` |
