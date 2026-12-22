# Quy tắc giỗ và lịch vạn sự (PRD mục 9.4)

Khang bảo làm 22/12/2026, giao Claude tự chọn nội dung (như các đợt nội dung trước). Tài liệu này ghi quy tắc đã chốt, nguồn và chỗ các nguồn khác nhau.

## 1. Quy tắc giỗ

Code đã có từ M3 (`core/domain/.../anniversary/Anniversaries.kt`, dữ liệu `anniversary_rules.json`). Đợt này chỉ tìm nguồn để chốt; quy tắc giữ nguyên, không sửa code.

| Quy tắc | App làm | Nguồn |
|---|---|---|
| Giỗ đầu, giỗ hết | Năm thứ 1 sau năm mất là giỗ đầu (tiểu tường), năm thứ 2 là giỗ hết (đại tường), từ năm thứ 3 là giỗ thường; giữ ngày, tháng âm của ngày mất | *Việt Nam phong tục* (Phan Kế Bính, 1915): giỗ đầu là tiểu tường sau một năm, giỗ hết là đại tường sau hai năm ([Wikisource: Việt Nam phong tục, IX. Tang ma](https://vi.wikisource.org/wiki/Vi%E1%BB%87t_Nam_phong_t%E1%BB%A5c/I.9)) |
| Mất trong tháng nhuận | Giỗ vào tháng chính cùng số (mất tháng 6 nhuận thì giỗ tháng 6) | Báo Giác Ngộ: ngày giỗ chọn tháng chính, vì tháng nhuận là tháng dư ([Phật giáo: Mất vào tháng nhuận cúng giỗ tháng nào?](https://phatgiao.org.vn/mat-vao-thang-nhuan-cung-gio-thang-nao-d89269.html), 18/12/2024) |
| Năm giỗ có hai tháng cùng số | Giỗ vào tháng đầu (tháng chính), không vào tháng nhuận | Báo Giác Ngộ: năm nhuận hai tháng Sáu thì giỗ thường niên vào tháng Sáu đầu ([Phật giáo: Cúng tiểu tường và húy nhật vào năm nhuận](https://phatgiao.org.vn/cung-tieu-tuong-va-huy-nhat-vao-nam-nhuan-d94592.html), 27/07/2025); bài 18/12/2024 ở dòng trên cũng ghi giỗ vào tháng đầu tiên, không phải tháng nhuận |
| Mất ngày 30, năm giỗ tháng đó chỉ có 29 ngày | Giỗ ngày 29 (ngày cuối tháng) | Nguồn phụ (trang công cụ tính ngày giỗ, không phải sách lễ): [Lịch âm gia đình: Cách tính ngày giỗ](https://lichamgiadinh.com/vi/cung-gio/cach-tinh-ngay-gio/), [Cổ chay: Lịch âm](https://cochay.vn/lich-am) |

Chỗ các nguồn khác nhau:

- Giỗ đầu, giỗ hết khi giữa năm mất và năm giỗ có tháng nhuận: báo Giác Ngộ (ba bài hỏi đáp) tính tiểu tường đủ 12 tháng, đại tường đủ 24 tháng, nên lễ có thể sớm hơn một tháng; ví dụ cha mất tháng 3 năm 2022, năm 2023 nhuận tháng 2 thì tiểu tường vào tháng 2 nhuận ([Giác Ngộ: Cúng giỗ vào năm nhuận có hai tháng Hai](https://giacngo.vn/cung-gio-vao-nam-nhuan-co-hai-thang-hai-post66456.html), 12/04/2023). Trang Lịch âm gia đình (nguồn phụ) ghi sách Gia lễ cúng theo ngày giỗ, không kể tháng nhuận, và công cụ của trang giữ ngày, tháng âm. App hiện giữ ngày, tháng âm; xem mục 3, câu hỏi 1.
- Mất trong tháng nhuận, năm giỗ lại nhuận đúng tháng ấy: Giác Ngộ ghi giỗ vào tháng đầu, không phải tháng nhuận (bài 18/12/2024). Công cụ của trang Cổ chay có ô "Là tháng nhuận" cho nhà nào ghi rõ giỗ vào tháng nhuận, tức có nhà làm vậy. App theo Giác Ngộ.

## 2. Lịch vạn sự

Hiện `almanac.json` chỉ có giờ hoàng đạo; màn Chi tiết ngày (2.5) đã có sẵn chỗ cho nhãn hoàng đạo / trực, "Nên làm", "Nên tránh", "Sao tốt, sao xấu", "Tuổi xung với ngày" nhưng để trống (flow-02 quyết định 21).

### 2.1 Đối chiếu với app khác

PRD mục 9.4 bảo so với hai app Android [Lich Van Nien 2027](https://play.google.com/store/apps/details?id=com.vmb.lichvannien.new2018&hl=vi&gl=VN) và [Lịch Âm Dương 2026](https://play.google.com/store/apps/details?id=com.ctv.vn.lichviet&hl=vi&gl=VN). Hai app này không có bản web, máy ảo không có tài khoản Google để cài, nên chưa so được. Thay bằng ba trang lịch có dữ liệu từng ngày:

- Lịch Việt, công ty làm app "Lịch Vạn Niên 2026 Lịch Việt" trên App Store ([Lịch Việt: ngày 8/12/2026](https://lichviet.app/lich-van-nien/8-12-2026)): có thần trực ngày, hoàng đạo / hắc đạo, giờ hoàng đạo.
- [xemlicham.com: ngày 8/12/2026](https://www.xemlicham.com/am-lich/nam/2026/thang/12/ngay/8): có đủ thần, trực kèm nên / kiêng, sao Ngọc Hạp, tuổi kỵ, Nhị thập bát tú.
- [lichvannien365.com: ngày 8/12/2026](https://lichvannien365.com/xem-ngay-tot-xau-ngay-8-12-2026): có thần, trực kèm nên / kiêng, sao, tuổi khắc.

Ngày mẫu: 40 ngày (mùng 1, rằm, Tết, 4 ngày trong tháng 6 nhuận năm 2025, ngày trước và ngày giao của cả 12 tiết năm 2026, vài ngày thường) và thêm 60 ngày liền nhau (10/10–08/12/2026, đủ một vòng can chi). Kết quả của quy tắc chọn ở 2.2 so với từng trang:

| Mục | xemlicham | Lịch Việt | lichvannien365 |
|---|---|---|---|
| Thần trực ngày, hoàng đạo / hắc đạo | 100 / 100 ngày | 40 / 40 ngày (chỉ so 40 ngày mẫu) | Khớp 4 ngày xem tay |
| Trực | 100 / 100 ngày ("Thâu" và "Thu" là một trực) | Trang không có | Khớp 28 / 28 ngày |
| Nhị thập bát tú | 28 / 28 ngày | Trang không có | 27 / 28 ngày (11/11/2026 trang ghi "Hư", ngày trước sau đều theo vòng 28) |
| Tuổi xung | Tuổi đầu của trang luôn có trong kết quả của app (60 / 60 ngày); tuổi thứ hai khớp 24 / 60 ngày | Trang chỉ ghi con giáp hợp / không hợp | Trang ghi 2–4 tuổi, khác xemlicham |

Bảng 40 ngày mẫu (tên thần theo cách gọi chọn ở 2.2):

| Ngày | Âm lịch | Can chi | Thần (app) | xemlicham | Lịch Việt | Trực (app / xemlicham) | Tuổi xung (app) | xemlicham |
|---|---|---|---|---|---|---|---|---|
| 25/07/2025 | 1/6 nhuận/2025 | Ất Mùi | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Kiến / Kiến | Kỷ Sửu, Tân Sửu | Kỷ Sửu, Quý Sửu |
| 08/08/2025 | 15/6 nhuận/2025 | Kỷ Dậu | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Trừ / Trừ | Quý Mão, Ất Mão | Quý Mão, Ất Mão |
| 22/08/2025 | 29/6 nhuận/2025 | Quý Hợi | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Bình / Bình | Kỷ Tỵ, Đinh Tỵ | Đinh Tỵ, Ất Tỵ |
| 23/08/2025 | 1/7/2025 | Giáp Tý | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Định / Định | Canh Ngọ, Mậu Ngọ | Mậu Ngọ, Nhâm Ngọ |
| 04/01/2026 | 16/11/2025 | Mậu Dần | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Mãn / Mãn | Giáp Thân, Nhâm Thân | Nhâm Thân, Giáp Thân |
| 05/01/2026 | 17/11/2025 | Kỷ Mão | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Mãn / Mãn | Quý Dậu, Ất Dậu | Quý Dậu, Ất Dậu |
| 03/02/2026 | 16/12/2025 | Mậu Thân | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Nguy / Nguy | Giáp Dần, Nhâm Dần | Nhâm Dần, Giáp Dần |
| 04/02/2026 | 17/12/2025 | Kỷ Dậu | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Nguy / Nguy | Quý Mão, Ất Mão | Quý Mão, Ất Mão |
| 17/02/2026 | 1/1/2026 | Nhâm Tuất | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Thành / Thành | Bính Thìn, Mậu Thìn | Bính Thìn, Giáp Thìn |
| 03/03/2026 | 15/1/2026 | Bính Tý | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Khai / Khai | Canh Ngọ, Nhâm Ngọ | Canh Ngọ, Mậu Ngọ |
| 04/03/2026 | 16/1/2026 | Đinh Sửu | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Bế / Bế | Quý Mùi, Tân Mùi | Tân Mùi, Kỷ Mùi |
| 05/03/2026 | 17/1/2026 | Mậu Dần | Thiên Hình (hắc đạo) | Thiên Hình (hắc đạo) | Thiên Hình (hắc đạo) | Bế / Bế | Giáp Thân, Nhâm Thân | Nhâm Thân, Giáp Thân |
| 04/04/2026 | 17/2/2026 | Mậu Thân | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Chấp / Chấp | Giáp Dần, Nhâm Dần | Nhâm Dần, Giáp Dần |
| 05/04/2026 | 18/2/2026 | Kỷ Dậu | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Chấp / Chấp | Quý Mão, Ất Mão | Quý Mão, Ất Mão |
| 14/04/2026 | 27/2/2026 | Mậu Ngọ | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Mãn / Mãn | Giáp Tý, Nhâm Tý | Nhâm Tý, Giáp Tý |
| 04/05/2026 | 18/3/2026 | Mậu Dần | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Khai / Khai | Giáp Thân, Nhâm Thân | Nhâm Thân, Giáp Thân |
| 05/05/2026 | 19/3/2026 | Kỷ Mão | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Khai / Khai | Quý Dậu, Ất Dậu | Quý Dậu, Ất Dậu |
| 04/06/2026 | 19/4/2026 | Kỷ Dậu | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Định / Định | Quý Mão, Ất Mão | Quý Mão, Ất Mão |
| 05/06/2026 | 20/4/2026 | Canh Tuất | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Định / Định | Bính Thìn, Giáp Thìn | Giáp Thìn, Mậu Thìn |
| 19/06/2026 | 5/5/2026 | Giáp Tý | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Phá / Phá | Canh Ngọ, Mậu Ngọ | Mậu Ngọ, Nhâm Ngọ |
| 06/07/2026 | 22/5/2026 | Tân Tỵ | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Bế / Bế | Đinh Hợi, Ất Hợi | Ất Hợi, Kỷ Hợi |
| 07/07/2026 | 23/5/2026 | Nhâm Ngọ | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Tư Mệnh (hoàng đạo) | Bế / Bế | Bính Tý, Mậu Tý | Bính Tý, Canh Tý |
| 06/08/2026 | 24/6/2026 | Nhâm Tý | Thiên Hình (hắc đạo) | Thiên Hình (hắc đạo) | Thiên Hình (hắc đạo) | Chấp / Chấp | Bính Ngọ, Mậu Ngọ | Bính Ngọ, Canh Ngọ |
| 07/08/2026 | 25/6/2026 | Quý Sửu | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Chấp / Chấp | Kỷ Mùi, Đinh Mùi | Đinh Mùi, Tân Mùi |
| 27/08/2026 | 15/7/2026 | Quý Dậu | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Trừ / Trừ | Kỷ Mão, Đinh Mão | Đinh Mão, Tân Mão |
| 06/09/2026 | 25/7/2026 | Quý Mùi | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Ngọc Đường (hoàng đạo) | Bế / Bế | Kỷ Sửu, Đinh Sửu | Đinh Sửu, Tân Sửu |
| 07/09/2026 | 26/7/2026 | Giáp Thân | Thiên Lao (hắc đạo) | Thiên Lao (hắc đạo) | Thiên Lao (hắc đạo) | Bế / Bế | Canh Dần, Mậu Dần | Mậu Dần, Bính Dần |
| 30/09/2026 | 20/8/2026 | Đinh Mùi | Thiên Đức (hoàng đạo) | Kim Đường (hoàng đạo) | Thiên Đức (hoàng đạo) | Khai / Khai | Quý Sửu, Tân Sửu | Tân Sửu |
| 07/10/2026 | 27/8/2026 | Giáp Dần | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Chấp / Chấp | Canh Thân, Mậu Thân | Mậu Thân, Bính Thân |
| 08/10/2026 | 28/8/2026 | Ất Mão | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Minh Đường (hoàng đạo) | Chấp / Chấp | Kỷ Dậu, Tân Dậu | Kỷ Dậu, Đinh Dậu |
| 06/11/2026 | 28/9/2026 | Giáp Thân | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Khai / Khai | Canh Dần, Mậu Dần | Mậu Dần, Bính Dần |
| 07/11/2026 | 29/9/2026 | Ất Dậu | Thiên Đức (hoàng đạo) | Kim Đường (hoàng đạo) | Thiên Đức (hoàng đạo) | Khai / Khai | Kỷ Mão, Tân Mão | Kỷ Mão, Đinh Mão |
| 06/12/2026 | 28/10/2026 | Giáp Dần | Thiên Lao (hắc đạo) | Thiên Lao (hắc đạo) | Thiên Lao (hắc đạo) | Bình / Bình | Canh Thân, Mậu Thân | Mậu Thân, Bính Thân |
| 07/12/2026 | 29/10/2026 | Ất Mão | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Huyền Vũ (hắc đạo) | Bình / Bình | Kỷ Dậu, Tân Dậu | Kỷ Dậu, Đinh Dậu |
| 04/01/2027 | 27/11/2026 | Quý Mùi | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Câu Trận (hắc đạo) | Nguy / Nguy | Kỷ Sửu, Đinh Sửu | Đinh Sửu, Tân Sửu |
| 05/01/2027 | 28/11/2026 | Giáp Thân | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Thanh Long (hoàng đạo) | Nguy / Nguy | Canh Dần, Mậu Dần | Mậu Dần, Bính Dần |
| 03/02/2027 | 27/12/2026 | Quý Sửu | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Chu Tước (hắc đạo) | Kiến / Kiến | Kỷ Mùi, Đinh Mùi | Đinh Mùi, Tân Mùi |
| 04/02/2027 | 28/12/2026 | Giáp Dần | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kiến / Kiến | Canh Thân, Mậu Thân | Mậu Thân, Bính Thân |
| 06/02/2027 | 1/1/2027 | Bính Thìn | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Kim Quỹ (hoàng đạo) | Mãn / Mãn | Canh Tuất, Nhâm Tuất | Canh Tuất, Nhâm Tuất |
| 20/02/2027 | 15/1/2027 | Canh Ngọ | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Bạch Hổ (hắc đạo) | Định / Định | Bính Tý, Giáp Tý | Giáp Tý, Bính Tý |

### 2.2 Quy tắc chọn

| Mục | Quy tắc | Căn cứ |
|---|---|---|
| Thần trực ngày (12 thần), hoàng đạo / hắc đạo | Thứ tự: Thanh Long, Minh Đường, Thiên Hình, Chu Tước, Kim Quỹ, Thiên Đức, Bạch Hổ, Ngọc Đường, Thiên Lao, Huyền Vũ, Tư Mệnh, Câu Trận; sáu thần Thanh Long, Minh Đường, Kim Quỹ, Thiên Đức, Ngọc Đường, Tư Mệnh là hoàng đạo. Thanh Long đứng ở ngày Tý trong tháng Dần, Thân; Dần trong tháng Mão, Dậu; Thìn trong tháng Thìn, Tuất; Ngọ trong tháng Tỵ, Hợi; Thân trong tháng Ngọ, Tý; Tuất trong tháng Mùi, Sửu. Tháng tính theo **tháng âm** (tháng nhuận dùng tháng chính cùng số) | Thứ tự và sáu thần hoàng đạo: [6tail: 十二天神](https://6tail.cn/calendar/lunar.tianshen.html); bảng vị trí khởi: hằng số `ZHI_TIAN_SHEN_OFFSET` của thư viện `lunar-java` (MIT) ([GitHub: LunarUtil.java](https://github.com/6tail/lunar-java/blob/master/src/main/java/com/nlf/calendar/util/LunarUtil.java)). Thư viện đó tra theo tháng tiết khí; ba trang Việt Nam ở 2.1 đều theo tháng âm (08/12/2026, tháng 10 âm, tiết Đại tuyết: ba trang ghi Tư Mệnh, theo tiết khí sẽ ra Thiên Lao), nên app theo tháng âm. Tên gọi theo Lịch Việt; thần thứ sáu xemlicham gọi Kim Đường, lichvannien365 gọi Bảo Quang |
| Trực (12 trực) | Kiến, Trừ, Mãn, Bình, Định, Chấp, Phá, Nguy, Thành, Thu, Khai, Bế. Trực Kiến rơi vào ngày có chi trùng chi tháng, tháng tính theo **tiết khí** (tháng Dần từ Lập xuân…); ngày giao tiết lặp trực của hôm trước | *Hiệp kỷ biện phương thư* quyển 4: mỗi tháng giao tiết thì hai ngày liền cùng trực, tháng Giêng kiến Dần thì ngày Dần khởi Kiến (trích trong [Wikipedia: 建除十二神](https://zh.wikipedia.org/wiki/%E5%BB%BA%E9%99%A4%E5%8D%81%E4%BA%8C%E7%A5%9E)) |
| Nên làm / nên tránh | Theo trực của ngày, mỗi trực 3–4 việc nên, 2–3 việc tránh, Claude soạn ngắn (bảng 2.3) | Câu kiêng của từng trực trong lịch Đôn Hoàng năm 924 (trích cùng trang Wikipedia trên: ngày Kiến không mở kho, ngày Trừ không xuất của, ngày Mãn không uống thuốc…); việc cả xemlicham và lichvannien365 cùng ghi được ưu tiên |
| Sao | Nhị thập bát tú: một sao mỗi ngày theo vòng 28 ngày (08/12/2026 là Dực), 14 sao tốt (Giác, Phòng, Vĩ, Cơ, Đẩu, Thất, Bích, Lâu, Vị, Tất, Sâm, Tỉnh, Trương, Chẩn), 14 sao xấu (Cang, Đê, Tâm, Ngưu, Nữ, Hư, Nguy, Khuê, Mão, Chủy, Quỷ, Liễu, Tinh, Dực) | Khớp xemlicham 28 / 28 ngày, cả tên lẫn tốt / xấu; lichvannien365 27 / 28. Bộ sao Ngọc Hạp chưa làm: xem mục 3, câu hỏi 2 |
| Tuổi xung | Hai tuổi có chi xung chi ngày (Tý – Ngọ, Sửu – Mùi…) và can khắc can ngày cùng âm dương, cả hai chiều. Ví dụ ngày Bính Thìn: Canh Tuất (Bính khắc Canh), Nhâm Tuất (Nhâm khắc Bính) | Địa chi xung và "vô tình chi khắc" của thiên can: [6tail: 冲煞](https://6tail.cn/calendar/lunar.chongsha.html). Các trang lệch nhau ở mục này (bảng 2.1); app chọn quy tắc có định nghĩa rõ, tuổi đầu của xemlicham luôn nằm trong kết quả |

### 2.3 Nên làm / nên tránh theo trực

| Trực | Nên | Tránh |
|---|---|---|
| Kiến | Khai trương, nhậm chức, xuất hành, trồng cây | Động thổ, an táng, đào giếng |
| Trừ | Cúng giải hạn, chữa bệnh, dọn dẹp nhà cửa, cắt tóc | Xuất tiền của, hội họp |
| Mãn | Xuất hành, mở hàng, nhập kho, sửa chữa nhà | Nhậm chức, kiện tụng, bắt đầu uống thuốc |
| Bình | Sửa bếp, gác đòn dông, làm chuồng trại | Khai trương, cưới hỏi, động thổ, khơi mương |
| Định | Giao dịch, buôn bán, nhập học, dạm ngõ | Kiện tụng, đi xa |
| Chấp | Xây đắp, sửa nhà, lập giao kèo | Xuất vốn, mở kho, dời nhà |
| Phá | Dỡ nhà cũ, phá bỏ đồ hỏng | Khai trương, cưới hỏi, hội họp |
| Nguy | Cúng lễ, may mặc | Đi xa, cưới hỏi, khai trương |
| Thành | Khai trương, cưới hỏi, nhập học, ký kết | Kiện tụng, an táng |
| Thu | Thu hoạch, nhập kho, thu nợ | Đi xa, an táng, cưới hỏi |
| Khai | Động thổ, làm nhà, đào giếng, xuất hành | An táng |
| Bế | Đắp tường, làm cửa, chữa bệnh | Nhậm chức, chữa bệnh mắt, đào giếng |

## 3. Câu hỏi cho Khang (đã trả lời)

Khang chọn "Làm theo đề xuất" (22/12/2026): giữ cách tính giỗ đầu, giỗ hết theo ngày, tháng âm; sao bản đầu chỉ Nhị thập bát tú.

1. Giỗ đầu, giỗ hết khi có tháng nhuận xen giữa: giữ ngày, tháng âm như hiện nay (đề xuất; theo *Việt Nam phong tục* và Gia lễ, đúng với đa số năm không nhuận), hay tính đủ 12 / 24 tháng theo báo Giác Ngộ (lễ sớm hơn một tháng ở năm nhuận)?
2. Sao tốt, sao xấu bản đầu: chỉ Nhị thập bát tú (đề xuất; khớp các trang), bộ sao Ngọc Hạp (vài chục sao, các trang lệch nhau, chưa có nguồn gốc dùng được) để sau.

## 4. Kế hoạch code (sau khi Khang duyệt)

- `core:domain` package `calendar`: thêm vào `AlmanacRules` bảng thần (vị trí khởi theo chi tháng, 12 thần kèm hoàng đạo), 12 trực kèm nên / tránh, 28 sao kèm tốt / xấu và mốc tính vòng, bảng can khắc cho tuổi xung; `AlmanacDay` thêm thần, trực, sao, nên / tránh, tuổi xung (theo bản nháp ở `docs/spec/shared-calendar.md` mục 4). `Almanac.evaluate` chạy quy tắc; chi tháng theo tiết khí lấy từ kinh độ Mặt Trời như `solarTermOf`. Quy tắc thiếu thì trả trống như hiện nay.
- `core:content`: `AlmanacContentDto` thêm các khối mới (có mặc định để gói cũ vẫn đọc được); `almanac.json` lên `version` 2; cập nhật manifest.
- `core:data`: mapper `toDomain()`.
- `feature:today`: `DayDetailViewModel` đổ nhãn "Ngày hoàng đạo · Tư Mệnh" / "Ngày hắc đạo · …", "Trực Định", nên / tránh, sao, tuổi xung vào State có sẵn (chuỗi khung lấy từ `strings.xml`).
- Test: thêm ca vào C13 (40 ngày mẫu ở bảng 2.1 làm bảng kỳ vọng), ca quy tắc thiếu (C14), mapper, ViewModel.
- Tài liệu: `docs/spec/shared-calendar.md` mục 4, 8; flow-02 quyết định 21; CHANGELOG; build-log.

