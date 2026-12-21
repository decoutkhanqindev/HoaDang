# CLAUDE.md

Hướng dẫn cho Claude Code (và dev) khi làm việc trong project này. Code mới phải theo đúng rule ở đây và trong
`.claude/rules/`, không trôi về pattern Android / Compose / KMP chung chung. Code hiện có mâu thuẫn với rule → theo rule và
báo lại.

## Project

- App lịch âm, Lễ Việt và tu tập (Phật pháp) cho người Việt, chạy Android và iOS. Dự án cá nhân.
- Kotlin Multiplatform + Compose Multiplatform · Clean Architecture + MVI · Navigation 3 · Koin · Coroutines / Flow ·
  Room 3 · DataStore. Pattern và quy ước lấy theo repo
  [decoutkhanqindev/Aodamn](https://github.com/decoutkhanqindev/Aodamn); chỗ khác Aodamn vì KMP / nhiều module được
  ghi rõ trong rule và trong `docs/tech-design.md`.
- Package gốc `com.decoutkhanqindev.hoadang` (tech-design mục 18 việc 9). Phiên bản thư viện: `gradle/libs.versions.toml`.
- Tài liệu:
  - `docs/prd.md`: yêu cầu sản phẩm;
  - `docs/tech-design.md`: kiến trúc, module, quyết định kỹ thuật;
  - `docs/features/<tính năng>.md`: spec từng tính năng (khung ở `docs/features/README.md`);
  - `docs/research/`: nghiên cứu thị trường làm bằng chứng cho PRD.
- Trạng thái: đang dựng theo `plans/build-plan.md`; điểm dừng và việc kế tiếp ở `plans/resume.md` (đọc trước khi làm).
- Chuyển máy / tài khoản (zip qua lại): theo `HANDOFF.md`.
- Chưa có module ads.

## Commands

- Verify nhanh Android: `./gradlew :androidApp:compileDebugKotlin :androidApp:compileReleaseKotlin` (bản release không có
  thư viện do công cụ debug kéo theo, thiếu khai dependency chỉ lộ ở đó)
- Verify nhanh iOS: `./gradlew :shared:compileKotlinIosSimulatorArm64`
- Test một module: `./gradlew :<module>:allTests`; chạy riêng một class khi đang sửa
- Kiểm rule: `bash tools/check-rules.sh` (phải ra 0 vi phạm)
- Build, cài Android: `./gradlew :androidApp:assembleDebug`; iOS: mở `iosApp/` bằng Xcode
- XCUITest iOS: `xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp -destination "platform=iOS Simulator,name=iPhone 17" -only-testing:iosAppUITests` (test-plan mục 4.3)
- Build treo → `./gradlew --stop`. Báo thiếu resource dù file còn → `./gradlew --stop` rồi
  `./gradlew clean :androidApp:assembleDebug --no-configuration-cache`

## Hard rules ⚠️

- **Git — KHÔNG tự chạy khi chưa được phép:** `git commit` · `git push` / `--force` · `git reset --hard` ·
  `git rebase` · `git merge` · `git branch -D`.
- Commit message không thêm dòng `Co-Authored-By` (hay trailer đồng tác giả nào khác).
- Commit theo Conventional Commits, viết tiếng Anh, chỉ một dòng: `type(scope): imperative summary`, mốc build-plan ở cuối
  nếu có (vd `feat(calendar): add lunar calendar and solar terms (M2b)`; Khang chốt 28/11/2026). Scope tuỳ chọn, thường
  là tên module; type là `feat`, `fix`, `perf`, `refactor`, `test`, `docs`, `build`, `chore`. Một commit một thay đổi
  hoàn chỉnh, không thêm file IDE, build, secret hay artifact tạm.
- Thêm dependency, thêm module Gradle, thêm permission (AndroidManifest, Info.plist, entitlement), hoặc xoá code /
  resource đang dùng → hỏi trước.
- Xong việc phải: hai lệnh verify ở trên pass + `bash tools/check-rules.sh` ra 0 vi phạm + test của module đã sửa pass.
- **Không viết comment** (`//`, `/* */`, KDoc) trong Kotlin / Swift / Gradle, chỉ thêm khi user yêu cầu; ngoại lệ duy
  nhất `// TODO:`. Lý do / ngữ cảnh ghi ở CHANGELOG, tài liệu.
- Nội dung thiêng (văn khấn, kinh, chú) chỉ lấy từ gói nội dung đã duyệt; không tự viết, không tự sửa chữ.

## Kiến trúc (tóm tắt)

Chi tiết và bảng phụ thuộc: `.claude/rules/architecture.md`, `docs/tech-design.md` mục 3–4.

- `androidApp` (điểm vào Android) · `iosApp` (Xcode) · `shared` (composition root: `App()`, `AppNavDisplay`,
  `initKoin()`, framework iOS) · `build-logic` (convention plugin).
- `core:common` · `core:domain` (gồm package `calendar`: âm lịch) · `core:database` · `core:datastore` · `core:content` · `core:data` ·
  `core:platform` · `core:designsystem` · `core:ui` · `core:navigation`.
- `feature:*`: mỗi module là phần presentation (MVI) của một nhóm màn; không phụ thuộc feature khác, không phụ thuộc
  `core:data` / `core:database` / `core:content`.
- Dữ liệu nghiệp vụ: ViewModel → UseCase → Repository (interface ở `core:domain`, Impl ở `core:data`). Hạ tầng (cài
  đặt, nhắc, âm thanh, widget…) đi qua `XxxManager` inject thẳng nơi dùng.
- Code chung ở `commonMain`; API của nền tảng chỉ ở `androidMain` / `iosMain` / `androidApp` / `iosApp`.

## Rule theo chủ đề (`.claude/rules/`)

| File | Nạp khi | Nội dung |
|---|---|---|
| `architecture.md` | Luôn luôn | Module, phụ thuộc, layer, Manager, map dữ liệu |
| `conventions.md` | Luôn luôn | Đặt tên, ngôn ngữ, cách viết code chung |
| `presentation-mvi.md` | Sửa `feature/`, `core/ui/`, `shared/` | MVI: Screen / Content / ViewModel / State / Intent / Effect |
| `compose-ui.md` | Sửa code Compose, `composeResources/` | Theme, component, modifier, resources, preview, trợ năng |
| `navigation.md` | Sửa `core/navigation/`, `shared/`, `*Screen.kt` | Navigation 3 trên KMP |
| `coroutines.md` | Sửa file `.kt` | Helper `-Catching`, dispatcher, Flow |
| `data.md` | Sửa `core/domain`, `core/data`, `core/database`, `core/datastore`, `core/content` | Repository, Room, DataStore, gói nội dung |
| `calendar.md` | Sửa package `calendar` của `core:domain` | Âm lịch, lịch vạn sự |
| `platform.md` | Sửa `androidMain`, `iosMain`, `androidApp`, `iosApp`, `core/platform/` | Thông báo, báo thức, widget, âm thanh |
| `testing.md` | Sửa test | Cách test |
| `dependencies.md` | Sửa Gradle, version catalog | Thư viện, plugin, convention plugin |

Khác Aodamn: Aodamn giữ mọi rule trong CLAUDE.md. Dự án này nhiều module nên tách rule theo đường dẫn, để agent chỉ
nạp phần liên quan tới file đang sửa.

## Quy trình làm tính năng

- Trước khi code một tính năng: đọc `docs/features/<tính năng>.md`. Chưa có spec thì viết spec theo khung
  `docs/features/README.md` và chốt với user trước.
- PRD là nguồn yêu cầu, tech-design là nguồn kiến trúc. Hai chỗ mâu thuẫn nhau, hoặc mâu thuẫn với rule → hỏi user.
- UI làm theo design khi đã có design; số đo lấy từ design, không tự chế state / hiệu ứng ngoài design.
- Nhận yêu cầu sửa design (màu, font, component, bố cục, hiệu ứng): sửa đồng bộ trong cùng lượt mọi nơi liên quan,
  không để lệch nhau (Khang chốt 30/11/2026): code app; nguồn bản vẽ `~/reskin/figma-reskin/x-spiritual-v2` (bản 14 ở `x-spiritual` chỉ để so); chạy lại
  pipeline để sinh ảnh màn, `flow.json`, user flow, phần "(tự trích)" của spec (`docs/spec/README.md` mục "Công cụ");
  spec / motion-spec viết tay; dựng và publish lại canvas, cập nhật `CANVAS_LINK.txt` (`HANDOFF.md` mục 6).
- Kết quả trung gian (plan, mock, danh sách màn) để trong `plans/`.

## Skills và agent

- CLAUDE.md và `.claude/rules/` là chuẩn: skill / agent trong `.claude/` khác thì theo CLAUDE.md và rule. Rule mới của
  user ghi vào CLAUDE.md hoặc đúng file rule, kèm một check trong `tools/check-rules.sh` nếu grep được; không ghi vào
  skill.
- Code do agent viết (Kiro, subagent, cả Claude tự viết): trước khi báo xong phải review theo bảng dưới. Dòng nào khớp
  diff là **bắt buộc**. Perf và ANR phải gọi đúng skill (Skill tool; hoặc Kiro READ-ONLY khi Kiro dùng được, không được
  thì Claude tự gọi): soát tay theo rule, hay tự phán "không nặng", "đã ở `Dispatchers.IO`", không thay được skill
  (Khang yêu cầu 29/11/2026, sau khi M1–M2c bỏ sót cả hai skill):

  | Thay đổi đụng | Chạy |
  |---|---|
  | Mọi thay đổi có code | `/code-review` (bug logic, mức `medium`) + `/simplify` (gọn hoá) |
  | Code Compose: `@Composable`, `Modifier`, hoạt ảnh, danh sách | skill `jetpack-compose-performance` |
  | Code chạy trên Android có I/O, coroutine / Flow (kể cả `LaunchedEffect`), tính toán nặng, khởi động app, receiver / service / WorkManager, thông báo, báo thức, âm thanh, widget | skill `anr-audit-and-fix` |
  | Chỉ tài liệu, chuỗi, asset | Không chạy |

  Sửa vi phạm rồi mới coi là xong. `plans/build-log.md` ghi perf và ANR của mỗi mốc ở một trong ba dạng: "đã chạy
  skill", "chưa chạy (nợ, lý do)", "không áp (lý do theo bảng)"; `tools/check-rules.sh` bắt câu không theo dạng này.
- **Code giao được thì giao Kiro** (skill `kiro-hands`; build-plan mục 10 câu 4, Khang nhắc lại 28/11/2026): Claude lập
  kế hoạch, viết brief, chẩn đoán, review; sửa vài dòng thì Claude tự sửa. Subagent của Claude (Agent tool) chỉ dùng khi
  user bảo (agent phải đọc lại toàn bộ ngữ cảnh, tốn token); agent đang chạy cùng việc thì SendMessage tiếp.
- Giữ CLAUDE.md dưới 200 dòng; chỉ ghi thứ code, README và tài liệu không nói.
