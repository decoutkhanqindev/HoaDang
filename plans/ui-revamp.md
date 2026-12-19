# Revamp UI: bản vẽ v2

Từ 19/12/2026 session riêng "revamp UI" tiếp quản và ghi tệp này (tác vụ nền của session điều phối đã dừng). Session điều phối giữ `plans/resume.md`, `plans/build-log.md`, `CHANGELOG.md` và commit tệp này theo mốc. Giai đoạn design không commit, không push, không đụng code UI của app, `docs/design/`, `docs/spec/`.

Tệp nằm trong worktree `~/Documents/HoaDang/.claude/worktrees/agent-a97f85b98ec1ebd7f/plans/ui-revamp.md`, vì tác vụ nền bị chặn ghi vào checkout chính. Session điều phối chép sang `~/Documents/HoaDang/plans/ui-revamp.md` khi commit.

## Giai đoạn bàn giao và code (từ 19/12/2026, chế độ tự chủ)

Khang đã duyệt 12 luồng (94 màn) và icon app. Lệnh điều phối 19/12/2026: soạn dev handoff vào `docs/design/revamp-v2/`, rồi code UI trên nhánh `revamp-v2` tách từ `main` mới nhất (`6e2c0d5`, không dùng nhánh cũ `7ff6095`), giao Kiro theo `kiro-hands`, review, build, test (AVD `hoadang` / simulator), commit theo mốc, không push; gộp hai việc code UI của việc A (bảng chọn ngày về `core:ui`; `CompositionLocal` trong item lazy); không đổi tên Effect `ShareImage` / `SaveImage`. Khang tạm không duyệt: gặp quyết định thì tự chọn, ghi lý do ở đây và ở `docs/design/revamp-v2/README.md` mục "Quyết định", không dừng chờ.

- Nhánh: worktree này chuyển từ `worktree-agent-a97f85b98ec1ebd7f` (`7ff6095`) sang nhánh mới `revamp-v2` tạo từ `6e2c0d5` (19/12/2026). Nhánh cũ để nguyên.
- Bàn giao (mốc R0, xong 19/12/2026): `docs/design/revamp-v2/` gồm `README.md` (nguồn, phạm vi, kế hoạch R1–R6, quyết định Q1–Q13, ghi chú người code), `tokens.md`, `assets.md`, `components.md`, `flows.md`, `motion.md`. Chạy lại pipeline bản vẽ cho v2 và chép vào repo trên nhánh này: 94 ảnh `docs/design/screens/`, `docs/design/flow.json`, sơ đồ `docs/design/user-flow/`, phần "(tự trích)" của 13 tệp `docs/spec/` (`spec_build.py --fresh`). Sửa phần viết tay của `docs/spec/README.md` cho v2 (token, kiểu chữ, bỏ dòng giao diện tối, lệnh pipeline trỏ `x-spiritual-v2`).
- Sửa pipeline bản vẽ v2 (ngoài repo, bản trước ở `x-spiritual-v2/_backup/pre-handoff-1459/`): `lib.py` thêm dấu `XsDisplay` vào `DISPLAY` và `XsNum` vào `NUM` của theme `sen-giay` (Lora cho mọi vai, để `spec_build.py` phân vai tiêu đề / số; không đổi hình), thêm 5 token `Gold/*` vào `TOKENS`; `spec_build.py` bảng token một cột (bỏ cột Tối, thêm `Gold/*`, bỏ `Night/Ground`, `Night/Text`), phân vai theo dấu `XsNum`, họ `Lora` là chữ giao diện, kiểu số Lora không ghi "ExtraCondensed"; `app.json` tên bàn giao "Sen giấy dó, men ngọc, vàng kim". Chưa sửa `export_assets.py` (làm ở R4, Q9).
- Font Lora: tải bản phát hành 3.021 (22/10/2025) của `cyrealtype/Lora-Cyrillic` vào `$CLAUDE_JOB_DIR/tmp/lora-dl/` (thư mục riêng, không chạy gì trong đó); kiểm bảng `cmap` của 4 tệp tĩnh 400 / 500 / 600 / 700 bằng script đọc nhị phân: đủ chữ tiếng Việt có dấu.
- Kiro: phiên READ-ONLY `glm-5` (S2) soát motion-spec với code, ra 6 PARTIAL / 13 MISSING; Claude kiểm lại trên code (`Pendulum`, `SpringChain`, `DampedOscillator` chưa màn nào dùng; vòng sóng 7.8 vẽ tĩnh; mala rung `TICK` cả khi vuốt), lọc còn N1–N8 thuộc màn bản 1 (`docs/design/revamp-v2/motion.md` mục 3); phần F24 (P2) để lại.
- Hai việc gộp của việc A, kết quả soát ban đầu: bảng chọn ngày `feature:today` / `feature:prayer` chép nguyên (UiModel 139 dòng giống hệt, sheet 112 dòng chỉ khác Intent và chuỗi) → gom ở R5. `CompositionLocal` trong item lazy: không có chỗ đọc thẳng trong khối `LazyColumn` của Content; còn `LoadingSkeleton` (1 item, đọc `LocalAppColors`, `LocalMotionLevel` tĩnh) và component dùng chung đọc theme → đánh giá kỹ ở R5.

