# Hoa Đăng: chuyển động và tương tác (bản 1)

Phạm vi: 88 màn bản 1 và 6 màn mẫu bản 2 trong [`user-flow.md`](user-flow.md), cho cả Android và iOS. UI viết chung bằng Compose Multiplatform ([`docs/tech-design.md`](../tech-design.md)), nên thời lượng và đường cong dùng chung một bộ token; chỗ hai nền tảng làm khác nhau ở mục 11. Khung hình minh hoạ: [`motion/storyboard-splash.png`](motion/storyboard-splash.png), [`motion/storyboard-onboarding.png`](motion/storyboard-onboarding.png), [`motion/storyboard-mala.png`](motion/storyboard-mala.png), [`motion/storyboard-physics.png`](motion/storyboard-physics.png) (chuyển động vật lý, mục 13).

Các quyết định thiết kế trong tài liệu này do người viết tự quyết (vai PO, UI/UX), dựa trên app đối thủ trong deep-dive và chuẩn của nền tảng. Chỗ nói về API hay hành vi của Android, iOS, thư viện thì có nguồn ngay cạnh.

## 1. Nguyên tắc

- Chuyển động để chỉ đường và xác nhận, không để trang trí. Mỗi chuyển động trả lời một câu: cái gì vừa đổi, nó từ đâu tới, đi đâu.
- Hai nhịp:
  - nhịp giao diện, nhanh, 100–350 ms, cho thao tác thường;
  - nhịp tĩnh lặng, chậm, 500–900 ms, ít vật chuyển, cho màn khấn, đọc, thiền, chuông, chuỗi hạt (DP6).
- Kính và hoa sen là vật thật:
  - kính trượt, mờ dần, đậm lên khi nhấn; không nảy, không lật;
  - hoa sen nở, trôi, chìm; không xoay, không nhấp nháy.
- Đồ vật trong gian thờ chuyển động theo vật lý: lửa rung rinh, khói bay, tàn rơi, mõ nảy, chuông lắc, tua đung đưa (mục 13). Vật lý làm vật trông thật, không làm chậm thao tác.
- Đếm không chờ hoạt ảnh. Số đếm (gõ mõ, hạt, giây thiền) đổi ngay khi chạm, hoạt ảnh chạy song song. Chạm dồn dập không bị nuốt lần nào.
- Mọi chuyển động có bản giảm (mục 4), và không thông tin nào chỉ nằm trong chuyển động.
- Rung chỉ đi cùng sự kiện có nghĩa (gõ, hạt, tròn chuỗi, bật tắt, lỗi); không rung khi cuộn hay khi mở màn.

## 2. Token thời lượng và đường cong

