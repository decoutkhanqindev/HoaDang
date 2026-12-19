# Bản v2: thay đổi theo luồng và từng màn

Giữ nguyên 12 luồng, 94 màn, điều hướng, nội dung và logic (Khang duyệt 12 luồng ngày 19/12/2026). Mọi màn đổi chung: nền tranh đứng yên, thẻ giấy viền vàng nhạt, font Lora, men ngọc / sen hồng / vàng kim, icon màu từ 20 dp, chữ trên tranh có quầng ([`tokens.md`](tokens.md), [`components.md`](components.md)). Bảng dưới chỉ ghi phần riêng của từng màn ngoài phần chung đó.

- Spec từng màn (điều hướng, bố cục có toạ độ, kiểu chữ, token màu, thao tác, chuỗi, trợ năng): phần "(tự trích)" của `docs/spec/flow-NN-*.md`, đã dựng lại từ bản vẽ v2 ngày 19/12/2026 (`spec_build.py --fresh`). Phần viết tay (mục đích, trạng thái, dữ liệu, tương tác, Android / iOS) không đổi vì logic không đổi.
- Ảnh màn v2: `docs/design/screens/NN.MM_<Tên>.png` (đã thay ảnh bản 14 cùng tên). Ảnh so sánh bản 14 / v2 từng luồng: `~/reskin/figma-reskin/x-spiritual-v2/_review/flow-NN.png` (ngoài repo, 2–5 MB mỗi ảnh).
- Sơ đồ luồng: `docs/design/user-flow/flow-NN.png` (dựng lại bằng ảnh v2).

## Luồng 1. Lần đầu mở app (6 màn)

| Màn | Riêng của màn |
|---|---|
| 1.1 Mở app | Nền tranh thay hai hoa sen nở; dấu app mới (`AppLogo`, icon đèn sen men ngọc). Trình tự mở đầu theo [`motion.md`](motion.md) mục 2 |
| 1.2 Chào | Chữ trên tranh có quầng |
| 1.3 Cỡ chữ | Tờ lịch nhỏ (`AppMiniLeaf`) theo chất liệu tờ lịch mới; ô chọn cỡ là thẻ chọn men ngọc |
| 1.4 Điều quan tâm | Thẻ chọn (`AppOptionRow`): icon màu 26 (`hd_calendar`, `hd_practice`) |
| 1.5 Bật nhắc | Hàng có icon màu 32 (`hd_moon_full`, `hd_festival`, `hd_portrait`); thông báo mẫu có dấu app mới |
| 1.6 Gợi ý widget | Điện thoại mẫu: widget theo theme mới; hình nền giả của máy giữ màu xanh tím |

## Luồng 2. Hôm nay (8 màn)

| Màn | Riêng của màn |
|---|---|
| 2.1 Hôm nay | Tờ lịch khung vàng, dải men ngọc, hai đinh tán vàng; vòng giờ cánh men ngọc; "Tu tập hôm nay": 3 thẻ icon màu 40 (`hd_mo`, `hd_sutra`, `hd_bodhi`), bỏ dải đỏ; thẻ câu mỗi ngày dấu “ sen hồng |
| 2.2 Hôm nay · cuộn | Dải thanh trên `bar_band` giấy |
| 2.3 Hôm nay · ngày khác | Triện "NGÀY RẰM" sen; chip "Hôm nay" trên thanh trên |
| 2.4 Chọn ngày | Sheet giấy 0,94; ngày chọn là ô chọn men ngọc; nút "Xem ngày này" men ngọc viền vàng |
| 2.5 Chi tiết ngày | Màn dài: nội dung cuộn trên tranh đứng yên; chip sao tốt (men ngọc), sao xấu (sen) |
| 2.6 Chia sẻ tờ lịch | Khung ảnh chia sẻ nền tranh, dấu app mới ở chân; ảnh PNG xuất ra cũng có tranh |
| 2.7 Chia sẻ câu mỗi ngày | Như 2.6 |
| 2.8 Hôm nay · chưa bật nhắc | Thẻ "Nhắc mùng 1, rằm đang tắt" pha sen; nút "Bật nhắc" men ngọc |

## Luồng 3. Lịch tháng, đổi ngày (7 màn)

| Màn | Riêng của màn |
|---|---|
| 3.1 Lịch tháng | Hàng thứ Lora 700; ngày chọn men ngọc; chủ nhật, cánh giỗ, chấm rằm theo token mới; dấu cờ lễ là icon nét 11 dp |
| 3.2 Lịch · ngày có giỗ | Thẻ giỗ (`AppMemorialCard`) giấy; khung ảnh thờ mới |
| 3.3 Chọn tháng, năm | Bánh xe: dải chọn kem viền vàng |
| 3.4–3.6 Đổi ngày | Nút chuyển chiều (`AppSegmentedTabs`) ô chọn kem; lỗi 3.6 chữ đỏ `Status/Danger` |
| 3.7 Ngày lễ trong năm | Màn dài, cuộn trên tranh đứng yên |

