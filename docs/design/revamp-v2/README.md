# Hoa Đăng bản v2 "Sen giấy dó": bàn giao cho dev

Ngày 19/12/2026. Khang đã duyệt toàn bộ 12 luồng (94 màn) của bản vẽ v2 và icon app mới. Tài liệu soạn trong chế độ tự chủ (Khang tạm không duyệt từng bước): chỗ phải chọn, người soạn tự chọn theo hướng sen giấy dó, Clean Architecture, best practice Compose, và ghi ở mục "Quyết định" bên dưới.

## Nguồn sự thật

| Thứ | Ở đâu |
|---|---|
| Bản vẽ v2 (nguồn duy nhất) | `~/reskin/figma-reskin/x-spiritual-v2/` (`lib.py` theme `sen-giay`, `screens_*.py`, `app.json`). Bản 14 giữ nguyên ở `x-spiritual/`, canvas bản 14 không đổi |
| Ảnh 94 màn v2 | [`../screens/`](../screens/) (thay ảnh bản 14 cùng tên tệp) |
| Đồ thị điều hướng | [`../flow.json`](../flow.json), sơ đồ [`../user-flow/`](../user-flow/) (dựng lại bằng ảnh v2; điều hướng không đổi) |
| Spec từng màn | Phần "(tự trích)" của [`../../spec/flow-*.md`](../../spec/) dựng lại từ v2 (`spec_build.py --fresh`, 19/12/2026): bố cục có toạ độ, kiểu chữ Lora, token màu v2, thao tác, chuỗi, trợ năng. Phần viết tay (mục đích, trạng thái, dữ liệu, tương tác) giữ: logic không đổi |
| Token, kiểu chữ tự trích | [`../../spec/README.md`](../../spec/README.md) mục "Token màu", "Kiểu chữ" |
| Ảnh so sánh bản 14 / v2 | `~/reskin/figma-reskin/x-spiritual-v2/_review/flow-01.png` … `flow-12.png`, `style-guide-v2.png`, `app-icon-v2.png` (ngoài repo: 2–5 MB mỗi ảnh) |
| Tài sản gốc | Drive `hoa_dang` của Khang, bản tải về `x-spiritual-v2/_drive/`, bản đã xử lý `x-spiritual-v2/img/` |

## Đọc theo thứ tự

| Tệp | Nội dung |
|---|---|
| [`tokens.md`](tokens.md) | Màu theo vai trò, vàng kim, chất liệu (giấy, khung vàng, chọn, thanh, lớp tối), màu riêng từng component, quầng chữ trên tranh, font Lora, ánh xạ field `AppColors` |
| [`assets.md`](assets.md) | Tranh nền chung, 21 icon màu (tệp, luật cỡ, chỗ dùng), icon app Android / iOS, màn chờ, icon thông báo, widget, giấy phép |
| [`components.md`](components.md) | Component cũ → mới (giữ tên), API đổi, component mới (`AppPaperBackdrop`, `appGoldRim`, `AppMedal`), thứ bỏ |
| [`flows.md`](flows.md) | Thay đổi theo luồng và từng màn ngoài phần chung |
| [`motion.md`](motion.md) | Chuyển động bỏ / đổi theo theme; nợ chuyển động đưa vào đợt revamp (N1–N8) |

## Phạm vi

- Giữ: 12 luồng, 94 màn, điều hướng, chữ, dữ liệu, logic ViewModel / UseCase, tên component, kích thước bố cục (toạ độ bản vẽ v2 trùng bản 14 trừ vài chỗ ghi ở `flows.md`).
- Đổi: màu, font, nền, chất liệu thẻ, icon (21 icon màu từ 20 dp), vài component (thanh tab, thẻ tu tập, tờ lịch, khung ảnh thờ, dấu app, khung ảnh chia sẻ), màn thiền bản sáng, màn đọc trên tranh, icon app / màn chờ / icon thông báo, widget.
- Bỏ: giao diện tối (cả lựa chọn ở 10.2), hai hoa sen sau kính, nền đêm.
- Luồng 12 (bản 2) không code trong đợt này.

## Kế hoạch code (nhánh `revamp-v2`, tách từ `main` `6e2c0d5`)

Mỗi mốc: giao Kiro theo skill `kiro-hands`, Claude review diff, chạy lại `./gradlew :androidApp:compileDebugKotlin`, `./gradlew :shared:compileKotlinIosSimulatorArm64`, test các module đã sửa, `bash tools/check-rules.sh` (0 vi phạm), render preview so với ảnh `docs/design/screens/`, chạy AVD `hoadang` cho phần cần máy; review theo bảng trong `CLAUDE.md` (`/code-review` medium, `/simplify`, skill perf khi đụng Compose, skill ANR khi đụng I/O / coroutine / khởi động); commit một dòng theo Conventional Commits, không push.

