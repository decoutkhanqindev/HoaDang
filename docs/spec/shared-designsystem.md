# `core:designsystem`: theme, component, chuyển động

Tài liệu "sẵn sàng để code", chưa hiện thực. Bám rule [`compose-ui.md`](../../.claude/rules/compose-ui.md), tech-design mục 13, [`design/motion-spec.md`](../design/motion-spec.md), [`design/assets.md`](../design/assets.md), và theme / component của Aodamn (tech-design mục 16).

## 1. Theme (`theme/`, đúng 4 file, toàn `val` cấp file)

### 1.1 `Colors.kt`

Tên theo cách của Aodamn: màu gốc đặt theo sắc + mã (vd `Jade4A7550`), biến thể độ trong là `<Màu>Alpha<NN>`; không `.copy(alpha = …)` ngoài file này (rule `compose-ui.md`).

Bản v2 "sen giấy dó" (Khang duyệt 19/12/2026): chỉ một bộ màu `LightAppColors`, bỏ giao diện tối và `DarkAppColors` (trước đó sáng / tối, tech-design mục 18 việc 1, 28/11/2026). Trang đọc nền Tối (6.4) và thẻ tín chủ trên trang đó dùng `ReaderDarkAppColors`. Bảng đủ (bản 14 → v2, biến bản vẽ, field `AppColors`), viền kim loại, chất liệu thẻ giấy, màu từng component: [`design/revamp-v2/tokens.md`](../design/revamp-v2/tokens.md).

| Vai trò (token, README "Token màu") | Màu v2 |
|---|---|
| `Background/Ground` | `Paper F3E8D2` (nền dưới tranh giấy `paper_backdrop.webp`) |
| `Surface/Glass` | `Paper FCF8EE` |
| `Surface/Line` | `Paper E3D3A6` |
| `Surface/Tint` | `Jade E3EAD6` |
| `Primary/Main` | `Jade 4A7550` |
| `Primary/Light` | `Jade 6E9468` |
| `Primary/Deep` | `Jade 2F5537` |
| `Accent/Red` | `Lotus B4574A` |
| `Accent/Red deep` | `Lotus 9A4236` |
| `Accent/Red tint` | `Lotus F4DED3` |
| `Ink/On primary` | `Cream FBF3DC` |
| `Text/Primary` | `Ink 2A2A1E` |
| `Text/Body` | `Ink 4A4735` |
| `Text/Muted` | `Ink 6B6650` |
| `Text/Faint` (chỉ icon mũi tên, đường kẻ) | `Ink 9C967B` |
| `Status/Danger` | `Red A63A2C` |
| `Reader/Paper` | `Paper FBF6EA` (3 nền trang đọc: tokens.md mục 4.6) |
| `Gold/Light`, `Gold/Main`, `Gold/Mid`, `Gold/Deep`, `Gold/Text` | `F6DD79`, `D9B24A`, `C09423`, `906D16`, `7A5C12` (viền kim loại 155°: `F6DD79` 0, `C09423` 0,38, `EFD06E` 0,58, `906D16` 1) |
| `Night/Ember` | `E89A55` (đốm than đầu nén nhang) |

Biến thể độ trong theo tokens.md mục 3, 4: thẻ giấy `PaperF9F3E4Alpha82` (lớp phủ `…Alpha94`), viền `GoldC09423Alpha34`, lớp sáng `WhiteAlpha55`; lớp tối `Scrim2A2618Alpha35` (sheet), `Scrim2A2618Alpha12` (chuyển màn), `Ink1C1E16Alpha84` (canh ảnh 4.11); quầng chữ trên tranh `PaperFAF4E6Alpha95`. Thêm biến thể khác thì thêm `val` vào file này.

### 1.2 `Typography.kt`

- Font TTF tĩnh từng độ đậm, đủ dấu tiếng Việt, ở `composeResources/font/` (rule `compose-ui.md`): một font Lora cho toàn app (bản v2, Khang duyệt 19/12/2026; trước đó Archivo, chốt 30/11/2026), Lora 400, 500, 600, 700 cho chữ, số lịch và bộ đếm dùng Lora 700. Giấy phép SIL Open Font License, tệp giấy phép và nguồn tải ở `tools/fonts/`.
- `AppFonts(lora)` trong `Typography.kt`, khai `FontFamily(Font(...))` như Aodamn.
- Kiểu chữ: bảng "Kiểu chữ" trong [README](README.md) (gom 115 tổ hợp của bản vẽ còn 56 kiểu theo vai trò, chênh không quá 1 sp với chữ, không quá 8% với số lớn). Mỗi kiểu là một `val XxxYyy = TextStyle(fontFamily, fontWeight, fontSize = N.sp, lineHeight = M.sp)`; số (`Number*`) là Lora 700.
- Chữ hoa giãn (nhãn nhóm, thứ trên tờ lịch) là kiểu của component (`AppSectionLabel`, `DayLeaf`): Lora 700 12 / 16 + `letterSpacing = 0.08.em` + chữ hoa, màu `Gold/Text` (`val Eyebrow`).
- Chữ nằm thẳng trên tranh nền có quầng sáng: `TextStyle.withHalo()` (một `Shadow` 8 dp `#FAF4E6` @0,95, README revamp-v2 Q6).
- `sp` theo cỡ chữ hệ thống, không khoá (rule); mức cỡ chữ trong app (1.3, 10.2) nhân thêm qua `LocalDensity` của `Theme` (gợi ý của người viết: `fontScale` nhân 1,0 / 1,15 / 1,3).

### 1.3 `Shapes.kt`

Theo tên của Aodamn: `RoundedCornerShape<N>dp`, `RoundedCornerTopShape<N>dp`. Bộ cần có (từ bản vẽ): 2, 3, 4, 6, 8, 9, 10, 12, 14, 16, 18, 19, 20, 22, 24, 26, 30; `RoundedCornerTopShape28dp` (sheet); `ArchPortraitShape` (ô vòm khung ảnh thờ: bo trên bằng nửa chiều rộng, bo dưới 2) và `CircleShape` dùng của Compose.

### 1.4 `Theme.kt`

```kotlin
@Composable
fun Theme(
    fontScaleFactor: Float = 1f,
    systemFontScale: Float? = null,
    motionLevel: MotionLevel = MotionLevel.FULL,
    onHaptic: (HapticToken) -> Unit = {},
    content: @Composable () -> Unit,
)
val LocalAppColors = staticCompositionLocalOf<AppColors> { error("No AppColors provided") }
val LocalMotionLevel = staticCompositionLocalOf { MotionLevel.FULL }
val LocalHaptic = staticCompositionLocalOf<(HapticToken) -> Unit> { {} }
val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }
val LocalAppSheetHost = staticCompositionLocalOf<AppSheetHostState?> { null }
val LocalPaperBackdrop = staticCompositionLocalOf<AppPaperBackdropState?> { null }
```

