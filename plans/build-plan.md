# Kế hoạch thực thi giai đoạn code (bản 1)

| Mục | Nội dung |
|---|---|
| Trạng thái | **Đã duyệt 28/11/2026.** Khang uỷ quyền Claude chốt M0 theo phương án tốt nhất (mục 10); làm Android trọn trước, iOS code trước, build sau; chưa commit tới khi Khang yêu cầu. M0, M1 xong; tiến độ ở `build-log.md` |
| Ngày | 28/11/2026 |
| Phạm vi | Bản 1: luồng 1–11 (88 màn), F01–F12, P6-3. Android làm trọn; iOS gom vào mốc M-iOS khi có Mac có Xcode ([README](../docs/spec/README.md) quyết định 12). Bản 2 (luồng 12, F28) không thuộc đợt này |
| Dựa trên | [tech-design](../docs/tech-design.md) mục 3.4 (phụ thuộc module), 17 (thứ tự khởi tạo), 18 (việc chờ chốt); [shared-architecture](../docs/spec/shared-architecture.md) mục 5 (thứ tự dựng gốc); bảng "Kế hoạch dựng" của từng [`features/*.md`](../docs/features/README.md); [test-plan](../docs/spec/test-plan.md) (lớp kiểm, review cuối); skill `kiro-hands` (phân vai Claude / Kiro) |

File này chi tiết hoá shared-architecture mục 5, giữ nguyên thứ tự gốc ở đó. Tiến độ, id phiên Kiro và quyết định nhỏ trong lúc code ghi ở `plans/build-log.md` (tạo ở M1).

## Tóm tắt

1. **Thứ tự.** Khung Gradle → nền (`core:common` / `ui` / `navigation`, âm lịch, design system) → dữ liệu → Manager Android và spike → khung app chạy được với màn tạm → luồng 2 Hôm nay làm mẫu → luồng 3–10 và luồng 1 theo hai làn → luồng 11 (widget, thông báo) và rà toàn app. Đi theo chiều phụ thuộc module; thứ dùng ở ≥ 2 tính năng làm hết ở phần nền để các feature không đụng nhau (mục 1).
2. **Song song.** Tối đa 2 làn ghi code cùng lúc, chia theo module; hai làn không bao giờ sửa cùng một file; file chung chỉ Claude sửa lúc gom. Buộc tuần tự: M1 trước hết, dữ liệu sau common + âm lịch, khung app trước feature, luồng 2 trước khi mở hai làn, luồng 1 sau luồng 10, luồng 11 cuối (mục 4).
3. **Android / iOS.** Logic và toàn bộ UI Compose viết một lần ở `commonMain`, dùng cho cả hai. Viết riêng: bản iOS của 12 Manager và `iosApp` (điểm vào, WidgetKit, thông báo, `Info.plist`). Làm Android trọn trước; phần riêng iOS viết sau M8, chưa build, rồi build và test khi có Mac có Xcode (M-iOS). Hoãn iOS không chặn Android; cái giá là lỗi chỉ lộ trên iOS dồn lại, giảm bằng check rule, thử compile iOS ở M1 và build sớm khi có Mac (mục 5).
4. **Mốc và kiểm.** M0–M8 và M-iOS (mục 2). Mỗi bước: Unit → UI JVM → Preview → `check-rules` → `/code-review` + `/simplify` (perf, ANR khi diff đụng) → `git add` đánh dấu đã review (commit khi Khang yêu cầu). Mỗi luồng một lượt máy ảo; mỗi mốc build toàn app và báo Khang (mục 6).
5. **Người làm.** Kiro viết code, test, chạy build của module (S1 → S2 → S3); lỗi model thì đổi model; vướng cần suy nghĩ thì Claude chẩn đoán rồi giao lại; Kiro không làm được thì Claude làm. Claude chia bước, viết brief, review, chạy kiểm, commit khi Khang bảo. Khang chạy máy thật, lo nội dung và Mac (mục 7).

## 1. Vì sao thứ tự này

Module chỉ làm khi mọi module nó phụ thuộc đã có (bảng phụ thuộc ở tech-design mục 3.4).

| Làm | Lúc nào | Vì sao |
|---|---|---|
| Khung Gradle, `build-logic`, đủ mọi module (rỗng) | Trước hết | Không có thì không module nào compile; convention plugin quyết target, Compose, resources cho mọi module (rule `dependencies.md`). Tạo đủ module một lần để sau đó không ai phải sửa `settings.gradle.kts` |
| Spike công cụ: render preview của module KMP, test Compose trên JVM bằng Robolectric | Trong M1 | Mọi bước sau kiểm bằng hai thứ này (test-plan mục 1, 3, 6); không chạy được thì phải đổi cách kiểm ngay từ đầu |
| `core:common`, `core:ui`, `core:navigation` | Đầu tiên trong phần nền | Mọi module dùng `Tag`, `CoroutineExt`; mọi ViewModel dùng `BaseViewModel`; feature và `shared` cần `AppDestination`. Khai đủ destination của shared-architecture mục 2.1–2.2 một lần |
| `core:calendar` + test 1900–2100 | Ngay sau `core:common`, cùng lúc design system | Chỉ phụ thuộc `core:common`; `core:domain`, `core:content` dùng `LunarDate`; sai âm lịch là lỗi nặng nhất của app (PRD F01, F02; tech-design mục 9) |
| `core:designsystem` | Song song với hai việc trên | Chỉ phụ thuộc `core:common`; màn nào cũng cần; là phần nền lớn nhất. Component dùng ở ≥ 2 màn làm hết ở đây (rule `presentation-mvi.md`), nên hai làn feature không cùng viết một component |
| Dữ liệu: `core:domain` → `core:database`, `core:datastore`, `core:content` → `core:data` | Sau common + âm lịch | Model domain dùng kiểu âm lịch; Repository Impl cần DAO, Prefs, gói nội dung. Mọi UseCase ở shared-data mục 2 làm ở đây, nên feature chỉ còn phần presentation |
| Manager Android + spike nền tảng | Sau model domain | Manager nhận `PlannedNotification`, `BellPlan`, `WidgetSnapshot` của `core:domain`; tech-design mục 17 bước 4: spike trước khi làm tính năng; ở đây spike xong trước tính năng dùng tới thứ nó kiểm (M4) |
| Khung app `shared` + màn tạm cho mọi destination | Trước mọi feature | Nối Koin, điều hướng, `LaunchTarget` một lần; mỗi feature có sẵn `XxxScreen` đúng chữ ký, nên sau đó feature chỉ sửa trong module của mình |
| Luồng 2 Hôm nay | Feature đầu tiên, một làn | Tab mở app; chạm gần đủ tầng (âm lịch, sắp tới, lưới tháng, chia sẻ, quyền, nhắc). Xong thì thành màn mẫu cho brief của Kiro trước khi nhân ra hai làn |
| Luồng 3–10 | Hai làn theo module | Trong từng làn giữ thứ tự của shared-architecture mục 5 |
| Luồng 1 | Sau luồng 10 | Dùng lại cỡ chữ, nhắc, hướng dẫn widget (shared-architecture mục 5); là trải nghiệm lần đầu nên làm khi các màn đích đã có |
| Luồng 11 | Cuối | Widget, thông báo cần mọi dữ liệu (shared-architecture mục 5) |

