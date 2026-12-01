# Hoa Đăng: đặc tả bàn giao (code-ready)

Mục tiêu: dev đọc là code được, không phải hỏi lại. Mỗi luồng trong [`design/user-flow.md`](../design/user-flow.md) có một file `flow-NN-<tên>.md` ở thư mục này, đặc tả từng màn. Phần logic của từng tính năng (State, Intent, Effect, UseCase, dữ liệu, test) nằm ở `docs/features/F*.md` theo khung [`features/README.md`](../features/README.md); hai bên trỏ sang nhau. Lớp kiểm của từng ca test, công cụ dùng lại từ skill just-test và bước review cuối sau khi code mỗi phần: [`test-plan.md`](test-plan.md).

## Nguồn sự thật và khi tài liệu lệch nhau

Thứ tự ưu tiên: [`prd.md`](../prd.md) (yêu cầu) → [`tech-design.md`](../tech-design.md) và `.claude/rules/` (kiến trúc, quy ước code) → [`design/user-flow.md`](../design/user-flow.md) (màn, điều hướng, quyết định UI) → [`design/motion-spec.md`](../design/motion-spec.md) (chuyển động) → [`design/assets.md`](../design/assets.md) (icon, tài nguyên) → bản vẽ (`~/reskin/figma-reskin/x-spiritual/`, canvas trong `CANVAS_LINK.txt`).

Chỗ tài liệu thiếu hoặc lệch nhau: người viết tự quyết theo vai PO, UI/UX (đối thủ trong deep-dive, best practice), ghi ở mục "Quyết định" của file luồng, không sửa lệch tài liệu gốc. Quyết định business lớn thì hỏi Khang.

## Cách đọc một màn

Mỗi màn có các mục cố định. Mục ghi "(tự trích)" do `spec_build.py` sinh từ bản vẽ, đừng sửa tay (sửa bản vẽ rồi chạy lại).

| Mục | Nội dung |
|---|---|
| Điều hướng (tự trích) | Loại (màn hay lớp phủ), khung dp, vào từ đâu, đi tới đâu theo từng nút, bước của hệ điều hành; lấy từ [`design/flow.json`](../design/flow.json) |
| Mục đích | Màn để làm gì, PRD nào |
| Bố cục (tự trích) | Cây component từ trên xuống: tên component, `x,y · rộng×cao` dp trong khung 360, chữ kèm kiểu chữ và token màu |
| Ghi chú bố cục | Phần bản vẽ không tự nói: cuộn, ghim, co giãn, cắt chữ, lưới |
| Trạng thái | Mỗi trạng thái: điều kiện bật, hiển thị gì |
| Dữ liệu | Từng trường: nguồn, kiểu, định dạng, mặc định, quy tắc tính |
| Tương tác | Mỗi nút / cử chỉ: việc làm, điều hướng, phản hồi (toast, rung, chuyển động), điều kiện bật / tắt |
| Thao tác (tự trích) | Bảng phần tử bấm được, component, kích thước, đích |
| Form | Ràng buộc từng ô, lỗi hiện thế nào, luật lưu (chỉ màn có form) |
| Chuyển động | Trỏ token và mục trong motion-spec |
| Android / iOS | Chỗ hai nền tảng làm khác nhau |
| Quyền | Khi nào xin, cho / từ chối thì sao (chỉ màn có quyền) |
| Đo lường | Event theo [PRD mục 13](../prd.md); event mới ghi "đề xuất" |
| Chuỗi (tự trích) | Key gợi ý và chữ tiếng Việt; `{n}` là chỗ điền số |
| Trợ năng (tự trích + ghi chú) | Nhãn trình đọc màn hình, vùng chạm, tương phản |
| Ảnh | Ảnh bản vẽ của màn |

Toạ độ đo ở cỡ chữ mặc định, khung 360 dp. Code dùng `Column` / `Row` / `Box` với khoảng cách lấy từ toạ độ (vd hai phần tử ở y 92 và y 148, phần trên cao 40 thì khoảng cách là 16 dp), không đặt vị trí tuyệt đối, trừ lớp nền hoa sen và thanh tab nổi.

## Token màu

Tên token là tên vai trò, giống nhau ở sáng và tối; dev cấp hai bộ `AppColors` (tech-design mục 13). Kính (`AppGlass`): nền trắng (sáng) hoặc `Surface/Glass` (tối) độ đục tối thiểu 0,72, làm mờ 18 dp, bão hoà 1,4, viền trắng 0,85 (sáng) / `rgba(200, 220, 255, 0.20)` (tối), bóng `0 10 28` đen 0,10 (sáng) / 0,35 (tối).

