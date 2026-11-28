---
paths:
  - "core/domain/**"
  - "core/data/**"
  - "core/database/**"
  - "core/datastore/**"
  - "core/content/**"
---

# Dữ liệu

## Domain

- Model domain là `data class` bất biến, không annotation của Room / serialization.
- Interface `XxxRepository` khai hàm theo nhu cầu nghiệp vụ, không lộ entity / DAO / Prefs.

## Repository Impl (`core:data`)

- `XxxRepositoryImpl` để `internal`, nối trong Koin module của `core:data`: `single<XxxRepository> { XxxRepositoryImpl(…) }`.
- Mapper ở `core:data/mapper/` (`toDomain()` / `toEntity()`); presentation không import mapper của data.
- Lỗi xử lý trong `withContextCatching` (log + giá trị dự phòng), không ném exception riêng.

## Room 3 (`core:database`)

- Gói `androidx.room3`, driver SQLite đóng gói (`sqlite-bundled`), KSP. Database có `@ConstructedBy`; file database đặt
  theo nền tảng (androidMain / iosMain).
- DAO chỉ dùng hàm `suspend` và `Flow`. Entity tên `XxxEntity`, chỉ nằm trong `core:database` và `core:data`.
- Bật export schema; mỗi lần đổi schema phải có migration + test migration. Không dùng destructive migration.
- Tìm kiếm văn khấn / kinh: chỉ mục FTS trên chữ đã bỏ dấu (hàm bỏ dấu ở `core:common`).

## DataStore (`core:datastore`)

- Theo `DataStoreManager` của Aodamn: mỗi cụm cài đặt 1 key chứa JSON (`JsonPrefs`), không thêm key lẻ.
- `@Serializable XxxPrefs` ở `core:datastore/model/`: field non-null có mặc định + `DEFAULT`; enum lưu id cố định viết
  thường.
- Expose `StateFlow<XxxPrefs?>` + `updateXxx { it.copy(…) }` (đọc – sửa – ghi trong một `edit`). `null` = chưa đọc xong:
  đọc một lần bằng `.value ?: XxxPrefs.DEFAULT` hoặc `filterNotNull().first()`.
- Ghi chạy trên scope của manager. `DataStoreManager` chỉ có một instance.
- DataStore tạo bằng API đa nền tảng, đường dẫn file do androidMain / iosMain cấp.

## Gói nội dung (`core:content`)

- Văn khấn, kinh, dịp lễ, ngày nghỉ lễ, câu mỗi ngày, quy tắc lịch vạn sự là JSON có phiên bản trong
  `composeResources/files/`; bản cập nhật tải về (Ktor) ghi vào bộ nhớ của app và được ưu tiên đọc nếu hợp lệ.
- Tải hoặc parse lỗi thì giữ bản đang có; không bao giờ để app trống nội dung.
- Văn bản đã chuẩn hoá NFC từ lúc dựng gói; code không sửa chữ của nội dung thiêng.
- Model JSON (`XxxContentDto`) chỉ ở `core:content`; đổi sang model domain ở `core:data`.

## kotlinx-serialization

- Chỉ dùng ở `core:datastore`, `core:content`, `core:navigation`, phần sao lưu của `core:data` và điểm nối iOS của
  `shared`. Không dùng ở `core:domain` và presentation.