### Màn và component là nền cho màn khác

| Làm trước | Dùng ở | Mốc |
|---|---|---|
| `Theme`, `AppGlass`, `AppTopBar`, `AppBottomBar`, nền hoa sen | Mọi màn | M2 |
| `TodayScreen` (2.1) | Mẫu chia file, preview, test cho mọi màn sau | M6 |
| `AppDayLeaf` | 2.1, 2.6, 1.x | M2 |
| `AppMonthGrid` (đề xuất, mục 9 dòng 3) | 2.4, 3.1, 3.2 | M2 |
| `AppDatePickerSheet` (2.4) | 5.8 "Đổi ngày" | M2 |
| `AppMemorialCard` | 3.2, 4.1 | M2 |
| `AppLunarDateSheet` (4.5), `AppReminderSheet` (4.6) | 4.4, 4.7, 4.8 | M2 |
| Form 4.4 | 4.8 (cùng cách kiểm hợp lệ, lưu) | M7, làm 4.4 trước 4.8 |
| `AppReaderPage` + 3 sheet đọc | 5.8, 6.1–6.7, (bản 2) 12.x | M2 |
| `ReaderScreen` (6.1) | 8.3 mở bài kinh | M7; chỉ là điều hướng, không chặn code luồng 8 |
| Tìm kiếm 5.5 | 8.4 (F10 bước 3) | M7, cùng làn |
| `SoundManager`, `HapticManager`; vật lý mõ, chuông | 7.x, 9.x | M4; M2 |
| `AppSoundPickerSheet` (9.3) | 9.1, 9.9 | M2 |
| `PlanRemindersUseCase` + `ReminderManager` | 1.5, 2.8, 4.x, 5.2, 10.3, 10.4 | M3, M4 |
| `BuildWidgetSnapshotUseCase` | 11.x | M3 |

## 2. Mốc

```
M0 → M1 ─┬─ làn 1: M2a common/ui/navigation → M2b âm lịch → M3a domain → M3b database, datastore, content → M3c data
         ├─ làn 2: M2c design system: theme → component đơn → component ghép → vật lý
         └─ M4 Manager Android + spike: sau M3a; nhóm 1 xong trước M6, nhóm 2 và spike xong trước M7
            M5 khung app: bắt đầu khi M2a + khung của M2c xong; nối Koin của dữ liệu, Manager khi M3, M4 xong
→ M6 luồng 2 Hôm nay (một làn) → M7 luồng 3–10, 1 (làn 1 ∥ làn 2) → M8 luồng 11 + rà toàn app Android
M-iOS: viết code iOS sau M8 (chưa build); build, test khi có Mac có Xcode (có Mac sớm thì build khung ngay sau M5); không chặn Android
```

| Mốc | Việc | Phụ thuộc | Song song | Xong khi | Cỡ |
|---|---|---|---|---|---|
| M0 | Chốt các câu ở mục 10 (xong 28/11/2026) | | | Quyết định ghi vào tech-design mục 18 và file này | |
| M1 | Repo, khung Gradle, `androidApp`, AVD, spike công cụ | M0 | Không: một người làm, gần như toàn file chung | `:androidApp:assembleDebug` pass; app mở màn trống trên AVD `hoadang`; render được một preview của module KMP; một test UI JVM mẫu pass; `check-rules.sh` 0 vi phạm | Nhỏ |
| M2 | Nền: M2a, M2b (làn 1), M2c (làn 2) | M1 | M2a → M2b ∥ M2c | U1–U8, U10, U12; C1–C16 (fixture, trừ 31 tháng lệch đã liệt kê); D1–D12 (D11 trên AVD `hoadang-api30`); preview mọi component so với bản vẽ | Lớn |
| M3 | Dữ liệu: M3a → M3b → M3c | M2a, M2b | Làn 1; M2c vẫn chạy ở làn 2 | T1–T18 (T3, T14 trên AVD); test dữ liệu của từng F (bảng gán, mục 3) | Lớn |
| M4 | Manager Android, spike nền tảng Android | M3a | Hai nhóm Manager, chia cho làn rảnh; nhóm 2 và spike chạy cùng M6 | P1; báo cáo spike; lượt máy ảo P3, P9 | Vừa |
| M5 | Khung app `shared`, màn tạm mọi destination, `SplashScreen`, `LaunchTarget` | M2a, khung của M2c; Koin đủ khi M3, M4 xong | Không | U9, U11; mở được mọi tab, back stack đúng shared-architecture mục 2.2; process death trên AVD | Nhỏ |
| M6 | Luồng 2 Hôm nay (F01) | M5, M3, M4 nhóm 1 | Làn 2 làm M4 nhóm 2, spike, phần nền còn dở | F01-1 … F01-19; preview 2.1–2.8 khớp bản vẽ; review | Vừa |
| M7 | Luồng 3–10 và luồng 1 | M6 | Làn 1 ∥ làn 2 (mục 3) | Tiêu chí chấp nhận + bảng test của từng F; mỗi luồng một lượt máy ảo | Rất lớn |
| M8 | Luồng 11 (widget Glance, thông báo, 11.1); rà toàn app Android | M7 | Widget ∥ rà soát | Ca F03, F05 phần Android; đi hết 11 luồng trên AVD và AVD API 30; cột Android của test-plan mục 10 | Vừa |
| M-iOS | Phần riêng iOS: viết code sau M8 (chưa build); build, test khi có Mac có Xcode (mục 3, mục 5) | M8; Mac có Xcode | Không chặn Android | Viết: đủ `iosMain` và mã Swift theo hợp đồng; build: test-plan mục 4.3 | Lớn |

"Cỡ" là ước lượng tương đối giữa các mốc, không phải số ngày.

