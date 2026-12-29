# Kiến trúc

Clean Architecture + MVI theo Aodamn, nhưng ranh giới layer là module Gradle: import sai thì compiler chặn. Lý do và sơ đồ:
`docs/tech-design.md` mục 3–4.

## Module

| Module | Chứa | Được phụ thuộc vào |
|---|---|---|
| `core:common` | `CoroutineExt`, `Tag` + log, thời gian, bỏ dấu tiếng Việt, interface analytics, `HapticToken` và `MotionLevel` (token rung, mức chuyển động dùng chung của `core:designsystem` và `core:platform`) | Không module nào của app |
| `core:domain` | Model nghiệp vụ, interface `XxxRepository`, `XxxUseCase`, bộ tính lịch nhắc; package `calendar`: âm lịch, can chi, tiết khí, bộ tính lịch vạn sự | `core:common` |
| `core:database` | Room 3: entity, DAO, migration | `core:common` |
| `core:datastore` | `DataStoreManager`, `XxxPrefs` | `core:common` |
| `core:content` | Đọc gói nội dung đóng gói và bản cập nhật, chỉ mục tìm kiếm | `core:common` |
| `core:data` | `XxxRepositoryImpl`, mapper, dựng dữ liệu cho widget | `core:domain`, `core:database`, `core:datastore`, `core:content`, `core:common` |
| `core:platform` | Manager phụ thuộc nền tảng (nhắc, âm thanh, rung, chia sẻ, mở cài đặt, quyền thông báo, widget) | `core:domain`, `core:common` |
| `core:designsystem` | Theme, `AppXxx`, `AppModifiers`, icon, font | `core:common` |
| `core:ui` | `BaseViewModel`, `LaunchedWithLifecycleEffect`, `LocalTag` / `AppTagProvider`, `NavExt`, `AnalyticsExt` (event nhiều feature cùng gửi), bảng chọn ngày dùng chung `DatePickerSheet` + `DatePickerUiModel` | `core:domain` (bảng chọn ngày; Khang chốt 19/12/2026), `core:designsystem`, `core:navigation`, `core:common` |
| `core:navigation` | `AppDestination` (sealed, mọi màn) | Không module nào của app |
| `feature:*` | Presentation của một nhóm màn | `core:domain`, `core:ui`, `core:designsystem`, `core:navigation`, `core:common`, Manager của `core:platform` |
| `shared` | `App()`, `AppNavDisplay`, `initKoin()`, framework iOS | Mọi module trên |
| `androidApp` | `Application`, `MainActivity`, receiver, widget Glance | `shared`, `core:data`, `core:platform` |
| `iosApp` | SwiftUI App, Widget Extension | Framework của `shared` |

- `feature:*` KHÔNG phụ thuộc `core:data`, `core:database`, `core:content`, hay feature khác. Mở màn của feature khác: phát
  Effect, Screen đẩy `AppDestination` tương ứng.
- Thêm module mới phải hỏi user, rồi cập nhật bảng này và `docs/tech-design.md` mục 3.

## Layer

- `core:domain` thuần Kotlin, chỉ có `commonMain`: KHÔNG Compose, Koin, Room, DataStore, Ktor, kotlinx-serialization,
  không `androidx.*` (trừ annotation thuần nếu thật cần).
- `core:data` / `core:database` / `core:datastore` / `core:content`: KHÔNG Compose UI, không import presentation. Riêng
  `core:content` có plugin Compose + `components-resources` chỉ để đọc gói nội dung đóng gói (`Res.readBytes`), không có
  `@Composable` (Khang chốt 29/11/2026). `core:platform` cũng vậy: đọc chuỗi thông báo dùng chung cho Android và
  iOS (Khang chốt 30/11/2026), và có `compose-ui` chỉ để `PortraitManager` trả `ImageBitmap` của ảnh chân dung
  (`loadForCrop`, `load`); không có `@Composable` (Khang chốt 02/12/2026).
- Presentation (`feature:*`, `core:ui`): dùng UseCase và Manager; KHÔNG Repository Impl, DAO, DataSource.
- `commonMain` KHÔNG import `android.*`, `platform.*` (iOS), `java.*`. API nền tảng chỉ ở `androidMain` / `iosMain` /
  `androidApp` / `iosApp`.