- R1 (đang làm, 19/12/2026): Claude tự sửa `Colors.kt` (bảng `LightAppColors` v2, 5 field vàng kim, `ReaderDarkAppColors` cho thẻ tín chủ trên trang đọc Tối, bỏ `DarkAppColors`), `Theme.kt` (bỏ `isDark`), `Typography.kt` (Lora, số Lora 700, nhãn nhóm 700 giãn 0,08 em) + 4 TTF Lora thay 5 TTF Archivo, `AppPreviewBox` (bỏ `isDark`, bỏ hoa sen). R1-B giao Kiro S2 `glm-5` (bỏ preview tối, bỏ `themeMode` ở domain / presentation, `App()` luôn sáng): phần logic đúng, nhưng Kiro chạy script tự xoá preview tối làm hỏng ngoặc ở 96 tệp và tự dừng `blocked`; Claude trả 96 tệp về `HEAD`, xoá preview tối bằng script có đếm ngoặc (bỏ qua chuỗi, ghi chú), sửa thêm: trả lại 2 chuỗi `display_settings_sang` / `display_settings_toi` Kiro xoá nhầm (đang dùng cho nền màn đọc 10.2), trả lại `isDark = false` ở 6 lời `setDarkBackground` (regex của Claude bắt quá tay), một dấu `}` thừa ở `PrayerContent`. Đạt: compile Android, iOS; test `core:designsystem` 109, `core:data` 98, `feature:settings` 172, `feature:onboarding` 56, `feature:prayer` 100, `feature:meditation` 82, `shared` 75; check-rules 0. Bài học ghi vào brief sau: cấm Kiro xoá hàng loạt bằng script.
- `local.properties` của worktree chép từ checkout chính (chỉ có `sdk.dir`, đã gitignore).
- R1-C: Kiro lặp gỡ lỗi "không tìm thấy `Res.drawable.background`" (thật ra accessor cần import riêng, và tên `background` trùng `Modifier.background`), Claude dừng phiên, đổi tên tài nguyên thành `paper_backdrop.webp`, viết lại `AppPaperBackdrop` (node vẽ theo toạ độ cửa sổ), bỏ hàm giải mã tự viết của Kiro (Compose Multiplatform 1.12.2 có sẵn `decodeToImageBitmap`), làm nốt 38 màn. Quyết định thêm: Q14 thẻ tín chủ trên trang đọc Tối dùng `ReaderDarkAppColors` (chữ kem, nhấn `#A9C29A`); Q15 thanh trên / thanh tab dùng giấy `#F6EEDA` @0,92 + làm mờ 18 dp (bỏ lớp chuyển màu thừa Kiro thêm dưới lớp blur).

- R2 (19/12/2026): Kiro S2 `glm-5` hai phiên (`sess_9ed7f0aa-8e6c-4e08-8b91-c50ad5ac8d41`; phiên 1 báo xong khi mới đổi một phần, resume làm nốt): 21 icon màu `drawable/hd_*.webp`, `AppMedal` (huy hiệu men ngọc viền vàng cho icon nét), `AppRow` / `AppValueRow` / `AppSwitchRow` / `AppOptionRow` / nút chính, phụ (`colorIcon` vẽ `Image` không tô; `icon` + `iconTint` là icon nét 24; `icon` trơn là huy hiệu 32), thanh tab icon màu 32 / 26, `AppTieTag` thẻ giấy, thẻ tu tập 7.1, đổi icon ở 20 màn theo luật cỡ (từ 20 dp dùng icon màu). Claude sửa sau review: `AppMedal` vẽ lại theo bản vẽ; cỡ icon tab đổi trong pha layout (`Modifier.layout`, không recomposition mỗi khung); `AppSearchResultRow` vẽ icon màu 32 (spec 5.5, 8.4) từ `Painter` tính một lần ở cha (Kiro đã đưa `painterResource` vào từng item lazy kèm một `icon` giả); 5.4 nhóm "Nhà cửa và làm ăn", "Gia đình" là huy hiệu icon nét (Kiro truyền icon nét vào chỗ icon màu); thẻ "Chuông chánh niệm" 7.1 xếp ngang cao 82, thẻ bo 18 (spec 7.1); chuỗi gõ nhầm của Kiro (`reminders_intro_trucon_…`, Kiro tự sửa), thụt lề, import thừa; nén 21 icon webp q90 (1,14 MB → 0,34 MB, so ảnh phóng to không khác); giữ tranh nền không nén (q85 mất vân giấy).
- R4 (19/12/2026, Claude làm, không giao Kiro vì chủ yếu chép tệp và sửa vài dòng): icon app, màn chờ, icon thông báo xuất từ `x-spiritual-v2/_tools/export_v2_icon.py` chép vào `androidApp` (tiền cảnh và màn chờ PNG 5 mật độ, bỏ hai vector cũ) và `iosApp` (AppIcon 3 kiểu, `LaunchMark` bỏ bản tối, `LaunchBackground` `#F3E8D2`), đồng bộ bộ `docs/design/assets/` (`check_assets.py` không lỗi); widget chỉ bản sáng (README Q16, flow-11 quyết định 18): Glance bỏ `values-night`, màu men ngọc / giấy, chữ serif hệ thống; WidgetKit một bảng màu giấy, nền `#FCF8EE`, Lora 500 / 600 / 700; xem trước 11.1 theo cùng bộ màu. Đồng bộ tài liệu bỏ giao diện tối: rule `compose-ui.md`, tech-design mục 13, 18, PRD, spec designsystem / platform / luồng 1, 2, 4, 6, 7, 9, 10, 11, `tools/fonts/` (Lora + OFL, gỡ Archivo).