## 3. Chi tiết từng mốc

### M1. Khung dự án (tech-design mục 17 bước 1–2; shared-architecture mục 6)

- Tạo repo `~/Documents/HoaDang` (mục 10 câu 2), `git init` (chưa commit), chép bộ khởi tạo (`CLAUDE.md`, `.claude/rules/`, `docs/`, `gradle/libs.versions.toml`, `tools/`, `.gitignore`); thêm `.claude/work/` vào `.gitignore` (test-plan mục 7).
- Version catalog: thêm thư viện test đã duyệt (test-plan mục 2); bỏ `kotlinx-collections-immutable` (README quyết định 14).
- `settings.gradle.kts`, 4 convention plugin, mọi module của shared-architecture mục 1 (rỗng), `androidApp` (`Application`, `MainActivity` gọi `App()`), `shared` có `App()` tạm.
- `iosApp` (dự án Xcode) để tới M-iOS: không dựng và kiểm được khi máy chưa có Xcode.
- Máy ảo: AVD `hoadang` qua `emu.sh` (thêm một dòng map `app_code`; mỗi AVD mới cần khoảng 7,4 GB trống, skill `android-emulator`); chép just-test vào repo, `config.json` theo test-plan mục 7.
- Spike công cụ (test-plan mục 3, 6; shared-architecture mục 7):
  - render `@Preview` của module KMP bằng `android preview render`; không được thì `android studio render-compose-preview`;
  - kịch bản UI ở `commonTest` gọi từ `androidHostTest` dưới Robolectric; không được thì bản Android viết thẳng ở `androidHostTest`;
  - mức SDK Robolectric 4.18.1 chạy được với app target 37.
- Thử một lần `./gradlew :shared:compileKotlinIosSimulatorArm64` (nếu Khang đồng ý, mục 10 câu 9): chạy được trên máy chưa có Xcode thì đưa vào vòng kiểm để bắt sớm lỗi chỉ iOS mới thấy; không chạy được thì ghi lại, phần iOS đợi M-iOS.
- Tạo `plans/build-log.md`.
- Người làm: Claude viết brief chi tiết (nội dung từng convention plugin lấy từ shared-architecture mục 6), Kiro S1 tạo file. Lỗi cấu hình Gradle là chỗ Kiro hay phải dừng: Claude chẩn đoán.

### M2. Nền chung

Làn 1:

- **M2a** ([shared-common-ui](../docs/spec/shared-common-ui.md)): `core:common` (port `CoroutineExt`, `Tag` + logger Kermit, đồng hồ, `VnFormat`, `foldVietnamese`, `Analytics` ghi log); `core:ui` (port `BaseViewModel`, `LaunchedWithLifecycleEffect`, `AppTagProvider`, `NavExt`); `core:navigation` (đủ `AppDestination`, `MainTabValue`, `LaunchTarget`, `SavedStateConfiguration`). Kiro S1, port theo bảng tech-design mục 16.
- **M2b** ([shared-calendar](../docs/spec/shared-calendar.md)): âm lịch, can chi, tiết khí, `Almanac`; fixture `lunar-months-1900-2100.csv` sinh từ chương trình gốc của tác giả (cần tải, mục 10 câu 5). Kiro S2; fixture lệch thì Claude chẩn đoán.

Làn 2:

- **M2c** ([shared-designsystem](../docs/spec/shared-designsystem.md)), theo thứ tự:
  1. Theme 4 file (`AppColors` sáng / tối nếu Khang duyệt tech-design mục 18 việc 1), 56 kiểu chữ, font, `composeResources` (`ic_hd_*`, hình minh hoạ, icon Phosphor), `AppModifiers` (`onClick`, `onLongClick`), `AppMotion`, `LocalMotionLevel`.
  2. Component đơn: port Aodamn trước rồi tới component mới; ưu tiên `AppGlass`, `AppTopBar`, `AppBottomBar`, nút, sheet, toast vì M5 cần.
  3. Component ghép dùng ở ≥ 2 màn: `AppDayLeaf`, `AppMonthGrid`, `AppMemorialCard`, `AppLunarDateSheet`, `AppReminderSheet`, `AppDatePickerSheet`, `AppReaderPage` + 3 sheet đọc, `AppWidgetHowTo`, `AppSoundPickerSheet`, `AppTieTag`.
  4. Vật lý: `DampedOscillator`, `Pendulum`, `SmokeSystem`, lò xo hạt (F09 bước 2).
- Kiro S1 cho component có đủ chữ ký và số đo trong spec; S2 cho component có cử chỉ, trạng thái (bánh xe, sheet kéo, lưới); S3 cho vật lý nếu S2 không đạt.
- Chưa có tệp Lottie: `AppLottie` vẽ hình tĩnh khi thiếu tệp (tech-design mục 13.5), không chặn.

### M3. Dữ liệu ([shared-data](../docs/spec/shared-data.md))

Làn 1, sau M2a và M2b. M3a làm trước M3b vì M4 chỉ cần M3a.

- **M3a** `core:domain`: model (mục 1), interface Repository (mục 2), hàm thuần `anniversaryDate`, `ReminderPlanner`, `BellPlanner` (mục 6), kiểm hợp lệ (mục 7), mọi UseCase của bảng mục 2; test bằng Repository giả (T4–T12, T16–T18).
- **M3b** `core:database` (bảng mục 3, FTS5, export schema, khung test migration T3), `core:datastore` (`DataStoreManager`, 7 Prefs, T1), `core:content` (DTO, đọc gói, kiểm gói tải về T13; `checkForUpdate` trả "không có bản mới" tới khi chốt nơi host).
- **M3c** `core:data`: Repository Impl, mapper (T2), bộ đệm lịch (T15), sao lưu (T14), dựng ảnh chụp dữ liệu cho widget, Koin.
- Gói nội dung mẫu cho dev / test, đúng cấu trúc shared-data mục 5. Văn khấn, kinh, chú chỉ là chữ giữ chỗ ("Đoạn mẫu 1"…), không viết lời thật (`CLAUDE.md`: nội dung thiêng chỉ lấy từ gói đã duyệt). `almanac.json`, `anniversary_rules.json` theo giá trị đề xuất ở shared-calendar mục 4, shared-data mục 1.1, chờ đội nội dung duyệt (PRD mục 9.4).
- Phần dữ liệu trong "Kế hoạch dựng" của các F gom về đây (bảng gán bên dưới), để làn feature không sửa `core:*`.
- Kiro S2 (nhiều file, có test). Planner (ngân sách 64 thông báo iOS, khung giờ qua nửa đêm) lên S3 nếu S2 không đạt.

