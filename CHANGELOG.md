# CHANGELOG

Lịch sử thay đổi của Hoa Đăng, mới nhất ở trên. Chưa có bản phát hành. Phần đã review được commit theo mốc khi Khang bảo, push lên `main` của GitHub `decoutkhanqindev/HoaDang`.

- Ghi một mục mỗi khi xong một mốc của [`plans/build-plan.md`](plans/build-plan.md) và trước mỗi lần đóng gói chuyển máy ([`HANDOFF.md`](HANDOFF.md) mục 3).
- Mỗi dòng nói đã đổi gì và xem chi tiết ở đâu. Chi tiết từng bước ở [`plans/build-log.md`](plans/build-log.md), điểm dừng ở [`plans/resume.md`](plans/resume.md), các lần chuyển máy ở `HANDOFF.md` mục 8.

## 02/01/2027

### Hoàn thiện cài đặt và nội dung

- Màn Hiển thị có công tắc "Rung khi chạm", mặc định bật. Tắt thì cả app không rung: nút, gõ mõ, chuỗi hạt, chọn chữ trong ô nhập.
- Ẩn những chỗ chưa có gì phía sau, tự hiện lại khi có: công tắc gửi dữ liệu ẩn danh, nút "Kiểm tra cập nhật" nội dung, nút gửi biểu mẫu ở "Báo sai chữ".
- Gói nội dung `0.3.1`: bỏ dòng "Chưa duyệt" ở trang kinh, văn khấn; chữ trong bài không đổi. Màn Nội dung ghi lại nguồn văn khấn và câu mỗi ngày cho đúng.
- Bản vẽ, ảnh màn 8.3, 10.1, 10.2, 10.8, sơ đồ luồng và spec đã theo.

### Trang web chính sách và điều khoản

- Thư mục `website/`: Chính sách quyền riêng tư, Điều khoản sử dụng và trang chính, tiếng Việt, khung theo trang của Dex Reader, màu và phông của app. Không cookie, không tải gì từ bên thứ ba.
- `.github/workflows/website.yml` chỉ đăng thư mục đó lên GitHub Pages. Chưa bật; cách bật và địa chỉ ở `plans/resume.md` mục "Trang web".
- Màn Giới thiệu: "Chính sách quyền riêng tư" mở trang web, "Góp ý cho app" và "Báo sai chữ" gửi tới email hỗ trợ; trước đó hai giá trị này để trống.

## 29/12/2026

### Đo lường

- Thêm 8 sự kiện còn thiếu so với PRD mục 13: cài đặt đọc, báo sai chữ, buổi gõ mõ / lần hạt, mở kinh, buổi thiền, lịch chuông, xuất và khôi phục sao lưu. Lúc nào gửi: mục "Đo lường" của `docs/features/F08` – `F12`. Vẫn chỉ ghi log trong máy, không gửi ra mạng.

## 28/12/2026

### Thêm 5 dịp lễ

- Tết Hàn Thực, Giỗ Tổ Hùng Vương, Lễ Phật Đản, Tết Trung Thu, Tết Hạ Nguyên có trang dịp lễ, sắm lễ, lưu ý và nhắc; gói nội dung `0.3.0`, 14 dịp. Nguồn: `plans/dip-le-noi-dung.md`.
- Tết Hạ Nguyên đặt ngày rằm tháng Mười theo nguồn; bản vẽ ghi 10 tháng 10.
- Thêm bài "Văn khấn Giỗ Tổ Hùng Vương" (VK51, Khang duyệt); thư viện có 51 bài, dịp lễ nào cũng có bài khấn.

### Đóng gói 015 (máy văn phòng → máy nhà)

- Từ gói 014 (`382bbf5`) có 31 commit: nội dung thật, lịch vạn sự bản 2, tiếng pháp khí CC0, widget, bản 1.0.0 (các mục 21/12 – 26/12 bên dưới). Đã push từ máy nhà 28/12/2026; cách nhận ở `plans/resume.md` mục "Điểm dừng gói 015".
- Gói mang nguồn bản vẽ v2 lần đầu (`design-source/x-spiritual-v2`), nên máy nhà xuất lại được bản vẽ.

### Trình đọc màn hình

- Thẻ ngày đọc đủ thứ, ngày, tháng; thẻ bài khấn yêu thích đọc cả tên mục. Sửa sau khi review đợt 26/12 (`plans/build-log.md` dòng "Trả nợ review đợt 26/12").

## 26/12/2026

### Chuẩn bị bản 1.0.0

- Phiên bản 1.0.0 trên Android và iPhone. Bản release Android bật R8 (thu gọn code, tài nguyên): tệp cài từ 70,7 MB (bản debug) còn 15,5 MB. `androidApp/proguard-rules.pro` giữ hai lớp WorkManager tạo bằng reflection; thiếu nó app tắt ngay khi mở.
- iPhone có privacy manifest (`iosApp/iosApp/PrivacyInfo.xcprivacy`): không theo dõi, không thu thập dữ liệu; khai lý do dùng thời gian tệp, dung lượng đĩa, giờ khởi động máy.

### Sửa màn chào lần đầu

- Dải xanh của tờ lịch không còn phủ kín cả tờ và che số ngày. Lỗi có từ 20/12/2026.

### Widget Android

- Bộ chọn widget trên Android 15 trở lên hiện bản xem trước với dữ liệu hôm nay; máy cũ hơn vẫn dùng ảnh.
- Đổi cỡ chữ hệ thống thì widget vẽ lại ngay, chữ không tràn.

### Chuyển động

- Thỉnh chuông: thân chuông rung nhẹ rồi tắt dần. Chuỗi hạt: dây võng nhẹ lúc trượt. Dùi gõ mõ bỏ vì bản vẽ không có (`docs/design/revamp-v2/motion.md` mục 3).

### Trình đọc màn hình, chữ

- iPhone: VoiceOver không còn đọc lặp nhãn ở ô tìm kinh, thẻ danh mục kinh, bài khấn yêu thích, thẻ ngày, thời lượng thiền.
- Màn thỉnh chuông, gõ khánh ghi đúng tên pháp khí thay vì "Chạm vào mõ để gõ".

### Tài liệu

- PRD bỏ duyệt nội dung 2 lớp, ghi bản 1 dùng gói nội dung đóng sẵn. Tra lại Dược Sư, Địa Tạng, Báo Hiếu: vẫn chưa có bản được phép dùng lại (`docs/research/nguon-kinh-chu-2026-12.md` lượt 4).

## 25/12/2026

### Màn đọc với kinh nhiều phần

- Số "phần x/y", thẻ "Tiếp tục" và chỗ đọc đã lưu không còn lùi một phần khi dừng đúng đầu phần (văn khấn: lùi một đoạn).
- Chữ kinh dừng phía trên vạch tiến độ, không chạy đè lên nữa.
- Mục lục mở ngay ở phần đang đọc; tên phần thẳng hàng khi bài có từ 10 phần.
- Trang bài kinh: nút "Đọc" ghim ở đáy màn, không còn nằm dưới danh sách phần. Bản vẽ 8.3, spec flow-08 quyết định 4.

### Widget Tháng trên Android

- Tiêu đề "THÁNG 12 · 2026" in đậm như bản vẽ và bản iPhone.

## 22/12/2026

### Tiếng pháp khí thật

- 9 tiếng tạm (3 mõ, ba tiếng mõ, 3 chuông, khánh, hạt gỗ) thay bằng tiếng ghi âm thật theo giấy phép CC0 từ Freesound, trong đó có mõ gỗ ở Kōya-san và chuông chùa Nhật đúc năm 1532. Cùng định dạng, độ dài và mức âm lượng như trước, dùng cho cả Android và iPhone. Nguồn, đoạn cắt: `docs/research/nguon-tieng-phap-khi-2026-12.md`.

### Lịch vạn sự đủ mục, quy tắc giỗ có nguồn

- Màn Chi tiết ngày hiện thêm ngày hoàng đạo / hắc đạo kèm tên thần, trực, việc nên làm / nên tránh theo trực, sao của ngày (Nhị thập bát tú) và hai tuổi xung. Quy tắc đối chiếu 100 ngày mẫu với xemlicham, Lịch Việt, lichvannien365. Bộ sao Ngọc Hạp chưa làm.
- Quy tắc giỗ (giỗ đầu, giỗ hết, tháng nhuận, ngày 30) giữ nguyên, nay có nguồn. Chi tiết, nguồn, chỗ các nguồn khác nhau: `plans/quy-tac-gio-van-su.md`.

### Kinh Kim Cang, Kinh Di Giáo

- Tủ kinh có thêm Kinh Kim Cang (32 phần, năm chân ngôn, Tam hồi hướng) và Kinh Di Giáo, bản âm Hán Việt cùng nguồn Unlicense với các bài đã có. Kinh Dược Sư, Địa Tạng, Báo Hiếu chưa có bản tiếng Việt được phép dùng lại nên chưa đưa vào. Nguồn và cách làm: `docs/research/nguon-kinh-chu-2026-12.md` mục "Lượt 3".

