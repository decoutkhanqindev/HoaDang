# Bản v2: token màu, chất liệu, chữ

Theme `sen-giay` của bản vẽ v2 (`~/reskin/figma-reskin/x-spiritual-v2/lib.py`, `THEMES['sen-giay']`, ngày 19/12/2026). Tên token theo vai trò giữ như bản 14 để `AppColors` không phải đổi tên field; giá trị đổi hết. Bảng tự trích (giá trị, biến trong bản vẽ) ở [`docs/spec/README.md`](../../spec/README.md) mục "Token màu"; tệp này thêm cách dùng, chất liệu và ánh xạ sang code.

Chỉ còn một bộ màu: bỏ `DarkAppColors`, bỏ tham số `isDark` của `Theme` (Khang chốt bỏ giao diện tối, 19/12/2026).

## 1. Màu theo vai trò

| Token | Bản 14 | Bản v2 | Biến bản vẽ | Field `AppColors` | Dùng cho |
|---|---|---|---|---|---|
| `Background/Ground` | `#E8ECF2` | `#F3E8D2` giấy dó | `GROUND` | `ground` | Nền chờ khi tranh chưa giải mã xong, nền dưới tranh |
| `Surface/Glass` | `#FFFFFF` | `#FCF8EE` mặt giấy | `GLASS` | `surfaceGlass` | Mặt giấy đặc (widget, khung ảnh chia sẻ, ô nhập khi không làm mờ) |
| `Surface/Line` | `#CFD7E3` | `#E3D3A6` | `GLASS_LINE` | `surfaceLine` | Viền đặc khi không dùng viền vàng trong mờ |
| `Surface/Tint` | `#DDE6F4` | `#E3EAD6` men ngọc nhạt | `CHIP` | `surfaceTint` | Nền nhạt của chip, thanh tab mờ |
| `Primary/Main` | `#1F4E9E` | `#4A7550` men ngọc | `GOLD` | `primaryMain` | Màu chính: nút, công tắc bật, icon nét chủ động, chữ nút chữ |
| `Primary/Light` | `#4A74BD` | `#6E9468` | `GOLD_HI` | `primaryLight` | Đầu chuyển màu của nút, thanh trượt |
| `Primary/Deep` | `#163B78` | `#2F5537` men ngọc đậm | `GOLD_DEEP` | `primaryDeep` | Số ngày lớn, chữ trạng thái chọn, chữ nút phụ |
| `Accent/Red` | `#C62828` | `#B4574A` sen hồng | `EMERALD` | `accentRed` | Ngày âm, chủ nhật, ngày giỗ, hạt mẫu châu, viền giờ đang tới |
| `Accent/Red deep` | `#A6211E` | `#9A4236` sen đậm | `EMERALD_DEEP` | `accentRedDeep` | Chữ đỏ trên giấy (triện, ngày âm), nút "Kết thúc" của sheet thiền |
| `Accent/Red tint` | `#FBE2DF` | `#F4DED3` | `EMERALD_TINT` | `accentRedTint` | Nền nhạt của thẻ / chip đỏ |
| `Ink/On primary` | `#FFFFFF` | `#FBF3DC` kem | `INK` | `inkOnPrimary` | Chữ, icon trên nền men ngọc |
| `Text/Primary` | `#161B26` | `#2A2A1E` mực | `IVORY` | `textPrimary` | Chữ chính |
| `Text/Body` | `#2D3546` | `#4A4735` | `BODY_TXT` | `textBody` | Chữ đoạn |
| `Text/Muted` | `#4E5768` | `#6B6650` | `MUTED` | `textMuted` | Chữ phụ |
| `Text/Faint` | `#8A92A2` | `#9C967B` | `FAINT` | `textFaint` | Mũi tên ›, chữ rất phụ |
| `Status/Danger` | `#A63A2C` | `#A63A2C` (giữ) | `DANGER` | `statusDanger` | Nút xoá, lỗi ô nhập |
| `Reader/Paper` | `#F7F1E2` | `#FBF6EA` | `PAPER` | `readerPaper` | Giấy đọc (xem mục 4.6 cho 3 nền trang) |
| `Night/Ember` | `#E89A55` | `#E89A55` (giữ) | `EMBER` | `nightEmber` | Đốm than đầu nén nhang |
| `Gold/Light` | (mới) | `#F6DD79` | `METAL_HI` | `goldLight` (mới) | Đầu viền kim loại, nhị sen, icon trong huy hiệu |
| `Gold/Main` | (mới) | `#D9B24A` | `METAL` | `goldMain` (mới) | Vàng kim chính, đường viền dải tờ lịch |
| `Gold/Mid` | (mới) | `#C09423` | `METAL_MID` | `goldMid` (mới) | Gốc mọi nét viền vàng trong mờ (`#C09423` @0,22 … 0,6) |
| `Gold/Deep` | (mới) | `#906D16` | `METAL_DEEP` | `goldDeep` (mới) | Cuối viền kim loại, bóng đinh tán |
| `Gold/Text` | (mới) | `#7A5C12` | `METAL_TEXT` | `goldText` (mới) | Nhãn nhóm (`AppSectionLabel`), nhãn "NGÀY / THÁNG / TIẾT KHÍ" của tờ lịch |