Đường cong lấy theo token chuyển động của Material 3 trong mã nguồn Compose: Standard và Emphasized là `(0.2, 0, 0, 1)`, Emphasized Decelerate là `(0.05, 0.7, 0.1, 1)`, Emphasized Accelerate là `(0.3, 0, 0.8, 0.15)`. Thời lượng Material 3 đi từ Short1 50 ms tới ExtraLong4 1000 ms ([MotionTokens.kt, androidx](https://github.com/androidx/androidx/blob/76990c62ac531d3642e624e35eeadfe2298505b7/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/MotionTokens.kt)). Dùng chung các đường cong này thì Android thấy quen tay, còn iOS chạy cùng mã Compose nên giống hệt.

| Token | Giá trị | Dùng cho |
|---|---|---|
| `motion.tap` | 100 ms | Phản hồi nhấn: nút lún, kính sáng lên |
| `motion.quick` | 150 ms | Đổi trạng thái nhỏ: công tắc, chip, ô lịch, tóm tắt ngày, toast ẩn |
| `motion.base` | 250 ms | Đóng sheet, đổi tab, mở / thu một khối |
| `motion.enter` | 350 ms | Đẩy màn mới, mở sheet, phần tử vào màn |
| `motion.calm` | 500 ms | Chuyển cảnh ở màn tĩnh lặng, hoa sen trôi sang chỗ mới |
| `motion.bloom` | 600 ms | Hoa sen nở khi vào màn |
| `motion.ripple` | 900 ms | Vòng sóng khi tròn chuỗi, khi chuông vang |
| `motion.stagger` | 80 ms | Độ trễ giữa hai phần tử khi vào màn theo trình tự, tối đa 5 bậc |
| `ease.standard` | `(0.2, 0, 0, 1)` | Phần lớn chuyển động trong màn |
| `ease.enter` | `(0.05, 0.7, 0.1, 1)` | Vật đi vào màn |
| `ease.exit` | `(0.3, 0, 0.8, 0.15)` | Vật đi ra khỏi màn |
| `ease.calm` | `(0.37, 0, 0.63, 1)` | Màn tĩnh lặng, hoa sen trôi, ember thở |
| `spring.press` | damping 1.0, stiffness 1500 | Nút và mõ bật về sau khi nhấn |
| `spring.bead` | damping 0.85, stiffness 400 | Hạt trượt về đúng nấc |
| `spring.sheet` | damping 1.0, stiffness 400 | Sheet về chỗ khi kéo dở |
| `distance.enter` | 12–16 dp | Phần tử trượt lên khi vào màn |
| `distance.page` | 24 dp | Nội dung trượt khi đổi nút chuyển trên cùng, đổi bước lần đầu |

`ease.calm` và các giá trị spring là chọn riêng cho app này, không có trong Material 3.

## 3. Rung

Mỗi token rung gọi một API của nền tảng qua một `HapticManager` ở `core:platform` (một interface, bản Android và bản iOS), vì cần chọn hằng số theo API level. Compose Multiplatform 1.8.0 có thêm các loại `HapticFeedbackType` mới trên iOS ([CHANGELOG, Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)). Vẫn dùng Manager riêng để chủ động cường độ và bản cho máy cũ.

| Token | Khi nào | Android | iOS | Nguồn |
|---|---|---|---|---|
| `haptic.tick` | Mỗi lần gõ mõ, mỗi hạt, bánh xe chọn qua một nấc, thanh trượt qua mức | `CLOCK_TICK` (API 21) | Gõ, hạt: `UIImpactFeedbackGenerator` kiểu `light`; bánh xe, thanh trượt: `UISelectionFeedbackGenerator` | [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants), [UIImpactFeedbackGenerator](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator), [FeedbackStyle](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator/feedbackstyle), [UISelectionFeedbackGenerator](https://developer.apple.com/documentation/uikit/uiselectionfeedbackgenerator) |
| `haptic.toggle` | Công tắc, chip, ô lịch, ô đánh dấu sắm lễ | `TOGGLE_ON` / `TOGGLE_OFF` (API 34); máy cũ hơn dùng `CLOCK_TICK` | Impact `light` | [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants), [FeedbackStyle](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator/feedbackstyle) |
| `haptic.confirm` | Tròn chuỗi, đủ mục tiêu gõ mõ, lưu xong | `CONFIRM` (API 30) | `UINotificationFeedbackGenerator`, kiểu thành công | [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants), [UINotificationFeedbackGenerator](https://developer.apple.com/documentation/uikit/uinotificationfeedbackgenerator) |
| `haptic.reject` | Ngày âm không tồn tại, thao tác bị chặn | `REJECT` (API 30) | `UINotificationFeedbackGenerator`, kiểu lỗi | Như trên |
| `haptic.threshold` | Vuốt hạt qua ngưỡng đếm, kéo sheet qua ngưỡng đóng | `GESTURE_THRESHOLD_ACTIVATE` (API 34); máy cũ hơn dùng `CLOCK_TICK` | Impact `soft` | [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants), [FeedbackStyle](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator/feedbackstyle) |

- Bánh xe chọn: tối đa một lần rung mỗi 40 ms, để cuộn nhanh không thành rè.
- Không rung trong lúc thiền, đọc, khấn, trừ khi người dùng chạm nút.
- Chuỗi hạt có công tắc "Rung mỗi hạt" (7.10). Công tắc "Rung khi chạm" ở 10.2 tắt rung của cả app, kể cả gõ mõ và chuỗi hạt. Tắt rung của máy thì app không rung.

## 4. Mức chuyển động, máy yếu, kính mờ

| Mức | Khi nào | Thay đổi |
|---|---|---|
| Đầy đủ | Mặc định | Như các mục 5–10 |
| Giảm | iOS bật Reduce Motion; Android 11; máy Android báo bộ nhớ thấp | Chuyển màn chỉ còn mờ dần 150 ms, không trượt, không phóng. Hoa sen hiện bằng mờ dần, không nở, không trôi. Phần tử vào màn cùng lúc, không theo trình tự. Hạt và số đếm đổi ngay. Bỏ vòng sóng, vệt sáng khung xương, khói nhang trôi |
| Tối thiểu | Android: người dùng tắt hiệu ứng động (hệ số hoạt ảnh bằng 0) | Không hoạt ảnh; trạng thái đổi ngay. Rung vẫn giữ |

- Đọc cờ của hệ thống:
  - Android: `Settings.Global.ANIMATOR_DURATION_SCALE`; giá trị 0 làm hoạt ảnh kết thúc ngay ([Settings.Global](https://developer.android.com/reference/android/provider/Settings.Global#ANIMATOR_DURATION_SCALE)).
  - iOS: `UIAccessibility.isReduceMotionEnabled` ([Apple, isReduceMotionEnabled](https://developer.apple.com/documentation/uikit/uiaccessibility/isreducemotionenabled)).
- Compose Multiplatform 1.8.0 thêm hỗ trợ Reduce Motion trên iOS. 1.13.0-beta02 sửa lỗi nội dung Compose bỏ qua Reduce Motion ([CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md)). Dự án đang ở 1.12.2 (tech-design mục 2), nên một `MotionManager` tự đọc cờ hệ thống, phát `StateFlow` mức chuyển động, và mọi hoạt ảnh đọc mức đó qua `CompositionLocal`.
- Kính mờ:
  - `Modifier.blur` của Compose chỉ chạy trên Android 12 trở lên; máy cũ hơn bỏ qua ([Android, Compose blur](https://developer.android.com/develop/ui/compose/graphics/images/customize)). Compose không có sẵn kiểu làm mờ phần phía sau tấm kính.
  - Đề xuất thư viện Haze: Apache-2.0, bản 2.1.0 ngày 02/11/2026 ([Haze 2.1.0](https://github.com/chrisbanes/haze/releases/tag/2.1.0)), chạy trên Android và iOS ([Haze README](https://github.com/chrisbanes/haze/blob/2.1.0/README.md)). Haze mặc định làm mờ trên Android 12 trở lên; Android 11 trở xuống vẽ lớp nền mờ đục thay cho làm mờ ([Haze, Blur](https://github.com/chrisbanes/haze/blob/2.1.0/docs/blur/index.md)).
  - Khang đã duyệt Haze ngày 28/11/2026: module `haze` + `haze-blur`, bản 2.1.0 (`docs/tech-design.md` mục 2).
  - Trên Android 11, tấm kính dùng nền trắng độ đục 0,92 thay cho 0,72–0,9, để chữ vẫn đủ tương phản khi không làm mờ. Mức 0,72 là mức thấp nhất của mọi tấm kính có chữ, chốt sau đợt đo tương phản (`user-flow.md`, mục "Độ tương phản").
- Giới hạn GPU:
  - Cùng lúc chỉ làm mờ thật tối đa 3 lớp: dải mờ dưới thanh tab, sheet hoặc hộp thoại đang mở, và một thẻ lớn (tờ lịch, thanh trên dạng gọn).
  - Thẻ trong danh sách dài dùng kính không làm mờ (nền trắng trong mờ). Nhìn gần như nhau vì phía sau chủ yếu là nền trơn.
  - Đo trên bản release ở máy thật, như hướng dẫn hiệu năng của Haze ([Haze, Performance](https://github.com/chrisbanes/haze/blob/2.1.0/docs/performance.md)).

## 5. Chuyển màn

| Loại | Đầy đủ | Mức Giảm |
|---|---|---|
| Đẩy màn mới | Màn mới trượt vào từ phải, `motion.enter`, `ease.enter`; màn cũ lùi 25% chiều rộng và tối nhẹ (lớp `0F141E` 12%, đậm dần theo màn mới) | Mờ dần 150 ms |
| Quay lại | Ngược lại: màn trên trượt ra phải, `motion.base`, `ease.exit` | Mờ dần 150 ms |
| Vuốt back (Android) | Màn hiện tại thu còn 90% và lệch theo ngón tay, thấy màn phía sau; nhả qua ngưỡng thì quay lại, chưa qua thì về chỗ bằng `spring.sheet` | Không thu nhỏ; nhả thì mờ dần |
| Vuốt back (iOS) | Màn hiện tại đi theo ngón tay từ mép trái, màn phía sau lộ dần | Như Đầy đủ (cử chỉ đi theo tay, không tự chạy) |
| Đổi tab dưới | Không trượt ngang (các tab ngang hàng): nội dung mờ chéo 150 ms; miếng kính chọn trượt sang tab mới bằng spring, khoảng 300 ms | Miếng kính đổi chỗ ngay |
| Chạm lại tab đang mở | Cuộn lên đầu, 350 ms | Nhảy lên đầu |
| Nút chuyển trên cùng (Lịch tháng / Ngày giỗ, Dịp lễ / Văn khấn) | Miếng kính trượt; nội dung trượt 24 dp theo hướng và mờ dần, `motion.base` | Mờ chéo 150 ms |
| Mở sheet | Lớp tối hiện 0 → 0,35 trong `motion.base`; sheet trượt lên `motion.enter`, `ease.enter`; kéo được theo tay | Mờ dần 150 ms |
| Đóng sheet | Trượt xuống `motion.base`, `ease.exit`. Kéo quá 30% chiều cao, hoặc vuốt nhanh hơn 1000 dp/s, là đóng; `haptic.threshold` khi qua ngưỡng | Mờ dần 150 ms |
| Hộp thoại | Lớp tối; hộp thoại phóng 0,96 → 1 và mờ dần vào, 200 ms; đóng mờ dần 150 ms | Mờ dần |
| Toast | Trượt lên 16 dp và mờ dần vào, 200 ms; tự ẩn sau 4 giây, toast có "Hoàn tác" ẩn sau 6 giây | Mờ dần |

Phần tử đi xuyên màn (shared element; Compose Multiplatform có từ 1.7.0, [CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md), [Android, Shared elements](https://developer.android.com/develop/ui/compose/animation/shared-elements)):

| Từ | Tới | Phần tử bay theo |
|---|---|---|
| Tờ lịch 2.1 | Chi tiết ngày 2.5, xem trước 2.6 | Tờ lịch thành thẻ đầu trang hoặc ảnh xem trước |
| Thẻ Sắp tới (cuống lịch) 2.1, 3.1 | 4.7, 5.8, 2.5 | Cuống lịch giãn thành đầu trang đích |
| Thẻ người đã khuất 4.1 | Trang ngày giỗ 4.7 | Khung ảnh thờ, tên, triện đếm ngày |
| Ô ngày 3.1 | Tóm tắt dưới lưới | Miếng kính chọn trượt sang ô mới |
| Dòng dịp lễ 5.1 | Trang dịp lễ 5.2 | Ngày và tên dịp lễ |
| Thẻ treo trên Hôm nay, Tu tập | 7.2, 7.7, 8.1, 9.1 | Icon của thẻ thành đầu màn đích |

Hai hoa sen nền:
- Mỗi màn có chỗ riêng cho hai hoa sen (đã đặt trong thiết kế). Khi đổi màn, chúng trôi từ chỗ cũ sang chỗ mới (`motion.calm`, `ease.calm`), cùng lúc với chuyển màn, không mờ đi, nên nền nối liền giữa hai màn; quay lại thì trôi ngược. Vuốt back thì hoa đi theo tay; mức Giảm / Tối thiểu: hoa nhảy ngay sang chỗ mới. Màn chưa có bản vẽ dùng chỗ mặc định: đỏ 212,-60 cỡ 230; xanh -110,560 cỡ 240 (flow-02 quyết định 35).
- Sang màn đêm (thiền), hoa sen chìm xuống 40 dp và mờ đi, mặt trăng hiện ra; ra khỏi màn đêm thì ngược lại.

## 6. Mở app và các bước lần đầu (1.1–1.6)

Khung hình: [`motion/storyboard-splash.png`](motion/storyboard-splash.png), [`motion/storyboard-onboarding.png`](motion/storyboard-onboarding.png).

Mở app (1.1):
- Android 12 trở lên luôn hiện màn splash của hệ thống trước, có icon app và chuyển cảnh vào app ([Android, Splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen)). iOS hiện launch screen tĩnh của app ([Apple, Launch screen](https://developer.apple.com/documentation/xcode/specifying-your-apps-launch-screen)). Cả hai dùng màu nền `Background/Ground` và dấu app ở giữa, để màn 1.1 nối tiếp liền mạch.
- Trình tự (mức Đầy đủ):

  | Thời điểm | Diễn biến |
  |---|---|
  | 0–600 ms | Hai hoa sen nở: phóng 0,55 → 1, trôi lên 40 → 0 dp, mờ 0 → 1, `ease.enter` |
  | 200–560 ms | Tấm kính hiện: mờ dần, trôi lên 16 dp, phóng 0,96 → 1 |
  | 360–700 ms | Dấu app phóng 0,86 → 1 (`spring.press`) |
  | 560–860 ms | Tên app hiện |
  | 680–960 ms | Dòng phụ hiện |
  | 960–1 460 ms | Đứng yên 500 ms sau khi trình tự chạy xong (Khang chốt 30/11/2026) |
- Chỉ sang màn sau khi trình tự đã chạy xong, rồi đứng yên thêm 500 ms (Khang chốt 30/11/2026); mức Giảm / Tối thiểu không có trình tự nên chỉ đứng 500 ms. Đọc dữ liệu thường chỉ vài chục ms. Dữ liệu chưa sẵn thì đứng yên, hoa sen trôi rất chậm (mục dưới), tối đa 1,6 giây tính từ lúc mở rồi vẫn sang màn sau, phần còn thiếu hiện khung xương.
- Sang màn sau:
  - tấm kính co lại và mờ đi, `motion.base`;
  - hoa sen trôi sang chỗ của màn Chào (1.2) hoặc Hôm nay (2.1);
  - phần tử của màn sau vào theo trình tự.

Vào từng bước 1.2–1.6:
- Thứ tự vào màn:
  1. thanh bước và "Bỏ qua";
  2. tiêu đề và dòng phụ;
  3. minh hoạ hoặc xem trước;
  4. các lựa chọn;
  5. nút chính và nút phụ.
- Mỗi phần tử vào sau phần trước `motion.stagger` (80 ms): mờ 0 → 1, trôi lên 12 dp (khối lớn 16 dp), `motion.enter`, `ease.enter`. Cả màn xong trong khoảng 700 ms.
- Bấm "Tiếp tục": nội dung cũ mờ đi và trượt trái 24 dp (200 ms, `ease.exit`); 120 ms sau, bước mới vào từ phải theo trình tự trên. Hoa sen chìm 20 dp, mờ còn 30%, rồi nở lại ở chỗ của bước mới (rút còn 400 ms).
- Quay lại (back Android, vuốt iOS, hay "Bỏ qua" về trước): như trên nhưng ngược hướng.
- Chọn trong bước:
  - 1.3: miếng kính chọn trượt sang ô cỡ chữ mới (spring); chữ trên tờ lịch xem trước đổi cỡ trong 250 ms.
  - 1.4: chấm tròn đầy lên (phóng 0,6 → 1, 150 ms), thẻ nhuộm kính xanh; `haptic.toggle`.
- 1.5, sau khi bấm "Bật nhắc": máy hỏi quyền thông báo.
  - Cho phép: thông báo mẫu trong khung khoá màn hơi hạ xuống rồi về chỗ, một triện đỏ có dấu tích đóng lên (200 ms), 600 ms sau tự sang 1.6.
  - Từ chối: sang 1.6 luôn, không rung, không báo lỗi.
- 1.6: các widget trong khung điện thoại hiện lần lượt, cách nhau 120 ms.

Hoa sen đứng yên sau khi nở:
- Chỉ ở 1.1–1.6: trôi rất chậm lên xuống 4 dp, chu kỳ 12 giây, `ease.calm`, lặp.
- Màn dùng hằng ngày không có chuyển động lặp (tiết kiệm pin, không gây phân tâm): hoa sen chỉ chuyển khi đổi màn.

## 7. Chuỗi hạt (7.7–7.11)

Khung hình: [`motion/storyboard-mala.png`](motion/storyboard-mala.png).

- Chạm:
  - Ngón tay chạm xuống: hạt giữa lún còn 94% (`motion.tap`), kính bao sáng lên.
  - Nhấc tay lên là đếm. Số đếm đổi ngay; `haptic.tick`.
  - Cả tràng hạt trượt sang trái một nấc dọc cung (7° trên vòng), bằng `spring.bead`, khoảng 240 ms. Hạt vừa vào giữa đổi sang màu đã lần.
- Vuốt:
  - Tràng hạt đi theo ngón tay, tối đa một nấc.
  - Vuốt quá 24 dp, hoặc quá 40% một nấc: đếm, `haptic.threshold`, rồi trượt nốt về nấc. Chưa tới ngưỡng thì nhả tay là về chỗ, không đếm.
- Đếm dồn dập:
  - Hạt đang trượt mà có lần đếm mới thì chuyển đích ngay sang nấc mới, không xếp hàng chờ. Tràng hạt luôn khớp số đếm.
  - Chữ số đổi kiểu cuộn lên 8 dp và mờ dần, 120 ms.
- Tròn chuỗi (7.8):
  - Hạt mẫu châu đỏ có tua vào giữa; số đếm chuyển đỏ; `haptic.confirm`; chuông nhỏ nếu bật.
  - Hai vòng sóng lan từ 40 ra 70 dp rồi mờ đi (`motion.ripple`, `ease.calm`). Dòng "Tròn một chuỗi" mờ dần vào 300 ms.
  - Lần chạm tiếp theo: hạt mẫu châu trượt đi như mọi hạt, số đếm về 1, số vòng tăng.
- Tạm dừng (7.9):
  - Hạt mờ còn 38% (`motion.base`); thẻ "Đang tạm dừng" trôi lên 16 dp và mờ dần vào, 300 ms.
  - Tiếp tục thì ngược lại.
  - Mở lại sau khi thoát giữa chừng: vào thẳng 7.9, thẻ đã nằm sẵn, không chạy hoạt ảnh vào.
- Đổi số hạt (7.10): tràng hạt mới thay bằng mờ chéo 250 ms, số đếm về 0.
- Chống đếm nhầm:
  - bỏ lần chạm cách lần đếm trước dưới 300 ms;
  - chạm hai ngón không tính;
  - đang tạm dừng không tính;
  - vùng đếm chừa 24 dp ở mép trái và phải, để không lẫn với cử chỉ back của Android và iOS.
- Giữ màn hình sáng chỉ khi đang ở 7.7, không tạm dừng.
  - Android: `Modifier.keepScreenOn()` của Compose ([Android, Keep the screen on](https://developer.android.com/develop/background-work/background-tasks/awake/screen-on)).
  - iOS: `UIApplication.isIdleTimerDisabled` ([Apple, isIdleTimerDisabled](https://developer.apple.com/documentation/uikit/uiapplication/isidletimerdisabled)).
- Mức Giảm và Tối thiểu: hạt đổi chỗ ngay, không trượt, không vòng sóng, số đổi ngay. Rung giữ nguyên, vì rung là phản hồi chứ không phải chuyển động.

## 8. Phản hồi chạm và trạng thái

| Thành phần | Phản hồi | Thời lượng | Rung |
|---|---|---|---|
| Nút chính (kính xanh) | Lún còn 95% (`Modifier.onClick` port từ Aodamn, tech-design mục 16), viền sáng lên; thả ra bật về | `motion.tap` | Không |
| Nút phụ, nút chữ, hàng danh sách | Kính đậm thêm khi nhấn. Không dùng gợn sóng (ripple) của Material, để Android và iOS giống nhau | `motion.tap` | Không |
| Thanh tab nổi | Miếng kính chọn trượt sang tab mới; icon và chữ đổi màu | Spring khoảng 300 ms; màu `motion.quick` | Không |
| Ô ngày trên lịch | Miếng kính xanh trượt từ ô cũ sang ô mới; tóm tắt dưới lưới mờ chéo | 250 ms; `motion.quick` | `haptic.toggle` |
| Vuốt đổi tháng | Lưới đi theo tay; nhả quá 30% là sang tháng mới | `motion.enter` | Không |
| Vuốt đổi ngày (tờ lịch 2.1) | Tờ hiện tại nhấc lên, nghiêng 4°, bay theo hướng vuốt như xé tờ lịch; tờ của ngày mới nằm sẵn bên dưới. Vuốt về ngày trước thì tờ cũ bay vào đè lên | `motion.enter` | Không |
| Công tắc | Hạt trượt, rãnh đổi màu cùng lúc | `motion.quick` | `haptic.toggle` |
| Chip, ô chọn, nút chuyển | Kính chọn mờ dần vào, hoặc trượt sang ô mới | `motion.quick` | `haptic.toggle` |
| Bánh xe chọn | Cuộn theo tay, có quán tính, khựng vào nấc | Theo tay | `haptic.tick` mỗi nấc |
| Thanh trượt | Hạt theo tay | Theo tay | `haptic.tick` khi qua mức |
| Ô đánh dấu sắm lễ | Triện đỏ đóng xuống (phóng 1,3 → 1, mờ dần vào); gạch ngang chạy từ trái sang phải. Bỏ đánh dấu thì triện mờ đi | 200 ms; 150 ms | `haptic.toggle` |
| Gõ mõ (7.2) | Mõ nén, giãn rồi nảy về (số đo ở 13.3); một vòng sóng nhỏ quanh mõ; hạt kế tiếp trên tràng hạt sáng lên; số đếm đổi ngay; tiếng mõ phát ngay khi chạm | `spring.strike`, vòng sóng 300 ms | `haptic.tick` |
| Đủ mục tiêu gõ mõ (7.6) | Thẻ "Đã đủ 108 lần" trôi lên, mờ dần vào | 300 ms | `haptic.confirm` |
| Thẻ treo (Hôm nay, Tu tập) | Khi nhấn, thẻ đung đưa ±2° như thẻ treo trên dây | Spring khoảng 400 ms | Không |
| Khối thu gọn (Dùng khi nào, Sắm lễ, Đã qua) | Mở ra hoặc thu lại theo chiều cao; mũi tên xoay 180° | `motion.base` | Không |
| Thêm, xoá trong danh sách | Dòng mới mở ra theo chiều cao; dòng bị xoá thu lại, toast "Đã xoá ngày giỗ" có "Hoàn tác"; hoàn tác thì dòng mở ra lại | `motion.base` | Không |
| Lưu xong | Sang màn kết quả kèm toast (vd "Đã lưu, sẽ nhắc trước 7 ngày") | Như toast | `haptic.confirm` |
| Lỗi nhập (3.6) | Ô bánh xe có chữ đỏ; thẻ lỗi trôi xuống 8 dp, mờ dần vào. Không lắc ô, để không làm giật mình | 200 ms | `haptic.reject` một lần |
| Đang tải | Dữ liệu đọc trên máy nên hầu như tức thì. Quá 300 ms (mở gói nội dung lần đầu, tìm kiếm) thì hiện khung xương: các khối kính rỗng có vệt sáng chạy chậm. Không có vòng xoay giữa màn; "Kiểm tra cập nhật" xoay nhỏ ngay trong nút | Vệt sáng 1,2 giây một lượt | Không |
| Kéo xuống để làm mới | Không có: dữ liệu ở trên máy, cập nhật nội dung ở 10.8 | | |
| Trạng thái trống (4.2, 5.6) | Minh hoạ mờ dần vào, trôi lên 12 dp, không lặp | `motion.enter` | Không |
| Tìm (5.5, 8.4) | Kết quả cập nhật khi đang gõ (chờ 150 ms sau phím cuối); đoạn khớp tô nền; không nhấp nháy | `motion.quick` | Không |
| Xem trước widget (11.1) | Mờ chéo mỗi lần đổi tuỳ chọn | `motion.quick` | Không |

## 9. Màn tĩnh lặng

Gồm văn khấn (5.8, 5.9), màn đọc (6.x), thiền (9.4–9.8), chuông chánh niệm (9.9, 9.11), chuỗi hạt (7.7–7.9).

- Vào màn: mờ chéo `motion.calm`, `ease.calm`, không trượt (mức Giảm: 150 ms).
- Không gì tự chạy, trừ:
  - nhang cháy theo thời gian thiền;
  - khói nhang trôi rất chậm, độ mờ thấp, chu kỳ 8 giây;
  - đầu nhang thở nhẹ, phóng 1 ↔ 1,08, chu kỳ 4 giây.
- Màn đọc:
  - Cuộn xuống: thanh trên trượt ẩn (`motion.base`); cuộn lên hoặc chạm vào trang thì hiện lại.
  - Đổi nền Sáng / Ngà / Tối: mờ chéo 300 ms.
  - Đổi cỡ chữ: đổi ngay, giữ đoạn đang đọc ở chỗ cũ.
  - Mục lục: cuộn tới phần đã chọn trong 350 ms (mức Giảm: nhảy ngay).
- Thiền:
  - Vào 9.4: nền sáng chuyển dần sang đêm trong 800 ms.
  - Đếm ngược: mỗi giây số mới mờ dần vào, 300 ms, không cuộn.
  - Bắt đầu: chuông vang, nền tối thêm một bậc.
  - Tạm dừng: giờ mờ còn 55% (300 ms).
  - Hết giờ: đầu nhang tắt dần trong 1,2 giây, chuông kết thúc, sang 9.8 bằng mờ chéo 800 ms.
- Văn khấn, màn đọc, thiền không có rung.

## 10. Gắn vào từng màn

| Màn | Vào màn | Trong màn | Rung |
|---|---|---|---|
| 1.1 | Hoạt cảnh mở đầu (mục 6) | Không | Không |
| 1.2–1.6 | Theo trình tự, hoa sen nở (mục 6) | Kính chọn trượt; 1.5 triện đóng khi cho phép | `haptic.toggle` |
| 2.1, 2.3 | Từ 1.x: hoa sen trôi, phần tử vào theo trình tự; đổi tab: mờ chéo | Vuốt đổi ngày kiểu xé tờ lịch; chip "Hôm nay" mờ dần vào khi đang xem ngày khác | Không |
| 2.2 | Cuộn | Thanh trên hiện dải kính khi nội dung chạm dưới thanh, 200 ms; tiêu đề giữ nguyên cỡ `HeadlineLarge`, không thu nhỏ (Khang chốt 30/11/2026) | Không |
| 2.4, 2.6, 2.7 | Sheet | Ô ngày chọn; xem trước ảnh | `haptic.toggle` |
| 2.5 | Tờ lịch bay thành thẻ đầu | Các thẻ dưới vào cách nhau 60 ms | Không |
| 2.8 | Thẻ "Nhắc đang tắt" mở ra dưới tờ lịch | "Ẩn" thu thẻ lại | Không |
| 3.1, 3.2 | Đổi tab hoặc nút chuyển | Ô ngày, vuốt đổi tháng | `haptic.toggle` |
| 3.3, 4.5, 4.6, 9.2 | Sheet | Bánh xe, chip, bộ tăng giảm | `haptic.tick` |
| 3.4–3.6 | Đẩy màn | Đổi chiều đổi ngày: kính chọn trượt, kết quả mờ chéo; kết quả tính lại khi bánh xe dừng 120 ms; lỗi (mục 8) | `haptic.reject` khi lỗi |
| 3.7 | Đẩy màn | "Đã qua trong năm" mở ra theo chiều cao | Không |
| 4.1, 4.2 | Nút chuyển | Thêm, xoá dòng; toast Hoàn tác | Không |
| 4.3, 4.9, 10.7 | Sheet / hộp thoại | Nút nguy hiểm (Xoá, Khôi phục) không có hoạt ảnh riêng | Không |
| 4.4, 4.8, 10.5 | Đẩy màn | Ô nhập đậm viền khi được chọn, 150 ms; lưu thì sang màn kết quả kèm toast | `haptic.confirm` khi lưu |
| 4.10 | Ảnh vừa chọn mờ dần vào khung, 300 ms | Như 4.4 | Không |
| 4.11 | Mờ chéo sang nền đêm, 300 ms | Ảnh theo ngón tay không trễ; thả tay mà ảnh hở khung thì ảnh trượt về phủ kín khung (`spring.sheet`); Xoay: quay 90° trong 250 ms; Đặt lại: về giữa 250 ms | `haptic.tick` khi chạm mép khung |
| 4.12 | Sheet | Gỡ ảnh: đèn hoa sen mờ chéo vào 300 ms, toast Hoàn tác | Không |
| 4.7 | Khung ảnh, tên, triện bay từ 4.1 | Ô sắm lễ đóng triện | `haptic.toggle` |
| 5.1–5.3 | Đổi tab / nút chuyển; trang dịp lễ: ngày và tên bay từ dòng | Đánh dấu sắm lễ; Mâm mặn / chay: danh sách mờ chéo | `haptic.toggle` |
| 5.4–5.7, 8.1–8.4 | Nút chuyển / đẩy màn | Tìm khi đang gõ | Không |
| 5.8, 5.9, 6.1–6.7 | Màn tĩnh lặng (mục 9) | Khối thu gọn, đổi nền, mục lục | Không |
| 7.1 | Đổi tab | Thẻ treo đung đưa khi nhấn | Không |
| 7.2–7.6 | Icon thẻ bay thành đầu màn | Gõ mõ, tự gõ theo nhịp, đủ mục tiêu | `haptic.tick`, `haptic.confirm` |
| 7.7–7.11 | Màn tĩnh lặng | Mục 7 | `haptic.tick`, `haptic.threshold`, `haptic.confirm` |
| 9.1–9.3 | Đẩy màn / sheet | Chip thời lượng, nghe thử chuông | `haptic.toggle` |
| 9.4–9.8 | Nền chuyển sang đêm, hoa sen chìm, trăng hiện | Mục 9 | Không |
| 9.9, 9.10 | Đẩy màn | Công tắc, chip, thẻ cảnh báo quyền | `haptic.toggle` |
| 10.1–10.9 | Đẩy màn | Hàng danh sách, công tắc | `haptic.toggle` |
| 11.1 | Đẩy màn | Xem trước widget mờ chéo khi đổi | `haptic.toggle` |
| 9.11, 11.2–11.4 | Giao diện của hệ điều hành | Không thuộc app | Không |
| 12.1, 12.4, 12.5 (bản 2) | Thanh đọc to trượt lên từ đáy 250 ms | Câu đang đọc: nền tô đổi chỗ bằng mờ chéo 150 ms, trang tự cuộn để câu nằm ở 1/3 trên; giữa hai biến: vòng đếm ngược chạy đều, hạt nhỏ đổi màu khi xong biến | `haptic.tick` khi xong một biến nếu bật Đếm vào chuỗi hạt |
| 12.2, 12.3, 12.6 (bản 2) | Sheet | Chip, thanh trượt, nghe thử | `haptic.toggle` |

## 11. Android và iOS

| Chỗ | Android | iOS | Nguồn |
|---|---|---|---|
| Vuốt back | Từ Android 15, các hoạt ảnh hệ thống back-to-home, cross-task, cross-activity hiện cho app đã bật predictive back. Trong app dùng `PredictiveBackHandler` để màn thu nhỏ theo tay | Vuốt từ mép trái là cử chỉ back của UIKit. Compose Multiplatform 1.12.0 có mấy bản sửa cho cử chỉ này. Tài liệu Navigation 3 của JetBrains không nói cách nối cử chỉ với `NavDisplay`: thử trên máy khi dựng `AppNavDisplay` | [Android, Predictive back](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture), [CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md), [JetBrains, Navigation 3](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html) |
| `BackHandler`, `PredictiveBackHandler` | Có trong Compose Multiplatform từ 1.8.0, chạy được cả hai nền tảng | Như Android | [CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md) |
| Kính mờ | Làm mờ thật từ Android 12; Android 11 dùng kính đục hơn | Làm mờ thật | [Android, Compose blur](https://developer.android.com/develop/ui/compose/graphics/images/customize), [Haze, Blur](https://github.com/chrisbanes/haze/blob/2.1.0/docs/blur/index.md) |
| Rung | Hằng số `HapticFeedbackConstants`, chọn theo API level (mục 3) | `UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator` | Mục 3 |
| Giảm chuyển động | `Settings.Global.ANIMATOR_DURATION_SCALE` | `UIAccessibility.isReduceMotionEnabled` | Mục 4 |
| Giữ màn hình sáng | `Modifier.keepScreenOn()` | `UIApplication.isIdleTimerDisabled` | Mục 7 |
| Mở app | Màn splash của hệ thống (Android 12 trở lên) rồi tới 1.1 | Launch screen tĩnh rồi tới 1.1 | Mục 6 |
| Sheet, hộp thoại | Vẽ bằng Compose, giống nhau hai bên; back của hệ thống đóng sheet | Vuốt xuống đóng sheet | |
| Bảng chia sẻ, bộ chọn giờ, hỏi quyền | Hoạt ảnh của hệ thống, app không chỉnh | Như Android | |

## 12. Kiểm tra

- Máy thử:
  - một máy Android 11, để kiểm kính đục và mức Giảm;
  - một máy Android 12 trở lên tầm trung;
  - iPhone đời thấp nhất chạy được iOS 17.
- Mức Đầy đủ: đẩy màn, mở sheet, gõ mõ 5 lần mỗi giây, lần hạt liên tục không giật.
- Bật Reduce Motion (iOS) và tắt hiệu ứng động (Android): chụp lại các màn ở mục 10 để thấy đúng bản giảm.
- Rung chỉ thử được trên máy thật.
- Đo kính mờ trên bản release ở máy thật trước khi chốt số lớp làm mờ (mục 4).
- Chuyển động vật lý (mục 13): gõ mõ 8 lần mỗi giây trong 10 giây và để khói nhang chạy 5 phút, khung hình không vượt 16,7 ms trên máy Android 11 và iPhone đời thấp nhất; vật đứng yên thì vòng khung hình dừng hẳn.

## 13. Chuyển động vật lý

Yêu cầu của Khang (28/11/2026): đồ vật trong gian thờ chuyển động như thật. Mục này đặt bốn luật dùng chung, token vật lý, thông số từng vật, bản giảm và ngân sách hiệu năng.

Thông số trong mục này là điểm khởi đầu, sẽ tinh chỉnh lúc code và khi đo trên máy thật (Khang chốt ngày 28/11/2026). Đây không phải việc chặn: dev dùng giá trị hiện tại để dựng, rồi chỉnh theo cảm nhận trên máy và ghi giá trị cuối vào token. Cách làm theo nền tảng, thư viện và giấy phép: `docs/tech-design.md` mục 13.5. Khung hình: [`motion/storyboard-physics.png`](motion/storyboard-physics.png).

### 13.1 Bốn luật dùng chung

- Quán tính: vật không đổi vận tốc tức thì. Hạt, trang kinh, dùi mõ tăng tốc theo lực và giữ đà khi nhả tay.
- Trọng lực: tàn nhang rơi, tua chuỗi hạt rủ xuống, với gia tốc `phys.gravity`.
- Dao động: vật đàn hồi hoặc treo thì dao động quanh chỗ cân bằng.
  - Lò xo: mõ nảy, cánh sen, hạt về nấc.
  - Con lắc: chuông, khánh, tua; chu kỳ T = 2π√(L / g), L là độ dài dây treo.
- Tắt dần: biên độ giảm theo hàm mũ A(t) = A₀·e^(−ζω₀t). Biên độ dưới 0,5 dp hoặc 0,3° thì dừng hẳn, không rung rinh mãi.
- Bước tính: mỗi khung hình lấy thời gian thật của khung (`withFrameNanos`), kẹp dt tối đa 1/30 giây để máy giật một khung thì vật không nhảy, tích phân Euler bán ẩn. Kết quả giống nhau ở màn 60 Hz và 120 Hz.

### 13.2 Token vật lý

| Token | Giá trị | Dùng cho |
|---|---|---|
| `phys.gravity` | 2 400 dp/s² (rơi 40 dp mất khoảng 180 ms) | Tàn nhang, tua |
| `spring.strike` | damping 0.25, stiffness 1500 | Mõ nảy sau cú gõ: khoảng 2 nhịp, yên sau khoảng 300 ms |
| `spring.mallet` | damping 0.5, stiffness 300 | Dùi bật lên rồi về chỗ nghỉ |
| `spring.petal` | damping 0.75, stiffness 60 | Cánh sen nở, khép (vượt đích rất ít) |
| `spring.page` | damping 0.9, stiffness 260 | Trang kinh lật nốt hoặc trở về khi nhả tay |
| `spring.gust` | damping 0.45, stiffness 120 | Lửa nghiêng vì gió rồi về |
| `pendulum.tassel` | L = 28 dp, ζ = 0,08 (T ≈ 0,68 s) | Tua hạt mẫu châu |
| `pendulum.bell` | L = 60 dp, ζ = 0,05, biên độ đầu 6° (T ≈ 1 s) | Chuông, khánh |
| `flame.noise` | Hai dải nhiễu 0,7 Hz và 9 Hz; cao ±6%, rộng ±4%, nghiêng ±3° | Mọi ngọn lửa |
| `smoke` | 8 hạt/s, sống 3,5–5 s, tối đa 48 hạt, bay lên 18–26 dp/s, bán kính 2 → 14 dp, độ đục 0,35 → 0 | Khói nhang |
| `ripple` | 3 vòng cách nhau 90 ms, lan 0 → 80 dp trong 600 ms, đục 0,5 → 0 | Sóng âm mõ, chuông |

`spring.*` dùng cùng tham số damping, stiffness với `spring()` của Compose ([Android, Customize animations](https://developer.android.com/develop/ui/compose/animation/customize)).

### 13.3 Từng vật

**Ngọn lửa** (đèn nến, đèn hoa sen, hoa đăng, đốm lửa đầu nhang)

- Ba lớp: lõi vàng trắng, thân cam, quầng sáng. Gốc lửa dính ở bấc.
- Rung rinh: chiều cao, chiều rộng, góc nghiêng của mỗi lớp là tổng hai dải nhiễu `flame.noise`. Lõi đổi ít hơn thân (70%).
- Quầng sáng đi theo chiều cao lửa nhưng trễ 80 ms. Ánh sáng hắt lên vật gần (mặt bàn thờ, cánh sen, khung ảnh) đổi độ sáng 0,9–1,0 theo cùng tín hiệu.
- Gió: cứ 6–14 giây (ngẫu nhiên) có một cơn gió nhỏ, lửa nghiêng 8–12° rồi về bằng `spring.gust`.
- Màn tĩnh lặng (mục 9) dùng biên độ ×0,6.

**Nhang** (thiền 9.5, bát hương)

- Khói: hạt khói sinh ở đầu nhang theo `smoke`. Mỗi hạt có vận tốc lên, lực nổi giảm dần theo tuổi; trôi ngang theo nhiễu cuộn, càng lên cao trôi càng nhiều. Vẽ thành một dải mềm nối các hạt, mờ ở rìa, để nhìn liền như khói thật.
- Đốm lửa đầu nhang: thở 4 giây (mục 9), thêm lấp lánh nhỏ 1 Hz.
- Cháy và tàn:
  - que ngắn dần đều theo thời gian thiền, vì đây là thông tin thời gian còn lại;
  - tàn dài dần ở đầu que; mỗi khi cháy thêm 18–22% thời lượng (ngẫu nhiên) thì một đoạn tàn gãy;
  - đoạn tàn rơi theo `phys.gravity`, xoay nhẹ; chạm mặt tro trong bát thì nảy một lần (hệ số nảy 0,25), nằm yên rồi mờ dần trong 2 giây.

**Hoa sen nở, khép** (mở app, vào màn, thiền)

- Sáu cánh xoay quanh gốc cánh. Nở: cánh trong trước, cánh ngoài sau, cách nhau 60 ms, `spring.petal`. Khép: ngược lại.
- Đứng yên: mỗi cánh lắc ±1,2°, chu kỳ 6–8 giây, lệch pha nhau.
- Chìm xuống (mục 6) giữ `ease.calm`, không thay bằng vật lý.
- Làm bằng Lottie (13.7): các thông số trên là đặc tả để người thiết kế dựng tệp.

**Gõ mõ** (7.2–7.6)

- Lúc ngón tay chạm xuống là lúc dùi chạm mõ. Không có pha giơ dùi trước cú gõ, để tiếng không trễ. Tiếng, `haptic.tick` và hình cùng một khung (tech-design mục 12: tiếng ra không quá 50 ms sau khi chạm).
- Mõ: nén 4% theo chiều dọc, giãn 2% theo chiều ngang, rồi nảy về bằng `spring.strike`.
- Dùi: từ mặt mõ bật lên tới 14° bằng `spring.mallet`, rồi về chỗ nghỉ cách mặt mõ 10°.
- Sóng âm: `ripple` từ điểm chạm, màu chính.
- Gõ dồn: mỗi cú gõ cộng thêm một xung vào lò xo đang chạy, không đặt lại. Gõ nhanh thì mõ rung liên tục như thật; dùi luôn bắt đầu lại từ mặt mõ.
- Tự gõ (7.3): có pha giơ dùi 120 ms trước nhịp để chạm đúng nhịp; tiếng phát ở khung chạm.

**Chuỗi hạt** (7.7, 7.8)

- Vẫn đếm đúng 1 hạt cho mỗi lần chạm hoặc vuốt (mục 7). Quán tính chỉ là hình.
- Khi tràng hạt trượt một nấc, mỗi hạt đi theo hạt đứng trước qua một lò xo nối (`spring.bead`). Hạt càng xa ngón tay càng trễ, tối đa 40 ms, tạo một gợn nhẹ dọc dây.
- Dây võng thêm 2 dp ở giữa lúc đang trượt rồi căng lại.
- Tua hạt mẫu châu là con lắc `pendulum.tassel`, nhận lực từ gia tốc của hạt mẫu châu. Tròn chuỗi thì tua văng 10° rồi tắt dần.

**Lật trang kinh** (màn đọc 6.x, chế độ "Lật trang" của bản 2; bản 1 giữ cuộn dọc)

- Kéo từ mép phải: góc trang theo ngón tay. Trang cong quanh một trụ đứng bán kính 36 dp; mặt sau trang tối hơn 8%; bóng đổ lên trang dưới đậm theo độ cong.
- Nhả tay: quá 40% bề rộng, hoặc vận tốc trên 800 dp/s, thì lật nốt; không thì trở về. Cả hai dùng `spring.page` với vận tốc lúc nhả.
- Chạm mép phải: lật một trang trong khoảng 420 ms.
- Làm bằng Lottie (13.7): tệp lật trang dựng theo đặc tả trên, progress đi theo ngón tay.

**Chuông** (chuông bắt đầu, kết thúc thiền; chuông chánh niệm 9.9; chuông tròn chuỗi 7.8)

- Thân chuông là con lắc `pendulum.bell`, lắc 6° khi bị đánh rồi tắt dần.
- Thân rung nhẹ: phóng 1 ↔ 1,01 ở 9 Hz, biên độ giảm theo đường bao âm lượng của tệp tiếng. Đường bao đo trước, lưu kèm tệp tiếng, để hình và tiếng tắt cùng lúc.
- Mỗi lần đánh có một `ripple`.

**Hoa đăng trôi** (thắp đèn tưởng niệm F24 ở P2; có thể làm nền thiền)

- Đèn trôi theo dòng nhiễu chậm 4–8 dp/s; nhấp nhô 2–3 dp, chu kỳ 2,5 giây; lắc ±2° là dao động tắt dần được sóng kích lại.
- Gợn nước lan ra quanh đèn mỗi 2–3 giây. Bóng dưới nước lật dọc, đục 25%, méo theo sóng sin.
- Lửa như ngọn lửa ở trên.

### 13.4 Tiếng, rung, hình trong cùng một khung

- Mõ, chuông, hạt: tiếng và rung gọi ở khung có va chạm trong hình. Với thao tác chạm, đó là khung ngón tay chạm xuống (gõ mõ) hoặc nhấc lên (hạt, mục 7).
- Gõ dồn nhanh hơn 120 ms một lần: mỗi tiếng sau nhỏ hơn tiếng trước 6%, không dưới 70%, để không chói tai.

### 13.5 Theo mức chuyển động

| Vật | Đầy đủ | Giảm | Tối thiểu |
|---|---|---|---|
| Ngọn lửa | Như 13.3 | Chỉ thở chậm 4 giây, không gió | Lửa đứng yên |
| Nhang | Khói, tàn rơi, que ngắn dần | Que ngắn dần; không khói, không tàn rơi | Que ngắn dần theo từng giây, không hoạt ảnh |
| Hoa sen | Nở bằng lò xo, thở | Mờ dần vào, không thở | Hiện ngay |
| Mõ | Nén, nảy, dùi, sóng | Mõ lún 2% trong 100 ms, không sóng | Chỉ số đếm đổi; tiếng, rung giữ |
| Chuỗi hạt | Gợn dọc dây, tua | Hạt đổi chỗ ngay (mục 7) | Như Giảm |
| Lật trang | Trang cong | Trượt ngang 150 ms | Đổi trang ngay |
| Chuông | Lắc, rung, sóng | Một vòng sóng mờ | Không |
| Hoa đăng | Trôi, nhấp nhô, gợn nước | Đứng yên, lửa thở | Đứng yên |

Chế độ tiết kiệm pin của máy cũng hạ về mức Giảm: Android `PowerManager.isPowerSaveMode()` ([Android, PowerManager](https://developer.android.com/reference/android/os/PowerManager#isPowerSaveMode())), iOS `ProcessInfo.isLowPowerModeEnabled` ([Apple, isLowPowerModeEnabled](https://developer.apple.com/documentation/foundation/processinfo/islowpowermodeenabled)).

### 13.6 Ngân sách hiệu năng

- Mỗi màn tối đa: một hệ hạt (khói, tối đa 48 hạt), hai vật lò xo đang chạy cùng lúc, một shader (quầng lửa).
- Vẽ ở pha vẽ (`Canvas`, `drawBehind`, `graphicsLayer`) và đọc trạng thái trong lambda vẽ, để mỗi khung không phải dựng lại composable ([Android, Compose performance, defer reads](https://developer.android.com/develop/ui/compose/performance/bestpractices)).
- Dừng vòng khung hình khi màn không hiện, khi app vào nền, và khi mọi vật đã đứng yên (13.1).
- Mỗi màn chỉ một Lottie chạy cùng lúc (13.7).
- Cách kiểm ở mục 12.

### 13.7 Lottie hay code

Compottie (Lottie trên Compose Multiplatform, chạy Android và iOS: [README 2.3.3](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md)) có trong bản 1, Khang chốt ngày 28/11/2026. Cách dùng, quy tắc làm tệp: `docs/tech-design.md` mục 13.5.

- Lottie: chuyển động có kịch bản cố định, người thiết kế làm và chỉnh mà không sửa code: hoa sen nở, khép; đèn hoa sen thắp ở màn mở app; triện đóng dấu (sắm lễ, đủ mục tiêu); lật trang (progress đi theo ngón tay, nhả tay thì `spring.page` đẩy tới 0 hoặc 1); thắp hoa đăng (P2).
- Code: chuyển động phản hồi thao tác hoặc chạy theo thời gian thật: mõ và dùi, chuỗi hạt và tua, khói và tàn nhang, chuông theo đường bao âm, gió thổi lửa (13.3).
- Bản giảm của Lottie: mức Giảm và Tối thiểu không chạy, vẽ khung cuối (trạng thái đứng yên); lật trang theo bảng 13.5. Máy yếu và chế độ tiết kiệm pin như mức Giảm.

## Nguồn

Đọc ngày 28/11/2026.

- Android:
  - [Customize an image: blur (Compose)](https://developer.android.com/develop/ui/compose/graphics/images/customize)
  - [HapticFeedbackConstants](https://developer.android.com/reference/android/view/HapticFeedbackConstants)
  - [Add support for the predictive back gesture](https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture)
  - [Settings.Global, ANIMATOR_DURATION_SCALE](https://developer.android.com/reference/android/provider/Settings.Global#ANIMATOR_DURATION_SCALE)
  - [Keep the screen on](https://developer.android.com/develop/background-work/background-tasks/awake/screen-on)
  - [Splash screens](https://developer.android.com/develop/ui/views/launch/splash-screen)
  - [Shared elements in Compose](https://developer.android.com/develop/ui/compose/animation/shared-elements)
  - [Customize animations (spring)](https://developer.android.com/develop/ui/compose/animation/customize)
  - [Compose performance best practices](https://developer.android.com/develop/ui/compose/performance/bestpractices)
  - [PowerManager.isPowerSaveMode](https://developer.android.com/reference/android/os/PowerManager#isPowerSaveMode())
  - [MotionTokens.kt (androidx, commit 76990c6, 24/11/2026)](https://github.com/androidx/androidx/blob/76990c62ac531d3642e624e35eeadfe2298505b7/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/MotionTokens.kt)
- Apple:
  - [UIImpactFeedbackGenerator](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator)
  - [UIImpactFeedbackGenerator.FeedbackStyle](https://developer.apple.com/documentation/uikit/uiimpactfeedbackgenerator/feedbackstyle)
  - [UISelectionFeedbackGenerator](https://developer.apple.com/documentation/uikit/uiselectionfeedbackgenerator)
  - [UINotificationFeedbackGenerator](https://developer.apple.com/documentation/uikit/uinotificationfeedbackgenerator)
  - [isReduceMotionEnabled](https://developer.apple.com/documentation/uikit/uiaccessibility/isreducemotionenabled)
  - [isIdleTimerDisabled](https://developer.apple.com/documentation/uikit/uiapplication/isidletimerdisabled)
  - [Specifying your app's launch screen](https://developer.apple.com/documentation/xcode/specifying-your-apps-launch-screen)
  - [ProcessInfo.isLowPowerModeEnabled](https://developer.apple.com/documentation/foundation/processinfo/islowpowermodeenabled)
- JetBrains:
  - [Compose Multiplatform CHANGELOG](https://github.com/JetBrains/compose-multiplatform/blob/master/CHANGELOG.md) (1.7.0, 1.8.0, 1.12.0, 1.13.0-beta02)
  - [Navigation 3 in Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html)
- Thư viện Compottie (bản 2.3.3):
  - [README](https://github.com/alexzhirkevich/compottie/blob/2.3.3/README.md)
- Thư viện Haze (bản 2.1.0):
  - [Release 2.1.0](https://github.com/chrisbanes/haze/releases/tag/2.1.0)
  - [README](https://github.com/chrisbanes/haze/blob/2.1.0/README.md)
  - [Blur](https://github.com/chrisbanes/haze/blob/2.1.0/docs/blur/index.md)
  - [Performance](https://github.com/chrisbanes/haze/blob/2.1.0/docs/performance.md)