- `LocalPaperBackdrop`: ảnh tranh nền đã giải mã một lần ngoài luồng chính (`App()` của `shared` tạo `AppPaperBackdropState` và gọi `load`); `AppPaperBackdrop` của từng màn và khung ảnh chia sẻ đọc từ đây (README revamp-v2 Q2, Q3).

- Cầu nối Material 3 như Aodamn (`MaterialTheme(colorScheme, typography, shapes)`) chỉ cho component Material bên trong `AppXxx`; UI không gọi `MaterialTheme.*` (rule).
- `LocalMotionLevel` nằm ở đây (không ở `core:ui`) vì component dùng chung cần đọc; Screen lấy mức từ `MotionManager` rồi truyền vào `Theme` ở `shared`.
- Rung: component gọi `LocalHaptic.current(HapticToken.X)`; `shared` truyền `onHaptic = hapticManager::perform` (giữ lambda ổn định bằng `remember`). Preview, test dùng mặc định không rung. `HapticToken` ở `core:common` vì cả `core:designsystem` lẫn `core:platform` cần, và đó là module duy nhất cả hai được phụ thuộc (quyết định 5).
- Làm mờ: `Theme` cấp một `LocalHazeState` cho cả app. Mỗi màn có hai lớp nguồn: lớp nền (tranh giấy `AppPaperBackdrop`, nền đặc `ground` khi chưa giải mã xong) gắn `Modifier.appBlurSource()` (zIndex 0), nội dung cuộn gắn `Modifier.appBlurSource(zIndex = 1f)`; thanh trên, sheet, toast nằm ngoài hai lớp. Kính nằm trong nội dung (thẻ, hàng, nút) chỉ làm mờ lớp nền (Haze chỉ lấy nguồn có zIndex thấp hơn nguồn cha); `AppTopBar` khi cuộn và `AppBottomBar` làm mờ cả nền lẫn nội dung (quyết định 7).

## 2. Chuyển động (`motion/`)

`object AppMotion` (không phải `val` cấp file, để file Compose không khai `val` cấp file theo rule):

| Nhóm | Giá trị (motion-spec mục 2, 13.2) |
|---|---|
| Thời lượng | `Tap` 100, `Quick` 150, `Base` 250, `Enter` 350, `Calm` 500, `Bloom` 600, `Ripple` 900, `Stagger` 80 (ms) |
| Đường cong | `Standard` (0.2, 0, 0, 1), `Enter` (0.05, 0.7, 0.1, 1), `Exit` (0.3, 0, 0.8, 0.15), `Calm` (0.37, 0, 0.63, 1) |
| Lò xo | `Press` (1.0, 1500), `Bead` (0.85, 400), `Sheet` (1.0, 400), `Strike` (0.25, 1500), `Mallet` (0.5, 300), `Petal` (0.75, 60), `Page` (0.9, 260), `Gust` (0.45, 120) |
| Vật lý | `Gravity` 2 400 dp/s²; `Tassel` L 28 dp ζ 0,08; `Bell` L 60 dp ζ 0,05; `FlameNoise` 0,7 / 9 Hz; `Smoke` 8 hạt/s, 3,5–5 s, tối đa 48; `RippleRings` 3 vòng / 90 ms / 80 dp / 600 ms |

- `enum class MotionLevel { FULL, REDUCED, MINIMAL }` (motion-spec mục 4).
- Helper (hợp đồng, viết ở bước code):
  - `fun <T> motionSpec(level: MotionLevel, full: AnimationSpec<T>, reduced: AnimationSpec<T>): AnimationSpec<T>` — `MINIMAL` trả `snap()`.
  - `class DampedOscillator(stiffness, dampingRatio)` với `impulse(v)`, `step(dtSeconds)`, `value`, `isAtRest` (tắt dần dưới 0,5 dp / 0,3°, motion-spec mục 13.1) — dùng cho mõ gõ dồn, gió thổi lửa.
  - `class Pendulum(lengthDp, dampingRatio)` — tua, chuông.
  - `class SmokeSystem(maxParticles, emitPerSecond, seed)` với `step(dt)` và danh sách hạt để vẽ — khói nhang.
  - `@Composable fun rememberFrameClock(isRunning: Boolean): State<Long>` dựa trên `withFrameNanos`, dừng khi `isRunning = false` hoặc màn không hiện (motion-spec mục 13.6).
- `AppLottie(composition, progress, modifier)` bọc Compottie (tech-design mục 13.5): mức `REDUCED` / `MINIMAL` vẽ khung cuối.

## 3. Component

Quy ước chung (rule `compose-ui.md`): tham số tuỳ chọn đầu tiên là `modifier: Modifier = Modifier`; bấm bằng `Modifier.onClick(ripple = false)`; vùng chạm ≥ 48 dp; icon có `contentDescription` trừ icon trang trí; component dùng chung không `koinInject`; mỗi component có `@Preview` sáng, tối, cỡ chữ 200%.

