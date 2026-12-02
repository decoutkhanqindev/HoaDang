# Spike M4: báo thức, chuông, widget trên Android (máy nhà, 01–02/12/2026)

Spike của M4 nhóm 2 (`build-plan.md` mục M4; tech-design mục 17 bước 4). Kết quả dùng cho `BellManager` (bước 4) và `WidgetManager` (bước 6).

## Cách làm

- Bản sao tạm ngoài repo: git worktree `../spike-m4` từ `11d2727`, app id `com.decoutkhanqindev.hoadang.spike`. Chỉ bản sao có thêm tạm `USE_EXACT_ALARM`, `SCHEDULE_EXACT_ALARM` (`maxSdkVersion="32"`), `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` và thư viện Glance. Repo không đổi.
- AVD `hoadang` (Android 37, x86_64). Tiếng chuông tạm sinh bằng script (WAV 2,5 giây, không vướng bản quyền).
- Có tiếng hay không: đọc nhật ký phát của `adb shell dumpsys audio` (player `started` → `releasing`, mục "Hardening enforcement").
- Doze: rút sạc giả (`dumpsys battery unplug`), tắt màn, `dumpsys deviceidle force-idle`. Tua giờ: `adb shell cmd alarm set-time <ms>` (không cần root).

## Kết quả trên AVD

| Ca | Cách | Kết quả |
|---|---|---|
| a1. Quyền báo thức chính xác | Cài mới, khai `USE_EXACT_ALARM` | `canScheduleExactAlarms()` = true, không phải xin; báo thức ghi `exactAllowReason=policy_permission` |
| a2. Chuông lúc app ở nền, màn tắt, Doze | `setExactAndAllowWhileIdle`, 4 cách phát | Thông báo kênh `USAGE_NOTIFICATION_EVENT`: kêu đủ (hệ thống phát). Thông báo kênh `USAGE_ALARM`: kêu đủ. App tự phát (`MediaPlayer`, `USAGE_MEDIA`): bị `AudioHardening` tắt tiếng. App tự phát `USAGE_ALARM`: cũng bị tắt tiếng, dù có quyền báo thức chính xác |
| a3. Nhịp dày trong Doze | 4 báo thức cách 13 giây; 5 báo thức cách 60 giây | Đều đúng giờ, trễ ≤ 21 ms. App ở nhóm chờ `WORKING_SET` (lệnh ép xuống `rare` không ăn). Hằng số `AlarmManager` của bản này: `allow_while_idle_quota=72` mỗi giờ, `allow_while_idle_compat_quota=7` cho app target cũ |
| b. Chuông giữa buổi thiền bằng foreground service | `mediaPlayback`, khởi động lúc app đang hiện rồi về nền, màn tắt, Doze; `SoundPool` 4 chuông cách 30 giây, không giữ `WAKE_LOCK` | Đủ 4 tiếng, không bị tắt tiếng, trễ ≤ 149 ms |
| c. Widget đổi ngày lúc 0:00 | Glance; báo thức nửa đêm `setExactAndAllowWhileIdle` → `updateAll`; receiver manifest nghe `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED` | Báo thức tới 00:00:00.009 (Doze), widget hiện ngày mới. `TIME_SET` tới receiver. `DATE_CHANGED` không tới receiver khai trong manifest |
| d. Độ trễ gõ mõ | | Chưa làm: cần máy thật tầm trung |

## So với tài liệu

Tách: nguồn nói / quan sát trên AVD / suy luận.

- Doze:
  - Nguồn: `setAndAllowWhileIdle()` và `setExactAndAllowWhileIdle()` không bắn quá một lần mỗi 9 phút cho mỗi app ([Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)).
  - Quan sát: trên API 37 có 5 lần trong 5 phút, đều đúng giờ; quota hệ thống là 72 lần mỗi giờ.
  - Hai bên lệch nhau. Chưa kiểm API 30–32 (minSdk 30), nên chưa bỏ giới hạn 9 phút cho máy cũ.
- Âm thanh nền Android 17:
  - Nguồn: phát âm thanh khi app ở nền cần activity đang hiện, hoặc foreground service không phải `SHORT_SERVICE`. App target 37 cần thêm foreground service có quyền "while-in-use". Yêu cầu này được miễn nếu app có quyền báo thức chính xác và phát `USAGE_ALARM` ([Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)).
  - Quan sát: app tự phát `USAGE_ALARM` khi không có foreground service vẫn bị tắt tiếng, khớp với điều kiện chung "activity hoặc foreground service".
  - Trang này không nói gì về âm thanh của thông báo. Quan sát: âm thanh thông báo không bị ảnh hưởng.
  - Lệnh kiểm `adb shell cmd audio set-enable-hardening` trong trang không có trên bản AVD này; lệnh đúng là `set-hardening` / `clear-hardening`. Các ca trên chạy với mặc định (không ghi đè), mặc định đã chặn.