<!-- auto:tokens all -->
| Token | Sáng | Tối | Biến trong nguồn thiết kế |
|---|---|---|---|
| `Background/Ground` | `#E8ECF2` | `#0E1522` | `GROUND` |
| `Surface/Glass` | `#FFFFFF` | `#1A2436` | `GLASS` |
| `Surface/Line` | `#CFD7E3` | `#2E3B52` | `GLASS_LINE` |
| `Surface/Tint` | `#DDE6F4` | `#24314A` | `CHIP` |
| `Primary/Main` | `#1F4E9E` | `#86AAEE` | `GOLD` |
| `Primary/Light` | `#4A74BD` | `#A9C3F4` | `GOLD_HI` |
| `Primary/Deep` | `#163B78` | `#C3D5F7` | `GOLD_DEEP` |
| `Accent/Red` | `#C62828` | `#F2867E` | `EMERALD` |
| `Accent/Red deep` | `#A6211E` | `#F7A49D` | `EMERALD_DEEP` |
| `Accent/Red tint` | `#FBE2DF` | `#3A2428` | `EMERALD_TINT` |
| `Ink/On primary` | `#FFFFFF` | `#0E1522` | `INK` |
| `Text/Primary` | `#161B26` | `#EAF0F8` | `IVORY` |
| `Text/Body` | `#2D3546` | `#CDD6E4` | `BODY_TXT` |
| `Text/Muted` | `#4E5768` | `#9CA8BB` | `MUTED` |
| `Text/Faint` | `#8A92A2` | `#6E7A8D` | `FAINT` |
| `Status/Danger` | `#A63A2C` | `#F29384` | `DANGER` |
| `Reader/Paper` | `#F7F1E2` | `#F7F1E2` | `PAPER` |
| `Night/Ground` | `#0D1524` | `#0D1524` | `NIGHT` |
| `Night/Text` | `#DDE5F2` | `#DDE5F2` | `NIGHT_TXT` |
| `Night/Ember` | `#E89A55` | `#E89A55` | `EMBER` |
<!-- /auto -->

## Kiểu chữ

App dùng một font: Archivo 400–700 cho mọi kiểu chữ, Archivo ExtraCondensed 800 cho số lịch, bộ đếm (Khang chốt 30/11/2026). Cột "Gom từ bản vẽ" ghi tổ hợp đo trên bản vẽ hiện tại. `spec_build.py` phân vai theo dấu trong bản vẽ, không theo tên font: `title` = chữ dùng `lib.DISPLAY` (tiêu đề, lời khấn), `num` = chữ hẹp (`font-stretch` < 100%, số lịch, bộ đếm), `body` = chữ giao diện còn lại, `sys` = font hệ thống (chỉ ở bản vẽ thông báo, widget của máy); số là cỡ sp; hậu tố độ đậm: không có = 400, `m` 500, `s` 600, `b` 700, `x` 800. Cỡ chữ là `sp`, theo cỡ chữ của máy (không khoá). Bảng dưới gồm mọi kiểu đang có trên 94 màn; gom vào `AppTypography` trong `core:designsystem`.