### M4. Manager Android và spike nền tảng ([shared-platform](../docs/spec/shared-platform.md))

- Interface 12 Manager ở `commonMain` + bản `Android…` theo bảng hợp đồng shared-platform mục 2; receiver, kênh thông báo, quyền khai ở `androidApp`. Chia theo lúc cần:
  - Nhóm 1, cần cho M5–M6: `HapticManager`, `MotionManager`, `PermissionManager`, `SystemSettingsManager`, `ShareManager`, `ReminderManager`.
  - Nhóm 2, cần từ M7: `SoundManager`, `BellManager`, `ScreenAwakeManager`, `PortraitManager`, `FileTransferManager`, `WidgetManager` (ghi ảnh chụp dữ liệu, làm mới).
- Khác shared-architecture mục 5 (spike xong trước mọi feature): ở đây spike chỉ cần xong trước M7, vì luồng 2 ở M6 không dùng thứ nào spike kiểm. Cần Khang duyệt cùng kế hoạch.
- Spike Android (tech-design mục 17 bước 4), kết quả ghi `plans/spike-<tên>.md`:
  - báo thức chính xác theo quyết định tech-design mục 18 việc 6;
  - chuông bằng âm thanh của thông báo; foreground service cho chuông giữa buổi thiền;
  - widget Glance đổi ngày lúc 0:00;
  - độ trễ gõ mõ: cần máy thật tầm trung, Khang chạy, mục tiêu ≤ 50 ms (tech-design mục 12).
- Bản iOS của Manager: M-iOS.
- Kiro S2. Phần dính hệ thống (receiver, báo thức) thêm review ANR và skill `android-permissions-security`, `android-intent-security` ([skills-kmp-cmp](../docs/spec/skills-kmp-cmp.md)).

### M5. Khung app chạy được (shared-architecture mục 2–3)

- `App()`, `AppNavDisplay` (2 decorator, `SavedStateConfiguration`, một `ResultEventBus` dùng chung), `MainNavDisplay` + `AppBottomBar` + `selectTab`, `OnboardingNavDisplay`, `initKoin()` gom mọi module, `LaunchTarget` từ Intent (Android).
- Mỗi feature module có sẵn `XxxScreen` tạm với chữ ký cuối (tham số destination, callback điều hướng) và Koin module rỗng; `entry` của mọi destination khai một lần trong `AppNavDisplay`.
- `SplashScreen` + chọn đích lúc mở app (P6-3 bước 1).
- Chọn một API back (skills-kmp-cmp, dòng `navigation-event`), ghi lý do; spike iOS ở M-iOS kiểm lại cử chỉ vuốt.
- Claude chủ trì vì toàn file chung; Kiro S1 sinh màn tạm.

### M6. Lát dọc đầu tiên: luồng 2 Hôm nay (F01)

- F01 bước 1, 3–7 (bước 2 `AppDayLeaf` đã xong ở M2). Một làn; Claude soát kỹ cách chia Screen / Content / ViewModel / State, preview theo từng trạng thái, kịch bản UI JVM và mẫu brief. Chỗ cần sửa thì sửa ở mẫu trước khi nhân ra 8 module feature còn lại.
- Làn 2 trong lúc này: M4 nhóm 2 và spike, phần nền còn dở (component), gói nội dung mẫu, `first_open.steps` của `drive.py`.

### M7. Các luồng còn lại, hai làn theo module

| Làn | Thứ tự | Module | Màn |
|---|---|---|---|
| 1 | Luồng 3 → 4 | `feature:calendar` | 3.1–3.7, 4.1–4.12 |
| 1 | Luồng 5 (văn khấn) → 6 | `feature:prayer` | 5.4–5.9, 6.1–6.7 |
| 1 | Luồng 8 | `feature:sutra` | 8.1–8.4 |
| 2 | Luồng 5 (dịp lễ) | `feature:occasion` | 5.1–5.3 |
| 2 | Luồng 7 | `feature:practice` | 7.1–7.11 |
| 2 | Luồng 9 | `feature:meditation` | 9.1–9.10 |
| 2 | Luồng 10 | `feature:settings`, `feature:occasion` (10.4) | 10.1–10.9 |
| 2 | Luồng 1 | `feature:onboarding` | 1.1–1.6 |

- Làn 1 khoảng 36 màn, làn 2 khoảng 39 màn.
- Trong mỗi luồng, làm theo bảng "Kế hoạch dựng" của F tương ứng (phần dữ liệu đã xong ở M3).
- Hết một luồng: một lượt máy ảo gom các ca `Máy ảo · drive` của luồng (test-plan mục 7) và `test-report.md` (test-plan mục 8).
- Phát hiện cần thêm component dùng chung: làn cần trước báo lại, Claude thêm vào `core:designsystem` thành một bước riêng; chỉ dùng một nơi thì để `private` trong feature.

### M8. Luồng 11 và rà toàn app Android

- F03 bước 2 (4 widget Glance, lịch cập nhật 0:00; skill `glance-appwidget-updates-and-memory`, `glance-canonical-layouts`) và bước 4 (11.1 `WidgetSettingsScreen`); F05 bước 3 (chạm thông báo → `LaunchTarget`, `notification_open`); giao diện thông báo 9.11, 11.2–11.4.
- Rà toàn app: đi hết 11 luồng trên AVD bằng `drive.py`, AVD `hoadang-api30` (Android 11), process death; cột Android của test-plan mục 10; review perf các màn nặng (lưới tháng, chuỗi hạt, khói thiền, danh sách dài) và ANR ở khởi động, receiver, widget; trước bản phát hành thêm skill `r8-analyzer`, `play-policy-insights`; không còn tệp giữ chỗ (mục 8).
- Danh sách ca `Máy thật` cho Khang: P2, P5, P7, máy hãng (HyperOS, ColorOS, One UI).

### M-iOS: code trước, build sau (Khang chốt 28/11/2026)

Viết code, sau M8, không cần Mac:

1. `iosMain`: 12 `IosXxxManager` theo hợp đồng shared-platform mục 2; `actual` của hàm `expect` (vd `toPngBytes`); đường dẫn tệp database, DataStore, ảnh; `platformModule` của iOS.
2. Mã Swift để sẵn trong `iosApp/` (chưa có dự án Xcode): SwiftUI App gọi `MainViewController()`, Widget Extension (SwiftUI, đọc ảnh chụp dữ liệu từ App Group), xử lý chạm thông báo → `LaunchTarget`.
3. `build-log.md` ghi rõ phần này "chưa build". Nếu lệnh compile iOS thử ở M1 chạy được thì phần Kotlin vẫn được kiểm compile.