### Dấu sen in chìm trên widget

- 4 widget màn hình chính (Android, iPhone) và mặt widget xem trước trong app có dấu sen một màu in chìm ở góc dưới phải, sau nội dung, để widget không lẫn với widget của app khác: xanh men ngọc mờ 8% trên nền giấy, trắng mờ 10% trên nền tối và trong suốt. Bản vẽ, ảnh màn 1.6, 11.1–11.3 và spec flow-11 (quyết định 21) cập nhật theo.

### Nền khung xem trước widget (11.1)

- Khung xem trước ở màn Widget đổi từ hình nền xanh tím sang gradient sơn mài nâu son ánh vàng, hợp màu app; chữ trắng của nền "Trong suốt" / "Tối" vẫn đủ tương phản. Các màn mô phỏng màn hình điện thoại giữ hình nền cũ. Spec flow-11 quyết định 22.

### Tên trên máy: Lịch Âm Hoa Đăng

- Tên hiện dưới biểu tượng app trên Android và iPhone đổi từ "Hoa Đăng" thành "Lịch Âm Hoa Đăng" để tìm trên máy bằng "lịch" là ra; tên trên store giữ nguyên. Lý do: PRD mục 14.4.

### Ảnh xem trước widget

- Bộ chọn widget Android có ảnh xem trước của cả 4 widget (kiểu mặc định nền kính), thay cho bố cục chờ. Chi tiết: `docs/spec/flow-11-widgets-notifications.md` quyết định 11; build-log dòng "Ảnh xem trước widget".

### Ngày nghỉ lễ 2026–2027 thật

- Lịch tháng và màn "Ngày lễ" có đủ các kỳ nghỉ lễ 2026–2027 theo lịch công chức, viên chức, gồm Ngày Văn hóa Việt Nam 24/11 mới có từ năm 2026; thay gói mẫu chỉ có 2 ngày mỗi năm. Căn cứ và ghi chú: `plans/ngay-nghi-le-2026-2027.md`.

### Dịp lễ có tóm tắt, lưu ý và sắm lễ thật

- 9 dịp lễ (mùng 1, rằm, Tết, rằm tháng Giêng, Thanh minh, Đoan Ngọ, Vu Lan, ông Táo, giao thừa) có câu tóm tắt và 3 lưu ý thay cho chữ mẫu. Nguồn từng dịp: `plans/dip-le-noi-dung.md`.
- Sắm lễ của từng dịp là danh sách riêng có ghi chú, thay cho 4 món chung; 7 dịp có thêm tab "Mâm chay". Bảng và nguồn: `plans/dip-le-noi-dung.md` mục "Sắm lễ".

### Tìm kiếm ưu tiên tên bài

- Tìm văn khấn hay kinh: bài có tên khớp đủ các chữ gõ vào đứng trước (theo thứ tự trong thư viện), sau đó mới tới bài chỉ khớp trong lời. Trước đây gõ "chú đại bi" thì Chú Đại Bi đứng thứ 3. Chi tiết: `plans/build-log.md` dòng "Tìm kiếm: tên bài lên trước".

### Văn khấn thật

- Thư viện văn khấn có đủ 50 bài thật trong 8 nhóm (Mùng 1 và rằm, Tết, Tiết lễ trong năm, Giỗ, Nhà cửa và làm ăn, Gia đình, Thần linh trong nhà, Đi lễ chùa, đình, đền), mỗi bài có dùng khi nào, sắm lễ, lời khấn tự điền ngày âm, tín chủ, người mất. Lời do Hoa Đăng soạn theo khuôn văn khấn cổ truyền (Gia lễ giản yếu, Việt Nam phong tục), ghi "Chưa duyệt"; bỏ bài dâng sao giải hạn, thay bằng ban Phật tại gia. Các dịp lễ trỏ tới bài khấn tương ứng. Dàn ý, nguồn, cách kiểm: `plans/van-khan-dan-y.md`, `plans/van-khan-ban-thao.md`; build-log dòng "Văn khấn".
- Bản vẽ v2, ảnh màn, `flow.json`, sơ đồ luồng 5 và spec 5.7 đổi theo: hàng "Văn khấn dâng sao giải hạn" thành "Văn khấn ban Phật tại gia" (build-log dòng "Bản vẽ 5.7").

## 21/12/2026

### Nội dung thật đầu tiên

- Tủ kinh có 9 bài thật (âm Hán Việt): Bát Nhã Tâm Kinh, Kinh A Di Đà (đủ khai kinh, Vãng Sanh, hồi hướng), Phẩm Phổ Môn, Kinh Vu Lan Bồn, Hồng Danh Bảo Sám, Chú Đại Bi, Chú Vãng Sanh, Thập Chú, Chú Lăng Nghiêm; chuỗi hạt có câu niệm thật; câu mỗi ngày đủ 365 câu ca dao, tục ngữ. Nguồn và cách chọn: `docs/research/nguon-kinh-chu-2026-12.md`.

## 20/12/2026

### Chuyển máy 014 (máy nhà → máy văn phòng, thay gói 013)

- Như gói 013, thêm phần sửa lỗi build release (chưa commit, đi theo gói). Cách nhận: `plans/resume.md` mục "Điểm dừng mới nhất"; `HANDOFF.md` mục 8 dòng 014.

### Chuyển máy 013 (máy nhà → máy văn phòng)

- Gói 013 mang revamp UI v2 đã xong về máy văn phòng. Từ gói 012 (`1922644`) có 15 commit, đã push hết (`f76e059`). Việc cần máy Mac và cách nhận: `plans/resume.md` mục "Điểm dừng mới nhất"; cách đóng gói: `HANDOFF.md` mục 8 dòng 013; ghi chú phiên: `context/notes/may-nha-2026-12-19-20.md`.

### Sửa sau revamp

- Chạm nhanh hai lần vào một mục chỉ mở một màn; trước đây mở hai màn giống nhau nên phải Back hai lần. Chi tiết: `plans/build-log.md` dòng "Mở màn bằng `navigateTo`".
- Gõ mõ, Chuỗi hạt và màn báo thức chính xác có dải kính ở thanh trên khi cuộn như các màn khác.
- Build được bản release: `androidApp` khai thiếu `lifecycle-runtime-compose`. Lệnh kiểm trong `CLAUDE.md` nay compile cả bản release. Chi tiết: `plans/build-log.md` dòng "Build bản release".

### Revamp giao diện v2 "sen giấy" (R0–R6, gộp từ nhánh `revamp-v2`)

- Giao diện mới cho cả app, widget và icon: nền tranh giấy, kính giấy viền vàng, chữ Lora, icon màu, bỏ giao diện tối. Nguồn và quyết định: [`docs/design/revamp-v2/README.md`](docs/design/revamp-v2/README.md).
- Chuyển động vật lý cho mõ, chuông, khánh, chuỗi hạt, nhang; đổi nền trang đọc mờ dần: [`motion.md`](docs/design/revamp-v2/motion.md) mục 3.
- Rà soát cuối (`/code-review`, `/simplify`, ANR, đối chiếu bản vẽ trên máy ảo): gõ pháp khí được bằng bàn phím; đổi pháp khí mờ chéo; trang đọc mở đúng nền ngay từ đầu; 5.9 nền Tối đọc được thẻ "Thêm họ tên, địa chỉ"; màn chào hiện lại hai tờ giấy sau tờ lịch; viền đôi của con triện đúng khoảng cách; thẻ ngày không cắt chữ "CHỦ NHẬT".
- So từng màn với bản vẽ và xem lại ở cỡ chữ 200%: chỉnh khoảng cách, cỡ chữ, màu ở các luồng 1–11; sửa chữ tràn, cắt ở thanh tab, bánh xe ngày, hàng cài đặt và bốn widget; widget "Kính mờ" đục hơn, có viền vàng. Chi tiết: `plans/build-log.md` dòng "Revamp v2: so từng màn với bản vẽ".

## 19/12/2026

### Chuyển máy 012 (máy văn phòng → máy nhà)

- Việc A (dọn code test-được-máy-ảo) XONG: 10 commit gộp lên `main` `6e2c0d5`, chưa push. Revamp UI v2 trên nhánh `revamp-v2` (chưa push): R0 dev handoff (`docs/design/revamp-v2/`), R1 theme sen-giấy + Lora + chỉ sáng, R2 icon màu + huy hiệu + tab (`0bb71dc`), + WIP áp icon launcher/font/app-res/assets (`1922644`, chưa build/test). Chế độ tự chủ (Khang tạm không duyệt), dừng sau R2 theo lệnh. Chi tiết: `plans/resume.md` mục gói 012, `plans/ui-revamp.md`.

## 18/12/2026

### Chuyển máy 011 (máy văn phòng → máy nhà, thay gói 007 – 010)