<!-- auto:type all -->
| Kiểu chữ (`Typography.kt`) | Font | Độ đậm | Cỡ (sp) | Dòng (sp) | Gom từ bản vẽ |
|---|---|---|---|---|---|
| `DisplayLarge` | Archivo | 700 | 38 | 48 | Archivo 700 38 |
| `DisplayMedium` | Archivo | 700 | 30 | 39 | Archivo 700 28, Archivo 700 30, Archivo 700 32 |
| `HeadlineLarge` | Archivo | 700 | 26 | 34 | Archivo 700 24, Archivo 700 25, Archivo 700 26, Archivo 700 27 |
| `HeadlineMedium` | Archivo | 700 | 22 | 29 | Archivo 600 22, Archivo 700 22 |
| `HeadlineSmall` | Archivo | 700 | 21 | 27 | Archivo 700 21 |
| `TitleLarge` | Archivo | 700 | 19 | 25 | Archivo 600 18, Archivo 700 18, Archivo 600 19, Archivo 700 19, Archivo 700 20 |
| `TitleMedium` | Archivo | 700 | 16 | 22 | Archivo 700 15, Archivo 700 16 |
| `TitleMediumSemiBold` | Archivo | 600 | 16 | 22 | Archivo 600 16, Archivo 600 17 |
| `ReadingLarge` | Archivo | 500 | 20 | 34 | Archivo 500 20 |
| `ReadingMedium` | Archivo | 500 | 19 | 32 | Archivo 500 18, Archivo 500 19 |
| `ReadingSmall` | Archivo | 500 | 16 | 26 | Archivo 500 16 |
| `BodyXLarge` | Archivo | 400 | 18 | 26 | Archivo 400 18 |
| `BodyXLargeBold` | Archivo | 700 | 18 | 26 | Archivo 700 17, Archivo 700 18 |
| `BodyXLargeMedium` | Archivo | 500 | 18 | 26 | Archivo 500 18 |
| `BodyLarge` | Archivo | 400 | 16 | 22 | Archivo 400 15.5, Archivo 400 16 |
| `BodyLargeBold` | Archivo | 700 | 16 | 22 | Archivo 700 15.5, Archivo 700 16, Archivo 900 16 |
| `BodyLargeMedium` | Archivo | 500 | 16 | 22 | Archivo 500 15.5, Archivo 500 16 |
| `BodyLargeSemiBold` | Archivo | 600 | 16 | 22 | Archivo 600 15.5, Archivo 600 16 |
| `BodyMedium` | Archivo | 400 | 15 | 22 | Archivo 400 14.5, Archivo 400 15 |
| `BodyMediumBold` | Archivo | 700 | 15 | 22 | Archivo 700 14.5, Archivo 700 15 |
| `BodyMediumMedium` | Archivo | 500 | 15 | 22 | Archivo 500 14.5, Archivo 500 15 |
| `BodyMediumSemiBold` | Archivo | 600 | 15 | 22 | Archivo 600 14.5, Archivo 600 15 |
| `BodySmall` | Archivo | 400 | 14 | 20 | Archivo 400 13.5, Archivo 400 14 |
| `BodySmallBold` | Archivo | 700 | 14 | 20 | Archivo 700 13.5, Archivo 700 14 |
| `BodySmallMedium` | Archivo | 500 | 14 | 20 | Archivo 500 13.5, Archivo 500 14 |
| `BodySmallSemiBold` | Archivo | 600 | 14 | 20 | Archivo 600 13.5, Archivo 600 14 |
| `LabelLarge` | Archivo | 400 | 13 | 18 | Archivo 400 12.5, Archivo 400 13 |
| `LabelLargeBold` | Archivo | 700 | 13 | 18 | Archivo 700 12.5, Archivo 700 13 |
| `LabelLargeMedium` | Archivo | 500 | 13 | 18 | Archivo 500 12.5, Archivo 500 13 |
| `LabelLargeSemiBold` | Archivo | 600 | 13 | 18 | Archivo 600 12.5, Archivo 600 13 |
| `LabelMedium` | Archivo | 400 | 12 | 16 | Archivo 400 12 |
| `LabelMediumBold` | Archivo | 700 | 12 | 16 | Archivo 700 12 |
| `LabelMediumMedium` | Archivo | 500 | 12 | 16 | Archivo 500 12 |
| `LabelMediumSemiBold` | Archivo | 600 | 12 | 16 | Archivo 600 11.5, Archivo 600 12 |
| `LabelSmall` | Archivo | 400 | 11 | 14 | Archivo 400 11 |
| `LabelSmallBold` | Archivo | 700 | 11 | 14 | Archivo 700 10.5, Archivo 700 11 |
| `LabelSmallMedium` | Archivo | 500 | 11 | 14 | Archivo 500 11 |
| `LabelSmallSemiBold` | Archivo | 600 | 11 | 14 | Archivo 600 11 |
| `CaptionBold` | Archivo | 700 | 10 | 13 | Archivo 700 10 |
| `CaptionMedium` | Archivo | 500 | 10 | 13 | Archivo 500 10 |
| `Number150` | Archivo ExtraCondensed | 800 | 150 | 132 | Archivo 800 150 |
| `Number100` | Archivo ExtraCondensed | 800 | 100 | 95 | Archivo 800 96, Archivo 800 100, Archivo 800 104, Archivo 800 118 |
| `Number92` | Archivo ExtraCondensed | 800 | 92 | 90 | Archivo 800 92 |
| `Number80` | Archivo ExtraCondensed | 800 | 80 | 76 | Archivo 800 76, Archivo 800 78, Archivo 800 80 |
| `Number72` | Archivo ExtraCondensed | 800 | 72 | 72 | Archivo 800 72 |
| `Number60` | Archivo ExtraCondensed | 800 | 60 | 58 | Archivo 800 56, Archivo 800 62 |
| `Number44` | Archivo ExtraCondensed | 800 | 44 | 42 | Archivo 800 40, Archivo 800 44, Archivo 800 46 |
| `Number30` | Archivo ExtraCondensed | 800 | 30 | 30 | Archivo 800 30 |
| `Number26` | Archivo ExtraCondensed | 800 | 26 | 28 | Archivo 800 24, Archivo 800 26 |
| `Number23` | Archivo ExtraCondensed | 800 | 23 | 24 | Archivo 800 23 |
| `Number20` | Archivo ExtraCondensed | 800 | 20 | 22 | Archivo 400 19, Archivo 800 20, Archivo 800 21 |
| `Number16` | Archivo ExtraCondensed | 800 | 16 | 18 | Archivo 800 15, Archivo 800 16, Archivo 400 17 |
| `Number14` | Archivo ExtraCondensed | 400 | 14 | 16 | Archivo 400 13, Archivo 800 13.4, Archivo 400 14, Archivo 700 14 |
| `Number12` | Archivo ExtraCondensed | 800 | 12 | 14 | Archivo 700 11, Archivo 800 11.8 |
| (không có) | font hệ thống | | | | Chỉ ở bản vẽ thông báo, widget của máy |
<!-- /auto -->

## Component dùng chung

Tên trong bản vẽ (cột 1) là giá trị `data-c` trong mục "Bố cục". Tên composable theo `.claude/rules/compose-ui.md` và các component đã có của Aodamn (tech-design mục 16: port từ `presentation/components/` của Aodamn); component mới của app đặt tên `AppXxx` theo cùng quy ước. API chi tiết, trạng thái và test: [`shared-designsystem.md`](shared-designsystem.md). Component chỉ một feature dùng thì nằm trong feature đó (`screens/<màn>/components/`).