Build và test, khi có Mac có Xcode:

1. Tạo dự án Xcode `iosApp`, gắn mã Swift đã viết, `Info.plist` (quyền lưu ảnh phải hỏi trước), icon, LaunchScreen; chạy `:shared:compileKotlinIosSimulatorArm64` và test iOS của mọi module; sửa lỗi.
2. Spike iOS: Navigation 3 với `SavedStateConfiguration` và vuốt back; Room 3 với driver đóng gói; ngân sách 64 thông báo; widget đọc App Group; chuông thiền khi khoá máy (PRD mục 17 việc 11: thông báo cục bộ hay giữ phiên âm thanh).
3. Test chung trên simulator (`iosSimulatorArm64Test`), XCUITest, đi hết luồng trên simulator, máy thật iPhone (test-plan mục 4.3).

- Có Mac trước khi Android xong thì làm bước build 1–2 ngay trên khung của M5: lỗi Navigation 3, Room trên iOS lộ sớm, sửa rẻ nhất.
- Code Swift chạy `/code-review`, `/simplify`; perf, ANR là skill Android, không áp (F03 bước 3). PRD mục 17 việc 10: cần người có kinh nghiệm iOS review phần Swift (Khang trả lời sau).

### Bảng gán bước của từng spec vào mốc

Số là số bước trong bảng "Kế hoạch dựng" của spec đó. Spec dùng chung: shared-common-ui, shared-calendar, shared-designsystem ở M2; shared-data ở M3; shared-platform ở M4 (Android) và M-iOS; shared-architecture mục 2–3 ở M2 (`core:navigation`) và M5.

| Spec | M2 | M3 | M4 | M5 | M6–M7 | M8 | M-iOS |
|---|---|---|---|---|---|---|---|
| F01 | 2, 4 (phần component: `AppDatePickerSheet`, `AppMonthGrid`) | UseCase ở shared-data | | | M6: 1, 3, 4 (phần màn), 5–7 | | Phần iOS của 6 |
| F02 | 3 (phần component) | 1 | | | M7: 2, 3 (phần màn), 4–7 | | |
| F03 | 4 (`AppWidgetHowTo`) | 1 | Spike 0:00 | | | 2, 4 | 3 |
| F04 | 4 | 1, 2 | 3 (Android) | | M7: 5–9 | | 3 (iOS) |
| F05 | | 1 | 2 (Android) | `LaunchTarget` | | 3 | 2 (iOS) |
| F06 | | 1 | | | M7: 2, 3 | | |
| F07 | | 1, 2 | | | M7: 3–5 | | |
| F08 | 2 | 1 | | | M7: 3 | | |
| F09 | 2 | | 1 (Android) | | M7: 3–5 | | 1 (iOS) |
| F10 | | 1 | | | M7: 2, 3 | | |
| F11 | 3 (`AppSoundPickerSheet`) | 1 | 2 (Android) | | M7: 3–5 | | 2 (iOS) |
| F12 | | 1 (UseCase) | 1 (`FileTransferManager` Android) | | M7: 2–4 | | 1 (iOS) |
| P6-3 | | | | 1 | M7: 2 | | |

## 4. Song song và tuần tự

### Buộc tuần tự

- M1 trước mọi việc.
- Làn 1: M2a → M2b (âm lịch phụ thuộc `core:common`) → M3a → M3b → M3c (`core:data` cần domain, DAO, Prefs, gói nội dung).
- M4 sau M3a: nhóm 1 xong trước M6, nhóm 2 và spike xong trước M7.
- M5 sau M2a và khung của M2c, Koin đủ sau M3, M4; M6 sau M5, M3 và M4 nhóm 1; M7 sau M6.
- Trong một module: các bước theo bảng "Kế hoạch dựng" (bước sau dùng bước trước).
- Luồng 1 sau luồng 10 (cùng làn 2); luồng 11 sau M7.
- M-iOS: bước 1 trước các bước iOS khác.

### Chạy song song được

- Làn 1 (M2a → M2b → M3) ∥ làn 2 (M2c, design system) suốt M2–M3.
- Hai nhóm Manager của M4.
- M7: làn 1 ∥ làn 2 (khác module).
- Review READ-ONLY (perf, ANR) chạy song song nhau và song song với làn đang code: không ghi file, không chạy Gradle.
- Việc ngoài code (mục 8) của Khang, đội nội dung, người thiết kế: song song với mọi mốc.
- M-iOS ∥ M6–M8 khi có Mac.

### Luật để hai làn không đụng nhau (gợi ý của người viết)

- Mỗi làn sở hữu trọn module của nó trong lúc làm; brief Kiro ghi rõ thư mục được sửa (mục SCOPE của skill `kiro-hands`).
- File chung chỉ Claude sửa, lúc gom giữa hai bước: `settings.gradle.kts`, `build-logic/`, `gradle/libs.versions.toml`, `shared/`, `core/navigation/` (sau M2), Koin module của `core:*`, `androidApp/src/main/AndroidManifest.xml`, theme và `composeResources` của `core:designsystem` (sau M2), `tools/check-rules.sh`. Làn cần đổi những chỗ này thì ghi vào báo cáo, không tự sửa.
- Tối đa 2 làn ghi code cùng lúc: máy 16 GB RAM (skill `android-emulator`), mỗi lần build KMP chạy daemon Gradle và Kotlin riêng, cộng thêm máy ảo. Làn thứ ba chỉ khi là module Kotlin thuần (âm lịch, domain) và lúc đó không chạy máy ảo.
- Mỗi làn chỉ build, test module của mình. Build toàn app (`:androidApp:assembleDebug`) và lượt máy ảo do Claude chạy, từng lượt một.
- Chưa commit tới khi Khang yêu cầu (mục 10 câu 3). Mỗi bước đã review thì `git add` đúng đường dẫn của làn đó, để bước sau xem diff riêng; Khang bảo thì commit theo từng bước đã đánh dấu.
- Hai làn chung một thư mục repo, không mở nhánh theo làn: gộp nhánh cần `git merge`, mà `CLAUDE.md` bắt hỏi trước mỗi lần. Spike làm trên bản sao tạm của repo (ngoài repo), không đụng repo; kết quả ghi `plans/spike-*.md`.

