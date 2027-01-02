# PRD: Hoa Đăng, app Phật pháp, lịch âm và Lễ Việt cho người Việt (Android + iOS)

| Mục | Nội dung |
|---|---|
| Tên app | Hoa Đăng (chốt 28/11/2026; tên trên store và từ khoá ở mục 14.4) |
| Phiên bản tài liệu | 0.1, bản nháp chờ duyệt |
| Ngày | 27/11/2026 |
| Người yêu cầu | Khang (dự án cá nhân) |
| Nền tảng | Android và iOS, một codebase Kotlin Multiplatform + Compose Multiplatform |
| Thị trường, ngôn ngữ | Việt Nam, tiếng Việt |
| Ngoài phạm vi tài liệu | Kiếm tiền (quảng cáo, gói trả phí) và ngày phát hành: Khang chốt sau |
| Tài liệu nghiên cứu | [research/spiritual-apps-deep-dive-2026-11.md](research/spiritual-apps-deep-dive-2026-11.md) (viết tắt NC), [research/spiritual-app-feature-list-2026-11.md](research/spiritual-app-feature-list-2026-11.md); báo cáo khảo sát 63 app không chép vào repo |
| Tài liệu kỹ thuật | [tech-design.md](tech-design.md) |

## Cách đọc tài liệu

- "NC 1.4" là mục 1.4 trong file nghiên cứu deep-dive. Link trang Google Play, review và Google Trends của nhận định đó nằm ở mục tương ứng; nhận định quan trọng có link ngay trong PRD.
- Nhận định về thị trường và về Android / iOS có link nguồn ngay cạnh (đọc ngày 27/11/2026). Yêu cầu, ưu tiên, thiết kế và chỉ số mục tiêu là **đề xuất của người viết** để Khang duyệt.
- Ưu tiên: P0 là bản 1, P1 là bản 2, P2 làm sau. Mã F01–F27 trùng số thứ tự trong file danh sách tính năng.

## 1. Tóm tắt

App giúp người Việt xem lịch âm, chuẩn bị các dịp lễ và tu tập tại nhà trong một app gọn, chữ to, dùng được khi không có mạng và không cần tài khoản. App chạy trên Android và iOS từ một codebase Kotlin Multiplatform + Compose Multiplatform. App không có tính năng AI.

App có ba trụ cột:

| Trụ cột | Vai trò | Tính năng chính ở bản 1 |
|---|---|---|
| Lịch | Lý do mở app mỗi ngày | Tờ lịch ngày, lịch tháng, đổi ngày, widget, nhắc mùng 1 và rằm, nhắc giỗ |
| Lễ Việt | Nội dung theo mùa nằm trong một app dùng quanh năm | Các dịp lễ trong năm, sắm lễ, văn khấn |
| Tu tập | Lý do ở lại lâu | Gõ mõ, chuỗi hạt, tủ kinh, hẹn giờ thiền, chuông chánh niệm |

Bản 1 gồm 12 tính năng P0, chỉ dùng nội dung chữ và âm thanh pháp khí. Bản 2 thêm phần nghe có audio (tụng kinh có chữ chạy, trình phát chú và nhạc thiền), tập thở, nhật ký tu tập, xem ngày tốt, lịch Phật giáo, xin xăm và hình nền.

## 2. Vấn đề và cơ hội

### 2.1 Bằng chứng từ nghiên cứu