Token bỏ: `Night/Ground`, `Night/Text` (màn thiền thành bản sáng; chữ dùng `Text/*`), `lotusAlpha` (không còn hoa sen sau kính).

Tương phản đo trên thẻ giấy (bản vẽ, 19/12/2026): `Text/Primary` 13,3:1; `Text/Muted` 5,3:1; `Primary/Deep` 7,8:1; `Accent/Red deep` 6,0:1; `Gold/Text` 5,7:1; chữ `Ink/On primary` trên nút men ngọc từ 4,65:1.

## 2. Viền kim loại (vàng kim)

Mọi viền "nổi" (nút chính, trạng thái chọn, công tắc bật, nút chọn bật, núm thanh trượt, huy hiệu, tờ lịch, vòng chuẩn bị thiền, nút tạm dừng thiền) là một dải chuyển màu vẽ ở mép:

- `METAL_RIM` = `linear-gradient(155deg, #F6DD79 0%, #C09423 38%, #EFD06E 58%, #906D16 100%)`.
- Góc 155° theo CSS (0° là hướng lên, quay theo kim đồng hồ): véc tơ hướng `(sin 155°, −cos 155°) = (0,423; 0,906)`. Độ dài đường chuyển màu theo CSS: `L = |w·sin θ| + |h·cos θ|`; điểm đầu `tâm − L/2·véc tơ`, điểm cuối `tâm + L/2·véc tơ`.
- Bề rộng: 1,5 dp (nút chính, huy hiệu, tờ lịch, nút chọn, núm trượt), 1,2 dp (trạng thái chọn, rãnh công tắc bật), 2 dp (nút tạm dừng thiền).
- Code: một `Modifier` dùng chung trong `core:designsystem` (gợi ý `Modifier.appGoldRim(shape, width)`, vẽ bằng `drawWithCache` với `Brush.linearGradient(colorStops, start, end)` tính theo kích thước, nét `Stroke(width)` theo `shape.createOutline`). Màu điểm dừng là `val` trong `Colors.kt`.

## 3. Chất liệu

Bản vẽ vẫn gọi thẻ là `Glass` (`data-c`), code giữ tên `AppGlass` / `appGlass` / `appGlassPick` để diff nhỏ; chỉ đổi cách vẽ.

