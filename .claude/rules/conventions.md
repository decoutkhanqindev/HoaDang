# Quy ước chung

## Ngôn ngữ

- Tên trong code (class, hàm, biến, file, package) bằng tiếng Anh.
- Chữ hiện cho người dùng bằng tiếng Việt, đặt trong `composeResources/values/strings.xml`; không hardcode trong code.
- Tài liệu (`docs/`, `plans/`, CHANGELOG) bằng tiếng Việt.

## Package và file

- Package = package gốc + đường dẫn module: `com.decoutkhanqindev.<app>.core.domain`,
  `com.decoutkhanqindev.<app>.feature.calendar`…
- Trong `feature:*`: `presentation/screens/<màn>/` (Screen, Content, ViewModel, `state/`, `components/`),
  `presentation/model/<tính năng>/` (UiModel, `XxxValue`), `di/` (Koin module).
- Một file một khái niệm chính; tên file trùng tên class / composable chính.

## Đặt tên

| Loại | Mẫu |
|---|---|
| Màn | `XxxScreen` · `XxxContent` · `XxxViewModel` · `state/{XxxState, XxxIntent, XxxEffect}` |
| Model UI | `XxxUiModel` + `toUiModel()`; enum giá trị UI `XxxValue` |
| Component dùng chung | `AppXxx` (file `AppXxx.kt`) trong `core:designsystem` |
| Component riêng một màn | Tên thường theo việc nó làm, trong `screens/<màn>/components/` |
| Domain | `XxxRepository`, `XxxUseCase` (động từ + danh từ: `GetUpcomingAnniversariesUseCase`, `ObserveDayUseCase`) |
| Data | `XxxRepositoryImpl`, `XxxEntity`, `XxxDao`, `XxxPrefs`, `XxxMapper` (hàm `toDomain()` / `toEntity()`) |
| Hạ tầng | `XxxManager` (bản nền tảng `AndroidXxxManager` / `IosXxxManager`) |
| Điều hướng | `XxxDestination` trong `AppDestination` |
| Koin | `xxxModule` |
| Boolean | `isXxx` / `hasXxx` |
| Số có đơn vị | Đơn vị trong tên: `durationMinutes`, `minuteOfDay`, `percent` |

## Viết code

- Không comment (chỉ `// TODO:`), kể cả test và Gradle.
- Không `println`; log qua logger Kermit gắn tag của `Tag` / `LocalTag` (xem `coroutines.md`).
- `internal` (khác Aodamn): được dùng cho class cài đặt chỉ dùng trong module (`XxxRepositoryImpl`, DAO, entity, mapper).
  Composable và giá trị theme chỉ `private` hoặc public.
- Số đo UI (dp, sp, thời lượng, alpha) viết số thẳng tại chỗ dùng, không tạo hằng. Hằng của logic (key, timeout, giới
  hạn) để trong `companion object` của class dùng nó.
- Code ngắn, rõ, dùng lại cái có sẵn trước khi viết mới: xem `core:designsystem`, `core:ui`, `core:common`. Dùng ≥ 2 nơi
  → đưa về module chung; 1 nơi → `private`.
- Không tạo lớp trừu tượng, wrapper, cache theo key khi chưa thật cần.
