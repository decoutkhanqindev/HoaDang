---
paths:
  - "**/androidMain/**"
  - "**/iosMain/**"
  - "androidApp/**"
  - "iosApp/**"
  - "core/platform/**"
---

# Code theo nền tảng

Lý do và nguồn: `docs/tech-design.md` mục 10–12.

## Chung

- Logic chung (tính lịch nhắc, dựng dữ liệu widget, chọn âm thanh) ở `commonMain`; phần nền tảng chỉ thực thi.
- Manager nền tảng: `interface XxxManager` ở `commonMain`, `AndroidXxxManager` ở `androidMain`, `IosXxxManager` ở
  `iosMain`, nối trong `platformModule`.
- Thêm permission (AndroidManifest, Info.plist, entitlement, background mode) phải hỏi trước.

## Thông báo và báo thức

- Bộ tính lịch nhắc ở `core:domain` cho ra danh sách (thời điểm, loại, nội dung, cần đúng phút?) theo thứ tự ưu tiên: giỗ
  → dịp lễ → mùng 1 / rằm → chuông chánh niệm.
- Android:
  - xin `POST_NOTIFICATIONS` sau màn giải thích;
  - nhắc thường dùng báo thức không chính xác; chỉ chuông dùng báo thức chính xác (`USE_EXACT_ALARM`, dự phòng
    `SCHEDULE_EXACT_ALARM` và xin khi người dùng bật chuông);
  - khoảng cách chuông ≥ 15 phút (giới hạn Doze 9 phút);
  - đặt lại toàn bộ sau khi khởi động máy, đổi giờ, đổi múi giờ;
  - receiver khai ở `androidApp`.
- iOS:
  - tổng số thông báo đang chờ ≤ 64; chuông chánh niệm dùng tối đa 32 chỗ;
  - chỉ lên lịch khoảng gần nhất và lên lại mỗi lần mở app;
  - lặp dùng `UNCalendarNotificationTrigger(repeats = true)`;
  - âm thanh thông báo < 30 giây.
- Chuông khi màn hình tắt phát bằng âm thanh của thông báo (kênh thông báo / `UNNotificationSound`), không phát bằng
  player của app (Android 17 chặn app phát âm thanh từ nền nếu không có foreground service).

## Widget

- Widget chỉ đọc "ảnh chụp dữ liệu" do `core:data` dựng sẵn (khoảng 60 ngày tới); không chạy thuật toán âm lịch trong
  widget.
- Android: Glance trong `androidApp`; tự đặt lịch cập nhật lúc 0:00 (không dựa vào `updatePeriodMillis`).
  Glance vẽ từ model hiển thị `WidgetRender` (`shared/androidMain`, dựng từ ảnh chụp) vì `androidApp` không thấy
  `core:domain`; chạm dùng `GlanceModifier.clickable(actionStartActivity(…))` (không có debounce như `Modifier.onClick`).
- iOS: Widget Extension viết SwiftUI trong `iosApp`, đọc JSON trong App Group do `iosMain` ghi; timeline một mục cho
  mỗi nửa đêm.
- Dữ liệu đổi (thêm giỗ, đổi cài đặt widget) → ghi lại ảnh chụp + yêu cầu widget cập nhật.

## Âm thanh

- Âm ngắn (mõ, chuông, khánh): nạp trước, phát chồng được, độ trễ thấp; chạy khi app đang hiện.
- iOS: tuỳ chọn "kêu cả khi gạt im lặng" = audio session category `playback`.
- Phát nền chỉ khi thật sự đang phát (bản 2): Android dùng Media3 `MediaSessionService` + foreground service
  `mediaPlayback`; iOS bật background mode audio.

## Kotlin/Native (`iosMain`)

- Gọi hàm Objective-C có từ hai tham số: tính trước mọi lời gọi `suspend` (`getString`, `readBytes`…) ra biến. Kotlin/Native
  đổi `String` sang `NSString` autorelease theo thứ tự tham số; coroutine treo giữa chừng thì pool bị xả, app crash
  `EXC_BAD_ACCESS` (gặp ở M-iOS 08/12/2026, `tools/check-rules.sh`).
- UIKit chỉ chạy trên `Dispatchers.Main`; delegate gán cho UIKit (tham chiếu weak) giữ trong field tới khi xong.
- Lớp con `NSObject` (delegate) chỉ cài protocol: không cài interface Kotlin (`Tag`), không có field trong companion;
  logic và log để ở class / object Kotlin bao ngoài.
- JSON dựng từ `Map` Kotlin qua `NSJSONSerialization`: `Boolean` luôn ra `0` / `1` (Kotlin/Native đổi giá trị sang
  kiểu số riêng khi qua Objective-C, kể cả `NSNumber.numberWithBool`); bên đọc (Swift) phải nhận cả số lẫn `true` / `false`.
- Chưa chắc tên hàm cinterop thì tra `klib dump-metadata` của framework trong `~/.konan`; không gọi selector bằng
  `NSSelectorFromString` / `objc_msgSend`.

## Swift (`iosApp`)

- Swift chỉ cho phần Kotlin không làm được: `@main` App, Widget Extension. Delegate thông báo viết bằng Kotlin
  (`IosEntryPoints`, shared-platform quyết định 18), không cần `AppDelegate`. Logic nghiệp vụ vẫn ở Kotlin.
- Không comment (chỉ `// TODO:`), như Kotlin.