| Mốc | Nội dung | Xong khi |
|---|---|---|
| R1 Nền theme | `Colors.kt` v2 (bỏ `DarkAppColors`), `Typography.kt` Lora (4 TTF), `Theme` bỏ `isDark`, `App()` luôn sáng, bỏ `themeMode` ở domain và presentation (10.1 phụ đề, 10.2 nhóm "Giao diện"), xoá preview tối; `AppPaperBackdrop` (tranh, giải mã ngoài luồng chính) thay `LotusBackdrop` / `NightBackdrop` ở mọi màn; chất liệu giấy, khung vàng, chọn; nút, công tắc, radio, ô đánh dấu, thanh trượt, bước, nhãn nhóm, sheet, toast, thanh trên, thanh tab (chất liệu) | Mọi màn chạy được với theme mới; preview các component khớp style guide v2 |
| R2 Icon màu | 21 `hd_*.webp`, `AppMedal`, icon đầu hàng (`colorIcon` / huy hiệu), thanh tab icon màu 32 / 26, thẻ "Tu tập hôm nay" (2.1) và thẻ tu tập 7.1, icon từng hàng theo bản vẽ (5.4, 10.1, 10.3, 10.8…) | Icon từng màn khớp ảnh v2 |
| R3 Component ghép, màn riêng | `AppDayLeaf`, `AppMiniLeaf`, `AppMonthGrid`, `AppHourDial`, `AppPortraitFrame`, `AppLogo`, `AppShareCard`, vòng 108 chấm, hạt chuỗi, trang đọc 3 nền, thiền bản sáng, canh ảnh 4.11, nhang, trạng thái trống, mặt widget trong app | 94 màn khớp ảnh v2 (preview + AVD) |
| R4 Icon app, màn chờ, widget | Icon adaptive + monochrome Android, AppIcon iOS (3 kiểu), màn chờ `#F3E8D2`, icon thông báo, widget Glance / WidgetKit, font Lora cho widget iOS | Icon, màn chờ, widget đúng trên AVD và simulator |
| R5 Việc gộp | Bảng chọn ngày `feature:today` + `feature:prayer` về một bản ở `core:ui`; rà đọc `CompositionLocal` trong item lazy (sửa nếu gây lệch / recomposition sai, giữ nếu vô hại) | Test 2.4, 5.8 đạt; quyết định ghi ở `plans/ui-revamp.md` |
| R6 Chuyển động | Đổi theo theme (`motion.md` mục 1–2) và nợ N1–N8 | Kiểm theo `motion.md` mục 4 |

## Quyết định (tự chọn khi soạn, 19/12/2026)