| Component | Chữ ký (rút gọn) | Quy cách | Trạng thái | Trợ năng |
|---|---|---|---|---|
| `AppGlass` | `(modifier, shape = RoundedCornerShape18dp, fill = glass40, tint = null, isBlurred = true, content)` | Kính 0,4 (`glass40`) cùng chất liệu với hai thanh, Haze làm mờ phía sau (tech-design mục 13.2), viền 1, bóng; `tint` vẽ lớp nhuộm trên. Lớp phủ giữ độ đục riêng: sheet 0,78, toast 0,8, trang đọc 0,8 (Khang chốt 30/11/2026) | Android 11: kính vốn làm mờ (`isBlurred = true`) dùng nền đục 0,92; kính `isBlurred = false` giữ `fill`; sheet dùng `glassSolid` (đặc) | Không có vai trò riêng |
| `AppPrimaryButton` | `(text, onClick, modifier, icon: DrawableResource? = null, enabled = true, height = 54.dp)` | Bo 18, gradient `Primary/Light` → `Primary/Main` 0,94, chữ `BodyLargeBold` `Ink/On primary`, icon 22, cách icon 10 | Nhấn: lún 0,95 (`onClick`); tắt: đục 0,4, không nhận chạm; đang xử lý: chữ thay bằng vòng xoay nhỏ trong nút | `Role.Button` |
| `AppSecondaryButton` | như trên + `color: Color = Primary/Main` | Nền kính 0,72, chữ `BodyLargeBold` màu `color` | Như trên | `Role.Button` |
| `AppDangerButton` | như `AppPrimaryButton` | Nền `Status/Danger`, chữ `Ink/On primary` | Như trên | `Role.Button` |
| `AppRoundButtonFace` | `(icon: DrawableResource, modifier, size = 76.dp)` | Mặt nút tròn: gradient ngọc 3 điểm như `AppPrimaryButton`, viền kim loại 2 dp, bóng `0 10 24` `#2F5537` @0,3, icon `Ink/On primary` cỡ 0,42 × size. Dùng ở 9.5, 9.6 (76) và 4.11 (52) | Nhấn do nơi gọi gắn `onClick` | Nơi gọi khai `Role.Button` và nhãn |
| `AppTextButton` | `(text, onClick, modifier, color = Primary/Main, leadingIcon = null, trailingIcon = null)` | Cao tối thiểu 48, chữ `BodyMediumBold`, icon 18 cách 4 | Nhấn: kính đậm nhẹ | `Role.Button` |
| `AppIconButton` | `(icon, contentDescription, onClick, modifier, tint = Text/Primary)` | 48×48, icon 24 | | `contentDescription` bắt buộc |
| `AppTopBar` | `(title, modifier, onNavigateBack = null, actions = {})` (Aodamn) | Cao 56 dưới thanh trạng thái; tiêu đề `HeadlineSmall`, màn gốc tab `HeadlineLarge` không có nút ‹; một dòng, thiếu chỗ thì chữ tự nhỏ tới 0,7 rồi mới cắt … | Cuộn: hiện dải kính tràn viền khi nội dung chạm dưới thanh (motion-spec 2.2), cùng chất liệu với `AppBottomBar`: kính 0,4 (`glass40`) làm mờ 20, đường kẻ mảnh `glassBorder` ở mép dưới | Nút ‹ "Quay lại" |
| `AppBottomBar` | `(selected: MainTabValue, onSelect, modifier)` | Dải kính tràn viền ở đáy, cùng chất liệu với `AppTopBar` khi cuộn: kính 0,4 (`glass40`) làm mờ 20, đường kẻ mảnh `glassBorder` ở mép trên, không bo, không bóng; cao 68 + inset thanh điều hướng (đệm ngang 10, dọc 5); 4 mục icon `ic_hd_today` / `ic_hd_calendar` / `ic_hd_rites` / `ic_hd_practice` 24, chữ `LabelLarge` (chọn: `LabelLargeBold` `Primary/Deep`); ô chọn kính bo 19 cao 58 (Khang chốt 30/11/2026, thay thanh nổi bo 22) | Đổi mục: ô chọn trượt (spring 300 ms), màu `Quick` | Mỗi mục `Role.Tab`, `selected` |
| `AppSegmentedTabs` | `(options: List<String>, selected: Int, onSelect, modifier)` | Kính bo 18 cao 48, ô chọn kính trượt (`Base`) | | `Role.Tab` |
| `AppChip` | `(text, isSelected, onClick, modifier, isCompact = false, horizontalPadding = 16.dp)` | Cao 40 (vùng chạm 48, mặt chip giãn theo chiều cao được cấp), bo 14, đệm ngang 16, `isCompact` là 4; chọn: kính chọn nhuộm `Primary/Main`, chữ `BodyMediumBold` `Primary/Deep`; chưa chọn: kính 0,72, chữ `BodyMediumMedium` `Text/Body` | `haptic.toggle` khi chọn | `Role.RadioButton` khi trong nhóm chọn một |
| `AppSwitch`, `AppSwitchRow` | `AppSwitchRow(title, subtitle, icon, isChecked, onCheckedChange, modifier)` (Aodamn) | Công tắc 52×32, hạt 24; hàng cao ≥ 56, icon đầu 24 `Primary/Main`, chữ `BodyLargeSemiBold`, phụ `BodySmall` `Text/Muted` | Bật: rãnh gradient; `haptic.toggle`; hạt trượt `Quick` | Cả hàng `toggleable(Role.Switch)` |
| `AppValueRow` | `(title, subtitle, icon, value: String? = null, onClick, modifier)` (Aodamn) | Như hàng trên, cuối là giá trị (tối đa nửa hàng) + `ic_caret_right` 20 `Text/Faint`; khi `isLargeText()` giá trị xuống dưới tiêu đề | | `Role.Button` |
| `AppSliderRow`, `AppSlider` | (Aodamn) | Rãnh 6, hạt 26 trắng; `ticks` vẽ chấm mốc 6 dp (cỡ chữ đọc và nhịp tự gõ: 5); hàng âm lượng: loa nhỏ, thanh, loa to | `haptic.tick` khi qua mức | `Role.Slider`, giá trị đọc được |
| `AppSectionLabel` | `(text, modifier)` (Aodamn) | `Eyebrow`, `Text/Muted`, cách khối dưới 8 | | Tiêu đề (`heading()`) |
| `AppRadioRow` | `(label, isSelected, onClick, modifier, subtitle = null, hasDivider = true, minHeight = 55.dp, labelStyle, selectedLabelStyle, trailing = {})` | Hàng chọn một trong danh sách (7.6 chọn câu niệm): `AppRadio`, chữ, phụ `LabelLarge`, vạch dưới | `haptic.toggle` khi đổi | `selectable(Role.RadioButton)` |
| `AppSoundOptionRow` | `(option: AppSoundOption, isSelected, hasDivider, onSelect, onPreview, modifier)` | `AppRadioRow` cao 59 + nút nghe thử tròn 44 (`AppSoundPickerSheet`, 7.3) | Như `AppRadioRow` | Nút "Nghe thử <tên>" |
| `AppFact` | `(label, value, modifier, valueStyle = BodyLargeBold)` | Nhãn `Eyebrow` `Gold/Text` trên giá trị, vạch dưới (2.1, 2.5, 3.3) | | Đọc nhãn rồi giá trị |
| `AppOptionRow` | `(label, isSelected, onClick, modifier, leading)` (Aodamn) | Hàng chọn một: chấm radio 24, chữ đậm `Primary/Deep` khi chọn | `haptic.toggle` | `selectable(Role.RadioButton)` |
| `AppTextField`, `AppSelectField`, `AppTextArea` | `(label, value, onValueChange / onClick, modifier, placeholder, hint, error: String? = null, leadingIcon, trailingIcon)` | Nhãn `LabelLargeSemiBold` `Text/Muted` trên ô; ô kính bo 16 cao 54; area cao theo dòng (tối thiểu 92) | Đang nhập: viền `Primary/Main` (`Quick`); lỗi: viền `Status/Danger` + dòng lỗi `LabelLarge` dưới ô, `haptic.reject` một lần | Nhãn gắn vào ô; lỗi được đọc |
| `AppSearchField` | `(query, onQueryChange, modifier, placeholder)` | Kính bo 18 cao 52, kính lúp đầu, nút xoá khi có chữ | | Nút xoá "Xoá chữ" |
| `AppTimeWheel`, `AppDateWheel` | `AppTimeWheel(initialTime, onTimeChange, modifier)` (Aodamn); `AppDateWheel(columns: List<WheelColumn>, onChange, modifier)` | 5 hàng × 44; hàng giữa dưới kính chọn, chữ `BodyXLargeBold`; hàng ±1 `BodyLargeMedium` nén dọc 0,92; ±2 `BodySmallMedium` nén 0,8; không làm mờ hàng bên (tương phản); ngày không tồn tại: chữ `Status/Danger` | `haptic.tick` mỗi nấc, tối đa một lần / 40 ms (motion-spec mục 3) | Mỗi cột là một thanh trượt có giá trị đọc được |
| `AppStepper` | `(value: String, onDecrease, onIncrease, modifier, unit)` | Kính bo 16 cao 48, nút 44 | Tới biên thì nút tắt | Nút "Bớt", "Thêm" |
| `AppStepIndicator` | `(current, total, modifier)` | Đoạn 28×6 bo 3 | | "Bước 2 trên 4" |
| `AppSeal` | `(size, color, modifier, content)` | Triện kính nhuộm, viền đôi (ngoài 2, trong 1 cách 3) | Đóng dấu: phóng 1,3 → 1 + mờ dần 200 ms (motion-spec mục 8) | Trang trí, chữ bên trong được đọc |
| `AppBadge` | `(text, modifier, tint, height = 30.dp)` (Aodamn) | Cao 30, bo 10, chữ `BodySmallBold`; `height` dưới 30 dùng `LabelLargeBold`, đệm ngang 10; tối đa 2 dòng | | |
| `AppDateStub` | `(weekday, day, month, title, subtitle, tone, onClick, modifier)` | Tờ lịch nhỏ 70 (thứ `LabelMediumBold`, ngày `Number44`, tháng `LabelMediumSemiBold` `Text/Body`), đường xé chấm, nội dung `BodyLargeBold` / `BodySmall` | | Cả thẻ một nút, nhãn gồm thứ, ngày, tháng, tiêu đề, dòng phụ |
| `AppHourDial` | `(goodHours: List<Chi>, currentHour: Chi, size, modifier)` | Một bông sen liền (Khang chốt 30/11/2026, `plans/lotus-redesign.md`): 12 cánh mọc từ lõi, chuyển màu theo trục cánh, gân, vệt sáng; giờ hoàng đạo cánh men ngọc (`#A9C29A` → `#5E8A60` → `#3B6142`) gân và viền vàng (`#FFF4C8` @0,35, `#F6DD79` @0,9), giờ thường cánh giấy viền vàng nhạt (`dialOff*`); vòng 12 cánh nhỏ giấy viền vàng xen kẽ, 30 nhị vàng, gương sen xanh vàng có hạt; nhãn `Ink/On primary` / `Text/Body`; giờ đang tới viền `Accent/Red` 2,4. Số đo: `lib.lotus_dial` | | Đọc "Giờ hoàng đạo: Dần, Thìn, …; giờ đang tới: Mão" |
| `AppPortraitFrame` | `(size, photo: ImageBitmap?, modifier, onClick = null)` | Thanh treo kim loại vàng (`goldRimBrush`), viền kính, ô vòm 4:5 (`ArchPortraitShape`); không có ảnh: `hd_lantern` rộng 86 % trên nền `#F1E8D0` → `#FBF7EC` | | "Ảnh của <tên>" / "Chọn ảnh" |
| `AppCheckRow` | `(text, isChecked, onCheckedChange, modifier, subtitle, hasDivider = true, trailing = {})` (`trailing`: nút cuối hàng, vd nút × của món sắm lễ tự thêm, flow-05 quyết định 7) | Ô 28: chưa đánh là kính viền; đã đánh là `AppSeal` đỏ có dấu tích; chữ `BodyLargeMedium`, đã đánh `Text/Muted` gạch ngang | Đóng triện (motion-spec mục 8), `haptic.toggle` | `toggleable(Role.Checkbox)` |
| `AppFoldRow` | `(title, isExpanded, onToggle, modifier, subtitle)` | Hàng cao 50, mũi tên xoay 180° | `Base` | "Mở rộng" / "Thu gọn" |
| `AppEmptyState` | `(art, title, text, modifier, actions)` | Hình, tiêu đề `HeadlineMedium`, chữ `BodyMedium` `Text/Muted`, nút | Vào: mờ dần + trôi lên 12 dp (`Enter`) | Tiêu đề là heading |
| `AppToastHost`, `AppToast` | (Aodamn) | Kính 0,8 bo 18, rộng 328, ở trên thanh tab 16; chữ `BodyMedium`, hành động `BodyMediumBold` `Primary/Main` | Tự ẩn 4 s; toast mới thay toast cũ | `liveRegion` lịch sự |
| `AppSheet` | `(isVisible, onDismissRequest, modifier, isDragEnabled = true, content)` (Aodamn) | Kính 0,78 bo trên 28 (làm mờ nền phía sau), tay nắm 44×5, đệm 10 / 16 / 24, rộng tối đa 640; lớp tối `Scrim2A2618Alpha35` kèm làm mờ cả màn 4 (quyết định 21) | Mở `Enter`, đóng `Base`; kéo theo tay, quá 30% chiều cao hoặc nhanh hơn 1000 dp/s là đóng (`haptic.threshold` khi qua ngưỡng), chưa tới thì về chỗ `Base`; mức Giảm mờ dần 150 ms, Tối thiểu không hoạt ảnh | Tiêu đề sheet là heading; Back đóng; khi sheet mở, trợ năng chỉ đọc sheet và nút "Đóng" của lớp tối (quyết định 20) |
| `AppConfirmSheet` | `(isVisible, title, description, confirmLabel, onConfirm, onDismiss)` (Aodamn) | Như `AppSheet`; nút xác nhận `AppDangerButton` khi là thao tác xoá / thay dữ liệu, nút huỷ `AppTextButton`, cách đáy thêm 11 (4.8, 10.7) | | |
| `AppTieTag` | `(icon, text, onClick, modifier)` | Thẻ giấy bo 16, icon màu 40, đệm 12 / 10 (Hôm nay 2.1, Tu tập 7.1; bản v2 bỏ dây buộc, lỗ xỏ) | Nhấn: lún 95 % như thẻ thường (README revamp-v2 Q10; bản 14 đung đưa ±2°) | `Role.Button` |
| `AppLogo` | `(size, modifier)` | Dấu app: icon app v2 cắt vuông `ill_app_mark.webp` (đèn sen men ngọc viền vàng trên giấy), bo 24 %, bóng `#3C3014` @0,22, không viền (`design/revamp-v2/components.md`) | | Trang trí |
| `AppLottie` | mục 2 | | | Trang trí |
| `AppIllustration` | (Aodamn) | Hình minh hoạ vector | | Trang trí |
| `AppDayLeaf` | `(weekday, monthYear, solarDay, sealLabel, lunarDay, lunarMonth, lunarYear, dayCanChi, monthCanChi, solarTerm, goodHours, currentHour, modifier, actions = null)` | Tờ lịch của 2.1 (flow-02 mục 2.1 "Ghi chú bố cục"): thẻ giấy khung vàng, dải men ngọc 3 điểm có vạch vàng ở đáy, hai đinh vàng 11 dp, nhãn can chi `Eyebrow` màu `Gold/Text`; `actions` là hàng nút đáy, ảnh chia sẻ 2.6 truyền `null` | Đổi ngày: lật / trượt (motion-spec) | Một câu gộp (flow-02 mục trợ năng) |
| `AppMonthGrid` | `(cells: List<AppMonthGridCell>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier, isCompact = false)`; `AppMonthGridCell(primary, secondary, isSecondaryAccent, isInMonth, isSunday, isFullMoon, isNewMoon, hasOccasion, hasAnniversary, isDayOff, contentDescription)` | Hàng thứ T2 … CN (`Number14`, CN `Accent/Red`); lưới `weeks` × 7 (4–6 hàng), cột 48, vạch `Surface/Line` trên mỗi hàng; ô 44 × 56 với `Number23` / `LabelMediumMedium` (3.1), `isCompact` ô 44 × 50 với `Number20` / `LabelSmallMedium` (2.4), đúng hàm `month_grid` của bản vẽ; màu và dấu theo flow-03 mục 3.1 "Ô ngày", "Dấu trong ô" | Ô chọn: kính chọn xanh bo 14 trượt sang ô (motion-spec mục 8); ô ngoài tháng chữ `Text/Muted`, không dấu | Mỗi ô một nút, nhãn `contentDescription` (vd "Thứ Tư 23 tháng 12, rằm tháng 11"), trạng thái "đã chọn" |
| `AppMemorialCard` | `(relationLabel, fullName, dateLine, kindLine, daysLeft, photo: ImageBitmap?, onClick, modifier)` | Kính bo 18; `AppPortraitFrame` 50; quan hệ `TitleLarge`, tên `BodySmall`, dòng ngày `BodyMediumSemiBold` `Text/Body`, loại `LabelLarge`; triện 58 (đỏ ≤ 30 ngày, xanh > 30; flow-04 mục 4.1) | | Cả thẻ một nút, một câu gộp (flow-04 mục 4.1) |
| `AppLunarDateSheet` | `(isVisible, title, mode, day, month, year: Int?, isLeapMonth, leapNote, isLeapEnabled, resultText, errorText: String?, onChange, onToggleLeap, onConfirm, onDismiss)` | Sheet 4.5 (flow-04): `AppDateWheel` 3 cột (2 cột khi `year == null`), hàng nhuận, dòng kết quả / lỗi | Lỗi: chữ đỏ hàng giữa, "Xong" tắt, `haptic.reject` | Như `AppDateWheel` |
| `AppReaderPage` | `(eyebrow, title, parts, fontStep, lineSpacing, background, progress, progressLabel, listState, modifier, header = null)` | Trang giấy của 5.8 / 6.1 (flow-06 mục 6.1); 3 nền Sáng / Ngà / Tối | Đổi cỡ chữ giữ đoạn đang đọc | Tên phần là heading |
| `AppReaderSettingsSheet` | `(isVisible, fontStep, background, lineSpacing, isKeepScreenOn, onFontStepChange, onBackgroundSelect, onLineSpacingSelect, onKeepScreenOnChange, onDismiss)` | Sheet 6.2 (flow-06), lớp tối 0,2 | Áp ngay | Ô nền `Role.RadioButton` |
| `AppReportTypoSheet` | `(isVisible, excerpt, sourceLine, note, onNoteChange, codeLine, onSendEmail, onSendForm, onDismiss)` | Sheet 6.6 (flow-06); `onSendForm = null` thì ẩn nút "Biểu mẫu" | | |
| `AppReaderMoreSheet` | `(isVisible, shareLabel, onShare, onReport, onDismiss)` | Sheet "Thêm" 2 hàng (flow-06 quyết định 1) | | |
| `AppWidgetHowTo` | `(steps, modifier)` | Thẻ kính 3 bước có số của máy đang dùng (1.6, 11.1; flow-01 quyết định 8) | | |
| `AppAddRow` | `(text, onClick, modifier)` | Hàng "+ …" cuối danh sách đánh dấu, cùng hình học `AppCheckRow`: cao tối thiểu 50, "+" 20 giữa ô 28, cách chữ 12, chữ `BodyMediumBold` `Primary/Main` (5.2, 4.7) | Nhấn: lún (`onClick`) | `Role.Button` |
| `AppInputSheet` | `(isVisible, title, actionLabel, label, value, onValueChange, onConfirm, onDismiss, modifier, subtitle, placeholder, hint)` | `AppSheet` + `AppSheetHeader` (nút hành động tắt khi ô trống) + một `AppTextField` (viết hoa đầu câu, phím Xong) (thêm món sắm lễ 5.2, 4.7) | Sheet nổi trên bàn phím | Như `AppTextField` |
| `AppWidgetDaySmall`, `AppWidgetDayWide`, `AppWidgetCountdown`, `AppWidgetMonth` | Dữ liệu đã định dạng (chuỗi) + `modifier`, `colors: AppWidgetFaceColors = appWidgetFaceColors()`, `textScale = 1f`; tháng nhận `cells: List<AppMonthGridCell>`, `todayIndex` | Mặt widget theo bản vẽ 11.2 / 11.3 (quyết định 22): ngày nhỏ dải xanh + `Number72`; ngày ngang cột trái 104 + đường xé chấm; đếm ngược `Number60` đỏ; tháng 6 hàng kẻ `Surface/Line`, mùng 1 / rằm `AppMoonMark`, giỗ `AppPetalMark`, hôm nay kính chọn. Không vẽ nền (nơi gọi đặt khung, nền) | Chữ một dòng tự thu nhỏ tới 30% khi thiếu chỗ; giờ hoàng đạo xuống dòng; mỗi khối (cột ngày ngang, thân ngày nhỏ, ô tháng, cả widget đếm ngược) thu vừa khung bằng `scaleToFit` khi cỡ chữ lớn (quyết định 16) | Trang trí (`clearAndSetSemantics`), nơi gọi đọc một câu gộp |
| `AppMoonMark`, `AppPetalMark` | `AppMoonMark(size, color, isFull, modifier)`; `AppPetalMark(width, height, color, modifier)` | Dấu trăng (mùng 1 vòng rỗng, rằm chấm đặc) và cánh giỗ của lưới tháng | | Trang trí |
| `AppSoundPickerSheet` | `(isVisible, title, options, selectedId, onSelect, onPreview, onDismiss)` | Sheet 9.3 (flow-09): hàng chọn một + nút tròn 44 "Nghe thử" | Chọn thì phát thử | Hàng `Role.RadioButton`, nút nghe thử có nhãn riêng |
| `AppReminderSheet` | `(isVisible, title, daysBefore, time, isEveningEnabled: Boolean?, eveningLine, summary, onDaysChange, onTimeChange, onToggleEvening, onConfirm, onDismiss)` | Sheet 4.6 (flow-04); `isEveningEnabled == null` thì ẩn hàng chiều hôm trước (sự kiện) | Stepper giữ để lặp | Nút "Bớt", "Thêm"; chip đọc "Trước N ngày" |