- Gói 007 – 010 chưa gửi; đóng lại thành gói 011 sau khi sửa Dynamic Type trên iOS. Từ gói 006 (`7ff6095`) có 53 commit, chưa push. Cách đóng gói và kiểm: `HANDOFF.md` mục 8 dòng 011, `plans/resume.md` mục "Kiểm lần cuối (máy văn phòng, 18/12/2026, trước khi đóng gói 011)".

### iOS: cỡ chữ đổi theo máy ngay khi app đang chạy

- Đổi cỡ chữ (Dynamic Type) trong Cài đặt của iPhone thì app đổi theo ngay, không phải mở lại app. Chi tiết: `plans/build-log.md` dòng "M-iOS Dynamic Type khi đang chạy".

### iOS: thanh trạng thái, lưu ảnh, sửa crash

- Màn nền tối trên iPhone có chữ thanh trạng thái sáng; nút "Lưu ảnh" tờ lịch / câu mỗi ngày lưu vào Ảnh (hỏi quyền thêm ảnh lần đầu); sửa crash khi bấm "Tắt hôm nay" ở thông báo chuông chánh niệm. Đi simulator các ca của máy thật làm được (chuông khi khoá máy, chạm thông báo, giảm chuyển động, cỡ chữ lớn nhất); phần còn lại ghi nợ máy thật. Chi tiết: `plans/build-log.md` dòng "M-iOS phần còn lại trên simulator".
- Commit thay đổi điều hướng từ 09/12/2026 (back đóng sheet, kết quả điều hướng của tab chính) sau khi review.

### Sửa 3 điểm còn lại trên Android 11

- Widget bo góc trên Android 11; màn nền tối (thiền, canh ảnh, trang đọc nền Tối, giao diện tối chọn trong app) có chữ thanh trạng thái sáng và thanh 3 nút tối; sheet nền đặc khi máy không làm mờ. Chi tiết: `plans/build-log.md` dòng "M8 Android 11: 3 điểm còn lại".

### Kiểm trên Android 11 (API 30)

- Chạy đủ test trên máy và đi 11 luồng trên máy ảo Android 11; kính nền đục (D11) đạt. Chi tiết: `plans/build-log.md` dòng "M8 Android 11 (API 30)".
- Sửa ảnh chia sẻ tờ lịch / câu mỗi ngày chỉ vẽ ở góc trên trái (mọi nền tảng); nút Xoay / Đặt lại ở màn canh ảnh mất biểu tượng trên Android 11 và nhãn bị cắt; thẻ "Thêm họ tên" của văn khấn ở nền đọc Tối không đọc được trên Android 11; thanh tiến độ trang đọc lọt sau thanh điều hướng 3 nút.
- Hai test trên máy chỉ đúng từ Android 13 nay chạy được trên Android 11.

## 17/12/2026

### Chuyển máy 007 (máy văn phòng → máy nhà)

- Gói 007 mang M-iOS gần xong về máy nhà. Từ gói 006 (`7ff6095`) có 41 commit, chưa push. Thay đổi chưa commit từ 09/12/2026 của một phiên khác (back đóng sheet, `LocalResultEventBus`) đi theo gói để Khang quyết. Việc còn lại: `plans/resume.md` mục "Việc kế tiếp"; ghi chú phiên: `context/notes/may-van-phong-2026-12-08-17.md`; cách đóng gói: `HANDOFF.md` mục 8 dòng 007.

### Dọn nợ code

- Thay `launch(NonCancellable)` (bị deprecate, sẽ thành lỗi biên dịch) bằng helper `launchNonCancellable` ở 8 ViewModel; thêm check vào `tools/check-rules.sh`.
- Mở app thì xoá dấu sắm lễ cũ hơn 1 năm (trước đây đã có hàm nhưng chưa nơi nào gọi). Chi tiết: `plans/build-log.md` dòng "M-iOS nợ code".

## 15/12/2026

### Kiểm tự động trên iPhone (XCUITest)

- Thêm bộ kiểm giao diện tự động trên iPhone: mở tab, bảng chia sẻ, hộp lưu / chọn file sao lưu, chọn ảnh người đã khuất tới màn canh khung. Widget và thông báo vẫn kiểm tay. Chi tiết: `plans/build-log.md` dòng "M-iOS XCUITest".

### Tự thêm món sắm lễ ở trang ngày giỗ

- Trang ngày giỗ cho thêm món riêng vào "Sắm lễ" như trang dịp lễ: món bạn thêm giữ cho mọi lần giỗ của người đó, đánh dấu được, xoá được (có hỏi lại). Ngày giỗ có bài văn khấn không kèm danh sách sắm lễ vẫn thêm được món. Xoá ngày giỗ rồi bấm "Hoàn tác" thì món tự thêm cũng trở lại. Chi tiết: `plans/build-log.md` dòng "Sắm lễ ngày giỗ: món tự thêm".

## 09/12/2026

### Tự thêm món sắm lễ, trang dịp lễ theo bản vẽ

- Trang dịp lễ cho thêm món riêng vào danh sách sắm lễ ("+ Thêm món"); món bạn thêm giữ cho mọi lần của dịp đó (mâm mặn, mâm chay riêng), đánh dấu được như món có sẵn, xoá được (có hỏi lại), có trong chia sẻ và sao lưu.
- Trang dịp lễ đúng bản vẽ: tiêu đề "Sắm lễ", "Lưu ý" nằm trong thẻ, "0/4 đã có" luôn hiện, khoảng cách giữa các khối đều, công tắc không chạm mép; dòng đầu ghi "Hằng tháng" / "Hằng năm" thay chữ tiếng Anh; triện ghi "53 / ngày nữa" (trước lặp số) và chỉ "Hôm nay" vào ngày lễ. Chi tiết: `plans/build-log.md` dòng "Sắm lễ: món tự thêm + rà khoảng cách 5.2".

### Widget Android giống bản vẽ và widget iPhone

- 4 widget trên màn hình chính Android vẽ lại theo bản vẽ: Ngày nhỏ có dải xanh đầu tờ lịch, Ngày ngang có đường xé và biểu tượng giờ hoàng đạo, Đếm ngược có biểu tượng theo loại mốc, Tháng có dấu mùng 1 / rằm / giỗ và ô hôm nay nổi bật. Chữ vẫn là phông của máy (Android không cho widget dùng phông riêng).
- Ở chế độ tối, widget nền "Kính mờ" giờ chuyển sang kính tối, chữ đọc rõ; cỡ chữ "Rất lớn" không còn cắt chữ. Chi tiết: `plans/build-log.md` dòng "Widget Android theo 11.2".

### Widget đọc rõ với mọi nền và cỡ chữ lớn

- Màu chữ "Theo máy" của widget giờ chọn theo nền: nền Tối, Trong suốt dùng chữ sáng; nền Trắng dùng chữ tối. Trước đây nền Tối ở chế độ sáng ra chữ tối trên nền tối, không đọc được.
- Widget Ngày ngang không còn mất giờ hoàng đạo cuối khi chọn cỡ chữ lớn (giờ xuống dòng). Khi máy đặt cỡ chữ rất lớn, xem trước ở Cài đặt thu nhỏ nội dung cho vừa khung thay vì cắt mất số ngày, tên tháng, ngày âm. Chi tiết: `plans/build-log.md` dòng "11.1 trên AVD Android".

### Xem trước widget ở Cài đặt giống widget thật

- Màn Widget trong Cài đặt vẽ xem trước đúng như widget trên màn hình chính (ngày nhỏ có dải xanh, ngày ngang có đường xé, tháng có dấu mùng 1 / rằm / giỗ, đếm ngược số đỏ), đặt trên hình nền mẫu như bản vẽ; trên iPhone vẽ như widget iPhone. Khung điện thoại ở bước thêm widget của lần đầu mở app dùng cùng hình vẽ. Chữ dài tự nhỏ lại khi chọn cỡ chữ lớn. Chi tiết: `plans/build-log.md` dòng "Xem trước widget 11.1 theo bản vẽ".

### Nền phía sau sheet mờ cả màn

- Mở sheet bất kỳ thì cả màn phía sau (kể cả thanh trên, thanh tab) mờ nhẹ dưới lớp tối như bản vẽ, thay vì chỉ phủ màu. Sheet "Kết thúc buổi thiền?" có lớp tối đậm hơn như bản vẽ. Chi tiết: `plans/build-log.md` dòng "Nền mờ cả màn sau sheet".

### Onboarding: chọn cỡ chữ và thêm widget theo bản vẽ

- Bước chọn cỡ chữ: ba ô chọn nằm ngay trên nút "Tiếp tục" như bản vẽ, không đè hoa sen trên máy màn hình cao, không trôi khi tờ lịch đổi cỡ.
- Bước thêm widget: khung điện thoại vẽ màn hình chính với ba widget thật của hôm nay (rộng có giờ hoàng đạo, ngày, đếm ngược tới mốc gần nhất) như bản vẽ; không còn vỡ chữ khi chọn cỡ chữ lớn. Chi tiết: `plans/build-log.md` dòng "Onboarding 1.3, 1.6 theo bản vẽ".