## Luồng 4. Ngày giỗ, sự kiện (12 màn)

| Màn | Riêng của màn |
|---|---|
| 4.1 Ngày giỗ và sự kiện | Thẻ giỗ giấy; khung ảnh thờ thanh treo vàng kim |
| 4.2 Trống | Khung ảnh thờ mặc định (đèn hoa sen màu) + triện "+" sen |
| 4.3 Thêm mới (sheet) | Hàng icon màu `hd_portrait` |
| 4.4 Thêm ngày giỗ | Ô nhập giấy bo 14; khung ảnh mặc định đèn sen màu |
| 4.5, 4.6 Sheet ngày âm, nhắc | Bánh xe, chip theo chất liệu mới |
| 4.7 Trang ngày giỗ | Ô sắm lễ: triện sen khi đánh dấu, ô trống viền vàng |
| 4.8 Thêm sự kiện | Như 4.4 |
| 4.9 Xoá (sheet) | Nút xoá bo 16 |
| 4.10 Có ảnh | Ảnh mẫu trong khung vòm |
| 4.11 Canh khung ảnh | Nền tranh phủ mực 0,84 (thay nền đêm); chữ kem `#F3EBD8`, nút "Xong" `#F6DD79`; không quầng chữ |
| 4.12 Ảnh người đã khuất (sheet) | Hàng "Gỡ ảnh": icon nét 24 `accentRedDeep`, chữ `accentRedDeep` |

## Luồng 5. Lễ Việt, văn khấn (9 màn)

| Màn | Riêng của màn |
|---|---|
| 5.1 Dịp lễ | Thẻ dịp lễ giấy; nút Văn khấn / Sắm lễ icon màu (`hd_scroll`, `hd_tray`) |
| 5.2, 5.3 Trang dịp lễ | Ô đánh dấu sắm lễ: triện sen / ô viền vàng; chip Mâm mặn / chay |
| 5.4 Văn khấn | Nhóm văn khấn icon màu 32: "Mùng 1 và rằm" `hd_moon_full`, "Tết" `hd_tray` (bản 14: `sparkle`), "Tiết lễ trong năm" `hd_festival`, "Giỗ" `hd_portrait`, thần linh `hd_incense`, chùa `hd_bell` |
| 5.5, 5.6 Tìm | Ô tìm giấy bo 26; 5.6 kính lúp 44 men ngọc |
| 5.7 Nhóm văn khấn | Hàng icon màu `hd_scroll` |
| 5.8 Văn khấn mùng 1 | Trang đọc nền Sáng trên tranh (tokens 4.6); thanh trên chữ mực |
| 5.9 Chưa có tín chủ | Thẻ nhắc nhập tín chủ pha men ngọc |

## Luồng 6. Màn đọc (7 màn)

| Màn | Riêng của màn |
|---|---|
| 6.1 Màn đọc | Trang Sáng `#FFFDF7` @0,97 trên tranh |
| 6.2 Cài đặt đọc (sheet) | Ô mẫu 3 nền: Sáng `#FFFDF7`, Ngà `#F1E2C0`, Tối `#26281E` |
| 6.3 Nền ngà | Trang `#F1E2C0` @0,97, chữ `#2E2414` |
| 6.4 Nền tối | Trang tối `#2A2C22` → `#1E2018`, chữ kem `#ECE3CB`; thanh trên vẫn chữ mực vì nằm trên tranh; không quầng chữ trong trang |
| 6.5–6.7 | Sheet giấy; thẻ "tiếp tục đọc" giấy |

## Luồng 7. Gõ mõ, chuỗi hạt (11 màn)