Mọi màu, chữ, bo góc trong bảng là `val` ở `theme/`; số đo dp viết tại chỗ dùng (rule `conventions.md`).

Bản 2 (F28, chưa làm ở bản 1; [flow-12](flow-12-v2-read-aloud.md) quyết định 9): `AppReadAloudBar`, `AppVoiceSheet`, `AppRepeatSheet` (dùng ở 5.8 và 6.1); `AppSoundOptionRow(title, subtitle, isSelected, onClick, onPreview, leadingIcon)` tách từ hàng của `AppSoundPickerSheet` để dùng ở 9.3, 12.2, 12.6; `AppOptionRow` thêm `subtitle`.

## 4. Tài nguyên (`composeResources/`)

- `drawable/`: 21 icon màu `hd_*.webp` (từ 20 dp, vẽ bằng `Image` không tô), bộ nét `ic_hd_*` (dưới 20 dp), tranh nền `paper_backdrop.webp`, dấu app `ill_app_mark.webp` ([`design/revamp-v2/assets.md`](../design/revamp-v2/assets.md)); bản 14 có thêm `ill_lotus_red`, `ill_lotus_blue`, `ill_lotus_lamp`, `ill_portrait_lantern` (đã gỡ); icon Phosphor (thao tác chung) sinh bằng `tools/icons/` như Aodamn (rule `compose-ui.md`).
- `font/`: mục 1.2. `files/lottie/`: tệp Lottie (tech-design mục 13.5).
- Ảnh: `expect fun ImageBitmap.toPngBytes(): ByteArray` (hàm `expect` / `actual`, không phải class, theo rule `architecture.md`): Android `Bitmap.compress`, iOS mã hoá của Skia; dùng cho ảnh chia sẻ 2.6, 2.7.
- Tranh nền (bản v2, thay hai hoa sen sau kính): `AppPaperBackdrop(veil)` vẽ `paper_backdrop.webp` (853 × 1844) phủ kín theo toạ độ cửa sổ nên đứng yên khi chuyển màn; `veil` là lớp phủ riêng của màn (thiền `PaperF3E8D2Alpha42`, canh ảnh 4.11 `Ink1C1E16Alpha84`).