### Rủi ro của kế hoạch

| Rủi ro | Giảm bằng |
|---|---|
| Spike công cụ M1 không đạt (preview của module KMP, Robolectric) | Cách thay đã ghi ở M1; chốt cách kiểm trước khi qua M2 |
| Design system là phần nền dài nhất, chặn M5, M6 | Làn 2 ưu tiên component của khung app và của luồng 2; component của luồng sau làm tiếp trong M6 |
| UseCase làm ở M3 chưa khớp lúc làm màn | Claude sửa chữ ký ở một bước riêng, chạy lại test dữ liệu |
| Hai làn cùng cần sửa một file chung | Ghi vào báo cáo, Claude gom ở bước riêng |
| Tốn credit Kiro | Mặc định S1 với brief khoanh vùng đọc; dùng lại phiên cùng module; review perf, ANR chỉ khi diff đụng |

## 5. Android và iOS

| Phần | Viết | Ở đâu | Khi nào |
|---|---|---|---|
| Âm lịch, domain, bộ tính lịch nhắc (gồm ngân sách 64 thông báo iOS), dữ liệu (Room 3, DataStore, gói nội dung), ViewModel | Một lần cho hai nền tảng | `commonMain` | M2–M7; test chạy JVM ngay, chạy lại trên iOS ở M-iOS |
| Mọi màn Compose: theme, component, điều hướng, chuyển động, Lottie (Compottie), kính mờ (Haze) | Một lần | `commonMain` | M2–M8; preview render qua target Android (tech-design mục 13) |
| Interface Manager và cột "Thiếu thì" của hợp đồng | Một lần | `core:platform` `commonMain` | M4 |
| Unit test, kịch bản UI | Một lần | `commonTest`, bọc mỏng ở `androidHostTest` / `iosTest` | Android ngay, iOS ở M-iOS |
| 12 Manager | Hai bản | `androidMain` / `iosMain` | Android M4, iOS M-iOS |
| Đường dẫn tệp database, DataStore, ảnh; hàm `expect` (vd `toPngBytes`) | Hai bản, vài dòng | `androidMain` / `iosMain` | Android lúc làm; iOS M-iOS |
| Shader quầng lửa (tuỳ chọn) | Hai bản (AGSL / Skiko) | `androidMain` / `iosMain` | Android M7 (luồng 9), iOS M-iOS; thiếu thì gradient tròn |
| Widget | Hai bản riêng hẳn: Glance (Kotlin) / WidgetKit (SwiftUI), chung dữ liệu `WidgetSnapshot` | `androidApp` / `iosApp` | Android M8, iOS M-iOS |
| Điểm vào app; chạm thông báo, widget → `LaunchTarget` | Hai bản | `androidApp` (Intent) / `iosApp` (URL, payload) | Android M5, M8; iOS M-iOS |
| Manifest / `Info.plist`, entitlement, App Group, icon, màn chờ | Hai bản | `androidApp` / `iosApp` | Android M1, M4; iOS M-iOS |
| XCUITest | Chỉ iOS | `iosApp` | M-iOS |

- Không cần code Android và iOS cùng lúc: phần chung viết khi làm Android chính là phần iOS dùng lại, không viết lại. Phần riêng iOS viết sau M8 (chưa build), build khi có Mac (M-iOS).
- Hoãn iOS không chặn tiến độ Android: Android chỉ cần `commonMain` + `androidMain` + `androidApp`.
- Cái giá của việc hoãn là lỗi chỉ lộ trên iOS dồn tới M-iOS:

| Chỗ dễ lộ | Giảm bằng |
|---|---|
| API chỉ có trên JVM / Android lọt vào `commonMain` | Check "commonMain import API nền tảng" và "Thời gian kiểu JVM trong commonMain" của `tools/check-rules.sh` chạy mỗi bước; thử compile iOS ở M1 |
| Navigation 3 trên iOS (`SavedStateConfiguration`, vuốt back) | `SavedStateConfiguration` bắt buộc cả trên Android (check "rememberNavBackStack không có SavedStateConfiguration"); phần back chỉ nằm ở `shared` nên đổi rẻ |
| Room 3 driver đóng gói trên iOS | Chỉ đổi phần dựng database ở `iosMain` |
| Hành vi Manager iOS (gạt im lặng, 64 thông báo, widget) | Hợp đồng shared-platform mục 2 đã ghi bản iOS; phần tính toán là hàm thuần, đã test trên JVM |
| Kính mờ, Lottie, shader trên iOS | Haze, Compottie chạy iOS (tech-design mục 2, 13.2, 13.5); shader có bản thay gradient |

- Spike M1: lệnh verify iOS của `CLAUDE.md` (`:shared:compileKotlinIosSimulatorArm64`) chạy được trên máy chưa có Xcode, nên tiêu chí "xong" giữ nguyên cả hai lệnh verify. Chỉ test iOS trên simulator, XCUITest và phần Swift là chờ Mac có Xcode ([`spike-m1-tooling.md`](spike-m1-tooling.md)).

## 6. Test và review xen vào

### Mỗi bước (một dòng của bảng "Kế hoạch dựng")

| # | Việc | Ai | Lớp (test-plan mục 1) |
|---|---|---|---|
| 1 | Brief: file được sửa, spec của màn (`flow-*.md`) và của bước (`features/Fxx`), ca của cột "Test", lệnh ACCEPTANCE | Claude | |
| 2 | Code + Unit test cùng lúc; kịch bản UI khi bước có bấm, vuốt; chạy compile và test Android của module | Kiro | `Unit`, `UI JVM` |
| 3 | Đọc diff theo checklist của `kiro-hands`; chạy lại test của module, `check-rules.sh` | Claude | `Kiểm rule` |
| 4 | Bước có UI: render preview từng trạng thái, so với ảnh bản vẽ bằng `ui_compare.py` (test-plan mục 6) | Claude | `Preview` |
| 5 | `/code-review` mức `medium` + `/simplify`; perf, ANR khi diff đụng (cột "Review cuối" của bước) | Claude; perf, ANR: Kiro READ-ONLY S2, Kiro không dùng được thì Claude gọi skill (bắt buộc khi diff đụng, `CLAUDE.md`) | test-plan mục 9 |
| 6 | Sửa theo FINDINGS đã lọc, chạy lại 3–4 | Kiro, Claude | |
| 7 | `git add` đường dẫn của bước (đánh dấu đã review); ghi `build-log.md`. Commit (Conventional Commits, không trailer đồng tác giả) khi Khang yêu cầu | Claude | |

