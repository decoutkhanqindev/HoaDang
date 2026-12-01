---
paths:
  - "feature/**/*.kt"
  - "core/ui/**/*.kt"
  - "shared/**/*.kt"
---

# Presentation: MVI

Theo Aodamn (`screens/language/` của Aodamn là khung mẫu). Mỗi màn có: `XxxScreen.kt`, `XxxContent.kt`,
`XxxViewModel.kt`, `state/XxxState.kt`, `state/XxxIntent.kt`, `state/XxxEffect.kt`.

## Screen và Content

- `XxxScreen` lấy ViewModel (`koinViewModel()`, có tham số thì `koinViewModel { parametersOf(...) }`), collect `state`
  bằng `collectAsStateWithLifecycle()`, collect `effect`, điều hướng, `koinInject()` Manager cần cho việc một lần (chia
  sẻ, mở cài đặt).
- `XxxContent` là UI thuần nhận `state` + `onIntent`; không biết ViewModel / Koin / `NavBackStack`. `@Preview` để
  `private`, bọc `Theme`.
- Screen collect effect:
  `LaunchedWithLifecycleEffect { viewModel.effect.collectCatching(block = { … }, catch = { e -> log(tag).e(e) { … } }) }`
  với `val tag = LocalTag.current`. Không `repeatOnLifecycle` thô; việc gắn với RESUMED dùng `LifecycleResumeEffect`.
  `block` của `LaunchedWithLifecycleEffect` có receiver `CoroutineScope`: cần chạy song song (collector khác, toast) thì
  gọi thẳng `launch { }`, không bọc thêm `coroutineScope { }`.

## ViewModel

- `XxxViewModel : BaseViewModel<S, I, E>` (đã implement `Tag`, không khai lại). `onIntent` là cửa duy nhất UI gọi vào,
  `when` exhaustive không `else`; chỉ đổi state qua `updateState { copy(…) }`; tác vụ có thể bị gọi chồng thì giữ `Job?`
  và `cancel()` trước khi launch.
- Constructor nhận UseCase (+ Manager), KHÔNG nhận Repository, DAO, `NavBackStack`, context nền tảng.
- Map domain → UiModel trong ViewModel. Text cho người dùng là `StringResource` của Compose Multiplatform, không ghép
  chuỗi trong ViewModel.

## State, Intent, Effect

- State là `data class` có mặc định cho mọi field; danh sách là `List` thường, không gắn `@Immutable` / `@Stable`, không
  `ImmutableList` (khác Aodamn; skill `jetpack-compose-performance` mục 1, tech-design mục 5). Dialog / sheet đang mở là field
  (`showXxx`) + cặp Intent `ShowXxx` / `DismissXxx`.
- Effect chỉ cho việc một lần (điều hướng, toast, mở cài đặt hệ thống, xin quyền). `BaseViewModel` giữ effect trong
  `Channel(BUFFERED)` tới khi Screen collect, mỗi effect chỉ tới một collector; ViewModel phát bằng `sendEffect(...)`,
  không bọc `viewModelScope.launch`.
- Đang xử lý (`isSaving`…) phải có trạng thái loading ở UI: chặn thao tác thì dùng lớp phủ chặn chạm + Back; chỉ ảnh
  hưởng một dòng thì đổi chữ / vòng xoay tại chỗ.
- Tên Intent: động từ đứng đầu, có đối tượng, theo hành động của người dùng: `Toggle<X>(isEnabled)` · `Change<X>(value)`
  · `Select<X>(item)` · `Confirm<X>` · `NavigateTo<Màn>` / `NavigateBack` · `Open<Đích>` · `Show<Dialog>` /
  `Dismiss<Dialog>` · kết quả từ hệ thống `<Thứ>Result(value)` / `<Thứ>Shown`.
- Tên Effect: `NavigateTo<Màn>` · `NavigateBack` · `Open<Đích>` · `Request<Quyền>Permission` · `ShowMessage(...)`.
  Intent chỉ để phát một Effect thì trùng tên Effect; hàm xử lý trong ViewModel cùng tên (`ConfirmSetup` →
  `confirmSetup()`). Không dùng danh từ trơn, nhãn nút (`Done`), thì quá khứ (`Picked` → `PickerResult`), thiếu đối
  tượng (`Close` → `ClosePrayer`).
- Màn có ≥ 3 cụm thao tác độc lập hoặc ≥ 15 Intent thì chia cụm: `sealed interface <Cụm> : XxxIntent` / `: XxxEffect`
  lồng trong cha; `onIntent` chỉ `when` theo cụm rồi giao `on<Cụm>Intent`; State chia `Xxx<Cụm>State`. Screen chỉ
  collect effect một lần, `when` theo cụm rồi giao hàm `on<Cụm>(effect)`; không tách collector theo cụm bằng
  `filterIsInstance` (Channel chia mỗi effect cho một collector, rơi vào collector sai cụm là mất). Màn nhỏ giữ phẳng.

## Component

- Component của màn nằm trong Content hoặc `screens/<màn>/components/` (chỉ màn đó dùng). Màn khác không import từ
  `screens/<màn khác>/` trừ `state/`. Dùng ≥ 2 màn → `core:designsystem` (`AppXxx`).
- Không truyền ViewModel / `NavBackStack` / `MutableState` xuống Content.
