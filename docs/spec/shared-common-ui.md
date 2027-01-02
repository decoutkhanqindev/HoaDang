# `core:common`, `core:ui`, `core:navigation`

Tài liệu "sẵn sàng để code", chưa hiện thực. Phần port từ Aodamn theo tech-design mục 16 (commit `1815a6c`): giữ nguyên hành vi, chỉ đổi chỗ tech-design ghi.

## 1. `core:common`

Kotlin thuần, không phụ thuộc module nào của app (rule `architecture.md`).

### 1.1 `CoroutineExt.kt` (port nguyên)

```kotlin
suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T>
suspend inline fun <T> withContextCatching(
    context: CoroutineContext = EmptyCoroutineContext,
    crossinline block: suspend () -> T,
    crossinline catch: (Exception) -> T,
): T
suspend inline fun <T> Flow<T>.collectCatching(crossinline block: suspend (T) -> Unit, crossinline catch: (Exception) -> Unit)
suspend inline fun <T> Flow<T>.collectLatestCatching(crossinline block: suspend (T) -> Unit, crossinline catch: (Exception) -> Unit)
fun <T> Flow<T>.recoverCatching(block: suspend FlowCollector<T>.(Throwable) -> Unit): Flow<T>
```

Mọi hàm ném lại `CancellationException`, bắt phần còn lại. Cách dùng theo rule `coroutines.md`.

### 1.2 `Tag.kt` và log

- `interface Tag { val tag: String get() = this::class.simpleName ?: "" }` (port nguyên).
- Log bằng Kermit: `fun log(tag: String): Logger = Logger.withTag(tag)`; ghi lỗi `log(tag).e(e) { "…" }`. Không `println`, `Log.*`, Timber (rule `coroutines.md`).

### 1.3 Thời gian

- Koin (ở `shared`, vì `core:common` không có Koin module) cấp `single<Clock> { Clock.System }` và `single<TimeZone> { TimeZone.currentSystemDefault() }`; UseCase cần "hôm nay" nhận `Clock` + `TimeZone` qua constructor để test thay được. `Clock` là `kotlin.time.Clock` (kotlinx-datetime từ 0.7 dùng `Clock`, `Instant` của thư viện chuẩn Kotlin).
- Hôm nay: `clock.todayIn(zone)` có sẵn của kotlinx-datetime, không viết hàm bọc.
- Âm lịch luôn tính theo UTC+7 trong package `calendar` của `core:domain`; ngày "hôm nay" của người dùng theo múi giờ của máy (PRD NFR-09).
- Đo khoảng thời gian bằng `TimeSource.Monotonic` (dùng trong `Modifier.onClick`, bộ đếm phút tu tập).

### 1.4 Định dạng tiếng Việt (`VnFormat.kt`)

Hàm thuần, không dùng API định dạng của nền tảng (rule `compose-ui.md`). Tên ngày, tháng, can chi lấy từ bảng chữ trong hàm (không phải chuỗi giao diện), vì là dữ liệu định dạng dùng cả ở widget và thông báo.

Hàm cần kiểu âm lịch (`canChiName`, `chiName`, `solarTermName`, `chiHourRange`, `lunarFull`, `lunarFullSpoken`) nằm ở package `calendar` của `core:domain` (`CalendarNames.kt`), vì domain phụ thuộc `core:common` chứ không ngược lại (README quyết định 20). Hàm âm lịch chỉ cần số nhận `Int` / `Boolean` và ở lại `core:common`.