## Luồng dữ liệu

- Dữ liệu nghiệp vụ (âm lịch, ngày giỗ, sự kiện, nội dung, phiên tu tập): ViewModel → UseCase → Repository. Interface ở
  `core:domain`, Impl ở `core:data`, nối ở Koin module của `core:data`.
- Hạ tầng app-shell (nhắc, âm thanh, rung, chia sẻ, mở cài đặt hệ thống, quyền, widget): đi qua `XxxManager`, inject
  thẳng nơi dùng, không bọc UseCase / Repository.
- Cài đặt (presentation đọc / ghi, hoặc UseCase cần làm đầu vào): domain khai `XxxSettingsRepository` trả model
  domain tối thiểu (vd `AppShellSettings`, `ReminderSettings`): đọc bằng `Flow` (màn theo dõi) hoặc hàm `suspend` (UseCase
  một lần); ghi bằng hàm `suspend` đặt theo việc (vd `hideReminderCardUntil`), không lộ `XxxPrefs`. Impl ở `core:data` map
  từ `XxxPrefs` qua `DataStoreManager`; presentation đi qua UseCase như dữ liệu nghiệp vụ. Feature không phụ thuộc
  `core:datastore`; chỉ `core:data` và `shared` dùng `DataStoreManager` (ADR-002, `plans/architecture-review-2026-12-01.md`;
  Khang duyệt 01/12/2026).
- UseCase cần kích hạ tầng sau khi ghi (đặt lại nhắc, chuông, widget, chuyển ảnh) thì gọi interface do `core:domain` khai
  (vd `ReminderScheduler`); Manager ở `core:platform` cài interface đó, nối trong `platformModule`. Domain không nhắc tới
  tên nào của vòng ngoài (quy tắc phụ thuộc của Clean Architecture; Khang chốt 28/11/2026).
- Âm lịch (package `calendar` của `core:domain`): ViewModel được gọi hàm thuần rẻ cho một ngày hoặc một giá trị
  (`hourChi`, `yearCanChi`, `dayOf`, tên can chi); lưới tháng / năm và tra tháng âm đi qua UseCase để dùng bộ đệm
  của `CalendarRepositoryImpl` và chạy ngoài luồng chính (ADR-001).
- Qua biên layer phải map: entity / DTO / nội dung → model domain (mapper ở `core:data`) → `XxxUiModel` (`toUiModel()` ở
  `feature:*/presentation/model/`).

## Manager

- Manager = 1 class `XxxManager`, Koin `single`, tự tạo scope `SupervisorJob() + Dispatchers.IO / Default`, expose
  `StateFlow` nóng, tự xử lý lỗi (không trả `Result`), chỉ primitive / model nhỏ qua biên (như Aodamn).
- Khác Aodamn (KMP): Manager cần API của nền tảng thì khai `interface XxxManager` ở `commonMain`, bản cài đặt
  `AndroidXxxManager` ở `androidMain` và `IosXxxManager` ở `iosMain`, nối trong `platformModule` của Koin. Không dùng
  `expect` / `actual` class (Kotlin còn để Beta). Ngoại lệ duy nhất: `expect object AppDatabaseConstructor` mà Room 3
  bắt buộc cho `@ConstructedBy` (`core:database`).
- Signal hạ tầng mới → Manager mới, không UseCase / Repository / `object` trong `core:common`.
- `KoinComponent` (hay lấy thẳng từ Koin) chỉ ở điểm vào của nền tảng trong `shared`: điểm nối Swift ↔ Kotlin
  (`iosMain`) và `AndroidEntryPoints` (`androidMain`), nơi receiver / service / widget / `MainActivity` của `androidApp`
  gọi vào; `androidApp` không phụ thuộc Koin.

## Lỗi

- Không có exception riêng của domain. Lỗi nguồn dữ liệu xử lý ngay ở Impl / Manager trong `catch` của
  `withContextCatching` (log cảnh báo + giá trị dự phòng có nghĩa), không trả `null` để báo lỗi.
- UseCase một lần trả `Result<T>` (`suspendRunCatching`); UseCase theo dõi trả `Flow<T>`, không bọc `Result`.