## 5. Kế hoạch test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| D1 | `Preview` | Preview mọi component: sáng, tối, cỡ chữ 200%, bật / tắt / lỗi | Không tràn, không cắt chữ, đúng màu token |
| D2 | `Preview` | So ảnh preview với bản vẽ cùng khổ 360 dp (component ở trang style guide của canvas) | Lệch không quá 1 dp ở kích thước, đúng token |
| D3 | `UI JVM`; iOS: `iOS · sim` | `Modifier.onClick` hai lần cách 200 ms | Chỉ gọi `action` một lần |
| D4 | `Unit` | `motionSpec` với `MINIMAL` | Trả `snap()` |
| D5 | `Unit` | `DampedOscillator`: một xung, chạy tới khi `isAtRest` | Dừng sau khoảng 300 ms với `Strike`; hai xung liên tiếp cộng biên độ |
| D6 | `Unit` | `Pendulum`: chu kỳ với L 28 dp, g 2 400 dp/s² | Khoảng 0,68 s (sai số 5%) |
| D7 | `Unit` | `SmokeSystem` cùng `seed` | Cùng chuỗi hạt (ổn định để chụp ảnh test); không quá 48 hạt |
| D8 | `Preview` | `AppDateWheel` với ngày không tồn tại | Chữ hàng giữa màu `Status/Danger`, đọc được "không có" |
| D9 | `UI JVM` (semantics); iOS: `iOS · sim`; VoiceOver: `Máy thật` | `AppSwitchRow`, `AppOptionRow`, `AppCheckRow` với TalkBack / VoiceOver | Đọc vai trò và trạng thái đúng |
| D10 | `Preview` (`--component-tree`) | Vùng chạm mọi component bấm được | ≥ 48 dp |
| D11 | `Máy ảo · drive` (AVD `hoadang-api30`); iOS: không áp dụng | Android 11 | `AppGlass` nền đục 0,92, không làm mờ (Haze); kính `isBlurred = false` giữ màu riêng; sheet nền đặc `glassSolid` |
| D12 | `Preview` (đúng token) | Tương phản chữ trên mọi component, sáng và tối | Đạt AA (đã đo ở bản vẽ, user-flow mục "Độ tương phản") |