### Sheet làm mờ phần nền phía sau

- Sheet ở các màn Thiền, Đọc kinh, Văn khấn, Chuỗi hạt, Gõ mõ trước đây để lộ rõ chữ và nút phía sau; giờ làm mờ như các màn khác. Chip, thẻ kính bên trong sheet (vd chọn thời lượng thiền) không còn ánh màu của thứ nằm sau sheet. Chi tiết: `plans/build-log.md` dòng "Sheet làm mờ nền".

### iPhone: công tắc, nút bị vô hiệu, cụm cài đặt tắt hiển thị đúng

- Trên iPhone, công tắc đang tắt vẫn tô xanh và các phần bị vô hiệu không mờ đi (cách làm mờ `ModulateAlpha` không chạy trên iOS); đã đổi sang cách làm mờ chạy được trên cả hai nền tảng, thêm rule và kiểm tự động. Chi tiết: `plans/build-log.md` dòng "Làm mờ trên iOS (ModulateAlpha)".

### Gọi người đã khuất theo quan hệ

- Thông báo nhắc, widget, danh sách Sắp tới và mốc đếm ngược gọi "giỗ bà nội", "giỗ cha"… như bản vẽ thay vì họ tên; quan hệ "Khác" dùng tên tự đặt. Văn khấn vẫn điền họ tên. Chi tiết: `plans/build-log.md` dòng "Gọi người đã khuất theo quan hệ".

### Widget cập nhật ngay khi đổi ngày giỗ, sự kiện

- Thêm, sửa, xoá, khôi phục ngày giỗ hoặc sự kiện riêng giờ ghi lại dữ liệu widget ngay (trước đây chờ mở lại app hoặc qua nửa đêm), cả Android và iPhone. Chi tiết: `plans/build-log.md` dòng "Widget cập nhật khi đổi giỗ / sự kiện".

### M-iOS (máy văn phòng): icon app và màn khởi động iOS

- App iOS có icon (sáng, tối, tô màu) và màn khởi động tĩnh nền lịch + dấu app, nối sang màn chờ. Test iOS của cả 20 module đạt (850 test). Chi tiết: `plans/build-log.md` dòng "M-iOS icon, màn khởi động, kiểm".

### M-iOS (máy văn phòng): widget iOS theo bản vẽ 11.3

- 4 widget màn hình chính dùng phông Archivo, icon và màu của app như bản vẽ 11.3 (dải đầu tờ lịch, giờ hoàng đạo có icon, lưới tháng có dấu mùng 1 / rằm / giỗ, icon đếm ngược theo loại mốc); thêm 2 widget màn hình khoá (dòng trên giờ, ô chữ nhật). Chi tiết: `plans/build-log.md` dòng "M-iOS widget 11.3".

### Chỉ hiện tuỳ chọn của hệ điều hành đang chạy

- Bỏ khung chọn "Android / iPhone" ở hướng dẫn thêm widget (1.6, 11.1); 11.1 trên iPhone không còn "Màu chữ" và câu nhắc Android; sheet chọn tiếng (7.4) chỉ hiện "Vẫn kêu khi gạt im lặng" trên iPhone; 10.6 ghi đúng Sao lưu của Google hoặc iCloud. Bản vẽ, ảnh màn, spec cập nhật theo. Chi tiết: `plans/build-log.md` dòng "Chỉ hiện đúng hệ điều hành".

### M-iOS (máy văn phòng): widget iOS bản đầu

- `iosApp`: target Widget Extension `HoaDangWidget` + App Group; 4 widget SwiftUI (Ngày nhỏ, Ngày ngang, Tháng, Đếm ngược) đọc `widgets.json` do Kotlin ghi, đổi ngày mỗi nửa đêm, chạm mở đúng màn. `core:platform`: `IosWidgetManager`; 10.6 Sao lưu, 10.8 Nội dung, 11.1 Widget nay chạy được trên iOS. Bố cục bám bản vẽ 11.3 và widget màn hình khoá làm tiếp. Chi tiết: `plans/build-log.md` dòng "M-iOS widget".

### M-iOS (máy văn phòng): event mở app trên iOS

- `shared`: phần dựng event `app_open`, `notification_open`, `widget_tap` dùng chung cho Android và iOS; iOS gửi khi chạm thông báo và khi mở app. Chi tiết: `plans/build-log.md` dòng "M-iOS event mở app", shared-platform quyết định 19.

### M-iOS chạy thử (máy văn phòng): sửa crash lúc mở app trên iOS

- Sửa crash khi đăng ký nút trên thông báo (gọi hàm `suspend` giữa danh sách tham số của hàm Objective-C). Rule `platform.md` thêm mục Kotlin/Native, `tools/check-rules.sh` thêm check (53 rule). Đã chạy trên simulator: onboarding, đặt nhắc, chạm thông báo mở đúng màn, chọn và cắt ảnh, tiếng mõ. Chi tiết: `plans/build-log.md` dòng "M-iOS chạy thử".

## 08/12/2026

### M-iOS bước 3 (máy văn phòng): ảnh người đã khuất trên iOS

- `core:platform` `iosMain`: `IosPortraitManager` (chọn ảnh, kể cả HEIC, cắt, xoay, lưu, thùng rác); 4.10, 4.11 và xoá / khôi phục giỗ dựng được trên iOS. Chưa thử trên simulator. Chi tiết: `plans/build-log.md` dòng "M-iOS-3".

### M-iOS bước 2 (máy văn phòng): nhắc, chuông, chạm thông báo trên iOS

- `core:platform` `iosMain`: `IosReminderManager`, `IosBellManager`, `IosNotifications`; `shared` `iosMain`: `IosEntryPoints` (delegate thông báo, đặt lại lịch khi mở app, chạm thông báo mở đúng màn). 10.3, 10.4 dựng được trên iOS; onboarding đặt lại nhắc trên iOS. Chưa thử trên simulator. Chi tiết: `plans/build-log.md` dòng "M-iOS-2", shared-platform quyết định 18.

### M-iOS bước 1 (máy văn phòng): giữ sáng màn hình, tiếng pháp khí, tệp sao lưu trên iOS

- `core:platform` `iosMain`: `IosScreenAwakeManager`, `IosSoundManager` (9 tiếng tạm chép sang `iosMain/composeResources`), `IosFileTransferManager`; nối Koin iOS. Chưa thử trên simulator. Chi tiết: `plans/build-log.md` dòng "M-iOS-1".

### M8 bước 2 (máy văn phòng): rà toàn app Android

- Chạy các tab và màn sâu trên AVD `hoadang`, process death khôi phục đúng màn; skill perf và ANR không có phát hiện cần sửa. Xoá `TemporaryScreen` (`core:ui`) không còn dùng. Danh sách chỗ còn giữ chỗ và việc để tới lúc phát hành (R8, chính sách Play): `plans/build-log.md` dòng "M8-2". Hết M8.

### M8 bước 1 (máy văn phòng): widget Android, cài đặt widget

- `androidApp`: 4 widget Glance (Ngày nhỏ, Ngày ngang, Tháng, Đếm ngược), tự cập nhật lúc 0:00, chạm mở đúng màn. `feature:settings`: 11.1 Widget (nền, độ mờ, màu chữ, cỡ chữ, dòng thứ hai, dòng sự kiện, mốc đếm ngược, xem trước). Event `app_open`, `notification_open`, `widget_tap`, `widget_added` / `widget_removed`. Chi tiết: `plans/build-log.md` dòng "M8-1".

### M7 bước 7-11 (máy văn phòng): lần đầu mở app

- `feature:onboarding`: 1.2 Chào, 1.3 Cỡ chữ, 1.4 Điều quan tâm, 1.5 Bật nhắc (thông báo mẫu theo mùng 1 / rằm kế tiếp), 1.6 Thêm widget; `shared`: `OnboardingNavDisplay` với back stack riêng. Hết M7. Chi tiết: `plans/build-log.md` dòng "M7-11".

### M7 bước 7-10c (máy văn phòng): tín chủ, sao lưu, nội dung, giới thiệu

- `feature:settings`: 10.5 Thông tin tín chủ (câu xem trước lấy từ văn khấn mùng 1), 10.6 Sao lưu và khôi phục + 10.7 sheet xác nhận, 10.8 Nội dung, 10.9 Giới thiệu (giấy phép mã nguồn mở). `core:designsystem`: `AppMarkedText`. Đường dẫn chính sách, email góp ý, mã App Store để trống trong `AppInfoManager`, điền trước bản phát hành. Chi tiết: `plans/build-log.md` dòng "M7-10c".

### M7 bước 7-10b (máy văn phòng): thông báo, nhắc dịp lễ

