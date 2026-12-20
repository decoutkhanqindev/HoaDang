# Bản v2: component cũ → mới

Mọi component giữ tên, tham số và vị trí cũ (diff nhỏ, khớp `data-c` của bản vẽ: bản vẽ v2 vẫn gọi thẻ là `Glass`). Cột "Thay đổi" chỉ ghi phần khác bản 14; số đo, màu ở [`tokens.md`](tokens.md). Bố cục từng màn (toạ độ, kiểu chữ, token) ở phần "(tự trích)" của `docs/spec/flow-*.md`, đã dựng lại từ bản vẽ v2.

Ký hiệu: **API** = đổi chữ ký hàm; **Mới** = component / modifier mới; **Bỏ** = xoá khi không còn nơi dùng.

## 1. Nền, theme (`core:designsystem`, `core:ui`)

| Bản 14 | Bản v2 | Ghi chú cho người code |
|---|---|---|
| `Theme(isDark, …)` + `LightAppColors` / `DarkAppColors` | **API**: bỏ `isDark`; chỉ `LightAppColors` theo [`tokens.md`](tokens.md) mục 7 | `colorScheme` Material dựng từ `lightColorScheme()`. Mọi preview `Theme(isDark = true)` / `AppPreviewBox(isDark = true)` / `AppSheetPreviewBox(isDark = true)` xoá; giữ preview sáng và preview cỡ chữ lớn |
| `AppFonts(archivo, archivoExtraCondensed)` | `AppFonts(lora)`; `Number*` dùng Lora 700 | Mục 6 của `tokens.md` |
| `LotusBackdrop(spot, scrollY, bloom)` + `LotusSpot`, `LotusBackdropState`, `LotusLayer` (hai hoa sen trôi giữa màn) | **Mới** `AppPaperBackdrop(modifier, veil)` ở `core:designsystem` (cùng `AppPaperBackdropState` giữ ảnh đã giải mã, cấp qua `LocalPaperBackdrop` khai ở `Theme.kt`, nạp ở `App()`; để `AppShareCard` dùng chung ảnh): vẽ tranh `background.webp` phủ theo cửa sổ (cover, căn giữa trên), luôn đứng yên theo cửa sổ kể cả khi màn đang trượt vào / ra (vẽ ở toạ độ gốc cửa sổ: trừ `positionInRoot()` như `LotusBackdropNode` đang làm), không cuộn theo nội dung. Vẫn là nguồn làm mờ (`appBlurSource()`), vẫn vẽ `ground` trước | **Bỏ** `LotusBackdrop`, `LotusSpot`, `LotusBackdropState`, `LocalLotusBackdropState`, `ill_lotus_red`, `ill_lotus_blue`. 36 màn đổi lời gọi sang `AppPaperBackdrop()`. Tranh giải mã một lần ngoài luồng chính (assets.md mục 1) |
| `NightBackdrop` / `AppNightBackdrop` (thiền 9.4–9.8) | `AppPaperBackdrop(veil = …)`: lớp giấy `#F3E8D2` @0,42 phủ toàn màn | **Bỏ** `AppNightBackdrop`, `NightBackdrop` khi hết nơi dùng. `SystemBarsManager.setDarkBackground("meditation", …)` của 4 màn thiền đổi thành nền sáng (bỏ lời gọi) |
| `ReaderBackdrop(background)` (5.8, 6.x) | `AppPaperBackdrop()` ở cả ba nền; trang đọc tự mang màu nền (tokens 4.6) | Thanh trạng thái luôn chữ tối (tranh sáng): màn đọc không gọi `setDarkBackground("reader", true)` nữa |
| Màn canh ảnh 4.11 nền đêm | `AppPaperBackdrop(veil = Ink0E1217Alpha95)`: lớp mực `#0E1217` @0,95 (tokens 4.7) | Giữ thanh trạng thái chữ sáng (`setDarkBackground("portraitCrop", true)` như cũ) |
| `App()`: `isDark` theo `display.themeMode`, `setDarkBackground("theme", isDark)` | Luôn sáng; bỏ `setDarkBackground("theme", …)` | Trường `themeMode` bỏ khỏi domain `DisplaySettings` và presentation; `DisplayPrefs.themeMode` (DataStore) giữ để không đổi định dạng JSON đã lưu / bản sao lưu (README "Quyết định" Q4) |

## 2. Chất liệu và component đơn