| Bản vẽ | Composable | Gốc | Module |
|---|---|---|---|
| `Glass` | `AppGlass` | Mới (kính, Haze) | designsystem |
| `Button/Primary` | `AppPrimaryButton` | Aodamn | designsystem |
| `Button/Secondary` | `AppSecondaryButton` | Mới, cùng khung `AppButtonBox` của Aodamn | designsystem |
| `Button/Text` | `AppTextButton` | Aodamn | designsystem |
| Nút xoá trong xác nhận | `AppDangerButton` | Aodamn | designsystem |
| `IconButton` | `AppIconButton` | Mới | designsystem |
| `TopBar` | `AppTopBar` | Aodamn | designsystem |
| `BottomNav/<tab>` | `AppBottomBar` | Mới (thanh tab nổi của `MainNavDisplay`) | designsystem |
| `Chip/On`, `Chip/Off` | `AppChip` | Mới | designsystem |
| `Switch/*` trong hàng | `AppSwitchRow` (công tắc `AppSwitch`) | Aodamn (`settings/AppSettingsRows.kt`) | designsystem |
| `Row` có giá trị / mũi tên | `AppValueRow` | Aodamn | designsystem |
| `VolumeRow` | `AppSliderRow` | Aodamn | designsystem |
| `Group` | `AppSectionLabel` + khối kính `AppGlass` | Aodamn (`AppSectionLabel`) | designsystem |
| `Choice/*`, hàng radio | `AppOptionRow` | Aodamn | designsystem |
| `Field/Text`, `Field/Select`, `Field/Area` | `AppTextField`, `AppSelectField`, `AppTextArea` | Mới | designsystem |
| `Search` | `AppSearchField` | Mới | designsystem |
| `Wheel` (giờ) | `AppTimeWheel` | Aodamn | designsystem |
| `Wheel` (ngày âm, tháng năm) | `AppDateWheel` | Mới, dùng chung cột bánh xe của `AppTimeWheel` (tech-design mục 13.2) | designsystem |
| `Slider` | `AppSlider` | Aodamn | designsystem |
| `Stepper` | `AppStepper` | Mới | designsystem |
| `Steps` | `AppStepIndicator` | Mới | designsystem |
| `Seal` | `AppSeal` | Mới | designsystem |
| `Badge` | `AppBadge` | Aodamn | designsystem |
| `Stub` | `AppDateStub` | Mới | designsystem |
| `LotusDial` | `AppHourDial` | Mới | designsystem |
| `Portrait/*` | `AppPortraitFrame` | Mới | designsystem |
| `CheckRow` | `AppCheckRow` | Mới | designsystem |
| `Fold` | `AppFoldRow` | Mới | designsystem |
| `GlassTabs` | `AppSegmentedTabs` | Mới | designsystem |
| `Empty` | `AppEmptyState` | Mới, ảnh qua `AppIllustration` của Aodamn | designsystem |
| `Toast` | `AppToastHost`, `AppToast` | Aodamn | designsystem |
| Sheet (lớp phủ đáy) | `AppSheet` | Aodamn (`sheet/AppSheet.kt`) | designsystem |
| Hộp xác nhận | `AppConfirmSheet` | Aodamn (`sheet/AppConfirmSheet.kt`) | designsystem |
| Lottie | `AppLottie` | Aodamn, đổi sang Compottie | designsystem |
| `AppMark` | `AppLogo` | Mới | designsystem |
| `DayLeaf` | `AppDayLeaf` | Mới | designsystem (TodayScreen 2.1–2.3 và ảnh chia sẻ 2.6 của cả TodayScreen lẫn DayDetailScreen: ≥ 2 màn) |
| Lưới tháng (2.4, 3.1, 3.2) | `AppMonthGrid` | Mới (hàm `month_grid` của bản vẽ) | designsystem (`AppDatePickerSheet` 2.4 bản gọn, CalendarScreen 3.1, 3.2 bản thường; quyết định 17) |
| `MemorialCard` | `AppMemorialCard` | Mới | designsystem (CalendarScreen 3.2 và MemorialsScreen 4.1) |
| Sheet chọn ngày âm (4.5) | `AppLunarDateSheet` | Mới, dùng `AppDateWheel` | designsystem (form ngày giỗ 4.4 và form sự kiện 4.8) |
| Sheet nhắc (4.6) | `AppReminderSheet` | Mới | designsystem (4.4, 4.7, 4.8) |
| Sheet chọn ngày (2.4) | `AppDatePickerSheet` | Mới | designsystem (TodayScreen 2.4 và PrayerScreen 5.8 "Đổi ngày") |
| Hướng dẫn thêm widget (1.6, sheet ở 11.1) | `AppWidgetHowTo` | Mới | designsystem (OnboardingScreen và WidgetSettingsScreen) |
| Sheet tiếng chuông (9.3) | `AppSoundPickerSheet` | Mới | designsystem (MeditationSetupScreen 9.1 và MindfulnessBellScreen 9.9) |
| Trang đọc, sheet đọc (5.8, 6.1–6.7) | `AppReaderPage`, `AppReaderSettingsSheet`, `AppReportTypoSheet`, `AppReaderMoreSheet` | Mới | designsystem (PrayerScreen và ReaderScreen) |
| `PracticeCard`, `TieTag` | `PracticeCard`; `TieTag` | Mới | feature:practice; `TieTag` dùng cả Hôm nay và Tu tập nên ở designsystem (`AppTieTag`) |
| `BeadsRing` | `BeadsRing` | Mới | feature:practice |
| `Notification`, `Widget/*` | Không phải composable của app | | Thông báo của máy; widget Glance (androidApp), WidgetKit (iosApp) |

Bấm: mọi phần tử bấm được dùng `Modifier.onClick` của Aodamn (bỏ lần bấm cách lần trước dưới 300 ms, lún còn 95% khi nhấn), gọi với `ripple = false` (motion-spec mục 8: không dùng gợn sóng Material). Nhấn giữ dùng `Modifier.onLongClick`. Hàng công tắc / radio dùng `toggleable` / `selectable` có `Role`.

## Trạng thái chung

