---
paths:
  - "core/designsystem/**"
  - "core/ui/**/*.kt"
  - "feature/**/*.kt"
  - "shared/**/*.kt"
  - "**/composeResources/**"
---

# Compose và theme

## Theme

- `core:designsystem/theme/` chỉ có `Colors.kt` · `Typography.kt` · `Shapes.kt` · `Theme.kt`, toàn `val` cấp file; UI
  import từng tên rồi đọc thẳng (như Aodamn).
- Không `MaterialTheme.*`, mã hex, `Color.White` / `Color.Black`, `RoundedCornerShape(…)` ngoài `theme/`; không
  `.copy(alpha = …)` trên màu theme (thêm biến thể `<Màu>Alpha<NN>`). Màu / chữ / bo góc mới → thêm `val` vào đúng file.
- `Theme { }` là cầu nối cho component Material 3. Chỉ giao diện sáng (bản v2 "sen giấy dó", Khang chốt 19/12/2026): màu
  theo vai trò ở `AppColors`, một bản `LightAppColors` trong `Colors.kt`, cấp qua `LocalAppColors` trong `Theme.kt`; riêng
  trang đọc nền Tối dùng `ReaderDarkAppColors` (`docs/design/revamp-v2/tokens.md`, `docs/tech-design.md` mục 13, 18).
- `Typography` dùng `sp` theo cỡ chữ hệ thống. Không khoá cỡ chữ, không chia `fontScale`. Bố cục phải chịu được cỡ chữ
  200% (PRD NFR-04).

## Component

- Click dùng `Modifier.onClick` (debounce, như Aodamn), nhấn giữ dùng `Modifier.onLongClick`, không `clickable`. Hàng
  công tắc / radio dùng `toggleable` / `selectable` có `Role` cho TalkBack / VoiceOver.
- Không gọi thẳng component Material cho overlay và nút: sheet / hộp xác nhận là `AppSheet` / `AppConfirmSheet`; nút là
  `AppPrimaryButton` / `AppDangerButton` / `AppTextButton`; thanh trên là `AppTopBar`; thông báo ngắn là `AppToastHost`;
  chọn một là `AppOptionRow`; chọn giờ là `AppTimeWheel`; thanh trượt là `AppSlider`.
- Component nhận `modifier: Modifier = Modifier` làm tham số tuỳ chọn đầu tiên và áp vào node gốc. Component dùng chung
  không tự `koinInject`.
- Vùng chạm ≥ 48dp trên mọi nút; icon có `contentDescription` (trừ icon trang trí).

## Composable

- `LaunchedEffect` chỉ khi body gọi hàm suspend; đồng bộ chạy lại theo key dùng `SideEffect(key)`. State đổi có animation,
  không snap.
- File Compose không khai báo `val` / `const val` / class phụ cấp file; ngoại lệ là `LocalXxx` dùng chung ở `core:ui`.
- Không tính âm lịch, lọc / sắp xếp danh sách lớn trong composition: làm ở ViewModel / UseCase.
- Kích thước cửa sổ đọc `LocalWindowInfo`, không đọc từ cấu hình. `BoxWithConstraints` / `SubcomposeLayout` chỉ khi bố
  cục thật sự đổi theo ràng buộc mà `fillMaxWidth` / `weight` / `aspectRatio` / `Modifier.layout` không làm được; không
  dùng trong item lazy (skill `jetpack-compose-performance` mục 2).

## Hiệu năng

Theo skill `jetpack-compose-performance` (Google, bản 18/11/2026); API đã kiểm trên Compose Multiplatform 1.12.2. "Mục N"
là mục của `SKILL.md`; lý do, ví dụ: `plans/compose-ui-rules-sync.md`.

- State đổi nhanh (cuộn, kéo, hoạt ảnh) đọc trong lambda của modifier: `offset { }`, `graphicsLayer { }`,
  `drawBehind { }`, `layout { }`; truyền xuống con dạng `() -> T` thay vì giá trị (mục 1, 4).
- Không ghi một state sau khi đã đọc nó trong cùng lượt; không bọc giá trị đồng bộ bằng `remember { mutableStateOf() }`
  rồi gán lại ngay, dùng `val` (mục 1).
- `remember` chỉ cho đối tượng nặng hoặc cần giữ danh tính, truyền đủ key. State suy ra từ state đổi nhanh:
  `remember { derivedStateOf { } }` (CMP 1.12.2 chưa có `computedStateOf`); biểu thức nhẹ dùng getter thường; không dùng
  `produceState` + `snapshotFlow` để theo dõi state của Compose (mục 1).