- `feature:settings`: 10.3 Thông báo (mùng 1 và rằm, giờ hôm trước, thêm 6:00 sáng, dịp lễ, giỗ, chuông chánh niệm và khung giờ, thẻ đỏ khi quyền thông báo tắt). `feature:occasion`: 10.4 Nhắc dịp lễ (công tắc tất cả, từng dịp). Mỗi lần đổi lưu rồi đặt lại lịch nhắc / chuông. `core:designsystem`: `AppTimeSheet`; `AppValueRow` giữ mũi tên sát mép phải. Chi tiết: `plans/build-log.md` dòng "M7-10b".
- Sửa lỗi đọc cài đặt cũ ngay sau khi ghi (bật lại nhắc mùng 1 và rằm không đặt lại nhắc): `DataStoreManager.currentXxx()` đọc thẳng DataStore; rule `.claude/rules/data.md` và `tools/check-rules.sh` cập nhật.

### M7 bước 7-10a (máy văn phòng): cài đặt, hiển thị

- `feature:settings`: 10.1 Cài đặt, 10.2 Hiển thị; công tắc ẩn danh analytics; `AppInfoManager` cho số phiên bản. Commit `1084de0`. Chi tiết: `plans/build-log.md` dòng "M7-10a".

### Gói handoff 006: máy nhà → máy văn phòng

- Máy nhà làm từ lúc nhận gói 005 tới 08/12/2026: commit hai việc của gói 005, M4 nhóm 2 phần Android, M7 bước 7-1 … 7-9 (Lịch tháng, Dịp lễ, ngày giỗ và sự kiện, đọc kinh, văn khấn, tủ kinh, tab Tu tập, thiền). Mọi code đã commit, push (`origin/main` = `7ff6095`). Điểm dừng, lệnh kiểm cuối, việc cần làm khi nhận: `plans/resume.md`. Lịch sử chuyển: `HANDOFF.md` mục 8. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-12-01-12-08.md`.

## 07/12/2026

### M7 bước 7-9 (máy nhà): thiền, chuông chánh niệm

- `feature:meditation`: 9.1–9.3 cài buổi thiền, 9.4 chuẩn bị, 9.5–9.7 thiền với nhang cháy (khói, tro gãy rơi, than tắt khi hết giờ), tạm dừng, kết thúc sớm, 9.8 xong buổi, 9.9 chuông chánh niệm, 9.10 báo thức chính xác. `core:designsystem`: `AppIncense` theo vật lý motion-spec 13.3, `AppChipFace` kính chọn hiện dần. `shared`: chuyển ngày ↔ đêm crossfade 800 ms, hoa sen chìm. Chi tiết `plans/build-log.md` dòng "M7-9".

### M7 bước 7-6 (máy nhà): tủ kinh

- `feature:sutra`: 8.1 Tủ kinh (đang đọc dở, yêu thích, danh mục), 8.2 danh sách theo danh mục có tim, 8.3 trang bài kinh (nguồn bản dịch, các phần, Đọc / Đọc tiếp, chia sẻ), 8.4 tìm không dấu. `core:designsystem`: `AppSearchStub`, `AppLinkChip`, `AppSearchResultRow` dùng chung với văn khấn; `core:common`: `foldedMatchRanges`. Chi tiết `plans/build-log.md` dòng "M7-6".

## 05/12/2026

### M7 bước 7-5c (máy nhà): lời khấn

- `feature:prayer`: 5.8 lời khấn điền sẵn ngày âm, họ tên, địa chỉ, đổi ngày, yêu thích, chia sẻ, báo sai chữ; 5.9 thẻ nhắc thêm người khấn. `core:domain` / `core:data`: đọc thông tin người khấn qua Repository. Chi tiết `plans/build-log.md` dòng "M7-5c".

## 03/12/2026

### M7 bước 7-5b (máy nhà): thư viện văn khấn

- `feature:prayer`: 5.4 Văn khấn, 5.5–5.6 tìm không dấu, 5.7 nhóm có tim yêu thích. `core:domain`: bài đọc gần đây kèm thời điểm đọc. Chi tiết `plans/build-log.md` dòng "M7-5b".

### M7 bước 7-5a (máy nhà): màn đọc kinh

- `feature:prayer`: 6.1–6.7 đọc, đọc tiếp, cỡ chữ / nền / giãn dòng / giữ màn hình sáng, mục lục, chia sẻ, báo sai chữ. `core:domain`, `core:data`: cài đặt đọc. Chi tiết `plans/build-log.md` dòng "M7-5a".

### M7 bước 7-4b, 7-4c (máy nhà): ảnh người đã khuất, sự kiện riêng

- `feature:calendar`: 4.10–4.12 chọn, canh khung, gỡ ảnh; 4.8 thêm / sửa / xoá sự kiện. Luồng 4 xong. Chi tiết `plans/build-log.md` dòng "M7-4b + M7-4c".

### M7 bước 7-4a (máy nhà): form ngày giỗ

- `feature:calendar`: 4.4 thêm / sửa ngày giỗ, 4.5 chọn ngày âm hoặc dương, 4.6 nhắc trong form. `shared`: toast chung cho thông báo của màn vừa đóng. Chi tiết `plans/build-log.md` dòng "M7-4a".

### M7 bước 7-3 (máy nhà): ngày giỗ và sự kiện

- `feature:calendar`: 4.1–4.3 danh sách ngày giỗ và sự kiện (xoá có Hoàn tác), 4.7 trang ngày giỗ (văn khấn theo loại giỗ, sắm lễ, đổi nhắc 4.6), 4.9 xoá. `core:common` gom hàm tính tới nửa đêm của 5 ViewModel. Chi tiết `plans/build-log.md` dòng "M7-3".

## 02/12/2026

### M7 bước 7-8b (máy nhà): chuỗi hạt

- `feature:practice`: 7.7–7.11 chuỗi hạt (đếm chạm / vuốt, tròn chuỗi, tạm dừng và mở lại, cài đặt, câu niệm). `core:content` thêm tệp tuỳ chọn `phrases.json` (chữ mẫu). Chi tiết `plans/build-log.md` dòng "M7-8b".

### M7 bước 7-8a (máy nhà): Tu tập, gõ mõ

- `feature:practice`: 7.1 Tu tập, 7.2–7.6 gõ mõ / thỉnh chuông / gõ khánh (đếm, tự gõ, chọn tiếng, mục tiêu). `core:domain` thêm cài đặt tu tập qua domain. Chi tiết `plans/build-log.md` dòng "M7-8a".

### M7 bước 7-2 (máy nhà): chọn tháng năm, đổi ngày, ngày lễ

- `feature:calendar`: sheet 3.3 chọn tháng, năm; màn 3.4–3.6 đổi ngày dương ⇄ âm (tháng nhuận, ngày âm không có, tạo ngày giỗ / sự kiện từ kết quả); màn 3.7 ngày lễ trong 12 tháng tới. Luồng 3 xong phần Android. Chi tiết `plans/build-log.md` dòng "M7-2".

### M7 bước 7-1, 7-7 (máy nhà): Lịch tháng, Dịp lễ

- `feature:calendar`: màn 3.1 Lịch tháng và 3.2 ngày có giỗ (lưới tháng âm dương có dấu, vuốt đổi tháng, thẻ tóm tắt ngày, thẻ giỗ / sự kiện của ngày, thẻ việc gần nhất). `feature:occasion`: 5.1 Dịp lễ (14 ngày tới, cả năm), 5.2 / 5.3 trang dịp lễ (sắm lễ mặn / chay đánh dấu tới hết ngày lễ, bài khấn, lưu ý, nhắc dịp này, chia sẻ).
- `core:domain`: `ToggleOccasionReminderUseCase`, `GetPrayersByIdsUseCase`, `ObserveDayAnniversariesUseCase`. Kiro mất CLI giữa chừng nên Claude tự viết phần lớn. Chi tiết `plans/build-log.md` dòng "M7-1 + M7-7".

### M4 nhóm 2 (máy nhà): spike Android, Manager giữ màn sáng, sao lưu tệp, âm thanh

- Spike trên AVD (`plans/spike-m4-android.md`): chuông khi màn tắt phát bằng âm thanh của kênh thông báo; khai `USE_EXACT_ALARM` + `SCHEDULE_EXACT_ALARM` (Khang duyệt; khai ở bước `BellManager`); widget đổi ngày lúc 0:00 bằng báo thức chính xác.
- `ScreenAwakeManager`, `FileTransferManager` (SAF), `SoundManager` (`SoundPool`, 9 tiếng tạm tổng hợp) `BellManager` (chuông chánh niệm, chuông buổi thiền bằng báo thức chính xác + kênh thông báo, nút "Tắt hôm nay") `PortraitManager` (chọn, nạp, cắt, lưu ảnh người đã khuất; trả `ImageBitmap`, `core:platform` thêm `compose-ui`) và `WidgetManager` (ảnh chụp dữ liệu, yêu cầu widget vẽ lại; widget Glance để M8) trên Android, xong M4 nhóm 2 phần Android; khai `USE_EXACT_ALARM`, `SCHEDULE_EXACT_ALARM`; bản iOS lùi sang M-iOS, không bỏ (danh sách nợ trong `plans/resume.md`). Chi tiết: `plans/build-log.md` dòng "M4 nhóm 2, bước 1" … "bước 6".

## 01/12/2026

### Gói handoff 005: máy văn phòng → máy nhà

- Máy văn phòng làm từ lúc nhận gói 004 tới 01/12/2026: đổi kiến trúc theo review và effect của ViewModel qua Channel (hai mục dưới). Cả hai chưa commit; `HEAD` = `origin/main` = `33b1459`. Điểm dừng, lệnh kiểm cuối, việc cần làm khi nhận (nhất là tách commit): `plans/resume.md`. Lịch sử chuyển: `HANDOFF.md` mục 8. Ghi chú phiên: `context/notes/may-van-phong-2026-12-01.md`.

### Effect của ViewModel qua Channel (máy văn phòng, chưa commit)

- Effect (điều hướng, toast, xin quyền…) phát lúc màn chưa nhận, như khi app đang ở nền, giờ được giữ lại tới khi màn nhận, không mất. Mỗi màn nhận effect bằng một bộ collect duy nhất, xử lý lần lượt; một effect lỗi không làm dừng các effect sau (`plans/build-log.md`, dòng "Effect qua Channel").

### Đổi kiến trúc theo review (máy văn phòng, chưa commit)

- Âm lịch thành package `calendar` của `core:domain` (bỏ module `core:calendar`). Cài đặt mà màn dùng đi qua Repository + UseCase của domain; feature không còn phụ thuộc `core:datastore`. Bộ chọn ngày âm lịch lấy lưới qua UseCase, có bộ đệm. Sửa màn Hôm nay crash trên iOS (thiếu `SystemSettingsManager`). Thêm test đồ thị Koin cho Android và iOS. Chi tiết: `plans/architecture-review-2026-12-01.md`, `plans/build-log.md` dòng "Đổi kiến trúc theo review 01/12".

### Gói handoff 004: máy nhà → máy văn phòng

- Máy nhà làm từ lúc nhận gói 003 (tối 30/11) tới 01/12/2026: commit phần làm ở máy văn phòng (việc A), bộ hoa sen mới trong app và màn chờ (việc B), chữ vòng giờ đạt tương phản (bản vẽ, canvas bản 13), kiểm làm mờ trên Android (việc C), M6-5 (M6 xong), bước shared element SE-1 … SE-4. Mọi việc đã commit, push (`origin/main` = `33b1459`); chi tiết từng việc ở `plans/build-log.md`.
- Điểm dừng, lệnh kiểm cuối và việc cần làm khi nhận (nhất là kiểm iOS): `plans/resume.md`. Lịch sử chuyển: `HANDOFF.md` mục 8. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-11-30-12-01.md`.

