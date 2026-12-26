# Bản v2: chuyển động

[`../motion-spec.md`](../motion-spec.md) vẫn là nguồn của chuyển động: token thời lượng, đường cong, rung, mức chuyển động (Đầy đủ / Giảm / Tối thiểu), ngân sách hiệu năng không đổi. Tệp này ghi (1) phần đổi vì theme v2 và (2) nợ chuyển động của bản 1 đưa vào đợt revamp (Khang chốt 19/12/2026: "nợ animation của app nay thuộc phạm vi revamp"). Danh sách nợ lập ngày 19/12/2026 từ lượt soát motion-spec với code (Kiro READ-ONLY `glm-5`), Claude kiểm lại từng mục trên code.

## 1. Bỏ theo theme

| Bản 14 | Bản v2 | Lý do |
|---|---|---|
| Hai hoa sen sau kính trôi giữa các màn (`LotusBackdropState`, SE-3, flow-02 quyết định 35) | Bỏ. Tranh nền đứng yên theo cửa sổ khi chuyển màn: mỗi màn vẽ tranh ở toạ độ cửa sổ nên chỉ nội dung trượt | Hoa sen nằm sẵn trong tranh; bản vẽ v2 ghi tranh đứng yên |
| Màn chờ, onboarding: hoa sen nở (`bloom`, phóng 0,55 → 1, trôi lên 40 dp) | Bỏ | Như trên |
| 9.4: nền sáng chuyển dần sang đêm 800 ms, hoa sen chìm 40 dp, trăng hiện; 9.5 "bắt đầu: nền tối thêm một bậc" | Bỏ. Vào 9.4 theo mục 9 "Màn tĩnh lặng": mờ chéo `motion.calm`, `ease.calm` (mức Giảm 150 ms). Giữ: đếm ngược mỗi giây mờ dần 300 ms, tạm dừng giờ mờ còn 55 %, hết giờ đầu nhang tắt 1,2 giây rồi sang 9.8 mờ chéo 800 ms | Thiền thành bản sáng |
| 4.11: mờ chéo sang nền đêm 300 ms | Mờ chéo sang nền phủ mực 300 ms | Nền đổi |
| Thẻ treo (2.1 "Tu tập hôm nay", 7.1) đung đưa ±2° khi nhấn | Bỏ; thẻ lún 95 % như thẻ bấm thường (`Modifier.onClick`) | Thẻ v2 không còn lỗ xỏ dây và dải đỏ, không còn hình thẻ treo (README Q10) |

## 2. Đổi hoặc thêm theo theme

| Chỗ | Chuyển động | Thời lượng, đường cong | Mức Giảm / Tối thiểu |
|---|---|---|---|
| Tranh nền lần đầu mở app | Khi tranh giải mã xong: hiện dần trên nền `#F3E8D2` | 200 ms, `ease.standard` | Hiện ngay |
| 1.1 Mở app | 0 ms tranh (đứng yên); 200 → 560 ms thẻ giấy hiện dần (mờ 0 → 1, phóng 0,96 → 1); 360 → 700 ms dấu app phóng vào (`spring.press`); 560 → 860 ms tên app; 680 → 960 ms dòng phụ. Như motion-spec mục 6 bỏ phần hoa sen | Như motion-spec mục 6 | Như motion-spec mục 6 (mờ dần, không phóng) |
| 1.2–1.6 | Phần tử vào theo trình tự như cũ, không hoa sen | Như motion-spec mục 6 | Như cũ |
| Thanh tab | Ô chọn kem viền vàng trượt sang tab mới như cũ; icon màu đổi cỡ 26 ↔ 32 dp cùng lúc; chữ đổi màu, đổi độ đậm | Ô: spring khoảng 300 ms; cỡ icon, màu: `motion.quick` | Đổi ngay |
| Lớp tối màn cũ khi đẩy màn | Giữ (`screenDim`), đổi màu lớp tối sang `#2A2618` | Như cũ | Như cũ |
| Đổi nền trang đọc Sáng / Ngà / Tối | Trang mờ chéo; tranh phía sau không đổi | 300 ms (motion-spec mục 9) | 150 ms |

