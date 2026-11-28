# Hoa Đăng: user flow và danh sách màn (bản 1)

Phạm vi: bản 1 trong PRD (F01–F12), 88 màn trong 11 luồng (82 màn ban đầu; ngày 28/11/2026 thêm 3 màn chuỗi hạt và 3 màn ảnh người đã khuất), và luồng 12 gồm 6 màn mẫu của bản 2 (đọc to có lặp biến, âm nền khi thiền). Bản 2 (F13–F20) và P2 làm sau, chỉ ghi chỗ sẽ gắn vào. App làm cho cả Android và iOS: chỗ hai bên khác nhau ở mục "Khác nhau giữa Android và iOS".

Cách đọc:

- Mã màn `luồng.thứ tự` (vd `2.5`); tên là tên composable khi code: `XxxScreen` là màn (một `AppDestination`), `XxxSheet` / `XxxDialog` là lớp nằm trên màn trước, không phải destination.
- `→ 4.7` là điều hướng khi bấm; `[hệ thống]` là bước của hệ điều hành (hỏi quyền, bảng chia sẻ, chọn file).
- Màn có hậu tố `· <trạng thái>` là trạng thái khác của cùng màn, vẽ riêng để dev thấy.
- Chữ trong thiết kế là mẫu; nội dung thật lấy từ gói nội dung và bộ tính âm lịch.
- Dữ liệu mẫu tính bằng thuật toán âm lịch của dự án cho ngày 08/12/2026: thứ Ba, 30/10 năm Bính Ngọ, ngày Bính Thìn, tháng Kỷ Hợi, tiết Đại tuyết; mai (09/12) là mùng 1 tháng 11; giỗ mẫu 8/11 âm rơi vào thứ Tư 16/12.

## Bản vẽ