- **Người dùng đang phải cài nhiều app rời.** App lịch lớn nhất có 11,2 triệu lượt cài ([Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN)). Các mảng tu tập thì rời rạc và nhỏ:
  - gõ mõ lớn nhất 335 nghìn lượt cài ([Gõ Mõ Tụng Kinh](https://play.google.com/store/apps/details?id=com.workleast.GoMoTungKinh&hl=vi&gl=VN));
  - app kinh lớn nhất khoảng 36 nghìn ([Gõ mõ tụng kinh. Văn khấn Phật](https://play.google.com/store/apps/details?id=julie.tungkinh.gomo.conhac&hl=vi&gl=VN));
  - app nghe pháp lớn nhất khoảng 27 nghìn ([Pháp Quang](https://play.google.com/store/apps/details?id=com.pqsoft.phapquang&hl=vi&gl=VN));
  - app thiền dẫn tiếng Việt lớn nhất khoảng 38 nghìn ([Thiền Thức Tỉnh](https://play.google.com/store/apps/details?id=com.inapps.medita&hl=vi&gl=VN)) (NC 1, 2, 4, 5, 6).
- **Trong các app lịch đã khảo sát, hai app được điểm cao nhất đều là app gọn.** Âm lịch Việt Nam (4,50 điểm) và Lịch Âm Việt (4,82 điểm) chỉ tập trung vào lịch, nhắc sự kiện và widget ([Âm lịch Việt Nam](https://play.google.com/store/apps/details?id=net.nguyenthuc.vietnameselunarcalendar&hl=vi&gl=VN), [Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN)). Lich Van Nien 2027 gom thêm tử vi, sim, đặt tên con, la bàn, thời tiết và được 3,97 điểm (NC 1.1–1.2). Người dùng khen sự gọn gàng: "Lịch rất đơn giản, ko tích hợp rườm rà nhiều thứ thừa" (08/2026, Lịch Âm Việt).
- **Người lớn tuổi cần chữ to và giao diện ổn định.** Sau bản thiết kế mới, Lịch Âm Dương 2026 bị chê chữ nhỏ, mất sao tốt xấu, mất ca dao trên tờ lịch ngày, kèm đánh giá 1–3 sao ([Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN); NC 1.4).
- **Widget là thứ người dùng lịch nói nhiều nhất.** Họ muốn nền trong suốt, chỉnh cỡ chữ và màu chữ; họ báo lỗi kích thước sau cập nhật và lỗi trên HyperOS 4 ([Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN); NC 1.4).
- **Nhu cầu đi theo nhịp tháng âm.** Trong 3 tháng gần nhất, những ngày "lịch âm" được tìm nhiều nhất nằm ngay trước mùng 1 và quanh rằm ([Google Trends](https://trends.google.com/trends/explore?date=2026-08-28%202026-11-26&geo=VN&q=v%C4%83n%20kh%E1%BA%A5n%20m%C3%B9ng%201,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m,l%E1%BB%8Bch%20%C3%A2m&hl=vi); NC 7.3). Tìm kiếm cho từng dịp lễ chỉ tăng mạnh 3–6 ngày trước lễ, vd [rằm tháng 7](https://trends.google.com/trends/explore?date=2026-07-10%202026-09-10&geo=VN&q=r%E1%BA%B1m%20th%C3%A1ng%207,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m%20th%C3%A1ng%207,vu%20lan&hl=vi) (NC 7.2).
- **Việc nghe và thiền đang diễn ra trên YouTube.** Trên YouTube, "chú đại bi" được tìm nhiều gấp khoảng 9,5 lần "lịch âm", còn "thiền" khoảng 9 lần ([Trends YouTube: nghe](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&gprop=youtube&q=nh%E1%BA%A1c%20ph%E1%BA%ADt,ph%C3%A1p%20tho%E1%BA%A1i,ch%C3%BA%20%C4%91%E1%BA%A1i%20bi,nh%E1%BA%A1c%20thi%E1%BB%81n,l%E1%BB%8Bch%20%C3%A2m&hl=vi), [Trends YouTube: thiền](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&gprop=youtube&q=thi%E1%BB%81n,thi%E1%BB%81n%20%C4%91%E1%BB%8Bnh,ch%C3%A1nh%20ni%E1%BB%87m,thi%E1%BB%81n%20ng%E1%BB%A7,l%E1%BB%8Bch%20%C3%A2m&hl=vi); NC 5.4, 6.4). Ở các app nghe, điều được khen nhiều nhất là tắt màn hình vẫn nghe, có hẹn giờ ngủ và dùng offline ([Pháp Quang](https://play.google.com/store/apps/details?id=com.pqsoft.phapquang&hl=vi&gl=VN), [Thần chú Phật Giáo](https://play.google.com/store/apps/details?id=com.khangbui.xradio1&hl=vi&gl=VN); NC 5.3).
- **Người Việt thiếu app thiền tiếng Việt.** Review tiếng Việt trên [Calm](https://play.google.com/store/apps/details?id=com.calm.android&hl=vi&gl=VN), [Headspace](https://play.google.com/store/apps/details?id=com.getsomeheadspace.android&hl=vi&gl=VN) và [Plum Village](https://play.google.com/store/apps/details?id=org.plumvillageapp&hl=vi&gl=VN) than không có tiếng Việt (NC 6.3).
- **Có những lỗi bị chê lặp lại ở nhiều nhóm app:**
  - phải có mạng mới mở được ([Thần chú Phật Giáo](https://play.google.com/store/apps/details?id=com.khangbui.xradio1&hl=vi&gl=VN));
  - mất dữ liệu sau cập nhật, lịch âm hiện sai ([Zentam](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN));
  - thiếu chữ trong bài chú ([Kinh Trì Tụng](https://play.google.com/store/apps/details?id=one.rollingst.kinh_tri_tung&hl=vi&gl=VN)) (NC 4.3, 5.3).

### 2.2 Vấn đề cần giải

Người Việt muốn xem âm lịch, nhớ ngày giỗ, cúng đúng dịp và tu tập tại nhà đang phải dùng nhiều app rời. Nhiều app trong số đó nhồi nhét, chữ nhỏ, cần mạng, có lỗi ngày âm hoặc sai chữ. Trong các app đã khảo sát, app gom được nhiều thứ nhất (Zentam, ra 31/03/2026: thiền, tụng kinh, thần chú, lịch âm, lịch Phật giáo, sổ tưởng niệm) mới khoảng 4 nghìn lượt cài và đang bị báo lỗi lịch và mất dữ liệu ([Zentam](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN); NC 5.2–5.3).

### 2.3 Giả thuyết cần kiểm

| Mã | Giả thuyết | Cách kiểm |
|---|---|---|
| H1 | Một app gọn gom lịch, lễ và tu tập giữ người dùng tốt hơn các app rời | Giữ chân D30; % người dùng hoạt động dùng ít nhất 2 trụ cột trong tháng |
| H2 | Widget và nhắc mùng 1 / rằm kéo người dùng quay lại theo nhịp tháng âm | % người dùng mở app hoặc bấm thông báo trong 48 giờ quanh mùng 1 / rằm; giữ chân của nhóm có widget so với nhóm không có |
| H3 | Người dùng tu tập dùng app nhiều ngày hơn trong tuần | Số ngày hoạt động / tuần của nhóm có phiên tu tập so với nhóm chỉ xem lịch |

## 3. Mục tiêu, chỉ số và ngoài phạm vi

### 3.1 Mục tiêu sản phẩm

- **G1.** Thành app người dùng mở hằng ngày, hoặc thấy hằng ngày qua widget.
- **G2.** Giữ người dùng theo nhịp tháng âm: mùng 1, rằm, ngày giỗ, dịp lễ.
- **G3.** Cho người dùng một chỗ tu tập tại nhà đáng tin: đúng chữ, chạy offline.
- **G4.** Chất lượng cao ngay từ bản 1: đúng ngày âm, đúng chữ, ổn định, nhắc đúng giờ.

### 3.2 Chỉ số thành công

| Chỉ số | Định nghĩa | Mục tiêu đề xuất |
|---|---|---|
| Ổn định | Tỉ lệ người dùng không gặp crash, không gặp ANR, tính riêng mỗi nền tảng | ≥ 99,9% |
| Android vitals | User-perceived crash rate và ANR rate | Dưới ngưỡng xấu của Google Play là 1,09% và 0,47% ([Android vitals](https://developer.android.com/google/play/vitals)) |
| Điểm store | Điểm trung bình trên Google Play và App Store | ≥ 4,6, ngang nhóm app gọn được điểm cao (4,50–4,82; NC 1.1, 2.1) |
| Kích hoạt 7 ngày | % người dùng mới làm ít nhất 1 việc: thêm widget, bật nhắc mùng 1 / rằm, tạo ngày giỗ, xong 1 phiên tu tập | Đặt mục tiêu sau 2 tuần beta |
| Widget | % người dùng hoạt động có ít nhất 1 widget | Đặt mục tiêu sau beta |
| Nhịp tháng âm | % người dùng hoạt động mở app hoặc bấm thông báo trong 48 giờ quanh mùng 1 / rằm | Theo dõi để kiểm H2 |
| Tu tập | Số ngày có phiên tu tập trong tuần, ở nhóm người dùng tu tập | Theo dõi để kiểm H3 |
| Giữ chân | D1, D7, D30 | Đặt mục tiêu sau beta |
| Đúng ngày âm | Số lỗi ngày âm lịch được xác nhận | 0 |
| Sửa lỗi nội dung | Thời gian từ lúc xác nhận lỗi tới khi bản sửa tới người dùng | ≤ 72 giờ, qua cập nhật nội dung từ xa |
| Nhắc đúng ngày | % lời nhắc tới đúng ngày trong thử nghiệm 7 ngày trên ma trận máy (mục 15) | ≥ 99% |

### 3.3 Ngoài phạm vi

| Không làm | Lý do |
|---|---|
| Tính năng AI | Phạm vi đã chốt |
| Kiếm tiền (quảng cáo, gói trả phí) | Làm ở tài liệu riêng (Khang chốt 27/11/2026) |
| Tử vi trọn đời, sim, đặt tên con, bói vui, mẹo vặt, danh ngôn tràn lan | Giữ app gọn (NC 1, 2.4) |
| Bắt buộc tài khoản, mạng xã hội, bình luận | Không bắt đăng ký (NC 6.3); không phải kiểm duyệt nội dung do người dùng đăng |
| App riêng cho từng dịp lễ | Tìm kiếm chỉ dồn vào vài ngày trước lễ (NC 7) |
| Gom video YouTube của giảng sư | Rủi ro bản quyền, điểm thấp (NC 5.5) |
| Thị trường ngoài Việt Nam, ngôn ngữ khác | Phạm vi đã chốt |
| Bố cục riêng cho máy tính bảng, đồng hồ, TV, máy tính | Bản đầu chạy bố cục điện thoại trên máy tính bảng; làm riêng sau nếu có số liệu |

## 4. Người dùng mục tiêu

Ba chân dung dưới đây tổng hợp từ review trên Google Play, không phải người thật.

| | Cô Hạnh, 58 tuổi | Anh Tuấn, 38 tuổi | Linh, 22 tuổi |
|---|---|---|---|
| Là ai | Nội trợ, Phật tử tại gia | Nhân viên văn phòng, con trưởng lo việc giỗ chạp | Sinh viên |
| Dùng app để | Xem ngày âm mỗi sáng; cúng mùng 1, rằm; tụng kinh buổi tối; nghe chú lúc ngủ | Nhớ ngày giỗ của 4–5 người theo âm lịch; tìm văn khấn và sắm lễ khi tới dịp; xem ngày tốt khi khai trương, nhập trạch | Gõ mõ "tích đức" cho vui và bớt căng thẳng; thiền ngủ, tập thở trước kỳ thi |
| Khó chịu với | Chữ nhỏ; app đổi giao diện; phải có mạng; màn hình rối | Phải tự đổi ngày âm sang dương mỗi năm; văn khấn trên mạng mỗi nơi một kiểu | App thiền toàn tiếng Anh; giọng dẫn khó nghe; chuỗi ngày bị reset |
| Cần nhất | Tờ lịch chữ to, nhắc mùng 1 / rằm kèm văn khấn, tủ kinh offline, widget | Nhắc giỗ trước 1 tuần, văn khấn tự điền ngày âm, danh sách sắm lễ | Gõ mõ có cấp độ và chuỗi ngày, tập thở không lời, widget |
| Bằng chứng | NC 1.4, 4.3, 5.3 | NC 1.2, 1.3, 1.5 | NC 2.3, 6.3 |

## 5. Phạm vi theo bản phát hành

| Bản | Tính năng | Mục tiêu của bản |
|---|---|---|
| Bản 1 (P0) | F01–F12 | Lõi dùng hằng ngày: lịch, widget, nhắc, Lễ Việt, văn khấn, gõ mõ, tủ kinh, hẹn giờ thiền; chạy offline; chỉ có nội dung chữ và âm thanh pháp khí |
| Bản 2 (P1) | F13–F20 | Phần nghe có audio, tập thở, nhật ký tu tập, xem ngày tốt, lịch Phật giáo, xin xăm, hình nền |
| Sau (P2) | F21–F27 | Thiền dẫn tiếng Việt, pháp thoại, lễ hội đình chùa, thắp nhang ảo, la bàn phong thủy, xếp hạng, đồng bộ nhiều thiết bị |

Ngày phát hành từng bản do Khang chốt. Một bản chỉ được phát hành khi đạt tiêu chí ra bản ở mục 15.

## 6. Trải nghiệm tổng thể

### 6.1 Nguyên tắc thiết kế

| Mã | Nguyên tắc | Áp dụng |
|---|---|---|
| DP1 | Gọn và trang nghiêm | Mỗi màn một việc chính; không chèn nội dung không liên quan; màu và hình ảnh trang nhã |
| DP2 | Chữ to, dễ đọc, không đổi giao diện đột ngột | Theo cỡ chữ hệ thống; khi đổi bố cục lớn phải cho người dùng giữ kiểu cũ |
| DP3 | Dùng được ngay | Không đăng ký; mọi tính năng bản 1 chạy không cần mạng |
| DP4 | Một chạm tới việc của hôm nay | Màn Hôm nay, widget và thông báo dẫn thẳng tới đúng bài khấn, bài kinh, ngày giỗ |
| DP5 | Không gây áp lực | Chuỗi ngày nhẹ nhàng; thông báo vừa đủ; tắt được từng loại |
| DP6 | Tôn trọng nội dung thiêng | Màn tụng, khấn, thiền không có yếu tố gây phân tâm; nội dung đúng từng chữ |

### 6.2 Điều hướng

Bản 1 có 4 tab; tab Nghe thêm vào ở bản 2.

| Tab | Nội dung | Bản |
|---|---|---|
| Hôm nay | Tờ lịch ngày (F01), thẻ việc sắp tới (F04, F05, F06), lối tắt tu tập, câu mỗi ngày; nút Cài đặt ở góc trên | 1 |
| Lịch | Lịch tháng và đổi ngày (F02), sự kiện và ngày giỗ (F04); xem ngày tốt (F17) | 1; F17 ở bản 2 |
| Lễ Việt | Các dịp lễ (F06), văn khấn (F07); lịch Phật giáo (F18) | 1; F18 ở bản 2 |
| Tu tập | Gõ mõ và chuỗi hạt (F09), tủ kinh (F10), thiền (F11); tập thở (F15), nhật ký (F16), xin xăm (F19) | 1; F15, F16, F19 ở bản 2 |
| Nghe | Chú, kinh tụng có chữ chạy, nhạc niệm Phật, nhạc thiền (F13, F14) | 2 |

### 6.3 Lần đầu mở app

1. **Màn chào**: tên app và một câu giá trị; nút "Bắt đầu".
2. **Chọn cỡ chữ**: 3 mức, có xem trước tờ lịch; mặc định theo cỡ chữ hệ thống.
3. **Chọn điều quan tâm**: "Lịch và lễ", "Tu tập" hoặc "Cả hai", để sắp thẻ trên màn Hôm nay; đổi lại được trong Cài đặt.
4. **Bật nhắc mùng 1, rằm và dịp lễ**: có màn giải thích trước khi hệ điều hành hỏi quyền thông báo. Android 13 trở lên bắt buộc xin quyền `POST_NOTIFICATIONS` lúc chạy ([Android](https://developer.android.com/develop/ui/views/notifications/notification-permission)); iOS cũng phải xin quyền thông báo.
5. **Gợi ý thêm widget**: hướng dẫn ngắn có ảnh; bỏ qua được.

Tiêu chí chấp nhận:

- Tối đa 5 bước, bước nào cũng có nút "Bỏ qua"; không đăng ký, không hỏi số điện thoại (có review chê app bắt số điện thoại, NC 6.3).
- Người dùng từ chối quyền thông báo vẫn dùng app bình thường; màn Hôm nay hiện thẻ "Bật nhắc" để họ bật lại sau.

### 6.4 Màn Hôm nay

Thứ tự khối từ trên xuống:

1. **Tờ lịch ngày** (F01); vuốt ngang để đổi ngày.
2. **Thẻ "Sắp tới"** (tối đa 3 thẻ): ngày mai là mùng 1 / rằm; dịp lễ trong 14 ngày tới; ngày giỗ trong 30 ngày tới. Bấm vào thẻ mở trang tương ứng.
3. **Lối tắt tu tập**: Gõ mõ, Tụng kinh, Thiền. Từ bản 2, lối tắt hiện thêm số lần gõ / số phút của hôm nay.
4. **Câu mỗi ngày**: ca dao, tục ngữ hoặc lời Phật dạy; chia sẻ được dạng ảnh.

Thứ tự khối 2 và 3 đổi theo lựa chọn ở bước 3 của mục 6.3. Màn Hôm nay có tối đa 1 thẻ giới thiệu tính năng mới tại một thời điểm.

### 6.5 Cài đặt

| Nhóm | Mục |
|---|---|
| Hiển thị | Cỡ chữ (theo hệ thống, chỉnh thêm trong app); tắt rung cho cả app; nền màn đọc (bản v2 bỏ chọn giao diện sáng / tối / theo máy, Khang chốt 19/12/2026) |
| Thông báo | Bật / tắt từng loại (mùng 1 và rằm, dịp lễ, giỗ, chuông chánh niệm); giờ nhắc |
| Thông tin tín chủ | Họ tên, địa chỉ (chỉ lưu trên máy) để điền vào văn khấn |
| Dữ liệu | Sao lưu (xuất file), khôi phục (nhập file) |
| Nội dung | Phiên bản nội dung; nguồn nội dung; nút kiểm tra cập nhật chỉ hiện khi đã có nơi tải gói mới (mục 9.3) |
| Hỗ trợ | Báo lỗi nội dung; góp ý; đánh giá app; chính sách quyền riêng tư; giới thiệu |
| Quyền riêng tư | Tắt gửi dữ liệu sử dụng ẩn danh; chỉ hiện khi app có gửi dữ liệu ra ngoài máy (bản 1 chỉ ghi log trong máy nên không hiện) |

### 6.6 Quy ước chung

- Tìm kiếm không dấu và không phân biệt hoa thường ("van khan ram" ra "Văn khấn rằm").
- Ngày giờ theo múi giờ của máy; âm lịch luôn tính theo giờ Việt Nam (mục 11.3).
- Chia sẻ dạng ảnh (tờ lịch, câu mỗi ngày) và dạng chữ (văn khấn).
- Rung phản hồi nhẹ cho gõ mõ, chuỗi hạt.
- Trạng thái trống luôn có hướng dẫn và nút hành động (vd chưa có ngày giỗ thì có nút "Thêm ngày giỗ").

## 7. Yêu cầu chức năng

### 7.1 Bản 1 (P0)

#### F01. Tờ lịch ngày

**Mục tiêu:** nhìn một lần là biết hôm nay âm lịch ngày nào và có điều gì cần biết.

**Câu chuyện người dùng:**

- Là cô Hạnh, tôi muốn mở app là thấy ngày âm thật to, để biết hôm nay có phải mùng 1, rằm không.
- Là anh Tuấn, tôi muốn xem giờ hoàng đạo và việc nên làm của một ngày bất kỳ trước khi chọn ngày làm việc lớn.

**Yêu cầu:**

- Hiển thị: thứ, ngày dương; ngày âm (ghi "nhuận" nếu là tháng nhuận); can chi của ngày, tháng, năm; tiết khí; giờ hoàng đạo; ngày hoàng đạo / hắc đạo; việc nên làm / nên kiêng; tuổi xung; một câu ca dao hoặc lời Phật dạy.
- Vuốt trái / phải sang ngày trước / sau; nút "Hôm nay" để quay về; chạm vào ngày dương để mở bộ chọn ngày.
- Thông tin lịch vạn sự (hoàng đạo, sao, trực, việc nên / kiêng, tuổi xung) tính theo bộ quy tắc dạng dữ liệu do đội nội dung chốt (mục 9.4); không viết cứng nội dung cho từng ngày.
- Chia sẻ tờ lịch dạng ảnh.

**Tiêu chí chấp nhận:**

- Ngày âm, can chi và tháng nhuận khớp 100% với bảng tham chiếu (mục 11.3) cho mọi ngày từ 1900 đến 2100.
- Nếu app đang mở lúc 0:00, tờ lịch tự sang ngày mới trong vòng 1 phút.
- Ở cỡ chữ hệ thống lớn nhất, ngày dương và ngày âm vẫn hiện đủ, không bị cắt.

**Bằng chứng:** review đòi lại sao tốt xấu và ca dao, chê chữ nhỏ ([Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN); NC 1.4).

#### F02. Lịch tháng và đổi ngày

**Mục tiêu:** xem cả tháng âm dương, tra và đổi ngày nhanh.

**Yêu cầu:**

- Lưới tháng: mỗi ô có số dương to, số âm nhỏ; ngày mùng 1 hiện kèm tháng âm (vd "1/10"); đánh dấu rằm, mùng 1, ngày lễ, ngày giỗ, ngày nghỉ lễ bằng màu riêng, có chú thích.
- Chạm vào một ngày để mở tờ lịch của ngày đó (F01).
- Đổi ngày dương → âm và âm → dương (chọn tháng nhuận nếu năm đó có); kết quả kèm can chi; có nút "Tạo sự kiện / ngày giỗ vào ngày này".
- Danh sách ngày lễ và ngày nghỉ lễ trong năm. Dữ liệu ngày nghỉ lễ cập nhật từ xa, không cần ra bản app mới.

**Tiêu chí chấp nhận:**

- Đổi ngày khớp bảng tham chiếu từ 1900 đến 2100. Ngày âm không tồn tại (vd ngày 30 của tháng thiếu, tháng nhuận không có trong năm đó) báo lỗi rõ ràng.
- Khi dữ liệu ngày nghỉ lễ trên máy chủ thay đổi, người dùng thấy thay đổi ở lần mở app có mạng kế tiếp.

**Bằng chứng:**

- Có review xin lịch tháng to rõ, có cả ngày tây và ta (06/2025) ([Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN)), và review báo app thiếu ngày nghỉ mới (08/2026) ([Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN)).
- Danh sách ngày nghỉ lễ đang thay đổi: tháng 8/2026, Bộ Nội vụ đề xuất thêm ngày 24/11 (Ngày Văn hóa Việt Nam) là ngày nghỉ hưởng nguyên lương ([Bộ Tư pháp, 04/08/2026](https://moj.gov.vn/portal/tin-tuc/chi-tiet/e-xuat-nghi-le-huong-nguyen-luong-ngay-van-hoa-viet-nam-tj8g4232db.html)).

#### F03. Widget

**Mục tiêu:** người dùng thấy ngày âm mỗi lần mở khoá điện thoại mà không cần mở app.

**Yêu cầu:**

| Widget | Android | iOS | Nội dung |
|---|---|---|---|
| Ngày nhỏ | 2×2 | small | Thứ, ngày dương, ngày âm |
| Ngày ngang | 4×2 | medium | Thêm can chi, và giờ hoàng đạo hoặc câu mỗi ngày (người dùng chọn) |
| Tháng | 4×4 | large | Lưới tháng âm dương; đánh dấu rằm, mùng 1, giỗ |
| Đếm ngược | 2×2 | small | Còn X ngày tới mùng 1 / rằm / dịp lễ / ngày giỗ do người dùng chọn |
| Màn hình khoá | Không làm ở bản 1 | accessory | Ngày âm trên một dòng |

- Tuỳ chỉnh ngay trong app và có xem trước: nền (trong suốt, màu, độ mờ), màu chữ (sáng / tối / theo máy), cỡ chữ (3 mức), ẩn / hiện dòng sự kiện.
- Chạm widget mở đúng màn (ngày, tháng, sự kiện).
- Tự sang ngày mới sau 0:00 mà không cần mở app.

**Ghi chú nền tảng:**

- iOS:
  - Widget phải viết bằng SwiftUI với WidgetKit ([Apple](https://developer.apple.com/documentation/widgetkit/creating-a-widget-extension)). Widget đọc dữ liệu do app chia sẻ qua App Group ([Apple](https://developer.apple.com/documentation/xcode/configuring-app-groups)).
  - Widget hay được xem có ngân sách khoảng 40–70 lần làm mới mỗi ngày. Nếu biết trước thời điểm cần đổi, nên dựng sẵn timeline cho nhiều ngày tới, các mục cách nhau ít nhất khoảng 5 phút ([Apple](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date)).
  - Widget màn hình khoá là accessory widget ([Apple](https://developer.apple.com/documentation/widgetkit/creating-accessory-widgets-and-watch-complications)).
- Android: dùng Glance ([Android](https://developer.android.com/develop/ui/compose/glance/create-app-widget)). `updatePeriodMillis` chỉ cập nhật tối đa 30 phút một lần, nên muốn đổi ngày đúng lúc nửa đêm thì app phải tự lên lịch cập nhật ([Android](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)).

**Tiêu chí chấp nhận:**

- Sau 0:00, widget hiện ngày mới trong vòng 5 phút trên mọi máy trong ma trận kiểm thử (mục 15), kể cả khi người dùng không mở app 3 ngày liền.
- Ở cỡ chữ lớn nhất, widget nhỏ vẫn đọc được ngày dương và ngày âm.
- Tuỳ chỉnh nền và màu chữ chạy đúng trên Samsung, Xiaomi (HyperOS), Oppo, Pixel và iPhone.

**Bằng chứng:** các yêu cầu và lỗi về widget ([Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN), [Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN); NC 1.4).

#### F04. Nhắc giỗ và sổ tưởng niệm

**Mục tiêu:** không quên ngày giỗ, và có sẵn văn khấn, sắm lễ khi tới ngày.

**Câu chuyện người dùng:** Là anh Tuấn, tôi nhập ngày mất âm lịch của ông bà một lần và năm nào cũng được nhắc trước một tuần.

**Yêu cầu:**

- Thêm người đã khuất: tên, quan hệ (ông, bà, cha, mẹ…), ngày mất âm lịch (có tháng nhuận). Nếu chỉ biết ngày dương thì app tự đổi sang âm. Ảnh và ghi chú (món cúng, nơi thờ) là tuỳ chọn.
- Ảnh người đã khuất (bổ sung 28/11/2026):
  - P0: chọn ảnh từ thư viện ảnh của máy bằng bộ chọn của hệ điều hành, không xin quyền ảnh; canh khung vòm 4:5 (kéo, chụm phóng to, xoay); đổi ảnh, gỡ ảnh (có Hoàn tác). Chưa có ảnh thì hiện đèn hoa sen trang nhã. Ảnh hiện ở danh sách, form và trang ngày giỗ.
  - P0: ảnh được cắt, thu nhỏ, bỏ thông tin vị trí, chỉ lưu trên máy; có trong file sao lưu (F12).
  - P1: đen trắng cho ảnh cũ. P2: chụp ảnh ngay trong app (cần thêm quyền camera).
  - Màn: `design/user-flow.md` 4.4, 4.10–4.12; cách làm hai nền tảng: `tech-design.md` mục 13.3.
- App tự tính ngày giỗ dương lịch của từng năm, và hiện loại giỗ (giỗ đầu, giỗ hết, giỗ thường) theo quy tắc do đội nội dung chốt (mục 9.4).
- Nhắc mặc định: trước 7 ngày lúc 9:00 và chiều hôm trước lúc 18:00. Người dùng đổi được số ngày nhắc trước (1–30) và giờ nhắc.
- Từ thông báo hoặc thẻ trên Hôm nay, mở trang ngày giỗ có nút văn khấn giỗ đúng loại và danh sách sắm lễ.
- Sự kiện cá nhân khác theo âm hoặc dương lịch, lặp hằng năm hoặc không lặp (sinh nhật âm lịch, kỷ niệm).
- Mọi dữ liệu chỉ lưu trên máy, có sao lưu (F12).

**Tiêu chí chấp nhận:**

- Ngày giỗ dương lịch của 10 năm tới khớp bảng tham chiếu, kể cả trường hợp người mất vào tháng nhuận hoặc ngày 30 (theo quy tắc đã chốt).
- Lời nhắc tới đúng ngày ≥ 99% trong thử nghiệm 7 ngày (mục 15). Khi người dùng tắt quyền thông báo, màn Hôm nay vẫn hiện thẻ ngày giỗ sắp tới.
- Chọn, canh, đổi, gỡ ảnh chạy trên Android 11 trở lên và iOS 17 trở lên mà app không xin quyền ảnh hay camera; ảnh còn nguyên sau khi sao lưu rồi khôi phục.

**Bằng chứng:** Lịch Âm Việt đưa "Nhắc Ngày Giỗ" vào tên app và ảnh store "Không quên ngày giỗ"; có người dùng xin nhắc trước 2 tuần ([Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN); NC 1.3, 1.5).

#### F05. Nhắc mùng 1, rằm và dịp lễ

**Yêu cầu:**

- Bật mặc định khi người dùng cho quyền: nhắc mùng 1 và rằm lúc 18:00 hôm trước; tuỳ chọn thêm 6:00 sáng của ngày đó.
- Dịp lễ lớn (Phụ lục A): nhắc trước 7 ngày và trước 1 ngày; bật / tắt được từng dịp.
- Nội dung thông báo ghi rõ ngày, vd "Mai là rằm tháng 10, thứ Năm". Bấm vào mở bài khấn của ngày; nơi hệ điều hành cho phép thì có thêm nút "Tụng kinh".
- Nhắc mùng 1, rằm và dịp lễ không cần đúng từng phút; cho phép lệch vài phút để tiết kiệm pin (mục 11.4).

**Tiêu chí chấp nhận:**

- Độ tin cậy như F04.
- Không quá 2 lời nhắc loại này trong một ngày, không tính chuông chánh niệm.

**Bằng chứng:** nhịp tìm kiếm quanh mùng 1 và rằm, và thời điểm tìm kiếm trước dịp lễ (NC 7.2, 7.3).

#### F06. Lễ Việt theo dịp

**Yêu cầu:**

- Danh sách các dịp lễ trong năm (Phụ lục A), xếp theo dịp gần nhất, có đếm ngược và ngày âm / dương của năm nay.
- Trang của từng dịp: ý nghĩa (ngắn), thời gian, sắm lễ / mâm cúng (danh sách đánh dấu được, có chay / mặn khi phù hợp), các bài văn khấn liên quan, lưu ý nếu có.
- Dịp trong 14 ngày tới hiện thẻ trên Hôm nay; dịp trong 1 ngày tới hiện thẻ nổi bật.
- Nội dung cập nhật từ xa.

**Tiêu chí chấp nhận:**

- Thẻ dịp lễ xuất hiện đúng 14 ngày trước dịp.
- Danh sách sắm lễ giữ trạng thái đã đánh dấu tới hết ngày lễ.

**Bằng chứng:**

- Tìm kiếm cho từng dịp chỉ tăng mạnh vài ngày trước lễ (NC 7.2, 7.4).
- Cách trình bày ba phần ý nghĩa, sắm lễ, lời khấn của [Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN) (NC 1.2).

#### F07. Thư viện văn khấn

**Yêu cầu:**

- Bản đầu có ít nhất 50 bài, chia nhóm (Phụ lục B).
- Mỗi bài gồm: tên, dùng khi nào, sắm lễ, lời khấn.
- Tự điền vào lời khấn:
  - ngày âm lịch và năm can chi của hôm nay, hoặc của ngày người dùng chọn;
  - họ tên và địa chỉ tín chủ, nếu người dùng đã nhập trong Cài đặt (chỉ lưu trên máy).

  Chỗ chưa có dữ liệu hiện "…" để người dùng tự đọc.
- Tìm không dấu, yêu thích, bài xem gần đây.
- Đọc trong màn đọc chung (F08).

**Tiêu chí chấp nhận:**

- Tìm "van khan ram" thì bài khấn rằm nằm trong 3 kết quả đầu.
- Lời khấn điền đúng ngày âm của ngày đã chọn.

**Bằng chứng:** app văn khấn có 50 bài chia 3 phần; app lịch lớn có 88 bài ([Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN), [Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN); NC 1.2). "Văn khấn" là keyword dịp lễ lớn thứ hai trên tìm kiếm web (NC 7.1).

#### F08. Màn đọc chung (văn khấn, kinh)

**Yêu cầu:**

- Cỡ chữ A- / A+ (5 mức, cộng thêm vào cỡ chữ hệ thống); nền sáng / giấy ngà / tối; giãn dòng.
- Giữ màn hình sáng khi đang đọc (bật / tắt được); mục lục nhảy nhanh cho bài dài; nhớ vị trí đang đọc; dùng offline.
- Nút "Báo sai chữ": gửi mã bài, phiên bản nội dung và đoạn đang xem qua email hoặc biểu mẫu; không cần tài khoản.

**Tiêu chí chấp nhận:**

- Cài đặt đọc được nhớ cho mọi bài.
- Giữ màn hình sáng chỉ có tác dụng khi màn đọc đang mở.

**Bằng chứng:**

- Người dùng xin nền ngà như trang sách, chữ rõ ([Kinh Trì Tụng](https://play.google.com/store/apps/details?id=one.rollingst.kinh_tri_tung&hl=vi&gl=VN)) và báo thiếu chữ trong bài chú (NC 4.3).
- App văn khấn có A- / A+ và giữ màn hình sáng khi đọc ([Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN)).

#### F09. Gõ mõ, chuông, chuỗi hạt

**Yêu cầu:**

- Mõ, chuông, khánh: gõ bằng cách chạm, có hiệu ứng và rung nhẹ; ít nhất 3 tiếng mõ và 3 tiếng chuông.
- Chuỗi hạt 108: vuốt từng hạt, rung nhẹ mỗi hạt, rung khác khi tròn một chuỗi.
- Bộ đếm: số lần hôm nay và tổng số; đặt mục tiêu (vd 108), báo khi đạt.
- Tự gõ theo nhịp, chỉnh từ rất chậm tới rất nhanh. Bản 1 chạy khi màn hình đang mở; phát tiếp khi khoá máy làm ở bản 2 cùng F14.
- Âm thanh:
  - gõ nhanh liên tục không mất tiếng, các tiếng chồng lên nhau tự nhiên;
  - chuỗi hạt: mỗi hạt một tiếng nhẹ (hạt gỗ chạm nhau); tròn chuỗi thì một tiếng chuông nhỏ; tắt riêng từng loại được;
  - tiếng phát cùng lúc với rung và hoạt ảnh của chính lần chạm đó (`design/motion-spec.md` mục 3, 7, 8);
  - âm lượng riêng của pháp khí và công tắc tắt tiếng, ở sheet chọn tiếng (màn 7.4) và cài đặt chuỗi hạt (màn 7.10); âm lượng tổng theo phím âm lượng của máy;
  - tiếng pháp khí trộn chung với nhạc của app khác (vd đang mở nhạc niệm Phật ở app khác), không làm app kia dừng;
  - trên iOS có tuỳ chọn vẫn kêu khi gạt công tắc im lặng (mục 11.6).

**Tiêu chí chấp nhận:**

- Chạm 10 lần mỗi giây không mất lần đếm nào.
- Độ trễ âm thanh đo trên máy tầm trung được ghi vào báo cáo kiểm thử. Ngưỡng chấp nhận chốt ở bản thiết kế kỹ thuật.

**Bằng chứng:** app gõ mõ top có 335 nghìn lượt cài. Người dùng khen tiếng chuông thật, chê âm thanh trễ so với tay, xin chỉnh nhịp và thêm tiếng ([Gõ Mõ Tụng Kinh](https://play.google.com/store/apps/details?id=com.workleast.GoMoTungKinh&hl=vi&gl=VN), [Gõ mõ tụng kinh. Văn khấn Phật](https://play.google.com/store/apps/details?id=julie.tungkinh.gomo.conhac&hl=vi&gl=VN); NC 2.2, 2.3, 4.3).

#### F10. Tủ kinh đọc

**Yêu cầu:**

- Bản đầu có các bài nhật tụng và các chú phổ biến (Phụ lục B); mỗi bài có giới thiệu ngắn và nguồn bản dịch / người dịch.
- Danh mục, yêu thích, tìm không dấu, nhớ đoạn đang đọc.
- Đọc trong màn đọc chung (F08).

**Tiêu chí chấp nhận:**

- 100% bài có nguồn được phép dùng và đã đối chiếu với nguồn (mục 9.2).
- Mở bài bất kỳ không cần mạng.

**Bằng chứng:** "chú đại bi" được tìm đều quanh năm ([Google Trends](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&q=ch%C3%BA%20%C4%91%E1%BA%A1i%20bi,kinh%20%C4%91%E1%BB%8Ba%20t%E1%BA%A1ng,kinh%20a%20di%20%C4%91%C3%A0,kinh%20ph%E1%BB%95%20m%C3%B4n,l%E1%BB%8Bch%20%C3%A2m&hl=vi); NC 4.4). Người dùng bắt lỗi thiếu chữ rất sát (NC 4.3).

#### F11. Hẹn giờ thiền và chuông chánh niệm

**Yêu cầu:**

- Hẹn giờ thiền:
  - thời lượng 5–120 phút;
  - chuông bắt đầu, chuông giữa buổi mỗi N phút (tuỳ chọn), chuông kết thúc; chọn tiếng chuông;
  - đếm ngược chuẩn bị 10 giây.
- Chuông chánh niệm:
  - khoảng cách 15 / 30 / 45 / 60 phút;
  - khung giờ (vd 7:00–21:00) và ngày trong tuần;
  - tắt nhanh ngay từ thông báo.
- Cả hai loại chuông phải kêu đúng giờ khi màn hình tắt (mục 11.4, 11.6).
- Âm thanh nền khi thiền (mưa, suối, chuông gió…) hoặc tệp nhạc người dùng chọn trên máy: làm ở bản 2, cùng hạ tầng phát nền của F14 (mục 7.2, 9.5).

**Tiêu chí chấp nhận:**

- Trong thử nghiệm 8 giờ trên ma trận máy, ≥ 95% số chuông kêu lệch không quá 1 phút.
- Hẹn giờ 60 phút rồi khoá máy, chuông kết thúc vẫn kêu.

**Bằng chứng:** chuông chánh niệm của app Làng Mai được khen nhiều, nhưng có người báo chuông "lúc có tiếng lúc không"; có người xin thiền 1–2 giờ ([Plum Village](https://play.google.com/store/apps/details?id=org.plumvillageapp&hl=vi&gl=VN), [Zentam](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN); NC 6.2, 6.3).

#### F12. Nền tảng: offline, không tài khoản, cỡ chữ, dữ liệu

**Yêu cầu:**

- **Offline**: mọi tính năng bản 1 chạy không cần mạng; nội dung đóng gói sẵn trong app; có mạng thì cập nhật nội dung, không có mạng vẫn dùng được.
- **Không tài khoản.**
- **Cỡ chữ**:
  - theo cỡ chữ hệ thống, cộng thêm mức chỉnh trong app. Android 14 trở lên cho phép phóng chữ tới 200% ([Android](https://developer.android.com/about/versions/14/features)); iOS dùng Dynamic Type;
  - không khoá cỡ chữ: chữ luôn scale theo cài đặt của máy.
- **Giao diện**: chỉ sáng (bản v2 "sen giấy dó", Khang chốt 19/12/2026; trước đó sáng / tối / theo máy). Đọc buổi tối dùng nền màn đọc Tối.
- **Dữ liệu người dùng**:
  - lưu trên máy và giữ nguyên qua mọi bản cập nhật (có test migration);
  - sao lưu bằng hai cách: xuất / nhập file (chuyển được giữa Android và iOS) và sao lưu của hệ điều hành. Android Auto Backup cho tối đa 25 MB mỗi app ([Android](https://developer.android.com/identity/data/autobackup)).
- **Quyền riêng tư**: không gửi tên người đã khuất, ghi chú hay thông tin tín chủ ra khỏi máy.

**Tiêu chí chấp nhận:**

- Tắt mạng rồi cài mới, mọi tính năng bản 1 vẫn dùng được.
- Cập nhật từ bất kỳ bản cũ nào không mất dữ liệu (test tự động cho mọi phiên bản schema).
- Xuất file trên Android rồi nhập trên iOS (và ngược lại) ra đủ dữ liệu.

**Bằng chứng:** các lời chê phải có mạng, mất dữ liệu sau cập nhật, bắt số điện thoại (NC 4.3, 5.3, 6.3).

### 7.2 Bản 2 (P1)

#### F13. Tụng kinh có chữ chạy

- Audio tụng đi kèm mốc thời gian của từng dòng (đội nội dung làm).
- Màn tụng:
  - chữ tự cuộn, tô dòng đang đọc, chạm dòng để nhảy tới;
  - tốc độ 0,75–1,5×; hẹn giờ tắt;
  - với bài chú, lặp theo số biến (1 / 3 / 7 / 21 / 108).
- Tự gõ mõ theo nhịp của bài (nhịp do đội nội dung đánh dấu).
- Tiêu chí: chữ lệch tiếng không quá 0,5 giây; lặp đúng số biến; số biến được ghi vào nhật ký (F16).
- Bằng chứng: nhiều app kinh bị chê hoặc bị xin vì chữ không khớp tiếng tụng, vd "vừa nghe vừa dò đọc theo rất là rối" ([Kinh Pháp Hoa](https://play.google.com/store/apps/details?id=com.kb.kinhphaphoa&hl=vi&gl=VN)). [A di đà kinh](https://play.google.com/store/apps/details?id=net.vnfn.adida&hl=vi&gl=VN) đã làm chọn dòng, tự cuộn và đổi màu dòng đang đọc (NC 4.2, 4.3).

#### F14. Trình phát nghe

- Danh mục: chú, kinh tụng, nhạc niệm Phật, nhạc thiền.
- Trình phát:
  - nghe nền, điều khiển ở màn hình khoá và thông báo;
  - hẹn giờ ngủ (15 / 30 / 60 phút, hết bài); lặp bài / danh sách; tua 15 giây; nhớ vị trí đang nghe;
  - tải về nghe offline.
- Xe hơi: hỗ trợ Android Auto. App media cho xe phải đạt yêu cầu chất lượng cho xe mới được lên Google Play cho Android Auto ([Android](https://developer.android.com/training/cars/media)). CarPlay để P2 vì phải xin CarPlay entitlement của Apple ([Apple](https://developer.apple.com/carplay/)).
- Chỉ dùng nội dung có giấy phép (mục 9.5).
- Ghi chú nền tảng: mục 11.6.
- Bằng chứng: người dùng app nghe khen nghe nền và hẹn giờ ngủ, chê phải có mạng và ngừng phát giữa bài ([Thần chú Phật Giáo](https://play.google.com/store/apps/details?id=com.khangbui.xradio1&hl=vi&gl=VN), [Pháp Quang](https://play.google.com/store/apps/details?id=com.pqsoft.phapquang&hl=vi&gl=VN); NC 5.3).

#### F15. Tập thở

- Các mẫu nhịp thở (4-7-8, thở hộp, thở cơ hoành) và nhịp tự tạo.
- Thở theo hình động; có rung và âm báo chuyển pha; không cần giọng nói; chọn thời lượng buổi tập.
- Bằng chứng: [Prana Breath](https://play.google.com/store/apps/details?id=com.abdula.pranabreath&hl=vi&gl=VN) không có giọng nói, có 6 triệu lượt cài toàn cầu và được người Việt khen vì có tiếng Việt (NC 6.2, 6.3).

#### F16. Nhật ký tu tập

- Gom dữ liệu: số lần gõ mõ, số biến tụng, số phút thiền, số phút thở.
- Chuỗi ngày, với 1 ngày "nghỉ" mỗi tuần không làm đứt chuỗi (theo DP5).
- Cấp độ; mở khoá dần mõ / chuông / tràng hạt / hình nền.
- Widget "hôm nay đã tu tập".
- Tiêu chí: chuỗi ngày không bị reset sai khi đổi múi giờ hoặc đổi ngày giờ hệ thống.
- Bằng chứng: người dùng gõ mõ xin cấp độ và mở khoá dụng cụ; có người báo chuỗi điểm danh bị reset về 0 ([Insight Timer](https://play.google.com/store/apps/details?id=com.spotlightsix.zentimerlite2&hl=vi&gl=VN); NC 2.3, 6.3).

#### F17. Xem ngày tốt theo việc

- Chọn việc (cưới hỏi, động thổ, nhập trạch, khai trương, mua xe, xuất hành), khoảng thời gian và tuổi gia chủ (tuỳ chọn).
- Kết quả là danh sách ngày tốt kèm lý do; ghi rõ "nội dung mang tính tham khảo".
- Quy tắc tính do đội nội dung chốt (mục 9.4).
- Bằng chứng: hai app lịch lớn nhất đều có tính năng này (NC 1.2).

#### F18. Lịch Phật giáo

- Ngày vía, Phật Đản, Vu Lan; nhắc trước; gợi ý bài kinh của ngày.
- Danh sách ngày vía do đội nội dung lập từ nguồn có thẩm quyền (mục 9.4).
- Bằng chứng: app tổng hợp [Zentam](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN) đã đưa lịch ngày vía vào (NC 5.2).

#### F19. Xin xăm

- Luồng: khấn → lắc máy → nhận số xăm → giải xăm (lời thơ, ý nghĩa, kết quả theo chủ đề).
- Tra nghĩa thẻ theo số (cho người xin xăm ở chùa thật); lịch sử quẻ; chia sẻ quẻ dạng ảnh.
- Ghi rõ "nội dung mang tính tham khảo", như app top đang ghi "Nội dung mang tính chất tham khảo và giải trí" ([Xin Xăm Mỗi Ngày](https://play.google.com/store/apps/details?id=xemboi.tinh.duyen.yeu.xinxammoingay&hl=vi&gl=VN)).
- Bằng chứng: Xin Xăm Mỗi Ngày có 1,1 triệu lượt cài; có người dùng xin đủ nghĩa 100 thẻ xăm để tra quẻ xin ở nơi khác (NC 2.2, 2.3).

#### F20. Hình nền

- Hình Phật / Bồ Tát dùng làm nền cho màn tụng, màn gõ mõ.
- Android cho đặt làm hình nền điện thoại; iOS cho lưu vào ứng dụng Ảnh.
- Chỉ dùng hình có giấy phép (mục 9.5).
- Bằng chứng: tính năng đổi hình nền được khen (NC 4.3).

#### F28. Đọc to văn khấn và kinh

Xếp bản 2 (P1): đọc tiếp khi khoá máy cần hạ tầng phát nền của F14, và từng bài cần soát cách đọc trước khi mở.

- Nút "Đọc to" ở màn đọc chung (F08). Thanh điều khiển nổi gồm:
  - phát / dừng, lùi / tới một đoạn;
  - tốc độ 0,75–1,5×; chọn giọng; hẹn giờ tắt.

  Câu đang đọc được tô sáng, màn tự cuộn theo.
- Hai nguồn giọng:
  - Văn khấn (có phần tự điền: ngày âm, tên tín chủ): đọc bằng giọng đọc của hệ điều hành, chạy offline khi máy đã có giọng tiếng Việt.
  - Kinh, chú (chữ cố định): audio đọc sẵn bằng giọng có vùng miền, dùng chung kho và trình phát với F13, F14; tải một lần rồi nghe offline.
- Giọng Bắc / Trung / Nam: chọn được khi nguồn có. FPT.AI có giọng nữ, nam ở cả ba miền ([FPT.AI, Text to Speech](https://docs.fpt.ai/docs/vi/speech/api/text-to-speech)). Giọng của hệ điều hành thì chỉ chọn trong số giọng tiếng Việt máy đang có.
- Máy không có giọng tiếng Việt: báo rõ và mở cài đặt giọng đọc của máy.
- Lặp biến (P1, ra cùng F28; bổ sung 28/11/2026). Nhiều bài khấn, kinh, chú được tụng nhiều biến, nên cấu hình lặp nằm ngay trên thanh đọc to:
  - số biến 1 / 3 / 7 / 21 / 108, tuỳ chỉnh tới 1 080, hoặc không giới hạn tới khi dừng;
  - nghỉ giữa các biến: không, 2, 5, 10 giây;
  - phần lặp: "Phần chính" (khai kinh và hồi hướng đọc một lần, lặp phần giữa; đội nội dung đánh dấu từng bài) hoặc "Cả bài";
  - khi đủ số biến: dừng, hoặc đọc bài kế trong danh sách;
  - bộ đếm "Biến 3 / 7" trên thanh, đếm ngược giữa các biến, thẻ "Đã đủ 7 biến"; tiếng khánh nhỏ sau mỗi biến (tuỳ chọn);
  - đếm vào chuỗi hạt (P1): mỗi biến là một hạt, cộng vào số hạt hôm nay và vòng đang lần (F09);
  - màn: `design/user-flow.md` luồng 12 (12.1–12.5); cách làm: `tech-design.md` mục 12.
- Tiêu chí chấp nhận:
  - câu được tô không lệch quá một câu so với tiếng;
  - số biến đếm đúng kể cả khi tạm dừng, có cuộc gọi hay mở lại app; khoảng nghỉ lệch không quá 0,5 giây; bật đếm vào chuỗi hạt thì mỗi biến cộng đúng 1 hạt;
  - mọi bài trong danh mục bản 1 đọc đúng dấu, đội nội dung đã nghe soát;
  - có cuộc gọi thì dừng, xong thì tiếp tục được.
- Bằng chứng: người dùng app kinh muốn chữ chạy khớp tiếng tụng, nghe lặp, dùng offline (NC, tóm tắt). Đọc to giúp người lớn tuổi mỏi mắt (gợi ý của người viết).
- So sánh cách làm giọng đọc, giấy phép, chi phí, offline: `tech-design.md` mục 12.

### 7.3 Làm sau (P2)

| Mã | Tính năng | Yêu cầu chính | Phụ thuộc / ghi chú | Bằng chứng |
|---|---|---|---|---|
| F21 | Thiền dẫn tiếng Việt | Lộ trình 7 ngày cho người mới, thiền ngủ | Cần giọng đọc tốt và thu âm chuyên nghiệp | Giọng dẫn dở bị chê nặng (NC 6.3) |
| F22 | Pháp thoại theo chủ đề | Chủ đề nhân quả, gia đình, tâm an… | Chỉ nội dung có phép; không gắn app với một giảng sư | NC 5.3, 5.5 |
| F23 | Lễ hội đình chùa | Lễ hội theo mùa, nhãn "đang diễn ra / sắp tới", sự tích, lễ vật | Đội nội dung lập danh sách | [Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN) thêm tab này ở bản 08/2026 (NC 1.2) |
| F24 | Thắp nhang, bàn thờ ảo | Thắp nhang, dâng hoa, thả đèn ảo kèm lời khấn | Thiết kế trang nghiêm | Báo cáo gốc mục 4; người dùng Zentam xin thêm thắp nhang (NC 5.3) |
| F25 | La bàn phong thủy | La bàn theo tuổi, hiệu chỉnh và thước thăng bằng, thước Lỗ Ban | Có thể tách thành app riêng | Lời chê chính ở nhóm la bàn là độ chính xác (NC 3) |
| F26 | Xếp hạng và chia sẻ | Bảng xếp hạng gõ mõ / tụng kinh; chia sẻ tờ lịch, quẻ xăm dạng ảnh | Cần máy chủ cho xếp hạng | Người dùng trẻ xin "leo rank" (NC 2.3) |
| F27 | Đồng bộ nhiều thiết bị | Đồng bộ sự kiện, ngày giỗ, nhật ký | Cần máy chủ hoặc tài khoản, ngược với DP3; cân nhắc sao lưu qua Google Drive / iCloud của chính người dùng | Lịch Âm Việt dùng đồng bộ làm điểm khác biệt (NC 1.2) |

### 7.4 Đề xuất thêm (28/11/2026, gợi ý của người viết)

Các tính năng nhỏ làm UX tốt hơn, lấy từ app đối thủ trong deep-dive hoặc thông lệ của app cùng loại.

| Tính năng | Giá trị | Bản |
|---|---|---|
| Giao diện tối | Đọc, khấn buổi tối không chói mắt; đã vẽ mẫu (`design/giao-dien-toi.png`). Bản v2 (Khang chốt 19/12/2026): bỏ giao diện tối của app, giữ nền màn đọc Tối cho đọc / khấn buổi tối | P0 (bản v2: thay bằng nền đọc Tối) |
| Chia sẻ ảnh tờ lịch, câu mỗi ngày | Gửi cho người nhà qua Zalo, Facebook; đã có ở màn 2.6, 2.7 | P0 |
| Văn khấn yêu thích, xem gần đây, tìm không dấu | Mở lại bài hay dùng trong một chạm; đã có ở màn 5.4, 5.5 | P0 |
| Giữ màn hình sáng khi đọc, khấn, lần hạt | Không bị tắt màn giữa bài; đã có ở màn 6.2, 7.10 | P0 |
| Tắt rung chung trong Cài đặt | Cho người không thích rung; công tắc "Rung khi chạm" ở màn 10.2 tắt rung của cả app, chuỗi hạt vẫn có công tắc riêng | P0 |
| Âm lượng riêng và tắt tiếng pháp khí | Gõ mõ ở nơi đông người, hoặc khi đang nghe nhạc ở app khác | P0 |
| Hẹn giờ tắt cho đọc to, nhạc nền, nghe | Nghe trước khi ngủ không chạy suốt đêm; app nghe được khen điểm này (NC 5.3) | P1 |
| Nhắc ngày chay trong tháng | Người ăn chay theo tháng (2, 4, 6, 10 ngày) biết trước ngày chay | P1 |
| Nhắc tu tập hằng ngày theo giờ người dùng chọn | Giữ thói quen gõ mõ, tụng, thiền; đi cùng nhật ký tu tập (F16) | P1 |
| Widget gõ mõ, lần hạt nhanh | Gõ ngay trên màn hình chính; iOS 17 có nút trong widget (mục 11.5) | P1 |
| Một ô tìm cho cả văn khấn, kinh, dịp lễ | Không phải nhớ bài nằm ở tab nào | P1 |
| Ảnh đen trắng cho ảnh thờ cũ | Ảnh cũ đã phai màu nhìn trang nghiêm, rõ nét hơn | P1 |
| Lật trang kinh như sách thật | Kiểu đọc quen với người hay tụng kinh sách giấy; chuyển động ở `design/motion-spec.md` mục 13 | P1 |
| Chụp ảnh thờ bằng camera trong app | Chụp lại ảnh đang đặt trên bàn thờ; cần thêm quyền camera | P2 |
| In hoặc xuất PDF văn khấn chữ to | Người lớn tuổi quen khấn theo tờ giấy | P2 |
| Chia sẻ danh sách ngày giỗ cho người trong nhà bằng tệp | Cả nhà cùng nhớ giỗ mà không cần tài khoản | P2 |
| Thêm ngày giỗ, rằm vào lịch của máy bằng tệp lịch (.ics) | Thấy ngày giỗ ngay trong lịch Google, lịch iPhone | P2 |

## 8. Thông báo và nhắc

### 8.1 Ma trận

| Loại | Mặc định | Độ chính xác cần | Android | iOS |
|---|---|---|---|---|
| Mùng 1, rằm | Bật; 18:00 hôm trước | Trong ngày; lệch vài phút được | Báo thức không chính xác hoặc WorkManager | Thông báo cục bộ theo lịch |
| Dịp lễ | Bật; trước 7 ngày và 1 ngày, 9:00 | Như trên | Như trên | Như trên |
| Giỗ | Bật khi tạo; trước 7 ngày lúc 9:00 và 18:00 hôm trước | Như trên | Như trên | Như trên |
| Chuông kết thúc thiền | Theo từng phiên | Đúng phút | Báo thức chính xác (mục 11.4) | Thông báo cục bộ có tiếng chuông, hoặc phát tiếp âm thanh nền khi người dùng có bật âm nền (mục 11.6) |
| Chuông chánh niệm | Tắt | Đúng phút | Báo thức chính xác; khoảng cách tối thiểu 15 phút | Thông báo lặp theo giờ / phút |

### 8.2 Quy tắc

- Luôn có màn giải thích trước khi hỏi quyền thông báo (mục 6.3).
- Mỗi thông báo ghi tên dịp và ngày cụ thể; tắt được từng loại trong Cài đặt.
- **Ngân sách thông báo trên iOS:**
  - hệ thống chỉ giữ 64 thông báo cục bộ sắp tới nhất của một app; một thông báo tự lặp chỉ tính là 1 ([Apple](https://developer.apple.com/documentation/uikit/uilocalnotification), trang của API cũ UILocalNotification);
  - thông báo lặp đặt bằng tham số `repeats` của `UNCalendarNotificationTrigger` ([Apple](https://developer.apple.com/documentation/usernotifications/uncalendarnotificationtrigger));
  - vì vậy app cần một bộ lập lịch chung: ưu tiên giỗ, rồi dịp lễ, rồi mùng 1 / rằm, rồi chuông chánh niệm (chuông chánh niệm dùng tối đa 32 chỗ); chỉ lên lịch cho khoảng thời gian gần nhất, và lên lịch lại mỗi khi mở app.
- **Doze trên Android:** báo thức `setAndAllowWhileIdle()` / `setExactAndAllowWhileIdle()` không kêu dày hơn 1 lần / 9 phút / app ([Android](https://developer.android.com/training/monitoring-device-state/doze-standby)), nên khoảng cách chuông chánh niệm tối thiểu là 15 phút.
- **Âm thanh thông báo trên iOS** phải ngắn hơn 30 giây; dài hơn thì hệ thống phát tiếng mặc định ([Apple](https://developer.apple.com/documentation/usernotifications/unnotificationsound)).
- **Sau khi máy khởi động lại, đổi giờ hoặc đổi múi giờ:** app phải lên lịch lại toàn bộ lời nhắc. Trên Android, báo thức mặc định bị huỷ khi tắt máy; muốn đặt lại phải có quyền `RECEIVE_BOOT_COMPLETED` ([Android](https://developer.android.com/develop/background-work/services/alarms)).

## 9. Nội dung

### 9.1 Danh mục nội dung bản 1

| Loại | Số lượng tối thiểu | Ghi chú |
|---|---|---|
| Văn khấn | 50 bài | Ba phần: dùng khi nào, sắm lễ, lời khấn; có chỗ điền tự động (F07) |
| Dịp lễ | Các dịp ở Phụ lục A | Ý nghĩa, thời gian, sắm lễ, bài khấn liên quan |
| Kinh và chú | Khoảng 15 bài (Phụ lục B) | Ghi nguồn bản dịch, người dịch |
| Câu mỗi ngày | 365 câu | Ca dao, tục ngữ, lời Phật dạy; có nguồn |
| Quy tắc lịch vạn sự | 1 bộ | Hoàng đạo, sao, trực, việc nên / kiêng, tuổi xung; ghi sách tham chiếu |
| Ngày nghỉ lễ | Theo từng năm | Cập nhật mỗi năm theo văn bản chính thức |
| Âm thanh pháp khí | 3 mõ, 3 chuông, 1 khánh | Thu âm riêng hoặc mua giấy phép |

### 9.2 Quy trình biên tập và kiểm

Bản 1 không có lớp người duyệt nội dung (Khang bỏ ngày 21/12/2026).

1. Chọn nguồn được phép dùng lại (mục 9.5), ghi nguồn ở `docs/research/`; văn khấn soạn theo khuôn cổ truyền có dẫn nguồn.
2. Đối chiếu từng chữ với nguồn và soát chính tả. Không tự viết, tự sửa lời kinh, chú; không có nguồn được phép dùng thì không đưa vào app.
3. Nhập vào gói nội dung có phiên bản. Bài chưa có người duyệt thì trang bài kinh không hiện dòng "Người duyệt".
4. Kiểm trên app (hiển thị, chỗ điền tự động, tìm kiếm), rồi phát hành.

### 9.3 Cập nhật nội dung từ xa

Bản 1 dùng gói đóng sẵn trong app; phần tải gói từ xa làm khi có nơi đặt gói (tech-design mục 18 việc 8). Tới lúc đó sửa nội dung bằng bản app mới.

- Nội dung chia thành gói có phiên bản. Khi có mạng, app tải phần thay đổi; tải lỗi thì giữ bản cũ.
- Rút lại được một bài sai mà không cần ra bản app mới.
- Mục tiêu: lỗi nội dung đã xác nhận được sửa tới người dùng trong vòng 72 giờ.

### 9.4 Quy tắc đội nội dung phải chốt trước khi code

- Ngày giỗ của người mất vào tháng nhuận, hoặc mất ngày 30 mà năm sau tháng đó chỉ có 29 ngày.
- Cách gọi giỗ đầu / giỗ hết / giỗ thường theo số năm.
- Bộ quy tắc lịch vạn sự và sách tham chiếu. Trước khi chốt, so kết quả của khoảng 20–30 ngày mẫu (giờ hoàng đạo, ngày hoàng đạo / hắc đạo, trực, sao tốt xấu, việc nên / kiêng, tuổi xung) với hai app lịch lớn nhất [Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN) và [Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN); ngày mẫu gồm ngày thường, mùng 1, rằm, ngày trong tháng nhuận và ngày giao tiết khí. Ghi lại chỗ khác nhau và lý do chọn. Lý do: lịch vạn sự không có chuẩn chính thức, người dùng lấy app đang quen dùng làm chuẩn (suy luận của người viết).
- Danh sách ngày vía (bản 2) theo nguồn của Giáo hội Phật giáo Việt Nam hoặc nguồn tương đương.
- Bộ xăm và lời giải (bản 2).
- Cách xử lý khác biệt vùng miền trong văn khấn (một bản chính kèm ghi chú vùng miền, hoặc nhiều bản).

### 9.5 Quyền sử dụng nội dung

- Mỗi bản dịch kinh, bản thu âm tụng, hình Phật, bản nhạc phải có giấy phép hoặc thuộc phạm vi được phép dùng; lưu giấy tờ kèm mã nội dung. Chưa có phép thì không đưa vào app.
- Các app hiện có dùng giọng tụng của các thầy (vd thầy Thích Trí Thoát) và bản dịch kinh tiếng Việt (NC 4.2, 4.5). App gom video từ internet tự ghi "bản quyền thuộc chủ sở hữu tương ứng" và chỉ được 3,24 điểm (NC 5.2, 5.5).
- Âm thanh nền và nhạc (F11, F14, F15), theo thứ tự ưu tiên:
  1. tự thu hoặc đặt người làm (mưa, suối, chuông), app giữ toàn quyền;
  2. mua giấy phép ghi rõ được đóng gói trong app;
  3. tệp CC0, dùng tự do ([CC0](https://creativecommons.org/publicdomain/zero/1.0/)), hoặc CC BY, phải ghi công ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)), kiểm giấy phép từng tệp;
  4. tệp nhạc người dùng tự chọn trên máy: app chỉ phát, không tải lên, không chia sẻ.
- Không lấy, tải hay tách tiếng từ YouTube:
  - Điều khoản YouTube cấm truy cập, tải, phân phối nội dung, trừ khi dịch vụ cho phép hoặc có phép bằng văn bản ([YouTube Terms](https://www.youtube.com/t/terms)).
  - Apple cấm app lưu, chuyển đổi, tải media từ nguồn thứ ba như YouTube khi không có phép ([App Review Guidelines 5.2.3](https://developer.apple.com/app-store/review/guidelines/#5.2.3)).
  - Google Play cấm app khuyến khích tải hay phát nội dung có bản quyền khi không có phép ([Google Play, Intellectual Property](https://support.google.com/googleplay/android-developer/answer/9888072?hl=en)).
- Audio sinh bằng dịch vụ đọc (F28): đọc điều khoản dùng lại audio của nhà cung cấp trước khi mua, lưu giấy tờ như nội dung khác.

### 9.6 Giọng văn

- Trang nghiêm, đơn giản, dễ hiểu với người lớn tuổi.
- Nội dung xem ngày và xin xăm ghi rõ "mang tính tham khảo", như các app top đang làm ([Xin Xăm Mỗi Ngày](https://play.google.com/store/apps/details?id=xemboi.tinh.duyen.yeu.xinxammoingay&hl=vi&gl=VN), [Hướng Nhà - La Bàn Phong Thủy](https://play.google.com/store/apps/details?id=com.bestcompass.app&hl=vi&gl=VN)).

## 10. Yêu cầu phi chức năng

| Mã | Nhóm | Yêu cầu |
|---|---|---|
| NFR-01 | Ổn định | Crash-free và ANR-free ≥ 99,9% mỗi nền tảng; trên Android, crash rate và ANR rate dưới ngưỡng xấu 1,09% và 0,47% ([Android vitals](https://developer.android.com/google/play/vitals)) |
| NFR-02 | Khởi động | Từ lúc mở app nguội tới khi thấy tờ lịch: mục tiêu ≤ 2 giây trên máy tầm trung; đo và chốt ngưỡng ở beta |
| NFR-03 | Offline | Như F12 |
| NFR-04 | Trợ năng | Phóng chữ tới 200% không vỡ bố cục chính ([Android](https://developer.android.com/about/versions/14/features)); hỗ trợ Dynamic Type trên iOS. Vùng chạm tối thiểu 48×48 dp trên Android ([Android](https://developer.android.com/guide/topics/ui/accessibility/apps)). Trên iOS, Apple ghi kích thước mặc định của nút là 44×44 pt và tối thiểu 28×28 pt ([Apple HIG](https://developer.apple.com/design/human-interface-guidelines/accessibility)); app này dùng 44×44 pt cho mọi nút. TalkBack / VoiceOver đọc được mọi nút chính; Compose Multiplatform hỗ trợ VoiceOver trên iOS ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html)) |
| NFR-05 | Pin | Không chạy nền liên tục, trừ khi đang phát âm thanh; nhắc nào không cần đúng phút thì dùng báo thức không chính xác |
| NFR-06 | Dung lượng | Gói cài bản 1 chỉ chứa chữ và âm thanh ngắn; audio dài tải về khi cần (bản 2) |
| NFR-07 | Quyền riêng tư | Không thu thập thông tin định danh; analytics ẩn danh, tắt được; không theo dõi người dùng xuyên app |
| NFR-08 | Ngôn ngữ | Tiếng Việt có dấu, chuẩn hoá Unicode NFC; tìm kiếm bỏ dấu |
| NFR-09 | Thời gian | Ngày giờ theo múi giờ của máy; âm lịch tính theo giờ Việt Nam |
| NFR-10 | Dữ liệu | Có test migration cho mọi bản; sao lưu và khôi phục như F12 |
| NFR-11 | Tương phản | Mọi chữ đạt WCAG AA (4,5:1; chữ lớn 3:1) ở giao diện sáng và tối, đo trên nền thật gồm kính và hoa sen (`design/user-flow.md`, mục "Độ tương phản") |
| NFR-12 | Tài nguyên hình | Bộ icon riêng (đồ vật gian thờ, tu tập) và hình minh hoạ dùng một nguồn cho cả Android và iOS; icon app, màn chờ, icon thông báo, ảnh widget đi theo cặp cho hai nền tảng, đủ mật độ khi là ảnh raster; kiểm bằng `design/assets/check_assets.py` (`design/assets.md`) |
| NFR-13 | Chuyển động | Đồ vật trong gian thờ chuyển động theo vật lý (lửa, khói, tàn, mõ, chuỗi hạt, chuông) nhưng không làm chậm thao tác; có bản giảm theo cài đặt của máy (`design/motion-spec.md` mục 13) |

## 11. Kiến trúc kỹ thuật (Kotlin Multiplatform + Compose Multiplatform)

### 11.1 Cơ sở chọn công nghệ

- Kotlin Multiplatform được xếp mức Stable cho Android và iOS; Compose Multiplatform cũng Stable trên cả hai ([JetBrains](https://kotlinlang.org/docs/multiplatform/supported-platforms.html)). Compose Multiplatform cho iOS lên Stable từ bản 1.8.0, phát hành tháng 5/2025 ([JetBrains Blog](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/)).
- Google hỗ trợ chính thức Kotlin Multiplatform để chia sẻ logic giữa Android và iOS. Các thư viện Jetpack có bản KMP gồm Room, DataStore, lifecycle / ViewModel, navigation, paging, savedstate, sqlite ([Android](https://developer.android.com/kotlin/multiplatform)).
- Compose Multiplatform nhúng được vào SwiftUI, và nhúng được view SwiftUI vào trong Compose ([JetBrains](https://kotlinlang.org/docs/multiplatform/compose-swiftui-integration.html)).
- Koin (repo Aodamn đang dùng) có hướng dẫn cho Kotlin Multiplatform, kể cả gọi Koin từ Swift ([Koin](https://insert-koin.io/docs/reference/koin-mp/kmp)).
- Kiến trúc và pattern lấy theo repo Aodamn (Compose, Clean Architecture + MVI, Navigation 3, Koin); chi tiết ở [tech-design.md](tech-design.md).

### 11.2 Phần chung và phần riêng

| Phần | Chung (commonMain) | Android | iOS |
|---|---|---|---|
| Âm lịch, can chi, tiết khí, lịch vạn sự | Có | | |
| Nội dung, tìm kiếm bỏ dấu, cập nhật từ xa | Có | | |
| Dữ liệu người dùng (Room KMP, DataStore KMP) | Có | | |
| Giao diện các màn | Có (Compose Multiplatform) | | |
| Tính danh sách lời nhắc cần đặt | Có | | |
| Đặt thông báo, báo thức | Interface chung | AlarmManager / WorkManager, NotificationManager | UNUserNotificationCenter |
| Widget | Dữ liệu chụp sẵn (snapshot) | Glance (Kotlin) | WidgetKit (SwiftUI) + App Group |
| Âm thanh ngắn (mõ, chuông) | Interface chung | API âm thanh độ trễ thấp của Android | API âm thanh của iOS |
| Phát nền (bản 2) | Interface chung | Media3 MediaSessionService, foreground service loại mediaPlayback | AVAudioSession category playback, background mode audio |
| Chia sẻ, rung, mở cài đặt hệ thống | expect / actual | | |
| Analytics, báo crash | Interface chung | SDK của nền tảng | SDK của nền tảng |

Chia module: xem [tech-design.md](tech-design.md) mục 3.

### 11.3 Âm lịch

- Dùng thuật toán của Hồ Ngọc Đức:
  - lịch Việt Nam tính theo kinh tuyến 105° Đông, trong công thức lấy timeZone = 7;
  - lịch Trung Quốc tính theo giờ Bắc Kinh (GMT+8), nên có tháng lệch một ngày so với lịch Việt Nam ([Hồ Ngọc Đức, Thuật toán tính âm lịch](https://www.xemamlich.uhm.vn/calrules.html)).

  Vì vậy không dùng thư viện âm lịch Trung Quốc.
- Viết trong commonMain, không phụ thuộc nền tảng.
- **Bảng tham chiếu để test:** chương trình JavaScript của cùng tác giả dùng bảng tính sẵn cho giai đoạn 1800–2199 ([Hồ Ngọc Đức](https://www.xemamlich.uhm.vn/calrules.html)). Dùng nó để sinh bộ test 1900–2100.
- Tiết khí (trong đó có Thanh minh) tính theo kinh độ Mặt Trời; bài viết có hàm `getSunLongitude` ([Hồ Ngọc Đức](https://www.xemamlich.uhm.vn/calrules.html)).
- Can chi và lịch vạn sự là module riêng; quy tắc lưu dạng dữ liệu để đội nội dung sửa mà không cần đụng code.

### 11.4 Thông báo và báo thức

- **Android, quyền thông báo:** từ Android 13 phải xin `POST_NOTIFICATIONS` lúc chạy ([Android](https://developer.android.com/develop/ui/views/notifications/notification-permission)).
- **Android, báo thức chính xác** (cần cho chuông kết thúc thiền và chuông chánh niệm):
  - Từ Android 14, `SCHEDULE_EXACT_ALARM` bị từ chối mặc định với app mới cài có target Android 13 trở lên ([Android](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)).
  - App lịch hoặc app báo thức được khai `USE_EXACT_ALARM`: quyền này cấp ngay khi cài, người dùng không thu hồi được, nhưng phải qua xét duyệt chính sách của Google Play ([Android](https://developer.android.com/develop/background-work/services/alarms)). Chính sách liệt kê trường hợp được phép là "a calendar app that shows event notifications", và yêu cầu khai báo trong Play Console ([Google Play](https://support.google.com/googleplay/android-developer/answer/9888170?hl=en)).
  - Đề xuất: khai `USE_EXACT_ALARM` vì lõi của app là lịch có nhắc sự kiện. Nếu Play không duyệt, chuyển sang `SCHEDULE_EXACT_ALARM` và chỉ xin quyền khi người dùng bật chuông.
- **Android, nhắc thường** (mùng 1, rằm, lễ, giỗ): dùng báo thức không chính xác hoặc WorkManager.
- **iOS:** áp dụng ngân sách 64 thông báo ở mục 8.2; thông báo lặp dùng `UNCalendarNotificationTrigger`; âm thanh chuông ngắn hơn 30 giây.
- Phần chung có một bộ tính lịch nhắc trong commonMain, đầu ra là danh sách (thời điểm, loại, nội dung); phần riêng của từng nền tảng chỉ việc đặt danh sách đó.

### 11.5 Widget

- App tính sẵn "ảnh chụp dữ liệu" cho khoảng 60 ngày tới (ngày âm, can chi, sự kiện, giỗ) bằng code chung. Widget chỉ đọc và vẽ, không tự chạy thuật toán.
- iOS:
  - widget viết bằng SwiftUI ([Apple](https://developer.apple.com/documentation/widgetkit/creating-a-widget-extension)) và đọc ảnh chụp dữ liệu từ App Group ([Apple](https://developer.apple.com/documentation/xcode/configuring-app-groups));
  - timeline dựng sẵn một mục cho mỗi nửa đêm ([Apple](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date));
  - từ iOS 17, widget có thể có nút chạy hành động mà không mở app (`Button(intent:)`) ([Apple](https://developer.apple.com/documentation/swiftui/button/init%28intent:label:%29), [Apple](https://developer.apple.com/documentation/widgetkit/adding-interactivity-to-widgets-and-live-activities)); dùng cho widget gõ mõ nhanh ở bản 2.
- Android: Glance ([Android](https://developer.android.com/develop/ui/compose/glance/create-app-widget)); tự lên lịch cập nhật lúc nửa đêm vì `updatePeriodMillis` tối thiểu 30 phút ([Android](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)).

### 11.6 Âm thanh và phát nền

- Âm thanh ngắn (mõ, chuông) đi qua một interface chung, dùng API độ trễ thấp của từng nền tảng.
- **iOS:**
  - Phiên âm thanh mặc định bị tắt tiếng khi gạt công tắc im lặng hoặc khi khoá máy. Category `playback` không bị công tắc im lặng tắt tiếng, và phát nền được khi bật background mode "Audio, AirPlay, and Picture in Picture" ([Apple](https://developer.apple.com/documentation/avfoundation/configuring-your-app-for-media-playback)).
  - Chỉ chạy nền khi thật sự đang phát âm thanh: App Review Guideline 2.5.4 chỉ cho dùng dịch vụ nền đúng mục đích như phát âm thanh hay thông báo cục bộ ([Apple](https://developer.apple.com/app-store/review/guidelines/)).
  - Câu hỏi cho bản thiết kế kỹ thuật: chuông của hẹn giờ thiền khi khoá máy dùng thông báo cục bộ (bị chế độ im lặng ảnh hưởng) hay giữ phiên âm thanh khi người dùng bật âm nền.
- **Android:**
  - Phát nền dùng Media3 `MediaSessionService` ([Android](https://developer.android.com/media/media3/session/background-playback)).
  - App target Android 14 trở lên phải khai loại foreground service `mediaPlayback` ([Android](https://developer.android.com/about/versions/14/changes/fgs-types-required)) và quyền `FOREGROUND_SERVICE_MEDIA_PLAYBACK` ([Android](https://developer.android.com/develop/background-work/services/fgs/service-types)).

### 11.7 Dữ liệu và sao lưu

- Room có bản KMP; bản mới nhất là 2.8.5, phát hành 09/09/2026 ([Android](https://developer.android.com/kotlin/multiplatform/room), [Android](https://developer.android.com/kotlin/multiplatform)).
- DataStore có bản KMP; bản mới nhất là 1.3.0, phát hành 21/10/2026 ([Android](https://developer.android.com/kotlin/multiplatform/datastore), [Android](https://developer.android.com/kotlin/multiplatform)).
- Dùng Room cho dữ liệu có quan hệ (người đã khuất, sự kiện, phiên tu tập); DataStore cho cài đặt.
- Sao lưu:
  - Android Auto Backup (tối đa 25 MB mỗi app) ([Android](https://developer.android.com/identity/data/autobackup));
  - xuất / nhập file JSON có phiên bản schema, để chuyển máy giữa Android và iOS.

### 11.8 Phiên bản hệ điều hành

- **Android:**
  - targetSdk 36: từ 31/08/2026, app mới và bản cập nhật phải target Android 16 (API 36) mới được gửi lên Google Play ([Google Play](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en));
  - minSdk: đề xuất 26 vì người dùng lớn tuổi có thể còn dùng máy cũ (suy luận của người viết); Aodamn dùng 30. Chốt ở [tech-design.md](tech-design.md) mục 18.
- **iOS:** đề xuất iOS 17 trở lên. Nút trong widget (`Button(intent:)`) có từ iOS 17 ([Apple](https://developer.apple.com/documentation/swiftui/button/init%28intent:label:%29)); iOS 26 đã chạy trên 79% iPhone, theo số Apple đo ngày 07/06/2026 ([Apple](https://developer.apple.com/support/app-store/)).

### 11.9 Quyền và khai báo trên store

| Nền tảng | Quyền / khai báo | Dùng cho | Bản |
|---|---|---|---|
| Android | `POST_NOTIFICATIONS` | Mọi thông báo | 1 |
| Android | `USE_EXACT_ALARM` (hoặc `SCHEDULE_EXACT_ALARM`) và khai báo trong Play Console | Chuông thiền, chuông chánh niệm | 1 |
| Android | `RECEIVE_BOOT_COMPLETED` | Đặt lại nhắc sau khi khởi động lại máy | 1 |
| Android | `VIBRATE`, `INTERNET` | Rung khi gõ mõ; cập nhật nội dung | 1 |
| Android | `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Phát nền | 2 |
| Android | Mục Data safety trong Play Console: mọi nhà phát triển phải khai cách app thu thập và xử lý dữ liệu, kể cả qua SDK bên thứ ba ([Google Play](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)) | Phát hành | 1 |
| iOS | Quyền thông báo | Mọi thông báo | 1 |
| iOS | App Group | Widget đọc dữ liệu của app | 1 |
| iOS | Background mode "Audio, AirPlay, and Picture in Picture" | Phát nền | 2 |
| iOS | Thêm vào thư viện Ảnh | Lưu hình nền | 2 |
| iOS | App Privacy trên App Store ([Apple](https://developer.apple.com/app-store/app-privacy-details/)) | Phát hành | 1 |
| iOS | Privacy manifest: từ 01/05/2024, app dùng "required reason API" mà không khai lý do trong privacy manifest sẽ không được App Store Connect nhận ([Apple](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api)) | Phát hành | 1 |

- Chọn ảnh người đã khuất (F04) không cần quyền: Android Photo Picker, iOS PHPicker (`tech-design.md` mục 13.3). Bản 1 không chụp ảnh trong app nên không khai quyền camera.
- App không tạo tài khoản, nên không có yêu cầu xoá tài khoản trong app. Theo App Review Guideline 5.1.1(v), app nào cho tạo tài khoản thì phải cho xoá tài khoản ngay trong app ([Apple](https://developer.apple.com/app-store/review/guidelines/)).

### 11.10 Analytics và báo crash

- Interface chung ở commonMain; mỗi nền tảng dùng SDK riêng (chưa chốt SDK).
- Stack trace của code Kotlin trên iOS phải đọc được trong báo cáo crash; kiểm ngay ở bản beta đầu tiên.
- Không gửi thông tin định danh, không gửi nội dung người dùng tự nhập (mục 13).

### 11.11 Kiểm thử tự động

- Unit test âm lịch 1900–2100 so với bảng tham chiếu (mục 11.3).
- Test bộ tính lịch nhắc, gồm ngân sách 64 thông báo của iOS.
- Test migration database cho mọi phiên bản schema.
- UI test các luồng chính: lần đầu mở app, thêm ngày giỗ, mở bài khấn từ thông báo, gõ mõ.

## 12. Mô hình dữ liệu (bản 1)

| Thực thể | Trường chính | Nơi lưu |
|---|---|---|
| `Deceased` (người đã khuất) | id, tên, quan hệ, ngày mất âm (ngày, tháng, năm, nhuận), đường dẫn ảnh (tệp ảnh đã cắt nằm trong bộ nhớ riêng của app), ghi chú, cài đặt nhắc | Room; tệp ảnh trong thư mục `portraits/` |
| `Event` (sự kiện cá nhân) | id, tên, loại lịch (âm / dương), ngày, lặp hằng năm, cài đặt nhắc | Room |
| `PracticeSession` (phiên tu tập) | id, loại (gõ mõ, tụng, thiền, thở), bắt đầu, thời lượng, số lần / số biến | Room |
| `ReadingState` | mã bài, vị trí đang đọc, yêu thích, lần xem gần nhất | Room |
| `Settings` | cỡ chữ, giao diện, nền màn đọc, tín chủ (họ tên, địa chỉ), cài đặt thông báo, analytics bật / tắt | DataStore |
| `ContentPack` | mã gói, phiên bản, ngày cập nhật | Đóng gói trong app + bộ nhớ đệm |
| `Occasion`, `Prayer`, `Sutra`, `DailyQuote`, `AlmanacRule`, `Holiday` | Nội dung chỉ đọc, có mã và phiên bản | Gói nội dung |

## 13. Đo lường

Tên event dạng snake_case. Không gửi tên người, ghi chú, thông tin tín chủ hay chữ người dùng gõ vào ô tìm kiếm.

| Event | Thuộc tính | Phục vụ |
|---|---|---|
| `app_open` | source (icon / widget / notification), tab | G1, H2 |
| `onboarding_step` | step, action (next / skip) | Phễu lần đầu mở app |
| `onboarding_complete` | font_level, interest, notif_granted | Kích hoạt |
| `widget_added` / `widget_removed` | type | Chỉ số widget |
| `widget_tap` | type, target | G1 |
| `day_view` | source, offset_days | F01 |
| `date_convert` | direction | F02 |
| `deceased_added` | has_photo, reminder_days | F04, kích hoạt |
| `notification_open` | type (ram_mung1 / occasion / gio / bell), occasion_id | H2 |
| `occasion_view` | occasion_id, days_to_occasion | F06 |
| `prayer_view` | prayer_id, source | F07 |
| `search` | screen, query_length, result_count | Chất lượng tìm kiếm |
| `reading_settings_change` | setting, value | F08 |
| `content_report` | content_id, content_version | Chất lượng nội dung |
| `mo_session_end` | tool, taps, duration_s, auto | F09, H3 |
| `sutra_open` | sutra_id | F10 |
| `meditation_end` | planned_min, actual_min, completed | F11, H3 |
| `bell_schedule_set` | interval_min, window_hours | F11 |
| `backup_export` / `backup_import` | result | F12 |

## 14. Store listing và phát hành

### 14.1 Giới hạn của store

| Store | Trường | Giới hạn | Nguồn |
|---|---|---|---|
| Google Play | Tên app | 30 ký tự | [Google Play](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en) |
| Google Play | Mô tả ngắn | 80 ký tự | [Google Play](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en) |
| Google Play | Mô tả đầy đủ | 4.000 ký tự | [Google Play](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en) |
| App Store | Tên app | 30 ký tự | [Apple](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information) |
| App Store | Phụ đề | 30 ký tự | [Apple](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information) |
| App Store | Từ khoá | 100 byte; không lặp lại tên app, tên công ty; không dùng tên app hay công ty khác | [Apple](https://developer.apple.com/help/app-store-connect/reference/app-information/platform-version-information) |

Trường từ khoá của App Store tính theo byte chứ không theo ký tự; chữ tiếng Việt có dấu chiếm nhiều byte hơn trong UTF-8, nên cần đếm kỹ.

### 14.2 Hướng ASO (gợi ý của người viết)

- **Nhóm từ khoá theo trụ cột:**
  - lịch: lịch âm, lịch vạn niên, âm lịch, ngày giỗ;
  - lễ: văn khấn, rằm, mùng 1;
  - tu tập: gõ mõ, tụng kinh, kinh phật, chú đại bi, thiền.
- App lịch lớn dùng cả từ không dấu ("Lịch Am", "Am lich") trong mô tả ngắn ([Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN); NC 1.1).
- Ảnh store: mỗi ảnh nói một lợi ích, như cách Lịch Âm Việt làm ("Không quên ngày giỗ", widget, đặt lịch theo ngày âm) ([Lịch Âm Việt](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN); NC 1.3).
- Các app lịch lớn đưa năm vào tên app (vd "2027") (NC 1.1).
- Theo mùa: đổi ảnh store và mô tả ngắn khoảng 1–2 tuần trước các dịp lớn (NC 7.4).

### 14.3 Việc cần xong trước khi gửi duyệt

- Google Play: mục Data safety; khai báo `USE_EXACT_ALARM`; target API 36.
- App Store: App Privacy; privacy manifest; ghi chú cho người duyệt giải thích lý do phát nền (từ bản 2).
- Chính sách quyền riêng tư đăng trên web.
- Nội dung bản 1 đã đối chiếu nguồn theo mục 9.2.

### 14.4 Tên app và từ khoá (chốt 28/11/2026)

Người viết đặt tên ở vai chuyên gia ASO, theo yêu cầu của Khang: tự quyết, ghi lý do.

| Trường | Nội dung | Độ dài |
|---|---|---|
| Tên thương hiệu | Hoa Đăng | |
| Tên trên máy (nhãn dưới icon, Android `app_name`, iOS `CFBundleDisplayName`) | Lịch Âm Hoa Đăng (Khang yêu cầu, chốt 22/12/2026) | 16 ký tự; màn hình chính có thể cắt thành "Lịch Âm Hoa…" |
| Google Play: tên app | Hoa Đăng: Lịch Âm & Văn Khấn | 28/30 ký tự |
| Google Play: mô tả ngắn | Lịch âm vạn niên, nhắc ngày giỗ, văn khấn, gõ mõ, tụng kinh. Không cần mạng | 75/80 ký tự |
| App Store: tên | Hoa Đăng: Lịch Âm & Văn Khấn | 28/30 ký tự |
| App Store: phụ đề | Ngày giỗ, gõ mõ, tụng kinh | 26/30 ký tự |
| App Store: từ khoá | `vạn niên,chú đại bi,thiền,rằm,mùng 1,cúng,phật,chuỗi hạt,tết,vu lan,niệm` | 95/100 byte |
| Package gợi ý | `com.decoutkhanqindev.hoadang` (đổi ở `CLAUDE.md` khi Khang duyệt) | |

Vì sao tên trên máy là "Lịch Âm Hoa Đăng" (22/12/2026): người dùng không nhớ tên thương hiệu mà tìm app trên máy bằng chữ "lịch"; đặt từ khoá lớn nhất "lịch âm" lên đầu để nhìn màn hình chính hay tìm trên máy đều thấy, giữ "Hoa Đăng" ở cuối để gõ tên thương hiệu vẫn ra. Thử trên máy ảo Android 17 (launcher Pixel): gõ "hoa" ra app đứng đầu; gõ "lich" không dấu không khớp "Lịch" (launcher phân biệt dấu), gõ có dấu chưa thử được qua adb. Tên trên store giữ như bảng trên.

Vì sao chọn "Hoa Đăng":

- **Chưa app nào dùng.** Tìm "Hoa Đăng" trên App Store và Google Play Việt Nam ngày 28/11/2026 không ra app nào tên này. Các tên ngắn khác trong ngành đã có chủ:
  - "Sen": [Sen: Lịch âm & Kinh Phật](https://play.google.com/store/apps/details?id=com.khanhkom.dharmaapp&hl=vi&gl=VN) trên Google Play, [Sen - Lịch âm, Kinh Phật](https://apps.apple.com/vn/app/sen-l%E1%BB%8Bch-%C3%A2m-kinh-ph%E1%BA%ADt/id6806114807) trên App Store;
  - "Rằm": [Rằm - Lịch vạn liên & Nhật kí](https://play.google.com/store/apps/details?id=com.mm.fullmoon&hl=vi&gl=VN);
  - "Ngày Lành": [Ngày Lành — Xem Ngày Tốt](https://play.google.com/store/apps/details?id=com.latusstudio.ngaylanh&hl=vi&gl=VN);
  - "Lịch Bloc": [Âm Lịch Việt Nam - Lịch Bloc](https://play.google.com/store/apps/details?id=com.amlich.vietnamcalendar&hl=vi&gl=VN);
  - "Lịch Nhà": [Lịch Nhà - Lịch Âm & Ngày Giỗ](https://apps.apple.com/vn/app/l%E1%BB%8Bch-nh%C3%A0-l%E1%BB%8Bch-%C3%A2m-ng%C3%A0y-gi%E1%BB%97/id6819126749).
- **Gói cả ba trụ cột trong một hình** (gợi ý của người viết). Hoa đăng là đèn hoa sen thả trong đêm rằm, lễ Vu Lan, Phật Đản:
  - rằm và âm lịch là phần Lịch;
  - cầu an, tưởng nhớ người đã khuất là phần Lễ Việt;
  - lễ Phật là phần Tu tập.

  Tên này hợp với thiết kế đã chốt: hoa sen sau kính, dấu app là tờ lịch có đèn hoa sen thắp sáng. Nó nói được lợi thế "một app thay nhiều app rời" mà không cần liệt kê.
- **Dễ nhớ, dễ gõ:** hai tiếng quen thuộc, phát âm rõ; gõ không dấu "hoa dang" vẫn tìm ra.
- **Tiêu đề gánh hai từ khoá lớn nhất của nhóm:** "lịch âm" và "văn khấn" (bằng khoảng 10% "lịch âm", NC 7.1). Phụ đề iOS và mô tả ngắn Android gánh "ngày giỗ", "gõ mõ", "tụng kinh".
- **Từ khoá iOS** phủ "vạn niên" (ghép với chữ "lịch" trong tên), "chú đại bi" (bằng 8,2% "lịch âm", NC 4.4), "thiền" và các dịp lễ. Từ khoá không lặp từ đã có trong tên và phụ đề.
- **Đúng chính sách của hai store:**
  - Google Play cấm chữ hoặc hình trong tên gợi thứ hạng, giá, khuyến mãi, cấm emoji và từ khoá spam ([Google Play, Metadata](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en)).
  - Apple yêu cầu tên riêng, từ khoá đúng với app, không nhồi tên app phổ biến hay nhãn hiệu của người khác ([App Review Guidelines 2.3.7](https://developer.apple.com/app-store/review/guidelines/#2.3.7)).
  - Tên dưới 30 ký tự ở cả hai store (mục 14.1).
- **Không đưa năm ("2027") vào tên** như các app lịch lớn (NC 1.1), để khỏi đổi tên mỗi năm. Năm đưa vào mô tả và ảnh store theo mùa (mục 14.2).

Cách đã kiểm trùng tên (sơ bộ, 28/11/2026):

- App Store: [iTunes Search API](https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/index.html), `country=vn`, với "Hoa Đăng", "hoa dang", "Lịch Hoa Đăng".
- Google Play: trang tìm kiếm `hl=vi&gl=VN` với các từ trên ([Google Play, tìm "Hoa Đăng"](https://play.google.com/store/search?q=Hoa%20%C4%90%C4%83ng&c=apps&hl=vi&gl=VN)).
- Chưa tra cơ sở dữ liệu nhãn hiệu của Cục Sở hữu trí tuệ, chưa kiểm tên miền và tên trên mạng xã hội: làm trước khi phát hành.

Phương án dự phòng (cùng đuôi "Lịch Âm & Văn Khấn"; tìm sơ bộ cùng cách trên, chưa thấy app trùng tên):

| Tên | Tiêu đề | Lý do | Điểm yếu |
|---|---|---|---|
| Lịch Phúc | Lịch Phúc: Lịch Âm & Văn Khấn (29 ký tự) | Có sẵn chữ "lịch"; "phúc" là lời chúc quen thuộc | "Phúc" cũng là tên người, khó giữ làm thương hiệu |
| Mùng Một | Mùng Một: Lịch Âm & Văn Khấn (28 ký tự) | Gắn với lúc người dùng cần app nhất: tìm "lịch âm" cao nhất ngay trước mùng 1 (NC, tóm tắt) | Chỉ nói một ngày, không gợi phần tu tập |
| Gian Thờ | Gian Thờ: Lịch Âm & Văn Khấn (28 ký tự) | Đúng "thế giới" của thiết kế; gần nhất chỉ có "Bàn Thờ Ông Bà - Tổ Tiên" | Nghe nặng, gần với tang lễ, khó hợp phần thiền |

## 15. Kiểm thử và tiêu chí ra bản

### 15.1 Ma trận máy

- **Android:** Samsung (One UI), Xiaomi / Redmi (HyperOS), Oppo (ColorOS), Vivo, Pixel; ít nhất 1 máy chạy đúng minSdk.
- **iOS:** iPhone màn nhỏ (dòng SE) và một iPhone đời mới; iOS 17 và iOS 26.
- **Mỗi máy kiểm thêm:** cỡ chữ lớn nhất, chế độ tối, chế độ tiết kiệm pin.

### 15.2 Bộ kiểm thử bắt buộc

- Âm lịch 1900–2100 (tự động).
- Thông báo: chạy 7 ngày liền trên ma trận máy, ghi lại từng lời nhắc tới hay không tới.
- Chuông: chạy 8 giờ chuông chánh niệm và 3 phiên hẹn giờ thiền khi khoá máy.
- Widget: qua 3 lần nửa đêm không mở app.
- Dữ liệu: nâng cấp từ mọi bản cũ; xuất trên Android rồi nhập trên iOS, và ngược lại.
- Trợ năng: phóng chữ 200%, TalkBack, VoiceOver cho các màn bản 1.
- Nội dung: kiểm ngẫu nhiên 20% bài sau khi nhập vào app (hiển thị, chỗ điền tự động, tìm kiếm).

### 15.3 Tiêu chí ra bản 1

- 0 lỗi ngày âm trong bộ test 1900–2100.
- 100% nội dung bản 1 đã đối chiếu nguồn và được phép dùng lại (mục 9.2, 9.5).
- ≥ 99% lời nhắc tới đúng ngày; ≥ 95% chuông kêu lệch không quá 1 phút.
- Widget đổi ngày trong vòng 5 phút sau 0:00 trên mọi máy trong ma trận.
- Beta trên Google Play (thử nghiệm kín) và TestFlight ít nhất 2 tuần, có người dùng lớn tuổi tham gia; crash-free ≥ 99,9% trong beta.
- Phóng chữ 200% không vỡ bố cục ở các màn chính.

## 16. Rủi ro

| Rủi ro | Ảnh hưởng | Giảm thiểu |
|---|---|---|
| Âm lịch hoặc lịch vạn sự sai | Mất uy tín ngay; app tổng hợp mới đã bị chê vì lịch sai (NC 5.3) | Thuật toán có nguồn, test 1900–2100, quy tắc lịch vạn sự có sách tham chiếu |
| Văn khấn, kinh sai chữ | Review xấu từ người dùng rất kỹ tính (NC 4.3) | Đối chiếu với nguồn (mục 9.2); nút báo sai chữ; sửa bằng bản app mới, hoặc từ xa trong 72 giờ khi có nơi đặt gói |
| Nhắc và chuông không kêu do hãng máy hạn chế chạy nền | Mất niềm tin vào tính năng lõi | Ma trận máy, test 7 ngày, hướng dẫn người dùng trong app khi phát hiện nhắc bị trễ |
| Ngân sách 64 thông báo trên iOS | Nhắc bị rơi khi người dùng bật nhiều loại | Bộ lập lịch có ưu tiên (mục 8.2) |
| Google Play không duyệt `USE_EXACT_ALARM` | Chuông thiền cần người dùng cấp quyền thủ công | Phương án `SCHEDULE_EXACT_ALARM`, chỉ xin khi người dùng bật chuông |
| Chưa có kinh nghiệm iOS và Kotlin Multiplatform | Chậm tiến độ; phần widget, thông báo phải viết Swift | Làm thử (spike) sớm cho widget iOS, thông báo và âm thanh ([tech-design.md](tech-design.md) mục 17) |
| Quyền nội dung (bản dịch kinh, audio, hình Phật) | Bị gỡ app hoặc phải gỡ nội dung | Không đưa nội dung chưa có giấy phép; lưu giấy tờ theo mã nội dung |
| Phát nền trên iOS bị từ chối khi duyệt | Chậm ra bản 2 | Chỉ phát nền khi đang phát âm thanh thật; ghi chú cho người duyệt (Guideline 2.5.4) |
| Cạnh tranh với các app lịch lớn | Khó lên hạng từ khoá "lịch âm" | Khác biệt bằng sự gọn gàng, widget, chữ to, gom tu tập; ASO theo mùa |
| Nội dung tôn giáo nhạy cảm | Phản ứng tiêu cực nếu trình bày thiếu trang nghiêm | Người am hiểu duyệt cả thiết kế lẫn nội dung (DP6) |

## 17. Quyết định chờ chốt

| # | Câu hỏi | Đề xuất của người viết | Người chốt |
|---|---|---|---|
| 1 | Tên app và nhận diện thương hiệu | Đã chốt 28/11/2026: Hoa Đăng (mục 14.4); còn tra nhãn hiệu trước khi phát hành | Khang |
| 2 | Ngày phát hành từng bản | | Khang |
| 3 | Kiếm tiền | Tài liệu riêng | Khang |
| 4 | minSdk Android và iOS tối thiểu | minSdk 26; iOS 17 | Khang |
| 5 | Khai `USE_EXACT_ALARM` hay `SCHEDULE_EXACT_ALARM` | `USE_EXACT_ALARM`, có phương án dự phòng | Khang |
| 6 | Quy tắc tôn giáo và phong tục ở mục 9.4 | Chốt trước khi code F01, F04 | Đội nội dung |
| 7 | Nguồn và giấy phép nội dung | Chốt trước khi nhập nội dung | Khang + đội nội dung |
| 8 | Đồng bộ nhiều thiết bị (F27) có cần tài khoản không | Ưu tiên sao lưu qua Google Drive / iCloud của người dùng | Khang |
| 9 | Analytics và báo crash trên iOS dùng SDK nào | Cùng hệ với Android để so được số liệu | Khang |
| 10 | Ai viết và review phần Swift (widget, thông báo, âm thanh) | Có người kinh nghiệm iOS review | Khang |
| 11 | Chuông thiền trên iOS khi khoá máy: thông báo cục bộ hay giữ phiên âm thanh | Làm thử cả hai rồi chọn | Khang |
| 12 | Nguồn giọng vùng miền cho kinh, chú (F28) | Đọc sẵn bằng dịch vụ có giọng ba miền (vd FPT.AI) sau khi kiểm điều khoản dùng lại audio, hoặc thu âm người thật | Khang + đội nội dung |
| 13 | Nguồn âm thanh nền cho thiền (F11, F15) | Tự thu hoặc đặt làm; bổ sung bằng tệp CC0 đã kiểm | Khang + đội nội dung |

## Phụ lục A. Dịp lễ trong năm (bản 1)

Ngày âm lịch lấy từ Wikipedia tiếng Việt (nguồn phụ) ([Các ngày lễ ở Việt Nam](https://vi.wikipedia.org/wiki/C%C3%A1c_ng%C3%A0y_l%E1%BB%85_%E1%BB%9F_Vi%E1%BB%87t_Nam)). Đội nội dung đối chiếu lại với nguồn chính thức trước khi nhập. Cột cuối lấy từ Google Trends năm 2026 (NC 7.2).

| Dịp | Ngày âm lịch | Tìm kiếm bắt đầu tăng (vượt 10% đỉnh) |
|---|---|---|
| Tết Nguyên Đán | Cuối tháng Chạp đến đầu tháng Giêng | "Văn khấn giao thừa" tăng vọt ngay trong ngày ([Trends](https://trends.google.com/trends/explore?date=2026-01-15%202026-03-15&geo=VN&q=xin%20x%C4%83m,gieo%20qu%E1%BA%BB,v%C4%83n%20kh%E1%BA%A5n%20giao%20th%E1%BB%ABa&hl=vi)) |
| Tết Nguyên Tiêu (rằm tháng Giêng) | 15 tháng Giêng | 2–3 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2026-02-10%202026-03-20&geo=VN&q=r%E1%BA%B1m%20th%C3%A1ng%20gi%C3%AAng,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m%20th%C3%A1ng%20gi%C3%AAng&hl=vi)) |
| Tết Hàn Thực | 3 tháng 3 | Chưa đo |
| Giỗ Tổ Hùng Vương (ngày nghỉ lễ) | 10 tháng 3 | Chưa đo |
| Thanh minh, tảo mộ | Tiết khí ở kinh độ Mặt Trời 15°, thường 4–5/4 dương lịch ([Wikipedia: Tiết khí](https://vi.wikipedia.org/wiki/Ti%E1%BA%BFt_kh%C3%AD), nguồn phụ); thường rơi vào tháng Ba âm lịch | 4–9 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2026-03-01%202026-04-25&geo=VN&q=t%E1%BA%A3o%20m%E1%BB%99,t%E1%BA%BFt%20thanh%20minh&hl=vi)) |
| Lễ Phật Đản | 15 tháng 4 | 16–19 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2026-04-15%202026-06-15&geo=VN&q=ph%E1%BA%ADt%20%C4%91%E1%BA%A3n,l%E1%BB%85%20ph%E1%BA%ADt%20%C4%91%E1%BA%A3n&hl=vi)) |
| Tết Đoan Ngọ | 5 tháng 5 | Chưa đo |
| Tết Trung Nguyên, Lễ Vu Lan (rằm tháng 7) | 15 tháng 7 | 5–6 ngày trước; riêng "vu lan" 15 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2026-07-10%202026-09-10&geo=VN&q=r%E1%BA%B1m%20th%C3%A1ng%207,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m%20th%C3%A1ng%207,vu%20lan&hl=vi)) |
| Tết Trung Thu | 15 tháng 8 | 18 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2026-08-15%202026-10-10&geo=VN&q=trung%20thu,m%C3%A2m%20c%E1%BB%97%20trung%20thu&hl=vi)) |
| Tết ông Công ông Táo | 23 tháng Chạp | 3–4 ngày trước ([Trends](https://trends.google.com/trends/explore?date=2025-12-20%202026-02-20&geo=VN&q=%C3%B4ng%20c%C3%B4ng%20%C3%B4ng%20t%C3%A1o,v%C4%83n%20kh%E1%BA%A5n%20%C3%B4ng%20c%C3%B4ng%20%C3%B4ng%20t%C3%A1o,c%C3%BAng%20%C3%B4ng%20t%C3%A1o&hl=vi)) |
| Mùng 1 và rằm hằng tháng | 1 và 15 mỗi tháng | Tìm "lịch âm" cao nhất ngay trước mùng 1 và quanh rằm ([Trends](https://trends.google.com/trends/explore?date=2026-08-28%202026-11-26&geo=VN&q=v%C4%83n%20kh%E1%BA%A5n%20m%C3%B9ng%201,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m,l%E1%BB%8Bch%20%C3%A2m&hl=vi)) |

Đội nội dung bổ sung các tiết lễ khác có trong app văn khấn đã khảo sát, như Hạ Nguyên (Tết Cơm mới) ([Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN)).

## Phụ lục B. Danh mục nội dung bản 1

**Văn khấn**, chia nhóm theo cách của app văn khấn đã khảo sát ([Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN)):

- Mùng 1 và rằm hằng tháng.
- Tết: tất niên, ông Táo, giao thừa trong nhà và ngoài trời, lễ tạ năm mới (hoá vàng).
- Các tiết lễ trong năm: Nguyên Tiêu, Thanh minh, Hàn Thực, Đoan Ngọ, Trung Nguyên, Trung Thu, Hạ Nguyên.
- Giỗ: giỗ đầu, giỗ hết, giỗ thường.
- Nhà cửa và làm ăn: động thổ, nhập trạch, tân gia, khai trương.
- Gia đình: cưới hỏi, cúng đầy tháng, đầy năm, cầu an.
- Thần linh trong nhà: Thổ Công, Thần Tài.
- Đi lễ chùa, đình, đền.

**Kinh và chú:**

- Kinh A Di Đà, Phổ Môn, Dược Sư, Địa Tạng, Vu Lan Báo Hiếu, Bát Nhã Tâm Kinh, kinh sám hối, một số phẩm Kinh Pháp Hoa. Danh mục này app tổng hợp Zentam cũng có ([Zentam](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN)).
- Chú Đại Bi, Dược Sư, Chuẩn Đề ([Thần chú Phật Giáo](https://play.google.com/store/apps/details?id=com.khangbui.xradio1&hl=vi&gl=VN)), và Thập Chú, chú Lăng Nghiêm mà người dùng xin thêm ([Kinh Trì Tụng](https://play.google.com/store/apps/details?id=one.rollingst.kinh_tri_tung&hl=vi&gl=VN)).

**Âm thanh pháp khí:** 3 tiếng mõ, 3 tiếng chuông, 1 tiếng khánh.

**Câu mỗi ngày:** 365 câu ca dao, tục ngữ, lời Phật dạy, có nguồn.

## Phụ lục C. Thuật ngữ

| Thuật ngữ | Nghĩa dùng trong tài liệu |
|---|---|
| Âm lịch | Lịch tính theo chu kỳ Mặt Trăng, có tháng nhuận; ở Việt Nam tính theo giờ GMT+7 (mục 11.3) |
| Can chi | Cách gọi tên ngày, tháng, năm theo 10 can và 12 chi |
| Tiết khí | Các mốc trong năm tính theo vị trí Mặt Trời, vd Thanh minh |
| Lịch vạn sự | Các thông tin tốt xấu của ngày: hoàng đạo, sao, trực, việc nên / kiêng, tuổi xung |
| Văn khấn | Bài khấn đọc khi cúng |
| Sắm lễ | Chuẩn bị lễ vật, mâm cúng |
| Ngày vía | Ngày kỷ niệm của Phật, Bồ Tát |
| Biến | Một lần tụng trọn một bài chú |
| Tín chủ | Người đứng ra cúng, được nêu tên trong văn khấn |
| Snapshot widget | Dữ liệu app tính sẵn cho widget đọc |

## Nguồn

Tài liệu nghiên cứu: [research/spiritual-apps-deep-dive-2026-11.md](research/spiritual-apps-deep-dive-2026-11.md), [research/spiritual-app-feature-list-2026-11.md](research/spiritual-app-feature-list-2026-11.md). Tài liệu kỹ thuật: [tech-design.md](tech-design.md).

Trang Google Play của các app (đọc ngày 27/11/2026, gồm cả review):

- [Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN)
- [Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN)
- [Âm lịch Việt Nam](https://play.google.com/store/apps/details?id=net.nguyenthuc.vietnameselunarcalendar&hl=vi&gl=VN)
- [Lịch Âm Việt - Nhắc Ngày Giỗ](https://play.google.com/store/apps/details?id=app.cellhubs.lunarcalendar&hl=vi&gl=VN)
- [Văn khấn cổ truyền Việt Nam](https://play.google.com/store/apps/details?id=com.app.forlive.vankhan&hl=vi&gl=VN)
- [Gõ Mõ Tụng Kinh](https://play.google.com/store/apps/details?id=com.workleast.GoMoTungKinh&hl=vi&gl=VN)
- [Gõ mõ tụng kinh. Văn khấn Phật](https://play.google.com/store/apps/details?id=julie.tungkinh.gomo.conhac&hl=vi&gl=VN)
- [Xin Xăm Mỗi Ngày](https://play.google.com/store/apps/details?id=xemboi.tinh.duyen.yeu.xinxammoingay&hl=vi&gl=VN)
- [A di đà kinh - a di da](https://play.google.com/store/apps/details?id=net.vnfn.adida&hl=vi&gl=VN)
- [Kinh Trì Tụng](https://play.google.com/store/apps/details?id=one.rollingst.kinh_tri_tung&hl=vi&gl=VN)
- [Kinh Pháp Hoa](https://play.google.com/store/apps/details?id=com.kb.kinhphaphoa&hl=vi&gl=VN)
- [Thần chú Phật Giáo](https://play.google.com/store/apps/details?id=com.khangbui.xradio1&hl=vi&gl=VN)
- [PHÁP QUANG](https://play.google.com/store/apps/details?id=com.pqsoft.phapquang&hl=vi&gl=VN)
- [Thiền Thức Tỉnh: Ngủ Ngon](https://play.google.com/store/apps/details?id=com.inapps.medita&hl=vi&gl=VN)
- [Plum Village: Mindfulness](https://play.google.com/store/apps/details?id=org.plumvillageapp&hl=vi&gl=VN)
- [Prana Breath](https://play.google.com/store/apps/details?id=com.abdula.pranabreath&hl=vi&gl=VN)
- [Zentam - Phật giáo & Thiền](https://play.google.com/store/apps/details?id=com.aktech.omahaha&hl=vi&gl=VN)
- [Insight Timer](https://play.google.com/store/apps/details?id=com.spotlightsix.zentimerlite2&hl=vi&gl=VN)
- [Calm](https://play.google.com/store/apps/details?id=com.calm.android&hl=vi&gl=VN)
- [Headspace](https://play.google.com/store/apps/details?id=com.getsomeheadspace.android&hl=vi&gl=VN)
- [Hướng Nhà - La Bàn Phong Thủy](https://play.google.com/store/apps/details?id=com.bestcompass.app&hl=vi&gl=VN)

Google Trends (Việt Nam, đọc ngày 27/11/2026):

- ["văn khấn mùng 1", "văn khấn rằm", "lịch âm" (28/08 – 26/11/2026)](https://trends.google.com/trends/explore?date=2026-08-28%202026-11-26&geo=VN&q=v%C4%83n%20kh%E1%BA%A5n%20m%C3%B9ng%201,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m,l%E1%BB%8Bch%20%C3%A2m&hl=vi)
- ["rằm tháng 7", "văn khấn rằm tháng 7", "vu lan" (10/07 – 10/09/2026)](https://trends.google.com/trends/explore?date=2026-07-10%202026-09-10&geo=VN&q=r%E1%BA%B1m%20th%C3%A1ng%207,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m%20th%C3%A1ng%207,vu%20lan&hl=vi)
- ["ông công ông táo", "văn khấn ông công ông táo", "cúng ông táo" (20/12/2025 – 20/02/2026)](https://trends.google.com/trends/explore?date=2025-12-20%202026-02-20&geo=VN&q=%C3%B4ng%20c%C3%B4ng%20%C3%B4ng%20t%C3%A1o,v%C4%83n%20kh%E1%BA%A5n%20%C3%B4ng%20c%C3%B4ng%20%C3%B4ng%20t%C3%A1o,c%C3%BAng%20%C3%B4ng%20t%C3%A1o&hl=vi)
- ["xin xăm", "gieo quẻ", "văn khấn giao thừa" (15/01 – 15/03/2026)](https://trends.google.com/trends/explore?date=2026-01-15%202026-03-15&geo=VN&q=xin%20x%C4%83m,gieo%20qu%E1%BA%BB,v%C4%83n%20kh%E1%BA%A5n%20giao%20th%E1%BB%ABa&hl=vi)
- ["rằm tháng giêng", "văn khấn rằm tháng giêng" (10/02 – 20/03/2026)](https://trends.google.com/trends/explore?date=2026-02-10%202026-03-20&geo=VN&q=r%E1%BA%B1m%20th%C3%A1ng%20gi%C3%AAng,v%C4%83n%20kh%E1%BA%A5n%20r%E1%BA%B1m%20th%C3%A1ng%20gi%C3%AAng&hl=vi)
- ["tảo mộ", "tết thanh minh" (01/03 – 25/04/2026)](https://trends.google.com/trends/explore?date=2026-03-01%202026-04-25&geo=VN&q=t%E1%BA%A3o%20m%E1%BB%99,t%E1%BA%BFt%20thanh%20minh&hl=vi)
- ["phật đản", "lễ phật đản" (15/04 – 15/06/2026)](https://trends.google.com/trends/explore?date=2026-04-15%202026-06-15&geo=VN&q=ph%E1%BA%ADt%20%C4%91%E1%BA%A3n,l%E1%BB%85%20ph%E1%BA%ADt%20%C4%91%E1%BA%A3n&hl=vi)
- ["trung thu", "mâm cỗ trung thu" (15/08 – 10/10/2026)](https://trends.google.com/trends/explore?date=2026-08-15%202026-10-10&geo=VN&q=trung%20thu,m%C3%A2m%20c%E1%BB%97%20trung%20thu&hl=vi)
- ["chú đại bi", "kinh địa tạng", "kinh a di đà", "kinh phổ môn", "lịch âm" (5 năm)](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&q=ch%C3%BA%20%C4%91%E1%BA%A1i%20bi,kinh%20%C4%91%E1%BB%8Ba%20t%E1%BA%A1ng,kinh%20a%20di%20%C4%91%C3%A0,kinh%20ph%E1%BB%95%20m%C3%B4n,l%E1%BB%8Bch%20%C3%A2m&hl=vi)
- [YouTube: "nhạc phật", "pháp thoại", "chú đại bi", "nhạc thiền", "lịch âm" (5 năm)](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&gprop=youtube&q=nh%E1%BA%A1c%20ph%E1%BA%ADt,ph%C3%A1p%20tho%E1%BA%A1i,ch%C3%BA%20%C4%91%E1%BA%A1i%20bi,nh%E1%BA%A1c%20thi%E1%BB%81n,l%E1%BB%8Bch%20%C3%A2m&hl=vi)
- [YouTube: "thiền", "thiền định", "chánh niệm", "thiền ngủ", "lịch âm" (5 năm)](https://trends.google.com/trends/explore?date=today%205-y&geo=VN&gprop=youtube&q=thi%E1%BB%81n,thi%E1%BB%81n%20%C4%91%E1%BB%8Bnh,ch%C3%A1nh%20ni%E1%BB%87m,thi%E1%BB%81n%20ng%E1%BB%A7,l%E1%BB%8Bch%20%C3%A2m&hl=vi)

Tài liệu Android và Google Play (đọc ngày 27/11/2026):

- [Changes to SCHEDULE_EXACT_ALARM in Android 14](https://developer.android.com/about/versions/14/changes/schedule-exact-alarms)
- [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms)
- [Optimize for Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
- [Notification runtime permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)
- [Foreground service types are required](https://developer.android.com/about/versions/14/changes/fgs-types-required)
- [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- [Media3: Background playback](https://developer.android.com/media/media3/session/background-playback)
- [Media apps for cars](https://developer.android.com/training/cars/media)
- [Create an app widget with Glance](https://developer.android.com/develop/ui/compose/glance/create-app-widget)
- [Manage and update GlanceAppWidget](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)
- [Kotlin Multiplatform (Android Developers)](https://developer.android.com/kotlin/multiplatform)
- [Room: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/room)
- [DataStore: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform/datastore)
- [Android 14 features: nonlinear font scaling to 200%](https://developer.android.com/about/versions/14/features)
- [Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Auto Backup for Apps](https://developer.android.com/identity/data/autobackup)
- [Android vitals](https://developer.android.com/google/play/vitals)
- [Google Play: Permissions and APIs that Access Sensitive Information (Exact Alarm Permission)](https://support.google.com/googleplay/android-developer/answer/9888170?hl=en)
- [Google Play: Target API level requirements](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en)
- [Google Play: Create and set up your app (giới hạn tên, mô tả ngắn)](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)
- [Google Play: mô tả đầy đủ 4.000 ký tự](https://support.google.com/googleplay/android-developer/answer/13393723?hl=en)
- [Google Play: Data safety section](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)

Tài liệu Apple (đọc ngày 27/11/2026):

- [UILocalNotification (giới hạn 64 thông báo)](https://developer.apple.com/documentation/uikit/uilocalnotification)
- [UNNotificationSound](https://developer.apple.com/documentation/usernotifications/unnotificationsound)
- [UNCalendarNotificationTrigger](https://developer.apple.com/documentation/usernotifications/uncalendarnotificationtrigger)
- [Creating a widget extension](https://developer.apple.com/documentation/widgetkit/creating-a-widget-extension)
- [Keeping a widget up to date](https://developer.apple.com/documentation/widgetkit/keeping-a-widget-up-to-date)
- [Adding interactivity to widgets and Live Activities](https://developer.apple.com/documentation/widgetkit/adding-interactivity-to-widgets-and-live-activities)
- [Button init(intent:label:)](https://developer.apple.com/documentation/swiftui/button/init%28intent:label:%29)
- [Creating accessory widgets and watch complications](https://developer.apple.com/documentation/widgetkit/creating-accessory-widgets-and-watch-complications)
- [Configuring app groups](https://developer.apple.com/documentation/xcode/configuring-app-groups)
- [Configuring your app for media playback](https://developer.apple.com/documentation/avfoundation/configuring-your-app-for-media-playback)
- [App Review Guidelines](https://developer.apple.com/app-store/review/guidelines/)
- [CarPlay](https://developer.apple.com/carplay/)
- [App Store Connect: Platform version information (từ khoá)](https://developer.apple.com/help/app-store-connect/reference/app-information/platform-version-information)
- [App Store Connect: App information (tên, phụ đề)](https://developer.apple.com/help/app-store-connect/reference/app-information/app-information)
- [App Store: iOS and iPadOS usage](https://developer.apple.com/support/app-store/)
- [App privacy details on the App Store](https://developer.apple.com/app-store/app-privacy-details/)
- [Describing use of required reason API](https://developer.apple.com/documentation/bundleresources/describing-use-of-required-reason-api)
- [Human Interface Guidelines: Accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)

Kotlin Multiplatform, Compose Multiplatform, Koin (đọc ngày 27/11/2026):

- [Stability of supported platforms](https://kotlinlang.org/docs/multiplatform/supported-platforms.html)
- [Compose Multiplatform 1.8.0 Released: Compose Multiplatform for iOS Is Stable and Production-Ready](https://blog.jetbrains.com/kotlin/2025/05/compose-multiplatform-1-8-0-released-compose-multiplatform-for-ios-is-stable-and-production-ready/)
- [Integration with the SwiftUI framework](https://kotlinlang.org/docs/multiplatform/compose-swiftui-integration.html)
- [Support for iOS accessibility features](https://kotlinlang.org/docs/multiplatform/compose-ios-accessibility.html)
- [Koin: KMP Platform Integration](https://insert-koin.io/docs/reference/koin-mp/kmp)

Âm lịch, ngày lễ (đọc ngày 27/11/2026):

- [Hồ Ngọc Đức, Thuật toán tính âm lịch (bản đăng tại xemamlich.uhm.vn)](https://www.xemamlich.uhm.vn/calrules.html)
- [Wikipedia tiếng Việt: Các ngày lễ ở Việt Nam (nguồn phụ)](https://vi.wikipedia.org/wiki/C%C3%A1c_ng%C3%A0y_l%E1%BB%85_%E1%BB%9F_Vi%E1%BB%87t_Nam)
- [Wikipedia tiếng Việt: Tiết khí (nguồn phụ)](https://vi.wikipedia.org/wiki/Ti%E1%BA%BFt_kh%C3%AD)
- [Bộ Tư pháp: Đề xuất nghỉ lễ hưởng nguyên lương Ngày Văn hóa Việt Nam (04/08/2026)](https://moj.gov.vn/portal/tin-tuc/chi-tiet/e-xuat-nghi-le-huong-nguyen-luong-ngay-van-hoa-viet-nam-tj8g4232db.html)

Đặt tên app (đọc ngày 28/11/2026):

- [Google Play, Metadata](https://support.google.com/googleplay/android-developer/answer/9898842?hl=en)
- [App Review Guidelines 2.3.7](https://developer.apple.com/app-store/review/guidelines/#2.3.7)
- [iTunes Search API](https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/iTuneSearchAPI/index.html)
- [Google Play, tìm "Hoa Đăng"](https://play.google.com/store/search?q=Hoa%20%C4%90%C4%83ng&c=apps&hl=vi&gl=VN)
- [Sen: Lịch âm & Kinh Phật](https://play.google.com/store/apps/details?id=com.khanhkom.dharmaapp&hl=vi&gl=VN)
- [Sen - Lịch âm, Kinh Phật](https://apps.apple.com/vn/app/sen-l%E1%BB%8Bch-%C3%A2m-kinh-ph%E1%BA%ADt/id6806114807)
- [Rằm - Lịch vạn liên & Nhật kí](https://play.google.com/store/apps/details?id=com.mm.fullmoon&hl=vi&gl=VN)
- [Ngày Lành — Xem Ngày Tốt](https://play.google.com/store/apps/details?id=com.latusstudio.ngaylanh&hl=vi&gl=VN)
- [Âm Lịch Việt Nam - Lịch Bloc](https://play.google.com/store/apps/details?id=com.amlich.vietnamcalendar&hl=vi&gl=VN)
- [Lịch Nhà - Lịch Âm & Ngày Giỗ](https://apps.apple.com/vn/app/l%E1%BB%8Bch-nh%C3%A0-l%E1%BB%8Bch-%C3%A2m-ng%C3%A0y-gi%E1%BB%97/id6819126749)

Âm thanh, đọc to, nhạc nền (đọc ngày 28/11/2026):

- [FPT.AI, Text to Speech](https://docs.fpt.ai/docs/vi/speech/api/text-to-speech)
- [CC0](https://creativecommons.org/publicdomain/zero/1.0/)
- [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
- [YouTube Terms](https://www.youtube.com/t/terms)
- [App Review Guidelines 5.2.3](https://developer.apple.com/app-store/review/guidelines/#5.2.3)
- [Google Play, Intellectual Property](https://support.google.com/googleplay/android-developer/answer/9888072?hl=en)
