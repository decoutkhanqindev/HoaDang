# F05. Nhắc mùng 1, rằm và dịp lễ (và nội dung thông báo chung)

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F05; mục 8 (ma trận nhắc, ưu tiên); F04 (nhắc giỗ dùng cùng hạ tầng) |
| Bản | 1 |
| Module | `ReminderPlanner` / `PlanRemindersUseCase` ở `core:domain`; `ReminderManager` ở `core:platform`; receiver, kênh thông báo ở `androidApp`; xử lý chạm thông báo ở `shared` (`LaunchTarget`) |
| Design | [`spec/flow-11-widgets-notifications.md`](../spec/flow-11-widgets-notifications.md) mục 11.4; cài đặt ở flow-10 (10.3, 10.4), lần đầu ở flow-01 (1.5) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Nhắc mùng 1, rằm lúc 18:00 hôm trước (tuỳ chọn thêm 6:00 trong ngày), dịp lễ trước 7 và 1 ngày; chạm thông báo mở đúng bài khấn; không quá 2 lời nhắc loại này một ngày (PRD F05).

## User flow

1. Cho quyền ở 1.5 (hoặc 2.8, 10.3) → nhắc bật theo mặc định.
2. Tới giờ: thông báo hiện (11.4) → chạm → 5.8 bài khấn của ngày đó / 5.2 dịp lễ / 4.7 ngày giỗ; "Tụng kinh" → 8.1.
3. Đổi giờ, tắt từng loại, từng dịp ở 10.3, 10.4 → lịch đặt lại ngay.

## Logic (không có màn riêng)

### `ReminderPlanner` (hàm thuần, `core:domain`)

- Vào: hôm nay và giờ hiện tại (múi giờ của máy), `ReminderSettings` (model của domain, `core:data` map từ `NotificationPrefs`; rule `architecture.md`), danh sách ngày giỗ (`AnniversaryReminder` của từng người), sự kiện (`EventReminder`), dịp lễ (`occasions.json` + `occasionEnabled`), mùng 1 / rằm (âm lịch tính theo UTC+7, giờ nhắc theo giờ của máy; PRD NFR-09).
- Ra: `List<PlannedNotification>` theo shared-data mục 6 (`id` ổn định theo loại + đối tượng + ngày, giờ đặt, loại, ngày được nhắc, tên, `target: NotificationTarget`), trong khoảng đủ cho ngân sách. Domain không biết `LaunchTarget`, kênh, chuỗi giao diện (quy tắc phụ thuộc của Clean Architecture).
- Luật:
  - Ưu tiên khi đụng giới hạn: giỗ → dịp lễ → mùng 1 / rằm (tech-design mục 10, PRD mục 8.2).
  - Không quá 2 lời nhắc mùng 1 / rằm / dịp lễ trong một ngày (không tính chuông, PRD F05): cùng ngày có rằm và dịp lễ trùng ngày (vd Vu Lan là rằm tháng 7) thì gộp thành một thông báo của dịp lễ.
  - Không đặt mốc đã qua; đổi múi giờ thì tính lại (shared-data T11).
  - iOS: tổng ≤ 64 thông báo chờ, giữ chỗ cho lần gần nhất của mỗi ngày giỗ (shared-data quyết định 4).
- `ReminderManager` ghép chữ thông báo từ chuỗi giao diện + `VnFormat` (bảng 11.4 của flow-11), chọn kênh và nút theo loại, đổi `NotificationTarget` sang `LaunchTarget`; tên người chỉ là dữ liệu trên máy.

### `ReminderManager` (Android / iOS)

- `apply(plan)`: đặt mới, huỷ cái không còn, giữ cái trùng `id` (shared-platform P1).
- Android: báo thức không chính xác (`setAndAllowWhileIdle`), receiver dựng thông báo theo kênh; đặt lại sau khi khởi động máy, đổi giờ, đổi múi giờ (`RECEIVE_BOOT_COMPLETED`, tech-design mục 10). iOS: `UNCalendarNotificationTrigger` một lần cho từng mốc.
- Cài interface `ReminderScheduler` của domain: `reschedule()` gọi `PlanRemindersUseCase(now)` rồi `apply`. UseCase gọi `reschedule()` khi lưu / xoá ngày giỗ, sự kiện, khôi phục sao lưu, cập nhật gói nội dung; nơi khác gọi thẳng Manager khi mở app, đổi cài đặt nhắc, cho quyền, khởi động lại máy, đổi giờ / múi giờ (Android).

### Chạm thông báo