- Canvas Design (94 màn, mỗi luồng một hàng, đánh số như bảng dưới; style guide có bộ icon riêng và icon app; hàng "Giao diện tối (mẫu)" 8 màn): [x-spiritual · Lịch bloc xanh đỏ](https://claude.ai/artifact/HGA1j49kXZuyk3MiKETakj). Link riêng tư, người khác mở được khi Khang chia sẻ từ menu Share.
- Sơ đồ từng luồng có ảnh màn: [`user-flow/flow-01.png`](user-flow/flow-01.png) tới [`flow-12.png`](user-flow/flow-12.png); các luồng và lối đi giữa chúng: [`user-flow/flow-overview.png`](user-flow/flow-overview.png).
- Ảnh từng màn: [`screens/`](screens/), tên `<luồng>.<màn>_<Tên>.png` (vd `07.07_Mala.png`).
- Điều hướng cho máy đọc: [`flow.json`](flow.json) (`screens[].actions`: nút → màn đích, kể cả cạnh tự chuyển, cử chỉ).
- Chuyển động, tương tác, rung, chuyển động vật lý: [`motion-spec.md`](motion-spec.md).
- Icon riêng và tài nguyên hình cho Android + iOS (danh sách, nơi dùng, tệp xuất sẵn, script kiểm đủ cặp): [`assets.md`](assets.md).
- Nguồn thiết kế (sửa ở đây rồi sinh lại ảnh và canvas): `~/reskin/figma-reskin/x-spiritual/` (`lib.py`, `screens_*.py`, `app.json`).

## 0. Sitemap

Thanh tab dưới (bản 1 có 4 tab, PRD 6.2): **Hôm nay · Lịch · Lễ Việt · Tu tập**. Bản 2 thêm tab **Nghe** (F13, F14). Cài đặt mở từ nút ở góc trên màn Hôm nay.

```
App
├── Lần đầu mở app (1): Chào → Cỡ chữ → Điều quan tâm → Bật nhắc → Gợi ý widget
├── Tab Hôm nay (2): tờ lịch ngày · thẻ Sắp tới · lối tắt tu tập · câu mỗi ngày
│   ├── Chi tiết ngày (lịch vạn sự) · Chọn ngày · Chia sẻ ảnh
│   └── Cài đặt (10) → Hiển thị · Thông báo · Thông tin tín chủ · Widget (11) · Dữ liệu · Nội dung · Giới thiệu
├── Tab Lịch
│   ├── Lịch tháng (3): lưới âm dương · đổi ngày · ngày lễ, nghỉ lễ
│   └── Ngày giỗ và sự kiện (4): danh sách · thêm / sửa · trang ngày giỗ
├── Tab Lễ Việt (5)
│   ├── Dịp lễ: danh sách · trang dịp lễ (ý nghĩa, sắm lễ, bài khấn)
│   └── Văn khấn: nhóm · tìm · bài khấn → Màn đọc (6)
└── Tab Tu tập (7)
    ├── Gõ mõ, chuông, khánh · Chuỗi hạt (7)
    ├── Tủ kinh (8) → Màn đọc (6)
    └── Thiền · Chuông chánh niệm (9)
Ngoài app: widget và thông báo (11) mở thẳng tới đúng màn
```

## 1. Lần đầu mở app (PRD 6.3)

Đặc tả để code: [`flow-01-onboarding`](../spec/flow-01-onboarding.md), [`P6-3-lan-dau-mo-app`](../features/P6-3-lan-dau-mo-app.md).

Tối đa 5 bước (1.2–1.6), bước nào cũng có "Bỏ qua"; không đăng ký, không hỏi số điện thoại.

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 1.1 | `SplashScreen` | Dấu app (tờ lịch có đèn hoa sen), tên "Hoa Đăng" | Tự chuyển: lần đầu → 1.2; các lần sau → 2.1 |
| 1.2 | `WelcomeScreen` | Tên "Hoa Đăng", một câu giá trị, minh hoạ tờ lịch | "Bắt đầu" → 1.3; "Bỏ qua" → 2.1 |
| 1.3 | `TextSizeScreen` | Bước 1/4: 3 mức cỡ chữ (Vừa, Lớn, Rất lớn), xem trước tờ lịch; mặc định theo cỡ chữ của máy | "Tiếp tục" → 1.4; "Bỏ qua" → 1.4 |
| 1.4 | `InterestsScreen` | Bước 2/4: "Lịch và lễ" / "Tu tập" / "Cả hai" (chọn 1), dùng để sắp thẻ trên Hôm nay | "Tiếp tục" → 1.5; "Bỏ qua" → 1.5 |
| 1.5 | `RemindersIntroScreen` | Bước 3/4: giải thích nhắc mùng 1, rằm, dịp lễ, kèm thông báo mẫu "Mai là mùng 1 tháng 11, thứ Tư" | "Bật nhắc" → [hệ thống: quyền thông báo] → 1.6 (cho hay từ chối đều đi tiếp); "Để sau" → 1.6 |
| 1.6 | `WidgetIntroScreen` | Bước 4/4: ảnh widget trên màn hình chính và 3 bước thêm widget theo nền tảng | "Xong" → 2.1; "Bỏ qua" → 2.1 |

Chuyển động: vào mỗi màn 1.1–1.6, phần tử hiện theo trình tự (hoa sen nền, minh hoạ, tiêu đề, nội dung, nút), không bày sẵn; hai hoa sen nở ra rồi lắng thành nền tĩnh sau kính. 1.1 có hoạt cảnh mở đầu rồi chuyển liền sang 1.2 (lần đầu) hoặc 2.1. Đi tiếp và quay lại giữa các bước đều có chuyển cảnh. Thời lượng, easing, bản giảm chuyển động: [`motion-spec.md`](motion-spec.md) mục 6.

## 2. Hôm nay (F01, PRD 6.4)

Đặc tả để code: [`flow-02-today`](../spec/flow-02-today.md), [`F01-hom-nay`](../features/F01-hom-nay.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 2.1 | `TodayScreen` | Thanh trên: "Hôm nay", nút Cài đặt. Tờ lịch: thứ, ngày dương rất to, tháng năm; ngày âm to ("30 tháng 10", "năm Bính Ngọ"); can chi ngày, tháng; tiết khí; nhãn ngày hoàng đạo / hắc đạo; 6 giờ hoàng đạo | Chạm ngày dương → 2.4; vuốt trái / phải → 2.3; "Xem chi tiết ngày" → 2.5; nút chia sẻ → 2.6; Cài đặt → 10.1 |
| 2.2 | `TodayScreen · cuộn` | Thẻ "Sắp tới" (tối đa 3): "Mai là mùng 1 tháng 11"; "Giỗ bà nội, còn 8 ngày"; dịp lễ trong 14 ngày (không có ở ngày mẫu). Lối tắt: Gõ mõ, Tụng kinh, Thiền. Câu mỗi ngày | Thẻ mùng 1 → 5.8 (văn khấn mùng 1); thẻ giỗ → 4.7; thẻ dịp lễ → 5.2; Gõ mõ → 7.2; Tụng kinh → 8.1; Thiền → 9.1; chia sẻ câu → 2.7 |
| 2.3 | `TodayScreen · ngày khác` | Tờ lịch của ngày đã vuốt tới, hiện nút "Hôm nay" | "Hôm nay" → 2.1 |
| 2.4 | `DatePickerSheet` | Lưới tháng nhỏ có số âm; chuyển qua lại chọn theo dương / theo âm | "Xem" → 2.3 |
| 2.5 | `DayDetailScreen` | Lịch vạn sự của một ngày: ngày dương, âm, can chi, tiết khí, ngày hoàng đạo / hắc đạo, trực, sao tốt, sao xấu, giờ hoàng đạo kèm khung giờ, việc nên làm, việc nên tránh, tuổi xung; dòng "Nội dung mang tính tham khảo" | "Tạo sự kiện ngày này" → 4.8; ngày là mùng 1 / rằm thì có "Văn khấn" → 5.8 |
| 2.6 | `ShareDaySheet` | Xem trước ảnh tờ lịch | "Chia sẻ" → [hệ thống: bảng chia sẻ]; "Lưu ảnh" |
| 2.7 | `ShareQuoteSheet` | Xem trước ảnh câu mỗi ngày | Như 2.6 |
| 2.8 | `TodayScreen · chưa bật nhắc` | Thẻ "Bật nhắc mùng 1, rằm" khi người dùng đã từ chối quyền thông báo | "Bật" → [hệ thống: quyền, hoặc cài đặt của máy nếu không hỏi lại được]; "Ẩn" |

Thứ tự khối thẻ "Sắp tới" và lối tắt đổi theo lựa chọn ở 1.4. Hôm nay có tối đa 1 thẻ giới thiệu tính năng mới.

## 3. Lịch tháng và đổi ngày (F02)

Đặc tả để code: [`flow-03-calendar`](../spec/flow-03-calendar.md), [`F02-lich-thang-doi-ngay`](../features/F02-lich-thang-doi-ngay.md).

Tab Lịch có 2 phần, chọn bằng nút chuyển trên cùng: **Lịch tháng** (luồng 3) và **Ngày giỗ và sự kiện** (luồng 4).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 3.1 | `CalendarScreen` | Tháng năm; lưới: số dương to, số âm nhỏ, mùng 1 ghi kèm tháng âm ("1/11"); màu riêng cho rằm và mùng 1, ngày lễ, ngày giỗ, ngày nghỉ lễ, có chú thích; dưới lưới là tóm tắt ngày đang chọn | Chạm tháng năm → 3.3; nút đổi ngày → 3.4; "Ngày lễ" → 3.7; vuốt ngang đổi tháng; chạm tóm tắt ngày → 2.5 |
| 3.2 | `CalendarScreen · ngày có giỗ` | Chọn 16/12: tóm tắt ngày có thẻ "Giỗ bà nội (8/11 âm)" | Thẻ giỗ → 4.7 |
| 3.3 | `MonthYearPickerSheet` | Chọn tháng, năm | "Xong" → 3.1 |
| 3.4 | `DateConverterScreen` | Chế độ Dương → Âm: nhập ngày dương; kết quả: ngày âm (ghi "nhuận" nếu có), thứ, can chi ngày, tháng, năm | "Tạo ngày giỗ vào ngày này" → 4.4; "Tạo sự kiện" → 4.8 |
| 3.5 | `DateConverterScreen · âm → dương` | Chọn ngày, tháng, năm âm; công tắc "Tháng nhuận" chỉ bật được khi năm đó có nhuận ở tháng đó | Như 3.4 |
| 3.6 | `DateConverterScreen · ngày không tồn tại` | Báo lỗi rõ: ngày 30 của tháng thiếu, hoặc tháng nhuận không có trong năm đó | Sửa lại ô nhập |
| 3.7 | `HolidaysScreen` | Ngày lễ và ngày nghỉ lễ năm nay (dương và âm), nhãn "Nghỉ lễ", dòng "Cập nhật ngày …" | Chạm dịp lễ truyền thống → 5.2 |

## 4. Ngày giỗ và sự kiện (F04)

Đặc tả để code: [`flow-04-memorials`](../spec/flow-04-memorials.md), [`F04-nhac-gio`](../features/F04-nhac-gio.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 4.1 | `MemorialsScreen` | Người đã khuất: khung ảnh thờ nhỏ (ảnh riêng, hoặc đèn hoa sen khi chưa đặt ảnh), tên, quan hệ, ngày giỗ năm nay (âm và dương), loại giỗ, "còn N ngày", sắp theo ngày gần nhất; mục "Sự kiện khác" (sinh nhật âm lịch, kỷ niệm) | Nút "+" → 4.3; chạm người → 4.7; chạm sự kiện → 4.8 |
| 4.2 | `MemorialsScreen · trống` | "Chưa có ngày giỗ nào", giải thích ngắn | "Thêm ngày giỗ" → 4.4 |
| 4.3 | `AddMemorialSheet` | Chọn loại cần thêm | "Ngày giỗ" → 4.4; "Sự kiện" → 4.8 |
| 4.4 | `DeceasedFormScreen` | Họ tên; quan hệ (Ông, Bà, Cha, Mẹ…); ngày mất theo âm (mặc định) hoặc "Tôi chỉ biết ngày dương" (app tự đổi, hiện kết quả âm); năm mất để tính giỗ đầu / giỗ hết; nhắc mặc định trước 7 ngày lúc 9:00 và chiều hôm trước lúc 18:00; ảnh (tuỳ chọn, mục "Ảnh người đã khuất" dưới bảng), ghi chú (món cúng, nơi thờ) tuỳ chọn | "Chọn ảnh" hoặc chạm khung ảnh → [hệ thống] bộ chọn ảnh → 4.11; ô ngày âm → 4.5; ô nhắc → 4.6; "Lưu" → 4.7 kèm thông báo nhỏ "Đã lưu, sẽ nhắc trước 7 ngày" |
| 4.5 | `LunarDatePickerSheet` | Chọn ngày, tháng (có "nhuận" khi năm đó có), năm âm; hiện ngày dương tương ứng | "Xong" → màn trước |
| 4.6 | `ReminderSheet` | Nhắc trước 1–30 ngày, giờ nhắc; nhắc thêm chiều hôm trước | "Xong" → màn trước |
| 4.7 | `MemorialScreen` | Trang ngày giỗ: ảnh trong khung ảnh thờ, tên, loại giỗ năm nay; ngày giỗ âm và dương năm nay, "còn 8 ngày"; nút văn khấn đúng loại giỗ; danh sách sắm lễ đánh dấu được; ghi chú | Văn khấn → 5.8; "Sửa" → 4.4; "Xoá" → 4.9 |
| 4.8 | `EventFormScreen` | Tên sự kiện; ngày theo âm hoặc dương; lặp hằng năm hay không; nhắc | Ô nhắc → 4.6; "Lưu" → 4.1 |
| 4.9 | `DeleteMemorialSheet` | "Xoá ngày giỗ của Bà nội? Lời nhắc cũng bị xoá." | "Xoá" → 4.1; "Huỷ" |
| 4.10 | `DeceasedFormScreen · có ảnh` | Khung ảnh thờ có ảnh đã chọn; "Đổi ảnh", "Canh khung"; dòng "Ảnh chỉ lưu trên máy này, có trong file sao lưu" | Chạm ảnh hoặc "Đổi ảnh" → 4.12; "Canh khung" → 4.11 |
| 4.11 | `PortraitCropScreen` | Nền đêm; ảnh lớn dưới khung vòm 4:5, ngoài khung tối đi, lưới chia ba; kéo để di chuyển, chụm hai ngón để phóng to; "Xoay", "Đặt lại"; dòng "Ảnh được thu nhỏ, bỏ thông tin vị trí và chỉ lưu trên máy này" | "Dùng ảnh này" / "Xong" → 4.10; "Huỷ" → màn trước, ảnh cũ giữ nguyên |
| 4.12 | `PortraitSheet` | "Chọn ảnh khác", "Canh lại khung", "Gỡ ảnh" (về đèn hoa sen) | Chọn ảnh khác → [hệ thống] bộ chọn ảnh → 4.11; Canh lại khung → 4.11; Gỡ ảnh → 4.4 kèm toast "Hoàn tác" |

Ảnh người đã khuất (bản 1, P0):

- Chỉ chọn từ thư viện ảnh của máy bằng bộ chọn của hệ điều hành, không xin quyền: Android Photo Picker, iOS PHPicker (`docs/tech-design.md` mục 13.3). Bản 1 không chụp ảnh trong app, nên không cần quyền camera.
- Khung ảnh thờ: thanh treo xanh (mô-típ tờ lịch bloc), viền kính, ô ảnh vòm tỉ lệ 4:5. Chưa có ảnh thì hiện đèn hoa sen thắp sáng; không dùng hình người mẫu hay bóng người.
- Ảnh được cắt theo khung, thu nhỏ còn 960 × 1 200 px, bỏ thông tin vị trí, lưu trong bộ nhớ riêng của app; có trong file sao lưu (công tắc "Kèm ảnh", bật sẵn).
- Ảnh hiện ở 4.1 (nhỏ), 4.4 / 4.10 (vừa), 4.7 (lớn). Đen trắng cho ảnh cũ là P1; chụp ảnh trong app là P2.
- Trình đọc màn hình: khung ảnh đọc "Ảnh của Bà nội", chạm để đổi; khung trống đọc "Chọn ảnh".

## 5. Lễ Việt và văn khấn (F06, F07)

Đặc tả để code: [`flow-05-rites`](../spec/flow-05-rites.md), [`F06-le-viet-theo-dip`](../features/F06-le-viet-theo-dip.md), [`F07-van-khan`](../features/F07-van-khan.md).

Tab Lễ Việt có 2 phần: **Dịp lễ** và **Văn khấn**.

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 5.1 | `FestivalsScreen` | Dịp lễ trong năm (Phụ lục A) xếp theo gần nhất: tên, ngày âm, ngày dương năm nay, "còn N ngày"; dịp trong 14 ngày tới nổi bật; dịp đã qua mờ ở cuối | Chạm dịp → 5.2 |
| 5.2 | `FestivalScreen` | Ý nghĩa ngắn; thời gian âm và dương năm nay; sắm lễ dạng danh sách đánh dấu, có chuyển "Mâm chay / Mâm mặn" khi phù hợp; bài khấn liên quan; lưu ý; công tắc nhắc dịp này | Bài khấn → 5.8 |
| 5.3 | `FestivalScreen · đã đánh dấu` | Vài mục sắm lễ đã đánh dấu (giữ tới hết ngày lễ) | |
| 5.4 | `PrayersScreen` | Ô tìm; Yêu thích; Xem gần đây; các nhóm theo Phụ lục B (Mùng 1 và rằm, Tết, Tiết lễ trong năm, Giỗ, Nhà cửa và làm ăn, Gia đình, Thần linh trong nhà, Đi lễ chùa đình đền) | Ô tìm → 5.5; nhóm → 5.7; bài → 5.8 |
| 5.5 | `PrayerSearchScreen` | Tìm không dấu: "van khan ram" ra "Văn khấn rằm" ở đầu | Kết quả → 5.8 |
| 5.6 | `PrayerSearchScreen · không có kết quả` | Gợi ý xem theo nhóm | Nhóm → 5.7 |
| 5.7 | `PrayerCategoryScreen` | Danh sách bài trong nhóm | Bài → 5.8 |
| 5.8 | `PrayerScreen` | Mở trong màn đọc chung (luồng 6). Ba phần: "Dùng khi nào", "Sắm lễ" (thu gọn được), "Lời khấn"; ngày âm và năm can chi đã điền sẵn và tô nhẹ; họ tên, địa chỉ tín chủ nếu đã nhập, thiếu thì "…"; yêu thích; chia sẻ dạng chữ | "Điền theo ngày khác" → 2.4; Aa → 6.2 |
| 5.9 | `PrayerScreen · chưa có thông tin tín chủ` | Thẻ "Thêm họ tên, địa chỉ để điền sẵn vào lời khấn" | "Thêm" → 10.5 |

## 6. Màn đọc chung (F08)

Đặc tả để code: [`flow-06-reader`](../spec/flow-06-reader.md), [`F08-man-doc`](../features/F08-man-doc.md).

Dùng cho văn khấn (5.8) và kinh (8.3). Nhớ vị trí đang đọc và cài đặt đọc cho mọi bài; chạy offline.

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 6.1 | `ReaderScreen` | Thanh trên: quay lại, mục lục, Aa, thêm; nội dung bài, nền sáng | Mục lục → 6.5; Aa → 6.2; "Báo sai chữ" → 6.6 |
| 6.2 | `ReaderSettingsSheet` | Cỡ chữ A- / A+ (5 mức, cộng thêm vào cỡ chữ của máy); nền Sáng / Ngà / Tối; giãn dòng 3 mức; công tắc "Giữ màn hình sáng khi đọc" | Đổi ngay trên màn đọc phía sau |
| 6.3 | `ReaderScreen · nền ngà` | | |
| 6.4 | `ReaderScreen · nền tối` | | |
| 6.5 | `TocSheet` | Mục lục của bài dài | Chạm mục → nhảy tới đoạn |
| 6.6 | `ReportTypoSheet` | Đoạn đang xem (trích), ô ghi chú; gửi kèm mã bài và phiên bản nội dung; không cần tài khoản | "Gửi qua email" / "Gửi qua biểu mẫu" → [hệ thống] |
| 6.7 | `ReaderScreen · tiếp tục đọc` | Mở lại bài đang đọc dở: thanh "Tiếp tục từ đoạn …" | "Tiếp tục"; "Đọc từ đầu" |

## 7. Tu tập: gõ mõ, chuông, chuỗi hạt (F09)

Đặc tả để code: [`flow-07-practice`](../spec/flow-07-practice.md), [`F09-go-mo-chuoi-hat`](../features/F09-go-mo-chuoi-hat.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 7.1 | `PracticeScreen` | Tab Tu tập: "Đang làm dở" (chuỗi hạt đang tạm dừng, bài đang đọc dở); thẻ Gõ mõ, Chuỗi hạt, Tủ kinh, Thiền, Chuông chánh niệm, mỗi thẻ có một dòng trạng thái của hôm nay | Gõ mõ → 7.2; Chuỗi hạt → 7.7; chuỗi hạt dở → 7.9; Tủ kinh → 8.1; Thiền → 9.1; Chuông chánh niệm → 9.9; bài đọc dở → 6.7 |
| 7.2 | `InstrumentScreen` | Pháp khí lớn ở giữa, chạm để gõ (hiệu ứng và rung nhẹ); số lần hôm nay và tổng; mục tiêu (vd 54 / 108) | Chọn pháp khí → 7.4; "Tự gõ" → 7.3; mục tiêu → 7.5; đặt lại đếm |
| 7.3 | `InstrumentScreen · tự gõ` | Đang tự gõ, thanh nhịp từ rất chậm tới rất nhanh, nút dừng; dòng nhỏ "Chỉ gõ khi màn hình đang mở" (bản 1) | "Dừng" → 7.2 |
| 7.4 | `InstrumentPickerSheet` | Mõ (3 tiếng), Chuông (3), Khánh (1), nghe thử; thanh "Âm lượng pháp khí" (âm lượng riêng của app, không đổi âm lượng của máy); công tắc "Tắt tiếng" (chỉ còn rung và hình); iOS có công tắc "Vẫn kêu khi gạt im lặng" | Chọn → 7.2 |
| 7.5 | `GoalSheet` | 21 / 54 / 108 / 1080 / tuỳ chỉnh | Chọn → 7.2 |
| 7.6 | `InstrumentScreen · đạt mục tiêu` | Thông điệp nhẹ "Đã đủ 108 lần" | "Tiếp tục"; "Đặt lại" |
| 7.7 | `MalaScreen` | Câu niệm đang chọn (ẩn được); số đếm "42 / 108", vòng thứ mấy, hôm nay bao nhiêu hạt, bao nhiêu phút. Tràng hạt chạy ngang giữa màn như tràng hạt thật trượt qua ngón tay: hạt bên trái đã lần (xanh), hạt giữa đang lần (có kính bao), hạt bên phải sắp tới (trắng) | Chạm vùng hạt, hoặc vuốt sang trái: lần 1 hạt; tới hạt mẫu châu → 7.8; "Tạm dừng" → 7.9; "Đặt lại" (hỏi lại nếu đã lần quá 10 hạt); icon câu niệm → 7.11; icon cài đặt → 7.10 |
| 7.8 | `MalaScreen · tròn chuỗi` | Hạt mẫu châu đỏ có tua về giữa, vòng sóng nhẹ lan ra, "Tròn một chuỗi"; số vòng tăng | Chạm: lần vòng tiếp → 7.7 |
| 7.9 | `MalaScreen · tạm dừng` | Hạt mờ đi, thẻ "Đang tạm dừng · đã lưu hạt 42, vòng 2"; chạm vào hạt không đếm. Thoát giữa chừng thì lần sau mở lại vào thẳng trạng thái này | "Tiếp tục" → 7.7; "Kết thúc buổi" → 7.1 (cộng vào thống kê hôm nay) |
| 7.10 | `MalaSettingsSheet` | Số hạt mỗi chuỗi 18 / 27 / 54 / 108 (đổi thì bắt đầu chuỗi mới, số hạt hôm nay giữ nguyên); rung mỗi hạt (bật); tiếng mỗi hạt, tiếng hạt gỗ chạm nhau (tắt); chuông khi tròn chuỗi (bật); thanh âm lượng chuỗi hạt; giữ màn hình sáng (bật); chống chạm nhầm (bật) | "Xong" → 7.7 |
| 7.11 | `MalaPhraseSheet` | Câu niệm: Nam mô A Di Đà Phật (mặc định), Nam mô Quán Thế Âm Bồ Tát, Nam mô Bổn Sư Thích Ca Mâu Ni Phật, Án ma ni bát di hồng, tự nhập, hoặc không hiện | Chọn → 7.7 |

Chuỗi hạt, cách đếm và trạng thái (chi tiết chuyển động, rung theo nền tảng: [`motion-spec.md`](motion-spec.md) mục 7):

- Mỗi lần chạm vào vùng hạt, hoặc mỗi lần vuốt ngang sang trái quá 24 dp, là 1 hạt; cả chuỗi hạt trượt sang trái một nấc. Tới hạt mẫu châu là tròn một chuỗi.
- Phản hồi: mỗi hạt rung nhẹ, kèm tiếng hạt gỗ nếu bật; tròn chuỗi rung rõ hơn, kèm tiếng chuông nhỏ (bật sẵn trong 7.10). Tắt rung và tắt tiếng thì chỉ còn phản hồi hình.
- Chống đếm nhầm (bật sẵn): bỏ lần chạm cách lần trước dưới 0,3 giây; một cử chỉ vừa chạm vừa vuốt chỉ tính 1; chạm hai ngón không tính; đang tạm dừng thì không đếm.
- Nhớ tiến độ: lưu ngay sau mỗi hạt và khi app vào nền. Rời màn giữa chừng (về màn chính, khoá máy, tắt app) thì lần sau mở lại vào 7.9.
- Giữ màn hình sáng chỉ khi đang ở 7.7, tắt khi tạm dừng hoặc rời màn.
- Khi máy bật giảm chuyển động: vẫn đếm bình thường; hạt đổi chỗ ngay không trượt, số đếm đổi ngay.
- Thống kê hôm nay: số hạt, số vòng, số phút đang lần (không tính lúc tạm dừng); hiện ở 7.1, bản 2 hiện thêm trên lối tắt của màn Hôm nay.
- Trình đọc màn hình: vùng hạt là một nút "Lần một hạt"; mỗi 10 hạt và khi tròn chuỗi thì đọc số đếm, để không đọc liên tục.

## 8. Tủ kinh (F10)

Đặc tả để code: [`flow-08-sutras`](../spec/flow-08-sutras.md), [`F10-tu-kinh`](../features/F10-tu-kinh.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 8.1 | `SutrasScreen` | Ô tìm; Đang đọc dở; Yêu thích; danh mục: Kinh nhật tụng, Chú | Ô tìm → 8.4; danh mục → 8.2; bài → 8.3 |
| 8.2 | `SutraListScreen` | Danh sách bài: tên, thời gian đọc, nguồn bản dịch | Bài → 8.3 |
| 8.3 | `SutraScreen` | Giới thiệu ngắn; nguồn bản dịch, người dịch, người duyệt; yêu thích | "Đọc" → 6.1 |
| 8.4 | `SutraSearchScreen` | Tìm không dấu ("chu dai bi") | Kết quả → 8.3 |

## 9. Thiền và chuông chánh niệm (F11)

Đặc tả để code: [`flow-09-meditation`](../spec/flow-09-meditation.md), [`F11-thien-chuong`](../features/F11-thien-chuong.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 9.1 | `MeditationSetupScreen` | Thời lượng; chuông bắt đầu, chuông giữa buổi mỗi N phút (tuỳ chọn), chuông kết thúc, mỗi loại chọn tiếng; chuẩn bị 10 giây | Thời lượng → 9.2; tiếng chuông → 9.3; "Bắt đầu" → 9.4 |
| 9.2 | `DurationSheet` | 5–120 phút; nút nhanh 10, 15, 20, 30, 45, 60, 90, 120 | Chọn → 9.1 |
| 9.3 | `BellSoundSheet` | Danh sách tiếng chuông, nghe thử | Chọn → màn trước |
| 9.4 | `MeditationPrepareScreen` | Đếm ngược 10 giây | Hết giờ → 9.5; "Bỏ qua" → 9.5 |
| 9.5 | `MeditationScreen` | Thời gian còn lại rất to, vòng tiến độ mảnh, nút tạm dừng; nền tối dần, không có gì gây phân tâm | Tạm dừng → 9.6; hết giờ → 9.8 |
| 9.6 | `MeditationScreen · tạm dừng` | | "Tiếp tục" → 9.5; "Kết thúc" → 9.7 |
| 9.7 | `EndMeditationSheet` | "Kết thúc buổi thiền? Đã thiền 12 phút." | "Kết thúc" → 9.8; "Tiếp tục" → 9.5 |
| 9.8 | `MeditationDoneScreen` | "Đã thiền 20 phút", câu nhắc nhẹ (bản 2 ghi vào nhật ký) | "Xong" → 7.1 |
| 9.9 | `MindfulnessBellScreen` | Công tắc bật; khoảng cách 15 / 30 / 45 / 60 phút; khung giờ (vd 7:00–21:00); ngày trong tuần; tiếng chuông; dòng "Chuông kế tiếp lúc 10:30" | Tiếng chuông → 9.3; chưa có quyền báo thức chính xác (Android) → 9.10 |
| 9.10 | `ExactAlarmScreen` | Android: giải thích vì sao cần quyền báo thức chính xác để chuông kêu đúng giờ khi tắt màn hình | "Mở cài đặt" → [hệ thống]; "Để sau" |
| 9.11 | `BellNotification` | Thông báo chuông chánh niệm, có nút "Tắt hôm nay" | Chạm → 9.9 |

## 10. Cài đặt và dữ liệu (PRD 6.5, F12)

Đặc tả để code: [`flow-10-settings`](../spec/flow-10-settings.md), [`F12-cai-dat-du-lieu`](../features/F12-cai-dat-du-lieu.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 10.1 | `SettingsScreen` | Nhóm: Hiển thị, Thông báo, Thông tin tín chủ, Widget, Dữ liệu, Nội dung, Hỗ trợ; công tắc "Gửi dữ liệu sử dụng ẩn danh" | → 10.2, 10.3, 10.5, 11.1, 10.6, 10.8, 10.9 |
| 10.2 | `DisplaySettingsScreen` | Cỡ chữ (theo máy, chỉnh thêm trong app, xem trước tờ lịch); giao diện Sáng / Tối / Theo máy; nền màn đọc | |
| 10.3 | `NotificationSettingsScreen` | Mùng 1 và rằm (giờ nhắc hôm trước, thêm 6:00 sáng của ngày đó); Dịp lễ; Giỗ; Chuông chánh niệm: chỉ có công tắc bật / tắt và khung giờ, chỉnh đủ ở 9.9 trong tab Tu tập. Quyền đang tắt thì có thẻ "Thông báo đang tắt trong cài đặt máy" | Dịp lễ → 10.4; khung giờ chuông → bánh xe chọn giờ; "Mở cài đặt" → [hệ thống] |
| 10.4 | `FestivalRemindersScreen` | Bật / tắt nhắc từng dịp (Phụ lục A) | |
| 10.5 | `DevoteeInfoScreen` | Họ tên, địa chỉ tín chủ; dòng "Chỉ lưu trên máy"; xem trước một câu khấn đã điền | "Lưu" → màn trước |
| 10.6 | `BackupScreen` | "Xuất file sao lưu" (một file `.zip`, công tắc "Kèm ảnh người đã khuất"); "Khôi phục từ file" (thay toàn bộ dữ liệu đang có); giải thích sao lưu của máy (Android Auto Backup, iCloud), không hiện trạng thái | Xuất → [hệ thống: chọn nơi lưu / chia sẻ]; Khôi phục → [hệ thống: chọn file] → 10.7 |
| 10.7 | `RestoreSheet` | "Khôi phục từ file ngày 01/12/2026? File có 5 ngày giỗ, 2 sự kiện. Dữ liệu đang có trên máy sẽ bị thay toàn bộ, không gộp." | "Khôi phục" (nút nguy hiểm); "Huỷ" |
| 10.8 | `ContentInfoScreen` | Phiên bản nội dung, ngày cập nhật, "Kiểm tra cập nhật"; nguồn và người duyệt theo từng loại nội dung | |
| 10.9 | `AboutScreen` | Giới thiệu, chính sách quyền riêng tư, góp ý, đánh giá app, phiên bản | |

## 11. Widget và thông báo (F03, F05)

Đặc tả để code: [`flow-11-widgets-notifications`](../spec/flow-11-widgets-notifications.md), [`F03-widget`](../features/F03-widget.md), [`F05-thong-bao-nhac`](../features/F05-thong-bao-nhac.md).

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 11.1 | `WidgetSettingsScreen` | Chọn widget để chỉnh (Ngày nhỏ, Ngày ngang, Tháng, Đếm ngược), xem trước; nền (trong suốt / màu, độ mờ), màu chữ (sáng / tối / theo máy), cỡ chữ 3 mức, ẩn / hiện dòng sự kiện; widget ngang chọn giờ hoàng đạo hay câu mỗi ngày; widget đếm ngược chọn mốc | "Cách thêm widget" → 1.6 |
| 11.2 | `AndroidWidgets` | Màn hình chính Android có 4 widget: 2×2 ngày, 4×2 ngày ngang, 4×4 tháng, 2×2 đếm ngược | Chạm → bảng điểm vào bên dưới |
| 11.3 | `IosWidgets` | iOS: small, medium, large, và widget màn hình khoá (một dòng ngày âm) | Như 11.2 |
| 11.4 | `Notifications` | Thông báo mẫu: "Mai là mùng 1 tháng 11, thứ Tư" có nút "Tụng kinh"; "Còn 7 ngày tới Tết ông Công ông Táo"; "Còn 7 ngày tới giỗ bà nội (8/11 âm, thứ Tư 16/12)" | Chạm → bảng điểm vào bên dưới |

### Điểm vào từ ngoài app (`LaunchTarget`)

| Nguồn | Mở tới |
|---|---|
| Widget ngày nhỏ, ngày ngang; widget màn hình khoá | 2.1 |
| Widget tháng | 3.1 |
| Widget đếm ngược | 4.7 (giỗ) hoặc 5.2 (dịp lễ) |
| Thông báo mùng 1, rằm | 5.8, bài khấn của ngày đó |
| Nút "Tụng kinh" trên thông báo | 8.1 |
| Thông báo dịp lễ | 5.2 |
| Thông báo giỗ | 4.7 |
| Thông báo chuông chánh niệm | 9.9 |

## 12. Bản 2 (mẫu): đọc to có lặp biến, âm nền khi thiền (F28, F11)

Đặc tả để code: [`flow-12-v2-read-aloud`](../spec/flow-12-v2-read-aloud.md), [`F28-doc-to-lap-bien`](../features/F28-doc-to-lap-bien.md).

Vẽ trước để chốt bố cục; làm ở bản 2. Đọc to vào từ nút "Đọc to" trên thanh trên của màn đọc 6.1 (bản 2 thêm nút này); âm nền vào từ 9.1.

| Mã | Màn | Nội dung | Hành động |
|---|---|---|---|
| 12.1 | `ReaderScreen · đọc to` | Câu đang đọc được tô (nền nhạt, vạch trái), trang tự cuộn theo. Thanh nổi ở đáy: "Biến 3 / 7 · đoạn 2/4", giọng và tốc độ đang dùng, thanh tiến độ của biến; nút Giọng, lùi đoạn, phát / dừng, tới đoạn, Lặp lại (huy hiệu số biến), Hẹn giờ tắt | Giọng → 12.2; Lặp lại → 12.3; hết một biến còn biến sau → 12.4; đủ số biến → 12.5 |
| 12.2 | `VoiceSheet` | Giọng đọc sẵn cho kinh, chú: Bắc nữ, Bắc nam, Trung nữ, Nam nữ (đã tải / dung lượng tải), nghe thử; giọng tiếng Việt của máy cho văn khấn có phần tự điền; tốc độ 0,75–1,5× | Chọn → 12.1 |
| 12.3 | `RepeatSheet` | Số biến 1 / 3 / 7 / 21 / 108 / ∞ và "Số khác…" (tới 1 080); nghỉ giữa các biến Không / 2 / 5 / 10 giây; phần lặp: "Phần chính" (Khai kinh và Hồi hướng đọc một lần, lặp phần kinh) hoặc "Cả bài"; khi đủ số biến: Dừng / Đọc bài kế; tiếng khánh sau mỗi biến; đếm vào chuỗi hạt | Xong → 12.1 |
| 12.4 | `ReaderScreen · nghỉ giữa biến` | Vòng đếm ngược "3", "Biến 4 / 7 bắt đầu sau 3 giây", hàng hạt nhỏ (mỗi biến một hạt) và "+3 hạt" khi bật đếm vào chuỗi hạt | Hết giờ nghỉ → 12.1; "Đọc ngay" → 12.1; "Dừng" |
| 12.5 | `ReaderScreen · đủ biến` | Thẻ "Đã đủ 7 biến", tên bài và thời gian, "Đã cộng 7 hạt vào chuỗi hạt hôm nay" | "Đọc lại" → 12.1; "Xong" → 6.1 |
| 12.6 | `MeditationSoundSheet` | Âm nền: Im lặng, Mưa nhẹ, Suối chảy, Gió và chuông gió, Tiếng chùa xa (nghe thử); "Chọn tệp trên máy" (MP3, M4A, WAV); âm lượng âm nền; "Nhỏ dần khi hết giờ" | Chọn tệp → [hệ thống] bộ chọn tệp; Xong → 9.1 |

Lặp biến, cách đếm:

- Mặc định 1 biến, nghỉ 2 giây, phần lặp "Phần chính" khi bài có đánh dấu (đội nội dung đánh dấu phần đầu, phần lặp, phần cuối), "Cả bài" khi không; đếm vào chuỗi hạt tắt sẵn (12.4, 12.5 vẽ trạng thái đang bật).
- Một biến xong khi đọc hết phần lặp. Phần đầu đọc trước biến 1, phần cuối đọc sau biến cuối, không tính là biến.
- "∞": đọc tới khi người dùng dừng hoặc hẹn giờ tắt; thanh hiện "Biến 12" không có tổng.
- Bị gián đoạn (cuộc gọi, tạm dừng, thoát app): nhớ biến và câu đang đọc, mở lại tiếp đúng chỗ.
- Hẹn giờ tắt hết giữa một biến: đọc hết biến đó rồi dừng.
- Đếm vào chuỗi hạt: mỗi biến xong là một hạt, cộng vào số hạt hôm nay và vòng đang lần ở 7.7.
- Trình đọc màn hình: đọc số biến khi chuyển biến, không đọc từng câu.

## Khác nhau giữa Android và iOS

Một bộ UI chung (Compose Multiplatform, `docs/tech-design.md`); chỗ hai nền tảng làm khác nhau:

| Chỗ | Android | iOS |
|---|---|---|
| Quay lại (mọi màn có ‹) | Nút ‹ trên thanh trên, nút / cử chỉ back của hệ thống; vuốt từ mép thấy trước màn phía sau (predictive back) | Nút ‹ trên thanh trên và vuốt từ mép trái sang phải |
| Đóng sheet, hộp thoại | Vuốt sheet xuống, chạm vùng tối, hoặc back của hệ thống | Vuốt sheet xuống hoặc chạm vùng tối |
| Hỏi quyền thông báo (1.5, 2.8) | Android 13 trở lên mới hỏi; máy cũ hơn có quyền sẵn | Luôn hỏi lần đầu |
| Báo thức chính xác (9.9, 9.10) | Cần quyền "Báo thức và lời nhắc" để chuông chánh niệm kêu đúng giờ; thiếu thì có thẻ cảnh báo trên 9.9 và màn 9.10 | Không có 9.10 và thẻ cảnh báo; chuông đi bằng thông báo hẹn giờ |
| Chọn ngày âm, tháng năm, giờ (3.3–3.6, 4.5, 4.6, 9.9, 10.3) | Bánh xe của app, hai nền tảng giống nhau: hệ điều hành không có bộ chọn ngày âm, và giờ dùng cùng kiểu bánh xe cho đồng bộ | Như Android |
| Chia sẻ (2.6, 2.7, 10.6) | Sharesheet của Android | Share sheet của iOS |
| Rung (gõ mõ, lần hạt, công tắc) | Rung theo hằng số phản hồi của Android | Bộ tạo phản hồi chạm của iOS; các mức tương ứng ở `motion-spec.md` mục 3 |
| Âm thanh khi gạt im lặng (7.4) | Không có công tắc này | Công tắc "Vẫn kêu khi gạt im lặng" |
| Kính mờ | Android 12 trở lên làm mờ thật; Android 11 dùng kính đục hơn, không làm mờ | Làm mờ thật |
| Widget (1.6, 11.1–11.3) | 2×2, 4×2, 4×4, đếm ngược; chỉnh nền, độ mờ | small, medium, large, màn hình khoá; nền theo hệ thống |
| Sao lưu của máy (10.6) | Sao lưu của Google | iCloud |
| Vùng an toàn | Thanh tab nổi đặt trên thanh điều hướng của hệ thống | Thanh tab nổi đặt trên vạch home; thanh trên nằm dưới tai thỏ / Dynamic Island |
| Hướng dẫn thêm widget (1.6) | 3 bước của Android | 3 bước của iPhone (nút chuyển Android / iPhone trên màn) |
| Chọn ảnh người đã khuất (4.4, 4.12) | Photo Picker của Android, không cần quyền | PHPicker của iOS, không cần quyền thư viện ảnh |
| Âm lượng pháp khí, tắt tiếng (7.4, 7.10) | Âm lượng riêng nhân vào luồng media | Như Android; thêm "Vẫn kêu khi gạt im lặng" |
| Đọc to, nghỉ giữa biến (12.x, bản 2) | `TextToSpeech`, khoảng nghỉ bằng `playSilentUtterance` | `AVSpeechSynthesizer`, khoảng nghỉ bằng `postUtteranceDelay` |
| Chọn tệp âm nền (12.6, bản 2) | Bộ chọn tệp `ACTION_OPEN_DOCUMENT` | `UIDocumentPickerViewController` |
| Icon app, icon thông báo | Adaptive icon có lớp đơn sắc (icon theo chủ đề Android 13+); icon thông báo một màu riêng | Icon sáng, tối, tô màu; thông báo dùng icon app ([`assets.md`](assets.md)) |

## Quy ước chung

- Quay lại bằng nút trên thanh trên hoặc nút back của hệ thống; sơ đồ không vẽ mũi tên quay lại.
- Sheet và dialog vẽ trên màn trước, có lớp phủ tối.
- Sau khi lưu, xoá, chép, chia sẻ: thông báo nhỏ ở đáy màn, có "Hoàn tác" khi xoá.
- Trạng thái trống luôn có hướng dẫn và nút hành động (PRD 6.6).
- Màn tụng, khấn, thiền không có gì gây phân tâm (DP6).

## Bản 2 gắn vào đâu

- Tab **Nghe** (F13, F14) thêm vào thanh tab.
- Tab Lịch: xem ngày tốt theo việc (F17). Tab Lễ Việt: lịch Phật giáo (F18).
- Tab Tu tập: tập thở (F15), nhật ký tu tập (F16), xin xăm (F19); lối tắt trên Hôm nay hiện thêm số lần gõ, số phút của hôm nay.
- Hình nền (F20) cho màn gõ mõ và màn tụng.
- Đọc to có lặp biến (F28) và âm nền khi thiền: luồng 12 (mẫu).

## Đã chốt (Khang, 28/11/2026)

1. Tab Lịch giữ chung một tab; "Lịch tháng" và "Ngày giỗ và sự kiện" tách bằng nút chuyển trên cùng (khớp PRD 6.2).
2. Khôi phục từ file thay toàn bộ dữ liệu đang có, không gộp: hành vi rõ cho người dùng, dễ làm đúng hơn gộp. Hộp thoại 10.7 nói rõ điều này.
3. Nút "Tụng kinh" trên thông báo mùng 1, rằm mở tủ kinh (8.1), không mở thẳng một bài cố định.
4. Chuông chánh niệm chỉ có một lối vào là tab Tu tập (9.9). Cài đặt > Thông báo chỉ giữ công tắc bật / tắt và khung giờ, không dẫn sang màn chuông.

Từ đây, câu hỏi thiết kế, UX, nội dung phát sinh do người viết tự quyết theo app đối thủ (deep-dive), best practice và chuẩn ngành, rồi ghi ở mục dưới. Chỉ hỏi Khang khi là quyết định business lớn hoặc khó đảo ngược.

## Quyết định khi vẽ UI (người viết tự quyết)

| Chỗ | Quyết định | Lý do |
|---|---|---|
| Tên app | "Hoa Đăng" ở màn mở app, màn chào, thông báo, giới thiệu, widget; dấu app là tờ lịch có đèn hoa sen thắp sáng | Chốt 28/11/2026 theo ASO, lý do và từ khoá ở PRD mục 14.4 |
| Lần đầu mở app | "Bỏ qua" ở góc trên mọi bước; riêng bước bật nhắc dùng "Để sau" ở dưới nút chính | PRD 6.3 yêu cầu bước nào cũng bỏ qua được; ở bước xin quyền, "Để sau" nói rõ là còn bật lại được |
| Cỡ chữ (1.3) | 3 ô "Aa" vẽ đúng cỡ, phía trên là tờ lịch xem trước | Người lớn tuổi chọn theo mắt nhìn, không theo tên mức |
| Lịch tháng (3.1) | Nút "Ngày lễ" là icon cờ trên thanh trên cùng, cạnh nút đổi ngày | Hàng chú thích dưới lưới không đủ chỗ; giữ chú thích một hàng |
| Trang ngày giỗ (4.7) | Sửa và Xoá là hai nút icon trên thanh trên, không gom vào menu ba chấm | Chỉ có hai việc; menu ẩn làm người lớn tuổi khó tìm |
| Gõ mõ (7.2) | Đổi loại pháp khí bằng nút chuyển Mõ gỗ / Chuông / Khánh ngay trên màn; nút loa mở 7.4 để chọn tiếng cụ thể và nghe thử | Đổi loại là việc thường làm, chọn tiếng thì ít khi |
| Thông báo, màn hình chính, widget trên màn hình chính | Vẽ theo kiểu của hệ điều hành, không theo kính của app | Đó là giao diện của máy; chỉ widget mang kiểu của app |
| Hôm nay · ngày khác (2.3) | Thanh trên ghi ngày đang xem ("23 tháng 12"), nút "Hôm nay" là chip để quay về | Tránh nhầm tên tab với ngày đang xem |
| Chi tiết ngày (2.5) | Ngày hoàng đạo / hắc đạo theo tháng âm (08/12/2026: Tư Mệnh, hoàng đạo), trực theo tiết khí (Trực Định); sao tốt, sao xấu, nên làm, nên tránh, tuổi xung là chữ mẫu | Chưa có bộ tính lịch vạn sự (PRD F01, F17); vẽ đủ bố cục mà không coi chữ mẫu là dữ liệu thật |
| Ngày lễ (3.7) | Danh sách 12 tháng tới; "Đã qua trong năm" thu gọn ở cuối | Cuối năm thì gần hết năm đã qua; xem tới trước mới có ích |
| Đổi ngày (3.4–3.6) | Nhập bằng bánh xe ngày / tháng / năm ngay trên màn; ngày không có thì báo đỏ, gợi ý ngày gần nhất (vd "29 tháng Chạp"), nút tạo mờ đi | Báo lỗi ngay chỗ nhập, có lối sửa |
| Ngày giỗ (4.1, 4.7) | Số ngày còn lại nằm trong triện: đỏ khi còn tới 30 ngày, xanh khi xa hơn | Đỏ dành cho việc thiêng sắp tới |
| Thêm ngày giỗ (4.4) | "Tôi chỉ biết ngày dương" là nút đổi cách nhập ngay trong form; form dài có nút Lưu cả trên thanh trên và cuối form | Không bắt người dùng rời form; người lớn tuổi hay tìm nút ở cuối |
| Dịp lễ (5.1) | Dịp trong 14 ngày tới là thẻ lớn có hai nút Văn khấn, Sắm lễ | Hai việc người dùng cần làm trước dịp lễ |
| Văn khấn (5.4) | Nhóm văn khấn là danh sách có icon thường và số bài, không dùng ô icon vuông | Theo hướng tránh kiểu "AI" đã chốt |
| Màn đọc (6.x) | Dòng phần đang đọc ở đầu trang, thanh tiến độ mảnh ở đáy, mục lục đánh số | Bài dài nhiều phần cần biết đang ở đâu |
| Tu tập (7.1) | Năm công cụ là thẻ treo (cùng mô-típ lối tắt trên Hôm nay), mỗi thẻ một dòng trạng thái của hôm nay; không có khối thống kê riêng | Khối thống kê riêng lặp lại số đã có trên thẻ |
| Chuỗi hạt (7.7) | Tràng hạt là một cung lớn chạy ngang màn, không phải vòng tròn nhỏ như ở gõ mõ | Hạt đủ to để chạm, giống tràng hạt thật trượt qua ngón tay; phân biệt với vòng tiến độ của gõ mõ |
| Thiền (9.4–9.8) | Nền đêm, chỉ có giờ, nhang và một nút | DP6, không gây phân tâm |
| Chuông chánh niệm (9.9) | Thẻ cảnh báo quyền báo thức chính xác nằm ngay trên màn (Android) | Người dùng thấy lý do chuông có thể kêu trễ ở đúng chỗ |
| Cài đặt (10.1) | Gom theo việc: Ứng dụng, Điền sẵn vào văn khấn, Dữ liệu, Hỗ trợ, Quyền riêng tư | Ít mục mỗi nhóm, dễ dò |
| Widget (11.1) | Tuỳ chọn nền chỉ có trên Android | Trên iPhone, nền widget theo hệ thống |
| Chọn giờ (4.6, 9.9, 10.3) | Bánh xe chọn giờ của app (`AppTimeWheel`), không dùng bộ chọn giờ của hệ điều hành | Cùng kiểu với bánh xe ngày âm; hai nền tảng giống nhau; Aodamn có sẵn |
| Giao diện tối (10.2) | Cùng component, chỉ đổi token; xanh, đỏ nhạt hơn; hoa sen mờ hơn; màn thiền giữ nền đêm | Một bộ component cho hai chế độ thì ít lỗi hơn, dev chỉ cấp hai bộ `AppColors` (tech-design mục 13) |
| Ảnh người đã khuất (4.4, 4.10–4.12) | Khung ảnh thờ vòm 4:5; mặc định đèn hoa sen; chỉ chọn từ thư viện, không chụp trong app ở bản 1; gỡ ảnh có Hoàn tác thay hộp thoại hỏi | Khung vòm gợi ảnh thờ trên bàn thờ; đèn hoa sen trang nhã hơn bóng người; không thêm quyền camera; gỡ ảnh lấy lại được nên không cần hỏi |
| Âm thanh pháp khí (7.4, 7.10) | Âm lượng riêng và "Tắt tiếng" ngay trong sheet chọn tiếng; chuỗi hạt có "Tiếng mỗi hạt" (tắt sẵn), "Chuông khi tròn chuỗi" (bật sẵn) | Gõ mõ nơi đông người mà không phải tắt tiếng cả máy (PRD 7.4); tiếng hạt mỗi lần dễ gây ồn nên tắt sẵn, chuông tròn chuỗi là mốc có nghĩa nên bật sẵn |
| Đọc to lặp biến (12.x) | Chip số biến 1 / 3 / 7 / 21 / 108 / ∞ là các số tụng thường gặp; "Phần chính" mặc định khi bài có đánh dấu; mỗi biến một hạt khi bật đếm vào chuỗi hạt | Người tụng nhiều biến thường đọc khai kinh và hồi hướng một lần; đếm biến bằng hạt khớp thói quen lần chuỗi |
| Bộ icon riêng | Icon đồ vật gian thờ (bát hương, mõ, khánh, chuông đồng, chuỗi hạt, khung ảnh thờ, đèn lồng…) cho thanh tab, thẻ tu tập, ngày giỗ, dịp lễ; giữ Phosphor cho thao tác chung (quay lại, tìm, thêm, xoá, chia sẻ, phát) | Icon chung người dùng đã quen; icon riêng làm app có chất riêng mà không đổi cách dùng ([`assets.md`](assets.md)) |
| Độ tương phản | Kính có chữ đục tối thiểu 72%; hoa sen không nằm sau chữ ngoài thẻ kính; chữ nhỏ màu đỏ dùng đỏ đậm; bánh xe chọn không làm mờ hàng bên cạnh mà thu nhỏ và nén dọc | Đạt WCAG AA cho mọi chữ trên 94 màn, sáng và tối (mục "Độ tương phản") |

## Giao diện tối

- 10.2 có lựa chọn Sáng / Tối / Theo máy. Bản tối dùng cùng bộ component, chỉ đổi token:
  - nền mực `#0E1522`, kính tối;
  - chữ sáng;
  - xanh và đỏ nhạt hơn để đủ tương phản (chữ phụ đạt khoảng 7,6:1 trên nền trơn; đo trên cả kính và hoa sen ở mục "Độ tương phản");
  - hoa sen mờ hơn.
- Màn thiền giữ nền đêm như bản sáng.
- Mẫu 8 màn: [`giao-dien-toi.png`](giao-dien-toi.png), và hàng "Giao diện tối (mẫu)" trên canvas.
- Toàn bộ 94 màn tối dựng bằng cùng code với `XS_THEME=lich-bloc-dark`, đều qua bước đo tương phản.

## Độ tương phản (WCAG AA)

Đo lại toàn bộ ngày 28/11/2026 sau phản hồi "giờ hoàng đạo chìm vào nền kính, hoa sen".

- Cách đo: dựng từng màn trong Chrome, lấy vị trí và màu của mọi đoạn chữ; chụp một ảnh có chữ và một ảnh đã ẩn chữ để biết đúng màu nền dưới từng nét chữ (gồm kính, hoa sen, gradient). Tỉ lệ tương phản tính theo WCAG 2 trên 10% điểm ảnh nền xấu nhất quanh nét chữ. Ngưỡng: 4,5:1 cho chữ thường, 3:1 cho chữ lớn (từ 24 px, hoặc từ 18,66 px đậm).
- Lần đầu: bản sáng 184 đoạn chữ dưới chuẩn trên 38 màn, bản tối 326 đoạn trên 35 màn.
- Đã sửa:
  - vòng giờ hoàng đạo: cánh có viền rõ, chữ màu chữ chính, tâm vòng có nền; hoa sen ở trang chi tiết ngày dời khỏi danh sách giờ;
  - kính có chữ đục tối thiểu 72% (trước 56%), giảm độ bão hoà màu phía sau kính, giảm độ nhuộm của kính nhuộm màu;
  - chữ phụ sáng `#4E5768` (trước `#586174`); đỏ `#C62828` (trước `#CF2E2A`); màu báo lỗi `#A63A2C`; chữ đỏ nhỏ dùng đỏ đậm;
  - ngày ngoài tháng, mục đã đánh dấu, số thứ tự, dòng ghi chú dùng chữ phụ thay cho màu nhạt (`Text/Faint` chỉ còn cho icon mũi tên, đường kẻ);
  - bánh xe chọn: hàng cạnh không làm mờ, thu nhỏ và nén dọc;
  - hoa sen dời khỏi chữ không nằm trong thẻ (tiêu đề nhóm ở Cài đặt, Thêm ngày giỗ, dòng chữ ở màn mở app, ảnh chia sẻ);
  - widget, thông báo, màn hình chính: nền ảnh màn hình tối hơn; widget nền gần đặc; thông báo và widget theo giao diện tối của máy;
  - thanh tab làm mờ phần phía sau, chữ cuộn bên dưới không lộ qua kính.
- Kết quả: 2 102 đoạn chữ mỗi bản, 0 đoạn dưới chuẩn, trừ hai nút đang tắt ở 3.6 (WCAG miễn cho thành phần đang tắt).
- Ảnh trước và sau: [`tuong-phan-truoc-sau.png`](tuong-phan-truoc-sau.png).
- Màn thiền giữ nền đêm ở cả hai bản; chữ phụ trên nền đêm đục 78% (trước 62%).

## Không vẽ

- Hộp thoại hỏi quyền của hệ điều hành, bảng chia sẻ, bộ chọn file: dùng giao diện của hệ thống, ghi ở cột Hành động là `[hệ thống]`.