- R5 soát trước (19/12/2026): (a) bảng chọn ngày: `DatePickerUiModel.kt` của `feature:today` và `feature:prayer` giống hệt (chỉ khác package), `DatePickerSheet.kt` chỉ khác kiểu Intent và 9 chuỗi `today_picker_*` / `prayer_picker_*` cùng nội dung → một bản ở `core:ui` (`core/ui/.../datepicker/`, callback thay `onIntent`, chuỗi `date_picker_*`), `core:ui` thêm `core:domain`; test F01-8 giữ ở `TodayMapperTest` (rule testing: mở rộng bộ test sẵn có); brief `plans/revamp-v2-briefs/r5a-datepicker.md`. (b) `CompositionLocal` trong item lazy: 6 tệp có lazy layout (`PrayerSearchContent`, `SutraSearchContent`, `MemorialsContent`, `HolidaysContent`, `AppDateWheel`, `AppReaderPage`); không item nào đọc thẳng `Local*.current`: cha đọc `LocalAppColors` một lần rồi truyền `colors` / `Painter` xuống (`HolidayRow`, `AppSearchResultRow`), component dùng chung bên trong item chỉ đọc local tĩnh (`staticCompositionLocalOf`: không theo dõi từng chỗ đọc, giá trị chỉ đổi khi đổi theme), `appSharedBounds` không nằm trong item lazy. Kết luận: giữ, không sửa (vô hại; skill `jetpack-compose-performance` mục 3, `references/lazy-layouts.md` mục 6 nói về chi phí tra local mỗi item và đăng ký theo dõi, không gây lệch).
- Brief soạn sẵn cho Kiro (chưa chạy): `plans/revamp-v2-briefs/r3a-designsystem.md` (R3a, `core:designsystem`: tờ lịch, lưới tháng, vòng giờ, khung ảnh thờ, `AppLogo` từ `docs/design/assets/common/composeResources/drawable/ill_app_mark.webp`, trang đọc, nhang, mặt widget), `r3b-features.md` (R3b, sau R3a: thiền, pháp khí, chuỗi hạt, canh ảnh, khung máy 1.6), `r5a-datepicker.md`. R3a và R5a không chung tệp, chạy song song được; R3b sau R3a; R6 sau R3b (cùng `InstrumentContent`, `MalaContent`).

| Mốc code | Trạng thái |
|---|---|
| R0 Bàn giao | Xong 19/12/2026 |
| R1 Nền theme | Xong 19/12/2026 (chi tiết `build-log.md` dòng "Revamp v2 R1") |
| R2 Icon màu | Xong 19/12/2026 (chi tiết `build-log.md` dòng "Revamp v2 R2") |
| R3 Component ghép, màn riêng | Xong 20/12/2026 (R3a `2247499`, R3b `23dc419`); còn nợ `/code-review`, `/simplify`, ANR |
| R4 Icon app, màn chờ, widget | Xong 19/12/2026 (phần đầu ở máy văn phòng, hai lỗi `/code-review` sửa ở máy nhà: flow-11 quyết định 19). Widget iOS chưa biên dịch lại, cần máy Mac |
| R5 Việc gộp | Xong 20/12/2026 (`3fac343`); còn nợ `/code-review`, `/simplify` |
| R6 Chuyển động | Xong 20/12/2026 (chi tiết `docs/design/revamp-v2/motion.md` mục 3); còn nợ `/code-review`, `/simplify`, ANR |

Làm tiếp ở máy nhà từ 19/12/2026 tối (Khang: "commit và push lên những gì còn lại, sau đó tiếp tục làm phần còn lại"). Máy nhà không có `kiro-cli`, `x-spiritual-v2`, Xcode: Claude tự viết code theo brief, đối chiếu ảnh `docs/design/screens/`, không chạy lại pipeline bản vẽ.