| Bản vẽ | Composable | Thay đổi |
|---|---|---|
| `Glass` | `AppGlass`, `Modifier.appGlass` | Thẻ giấy: nền dọc `paperTop` → `paperBottom` (0,82; tham số độ đục ≥ 0,75 dùng 0,94), lớp pha màu `tint` @0,14 → @0,06, viền 1 dp `#C09423` @0,34, bóng ấm 2 lớp, sáng mép trắng @0,7, làm mờ 14 dp. Bỏ lớp `glassSheen` |
| (mới) khung vàng | **Mới** `Modifier.appGoldRim(shape, width)` | Viền kim loại `METAL_RIM` (tokens mục 2). Dùng cho nút chính, chọn, công tắc bật, nút chọn bật, núm trượt, huy hiệu, tờ lịch, vòng chuẩn bị thiền, nút tạm dừng |
| (mới) thẻ khung vàng | Tham số / biến thể của `appGlass` (gợi ý `isFramed`) | Giấy 0,86 + `appGoldRim(1.5.dp)` + bóng `0 10 26` @0,14. Dùng ở `AppDayLeaf`, 9.4 |
| `Medal` | **Mới** `AppMedal(icon, modifier, size = 32.dp)` | Tròn men ngọc xuyên tâm, viền kim loại 1,5 dp, icon nét `goldLight` cỡ 0,53 × size (17 dp ở 32). Dùng làm icon đầu hàng cho icon nét (Phosphor) |
| Icon màu `hd-*` | `Image(painterResource(Res.drawable.hd_<tên>), null, Modifier.size(n))`, không tô màu | Chỉ từ 20 dp trở lên. Dưới 20 dp dùng `ic_hd_*` (nét) có tô. Thanh trên (`AppIconButton`) luôn dùng icon nét |
| `Button/Primary` | `AppPrimaryButton` | Nền `GOLD_GRAD`, `appGoldRim(1.5)`, bo 16 (bản 14: 18), bóng `#2F5537` @0,28, sáng mép `#FFF0BE` @0,45 |
| `Button/Secondary` | `AppSecondaryButton` | Giấy `#FCF8EE` @0,78, viền 1,5 dp `#C09423` @0,6, chữ `primaryDeep`, bo 16 |
| `Button/Text` | `AppTextButton` | **API**: thêm `hasHalo: Boolean = false`; `true` khi nút nằm thẳng trên tranh (tokens mục 5) |
| `Button/Danger` | `AppDangerButton` | Bo 16 |
| `IconButton` | `AppIconButton` | Không đổi (icon nét, màu theo token mới) |
| `TopBar` | `AppTopBar` | Tiêu đề có quầng chữ; dải khi cuộn dùng màu `bar_band` (tokens mục 3) |
| `BottomNav/<tab>` | `AppBottomBar`, `AppBottomBarItem` | Dải `bar_band`; ô chọn `appGlassPick` (kem + viền kim loại 1,2), bo 18, lề ngang 3; icon màu `hd_*`: tab chọn 32 dp, tab khác 26 dp (đổi cỡ bằng hoạt ảnh `motion.quick`, mức Giảm đổi ngay); cách chữ 2 dp; chữ chọn `primaryDeep` 700, khác `textMuted` 500. Bỏ tô màu icon. `AppBottomBarItem.icon` nhận icon màu |
| `Chip/On`, `Chip/Off` | `AppChip`, `AppChipFace`, `AppLinkChip` | Bật: `appGlassPick` men ngọc, bo 14, chữ `primaryDeep` 700. Tắt: giấy, chữ `textBody` 500. Chip pha đỏ ("Nghỉ lễ"): chọn sen |
| `Switch/*` | `AppSwitch`, `AppSwitchRow` | Tokens 4.2 |
| `Choice/*` | `AppOptionRow`, `AppRadio` | Bật: `appGlassPick` men ngọc bo 18, tiêu đề `primaryDeep`; icon đầu 26: icon màu nếu là `hd_*`, còn lại nét `primaryMain` (bật) / `textMuted` (tắt). Radio theo tokens 4.2 |
| `CheckRow` | `AppCheckRow` | Ô trống viền vàng 1,5 dp @0,55; đã đánh dấu giữ triện sen |
| `Fold` | `AppFoldRow` | Đường kẻ `divider` mới |
| `Row` | `AppRow`, `AppValueRow`, `AppSwitchRow`, `AppAddRow` | **API**: icon đầu hàng theo luật của bản vẽ: `icon` (icon nét) vẽ trong `AppMedal` 32; thêm `colorIcon: DrawableResource?` cho icon màu `hd_*` vẽ 32 không tô; thêm `iconTint: Color?` cho trường hợp icon nét 24 tô màu riêng (chỉ "Gỡ ảnh" 4.12, `accentRedDeep`). Đường kẻ `divider` mới |
| `Group` | `AppSectionLabel` + `AppGlass` | Nhãn: Lora 700 12, giãn 0,08 em, `goldText`, quầng chữ |
| `GlassTabs` | `AppSegmentedTabs` | Khung giấy bo 20; ô chọn `appGlassPick` kem bo 16; chữ chọn `primaryDeep` 700, khác `textMuted` 500 (15,5) |
| `Field/Text`, `Field/Select`, `Field/Area` | `AppTextField`, `AppSelectField`, `AppTextArea`, `AppFieldFrame` | Giấy bo 14; nhãn `textMuted` 600 13; lỗi viền 1,5 dp `statusDanger` @0,9 |
| `Search` | `AppSearchField`, `AppSearchStub` | Giấy bo 26, icon kính lúp `primaryMain` |
| `Stepper` | `AppStepper` | Giấy bo 16 |
| `Wheel` | `AppTimeWheel`, `AppDateWheel`, `AppWheelColumn` | Dải chọn giữa là `appGlassPick` kem bo 14 |
| `Slider`, `VolumeRow` | `AppSlider`, `AppSliderRow` | Tokens 4.2 |
| `Steps` | `AppStepIndicator` | Tokens 4.2; chữ "Bước i/n" có quầng |
| `Badge` | `AppBadge` | Giấy pha màu (tint) bo 10 |
| `Seal` | `AppSeal` | Giữ cấu trúc; màu theo token mới (sen / men ngọc) |
| `Toast` | `AppToastHost`, `AppToast` | Lớp phủ giấy 0,94 bo 18; chữ hành động `primaryMain` |
| Sheet | `AppSheet`, `AppSheetHeader`, `AppConfirmSheet`, `AppInputSheet` | Lớp phủ giấy 0,94 bo trên 28; thanh kéo `#C09423` @0,45; lớp tối `#2A2618` @0,35 làm mờ 3 dp |
| `Empty` | `AppEmptyState`, `AppIllustration` | 4.2: khung ảnh thờ mặc định (đèn hoa sen màu) + triện "+"; 5.6: kính lúp 44 `primaryMain`. **Bỏ** dùng `ill_lotus_*` trong preview |
| `Stub` | `AppDateStub` | Giấy bo 16; đường xé nét đứt 1,5 dp `#C09423` @0,5 |