Áp dụng cho mọi màn, trừ khi màn ghi khác.

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đang tải | Dữ liệu chưa về sau 300 ms (mở gói nội dung lần đầu, tìm kiếm) | Khung xương: các khối kính rỗng đúng kích thước, vệt sáng chạy chậm 1,2 giây một lượt; không vòng xoay giữa màn (motion-spec mục 8). Dưới 300 ms không hiện gì để khỏi nháy |
| Rỗng | Không có dữ liệu để hiện | `AppEmptyState`: hình, một câu nói vì sao trống, nút làm việc tiếp theo (PRD 6.6) |
| Lỗi đọc dữ liệu | Room / gói nội dung lỗi (hiếm) | Thẻ kính "Chưa mở được nội dung này" + nút "Thử lại"; ghi log cảnh báo; không văng app |
| Không có mạng | App chạy offline (DP3); chỉ cập nhật gói nội dung và (bản 2) tải audio cần mạng | Không có màn "mất mạng" riêng; việc cần mạng báo bằng toast "Chưa có mạng, sẽ thử lại sau" |
| Chữ lớn | Cỡ chữ của máy tới 200% (NFR-04) và mức chữ trong app (1.3) | Chữ xuống dòng, không cắt; thẻ cao theo nội dung; màn cuộn được; thanh tab giữ cao 68, chữ tab tối đa 1 dòng (nhỏ dần tới 11 sp) |
| Giao diện tối | Cài đặt > Hiển thị (10.2) hoặc theo máy | Cùng component, đổi token (mục Token màu) |
| Giảm chuyển động | Cờ của máy hoặc mức trong app | Bản giảm ở motion-spec mục 4, 13.5 |

## Hành vi chung

- Chống bấm hai lần: `Modifier.onClick` bỏ lần bấm cách lần trước dưới 300 ms; Screen chỉ đẩy màn khi màn đích chưa ở đỉnh back stack. Nút lưu tắt trong lúc đang lưu (`isSaving` trong State, rule MVI).
- Quay lại: nút ‹ trên thanh trên và back / cử chỉ của hệ điều hành (user-flow mục "Khác nhau giữa Android và iOS"); sheet đóng bằng vuốt xuống, chạm lớp tối, hoặc back của Android.
- Thông báo nhỏ (`AppToastHost`): sau lưu, xoá, chép, chia sẻ; xoá luôn có "Hoàn tác" trong 4 giây; không chồng hai toast, toast mới thay toast cũ. ViewModel phát `ShowMessage`; thứ bắt buộc phải thấy thì nằm trong State (rule MVI).
- Rung: chỉ theo token `haptic.*` ở motion-spec mục 3; tắt rung chung trong Cài đặt thì không rung.
- Vùng an toàn: nội dung dưới thanh trạng thái và trên thanh tab nổi; thanh tab nổi nằm trên thanh điều hướng (Android) / vạch home (iOS); `WindowInsets` của Compose.
- Bàn phím: màn có ô nhập cuộn để ô đang nhập nằm trên bàn phím; nút Lưu trên thanh trên luôn bấm được.
- Ngày giờ: âm lịch tính theo giờ Việt Nam (UTC+7), hiển thị theo giờ của máy (NFR-09). Định dạng: "Thứ Ba, 8/12/2026"; ngày âm "30/10 âm", "mùng 1 tháng 11", tháng 1 âm là "tháng Giêng", tháng 12 âm là "tháng Chạp"; giờ 24h "18:00".

## Quyết định khi đối chiếu tài liệu (28/11/2026)