Điểm dừng cũ (19/12/2026 tối, theo lệnh "[Khang, 19/12 tối] DỪNG SAU MỐC HIỆN TẠI" ở mục "Việc điều phối giao thêm"): đã commit tới R2. Mốc kế: R3 (component ghép, màn riêng; brief soạn sẵn cho Kiro ở mục "Brief soạn sẵn" dưới đây), rồi R5 (bảng chọn ngày về `core:ui`; `CompositionLocal` trong item lazy: soát xong, giữ vì vô hại, xem dòng R5 dưới), R6. Phần R4 và đồng bộ tài liệu bỏ giao diện tối nằm trong worktree, chưa commit: build Android / iOS, test, `check-rules` đã đạt trên cây có cả R2 + R4; còn phải sửa 2 phát hiện `/code-review` (19/12) của phần R4 rồi commit: (1) widget tháng Android, chữ Sáng (nền Tối / Trong suốt / chọn "Sáng"): ô hôm nay nền men ngọc nhạt gần đục (`widget_pick_*` #F7ECF2E2…) mà số hôm nay là trắng (`widget_light_primary`) → không đọc được; sửa: để màu ô chọn trong mờ (men ngọc `#4A7550` @0,34 / 0,16 / 0,24 như bản cũ) hoặc đổi màu chữ ô hôm nay theo bảng màu; (2) widget iOS khi hệ thống bỏ nền (StandBy, kiểu trong / tô màu): chữ mực trên nền đen; sửa: `.containerBackgroundRemovable(false)` cho các `WidgetConfiguration`, hoặc đổi sang chữ sáng khi `showsWidgetContainerBackground` là false; kiểm trên simulator.

## Mục tiêu

- Làm version design mới (v2) từ design hiện tại (canvas bản 14), theo đúng theme và bộ asset / components Khang gửi.
- Giữ flow và các màn hiện có: 12 luồng, 94 màn sáng. Bỏ giao diện tối (Khang chốt 19/12/2026): bản v2 không còn 8 màn tối mẫu (`app.json` → `variants` đã xoá trong bản v2).
- Thứ tự bắt buộc: design trước, Khang duyệt toàn bộ design, rồi mới code. Lúc chuyển sang code: nhắn session điều phối thống nhất nhánh / worktree trước, tránh conflict với việc dọn code trên `main`.
- Nguồn bản vẽ v2: `~/reskin/figma-reskin/x-spiritual-v2`, chép nguyên từ `x-spiritual` lúc 19/12/2026 00:33. Giữ nguyên `x-spiritual` và canvas bản 14 (`HGA1j49kXZuyk3MiKETakj`).

## Nguồn asset

Google Drive, folder công khai `hoa_dang`: https://drive.google.com/drive/folders/18EoaPLAT8P9OwIHEiVWywusxjzTFydVo

- Kiểm lúc 19/12/2026 00:32 bằng hai cách (trang folder và chế độ xem nhúng của Drive), ra cùng kết quả. Folder chỉ có `background.webp` và thư mục `icon in app` (21 icon). Không có tệp, thư mục con nào khác, không thấy bộ components / theme. Máy cũng không có bản nào khác: `~/Downloads` trống, `~/Desktop` chỉ có ảnh chụp màn hình.
- Đã tải đủ 22 tệp, giữ nguyên tên, không sửa, vào thư mục mới `~/reskin/figma-reskin/x-spiritual-v2/_drive/` (`background.webp`, `icon in app/*.webp`). Đây chỉ là dữ liệu tải về, không chạy gì từ trong đó.

| Tệp | Thông số | Ghi chú |
|---|---|---|
| `background.webp` | WebP RGB 853 × 1844 px, không trong suốt, 1,7 MB | Tranh màu nước: nền giấy dó kem, mây núi mờ, lá sen xanh viền vàng kim; búp sen hồng ở trên trái, sen hồng ở dưới trái, sen trắng ở dưới phải. Phủ khung 360 × 800 dp thì cắt khoảng 5 dp mỗi bên |
| `icon in app/` (21 tệp) | WebP RGBA 231–242 px, 46–77 KB mỗi tệp | Kiểu huy hiệu: viền vàng kim nổi, men ngọc xanh, lòng kem. Ghép 1:1 theo tên với 21 icon `hd-*` của bản vẽ hiện tại (`TODAY` → `hd-today`, `MOON FULL` → `hd-moon-full`, …) |

- 6 icon `TODAY`, `CALENDAR`, `RITES`, `PRACTICE`, `MO`, `BELL` có một lớp quầng trắng rất mờ (độ đục khoảng 5%) phủ cả ô. Trên nền kem thì không thấy, trên nền tối lộ thành ô vuông xám (xem ảnh so sánh). Khi đưa vào bản vẽ, mình định cắt lớp quầng này, giữ nguyên hình; Khang không muốn thì báo.
- 241 px tương đương khoảng 80 dp ở mật độ 3x: đủ nét cho icon tới khoảng 80 dp, to hơn thì mờ.
- Bản vẽ hiện tại không dùng ảnh raster nào (icon SVG: 21 `hd-*` tự vẽ, 69 icon Phosphor; hoa sen vẽ bằng SVG). Nền và icon mới sẽ là ảnh đầu tiên trong `img/` của bản v2.
- Màu đo từ asset bằng k-means. Đây chỉ là số đo từ ảnh, chưa phải token của theme:
  - nền: kem `#F3E8D3` 26%, `#EFE4CD` 24%, `#F6ECD9` 13%; sương `#E6DEC4` 13%, `#D9D3B5` 10%; rêu `#C3BF99` 6%, `#A2A47F` 5%, `#728362` 3%;
  - 21 icon: men ngọc `#4D7752` 21%, `#7B9A67` 14%; vàng `#F6DD79` 14%, `#E6BF49` 13%, `#C09423` 10%, `#906D16` 11%; ô liu đậm `#3D4822` 9%; kem `#FBF6CD` 9%.
- Ảnh để xem:
  - `~/reskin/figma-reskin/x-spiritual-v2/_review/icons-drive-vs-hd.png`: 21 icon mới cạnh icon cũ; mỗi icon có bản trên nền kem, ở 24 / 32 dp và trên nền tối; kèm chỗ đang dùng;
  - `~/reskin/figma-reskin/x-spiritual-v2/_review/background-and-palette.png`: màn 2.1 hiện tại, nền mới trong khung 360 × 800 dp, bảng màu đo được.

## Tiến độ

| Ngày giờ | Việc |
|---|---|
| 19/12/2026 00:30 | Đọc `CLAUDE.md`, `.claude/rules/`, `plans/resume.md`, `HANDOFF.md` mục 6, `docs/spec/README.md` mục "Công cụ", `docs/spec/shared-designsystem.md`, ảnh màn `docs/design/screens/` (đọc ở checkout chính). Đọc nguồn bản vẽ (`lib.py`, `preview.py`, `gen.py`, `app.json`, `icons_hd.py`) và skill `app-reskin` |
| 19/12/2026 00:33 | Chép `x-spiritual` sang `x-spiritual-v2` (53 MB); tạo `_drive/` rỗng |
| 19/12/2026 00:35 | Kiểm folder Drive, tải đủ 22 tệp, đo kích thước, kênh trong suốt, màu |
| 19/12/2026 00:39 | Dựng 2 ảnh xem trong `_review/`. Dừng để hỏi Khang (mục "Câu hỏi chờ Khang") |
| 19/12/2026 | Session riêng "revamp UI" tiếp quản. Kiểm lại folder Drive `hoa_dang` (chế độ xem nhúng): vẫn chỉ `background.webp` và `icon in app` (21 icon), không có components / theme. Chép script phụ từ `/tmp/hd-revamp-tools/` sang `x-spiritual-v2/_tools/`. Gửi câu hỏi cho Khang qua người điều phối; chờ trả lời |
| 19/12/2026 | Nhận trả lời của Khang (mục "Đã duyệt"). Dựng mock nháp so 3 cặp font và 3 kiểu thanh tab; chốt hướng (mục "Hướng thiết kế v2") |
| 19/12/2026 | Cắt quầng 6 icon (TODAY, CALENDAR, RITES, PRACTICE, MO, BELL): bỏ phần trong suốt cách hình quá 8 px, trừ mức quầng ở phần sát hình; 15 icon còn lại giữ nguyên. Đưa 21 icon (`hd-<tên>.webp`) và nền vào `x-spiritual-v2/img/` bằng `_tools/prep_assets.py` |
| 19/12/2026 | Giao Kiro (S2, glm-5) dựng theme `sen-giay` trong `lib.py` của bản v2 và render 8 màn mẫu + style guide + ảnh so sánh |
| 19/12/2026 | Kiro làm xong phần token và component trong `lib.py` (đúng brief), nhưng mất chi tiết brief giữa chừng: bỏ qua các màn, style guide, script so sánh, chạy `gen.py` dù brief cấm (chỉ ghi đè `x-spiritual.html` của bản v2, là tệp sinh ra). Mình sửa một lỗi thiếu dấu đóng thuộc tính ở `check_box`, sửa `app.json` (tiêu đề, phụ đề, xoá `variants`), xoá tệp rác Kiro ghi vào `img/` và `/tmp/canvas` |
| 19/12/2026 | Render thử 8 màn: hướng đúng. Chia phần còn lại làm 2 lượt Kiro song song, mỗi lượt một nhóm file (A: `screens_core`, `screens_practice`, `screens_settings`; B: style guide trong `lib.py`, `_tools/render_guide.py`, `_tools/compare.py`) |
| 19/12/2026 | Hai lượt Kiro làm đúng brief (lượt A sót đổi icon "Nội dung" sang `hd-sutra`, mình sửa). Soát ảnh rồi tự chỉnh 4 chỗ nhỏ: nút trên thanh trên dùng icon nét (icon màu 28 px trông như hoạ tiết, không ra nút); quầng giấy mờ sau tiêu đề, nhãn nhóm, nút chữ khi chữ nằm thẳng trên tranh (`HALO`); màn thiền phủ lớp giấy 0,42 lên nền và giảm độ đậm của khói. Cả 94 màn vẫn dựng được (chưa chỉnh giao diện các màn ngoài 8 màn mẫu) |
| 19/12/2026 | Trình Khang duyệt hướng: style guide + 8 màn mẫu, ảnh ở `~/reskin/figma-reskin/x-spiritual-v2/_review/` (mục "Câu hỏi chờ Khang", đợt 2) |
| 19/12/2026 | Khang trả lời đợt 2 (mục "Đã duyệt"). Đổi theme sang một font Lora cho toàn app (số, tiêu đề, giao diện, lời khấn; sửa `lib.py`, `app.json`), render lại style guide + 8 màn mẫu + ảnh so sánh. Dừng chờ Khang xem font mới; chưa làm 12 luồng |
| 19/12/2026 | Khang duyệt font Lora, giao làm hết 12 luồng. Render cả 94 màn, soát từng luồng, sửa trực tiếp trên bản vẽ (`lib.py`, `screens_*.py`; sửa nhắm đúng hàm nên mình tự làm): quầng giấy cho mọi đoạn chữ đặt trên tranh (`p`, nhãn bước); màn dài hơn 1000 px đặt tranh 370 × 800 ở đầu, phần dưới là giấy (tranh đứng yên trong app); thẻ "Tu tập hôm nay" bỏ dải đỏ, icon màu 40; khung ảnh chia sẻ dùng nền tranh thay hai hoa sen SVG; màn canh ảnh dùng tranh phủ lớp mực 0,84 cho tập trung vào ảnh; 3 nền đọc Sáng (giấy trắng ngà), Ngà (giấy vàng), Tối (giấy mực, chữ kem) đều đặt trên nền tranh; hạt chuỗi men ngọc / kem viền vàng; 3 màn thiền còn lại (chuẩn bị, sheet kết thúc, xong) chuyển sang bản sáng như 9.5; Hiển thị bỏ dòng "Giao diện Sáng / Tối / Theo máy" và Cài đặt bỏ chữ "giao diện theo máy" (theo quyết định bỏ giao diện tối). Cả 94 màn dựng không lỗi |
| 19/12/2026 | Xong 12 luồng: mỗi luồng một ảnh so sánh `_review/flow-NN.png` (trái bản 14, phải v2), dựng bằng `_tools/compare_flow.py`. Dừng chờ Khang duyệt tổng |
| 19/12/2026 | Khang duyệt 12 luồng; đồng ý bỏ dòng "Giao diện" ở 10.2; nền Tối của widget mình giữ |
| 19/12/2026 | Thiết kế icon app mới (vẽ vector trong `lib.app_icon_layers`, mình tự vẽ vì là việc thiết kế cần soát bằng mắt): đèn hoa sen 5 cánh men ngọc, viền vàng kim nổi, ngọn lửa vàng, đế vàng cong; nền giấy dó kem có 2 dải sương men ngọc. Biến thể: Android adaptive (background, foreground nằm trong vùng an toàn 66, monochrome cho icon theo màu máy), iOS sáng / tối / tô màu. Dấu app trong màn chờ, Giới thiệu, thông báo, khung chia sẻ dùng icon mới (`app_mark`). Ảnh: `_review/app-icon-v2.png`; tệp lớp ở `_review/app-icon/` (`android-background.svg`, `android-foreground.svg`, `android-monochrome.svg`, `ios-default.svg`, `ios-dark.svg`, `ios-tinted.svg`, `ios-1024.png`). Dựng lại ảnh luồng 1, 2, 10, 11. Dừng chờ Khang duyệt icon |

Tiến độ theo luồng (19/12/2026, đều đã render, chờ Khang duyệt tổng):

| Luồng | Ảnh | Ghi chú |
|---|---|---|
| 1. Lần đầu mở app (6 màn) | `flow-01.png` | Dấu app ở màn chờ giữ như cũ (chưa có asset icon app) |
| 2. Hôm nay (8) | `flow-02.png` | Thẻ tu tập, khung chia sẻ theo theme mới |
| 3. Lịch tháng, đổi ngày (7) | `flow-03.png` | 3.7 Ngày lễ là màn dài |
| 4. Ngày giỗ, sự kiện (12) | `flow-04.png` | Khung ảnh mặc định dùng icon đèn hoa sen; 4.11 canh ảnh nền tối trên tranh |
| 5. Lễ Việt, văn khấn (9) | `flow-05.png` | Tết dùng icon mâm ngũ quả |
| 6. Màn đọc (7) | `flow-06.png` | 3 nền Sáng / Ngà / Tối |
| 7. Gõ mõ, chuỗi hạt (11) | `flow-07.png` | Hạt chuỗi men ngọc |
| 8. Tủ kinh (4) | `flow-08.png` | |
| 9. Thiền, chuông chánh niệm (11) | `flow-09.png` | Thiền bản sáng; 9.11 là thông báo trên màn khoá của máy |
| 10. Cài đặt, dữ liệu (9) | `flow-10.png` | Bỏ chọn giao diện Sáng / Tối |
| 11. Widget, thông báo (4) | `flow-11.png` | Màn hình chính / màn khoá của máy giữ hình nền giả màu xanh tím; widget theo theme mới, vẫn có tuỳ chọn nền Tối của widget |
| 12. Bản 2 (mẫu) (6) | `flow-12.png` | |

- Môi trường: pipeline bản vẽ chạy bằng `/usr/local/bin/python3.14` (có Pillow 12.2, numpy 2.4, websockets 16). `python3` trong PATH là bản 3.15 của Homebrew, không có Pillow. Chrome for Testing theo `~/reskin/env.sh`. Ổ đĩa còn khoảng 13 GB.
- Script phụ tự viết (tải Drive, đo ảnh, dựng ảnh xem) để ở `~/reskin/figma-reskin/x-spiritual-v2/_tools/` (bản gốc ở `/tmp/hd-revamp-tools/`), ngoài thư mục tải về; không thuộc pipeline.

## Hướng thiết kế v2 (chờ Khang duyệt qua style guide và màn mẫu)

Tên theme trong bản vẽ: `sen-giay` (Sen giấy dó, men ngọc, vàng kim). Mọi thứ lấy từ nền và 21 icon; không thêm asset vẽ mới.

- Nền: `background.webp` phủ mọi màn (cover, đứng yên, nội dung cuộn phía trên). Bỏ hai hoa sen vẽ SVG sau kính của bản 14.
- Bề mặt: thẻ giấy dó trong mờ (độ đục 0,82; lớp phủ như sheet, toast, trang đọc 0,94), nét viền vàng nhạt, bóng ấm. Thẻ chính (tờ lịch) có viền vàng kim nổi như viền icon.
- Màu (token giữ tên cũ trong bản vẽ): men ngọc `#4A7550` làm màu chính (chữ men ngọc đậm `#2F5537`), sen hồng đậm `#B4574A` / `#9A4236` cho ngày âm, chủ nhật, ngày giỗ (thay đỏ), vàng kim `#D9B24A` cho viền nổi và trạng thái chọn (chữ vàng `#7A5C12` cho nhãn nhóm), mực `#2A2A1E` cho chữ, giấy dó `#F3E8D2`. Tương phản chữ trên thẻ giấy: mực 13,3:1; chữ phụ 5,3:1; men ngọc đậm 7,8:1; sen đậm 6,0:1; vàng chữ 5,7:1; chữ kem trên nút men ngọc 4,65:1 trở lên.
- Component: nút chính men ngọc viền vàng; nút phụ giấy viền vàng, chữ men ngọc; trạng thái chọn (thanh tab, tab, chip, ngày đang chọn) là ô kem viền vàng kim; công tắc, nút chọn men ngọc; triện ngày âm và ô đánh dấu dùng sen hồng; vòng giờ hoàng đạo cánh men ngọc (giờ tốt) / kem (giờ thường), nhị vàng, viền sen cho giờ đang tới.
- Icon: 21 icon màu dùng ở mọi chỗ từ 20 dp (thanh tab, hàng cài đặt, thẻ Tu tập, khung ảnh mặc định dùng icon đèn hoa sen). Thanh tab (mình tự quyết theo câu 3): icon màu đủ sắc, tab đang chọn 32 dp trong ô kem viền vàng, tab khác 26 dp; không làm xám vì icon xám trông "chết" (đã thử trong mock). Dưới 20 dp (chú thích lịch, widget nhỏ) dùng nét cùng hình. Icon thao tác chung giữ Phosphor nét; trong hàng danh sách đặt trong huy hiệu tròn men ngọc viền vàng (`medal`) cho đồng bộ với icon màu.
- Chữ: một font **Lora** cho toàn app (Khang yêu cầu một font duy nhất, 19/12/2026; mình chọn). Số ngày, bộ đếm, tiêu đề: Lora 700; chữ giao diện: 400–600; lời khấn, kinh: 400–500. Lý do: font có chân nét bút mềm hợp với tranh giấy dó và icon vàng kim; đủ dấu tiếng Việt (bộ chữ có subset vietnamese, dấu chồng không đè dòng); vẫn rõ ở cỡ nhỏ 11–13 px trên màn hình và dễ đọc ở đoạn văn dài (màn đọc); chữ số đều nét, đủ đậm cho số lịch 148 px; giấy phép SIL Open Font License như Archivo; một họ font có bản variable 400–700 nên chỉ cần 4 tệp TTF tĩnh khi code. Đã thử trong mock cùng Playfair Display và Be Vietnam Pro trước khi chọn.
- Màn đọc, thiền: trang đọc là giấy độ đục 0,94 trên nền chung, chữ Lora; màn thiền chuyển sang bản sáng trên nền chung (bát hương men ngọc viền vàng, khói màu mực nhạt), không còn nền đêm.

## Kế hoạch

1. Theme v2 (`sen-giay`) trong `lib.py` của bản chép, giữ tên biến token để `gen.py`, `build_handoff.py`, `spec_build.py` đọc được: màu, font, nền, chất liệu thẻ, icon. Nền và 21 icon đã ở `img/` (đã cắt quầng).
2. Style guide và 6 màn mẫu: 2.1 Hôm nay, 3.1 Lịch, 4.1 Ngày giỗ, 5.4 Văn khấn, 7.1 Tu tập, 10.1 Cài đặt; thêm 5.8 Văn khấn (màn đọc) và 9.5 Đang thiền để Khang xem cách giữ độ dễ đọc trên nền chung. Kèm ảnh so sánh cũ / mới. Khang duyệt hướng trước khi làm hết.
3. Làm hết màn theo luồng, render bằng `preview.py`, mỗi luồng một ảnh so sánh cũ / mới. Khang duyệt từng luồng, ghi vào mục "Đã duyệt".
4. Publish canvas mới, riêng tư, nếu Khang muốn (câu 5). Không publish đè canvas bản 14.
5. Khang duyệt toàn bộ: nhắn session điều phối thống nhất nhánh / worktree, rồi mới code (giao Kiro theo `kiro-hands`).

## Việc điều phối giao thêm

- 19/12/2026: thiết kế lại icon app launcher theo phong cách 21 icon (huy hiệu viền vàng kim, men ngọc, giấy dó kem), gợi ý đèn hoa sen; Android adaptive (foreground + background, monochrome) và iOS; render preview rồi dừng trình Khang, chưa code.
- Giai đoạn sau (Khang chốt 19/12/2026): Khang đã duyệt 12 luồng nhưng KHÔNG code UI ngay. Phải soạn dev handoff cho bản v2 trước (theo `HANDOFF.md` mục 6 và pipeline handoff của bản vẽ), Khang duyệt handoff rồi mới code. Nợ animation của app nay thuộc phạm vi revamp (đưa vào handoff và kế hoạch code).

- **[Khang, 19/12 tối] DỪNG SAU MỐC HIỆN TẠI:** Làm NỐT mốc đang dở (R2) cho XONG + commit, rồi DỪNG HẲN (kết thúc lượt, về idle) — KHÔNG bắt đầu mốc kế tiếp (R3+) cho tới khi Khang yêu cầu làm tiếp. Khi dừng ghi rõ đã xong tới mốc nào + mốc kế là gì vào plans/ui-revamp.md.

(Session điều phối ghi vào đây; tác vụ revamp đọc mục này mỗi lượt.)

## Câu hỏi chờ Khang

Đợt 5 (19/12/2026, đang chờ): Khang duyệt icon app mới, ảnh `~/reskin/figma-reskin/x-spiritual-v2/_review/app-icon-v2.png` (các lớp Android adaptive, theo mặt nạ máy, iOS sáng / tối / tô màu, trên màn hình chính nhiều cỡ và nền sáng / tối, so với icon bản 14). Icon màn chờ (splash) của hệ điều hành và icon nhỏ trên thanh thông báo Android (một màu) sẽ suy ra từ icon này khi làm handoff.


Đợt 4 (19/12/2026, đã trả lời: Khang duyệt 12 luồng; đồng ý bỏ dòng "Giao diện" ở 10.2; nền Tối của widget để mình chọn, mình giữ). Câu đợt 4: ảnh `_review/flow-01.png` … `flow-12.png`, kèm `style-guide-v2.png`. Hai chỗ mình tự quyết, Khang xem lại: (a) bỏ dòng chọn "Giao diện Sáng / Tối / Theo máy" ở 10.2 Hiển thị, vì đã bỏ giao diện tối; (b) widget vẫn giữ tuỳ chọn nền "Tối" (nền widget trên màn hình chính, không phải giao diện app).

Đợt 3 (19/12/2026, đã trả lời): Khang duyệt font Lora, giao làm hết 12 luồng.

Đợt 2 (hỏi 19/12/2026, đã trả lời, xem "Đã duyệt"). Ảnh trong `~/reskin/figma-reskin/x-spiritual-v2/_review/`: `style-guide-v2.png` (style guide), `compare-v2-02.01-03.01-04.01-05.04.png` và `compare-v2-07.01-10.01-05.08-09.05.png` (mỗi cặp: trái bản 14, phải v2), `compare-v2-samples.png` (cả 8 cặp).

1. **Duyệt hướng.** Style guide và 8 màn mẫu (2.1 Hôm nay, 3.1 Lịch, 4.1 Ngày giỗ, 5.4 Văn khấn, 7.1 Tu tập, 10.1 Cài đặt, 5.8 màn đọc văn khấn, 9.5 Đang thiền) đúng ý chưa? Duyệt thì mình làm hết 12 luồng theo hướng này, mỗi luồng một ảnh so sánh.
2. **Font.** Đổi từ một font Archivo (Khang chốt 30/11/2026) sang Playfair Display (số), Lora (tiêu đề, lời khấn), Be Vietnam Pro (giao diện)? Đề xuất: đồng ý, vì chữ có chân hợp với tranh giấy dó và icon vàng kim, còn Be Vietnam Pro là font của người Việt làm, dấu chuẩn.
3. **Nền đọc "Tối" của màn đọc.** Màn đọc có 3 nền trang Sáng / Ngà / Tối (tuỳ chọn của màn đọc, khác giao diện tối của app). Khi đã bỏ giao diện tối: giữ 3 nền (Tối là trang giấy tối đặt trên nền chung, chỉ ở màn đọc) hay bỏ nền Tối, chỉ còn Sáng và Ngà? Đề xuất: giữ, để đọc kinh, khấn buổi tối đỡ chói.
4. **Canvas.** Chỉ xem ảnh PNG, hay publish một canvas riêng tư bản v2 (không đè canvas bản 14)? Đề xuất: publish một lần khi xong hết luồng.

Đợt 1: đã có trả lời (mục "Đã duyệt"). Câu còn mở của đợt 1, mình tự quyết theo mặc định dưới đây, Khang không đồng ý thì báo:

- Phạm vi luồng: làm lại cả 12 luồng sáng, kể cả luồng 11 (widget, thông báo) và luồng 12 (mẫu bản 2), sau khi Khang duyệt hướng ở style guide và 6 màn mẫu.
- Icon app, màn chờ, icon thông báo: giữ như hiện tại tới khi Khang gửi asset (Drive không có icon app).
- Ghép icon: 1:1 theo tên với 21 icon `hd-*` (ảnh `icons-drive-vs-hd.png`).
- 69 icon thao tác chung (quay lại, chia sẻ, tìm, phát / dừng…): giữ bộ Phosphor nét, đổi màu theo theme mới.
- Bản gốc độ phân giải cao / vector của icon: chưa có; dùng bản 241 px, không phóng icon quá khoảng 80 dp.
- Cách xem design: ảnh PNG dựng từ pipeline, có so sánh cũ / mới; publish canvas mới thì hỏi riêng.

## Đã duyệt

Quyết định của Khang (19/12/2026, chuyển qua session điều phối):

1. Bộ components / theme: chỉ có những gì trong Drive (`background.webp` + 21 icon), không có bộ riêng nào khác. Chọn phương án (b): dựng theme và component dựa hẳn trên nền và icon, tận dụng tối đa 21 icon và nền (giấy dó kem, men ngọc, vàng kim, sen hồng). Làm style guide và 6 màn mẫu để duyệt hướng trước.
2. Giao diện tối: bỏ hẳn, chỉ làm bản sáng.
3. Icon ở cỡ 24 dp (thanh tab, hàng cài đặt): mình tự quyết theo hướng đẹp nhất.
4. Nền: `background.webp` làm nền chung cho mọi màn. Màn đọc, thiền, canh ảnh nếu giảm độ dễ đọc thì mình tự điều chỉnh cho đẹp và dễ đọc.

Quyết định đợt 2 (19/12/2026):

1. Duyệt hướng sen giấy dó (style guide + 8 màn mẫu).
2. Font: không dùng 3 font; một font duy nhất cho toàn app, mình tự chọn (đã chọn Lora, lý do ở mục "Hướng thiết kế v2"). Khang xem lại sau khi render.
3. Màn đọc giữ 3 nền trang Sáng / Ngà / Tối.
4. Chưa publish canvas; dùng ảnh PNG.

(Chưa có màn nào được duyệt; chờ Khang xem font mới rồi mới làm 12 luồng.)