### Shared element, bước 4: sheet làm mờ nền, vuốt lưới tháng (máy nhà)

- Sheet (chọn ngày, chia sẻ) giờ vẽ trong cùng cửa sổ: nền phía sau mờ qua kính như bản vẽ, sheet phủ cả thanh tab; kéo theo tay để đóng, chạm lớp tối hay Back cũng đóng. Lưới tháng ở sheet chọn ngày vuốt ngang được để sang tháng trước / sau. Bước shared element xong cả 4 (`plans/build-log.md`, dòng "SE-4").

### Shared element, bước 3: hai hoa sen trôi giữa các màn (máy nhà)

- Hai hoa sen nền giờ là một nền chung: đổi màn, đổi tab hay vuốt back thì hoa trôi từ chỗ của màn cũ sang chỗ của màn mới, nền liền giữa hai màn. Màn tạm dùng chỗ mặc định của bản vẽ. Màn cũ tối nhẹ khi màn mới trượt lên (`plans/build-log.md`, dòng "SE-3").

### Shared element, bước 2: tờ lịch bay sang Chi tiết ngày (máy nhà)

- Bấm "Chi tiết ngày" thì tờ lịch co lại thành thẻ đầu của màn Chi tiết ngày; quay lại thì thẻ nở lại thành tờ lịch. Sửa lỗi ngày của màn Chi tiết ngày không được ghi vào trạng thái (`plans/build-log.md`, dòng "SE-2").

## 30/11/2026

### Shared element, bước 1: chuyển màn (máy nhà)

- Mở màn mới trượt vào từ phải, màn cũ lùi lại; quay lại trượt ra phải; vuốt back Android thu nhỏ theo tay; tắt / giảm hiệu ứng động thì chỉ mờ dần hoặc không hoạt ảnh. Màn chờ sang Hôm nay mờ chéo. Còn 3 bước: tờ lịch bay sang Chi tiết ngày, hai hoa sen trôi, sheet làm mờ nền (`plans/build-log.md`, dòng "SE-1").

### M6-5: thẻ nhắc trên màn Hôm nay (máy nhà)

- Chưa cho thông báo thì màn Hôm nay hiện thẻ "Nhắc mùng 1, rằm đang tắt": "Bật nhắc" hỏi quyền, hoặc mở cài đặt thông báo khi máy không cho hỏi lại; "Ẩn" ẩn 30 ngày. Xong M6 (`plans/build-log.md`, dòng "M6-5").

### Bộ hoa sen mới (app, máy nhà)

- App dùng bộ hoa sen mới: hai hoa đủ màu sau kính (sen hồng đỏ, súng xanh), logo và icon app, màn splash Android, icon thông báo là đèn hoa sen; vòng giờ hoàng đạo vẽ thành một bông sen liền. Màn chờ đợi trình tự chạy xong rồi đứng thêm 500 ms mới sang màn sau. Chữ giờ hoàng đạo trắng, gân cánh dừng trước dải chữ: đạt tương phản ở cả hai giao diện; bản vẽ, ảnh màn, user flow, icon PNG, canvas (bản 13, tài khoản nhà) đã đồng bộ (`plans/build-log.md`, dòng "Bộ hoa sen mới (app)", "Chữ vòng giờ đạt tương phản").

### Gói handoff 003: máy văn phòng → máy nhà

- Ở máy văn phòng sau gói 002 (chưa commit, Khang commit ở nhà): chạy thử iOS sớm, một font Archivo, hai thanh kính tràn viền, mọi kính 0,4 có làm mờ, rule đồng bộ design, bộ hoa sen mới (bản vẽ xong, app chưa làm). Điểm dừng: `plans/resume.md`; việc làm app của bộ hoa sen: `plans/lotus-redesign.md`; ghi chú phiên: `context/notes/may-van-phong-2026-11-30.md`.

### Bộ hoa sen mới (bản vẽ, máy văn phòng)

- Hoa sen sau kính vẽ lại chân thực, đủ màu: sen hồng đỏ (dương lịch), súng xanh (âm lịch); logo, icon app dùng đèn hoa sen mới; vòng giờ hoàng đạo thành một bông sen liền có nhị và gương sen. Bản vẽ, ảnh màn, spec, canvas bản 12 đã đổi; app chưa đổi (`plans/lotus-redesign.md`; `plans/build-log.md`, dòng "Bộ hoa sen mới (bản vẽ)").

### Máy văn phòng sau khi nhận gói 002

- Chạy thử iOS sớm: dự án Xcode `iosApp/` và bản iOS của 4 Manager (rung, mức chuyển động, quyền thông báo, chia sẻ); app chạy trên simulator iPhone 18 Pro (iOS 27.2). "Lưu ảnh" trên iOS chờ M-iOS (`plans/build-log.md`, dòng "iOS sớm").
- Một font Archivo cho toàn app (Khang duyệt): Archivo 400–700 cho chữ, Archivo ExtraCondensed 800 cho số; gỡ Spectral, Anton (`plans/build-log.md`, dòng "Một font Archivo"; `tools/fonts/README.md`).
- Thanh trên và thanh tab thành hai dải kính tràn viền cùng chất liệu (kính 0,4, làm mờ 20); nội dung cuộn xuống dưới cả hai thanh và bị làm mờ (`plans/build-log.md`, dòng "Thanh tab nổi, làm mờ" và "Thanh trên, thanh tab cùng kính"; shared-architecture quyết định 6).
- Bản vẽ, ảnh màn, user flow, spec tự trích và canvas (bản 10, cùng link) đồng bộ với font Archivo và hai thanh kính mới; rule mới: sửa design thì sửa đồng bộ mọi nơi (`CLAUDE.md`; `plans/build-log.md`, dòng "Đồng bộ bản vẽ, canvas bản 10").
- Mọi tấm kính (thẻ, hàng, nút, ô nhập) cùng chất liệu với hai thanh: kính 0,4 có làm mờ lớp nền phía sau; sheet, toast, trang đọc giữ độ đục riêng (`plans/build-log.md`, dòng "Mọi kính 0,4 có làm mờ").
- Test iOS lần đầu trên simulator: 376 test đạt (`plans/resume.md`).