| Chất liệu | Bản vẽ | Nền | Viền | Bóng, sáng mép | Làm mờ phía sau |
|---|---|---|---|---|---|
| Thẻ giấy (`AppGlass`, nhóm hàng, ô nhập, cuống lịch, thẻ treo, thẻ câu mỗi ngày, chip chưa chọn, thanh chuyển) | `glass_css` | Dọc `#FDFAF2` → `#F9F3E4`, độ đục 0,82 | 1 dp `#C09423` @0,34 | `inset 0 1 0` trắng @0,7; `0 8 22` `#5C4A1E` @0,10; `0 1 2` `#5C4A1E` @0,08 | 14 dp, bão hoà 1,15 |
| Lớp phủ giấy (sheet, toast, hộp thoại, trang đọc, sheet kết thúc thiền) | `glass_css(alpha ≥ 0,75)` | Như trên, độ đục 0,94 | Như trên | Như trên | Như trên |
| Thẻ pha màu (`tint`) | `glass_css(tint)` | Lớp trên cùng: màu pha dọc @0,14 → @0,06, dưới là giấy 0,82 | Như thẻ giấy | Như thẻ giấy | Như thẻ giấy |
| Thẻ có khung vàng (tờ lịch `AppDayLeaf`, vòng chuẩn bị 9.4) | `framed_css` | Giấy độ đục 0,86 | Viền kim loại 1,5 dp | `inset 0 1 0` trắng @0,7; `0 10 26` `#5C4A1E` @0,14; `0 1 2` `#5C4A1E` @0,08 | 14 dp, bão hoà 1,15 |
| Trạng thái chọn thường (tab thanh tab, tab của `AppSegmentedTabs`, ô bánh xe, ngày đang chọn) | `glass_pick()` | Dọc `#FFFCF0` @0,97 → `#F6ECD2` @0,95 | Viền kim loại 1,2 dp | `inset 0 1 0` trắng @0,8; `0 4 12` `#5C4A1E` @0,16 | Không |
| Trạng thái chọn men ngọc (chip bật, thẻ chọn một bật, `AppOptionRow` bật) | `glass_pick(GOLD)` | Dọc `#ECF2E2` @0,97 → `#DEE7D0` @0,95 | Viền kim loại 1,2 dp | Như trên | Không |
| Trạng thái chọn sen (chip "Nghỉ lễ" và chỗ pha đỏ) | `glass_pick(EMERALD)` | Dọc `#FBECE4` @0,97 → `#F4DED3` @0,95 | Viền kim loại 1,2 dp | Như trên | Không |
| Dải thanh trên khi cuộn, thanh tab | `bar_band` | Dọc `#FAF4E6` @0,80 → `#F6EEDA` @0,92 | 1 dp `#C09423` @0,45 ở mép giáp nội dung | Không | 18 dp, bão hoà 1,1 |
| Lớp tối sau sheet / hộp thoại | `scrim` | `#2A2618` @ độ đục của màn (0,35 mặc định) | | | 3 dp |
| Thanh kéo của sheet | `sheet` | `#C09423` @0,45, 44 × 5 dp | | | |
| Đường kẻ giữa hàng | `LINE` | `#C09423` @0,22, 1 dp | | | |
| Đường xé chấm (cuống lịch) | `stub` | Nét đứt 1,5 dp `#C09423` @0,5 | | | |
| Huy hiệu (`Medal`) | `medal` | Tròn, xuyên tâm tại (40 %, 32 %): `#79A070` → `#4A7550` (62 %) → `#3B6142` | Viền kim loại 1,5 dp | `0 2 4` `#5C4A1E` @0,22; `inset 0 1 0` `#FFF0BE` @0,35 | Không |

Khi máy không làm mờ được (Android 11, `HazeBlurDefaults.isBlurEnabledByDefault()` là `false`): thẻ giấy dùng độ đục 0,94 thay cho 0,82, giữ viền và bóng.

## 4. Component có màu riêng

### 4.1 Nút

| Nút | Nền | Viền | Chữ | Bo | Bóng |
|---|---|---|---|---|---|
| Chính (`AppPrimaryButton`) | `GOLD_GRAD` = dọc `#5C8A5E` 0 % → `#4A7550` 52 % → `#3B6142` 100 % | Kim loại 1,5 dp | `Ink/On primary`, 700 16 | 16 dp | `inset 0 1 0` `#FFF0BE` @0,45; `0 8 18` `#2F5537` @0,28 |
| Phụ (`AppSecondaryButton`) | `#FCF8EE` @0,78, làm mờ 10 dp | 1,5 dp `#C09423` @0,6 | `Primary/Deep`, 700 16 | 16 dp | Không |
| Chữ (`AppTextButton`) | Trong suốt | | `Primary/Main` mặc định, 700 15; có quầng chữ (mục 5) khi đặt thẳng trên tranh | | |
| Xoá (`AppDangerButton`) | `Status/Danger` | 1 dp trắng @0,35 | `Ink/On primary` | 16 dp (bản 14 là 18) | `0 10 24` `Status/Danger` @0,25 |