### Mỗi luồng và mỗi mốc

- Hết một luồng: lượt máy ảo gom ca `Máy ảo · drive` của luồng (test-plan mục 7), thêm `Máy ảo · class` nếu có (migration, sao lưu); `test-report.md` ghi ca đã chạy, ca chờ máy thật, ca iOS chưa chạy (test-plan mục 8).
- Hết một mốc: `:androidApp:assembleDebug`, `:androidApp:compileReleaseKotlin`, test Android của mọi module đã đụng, `check-rules.sh` 0 vi phạm; báo Khang đạt gì, còn gì (máy thật, iOS, nội dung), quyết định đã tự chốt.

| Mốc | Ca chính |
|---|---|
| M1 | Một preview mẫu, một test UI JVM mẫu |
| M2 | U1–U8, U10, U12, C1–C16, D1–D12 |
| M3 | T1–T18 và test dữ liệu của các F |
| M4 | P1; lượt máy ảo P3, P9 |
| M5 | U9, U11; process death |
| M6 | F01-1 … F01-19; P6 (từ chối quyền, nút "Bật" ở 2.8), P11 (lưu ảnh 2.6) |
| M7 | Bảng test của từng F; P10 (chọn ảnh) ở luồng 4 |
| M8 | F03, F05 phần Android; P2, P5, P7, P12 cho Khang chạy máy thật |
| M-iOS | test-plan mục 4.3; P4, P8 trên iPhone |

## 7. Phân vai và công cụ

| Ai | Làm | Không làm |
|---|---|---|
| Kiro (agent `hands`, skill `kiro-hands`) | Viết code, test; chạy compile, test của module; review perf, ANR ở chế độ READ-ONLY | Commit; sửa ngoài SCOPE; tự chọn hướng khi vướng (dừng, báo `blocked`) |
| Claude (session điều phối) | Chia bước, viết brief, đọc diff, chạy lại kiểm, preview, `/code-review`, `/simplify`, sửa nhỏ vài dòng, sửa file chung, máy ảo, commit khi Khang bảo, báo cáo | Viết phần code lớn khi Kiro làm được |
| Khang | Chốt M0; máy thật (độ trễ âm thanh, rung, máy hãng, iPhone); duyệt thêm thư viện, quyền, module; Mac có Xcode | |
| Đội nội dung, người thiết kế | Gói nội dung đã duyệt, quy tắc PRD mục 9.4, âm thanh pháp khí, tệp Lottie | |

Bậc của Kiro. Ngày 28/11/2026 Kiro không còn các model `gpt-5.6-*` mà skill `kiro-hands` ghi (`kiro-cli chat --list-models`), nên tạm dùng các model còn lại, theo hệ số credit:

| Bậc | Cờ | Dùng cho |
|---|---|---|
| S1 | `--model qwen3-coder-next` (0,05x) hoặc `minimax-m2.5` (0,25x) | Port Aodamn, module rỗng, màn tạm, Prefs, entity / DAO, component có đủ chữ ký và số đo trong spec |
| S2 | `--model glm-5` (0,50x) | Màn có ViewModel + test, UseCase, Manager Android, việc nhiều file; review READ-ONLY |
| S3 | `--model grok-4.7` (2,70x, mặc định của Kiro) | Chỉ khi S2 không đạt sau 2 lượt: vật lý, cử chỉ 4.11, planner nhiều ràng buộc |

Các model này không có mức effort (Kiro báo "offers no effort levels"), nên bỏ cờ `--effort`. Bảng trong skill `kiro-hands` cần Khang cập nhật.

Thứ tự khi chưa đạt:

1. Kiro ở bậc rẻ nhất đủ làm.
2. Lỗi của model (không trả lời, báo lỗi model): đổi model cùng bậc (`kiro-cli chat --list-models`), chạy lại cùng brief.
3. Làm đúng brief mà chưa đạt ACCEPTANCE sau 2 lượt sửa: lên bậc.
4. Kiro báo `blocked` vì cần suy nghĩ: không lên bậc; Claude tái hiện, chẩn đoán, giao lại bằng brief cụ thể (`--resume-id`), hoặc tự sửa nếu chỉ vài dòng.
5. Vẫn không được sau S3, hoặc không dùng được Kiro (hết credit, lỗi CLI): Claude tự viết, ghi một dòng lý do vào `build-log.md`.

- Các bước liên tiếp của cùng module dùng lại phiên Kiro (`--resume-id`, id ghi ở `build-log.md`); review perf, ANR mở phiên mới để có góc nhìn độc lập.
- Không tạo subagent Claude: song song bằng nhiều phiên Kiro chạy nền (skill `kiro-hands`). Chỉ thêm session Claude cho M-iOS nếu làm trên một Mac khác.
- `CLAUDE.md` ghi "Code giao được thì giao Kiro" (Khang duyệt kế hoạch là bảo dùng Kiro cho giai đoạn code, mục 10 câu 4; nhắc lại 28/11/2026).

| Mốc | Kiro | Claude | Khang |
|---|---|---|---|
| M0 | | Chốt mục 10 theo uỷ quyền, ghi quyết định | Uỷ quyền (28/11/2026) |
| M1 | S1: file Gradle, module rỗng, `androidApp` | Brief convention plugin, sửa lỗi cấu hình, spike công cụ, AVD | |
| M2 | S1 port; S2 âm lịch và component có cử chỉ | Fixture, so preview với bản vẽ, review | |
| M3 | S2 | Gói nội dung mẫu, review, migration trên AVD | |
| M4 | S2 | Spike, lượt máy ảo | Đo độ trễ gõ mõ trên máy thật |
| M5 | S1 màn tạm | `shared`, Koin, chọn API back | |
| M6 | S2 | Soát màn mẫu, chỉnh mẫu brief | Xem bản chạy, góp ý |
| M7 | S2, hai làn | Gom, file chung, lượt máy ảo từng luồng | Góp ý từng luồng; giao nội dung thật khi có |
| M8 | S2 widget Glance | Rà toàn app, review perf / ANR, chính sách Play | Máy thật 7 ngày (P2), máy hãng |
| M-iOS | S2 Kotlin `iosMain`, Swift | Xcode, simulator, XCUITest | Mac có Xcode; người review Swift; iPhone |

## 8. Việc ngoài code (chặn nghiệm thu, không chặn code)