- Không tự `remember` lambda: strong skipping (mặc định từ Kotlin 2.0.20) tự nhớ lambda trong composable
  (`references/android/develop/ui/compose/performance/stability/strongskipping.md`).
- Model cho UI là `data class` thường, danh sách là `List`; không thêm `@Stable` / `@Immutable` / `ImmutableList` để ép
  skip (mục 1; rule `presentation-mvi.md`).
- Danh sách dài hoặc không giới hạn: `LazyColumn` / `LazyRow` / `LazyVerticalGrid`, mọi item có `key` kiểu nguyên thuỷ
  (không dùng chỉ số, `hashCode()`) và `contentType`; cần chỉ số thì `itemsIndexed`. Danh sách nhỏ, có giới hạn (khoảng
  1–10 mục) và màn chỉ có vài khối: `Column` / `Row` (+ `verticalScroll`) (mục 3).
- Trong item lazy: không đọc `CompositionLocal`, không `collectAsState…`, không `LaunchedEffect` / `DisposableEffect` để
  ghi lượt xem (dùng `Modifier.onVisibilityChanged`); trạng thái chọn là `Set`, truyền `isSelected: () -> Boolean` (mục 3).
- Làm mờ / hiện dần bằng `graphicsLayer { alpha = … }` mặc định, không đặt `CompositingStrategy.ModulateAlpha`: trên iOS
  (Skiko) cách này bỏ qua alpha, phần tử hiện đậm (gặp 09/12/2026: công tắc tắt vẫn tô xanh, dòng tắt không mờ;
  `tools/check-rules.sh`).
- Không `onGloballyPositioned` + `MutableState` để đặt nội dung nổi: dùng `onPlaced` / `onLayoutRectChanged` /
  `onVisibilityChanged`, hoặc `Layout` tự viết (mục 2).
- Không `Box` bọc thừa, không `Canvas` chỉ để trang trí (dùng `drawBehind`); vẽ có `Path` / `Brush` dùng `drawWithCache`;
  hạn chế `IntrinsicSize` (mục 2, 6).
- `painterResource` chỉ cho vector, icon nhỏ (gồm icon màu `hd_*`); ảnh chụp, tranh nền giải mã ngoài luồng chính và
  thu nhỏ đúng khung (`PortraitManager`, `AppPaperBackdropState`) (mục 6).
- Modifier tự viết: `Modifier.Node` + `ModifierNodeElement`, không `Modifier.composed`; `Animatable` giữ trong node, chạy
  trong `onAttach()` (mục 7, 4).
- Effect: không làm việc phụ trực tiếp trong body; gộp các `LaunchedEffect(Unit)`; không đổi key của effect liên tục khi
  cuộn / chạy hoạt ảnh; vòng lặp dài trong effect dùng `rememberUpdatedState`; hẹn giờ dùng `delay()`; listener của hệ
  thống đăng ký một lần ở Screen bằng `DisposableEffect` (mục 5).
- Chỉ Android, không đưa vào `commonMain`: Baseline Profile, R8, Macrobenchmark trên bản release; `RuntimeShader`,
  `BroadcastReceiver`, `Handler` (mục "Foundational prerequisites", 5, 6).

## Resources (Compose Multiplatform)

- Chuỗi: `composeResources/values/strings.xml` của module, đọc bằng `stringResource(Res.string.x)`. Định dạng ngày / số
  theo kiểu Việt viết hàm ở `core:common`, không dùng API định dạng của nền tảng trong `commonMain`.
- Icon: vector XML Phosphor trong `composeResources/drawable/ic_*.xml`, sinh bằng script trong `tools/icons/`, không sửa
  tay; đọc bằng `painterResource(Res.drawable.x)`. Không dùng `Icons.*` / `ImageVector` của Material.
- Icon màu (bản v2, từ 20 dp): ảnh `drawable/hd_*.webp` 241 px, vẽ bằng `Image(painterResource(…))` không tô màu (không
  `Icon(tint)` / `drawIcon`); dưới 20 dp dùng bản nét `ic_hd_*.xml` (`docs/design/revamp-v2/README.md` Q8, `assets.md` mục 1).
- Font: TTF tĩnh từng độ đậm, đủ dấu tiếng Việt, trong `composeResources/font/`. Không dùng font variable +
  `FontVariation`.

## Preview

- `@Preview` (`androidx.compose.ui.tooling.preview.Preview`) đặt trong `commonMain`, `private`, bọc `Theme`, khung
  `widthDp = 360`; thêm một preview cỡ chữ lớn cho màn có nhiều chữ.
- Xem trước khi sửa và sau khi sửa với mọi preview của màn đã đụng.