## 3. Nợ chuyển động đưa vào revamp

Chỉ những mục thuộc màn của bản 1. Trạng thái kiểm ngày 19/12/2026: `Pendulum`, `SpringChain`, `DampedOscillator` (`core:designsystem/motion`) đã có và có test vật lý (`PhysicsTest`) nhưng chưa màn nào dùng.

| # | Màn | Spec | Hiện có | Cần làm | Mức Giảm / Tối thiểu (motion-spec 13.5) |
|---|---|---|---|---|---|
| N1 | 7.2, 7.3 Gõ mõ | Mục 8, 13.3 "Mõ": mõ nén 4 % dọc, giãn 2 % ngang rồi nảy `spring.strike` (khoảng 2 nhịp, 300 ms); một vòng sóng nhỏ quanh mõ 300 ms; hạt kế tiếp trên vòng 108 chấm sáng lên | Lún đều 95 % rồi bật về (`InstrumentContent`) | Nén / giãn bằng `DampedOscillator` (đọc trong `graphicsLayer`); vòng sóng vẽ bằng `drawBehind` từ một `Animatable` 0 → 1; chấm kế tiếp sáng dần `motion.quick` | Lún 2 %, không nảy; một vòng sóng ngắn hoặc không có (Tối thiểu) |
| N2 | 7.3 Chuông (thỉnh chuông) | 13.3 "Chuông": thân lắc như con lắc `pendulum.bell` biên độ 6°, rung nhẹ theo tiếng; vòng sóng khi đánh | Lún 95 % | Lắc bằng `Pendulum` quanh điểm treo ở đỉnh icon (`graphicsLayer { rotationZ; transformOrigin }`), chạy theo `FrameClock` / `withFrameNanos`, dừng hẳn khi đứng yên; vòng sóng như N1 | Không lắc; một vòng sóng |
| N3 | Gõ khánh | 13.3 (khánh treo, lắc nhẹ) | Lún 95 % | Như N2, biên độ nhỏ hơn (theo token `Physics` sẵn có) | Không lắc |
| N4 | 7.7 Chuỗi hạt | Mục 7: chữ số đổi kiểu cuộn lên 8 dp và mờ dần, 120 ms | Số đổi ngay | `AnimatedContent` (hoặc hai lớp chữ đọc offset trong `graphicsLayer`) cho số đếm | Số đổi ngay |
| N5 | 7.8 Tròn chuỗi | Mục 7: hai vòng sóng lan từ 40 ra 70 dp rồi mờ đi (`motion.ripple`, `ease.calm`) | Hai vòng tròn vẽ tĩnh (`MalaContent`, `innerRipple` / `outerRipple`) | Hai vòng lan theo một `Animatable` chạy một lần khi vào trạng thái tròn chuỗi, vòng sau trễ 90 ms | Không vòng sóng |
| N6 | 7.7–7.8 Tua hạt mẫu châu | 13.3 "Tua": con lắc `pendulum.tassel`, văng 10° khi tròn chuỗi, theo đà khi tràng hạt trượt | Tua vẽ tĩnh | `Pendulum` nhận xung khi hạt trượt và khi tròn chuỗi; góc đọc trong pha vẽ | Tua đứng yên |
| N7 | 7.7 Dây hạt | 13.3: gợn lò xo dọc dây, hạt sau trễ khoảng 40 ms so với hạt trước (`SpringChain`) | Cả tràng trượt cùng lúc bằng `spring.bead` | `SpringChain` cho độ lệch từng hạt khi trượt một nấc; vẫn khớp số đếm (đếm dồn thì đổi đích ngay) | Trượt cả tràng như hiện tại (Giảm), đổi ngay (Tối thiểu) |
| N8 | 7.7 Vuốt | Mục 7: vuốt quá 24 dp hoặc 40 % một nấc thì đếm và rung `haptic.threshold` | Đếm khi vuốt quá ngưỡng nhưng rung `haptic.tick` như chạm | Rung `HapticToken.THRESHOLD` khi đếm bằng vuốt (Effect mang nguồn đếm: chạm / vuốt) | Rung giữ nguyên ở mọi mức |