| Việc | Ai | Chặn | Trong lúc chờ |
|---|---|---|---|
| Gói nội dung đã duyệt: văn khấn (≥ 50 bài), kinh (≈ 15 bài), dịp lễ, ngày nghỉ, 365 câu mỗi ngày | Đội nội dung | Nghiệm thu F01 (câu mỗi ngày), F06, F07, F08, F10 | Gói mẫu, chữ giữ chỗ (M3) |
| Quy tắc PRD mục 9.4 (giỗ, lịch vạn sự) | Đội nội dung | PRD mục 17 việc 6 ghi "chốt trước khi code F01, F04" | Code đọc quy tắc từ tệp dữ liệu với giá trị đề xuất (shared-data mục 1.1); mục 10 câu 6 |
| Âm thanh pháp khí: 3 mõ, 3 chuông, 1 khánh (PRD: thu âm riêng hoặc mua giấy phép) | Khang, đội nội dung | Nghiệm thu F09, F11 | Gợi ý của người viết: tiếng giữ chỗ tự sinh bằng script, tên `placeholder_*`, M8 kiểm không còn trước khi phát hành |
| Tệp Lottie: hoa sen, đèn hoa sen, triện, lật trang | Người thiết kế | Chuyển động ở 1.1, sắm lễ, đọc, thiền | `AppLottie` vẽ hình tĩnh khi thiếu tệp |
| Font Anton, Spectral, Archivo | Claude tải khi Khang cho phép (mục 10 câu 5) | M2 | |
| Nơi host gói cập nhật (tech-design mục 18 việc 8) | Khang | Cập nhật nội dung từ xa | `checkForUpdate` trả "không có bản mới" |

## 9. Lệch tài liệu phát hiện khi lập kế hoạch

Đã sửa ngày 28/11/2026 (README quyết định 17–19, tech-design mục 18 việc 12).

| # | Chỗ lệch | Đã sửa |
|---|---|---|
| 1 | tech-design mục 7 ghi "mỗi module Gradle có một Koin module", shared-architecture mục 3 có `domainModule` (factory UseCase); rule `architecture.md` cấm Koin trong `core:domain` | `domainModule` ở `shared` (composition root): tech-design mục 7, mục 18 việc 12; shared-architecture mục 3 |
| 2 | shared-architecture mục 3: `calendarModule` có `LunarCalendar` giữ bộ đệm; shared-calendar quyết định 1: engine không trạng thái, bộ đệm ở `CalendarRepositoryImpl` (test T15) | shared-architecture mục 3: `core:calendar` không có Koin module (`LunarCalendar` là `object`) |
| 3 | Lưới tháng dùng ở 2.4 (`feature:today`) và 3.1, 3.2 (`feature:calendar`), bản vẽ dùng chung hàm `month_grid`; spec để lưới trong F02 bước 3 | `AppMonthGrid` ở `core:designsystem`, bản thường và bản gọn: shared-designsystem mục 3, README bảng component, F01 bước 4, F02 bước 3 |
| 4 | flow-02 màn 2.4, "Ghi chú bố cục" còn ghi "7 cột × 6 hàng, ô 44×52", số âm `CaptionMedium`; README quyết định 7, 8 và hàm vẽ của bản vẽ: số tuần theo tháng, cột 48, ô 44 × 50, số âm `LabelSmallMedium` | Sửa ghi chú 2.4 theo bản vẽ |
| 5 | shared-architecture mục 5: bước 1 "xong khi" có lệnh compile iOS, bước 4 có spike iOS; iOS đang hoãn | Bước 0, 1, 4 và rủi ro "không có Xcode" trỏ sang M-iOS |
| 6 | Phần dữ liệu nằm cả ở shared-architecture mục 5 bước 3 lẫn bước đầu trong "Kế hoạch dựng" của nhiều F | Không sửa: làm hết ở M3 theo bảng gán (mục 3) |
| 7 | F04 bảng Android / iOS ghi lịch nhắc dùng báo thức chính xác; tech-design mục 10, shared-platform mục 2: nhắc dùng báo thức không chính xác, chỉ chuông dùng chính xác | Sửa F04 theo tech-design mục 10 |

## 10. Quyết định M0

Khang uỷ quyền Claude chọn phương án tốt nhất (28/11/2026); riêng commit và iOS theo lời Khang.

| # | Câu hỏi | Đã chốt |
|---|---|---|
| 1 | tech-design mục 18 việc 1, 2, 3, 4, 5, 6, 9 | Theo đề xuất, lý do ghi ở tech-design mục 18: `AppColors` sáng / tối; minSdk 30; Material3 1.9.0; AGP 9.3.1; `internal` cho class cài đặt; `USE_EXACT_ALARM`, dự phòng `SCHEDULE_EXACT_ALARM` + màn 9.10; package `com.decoutkhanqindev.hoadang` |
| 2 | Thư mục repo; có remote không | `~/Documents/HoaDang`, `git init`; chưa có remote, push chỉ khi Khang bảo |
| 3 | Claude commit sau mỗi bước đã review | **Chưa commit**: Khang yêu cầu sau. Trong lúc chờ, bước đã review được `git add` làm mốc so diff (mục 4) |
| 4 | Dùng Kiro làm tay chân, tối đa 2 làn song song | Có |
| 5 | Cho tải: mã Aodamn ở commit `1815a6c`; font Anton, Spectral, Archivo; chương trình âm lịch của Hồ Ngọc Đức; icon Phosphor qua script của Aodamn; thư viện qua Gradle | Có; lúc tải ghi nguồn, tên tệp, dung lượng vào `build-log.md` |
| 6 | Code F01, F04 trước khi đội nội dung chốt quy tắc PRD mục 9.4 | Có: quy tắc là tệp dữ liệu (shared-data mục 1.1); nghiệm thu F01, F04 chờ đội nội dung |
| 7 | Chữ giữ chỗ cho văn khấn, kinh, chú; tiếng giữ chỗ cho pháp khí trong lúc dev | Có (mục 8) |
| 8 | `domainModule` đặt ở đâu | `shared` (tech-design mục 18 việc 12) |
| 9 | iOS: khi nào có Mac có Xcode, ai review phần Swift, có thử compile iOS ở M1 không | Khang trả lời sau về Mac và người review Swift. Thử compile ở M1; code iOS trước, build sau (M-iOS) |
| 10 | Duyệt kế hoạch | Đã duyệt: tạo đủ module ở M1; quyền Android theo shared-platform mục 3; spike Android xong trước M7; sửa spec theo mục 9 (đã sửa). Quyền foreground service hỏi riêng khi có kết quả spike |