| Hàm | Ví dụ vào | Ra |
|---|---|---|
| `weekdayName(date)` | 08/12/2026 | `Thứ Ba` (Chủ nhật: `Chủ Nhật`) |
| `weekdayShort(date)` | 08/12/2026; 13/12/2026 | `T3`; `CN` |
| `solarDate(date)` | 08/12/2026 | `8/12/2026` |
| `solarDateWithWeekday(date)` | 08/12/2026 | `Thứ Ba, 8/12/2026` |
| `dayMonth(date)` | 16/12/2026 | `16/12` |
| `dayMonthName(date)` | 23/12/2026 | `23 tháng 12` |
| `monthYearTitle(year, month)` | 2026, 12 | `Tháng 12 · 2026` |
| `lunarDayMonth(day, month, isLeap)` | 30, 10 | `30/10` (nhuận: `30/10 nhuận`) |
| `lunarDayName(day)` | 1; 10; 15; 23 | `mùng 1`; `mùng 10`; `rằm`; `23` |
| `lunarMonthName(month, isLeap)` | 1; 12; 11; 4 nhuận | `tháng Giêng`; `tháng Chạp`; `tháng 11`; `tháng 4 nhuận` |
| `lunarFull(lunar, yearCanChi)` (ở package `calendar` của `core:domain`) | 8/11/1998 | `8 tháng 11 năm Mậu Dần` |
| `lunarFullSpoken(lunar, yearCanChi)` (ở package `calendar` của `core:domain`) | 1/11/2026; 15/11/2026 | `mùng 1 tháng 11 năm Bính Ngọ`; `rằm tháng 11 năm Bính Ngọ` (dòng ngày của văn khấn, F07) |
| `lunarDateText(day, month, isLeap)` | 30/10; 1/11; 15/1; 23/12; 8/4 nhuận | `30 tháng 10`; `mùng 1 tháng 11`; `15 tháng Giêng`; `23 tháng Chạp`; `8 tháng 4 nhuận` (theo bản vẽ 3.x: chỉ ngày 1 có "mùng"; đầu dòng thì component viết hoa chữ đầu) |
| `canChiName(canChi)` (ở package `calendar` của `core:domain`) | Bính, Thìn | `Bính Thìn` |
| `chiName(chi)` (ở package `calendar` của `core:domain`) | `SNAKE` | `Tỵ` |
| `solarTermName(term)` (ở package `calendar` của `core:domain`) | `DAI_TUYET` | `Đại tuyết` |
| `chiHourRange(chi)` (ở package `calendar` của `core:domain`) | `TIGER` | `3–5 giờ` |
| `count(n)` | 12534 | `12.534` (dấu chấm phân cách nghìn) |
| `decimal(x, digits)` | 1.0 | `1,0` |
| `minutesLong(min)` | 21; 112 | `21 phút`; `1 giờ 52 phút` |
| `daysLeft(n)` | 0; 1; 8 | `Hôm nay`; `Ngày mai`; `còn 8 ngày` |
| `time24(time)` | 18:00 | `18:00` |

Chữ hoa (vd `THỨ BA` trên tờ lịch) là kiểu hiển thị của component, không phải hàm riêng.

### 1.5 Bỏ dấu cho tìm kiếm (`VnText.kt`)

- `fun String.foldVietnamese(): String`: chữ thường, bỏ dấu thanh và dấu mũ / móc, `đ` → `d`, bỏ dấu kết hợp U+0300–U+036F (chữ dạng NFD), gộp khoảng trắng liên tiếp, cắt khoảng trắng hai đầu.
- Dùng cho chỉ mục FTS (rule `data.md`) và cho chữ người dùng gõ vào ô tìm.

### 1.6 Đo lường

- `interface Analytics { val isRemote: Boolean get() = false; fun track(event: String, params: Map<String, Any?> = emptyMap()) }`. `isRemote` là true khi event rời máy; khi đó 10.1 mới hiện công tắc "Gửi dữ liệu sử dụng ẩn danh".
- Bản 1 chưa có SDK (tech-design mục 18 việc 7): bản cài đặt ghi log debug bằng Kermit, không gửi đi. Tên event theo PRD mục 13.
- Dòng log: tag `Analytics`, nội dung `<event> k=v k=v` (khoá xếp theo chữ cái), vd `date_convert direction=solar`; test trên máy ảo bắt bằng `drive.py log --grep Analytics` ([test-plan](test-plan.md) mục 4).
- Không truyền tên người, ghi chú, thông tin tín chủ, chữ gõ vào ô tìm (PRD mục 13).

## 2. `core:ui`

Phụ thuộc `core:designsystem`, `core:navigation`, `core:common`.

| Thành phần | Hợp đồng | Gốc |
|---|---|---|
| `BaseViewModel<S, I, E>(initialState: S) : ViewModel(), Tag` | `state: StateFlow<S>`; `effect: SharedFlow<E>` (`MutableSharedFlow(extraBufferCapacity = 1)`); `abstract fun onIntent(intent: I)`; `protected fun updateState(block: S.() -> S)`; `protected suspend fun sendEffect(effect: E)` | Port nguyên |
| `LaunchedWithLifecycleEffect(...)` | Chạy khối suspend theo vòng đời của màn (collect effect) | Port nguyên |
| `LocalTag`, `AppTagProvider(tag, content)` | `staticCompositionLocalOf { "App" }` | Port nguyên |
| `NavBackStack<NavKey>.navigateTo(destination, preserveState = true)` | Có destination cùng loại trong stack: bỏ các màn phía trên nó (thay nếu khác tham số); không có: chồng lên trên, giữ mọi màn bên dưới. Trùng y hệt màn trên cùng thì không làm gì, nên chạm nhanh hai lần không đẩy hai màn. `preserveState = false`: xoá hết, chỉ còn destination | Port, Timber → Kermit; khác Aodamn ở nhánh "không có" (Aodamn chỉ giữ root), sửa 20/12/2026 để mở màn cũng đi qua hàm này |
| `NavBackStack<NavKey>.replaceLast(destination)` | Thay màn trên cùng bằng destination (form lưu xong → chi tiết, chuẩn bị thiền → thiền → xong) | Mới |
| `NavBackStack<NavKey>.navigateBack()` | Bỏ màn trên cùng khi còn hơn 1 màn | Port, Timber → Kermit |