| # | Chỗ lệch | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bản vẽ có 3 hộp thoại giữa màn (4.9, 9.7, 10.7); rule `compose-ui.md` quy định hộp xác nhận là `AppConfirmSheet` | Dùng `AppConfirmSheet` (lớp phủ đáy) cho cả ba; vẽ lại 3 màn và đổi tên (`DeleteMemorialConfirmSheet`, `EndMeditationConfirmSheet`, `RestoreConfirmSheet`) | Rule là luật; sheet ở đáy cũng dễ với tay hơn cho người lớn tuổi |
| 2 | motion-spec mục 8 ghi nút lún 97%; `Modifier.onClick` của Aodamn lún 95% và tech-design bảo port giữ nguyên | Dùng 95% của `Modifier.onClick`; sửa motion-spec mục 8 | tech-design mục 16: port giữ nguyên, chỉ đổi nguồn thời gian |
| 3 | Đặc tả màn yêu cầu theo luồng; `CLAUDE.md` yêu cầu spec tính năng ở `docs/features/` | Màn ở `docs/spec/flow-*.md`; logic tính năng, kế hoạch, ca test ở `docs/features/F*.md` theo khung `features/README.md`; hai bên trỏ nhau | Giữ đúng chỗ dev được dặn đọc trước khi code, không chép trùng |
| 4 | tech-design mục 18 còn chờ chốt việc 1 (sáng / tối), 2 (minSdk), 3 (Material3), 4 (AGP), 5 (`internal`), 6 (báo thức chính xác), 9 (package) | Đặc tả theo đề xuất của người viết trong mục 18. Đã chốt đúng các đề xuất đó ngày 28/11/2026 (Khang uỷ quyền Claude chọn phương án tốt nhất; lý do ở tech-design mục 18) | Không đổi tài liệu gốc; không chặn việc viết đặc tả |
| 5 | Ca test chưa ghi chạy ở đâu; skill just-test viết cho app Android một module, ảnh mốc từ Figma | Mỗi ca có cột "Lớp" (`Unit` / `Preview` / `Máy ảo · class` / `Máy ảo · drive` / `Máy thật` / `Kiểm rule`); dùng lại `drive.py`, `ui_compare.py --figma <ảnh bản vẽ>`, `android preview render`; chi tiết ở [`test-plan.md`](test-plan.md) | Dùng lại công cụ đã chạy ở các app khác thay vì dựng quy trình mới |
| 6 | Thư viện test UI chưa có trong version catalog | Khang duyệt thêm (qua workspace-76, 28/11/2026): Compose UI test chạy trên JVM bằng Robolectric 4.18.1, `ui-test` 1.12.2 của Compose Multiplatform cho kịch bản chung, androidx `ui-test-junit4` / `ui-test-manifest` 1.12.1, androidx.test; chỉ ở phạm vi test, không vào bản release ([test-plan](test-plan.md) mục 2) | Tiêu chí "lớp nhanh nhất mà vẫn đúng": hành vi giao diện chạy trên JVM, không lên máy |
| 7 | Lưới tháng: `shared-data` ghi 42 ô; bản vẽ 2.4, 3.1 và widget tháng vẽ đúng số tuần của tháng (tháng 12/2026 là 5 tuần) | Theo bản vẽ: `weeks` (4–6) × 7 ô | Bản vẽ là nguồn của UI (CLAUDE.md "UI làm theo design") |
| 8 | Bản vẽ lưới tháng thiếu dấu "Ngày lễ" (PRD F02) và ô 44 dp dưới vùng chạm 48 dp (NFR-04) | Thêm dấu cờ "Ngày lễ" + mục chú thích; cột lưới 48 dp. Vẽ lại 2.4, 3.1, 3.2 cùng đợt với 4.9, 9.7, 10.7 ([flow-03](flow-03-calendar.md) quyết định 5, 6) | PRD là nguồn yêu cầu, bản vẽ phải theo |
| 9 | Component dùng ở ≥ 2 màn đang để trong feature (`DayLeaf`, `MemorialCard`, sheet 4.5, 4.6) | Đưa về `core:designsystem`: `AppDayLeaf`, `AppMemorialCard`, `AppLunarDateSheet`, `AppReminderSheet` ([shared-architecture](shared-architecture.md) quyết định 4) | Rule `presentation-mvi.md`: dùng ≥ 2 màn thì đưa về `core:designsystem` |
| 10 | Trả kết quả giữa màn (ảnh vừa cắt, xoá kèm Hoàn tác) chưa có cách | `ResultEventBus` của Navigation 3 1.2.0, một bus cho cả hai `NavDisplay` ([shared-architecture](shared-architecture.md) mục 2.4) | API của thư viện đã pin, có trong `commonMain`; không tự viết bus |
| 11 | Review cuối chạy cả perf, ANR theo diff; `CLAUDE.md` của dự án chỉ ghi `/code-review` cho logic, `/simplify` cho thay đổi đáng kể | Khang chỉnh (qua workspace-93, 28/11/2026): `/code-review` + `/simplify` mặc định cho mọi bước có code; perf (`jetpack-compose-performance`), ANR (`anr-audit-and-fix`) tuỳ chọn, chỉ khi diff đụng phần liên quan. Đã sửa [test-plan](test-plan.md) mục 9 và cột "Review cuối" của mọi `features/*.md` | Không chạy review không liên quan tới diff. Bảng trong `CLAUDE.md` của dự án đã sửa khớp (Khang duyệt 28/11/2026) |
| 12 | Việc cần Xcode / iOS | Tạm hoãn (Khang, qua workspace-bc, 28/11/2026); các lớp iOS vẫn ghi trong bảng test, chưa chạy ([test-plan](test-plan.md) mục 4) | Máy dựng tài liệu không có Xcode |
| 13 | Rule UI (`.claude/rules/compose-ui.md`) chưa theo best practice mới của skill `jetpack-compose-performance` (bản 18/11/2026) | Khang duyệt áp hết theo skill (qua workspace-37, 28/11/2026). Tech-design và spec đã sửa (quyết định 14, 15). Bản sửa `.claude/rules/compose-ui.md`, `presentation-mvi.md`, bảng review trong `CLAUDE.md` của dự án và `tools/check-rules.sh` soạn sẵn ở [`plans/rules-patch/`](../../plans/rules-patch/changes.diff); **đã chép vào** sau khi Khang bấm duyệt trực tiếp (28/11/2026). Rule UI đã đồng bộ theo skill (lý do, nguồn: [`plans/compose-ui-rules-sync.md`](../../plans/compose-ui-rules-sync.md)) | File chỉ dẫn cho agent (`CLAUDE.md`, `.claude/rules/`) chỉ sửa khi Khang duyệt trực tiếp |
| 14 | State `@Immutable` + `ImmutableList` (tech-design mục 5, theo Aodamn) | Bỏ: State / UiModel là `data class` thường, danh sách là `List`, không `@Immutable` / `@Stable` (Khang duyệt qua workspace-37). Đã sửa tech-design mục 2, 5 và mọi khối State / UiModel trong `features/*.md`, `shared-common-ui.md`, `shared-designsystem.md`. `gradle/libs.versions.toml` còn khai `kotlinx-collections-immutable`: bỏ lúc dựng Gradle | Strong skipping so tham số không ổn định bằng `===`; `@Immutable` / `ImmutableList` buộc so `.equals()` từng phần tử (skill `jetpack-compose-performance` mục 1, `references/state-and-stability.md` mục 4) |
| 15 | `LazyColumn` cho màn ít khối (2.1, 3.1) | `LazyColumn` chỉ cho danh sách dài, không giới hạn hoặc theo dữ liệu: 3.7, 4.1, 5.1, 5.5, màn đọc (5.8, 6.1, 12.x); mọi item có `key` kiểu nguyên thuỷ + `contentType`. Màn còn lại (vài khối; danh sách khoảng 10 mục trở xuống hoặc giới hạn theo gói nội dung như 5.4, 5.7, 8.2, 8.4, 10.4) dùng `Column` + `verticalScroll`. Đã sửa 2.1, 3.1 và ghi `key` / `contentType` cho 3.7, 4.1, 6.1 | Skill `jetpack-compose-performance` mục 3 ("Small & Bounded Lists", "Mandatory `contentType` and Primitive `key`") |
| 16 | M0 của kế hoạch code: 10 câu ở `plans/build-plan.md` mục 10 | Khang uỷ quyền Claude chọn phương án tốt nhất (28/11/2026): chốt theo đề xuất; riêng commit thì chờ Khang yêu cầu; Android làm trọn trước, code iOS viết sau rồi build khi có Mac (Khang trả lời sau về Mac, người review Swift) | Kế hoạch: [`plans/build-plan.md`](../../plans/build-plan.md); quyết định kỹ thuật ghi ở tech-design mục 18 |
| 17 | Lưới tháng ở 2.4 và 3.1, 3.2: bản vẽ dùng chung hàm `month_grid`, spec để lưới trong `feature:calendar` | `AppMonthGrid` ở `core:designsystem`, bản thường (3.1) và bản gọn (2.4); sửa ghi chú 2.4 (số tuần theo tháng, cột 48, ô 44 × 50, số âm `LabelSmallMedium`) | Rule `presentation-mvi.md`: dùng ≥ 2 màn thì đưa về designsystem |
| 18 | Koin cho UseCase: tech-design mục 7 muốn mỗi module một Koin module; rule cấm Koin trong `core:domain` | `domainModule` ở `shared`; `core:calendar` không có Koin module (`LunarCalendar` là `object`; từ 01/12/2026 là package `calendar` của `core:domain`) | Rule là luật; composition root là `shared` (tech-design mục 18 việc 12) |
| 19 | F04 ghi lịch nhắc dùng báo thức chính xác | Sửa theo tech-design mục 10, shared-platform mục 2: nhắc dùng báo thức không chính xác, chỉ chuông dùng chính xác | Tech-design là nguồn kiến trúc |
| 20 | `VnFormat` (`core:common`) có hàm nhận `LunarDate`, `CanChi`, `SolarTerm` của `core:calendar`, trong khi `core:calendar` phụ thuộc `core:common` | Định dạng ngày dương, số, ngày / tháng âm dạng số ở `core:common` (hàm âm nhận `Int` / `Boolean`); tên can chi, tiết khí, giờ, `lunarFull` ở `core:calendar` (`CalendarNames.kt`; từ 01/12/2026 là package `calendar` của `core:domain`) | Không được vòng phụ thuộc; rule `compose-ui.md` chỉ buộc định dạng ngày / số ở `core:common` |