### 4.2 Công tắc, nút chọn, ô đánh dấu, thanh trượt, bước

| Component | Bật / đã chọn | Tắt / chưa chọn |
|---|---|---|
| `AppSwitch` 52 × 32 | Rãnh `GOLD_GRAD` + viền kim loại 1,2 dp, bóng `0 4 10` `#2F5537` @0,25 | Rãnh `#FCF8EE` @0,85, viền 1,2 dp `#C09423` @0,5, bóng trong `0 1 3` `#5C4A1E` @0,15 |
| Núm công tắc 24 dp | Dọc `#FFFDF6` → `#F1E6CC`, viền 1 dp `#C09423` @0,45, bóng `0 2 5` `#3C3014` @0,28 | Như bật |
| `AppRadio` 24 dp | Xuyên tâm tại (40 %, 35 %): `#6E9468` → `#4A7550` (70 %) → `#3B6142`, viền kim loại 1,5 dp, chấm giữa 8 dp `Ink/On primary`, bóng `0 2 6` `#2F5537` @0,3 | `#FCF8EE` @0,85, viền 1,5 dp `#C09423` @0,55 |
| Ô đánh dấu (`AppCheckRow`) 28 dp | Triện sen (giữ như bản 14, đổi màu theo token) | Giấy, viền 1,5 dp `#C09423` @0,55, bo 9 |
| `AppSlider` | Phần đã kéo: ngang `#6E9468` → `#4A7550` | Rãnh `#FCF8EE` @0,85, viền 1 dp `#C09423` @0,4 |
| Núm thanh trượt 26 dp | Dọc `#FFFDF6` → `#F1E6CC`, viền kim loại 1,5 dp, bóng `0 3 8` `#3C3014` @0,25 | |
| `AppStepIndicator` (đoạn 28 × 6) | `Primary/Main` | `#FCF8EE` @0,85, viền trong 1 dp `#C09423` @0,4; chữ "Bước i/n" có quầng chữ |

### 4.3 Vòng giờ hoàng đạo (`AppHourDial`)

| Phần | Bản v2 |
|---|---|
| Cánh giờ tốt | Chuyển màu theo bán kính `#A9C29A` 0 → `#5E8A60` 0,35 → `#3B6142` 1; viền `#F6DD79` @0,9; gân `#FFF4C8` @0,35; chữ `Ink/On primary` |
| Cánh giờ thường | `#FFFDF6` 0 → `#F6EDD8` 0,6 → `#EADFC2` 1; viền `#C09423` @0,5; gân `#C09423` @0,22; chữ `Text/Body` |
| Giờ đang tới | Viền `Accent/Red` 2,4 dp (giữ) |
| Chữ giờ | Lora 700, cỡ = 0,078 × đường kính (bản 14: 0,084, font số hẹp) |
| Vòng cánh nhỏ trong | `#FFFFFF` → `#F3E6C4`, viền 0,8 dp `#C09423` @0,45 |
| Quầng nhị | `#E9C25A` (bản 14 `#F6A93B`) |
| Nhị | Nét xen kẽ `#C09423` / `#E6BF49`, đầu nhị `#F6DD79` |
| Gương sen, hạt | Giữ (`#EEF0B8` → `#C3CC72`, hạt `#8E9A3A` @0,7) |

### 4.4 Tờ lịch (`AppDayLeaf`, 2.1–2.3, 2.6)