- Text cho người dùng từ ViewModel là `StringResource` (rule MVI). Effect có chữ: `ShowMessage(message: StringResource, args: List<String> = emptyList(), action: StringResource? = null)`, khai trong `XxxEffect` của từng màn (không phải kiểu dùng chung).
- `LocalXxx` dùng chung chỉ ở `core:ui` (rule `compose-ui.md`), trừ `LocalMotionLevel` nằm trong `Theme.kt` của `core:designsystem` vì component dùng chung cần đọc (shared-designsystem mục 4).

## 3. `core:navigation`

Không phụ thuộc module nào của app.

- `sealed interface AppDestination : NavKey` với mọi destination ở [`shared-architecture.md`](shared-architecture.md) mục 2.1 và 2.2.
- `enum class MainTabValue(val destination: AppDestination)`: `TODAY`, `CALENDAR`, `MEMORIALS`, `FESTIVALS`, `PRAYERS`, `PRACTICE` (shared-architecture mục 2.2). Ở `core:navigation` để màn tab (feature) gọi được `onSelectTab(MainTabValue)` mà `MainNavDisplay` truyền vào, như Aodamn truyền `backStack` vào màn tab.
- `data class LaunchTarget(val tab: MainTabValue, val destination: AppDestination?)`; `null` là chỉ mở tab. Bảng nguồn → `LaunchTarget` ở shared-architecture mục 2.3.
- `SavedStateConfiguration` đăng ký `polymorphic(NavKey::class) { subclassesOfSealed<AppDestination>() }` (rule `navigation.md`).

## 4. Kế hoạch test

| # | Lớp | Thành phần | Ca | Kỳ vọng |
|---|---|---|---|---|
| U1 | `Unit` | `suspendRunCatching` | Khối ném `IllegalStateException` / ném `CancellationException` | `Result.failure` / ném lại |
| U2 | `Unit` | `withContextCatching` | Khối ném lỗi | Gọi `catch`, trả giá trị dự phòng |
| U3 | `Unit` | `collectCatching` | Flow phát 2 giá trị rồi ném lỗi | `block` nhận 2 lần, `catch` một lần |
| U4 | `Unit` | `recoverCatching` | Flow ném lỗi | Phát giá trị dự phòng; huỷ thì ném lại |
| U5 | `Unit` | `VnFormat` | Mọi dòng bảng mục 1.4, thêm 1/1/2027 (`Thứ Sáu`), ngày 10 âm (`mùng 10`), tháng 1 nhuận (`tháng Giêng nhuận`), `lunarDateText` ngày 10 âm (`10 tháng …`, không "mùng") | Đúng chuỗi |
| U6 | `Unit` | `foldVietnamese` | `Chú Đại Bi` → `chu dai bi`; `  Văn   khấn ` → `van khan`; chữ NFD của `Ngọ` → `ngo`; `ĐƯỜNG` → `duong` | Đúng |
| U7 | `Unit` | `navigateTo` | `[A]` + B → `[A, B]`; `[A, B, C]` + B → `[A, B]`; `[A, B, C]` + D → `[A, B, C, D]`; `[A, B]` + D hai lần → `[A, B, D]`; `[A, B(1)]` + B(2) → `[A, B(2)]`; `[A, B]` + C với `preserveState = false` → `[C]`; `[A]` + A → `[A]` | Đúng stack |
| U8 | `Unit` | `navigateBack` | `[A]` → `[A]`; `[A, B]` → `[A]` | Không bao giờ rỗng |
| U9 | `Unit` | `selectTab` (ở `shared`) | `[Today]` + CALENDAR → `[Today, Calendar]`; + MEMORIALS → `[Today, Memorials]`; + TODAY → `[Today]`; chọn lại tab đang mở → không đổi | Đúng stack |
| U10 | `Unit` | `BaseViewModel` | `updateState` đổi state; `sendEffect` khi không có ai collect thì mất (bộ đệm 1) | Đúng hành vi Aodamn |
| U11 | `Unit` (hàm thuần `LaunchTarget` → back stack); mở thật từ thông báo, widget ở luồng 11 (`Máy ảo · drive`) | `LaunchTarget` (ở `shared`) | Mỗi dòng bảng shared-architecture mục 2.3; chưa xong onboarding (P63-1). Ca "đích không còn tồn tại" do màn đích kiểm ở M7 (shared-architecture quyết định 10) | Back stack và tab đúng; vào onboarding; toast "Mục này không còn" (M7) |
| U12 | `Kiểm rule` | `Analytics` | Event có `params` chứa tên người | Không có trong danh sách PRD mục 13 nên review chặn (kiểm bằng `tools/check-rules.sh` nếu grep được) |