### Gói handoff 002: máy nhà → máy văn phòng

- Máy nhà làm từ 28/11 tới 30/11/2026: review M2a, M2c-1; M2b, M3a, M3b, M2c-2 … M2c-4, rà lại perf / ANR, M3c, M5, M4 nhóm 1, M6-1 … M6-4. Mọi mốc đã commit, push (`origin/main` = `33b40c2`); chi tiết từng mốc ở `plans/build-log.md`.
- Điểm dừng, lệnh kiểm cuối và việc cần làm khi nhận: `plans/resume.md`. Lịch sử chuyển: `HANDOFF.md` mục 8. Ghi chú phiên máy nhà: `context/notes/may-nha-2026-11-28-30.md`.

### M6-4: chia sẻ tờ lịch, câu mỗi ngày 2.6, 2.7 (máy nhà)

- Nút chia sẻ ở Hôm nay, thẻ "Câu mỗi ngày" và Chi tiết ngày mở sheet có ảnh xem trước: "Chia sẻ" gửi ảnh 1080×1350 kèm chữ qua bảng chia sẻ của máy, "Lưu ảnh" lưu vào thư mục ảnh "Hoa Đăng", có toast báo kết quả; gửi `share_day` (`plans/build-log.md`, dòng "M6-4"; quyết định flow-02 mục 24–28).
- Design system thêm `AppShareSheet`, `AppShareCard`, `AppToastState` và hàm đổi ảnh sang PNG cho Android, iOS.

### M6-3: chi tiết ngày 2.5 (máy nhà)

- Màn "Chi tiết ngày" thật: ngày dương, âm, can chi ngày / tháng / năm, tiết khí, giờ hoàng đạo kèm khung giờ và giờ đang tới, nút "Văn khấn mùng 1 / rằm" (kể cả khi trùng dịp lễ), "Tạo sự kiện ngày này"; khối lịch vạn sự chưa có quy tắc thì ẩn; gửi `day_view` nguồn `detail` (`plans/build-log.md`, dòng "M6-3"; quyết định flow-02 mục 20–23).

### M6-2: chọn ngày 2.4 (máy nhà)

- Chạm số ngày trên tờ lịch mở sheet "Chọn ngày": theo dương lịch hoặc âm lịch (có tháng nhuận), nút tháng trước / sau tắt ở biên 1900 / 2100, "Hôm nay", "Xem ngày này" đổi tờ lịch bằng mờ chéo; gửi `day_view` nguồn `picker` (`plans/build-log.md`, dòng "M6-2"; quyết định flow-02 mục 15–19).

### M6-1: màn Hôm nay 2.1–2.3 (máy nhà)

- Màn Hôm nay thật: tờ lịch của ngày đang xem (vuốt xé tờ để đổi ngày, nút Hôm qua / Ngày mai, chip "Hôm nay"), "Sắp tới" tối đa 3 thẻ, "Tu tập hôm nay", "Câu mỗi ngày", khối "Ngày này" khi xem ngày khác; tự sang ngày mới lúc 0:00 và đổi giờ đang tới mỗi mốc giờ; chạm lại tab Hôm nay thì cuộn lên đầu (`plans/build-log.md`, dòng "M6-1").
- Gửi sự kiện `day_view`. Quyết định mới ở flow-02 mục "Quyết định của luồng" 5–14.

### M4 nhóm 1: Manager Android (máy nhà)

- Nhắc mùng 1, rằm, dịp lễ, giỗ, sự kiện chạy thật trên Android: đặt khi mở app, đặt lại sau khi khởi động máy, đổi giờ, đổi múi giờ, cho quyền thông báo; chữ theo bảng 11.4; 3 kênh tắt riêng được; nút "Tụng kinh"; chạm thông báo mở đúng màn kể cả khi app đang mở (`plans/build-log.md`, dòng "M4 nhóm 1").
- Rung theo 5 token, mức chuyển động theo cài đặt máy, trạng thái quyền thông báo, mở cài đặt / email / URL, chia sẻ và lưu ảnh.
- Quyền mới (Khang duyệt): `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`; FileProvider để chia sẻ ảnh. `MotionLevel` chuyển sang `core:common`; `core:platform` đọc chuỗi bằng Compose resources.

### M5: khung app `shared` (máy nhà)

- App chạy được trên Android: màn chờ 1.1 (hoạt ảnh vào theo motion-spec), lần đầu vào onboarding tạm, các lần sau vào thẳng Hôm nay; thanh tab 4 mục cho 6 tab, màn chi tiết che thanh tab, Back đúng bảng shared-architecture mục 2.2; mở từ thông báo / widget qua `LaunchTarget`; giữ được back stack khi Android tắt tiến trình (`plans/build-log.md`, dòng "M5").
- Koin nối đủ: Room, DataStore, gói nội dung, 13 Repository, 47 UseCase; kiểm trên AVD bằng test dựng đồ thị thật.
- 39 màn tạm có sẵn chữ ký cuối, để làn feature (M6, M7) chỉ sửa trong module của mình.

### M3c: `core:data` (máy nhà)

- 13 Repository Impl, mapper (T2), bộ đệm lịch 24 tháng (T15), chỉ mục tìm kiếm dựng lại khi gói nội dung đổi bản, sao lưu `.zip` gồm `backup.json` và ảnh (T14 trên AVD `hoadang`), Koin module cho 4 module dữ liệu (`plans/build-log.md`, dòng "M3c").
- Thư viện: `koin-core` cho `core:data`, `core:database`, `core:datastore`, `core:content`; `okio`, kotlinx-serialization cho `core:data` (Khang duyệt). Zip không nén tự viết, không thêm thư viện.
- `check-rules.sh`: check `internal` của composable không còn bắt nhầm hàm mở rộng của mapper.

## 29/11/2026

### Rà perf, ANR từ M1 tới M2c-4 (máy nhà, Khang duyệt)

- Skill perf ra 10 chỗ, đã sửa: thanh trượt đọc giá trị ở pha dựng giao diện, màu hoạt ảnh đọc ở pha dựng (thanh tab, hàng thu gọn, ô nhập), cấp phát mỗi khung trong lambda vẽ, effect rung dùng `DisposableEffect` rỗng, font không key làm iOS kẹt font mặc định, node thừa ở lưới tháng (`plans/build-log.md`, dòng "Rà lại hai skill review").
- Skill ANR không ra phát hiện; ghi lưu ý dispatcher cho M3c.

### Quy trình review: perf, ANR bắt buộc khi diff đụng

- Từ M1 tới M2c-4 chưa mốc nào gọi skill `jetpack-compose-performance` hay `anr-audit-and-fix`: chỗ thì soát tay theo rule, chỗ thì tự phán "không I/O", mà vẫn ghi vào build-log như đã review. `CLAUDE.md` đổi "tuỳ chọn" thành bắt buộc khi diff đụng, phải gọi đúng skill; build-log ghi rõ đã chạy, nợ, hay không áp; `check-rules.sh` thêm một check. Các mốc cũ ghi là nợ, chờ Khang duyệt rà lại.

### M2c-4: vật lý của `core:designsystem` (máy nhà)

- Dao động tắt dần (mõ nảy, gõ dồn cộng xung), con lắc (tua, chuông), khói nhang (tối đa 48 hạt, cùng hạt giống ra cùng khói), lò xo hạt (hạt trễ theo nhau tối đa 40 ms), vòng khung hình tự dừng khi vật đứng yên; test D5, D6, D7 (`plans/build-log.md`, dòng "M2c-4").

### M2c-3: component ghép của `core:designsystem` (máy nhà)

- 13 component ghép dùng ở ≥ 2 màn: tờ lịch, lưới tháng (kèm chú thích dấu), thẻ ngày giỗ, thẻ treo, sheet chọn ngày, sheet ngày âm, sheet nhắc, trang đọc, sheet cài đặt đọc, sheet báo sai chữ, sheet "Thêm", hướng dẫn thêm widget, sheet tiếng chuông (`plans/build-log.md`, dòng "M2c-3").
- Sửa component của M2c-2: nút tắt không còn tách chữ khỏi nút khi đọc màn hình; nút Bớt / Thêm giữ để lặp; bánh xe giờ có bước phút; triện, vòng giờ, số ngày lớn thu vừa khung ở chữ 200%.

### M2c-2: component đơn của `core:designsystem` (máy nhà)

- 37 component dùng chung (kính, nút, thanh trên, thanh tab, sheet, toast, hàng chọn, công tắc, ô nhập, bánh xe ngày / giờ, triện, thẻ ngày, vòng giờ, khung ảnh, logo, Lottie), mỗi cái có preview sáng, tối, chữ 200% và test UI (`plans/build-log.md`, dòng "M2c-2").
- Rung đi qua `Theme(onHaptic)` với `HapticToken` ở `core:common` (Khang chọn); màu kính theo vai trò sáng / tối lấy từ bản vẽ.
- Sửa lỗi APK không có font, chuỗi, gói nội dung: bật `androidResources` cho module Compose và `core:content`.