- Báo thức chính xác:
  - Nguồn: `USE_EXACT_ALARM` khai được khi target Android 13 (API 33) trở lên, cấp tự động, người dùng không thu hồi được, có chính sách Google Play riêng. `SCHEDULE_EXACT_ALARM` cần khi target Android 12 trở lên, do người dùng cấp, và không cấp sẵn cho bản cài mới target API 33 trở lên ([Schedule alarms](https://developer.android.com/develop/background-work/services/alarms)).
  - `setAlarmClock()`: hệ thống thoát Doze để chạy, không dời giờ (cùng trang, và trang Doze).
- Foreground service:
  - Nguồn: `mediaPlayback` cần `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, không cần quyền lúc chạy.
  - Nguồn: `shortService` chỉ chạy khoảng 3 phút.
  - Nguồn: app target Android 14 trở lên phải khai loại foreground service trên Play Console ([Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)).
- Kênh thông báo: tạo xong thì không đổi được hành vi của kênh ([Create and manage notification channels](https://developer.android.com/develop/ui/views/notifications/channels)). Vì vậy mỗi tiếng chuông một kênh, như flow-09 đã ghi.
- Glance:
  - Nguồn: `update`, `updateAll` là hàm suspend, nên gọi ngoài luồng chính; `updatePeriodMillis` cập nhật tối đa 30 phút một lần ([Manage and update GlanceAppWidget](https://developer.android.com/develop/ui/compose/glance/glance-app-widget)).
  - Nguồn: `GlanceAppWidgetManager.getGlanceIds` trả widget đang đặt của một provider ([GlanceAppWidgetManager](https://developer.android.com/reference/kotlin/androidx/glance/appwidget/GlanceAppWidgetManager)).
  - Các trang không nói cách đổi ngày lúc 0:00.

## Đề xuất (của Claude, chờ Khang duyệt)

1. **Quyền khai ở `androidApp`** (`CLAUDE.md`: thêm quyền phải hỏi):
   - `USE_EXACT_ALARM`: đã chốt ở tech-design mục 18 việc 6.
   - `SCHEDULE_EXACT_ALARM` kèm `android:maxSdkVersion="32"`, cho máy API 31–32. Đây là suy luận: `USE_EXACT_ALARM` chỉ có từ API 33 mà minSdk là 30, trong khi trang nguồn không ghi mẫu `maxSdkVersion`. Chưa kiểm trên API 31–32.
   - Không thêm foreground service, `WAKE_LOCK` nếu chọn phương án A dưới đây.
2. **Chuông khi màn tắt (chánh niệm và giữa buổi thiền), phương án A:** thông báo hẹn giờ bằng `setExactAndAllowWhileIdle`, âm thanh do kênh thông báo phát. Giữ quyết định ở tech-design mục 10; spike xác nhận được trên API 37.
   - Phương án B (foreground service `mediaPlayback` suốt buổi thiền) chạy được, nhưng phải thêm 2 quyền, khai trên Play Console, và chưa biết có đúng giờ trên máy thật không (CPU ngủ thật, có thể cần `WAKE_LOCK`). Chỉ dùng B khi lượt kiểm P5 trên máy thật cho thấy A trễ.
   - Chuông giữa buổi cách 5 phút (12 lần mỗi giờ) nằm trong quota 72 lần của API 37. Máy cũ theo giới hạn 9 phút thì có thể trễ, cần kiểm khi có AVD API 30 hoặc máy thật. Dự phòng là `setAlarmClock` (thoát Doze được, nhưng hiện icon báo thức trên thanh trạng thái).
3. **Kênh chuông dùng `USAGE_NOTIFICATION_EVENT` hay `USAGE_ALARM`:** khác nhau ở luồng âm lượng và cách hệ thống xử lý chế độ im lặng. Cần Khang chọn cho từng loại: chuông chánh niệm cả ngày, chuông của buổi thiền người dùng vừa bật.
4. **Widget đổi ngày:**
   - Đặt báo thức 0:00 bằng `setExactAndAllowWhileIdle` (đã có quyền ở mục 1).
   - Nghe `TIME_SET`, `TIMEZONE_CHANGED`; đặt lại lịch khi mở app và khi khởi động máy.
   - Không dùng `DATE_CHANGED`, `updatePeriodMillis`.
   - `WidgetManager` ở `core:platform` không biết class widget (class nằm ở `androidApp`), nên gọi qua `AndroidEntryPoints` hoặc broadcast tới receiver của app. Chốt ở bước 6.

## Chưa kiểm

- Máy thật (CPU ngủ thật, hãng chặn chạy nền): P2, P5, độ đúng giờ của foreground service khi không giữ `WAKE_LOCK`.
- API 30–32: chưa có system image; câu hỏi tải image API 30 vẫn chờ.
- Widget với `TIMEZONE_CHANGED` và với khởi động lại máy.
- Ca d (độ trễ gõ mõ).

## Nguồn (đọc 01/12/2026)

| Trang | Cập nhật | Dùng cho |
|---|---|---|
| [Schedule alarms](https://developer.android.com/develop/background-work/services/alarms) | 19/11/2026 | Quyền báo thức chính xác, `setExact*`, `setAlarmClock` |
| [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby) | 22/10/2026 | Giới hạn 9 phút, báo thức trong Doze |
| [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio) | 19/11/2026 | Âm thanh nền Android 17 |
| [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types) | 19/11/2026 | `mediaPlayback`, `specialUse`, `shortService` |
| [Manage and update GlanceAppWidget](https://developer.android.com/develop/ui/compose/glance/glance-app-widget) | 13/11/2026 | Cập nhật widget |
| [Create and manage notification channels](https://developer.android.com/develop/ui/views/notifications/channels) | 19/11/2026 | Kênh không đổi sau khi tạo |
| [GlanceAppWidgetManager](https://developer.android.com/reference/kotlin/androidx/glance/appwidget/GlanceAppWidgetManager) | (không đọc ngày) | `getGlanceIds` |