| # | Chỗ phải chọn | Chọn | Lý do |
|---|---|---|---|
| Q1 | Đổi tên component theo chất liệu mới (`AppGlass` → giấy)? | Giữ tên, chỉ đổi cách vẽ | Diff nhỏ nhất; bản vẽ v2 vẫn gọi `Glass` (`data-c`), spec tự trích dùng tên cũ |
| Q2 | Tranh nền vẽ một lần ở `App()` hay mỗi màn? | Mỗi màn vẽ `AppPaperBackdrop` ở toạ độ cửa sổ | Màn vẫn đục khi trượt (không lộ màn dưới), tranh vẫn đứng yên; cùng cách `LotusBackdrop` đang lấy toạ độ gốc |
| Q3 | Giải mã tranh 853 × 1844 | Một lần, ngoài luồng chính, giữ `ImageBitmap` dùng chung; nền `#F3E8D2` tới khi xong, hiện dần 200 ms | Rule `compose-ui.md` (ảnh lớn không giải mã trên luồng chính); `painterResource` của Compose Multiplatform giải mã chặn trên Android / iOS |
| Q4 | Trường `themeMode` khi bỏ giao diện tối | Bỏ ở domain `DisplaySettings` và presentation; giữ `DisplayPrefs.themeMode` của DataStore, repository không đọc nữa | Không đổi định dạng JSON đã lưu và bản sao lưu; domain không còn khái niệm giao diện |
| Q5 | Làm mờ sau thẻ giấy | Giữ Haze, 14 dp; máy không làm mờ (Android 11) dùng giấy 0,94 | Bản vẽ có làm mờ; thẻ 0,82 đục nên bản không mờ gần như giống |
| Q6 | Quầng chữ trên tranh | Một bóng (`Shadow` 8 dp, `#FAF4E6` @0,95), chỉ chữ nằm thẳng trên tranh | Compose một `Shadow` mỗi `TextStyle`; không tốn vẽ bóng cho chữ trên thẻ (vô hình trên giấy) |
| Q7 | Gom bảng chọn ngày | Một `DatePickerSheet` + UiModel ở `core:ui`; `core:ui` thêm phụ thuộc `core:domain` (lệnh của Khang qua điều phối, 19/12/2026); `feature:calendar` giữ bản riêng. Sửa bảng module ở `.claude/rules/architecture.md` và `docs/tech-design.md` mục 3 | Hết chép hai nơi; UiModel cần kiểu của `core:domain` (`MonthGrid`, `LunarMonthGrid`) |
| Q8 | Mật độ ảnh icon màu | Một bản `drawable/hd_*.webp` | Luôn vẽ cỡ cố định ≤ 80 dp, 241 px đủ nét |
| Q9 | Xuất icon app | Sửa `export_assets.py` của bản vẽ v2 cho `app_icon_layers` mới, xuất vào `docs/design/assets/`, chép sang `androidApp` / `iosApp` | Giữ quy trình "một nguồn, xuất cho hai nền tảng" của `docs/design/assets.md` |
| Q10 | Thẻ treo đung đưa (motion-spec mục 8) | Bỏ, lún 95 % như thẻ thường | Thẻ v2 không còn hình thẻ treo |
| Q11 | Canvas bản v2 | Không publish; `CANVAS_LINK.txt` giữ bản 14 | Khang chọn dùng ảnh PNG (đợt 2 câu 4) |
| Q12 | Nợ chuyển động | Làm N1–N8 (màn bản 1); để lại phần của F24 (P2) | Phạm vi revamp theo lệnh Khang 19/12/2026 |
| Q13 | Tên Effect `ShareImage` / `SaveImage` | Giữ nguyên | Lệnh của điều phối |
| Q14 | Thẻ tín chủ đặt trên trang đọc nền Tối (5.8) | `ReaderDarkAppColors` (bản sao `LightAppColors` đổi chữ sang kem `#ECE3CB`, nhấn `#A9C29A`, kính kem mờ) | Bản vẽ không vẽ thẻ này trên nền Tối; lấy màu chữ của trang Tối (tokens 4.6) và màu cánh giờ tốt cho nhấn |
| Q15 | Thanh trên khi cuộn, thanh tab | Giấy `#F6EEDA` @0,92 + làm mờ 18 dp + lớp sáng của thẻ giấy, kẻ `#C09423` @0,45 | `appGlass` chỉ nhận một màu nền; một lớp chuyển màu đặt dưới lớp làm mờ bị che hết (lãng phí), chọn màu đáy của dải bản vẽ cho giống nhất |
| Q16 | Widget khi app bỏ giao diện tối | Chỉ bản sáng: widget iOS nền giấy `#FCF8EE` cố định, một bảng màu; Glance bỏ `values-night`, "Kính mờ" một màu giấy (bỏ cặp sáng / tối), "Theo máy" trên Kính mờ ra chữ tối; giữ chip nền "Tối" (`#0E1522`, chữ trắng) vì người dùng tự chọn; xem trước 11.1 theo đúng như vậy | Bản vẽ v2 chỉ có bản sáng (11.2, 11.3 nền giấy); widget theo chế độ tối của máy sẽ lệch với app đã bỏ giao diện tối (R1) |

## Ghi chú cho người code

- Màu, độ đục: chỉ `val` trong `Colors.kt` (biến thể `<Màu>Alpha<NN>`), không hex ngoài `theme/`, không `.copy(alpha)` (rule `compose-ui.md`). Các số trong `tokens.md` là số đo bản vẽ: viết thẳng tại chỗ dùng (dp, bo, độ dày).
- Chuyển màu viền kim loại và nền giấy: `drawWithCache` (tạo `Brush` một lần theo kích thước), không cấp phát mỗi khung hình.
- Icon màu là ảnh: `Image` không tô màu. Đừng truyền vào `Icon(tint = …)` hay `drawIcon { color }` (sẽ thành khối một màu).
- Tranh nền: đừng dùng `painterResource(Res.drawable.paper_backdrop)` ngoài preview (giải mã chặn luồng chính); dùng ảnh đã giải mã sẵn của `LocalPaperBackdrop` (Q3).
- Số Lora rộng hơn Archivo ExtraCondensed: kiểm số lớn trong khung cố định (tờ lịch, triện, đếm ngược thiền, bộ đếm pháp khí) ở cỡ chữ mặc định và 200 %.
- Bỏ giao diện tối: xoá preview tối, chuỗi `settings_giao_dien_*`, `display_theme_*` hết dùng; test có `themeMode` sửa theo Q4.
- Màn đọc và màn thiền không còn gọi đổi màu thanh trạng thái sang nền tối; màn canh ảnh 4.11 vẫn nền tối.
- Kiểm UI: render `@Preview` 360 dp so ảnh `docs/design/screens/` cùng mã màn (chữ dài thêm 320 dp); lên AVD cho thứ không render được: tranh nền khi chuyển màn, làm mờ, thanh hệ thống, chuyển động, widget, icon app.