- Khung: thẻ có khung vàng (mục 3), bo 18.
- Dải đầu: cao 40 (bản 14: 38), nền `GOLD_GRAD`, viền dưới 1,5 dp `#D9B24A`, sáng mép `inset 0 1 0` `#FFF0BE` @0,35. Chữ "THỨ BA", "THÁNG 12 · 2026": Lora 700 14, giãn chữ 0,14 em, `Ink/On primary` (bản 14: font số 16, giãn 0,08 em).
- Hai đinh tán thay hai lỗ ghim: tròn 11 dp, xuyên tâm tại (35 %, 30 %) `#FFF1B0` → `#D9B24A` 45 % → `#906D16`, bóng `0 1 1` đen @0,3.
- Hàng lỗ xé: chấm 4 dp (bản 14: 5), nền trắng @0,85, viền 1 dp `#C09423` @0,35.
- Số ngày: `Number150` (bản vẽ 148), `Primary/Deep`.
- Nhãn "NGÀY / THÁNG / TIẾT KHÍ": Lora 700 11,5, giãn 0,08 em, `Gold/Text` (`LabelMediumBold` + giãn chữ). Giá trị: Lora 600 16 `Text/Primary` (`BodyLargeSemiBold`).

### 4.5 Chuỗi hạt, vòng hạt

| Chỗ | Đã đếm | Chưa đếm | Hạt mẫu châu |
|---|---|---|---|
| Vòng 108 chấm quanh bộ đếm pháp khí (`beads_ring`, 7.2–7.6) | `Primary/Main` @0,92, viền 1 dp `#F6DD79` @0,9 | `#FCF8EE` @0,8, viền 1 dp `#C09423` @0,45 | `Accent/Red`, viền 1,4 dp `#F6DD79` |
| Hạt chuỗi trên dây (7.7–7.9) | Xuyên tâm tại (34 %, 30 %) `#A9C29A` → `Primary/Main` 56 % → `Primary/Deep`; viền 1 dp `#F6DD79` @0,9 | `#FFFDF6` → `#F3E8CF` 56 % → `#DCCB9F`; viền 1 dp `#C09423` @0,45 | Giữ đỏ sen có tua |

### 4.6 Trang đọc (5.8, 6.1–6.7, 12.x) và ba nền trang

Trang đọc đặt trên tranh nền chung (bỏ nền đặc riêng của màn đọc bản 14). Bo 22.

| Nền trang | Trang | Viền | Bóng | Chữ | Chữ phụ | Đường kẻ | Ô mẫu trong sheet 6.3 |
|---|---|---|---|---|---|---|---|
| Sáng | `#FFFDF7` @0,97 | 1 dp `#C09423` @0,34 | `0 10 28` `#5C4A1E` @0,12 | `#2A2A1E` | `Text/Muted` | `#C09423` @0,22 | `#FFFDF7` chữ `#2A2A1E` |
| Ngà | `#F1E2C0` @0,97 | 1 dp `#C09423` @0,4 | `0 10 28` `#3C280A` @0,14 | `#2E2414` | `#6E5E46` | `#7A6A52` @0,2 | `#F1E2C0` chữ `#3B2F1E` |
| Tối | Dọc `#2A2C22` @0,97 → `#1E2018` @0,98 | 1 dp `#C09423` @0,4 | `0 10 28` đen @0,3 | `#ECE3CB` | `#ECE3CB` @0,68 | `#ECE3CB` @0,16 | `#26281E` chữ `#ECE3CB` |

Thanh trên của màn đọc dùng màu chữ `Text/Primary` ở cả ba nền (nằm trên tranh, không trên trang).

### 4.7 Màn thiền (9.4–9.8), màn canh ảnh (4.11)

- Thiền bỏ nền đêm: tranh nền chung + lớp giấy `#F3E8D2` @0,42 phủ toàn màn. Chữ `Text/Primary`, phụ đề `Text/Muted` có quầng chữ; số giờ còn lại `Primary/Deep` 700 72; nút tạm dừng nền `GOLD_GRAD` viền kim loại 2 dp, icon `Ink/On primary`, bóng `0 10 24` `#2F5537` @0,3; nút chữ "Kết thúc" `Primary/Main`.
- Khói nhang: nét `#78705C` @0,26 và @0,16; vạch tàn nét đứt `#6A6450` @0,35 (bản 14 là trắng xanh).
- Bát hương: thân chuyển màu 160° `#6E9468` → `#4A7550` 55 % → `#2F5537` (`BOWL_GRAD`), miệng `#D9B24A` (`BOWL_RIM`), dải ngang `#F6DD79` @0,85 (`BOWL_BAND`). Nền nút / vòng mờ của bản đêm (`PAUSE_BG`) bỏ.
- 9.4 vòng đếm ngược: thẻ có khung vàng tròn 200 dp, số `Primary/Deep` 700 96.
- 9.7 sheet kết thúc: lớp phủ giấy 0,94 (thay nền xanh đêm), nút "Kết thúc" `Accent/Red deep`.
- 9.8 Xong: nút "Xong" là `AppPrimaryButton`.
- 4.11 canh ảnh: tranh nền phủ lớp mực `#0E1217` @0,95 (bản vẽ: mực `#1C1E16` @0,84 rồi lớp tối quanh vòm `#080C16` @0,66 phủ cả màn, đo ngược từ ảnh 04.11); vùng ảnh ngoài vòm phủ `#080C16` @0,66; chữ `#F3EBD8`, phụ `#F3EBD8` @0,75; nút "Xong" `#F6DD79`; không quầng chữ.

