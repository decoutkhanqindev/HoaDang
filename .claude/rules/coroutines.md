---
paths:
  - "**/*.kt"
---

# Coroutines, Flow, log

- Dùng helper ở `core:common` (`CoroutineExt.kt`, port từ Aodamn; `-Catching` = ném lại `CancellationException`, bắt
  phần còn lại):
  - `suspendRunCatching` (UseCase một lần → `Result`);
  - `withContextCatching(context, block, catch)` (Repository / Manager: đổi dispatcher + log + giá trị dự phòng);
  - `collectCatching` / `collectLatestCatching(block, catch)` cho **mọi** chỗ collect Flow của Manager / UseCase và
    `effect` (bản Latest khi cần huỷ khối cũ lúc có giá trị mới);
  - `recoverCatching` trước `shareIn` / `stateIn`;
  - `launchNonCancellable { }` cho việc ghi phải chạy xong dù màn đóng (lưu, xoá, chuyển ảnh): chạy ngay tới lần treo
    đầu như `Main.immediate`, phần còn lại trong `NonCancellable`. Không `launch(NonCancellable)` (kotlinx-coroutines đã
    deprecate, sẽ thành lỗi).
- Không dùng bản thô: `runCatching` trong hàm suspend, `withContext`, `.collect { }`, `.collectLatest { }`; không tự
  `catch (CancellationException)`.
- Không `GlobalScope`, `runBlocking`, `Thread.sleep`.
- Dispatcher chọn ở Repository / Manager, không ở ViewModel / UseCase.
- Manager theo dõi tín hiệu của máy dùng `SharingStarted.WhileSubscribed`; Manager giữ cài đặt dùng
  `SharingStarted.Eagerly` (như `DataStoreManager` của Aodamn).
- Thời gian: `kotlinx-datetime` (`Clock`, `LocalDate`, `TimeZone`); đo khoảng thời gian bằng `TimeSource.Monotonic`. Không
  `System.currentTimeMillis()` / `java.time` trong `commonMain`.
- Log: class cần log implement `Tag`, ghi bằng logger Kermit gắn `tag`; composable lấy `LocalTag.current`. Lỗi ghi kèm
  throwable. Không `println`, không `Log.*`, không Timber.