**Đã làm ở R6 (20/12/2026):** N1–N8 và đổi nền trang đọc. Chỗ làm khác hoặc rõ hơn bảng trên:

- Pháp khí đánh ngay khi ngón tay chạm xuống, bắt chạm bằng `pointerInput` (bàn phím: Enter, phím cách, nút giữa D-pad đánh khi nhả phím) chứ không dùng `Modifier.onClick` (chống chạm lặp 300 ms của nó làm mất nhịp gõ dồn). Hai ngón xuống cách nhau dưới 50 ms tính một lần.
- Gõ dồn: xung cộng vào con lắc đang chạy nhưng biên độ không quá 1,5 lần biên độ một cú (chuông 9°, khánh 4,5°); tua không quá 14°.
- Vòng sóng của chuông, khánh 900 ms (`motion.ripple`), của mõ 300 ms; mức Giảm mõ lún 2 % và không có vòng sóng (motion-spec 13.5).
- Đổi pháp khí thì chuyển động của pháp khí cũ dừng ngay, hai pháp khí mờ chéo 250 ms (Giảm 150 ms, Tối thiểu đổi ngay). Vòng sóng chạy thay các vòng tĩnh trong bản vẽ 7.8.
- Nhả tay khi vuốt hạt: độ lệch theo tay chuyển vào chính lò xo của tràng hạt, nên hạt đi thẳng tới nấc mới, không giật lùi.
- Làm thêm 26/12/2026: thân chuông phóng 1 ↔ 1,01 ở 9 Hz, tắt dần theo hằng số 1,4 giây (trung bình đo từ 3 tệp chuông: 0,5; 1,3; 2,4 giây; không dùng đường bao riêng từng tệp); dây hạt võng tối đa 2 dp ở giữa lúc đang trượt, căng lại khi hạt vào nấc. Mức Giảm và Tối thiểu không có cả hai.
- Bỏ: dùi gõ và pha giơ dùi khi tự gõ (motion-spec 13.3). Bản vẽ v2 của 7.2, 7.3 không vẽ dùi; muốn có thì phải thêm vào bản vẽ trước.

Không làm trong đợt này (không có màn ở bản 1, motion-spec 13.3): ngọn lửa đèn nến / đèn hoa sen, quầng sáng hắt lên vật gần, hoa sen nở bằng Lottie, lật trang kinh, hoa đăng trôi. Ghi lại để làm cùng F24 (thắp đèn tưởng niệm, P2).

## 4. Kiểm

- Mức Đầy đủ trên AVD: gõ mõ 5 lần mỗi giây và lần hạt liên tục không giật; chuông, khánh lắc tắt dần theo `pendulum.bell` (ζ = 0,05, motion-spec mục 13) và dừng hẳn khi biên độ dưới 0,3°: chuông 6° khoảng 9,5 giây, khánh 3° khoảng 7 giây; sau đó vòng khung hình dừng (motion-spec 12). Khang chốt giữ theo motion-spec ngày 21/12/2026.
- Bật "Xoá hiệu ứng động" (Android) / Reduce Motion (iOS): N1–N7 theo cột "Mức Giảm".
- Rung `haptic.threshold` chỉ thử được trên máy thật (ghi "chưa kiểm trên máy" nếu chỉ có AVD).
- Mỗi hoạt ảnh mới chạy skill `jetpack-compose-performance`: giá trị đổi theo khung hình đọc trong `graphicsLayer` / `drawBehind`, không đọc trong composition.