## 5. Chữ đặt thẳng trên tranh (quầng chữ)

Tiêu đề màn, đoạn chữ, nhãn nhóm, nút chữ, "Bước i/n", dòng phiên bản ở 10.1, phụ đề màn thiền nằm thẳng trên tranh nền (không trên thẻ) có quầng giấy để đọc rõ trên vùng mây, lá sen:

- `text-shadow: 0 0 8px rgba(250, 244, 230, 0.95), 0 0 2px rgba(250, 244, 230, 0.9)`.
- Compose: `TextStyle(shadow = Shadow(color = #FAF4E6 @0,95, offset = Offset.Zero, blurRadius = 8 dp))`. Compose chỉ có một bóng mỗi `TextStyle`; lớp 2 px mờ bỏ được (đo trên ảnh không khác rõ). Gợi ý một hàm dùng chung trong `core:designsystem` trả `TextStyle` có quầng, để không chép số ở từng màn.
- Không dùng quầng cho chữ trên thẻ giấy, trên nền mực (4.11), trên trang đọc Tối.

## 6. Chữ: một font Lora

- Tệp: Lora 3.021 của nhà thiết kế (Cyreal, [cyrealtype/Lora-Cyrillic](https://github.com/cyrealtype/Lora-Cyrillic/releases/tag/v3.021), 22/10/2025), bản TTF tĩnh `Lora-Regular.ttf` (400), `Lora-Medium.ttf` (500), `Lora-SemiBold.ttf` (600), `Lora-Bold.ttf` (700). Google Fonts ghi Lora có subset `vietnamese` ([METADATA.pb](https://github.com/google/fonts/blob/main/ofl/lora/METADATA.pb)); đã kiểm cả 4 tệp có đủ 134 chữ cái tiếng Việt có dấu (hoa và thường) và các dấu câu `· – — “ ” ‘ ’ …`. Giấy phép SIL Open Font License 1.1 như Archivo.
- Đặt tên tài nguyên: `lora_regular.ttf`, `lora_medium.ttf`, `lora_semibold.ttf`, `lora_bold.ttf` trong `core:designsystem/src/commonMain/composeResources/font/`; xoá 5 tệp Archivo. Rule `compose-ui.md`: TTF tĩnh từng độ đậm, không dùng font variable.
- Kiểu chữ: giữ nguyên tên, cỡ và cao dòng của mọi `TextStyle` trong `Typography.kt` (bảng tự trích ở `docs/spec/README.md` mục "Kiểu chữ" đã dựng lại từ v2, cỡ không đổi); chỉ đổi họ font sang Lora. Nhóm `Number*`: Lora 700 (bản 14: Archivo ExtraCondensed 800); bỏ họ font số hẹp riêng. Số rộng hơn bản 14: kiểm các chỗ số lớn nằm trong khung cố định (tờ lịch 150 × 132, triện 96, đếm ngược thiền 72, bộ đếm pháp khí, hạt chuỗi) bằng ảnh preview.
- `eyebrow` (nhãn nhóm): Lora 700 12 / 16, giãn chữ 0,08 em, màu `Gold/Text` (bản 14: 600, 0,06 em, `Text/Muted`).
- Chữ giờ của vòng sen dùng chữ giao diện (Lora 700), không dùng kiểu số.
- Tiếng Việt: bản vẽ đo không đè dòng với dấu chồng ở các cao dòng hiện có; vẫn kiểm cỡ chữ 200 % (NFR-04).

## 7. Ánh xạ field `AppColors` sang v2

Field không có trong bảng giữ nguyên giá trị. Giá trị kèm độ đục là biến thể `<Màu>Alpha<NN>` trong `Colors.kt` (rule `compose-ui.md`: không `.copy(alpha)` trên màu theme).

| Field | Bản v2 |
|---|---|
| `ground`, `surfaceGlass`, `surfaceLine`, `surfaceTint`, `primary*`, `accentRed*`, `inkOnPrimary`, `text*`, `statusDanger`, `readerPaper` | Mục 1 |
| `glassFill` và `glass40`, `glass72` | Giấy 0,82 (cặp `#FDFAF2` / `#F9F3E4`) |
| `glass78`, `glass80`, `glass82`, `glass86`, `glassOpaque` | Giấy 0,94 |
| `glassSolid` | `#FCF8EE` |
| `glassBorder` | `#C09423` @0,34 |
| `glassSheen` | Bỏ (nền giấy đã là chuyển màu) |
| `glassHighlight` | Trắng @0,7 |
| `glassShadow` | `#5C4A1E` @0,10 (bán kính 22, lệch 8) |
| `glassTintPrimaryTop` / `Bottom` | `#4A7550` @0,14 / @0,06 |
| `glassTintRedTop` / `Bottom` | `#B4574A` @0,14 / @0,06 |
| `pickTop` / `pickMid` / `pickBottom` | `#FFFCF0` @0,97 / nội suy / `#F6ECD2` @0,95 |
| `pickPrimaryTop` / `Mid` / `Bottom` | `#ECF2E2` @0,97 / nội suy / `#DEE7D0` @0,95 |
| `pickBorder` | Viền kim loại 1,2 dp (mục 2), không còn màu đơn |
| `pickShadow` | `#5C4A1E` @0,16 |
| `primaryGradientTop` / `Bottom` | `GOLD_GRAD` 3 điểm (mục 4.1) |
| `primaryShadow` | `#2F5537` @0,28 |
| `divider` | `#C09423` @0,22 |
| `handle` | `#C09423` @0,45 |
| `tearLine` | `#C09423` @0,5 |
| `switchOffTrack` / `switchOffBorder` | `#FCF8EE` @0,85 / `#C09423` @0,5 |
| `radioOffFill` / `radioOffBorder` | `#FCF8EE` @0,85 / `#C09423` @0,55 |
| `sliderTrack` / `sliderTrackBorder` / `sliderThumbRing` | `#FCF8EE` @0,85 / `#C09423` @0,4 / viền kim loại |
| `sealRedBorder` / `sealRedInner` | `#B4574A` @0,85 / @0,55 |
| `sealPrimaryBorder` / `sealPrimaryInner` | `#4A7550` @0,85 / @0,55 |
| `dialOff*`, `dialInner*`, `dialOffLabel` | Mục 4.3 |
| `portraitRing` | Trắng @0,85 (giữ) |
| `navBorder` | `#C09423` @0,45 |
| `groundFade` | `#F3E8D2` @0,45 |
| `tieTop` | Bỏ (thẻ treo không còn dải đỏ, mục components) |
| `leafStripTop` / `leafStripBottom` | `GOLD_GRAD` |
| `perforationBorder` | `#C09423` @0,35 |
| `quoteMark` | `#B4574A` @0,85 |
| `readerTrack` | `#4A7550` @0,15 |
| `nightGround`, `nightGlow`, `nightText`, `lotusAlpha` | Bỏ |
| `nightEmber`, `flame`, `flameCore`, `flameGlow` | Giữ |
| Mới | `goldLight`, `goldMain`, `goldMid`, `goldDeep`, `goldText`, điểm dừng `METAL_RIM`, giấy (`paperTop` / `paperBottom` ở 0,82 / 0,86 / 0,94), dải thanh (`barTop`, `barBottom`, `barLine`), quầng chữ, lớp tối `#2A2618` |
