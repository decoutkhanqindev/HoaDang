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
- Tìm kiếm văn khấn / kinh: chỉ mục FTS5 trên chữ đã bỏ dấu (hàm bỏ dấu ở `core:common`). `@Fts5` phải ghi rõ
  `contentEntity = Any::class`: bỏ đi thì KSP của Room cho iOS báo "Cannot find external content entity class".

## DataStore (`core:datastore`)

- Theo `DataStoreManager` của Aodamn: mỗi cụm cài đặt 1 key chứa JSON (`JsonPrefs`), không thêm key lẻ.
- `@Serializable XxxPrefs` ở `core:datastore/model/`: field non-null có mặc định + `DEFAULT`; enum lưu id cố định viết
  thường.
- Expose `StateFlow<XxxPrefs?>` (màn theo dõi; `null` = chưa đọc xong) + `currentXxx()` (đọc một lần trong hàm
  `suspend`) + `updateXxx { it.copy(…) }` (đọc – sửa – ghi trong một `edit`). Đọc một lần không lấy từ `StateFlow`
  (`filterNotNull().first()`): StateFlow có thể chưa nhận lần ghi vừa `join()`, UseCase ghi rồi đặt lại nhắc sẽ lập lịch
  theo giá trị cũ (lỗi M7-10b). Chỗ không `suspend` được (cờ analytics) mới đọc `.value ?: XxxPrefs.DEFAULT`.
- Ghi chạy trên scope của manager. `DataStoreManager` chỉ có một instance, chỉ `core:data` (Impl của
  `XxxSettingsRepository`) và `shared` dùng; feature không thấy `core:datastore` (rule `architecture.md`).
- DataStore tạo bằng API đa nền tảng, đường dẫn file do androidMain / iosMain cấp.

## Gói nội dung (`core:content`)

- Văn khấn, kinh, dịp lễ, ngày nghỉ lễ, câu mỗi ngày, quy tắc lịch vạn sự là JSON có phiên bản trong
  `core/content/src/commonMain/composeResources/files/content/`; bản cập nhật tải về (Ktor) ghi vào bộ nhớ của app và
  được ưu tiên đọc nếu hợp lệ và `packVersion` mới hơn.
- `manifest.json` ghi SHA-256 của từng tệp (tính bằng okio). Sửa tệp nào của gói thì chạy `python tools/content/update_manifest.py`; `.gitattributes`
  giữ LF cho các tệp này để SHA-256 không đổi khi Git đổi dòng trên Windows.
- Tải hoặc parse lỗi thì giữ bản đang có; không bao giờ để app trống nội dung.
- Văn bản đã chuẩn hoá NFC từ lúc dựng gói; code không sửa chữ của nội dung thiêng.
- Model JSON (`XxxContentDto`) chỉ ở `core:content`; đổi sang model domain ở `core:data`.

## kotlinx-serialization

- Chỉ dùng ở `core:datastore`, `core:content`, `core:navigation`, phần sao lưu của `core:data` và điểm nối iOS của
  `shared`. Không dùng ở `core:domain` và presentation.