- Android: `PendingIntent` mang `LaunchTarget` (extra được kiểm như dữ liệu ngoài; skill `android-intent-security`); iOS: `userInfo` của thông báo → `LaunchTarget`.
- Nút "Tụng kinh": action của thông báo → `LaunchTarget.Sutras` (iOS: category có action; Android: action của notification).
- Gửi `notification_open` (`type` `ram_mung1` / `occasion` / `gio` / `bell`, `occasion_id`) và `app_open(source = notification)`.

## Dữ liệu

- `NotificationPrefs` (shared-data mục 4): `isMoonDaysEnabled`, `moonDayTime = 18:00`, `isMoonDayMorningEnabled`, `isOccasionsEnabled`, `occasionEnabled`, `occasionDaysBefore = [7, 1]`, `occasionTime = 09:00`, `isAnniversariesEnabled`.
- `occasions.json` (`isReminderDefault`, `prayerIds`), bài khấn mùng 1 / rằm.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Quyền | `POST_NOTIFICATIONS` (13+) | Hỏi một lần |
| Đặt lịch | Báo thức không chính xác (lệch vài phút được, PRD F05) | Thông báo hẹn giờ, ≤ 64 chờ |
| Khởi động lại máy | Đặt lại (`RECEIVE_BOOT_COMPLETED`) | Hệ điều hành giữ |
| Nút trên thông báo | Action | Category + action |
| Kênh | "Nhắc mùng 1, rằm", "Nhắc dịp lễ", "Nhắc giỗ" (tắt riêng được) | Không có kênh |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `notification_open` | Chạm thông báo / nút | `type`, `occasion_id` (dịp lễ) |

## Tiêu chí chấp nhận

1. Độ tin cậy như F04: ≥ 99% tới đúng ngày trong thử nghiệm 7 ngày (PRD F05, F04).
2. Không quá 2 lời nhắc mùng 1 / rằm / dịp lễ trong một ngày (PRD F05).
3. Nội dung ghi rõ ngày ("Mai là rằm tháng 10, thứ Năm"); chạm mở bài khấn của ngày đó (PRD F05).
4. Tắt một loại hay một dịp thì không còn thông báo của loại đó.

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | `ReminderPlanner`, `PlanRemindersUseCase` | `core:domain` (package `calendar`), Repository, `occasions.json` | T11, F05-1 … F05-4 | `/code-review`, `/simplify` |
| 2 | `ReminderManager` Android (receiver, kênh, khởi động lại) và iOS | `core:platform`, `androidApp`, `iosApp` | P1–P4, F05-5, F05-6 | `/code-review`, `/simplify`; tuỳ chọn: ANR (receiver, đặt lịch); skill `android-intent-security`, `android-permissions-security` cho `androidApp` |
| 3 | Chạm thông báo → `LaunchTarget`, `notification_open` | `shared` | U11, F05-7 | `/code-review`, `/simplify` |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F05-1 | `Unit` | Hôm nay 08/12/2026 17:00, mặc định | Mốc 08/12 18:00 "Mai là mùng 1 tháng 11, thứ Tư" → `Prayer(mùng 1, 2026-12-09)` |
| F05-2 | `Unit` | Ngày rằm trùng dịp lễ (Vu Lan, rằm tháng 7); ngày có rằm + dịp lễ khác + bật 6:00 | Một thông báo của dịp lễ; không quá 2 thông báo trong ngày |
| F05-3 | `Unit` | Tắt mùng 1 / rằm; tắt riêng Tết ông Công ông Táo | Không còn mốc loại đó / dịp đó |
| F05-4 | `Unit` | Bây giờ 18:05 ngày có mốc 18:00; đổi múi giờ sang +09:00 | Không đặt mốc đã qua; mốc tính lại theo giờ máy, ngày âm vẫn theo UTC+7 |
| F05-5 | `Máy ảo · drive` | Đặt mốc gần (dữ liệu mẫu có giỗ mai) rồi chờ | Thông báo đúng chữ, đúng kênh (`dumpsys notification`) |
| F05-6 | `Máy ảo · drive` | Mở từ thông báo khi app tắt và khi đang mở (công thức của just-test) | Đúng màn, back về đúng chỗ. iOS: `iOS · XCUITest` |
| F05-7 | `UI JVM` (module `shared`, `FakeAnalytics`) | `LaunchTarget.Prayer` khi app đang ở tab Lịch | Back stack `[Main, Prayer]`; `notification_open`, `app_open` mỗi cái một lần |
| F05-8 | `Máy thật` | 7 ngày trên ma trận máy (P2) | ≥ 99% đúng ngày |