## Chuỗi

- Bản 1 chỉ tiếng Việt (PRD NFR-08); mọi chữ ở `composeResources/values/strings.xml`, không viết cứng trong code (`.claude/rules/conventions.md`).
- Key gợi ý dạng `<màn>_<ý nghĩa>` do công cụ sinh, dev được đổi tên cho gọn nhưng giữ tiền tố màn. Chữ có số dùng tham số (`%1$d`), không ghép chuỗi.
- Kiểm chữ dài: cỡ chữ 200% và chuỗi dài nhất của dữ liệu thật (tên người đã khuất 40 ký tự, tên văn khấn 60 ký tự).
- Bảng "Chuỗi (tự trích)" liệt kê mọi chữ trên bản vẽ, gồm cả dữ liệu mẫu (tên người, tên bài, tên dịp, sắm lễ, câu mỗi ngày). Chữ nào đến từ dữ liệu hay gói nội dung thì mục "Dữ liệu" của màn đã nói; những chữ đó không đưa vào `strings.xml`. Lời khấn, đoạn kinh, mục lục bài đã được lọc khỏi bảng chuỗi và ghi "nội dung từ gói (chữ mẫu)" ở mục bố cục (chữ thiêng chỉ lấy từ gói nội dung đã duyệt, `CLAUDE.md`).
- Bảng của sheet, hộp thoại có cả chữ của màn vẽ phía dưới lớp phủ; key của những chữ đó lấy theo màn gốc. Chữ cùng mẫu chỉ ghi một dòng (`{n}` là số lấy từ dữ liệu; số dính chữ như "MP3", "T2" là chữ cố định).

## Đo lường

Theo [PRD mục 13](../prd.md); không gửi tên người, ghi chú, thông tin tín chủ, chữ gõ trong ô tìm. Event không có trong PRD ghi "đề xuất", chưa gửi cho tới khi Khang chốt.

## Công cụ

- Pipeline bản vẽ: chạy trong `~/reskin` sau `source ~/reskin/env.sh` (cài đặt: [`HANDOFF.md`](../../HANDOFF.md) mục 4). Thứ tự:
  1. Sửa code bản vẽ ở `figma-reskin/x-spiritual/` (`lib.py`, `screens_*.py`, `app.json`).
  2. Ảnh từng module đã sửa: `python3 figma-reskin/x-spiritual/preview.py screens_<module>` (ra `_preview/screens_<module>/`).
  3. Bộ bàn giao: `python3 .claude/skills/app-reskin/scripts/build_handoff.py figma-reskin/x-spiritual` (ra `x-spiritual/1 - Dev Handoff/`).
  4. Chép `1 - Dev Handoff/flow.json` sang `~/Documents/HoaDang/docs/design/flow.json`, ảnh trong `1 - Dev Handoff/1 - Screens Reskin/` sang `docs/design/screens/` (giữ tên tệp).
  5. Sơ đồ luồng: `python3 .claude/skills/app-reskin/scripts/flow_map.py figma-reskin/x-spiritual ~/Documents/HoaDang/docs/design/user-flow` (ra `flow-NN.png`, `flow-overview.png`, `_thumbs/`).
  6. Phần tự trích của spec: `python3 figma-reskin/x-spiritual/spec_build.py ~/Documents/HoaDang/docs` (thêm `--fresh` để dựng lại mọi màn).
  7. Canvas: `python3 figma-reskin/x-spiritual/gen.py <thư mục canvas>`, rồi publish (`HANDOFF.md` mục 6).