## 3. Component ghép

| Bản vẽ | Composable | Thay đổi |
|---|---|---|
| `DayLeaf` | `AppDayLeaf`, `AppMiniLeaf` | Tokens 4.4: khung vàng, dải `GOLD_GRAD` cao 40 viền dưới `#D9B24A`, hai đinh tán vàng thay hai lỗ ghim, lỗ xé 4 dp, nhãn `goldText`, giá trị 600. `AppMiniLeaf` (tờ lịch nhỏ ở 1.3, 1.6, xem trước widget) theo cùng chất liệu |
| Lưới tháng | `AppMonthGrid`, `AppMonthGridCell`, `AppMonthGridLegend` | Hàng thứ: Lora 700 (bản vẽ: cỡ cũ trừ 1,5); ngày chọn `appGlassPick` men ngọc; chủ nhật, ngày âm đặc biệt `accentRed` mới |
| `LotusDial` | `AppHourDial` | Tokens 4.3 |
| `MemorialCard` | `AppMemorialCard` | Giấy; khung ảnh thờ mới |
| `Portrait/*` | `AppPortraitFrame` | Thanh treo trên khung: `METAL_RIM` (bản 14: chuyển màu xanh); ảnh mặc định khi chưa có ảnh: nền dọc `#F1E8D0` → `#FBF7EC`, icon màu `hd_lantern` rộng 0,86 × khung, sát đáy cách 6 %. **Bỏ** `ill_portrait_lantern` |
| `AppMark` | `AppLogo` | Icon app mới (assets.md mục 3): vẽ từ `ill_app_mark.xml` (vector xuất từ icon app, cắt vuông), bo 24 %, bóng `#3C3014` @0,22, không viền (theo bản vẽ 1.1, 10.9). **Bỏ** `ill_lotus_lamp` |
| Khung ảnh chia sẻ (2.6, 2.7) | `AppShareCard`, `AppShareSheet` | Nền khung là tranh (cover) thay hai hoa sen SVG; bóng `#5C4A1E` @0,18; viền trong 1 dp `#C09423` @0,4. Ảnh xuất ra (PNG) cũng có tranh |
| `TieTag` | `AppTieTag` (2.1 "Tu tập hôm nay") | Bỏ dải đỏ và lỗ xỏ dây ở đỉnh; đệm trên 12, dưới 10; icon màu 40 dp; bo 16; chữ 700 15 `textPrimary` |
| `PracticeCard` (7.1) | `PracticeCard` (feature:practice) | Bỏ dải đỏ và lỗ; icon màu 52 dp; đệm 14; bo 18. Thẻ rộng (span 2): xếp ngang, icon trái, chữ phải, cách 14. Chuỗi hạt dùng icon `hd_mala` (bản 14 vẽ riêng) |
| `BeadsRing` | Vòng 108 chấm ở `InstrumentContent` | Tokens 4.5 |
| Mõ gỗ (7.2, 7.3, 7.6) | Hình pháp khí ở `InstrumentContent` | Vẽ mõ gỗ theo bản vẽ (`flows.md` luồng 7) bằng `drawWithCache` thay icon phóng to; chuông, khánh dùng icon màu lớn |
| Hạt chuỗi (7.7–7.9) | `MalaContent` | Tokens 4.5 |
| Nhang (9.4–9.6) | `AppIncense` | Khói, vạch tàn theo tokens 4.7; đầu than giữ `nightEmber` |
| Trang đọc | `AppReaderPage`, `AppReaderBackground`, `AppReaderSettingsSheet`, `AppReaderMoreSheet`, `AppReportTypoSheet`, `AppReaderResumeCard`, `AppReaderStatus` | Tokens 4.6; ô mẫu nền Sáng / Ngà / Tối đổi màu |
| Sheet ngày âm, nhắc, giờ, chuông | `AppLunarDateSheet`, `AppReminderSheet`, `AppTimeSheet`, `AppSoundPickerSheet`, `AppDatePickerSheet` | Chỉ đổi theo chất liệu mới |
| Bảng chọn ngày (2.4, 5.8) | `DatePickerSheet` (chép ở `feature:today` và `feature:prayer`) | **Chuyển** về một bản ở `core:ui` (README Q7) |
| Widget, xem trước widget | `AppWidgetFace` (`AppWidgetDaySmall`, `AppWidgetDayWide`, `AppWidgetCountdown`, `AppWidgetMonth`), `AppWidgetFaceColors`, `AppWidgetHowTo` | Dải đầu `GOLD_HI` → `GOLD`; nền Đặc `#FCF8EE`; nền Kính giấy 0,9; nền Tối giữ `rgba(13, 21, 36, 0.62)` (Khang đồng ý giữ, 19/12/2026); số Lora |
| `Notification` | Không phải composable | Icon nhỏ Android đổi theo icon app mới (assets.md mục 3) |

## 4. Màn có đổi riêng (ngoài theme)

Chi tiết theo luồng ở [`flows.md`](flows.md). Tóm tắt:

- 1.1 Màn chờ, 10.9 Giới thiệu, khung chia sẻ, thông báo mẫu: dấu app mới.
- 2.1 thẻ "Tu tập hôm nay": icon màu 40, bỏ dải đỏ.
- 4.11 Canh ảnh: nền tranh phủ mực 0,95 (tokens 4.7).
- 5.4 nhóm "Tết": icon `hd_tray` (bản 14: `sparkle`).
- 5.8, 6.x: trang đọc trên tranh, ba nền mới.
- 7.1: thẻ tu tập mới, icon chuỗi hạt `hd_mala`.
- 9.4–9.8: thiền bản sáng.
- 10.1: dòng "Hiển thị" chỉ ghi cỡ chữ; icon "Thông báo" `hd_bell`, "Widget" `hd_today`, "Nội dung" `hd_sutra` (icon màu 32).
- 10.2: bỏ nhóm "GIAO DIỆN" (Sáng / Tối / Theo máy).
