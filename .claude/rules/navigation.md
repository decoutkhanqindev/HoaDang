---
paths:
  - "core/navigation/**"
  - "shared/**/*.kt"
  - "feature/**/*Screen.kt"
---

# Navigation 3 (KMP)

- Chỉ Navigation 3, bản đa nền tảng của JetBrains (`org.jetbrains.androidx.navigation3`). Không navigation-compose.
- Destination: `@Serializable` trong `sealed interface AppDestination : NavKey` ở `core:navigation`; không tham số thì
  `data object`, có tham số thì `data class` với field primitive / `@Serializable`.
- Trên iOS không có serialization bằng reflection: back stack tạo bằng `rememberNavBackStack(config, start)`, trong đó
  `config` là `SavedStateConfiguration` đăng ký `polymorphic(NavKey::class) { subclassesOfSealed<AppDestination>() }`.
  Không dùng overload không có `config`.
- Màn mới = thêm destination vào `AppDestination` + `screen<XxxDestination> { dest -> XxxScreen(…) }` trong
  `AppNavDisplay` (hàm bọc `entry`, tự cấp `LocalTag` = `K::class.simpleName`).
- `NavDisplay` phải đủ 2 decorator: saveable state holder + ViewModel store (`lifecycle-viewmodel-navigation3`).
- Chỉ Screen đụng `backStack`; ViewModel phát Effect. Mở màn: `navigateTo(dest)` (chồng lên trên; đã có màn cùng loại
  thì lùi về màn đó). Thay màn trên cùng: `replaceLast(dest)`. Thay cả stack: `navigateTo(dest, preserveState = false)`.
  Quay lại luôn `navigateBack()`. Không `backStack.add` (chạm nhanh hai lần đẩy hai màn giống nhau, Back như bị nuốt),
  không `backStack.remove…` (back stack rỗng làm `NavDisplay` crash).
- Tab chính theo `MainNavDisplay` của Aodamn: `Scaffold` chứa thanh tab và `NavDisplay` của các tab, không ViewModel;
  mỗi tab là Screen đủ bộ. Lần đầu mở app theo `OnboardingNavDisplay` (back stack riêng).
- Mở app từ thông báo / widget: nền tảng đổi Intent / URL / payload thành `LaunchTarget` rồi truyền vào
  `App(launchTarget)`; chỉ `shared` đẩy destination. Feature không đọc Intent / URL.
- Back của Screen: gọi `NavigationBackHandler` không điều kiện, bật tắt bằng `isBackEnabled` (KDoc của thư viện).
  Ngoại lệ là back đóng sheet ở `App.kt`: giữ trong `if (sheetHost.hasOpenSheet)`, không đổi sang `isBackEnabled`.
  Dispatcher chọn handler đang bật được đăng ký gần nhất, mà handler chỉ đăng ký một lần lúc vào composition; gọi cố
  định thì `NavDisplay` của tab (đăng ký sau splash) thắng, back lùi tab thay vì đóng sheet. Compose chưa mở
  `PRIORITY_OVERLAY` của dispatcher (navigationevent 1.1.1) (Khang chốt 09/12/2026).