- Kiểm tương phản: `python3 .claude/skills/app-reskin/scripts/contrast_audit.py figma-reskin/x-spiritual <thư mục ra> <module,module…>`; bản tối đặt `XS_THEME=lich-bloc-dark` trước lệnh.
- iOS: máy dựng tài liệu này không có Xcode, nên phần iOS chưa build được ở đây; cần một máy Mac có Xcode (`compileKotlinIosSimulatorArm64`).
- Test: lớp kiểm, lệnh, báo cáo, review cuối ở [`test-plan.md`](test-plan.md).
- Skill Android dùng được cho KMP / CMP (source set, giới hạn, cách tương đương cho iOS): [`skills-kmp-cmp.md`](skills-kmp-cmp.md).

## Tiến độ

| Luồng | Đặc tả màn | Spec tính năng | Kế hoạch | Code | Test |
|---|---|---|---|---|---|
| 1. Lần đầu mở app | [Xong](flow-01-onboarding.md) | [PRD 6.3](../features/P6-3-lan-dau-mo-app.md) | Trong P6-3 (có cột review cuối) | Chưa | 9 ca, có lớp kiểm |
| 2. Hôm nay | [Xong](flow-02-today.md) | [F01](../features/F01-hom-nay.md) | Trong F01 (có cột review cuối) | Chưa | 19 ca trong F01, có lớp kiểm |
| 3. Lịch tháng, đổi ngày | [Xong](flow-03-calendar.md) | [F02](../features/F02-lich-thang-doi-ngay.md) | Trong F02 (có cột review cuối) | Chưa | 21 ca trong F02, có lớp kiểm |
| 4. Ngày giỗ, sự kiện | [Xong](flow-04-memorials.md) | [F04](../features/F04-nhac-gio.md) | Trong F04 (có cột review cuối) | Chưa | 22 ca trong F04, có lớp kiểm |
| 5. Lễ Việt, văn khấn | [Xong](flow-05-rites.md) | [F06](../features/F06-le-viet-theo-dip.md), [F07](../features/F07-van-khan.md) | Trong F06, F07 (có cột review cuối) | Chưa | 10 ca F06, 14 ca F07, có lớp kiểm |
| 6. Màn đọc | [Xong](flow-06-reader.md) | [F08](../features/F08-man-doc.md) | Trong F08 (có cột review cuối) | Chưa | 10 ca F08, có lớp kiểm |
| 7. Gõ mõ, chuỗi hạt | [Xong](flow-07-practice.md) | [F09](../features/F09-go-mo-chuoi-hat.md) | Trong F09 (có cột review cuối) | Chưa | 18 ca F09, có lớp kiểm |
| 8. Tủ kinh | [Xong](flow-08-sutras.md) | [F10](../features/F10-tu-kinh.md) | Trong F10 (có cột review cuối) | Chưa | 9 ca F10, có lớp kiểm |
| 9. Thiền, chuông chánh niệm | [Xong](flow-09-meditation.md) | [F11](../features/F11-thien-chuong.md) | Trong F11 (có cột review cuối) | Chưa | 14 ca F11, có lớp kiểm |
| 10. Cài đặt, dữ liệu | [Xong](flow-10-settings.md) | [F12](../features/F12-cai-dat-du-lieu.md) | Trong F12 (có cột review cuối) | Chưa | 12 ca F12, có lớp kiểm |
| 11. Widget, thông báo | [Xong](flow-11-widgets-notifications.md) | [F03](../features/F03-widget.md), [F05](../features/F05-thong-bao-nhac.md) | Trong F03, F05 (có cột review cuối) | Chưa | 9 ca F03, 8 ca F05, có lớp kiểm |
| 12. Bản 2 (mẫu) | [Xong](flow-12-v2-read-aloud.md) (23 quyết định) | [F28](../features/F28-doc-to-lap-bien.md) | Trong F28 (có cột review cuối) | Bản 2, không vào đợt code bản 1 | 12 ca F28, có lớp kiểm |
| Nền: khung Gradle, `core:*` | [kiến trúc](shared-architecture.md), [âm lịch](shared-calendar.md), [common / ui](shared-common-ui.md), [design system](shared-designsystem.md), [dữ liệu](shared-data.md), [nền tảng](shared-platform.md) | Trong từng tệp | [shared-architecture mục 5](shared-architecture.md) | Chưa | Mục test của từng tệp, có lớp kiểm |
| Kế hoạch thực thi giai đoạn code | [build-plan.md](../../plans/build-plan.md), đã duyệt 28/11/2026: mốc M0–M8 và M-iOS, hai làn song song theo module, Android trước, iOS khi có Mac có Xcode, phân vai Kiro / Claude | | | Chưa | |
| Kế hoạch test, review cuối, iOS | [test-plan.md](test-plan.md): lớp nhanh nhất mà vẫn đúng (`UI JVM` bằng Robolectric), thư viện test có bản, review cuối (`/code-review` + `/simplify` mặc định; perf, ANR tuỳ chọn theo diff), cách test iOS (đang tạm hoãn), bảng parity Android / iOS | | | | Cột "Lớp" mọi bảng test đã theo tiêu chí này |