### M3b: `core:database`, `core:datastore`, `core:content` (máy nhà)

- Room 3 (6 bảng, FTS5, schema bản 1, test T3 trên AVD `hoadang`), `DataStoreManager` với 7 cụm Prefs (T1), gói nội dung JSON đọc qua Compose resources, kiểm gói tải về bằng SHA-256 (T13), gói mẫu cho dev (`plans/build-log.md`, dòng "M3b").
- Thư viện mới: Room 3, KSP, sqlite-bundled, DataStore, kotlinx-serialization ở các module dữ liệu; `room3-testing`; okio 3.18.2 (Khang duyệt). Rule `architecture.md`, `data.md`, tech-design mục 2, 8.3, shared-data mục 3, 5, 10 cập nhật theo.

### M3a: `core:domain` (máy nhà)

- Model, interface Repository, port hạ tầng; hàm thuần ngày giỗ, dịp lễ, lập lịch nhắc, chuông; kiểm hợp lệ; 47 UseCase; 135 test (`plans/build-log.md`, dòng "M3a").
- Rule `architecture.md`: domain có `XxxSettingsRepository` chỉ đọc và port do domain khai (Khang chốt); spec `shared-data.md` mục 2, 6, 10 và F05 sửa theo.
- `CLAUDE.md`: code giao được thì giao Kiro; lời commit tiếng Anh, một dòng.

## 28/11/2026

### Máy nhà: commit theo mốc, push GitHub

- 7 commit nối sau "Initial commit" của `main`: tài liệu M0, khung M1, M2a, M2c-1, M2b, tài liệu chuyển máy, luật giao Kiro (`plans/build-log.md`, dòng "Commit theo mốc").
- Không commit dòng Android Studio thêm vào `gradle.properties` (`plans/resume.md` mục "Kiểm ở máy nhà").

### M2b: `core:calendar` (máy nhà)

- Âm lịch Hồ Ngọc Đức UTC+7, can chi, tiết khí, giờ hoàng đạo; tên tiếng Việt ở `CalendarNames.kt`.
- Test so mọi ngày 1900–2100 với fixture, trừ 31 tháng lệch đã liệt kê (`docs/spec/shared-calendar.md` mục 7); sửa lỗi "ngày 0" của bản tham chiếu (mục 8).
- Rule `calendar.md` đổi "pass 100%" thành "khớp trừ danh sách lệch" (Khang duyệt).

### Máy nhà: nhận gói 001, review M2a, M2c-1

- Nhận gói 001 hai bản: 17:05, rồi bản lọc 17:48. Code hai bản giống nhau; chỗ lệch của máy nhà ở `plans/resume.md` mục "Kiểm ở máy nhà".
- M2a đã review, đã `git add`: sửa 10 phát hiện của `/code-review` (`plans/build-log.md`, dòng "M2a review").
- M2c-1 đã review, đã `git add`: sửa 10 phát hiện (`build-log.md`, dòng "M2c-1 review"):
  - test D3 viết lại thành UI test bấm vào node thật;
  - trả lại `fontScaleFactor` của `Theme`;
  - `AppModifiers` viết lại bằng `Modifier.Node`.
- `tools/check-rules.sh`: thu hẹp 2 grep (khoá hoặc chia `fontScale`; bỏ thư mục test khỏi check tiền tố `App`).

### Chuyển máy: gói 001 (máy văn phòng → máy nhà)

- Thêm `HANDOFF.md` (quy tắc zip qua lại), `plans/resume.md` (điểm dừng), `CHANGELOG.md`.
- Thêm `tools/handoff/pack.sh`, `unpack.sh`:
  - kiểm `MANIFEST.sha256`;
  - đổi tên thư mục cũ thành `*.bak-<giờ>`, không ghi đè;
  - chặn gói có khoá bí mật hoặc chữ thuộc công việc ở công ty.
- Gói chỉ mang phần của Hoa Đăng: không transcript phiên Claude; bản chép skill, memory, `CLAUDE.md` chung đã bỏ phần công ty; pipeline bản vẽ chỉ mang 3 script.

### M2: nền `core:*` (tạm dừng)

- M2a, Kiro làm, **chưa review**:
  - `core:common`: `CoroutineExt`, `Tag`, `Analytics`, `VnFormat`, `VnText`;
  - `core:ui`: `BaseViewModel`, `LaunchedWithLifecycleEffect`, `AppTagProvider`, `NavExt`;
  - `core:navigation`: `AppDestination`, `AppSavedStateConfiguration`.
- M2c-1, Kiro làm, **chưa review**: theme sáng / tối, `AppTypography` qua `LocalAppTypography`, `AppMotion`, `AppModifiers` của `core:designsystem`. Test D3 phải viết lại thành UI test (`resume.md`).
- Đã review: 8 font Anton, Archivo, Spectral (giấy phép OFL, `tools/fonts/`); 103 icon vector, gồm 61 icon Phosphor (MIT, `tools/icons/`) và 42 icon riêng `ic_hd_*`.
- Âm lịch: chốt thuật toán Hồ Ngọc Đức UTC+7 kèm danh sách ngoại lệ.
  - Bảng tính sẵn của tác giả lệch thuật toán 31 / 2486 tháng.
  - Thêm `tools/calendar/`: fixture 1900–2100, `gen_fixture.py`, `crosscheck.py`.
  - Code `core:calendar` chưa làm (M2b).
- `VnFormat` tách theo module để tránh vòng phụ thuộc (`docs/spec/README.md` quyết định 20).

### M1: khung dự án (đã review)

- Repo `~/Documents/HoaDang`: 22 module Gradle, 4 convention plugin ở `build-logic`, `androidApp` chạy trên AVD `hoadang`, `shared` (`App()`, `MainViewController`).
- Package gốc `com.decoutkhanqindev.hoadang`.
- Spike công cụ ([`plans/spike-m1-tooling.md`](plans/spike-m1-tooling.md)):
  - render preview qua `androidApp`;
  - Robolectric SDK 36, JVM chạy test Java 21;
  - compile Kotlin cho iOS chạy được khi chưa có Xcode.

### M0: chốt kế hoạch

- Duyệt `plans/build-plan.md`:
  - mốc M0–M8 và M-iOS, hai làn song song theo module;
  - Android trước, iOS viết code trước, build khi có Mac có Xcode;
  - Claude lập kế hoạch và review, Kiro viết code.
- Chốt 10 câu (build-plan mục 10), sửa 7 chỗ lệch giữa các spec (build-plan mục 9, tech-design mục 18).

### Đặc tả bàn giao, kiểm thử, rule UI

- 12 đặc tả luồng (`docs/spec/flow-*.md`, 94 màn), 6 spec dùng chung (`docs/spec/shared-*.md`), spec tính năng F01–F12, F28, P6-3 (`docs/features/`).
- `docs/spec/test-plan.md`: lớp kiểm của từng ca, review cuối, cách test iOS; `docs/spec/skills-kmp-cmp.md`: skill Android nào dùng được cho KMP / CMP.
- Rule UI theo skill `jetpack-compose-performance`:
  - bỏ `@Immutable` / `ImmutableList`;
  - `LazyColumn` chỉ cho danh sách dài;
  - bảng review trong `CLAUDE.md`, thêm check vào `tools/check-rules.sh`.

### Thiết kế UI

- Chốt tên app "Hoa Đăng".
- Vẽ toàn app theo theme đã chốt ngày 27/11: 94 màn theo 12 luồng, 8 màn giao diện tối; icon `ic_hd_*`; `docs/design/motion-spec.md`.
- Canvas Design bản 9 (`CANVAS_LINK.txt`); ảnh màn `docs/design/screens/`; `docs/design/flow.json`, `docs/design/user-flow.md`.
- Khang duyệt thư viện Haze (kính mờ) và Compottie (Lottie).

## 27/11/2026

- Nghiên cứu app tâm linh, Phật giáo, lễ Việt trên store Việt Nam và cách kiếm tiền (IAA, IAP, Hybrid): `docs/research/`; bản gốc các báo cáo ở `~/Documents/hoadang-context/research-original/`.
- PRD 0.1 (`docs/prd.md`), tech-design 0.1 (`docs/tech-design.md`).
- Bộ khởi tạo theo repo Aodamn: `CLAUDE.md`, 11 rule ở `.claude/rules/`.
- Bản vẽ thử:
  - user flow bản 1: 82 màn, 11 luồng;
  - bỏ bản men ngọc (`docs/design/man-mau-men-ngoc.png`), chốt theme "Lịch bloc xanh đỏ" với font Anton, Spectral, Archivo;
  - chuyển toàn bộ sang kính mờ; hai đĩa màu sau kính thành hai hoa sen, đỏ cho dương lịch, xanh cho âm lịch (bản đĩa tròn cũ: `docs/design/man-mau-dia-tron.png`);
  - 6 màn mẫu: `docs/design/man-mau.png`.