| Màn | Riêng của màn |
|---|---|
| 7.1 Tu tập | Hàng "đang dở" icon màu 32 (`hd_mala`, `hd_sutra`); thẻ tu tập mới: icon màu 52, bỏ dải đỏ, thẻ rộng xếp ngang; chuỗi hạt dùng `hd_mala` |
| 7.2, 7.3 Gõ mõ | Vòng 108 chấm: chấm đã gõ men ngọc viền vàng, chưa gõ giấy viền vàng nhạt, hạt mẫu châu sen viền vàng. Hình mõ gỗ vẽ 200 × 200 (bản vẽ `screens_core._mo()`, giống bản 14): núm 28 × 20 xuyên tâm `#D69A5F` → `#87501F`; thân 156 × 124 xuyên tâm tại (34 %, 28 %) `#E0AD76` → `#B4733B` 44 % → `#7A431D`, bóng trong `-8 -12 22` `#3C1C08` @0,45 và bóng ngoài `0 14 22` `#462C14` @0,25; vệt sáng 52 × 18 `#FFECCD` @0,32 nghiêng −18°; khe 116 × 16 dọc `#3A1C08` → `#5A2D10`. Code hiện phóng to icon nét (nợ từ M7-8a): vẽ theo bản vẽ ở R3. Tab "Chuông", "Khánh": bản vẽ không có hình riêng, dùng icon màu `hd_bell` / `hd_khanh` 160 dp |
| 7.4, 7.5 Sheet | Chip, bộ tăng giảm theo chất liệu mới |
| 7.6 Đạt mục tiêu | Thẻ "Đã đủ 108 lần" giấy |
| 7.7–7.9 Chuỗi hạt | Hạt men ngọc viền vàng (đã lần), kem viền vàng (chưa lần); 7.9 thẻ tạm dừng giấy |
| 7.10, 7.11 Sheet | Hàng "Chuông khi tròn chuỗi" icon màu `hd_bell` |

## Luồng 8. Tủ kinh (4 màn)

| Màn | Riêng của màn |
|---|---|
| 8.1–8.4 | Hàng, thẻ bài kinh icon màu (`hd_sutra`, `hd_scroll`); 8.3 trang bài kinh như màn đọc |

## Luồng 9. Thiền, chuông chánh niệm (11 màn)

| Màn | Riêng của màn |
|---|---|
| 9.1 Chuẩn bị | Hàng "Tiếng chuông" icon màu `hd_bell`; chip thời lượng chọn men ngọc |
| 9.2, 9.3 Sheet | Chất liệu mới |
| 9.4 Đếm ngược | Bản sáng: tranh + giấy 0,42; vòng 200 dp khung vàng, số `Primary/Deep` 700 |
| 9.5 Đang thiền | Bản sáng; nhang khói màu mực nhạt; giờ còn lại `Primary/Deep`; nút tạm dừng men ngọc viền vàng; "Kết thúc" nút chữ men ngọc |
| 9.6 Tạm dừng | Như 9.5, giờ mờ 55 % |
| 9.7 Kết thúc (sheet) | Lớp phủ giấy 0,94; "Kết thúc" sen đậm |
| 9.8 Xong | Bản sáng; nút "Xong" là nút chính |
| 9.9 Chuông chánh niệm | Chất liệu mới |
| 9.10 Quyền báo thức chính xác | Chất liệu mới |
| 9.11 Thông báo chuông | Màn khoá của máy giữ hình nền giả; thông báo có dấu app mới |

## Luồng 10. Cài đặt, dữ liệu (9 màn)

| Màn | Riêng của màn |
|---|---|
| 10.1 Cài đặt | "Hiển thị": phụ đề chỉ còn cỡ chữ ("Cỡ chữ Lớn"), bỏ "· giao diện theo máy"; icon "Thông báo" `hd_bell`, "Widget" `hd_today`, "Nội dung" `hd_sutra` (icon màu 32); hàng còn lại huy hiệu men ngọc cho icon nét; dòng phiên bản có quầng |
| 10.2 Hiển thị | Bỏ nhóm "GIAO DIỆN" (Sáng / Tối / Theo máy) và chuỗi đi kèm (Khang đồng ý 19/12/2026) |
| 10.3 Cài đặt thông báo | Hàng icon màu (`hd_moon_full`, `hd_festival`, `hd_portrait`, `hd_bell`) |
| 10.4 Nhắc dịp lễ | Hàng đầu icon màu `hd_festival` |
| 10.5–10.7 | Chất liệu mới |
| 10.8 Nội dung | Hàng nguồn icon màu (`hd_scroll`, `hd_sutra`, `hd_festival`, `hd_calendar`) |
| 10.9 Giới thiệu | Dấu app mới; "Giấy phép mã nguồn mở": "Phông chữ Lora" thay Archivo |

## Luồng 11. Widget, thông báo (4 màn)

| Màn | Riêng của màn |
|---|---|
| 11.1 Cài đặt widget | Xem trước widget theo theme mới; vẫn có nền Tối của widget |
| 11.2 Widget Android | Widget Glance theo theme mới (dải men ngọc, nền giấy); hình nền giả của máy giữ màu xanh tím |
| 11.3 Widget iPhone | WidgetKit như 11.2; font Lora |
| 11.4 Thông báo mẫu | Icon nhỏ Android và dấu app mới |

## Luồng 12. Bản 2 (mẫu) (6 màn)

Không thuộc đợt code bản 1. Bản vẽ đã theo theme mới (trang đọc, thanh đọc to, sheet), dùng khi làm bản 2.