## 6. Quyết định

| # | Chỗ chưa phủ | Quyết định | Lý do |
|---|---|---|---|
| 1 | 115 tổ hợp chữ ở bản vẽ | Gom 56 kiểu theo vai trò kiểu Material (như `Typography.kt` của Aodamn) | Một hệ chữ dùng lại được; chênh nhỏ không đổi bố cục |
| 2 | `LocalMotionLevel` ở đâu | `Theme.kt` của designsystem | Component dùng chung cần đọc; `core:designsystem` không phụ thuộc `core:ui` |
| 3 | Token chuyển động | `object AppMotion` trong `motion/` | Theme chỉ có 4 file; file Compose không khai `val` cấp file |
| 4 | Nút phụ (kính viền) | `AppSecondaryButton` dùng chung khung `AppButtonBox` của Aodamn | Rule liệt kê nút chính / nguy hiểm / chữ; bản vẽ cần nút phụ |
| 5 | Component tự rung mà `HapticManager` ở `core:platform` (M2c-2, 29/11/2026) | `enum class HapticToken` ở `core:common`; `Theme(onHaptic)` cấp `LocalHaptic`; `shared` nối `HapticManager::perform` ở M5 (Khang chọn) | `core:designsystem` chỉ được phụ thuộc `core:common`; một enum dùng chung thay vì hai enum dịch qua lại |
| 6 | `AppGlass(alpha: Float)` cần `.copy(alpha)` mà rule cấm | `AppColors` có vai trò kính theo bản vẽ (`glass72`, `glass78`, `glass80`, `glass82`, `glass86`, `glassOpaque`, `glassSolid`, `glassSheen`, `glassHighlight`, `glassShadow`, `glassTint*`, `pick*` và màu từng component; bản v2 một bộ sáng, giá trị ở `design/revamp-v2/tokens.md`); `AppGlass` / `Modifier.appGlass` nhận `fill: Color` và `tint: AppGlassTint?` (`PRIMARY`, `RED`); kính chọn là `Modifier.appGlassPick` | Giữ rule; mọi rgba của `lib.py` có tên. Nhuộm `DANGER` của huy hiệu gộp vào `RED` |
| 7 | Làm mờ ở đâu (giới hạn GPU, motion-spec mục 4) | `isBlurred` mặc định `true` cho mọi kính (Khang chốt 30/11/2026, trước đó chỉ thanh tab, thanh trên, thẻ lớn): kính trong nội dung làm mờ lớp nền, hai thanh làm mờ cả nội dung. Sheet làm mờ nền từ SE-4 (quyết định 20; trước đó `ModalBottomSheet` nằm ở cửa sổ riêng nên Haze không lấy được nền). Android 11 trở xuống (`HazeBlurDefaults.isBlurEnabledByDefault() == false`) mọi kính dùng `glassOpaque` (0,92) | Nhiều lớp làm mờ trên một màn (Hôm nay khoảng 10): đo khung hình trên Android đời thấp, chậm thì hạ về làm mờ có chọn lọc; tương phản chữ khi không làm mờ. Đo 30/11/2026 trên AVD (bản release, `build-log.md` dòng "Việc C"): khung giật khoảng 6% khi làm mờ đủ, 3,5% khi tắt hẳn; chỉ để hai thanh làm mờ (8%) hay làm mờ ở nửa độ phân giải (6–7%) không đỡ, vì chi phí nằm ở hai lớp nguồn và hai thanh làm mờ cả nội dung, không ở kính trong thẻ. Chưa đổi; quyết sau khi đo trên máy thật đời thấp (Macrobenchmark, M8) |
| 8 | Kiểu của module khác trong chữ ký (`MainTabValue`, `Chi`, `LocalTime`) | `AppBottomBar(items: List<AppBottomBarItem>, selectedIndex, onSelect)`; `AppHourDial(labels, goodHourIndexes, currentHourIndex)`; `AppTimeWheel(minuteOfDay, onMinuteOfDayChange)` | `core:designsystem` chỉ phụ thuộc `core:common` (bảng module); nơi gọi map từ kiểu của mình |
| 9 | Số đo lệch giữa bảng mục 3 và bản vẽ | Theo bản vẽ (`lib.py`) vì D2 so với bản vẽ: ô tìm kiếm bo 26, ô nhập bo 14 cao 52, ô nhiều dòng tối thiểu 96, thanh tab cách đáy 20; nút trong `AppStepper` và nút xoá chữ của `AppSearchField` tăng lên 48 dp cho vùng chạm | Bảng mục 3 viết trước bản vẽ cuối; vùng chạm là rule |
| 10 | `AppTopBar` của Aodamn bọc `TopAppBar` của Material | Hàng tự dựng (cao tối thiểu 56, tiêu đề trái, 1 dòng); lớp kính riêng phía sau, hiện dần khi `isScrolled` | Bản vẽ không căn giữa tiêu đề; cỡ chữ 200% không bị cắt |
| 11 | `AppToast` của Aodamn có kiểu lỗi | Bỏ; `AppToastData(message, actionLabel)` + `showAppToast` (toast mới thay toast cũ) | Bản vẽ không có toast lỗi |
| 12 | Module KMP dùng `com.android.kotlin.multiplatform.library` không đóng gói `composeResources` vào APK (APK thiếu font, chuỗi, gói nội dung) | Convention `hoadang.kmp.compose` và `core:content` bật `androidResources.enable = true` ([Compose Multiplatform resources setup](https://kotlinlang.org/docs/multiplatform/compose-multiplatform-resources-setup.html), mục "Resources in the androidLibrary target") | Đã kiểm: trước 0 tệp resource trong APK, sau đủ 8 font, chuỗi, 10 tệp gói; test Robolectric đọc được `Res` |
| 13 | Phần dùng chung giữa các component (M2c-2) | Thêm `AppRow` (hàng icon + chữ + phần cuối, nền của `AppSwitchRow`, `AppValueRow`), `AppFieldFrame` (nhãn, gợi ý, lỗi của 3 ô nhập), `AppWheelColumn` + `AppDateWheel` dùng chung cho `AppTimeWheel`; ở `AppModifiers.kt`: `bottomDivider()`, `dimmed()` (đục bằng `ModulateAlpha` để không cắt bóng), `AppPressIndication` (lún 95% cho cả hàng `toggleable` / `selectable`) | Không chép một khối ở nhiều tệp (rule `conventions.md`) |
| 14 | Chữ ký của component ghép ở bảng mục 3 dùng kiểu của module khác hoặc thiếu thứ màn cần (M2c-3, 29/11/2026) | Như quyết định 8, nơi gọi map sẵn: `AppDayLeaf` nhận `hourLabels`, `goodHourIndexes: Set<Int>?` (`null` ẩn vòng giờ), `currentHourIndex: Int?`, `contentDescription` (câu gộp), `onSolarDayClick`, `actions` là `FlowRowScope`; `AppMemorialCard` thêm `contentDescription`; `AppLunarDateSheet(columns: List<AppWheelColumn>, onSelect, resultText, errorText, …, isLeapMonth: Boolean?)` (nơi gọi dựng cột âm / dương, `isLeapMonth == null` ẩn hàng nhuận); `AppReminderSheet` nhận `minuteOfDay` + `timeLabel`; `AppReaderPage(parts: List<AppReaderPart>, …)` với `AppReaderPart(id, eyebrow, title, paragraphs: List<AnnotatedString>)`, `AppReaderBackground`, `AppReaderLineSpacing`; `AppWidgetHowTo(selectedIndex, onSelect, steps)`; `AppSoundPickerSheet(options: List<AppSoundOption>, selectedId: String, …)`; `AppDatePickerSheet(isLunar, onModeChange, monthTitle, monthSubtitle, cells, selectedIndex, onSelect, selectedLine, onPreviousMonth, onNextMonth, onToday, onConfirm, onDismiss, isPreviousEnabled, isNextEnabled)` | `core:designsystem` chỉ phụ thuộc `core:common`; câu đọc màn hình cần dữ liệu (năm, ngày âm dạng dài) mà component không có |
| 15 | Ghi chú 2.1 (dải 44, triện 88, vòng giờ 150) lệch bản vẽ | Theo `lib.py`: dải 38, triện 96, vòng giờ 160 | Như quyết định 9 (D2 so với bản vẽ) |
| 16 | Chữ 200% trên hình cố định (triện, số ngày 150, nhãn vòng giờ, ô lưới) | `Modifier.scaleToFit()` thu nội dung vừa khung (triện, số ngày); `scaleToFit(isWidthFixed = true)` giữ bề ngang để chữ vẫn xuống dòng, chỉ thu theo chiều cao, `isStartAligned` thu về đầu dòng (mặt widget, quyết định 22), `isWidthFilled = true` trải hết bề ngang rồi mới thu (dải đầu tờ lịch, mặt widget); nhãn thanh tab và `AppSegmentedTabs` trên 2 mục dùng `Modifier.lineToFit(lineHeight, maxHeight)` (chặn chiều cao dòng rồi thu vừa ô); chỗ phải đổi bố cục thì hỏi `isLargeText()` ở `Typography.kt` (cỡ chữ hệ thống trên 1,3); nhãn vòng giờ thu vừa cánh; ô lưới cao theo cỡ chữ, ô chọn tính vị trí cùng nhịp hàng; chữ dải xanh tờ lịch tự nhỏ lại; hàng nút đáy tờ lịch xuống dòng (`FlowRow`) | Không khoá cỡ chữ (rule `compose-ui.md`); hình cố định không tràn khung |
| 17 | Component M2c-2 cần thêm cho nhóm ghép | `AppRadio` tách từ `AppOptionRow`; `AppRejectHapticEffect` dùng chung; `AppSheet(scrimColor)` (sheet đọc lớp tối 0,2), `AppSheetHeader(isActionEnabled)`, `AppIconButton(isEnabled)`, `AppChip(contentDescription)` và thân chip giãn theo bề ngang được cấp, `AppStepper` giữ để lặp (300 ms rồi 100 ms một nấc, rung một lần), `AppTimeWheel(minuteStep)` (sheet nhắc bước 5); nút tắt gộp nội dung con để trình đọc màn hình đọc được nhãn | Spec 4.6, 6.2; lỗi trợ năng tìm ra khi test sheet ngày âm |
| 18 | flow-06 quyết định 2 đặt tên `NightTextAlpha78`, `NightTextAlpha16` | Đặt `NightDDE5F2Alpha78`, `NightDDE5F2Alpha16` theo cách đặt tên màu đang có trong `Colors.kt` | Một kiểu tên `<Màu><hex>Alpha<NN>` |
| 19 | Vật lý: hợp đồng mục 2 chưa nói cách tính bước, cách dừng vòng khung hình và "lò xo hạt" (M2c-4, 29/11/2026) | Mọi vật tích phân Euler bán ẩn với bước cố định 1/240 s, kẹp mỗi khung 1/30 s; `isAtRest` là state để `rememberFrameClock(isRunning = !x.isAtRest, onFrame = x::step)` tự dừng; `rememberFrameClock` thêm tham số `onFrame(dtSeconds)` (tính vật ở pha khung hình, không ở pha vẽ); lò xo hạt là `SpringChain(count)`: mỗi hạt chạy lò xo `spring.bead` tới đích của hạt dẫn, trễ tăng dần tới 40 ms ở hạt xa nhất; `Pendulum.step(dt, pivotAccelerationDp)` nhận gia tốc điểm treo cho tua | motion-spec 13.1 (kết quả giống ở 60 và 120 Hz), 13.3 (hạt trễ tối đa 40 ms), 13.6 (dừng khi mọi vật đứng yên) |
| 20 | Sheet vẽ trong cùng cửa sổ (SE-4, Khang chốt 30/11/2026) | `AppSheet` không dùng `ModalBottomSheet` (cửa sổ riêng) nữa: sheet đăng ký vào `AppSheetHostState` (`LocalAppSheetHost`), `AppSheetHost` ở gốc app (`shared/App.kt`) vẽ sheet trên mọi thứ kể cả thanh tab, mang theo `CompositionLocal` của màn gọi; không có host (preview, test) thì vẽ tại chỗ. Back: `shared` bắt bằng `NavigationBackHandler` khi có sheet mở, đóng sheet trên cùng (`core:designsystem` không có thư viện navigationevent). Trợ năng: khi có sheet, nội dung app được `clearAndSetSemantics` | Sheet phải được callers đóng khi nhận `onDismissRequest` (kéo quá ngưỡng không tự kéo về); 9 sheet của `core:designsystem` giữ nguyên API |
| 21 | Nền phía sau sheet (M-iOS 09/12/2026) | Như bản vẽ (`scrim()` của nguồn bản vẽ: lớp tối 0,35, sheet thiền 9.7 là 0,45, kèm `backdrop-filter: blur(4px)`): lớp tối của `AppSheet` làm mờ cả màn 4 (Haze, tắt nhiễu, hiện / ẩn theo lớp tối và độ kéo). Nguồn là một nguồn gốc bọc cả app ở `shared/App.kt` (`appBlurSource(zIndex = 10f, key = sheetHost)`), lớp tối lọc đúng nguồn đó theo `key` nên thanh trên, thanh tab cũng mờ; thanh và kính trong màn vẫn đọc các nguồn zIndex 0 / 1 như cũ (`Behind` lấy nguồn có zIndex nhỏ hơn nguồn tổ tiên gần nhất). Nội dung trong sheet không lấy nguồn mờ (`LocalHazeState = null`): chip, thẻ kính vẽ lớp kính thường trên nền sheet. Không có host (preview, test) hoặc Android 11 trở xuống: chỉ còn lớp tối | Trước đó nền sau sheet chỉ phủ màu, nội dung lộ rõ (chỉ phần sau tấm kính được làm mờ); kính trong sheet làm mờ thứ nằm sau sheet nên ánh màu nút phía sau |
| 22 | Mặt widget vẽ ở 3 nơi (xem trước 11.1, khung điện thoại 1.6, widget thật) lệch nhau; 11.1 trước đây là bố cục tự chế, không theo bản vẽ 11.2 / 11.3 (M-iOS 09/12/2026) | Tách mặt widget Compose dùng chung `AppWidget*` (mục 3) ở `core:designsystem`; 11.1 và 1.6 cùng gọi, chỉ khác khung, nền, màu (`AppWidgetFaceColors`). Hình nền mẫu (`wall_bg()` của bản vẽ) là `Modifier.appWallpaper()`. Widget thật vẫn là Glance (Android) / SwiftUI (iOS), bám cùng bản vẽ | Một bản vẽ một mã Compose; Glance và WidgetKit không chạy được composable thường |
| 23 | Android 11 (không làm mờ), kiểm 18/12/2026 | Chỉ kính vốn làm mờ mới đổi sang `glassOpaque` 0,92; kính `isBlurred = false` (nút màn canh ảnh, màn thiền, `PhoneMock`) giữ `fill` như các bản Android khác. Sheet dùng `glassSolid` (trắng / `Glass1A2436`, đặc) vì ở 0,92 chữ của màn phía sau vẫn lộ bóng. Khối kính nằm trên nền khác theme (thẻ "Thêm họ tên" trên nền đọc Tối / Ngà) nhận bảng màu của nền đó qua `LocalAppColors` | Trước: mọi kính đổi sang 0,92 của theme, nút canh ảnh thành nền trắng mất biểu tượng, thẻ trên nền đọc Tối thành nền trắng chữ trắng, sheet lộ bóng chữ |
