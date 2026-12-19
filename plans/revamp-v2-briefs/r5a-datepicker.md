GOAL: Gom bảng chọn ngày (DatePickerUiModel + DatePickerSheet) đang chép nguyên ở feature:today và feature:prayer về MỘT bản trong core:ui, không đổi hành vi.

SCOPE: S2. Chỉ đọc và sửa các file liệt kê dưới đây; cần file khác thì dừng và báo. Một phiên Kiro khác có thể đang sửa core/designsystem cùng lúc: không đụng thư mục đó; build lỗi ở tệp ngoài phạm vi của bạn thì đợi 2 phút chạy lại một lần, vẫn lỗi thì dừng và báo. KHÔNG dùng script sửa hàng loạt (sed -i nhiều file, python viết lại file): sửa từng file bằng công cụ sửa file.

CONTEXT (đường dẫn gốc: <repo>/):
- T = feature/today/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/feature/today/presentation
- P = feature/prayer/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/feature/prayer/presentation
- U = core/ui/src/commonMain/kotlin/com/decoutkhanqindev/hoadang/core/ui
- T/model/today/DatePickerUiModel.kt và P/model/datepicker/DatePickerUiModel.kt giống hệt nhau (chỉ khác dòng package).
- T/screens/today/components/DatePickerSheet.kt và P/screens/prayer/components/DatePickerSheet.kt chỉ khác kiểu Intent (TodayIntent.Picker.* / PrayerIntent.Fill.*) và tên chuỗi (today_picker_* / prayer_picker_*, 9 chuỗi, nội dung giống hệt).
- Nơi dùng: T/screens/today/TodayContent.kt (gọi DatePickerSheet quanh dòng 199), T/screens/today/TodayViewModel.kt, T/screens/today/state/TodayState.kt, P/screens/prayer/PrayerContent.kt (gọi quanh dòng 511), P/screens/prayer/PrayerViewModel.kt, P/screens/prayer/state/PrayerState.kt, feature/today/src/commonTest/kotlin/com/decoutkhanqindev/hoadang/feature/today/TodayViewModelTest.kt, feature/today/src/commonTest/kotlin/com/decoutkhanqindev/hoadang/feature/today/TodayMapperTest.kt.
- core/ui/build.gradle.kts: module dùng plugin hoadang.kmp.compose (đã có compose resources; lớp Res sinh ở package com.decoutkhanqindev.hoadang.core.ui.resources, kiểm tên thật sau khi build).

DO:
1. core/ui/build.gradle.kts: thêm `implementation(project(":core:domain"))` vào khối commonMain dependencies (ngay trên dòng `implementation(project(":core:designsystem"))`).
2. Tạo U/datepicker/DatePickerUiModel.kt: nội dung y hệt T/model/today/DatePickerUiModel.kt, chỉ đổi package thành `com.decoutkhanqindev.hoadang.core.ui.datepicker`.
3. Tạo core/ui/src/commonMain/composeResources/values/strings.xml chứa 9 chuỗi đổi tên `today_picker_X` → `date_picker_X` (giữ nguyên nội dung chữ, thứ tự như trong feature/today/src/commonMain/composeResources/values/strings.xml dòng 37–45). Khung file giống strings.xml của module khác (`<?xml ...?>` + `<resources>`).
4. Tạo U/datepicker/DatePickerSheet.kt: chép T/screens/today/components/DatePickerSheet.kt, đổi package `com.decoutkhanqindev.hoadang.core.ui.datepicker`, chuỗi dùng Res + `date_picker_*` của core:ui, và thay tham số `onIntent` bằng các callback (giữ đúng thứ tự tham số này):
   isVisible: Boolean, picker: DatePickerUiModel, onModeChange: (Boolean) -> Unit, onSelectDate: (LocalDate) -> Unit, onChangeMonth: (Int) -> Unit, onSelectToday: () -> Unit, onConfirm: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier
   Map: onModeChange = onModeChange; onSelect = { index -> picker.cells.getOrNull(index)?.let { onSelectDate(it.date) } }; onPreviousMonth = { onChangeMonth(-1) }; onNextMonth = { onChangeMonth(1) }; onToday = onSelectToday; onConfirm = onConfirm; onDismiss = onDismiss. Các hàm private pickerTitle / pickerSubtitle / monthsLabel / monthLabel giữ nguyên logic.
5. TodayContent.kt: import `com.decoutkhanqindev.hoadang.core.ui.datepicker.DatePickerSheet`; lời gọi truyền callback phát đúng Intent cũ: onModeChange = { onIntent(TodayIntent.Picker.ChangePickerMode(it)) }, onSelectDate = { onIntent(TodayIntent.Picker.SelectPickerDate(it)) }, onChangeMonth = { onIntent(TodayIntent.Picker.ChangePickerMonth(it)) }, onSelectToday = { onIntent(TodayIntent.Picker.SelectPickerToday) }, onConfirm = { onIntent(TodayIntent.Picker.ConfirmPickerDate) }, onDismiss = { onIntent(TodayIntent.Picker.DismissDatePicker) }.
6. PrayerContent.kt: như bước 5 với PrayerIntent.Fill.* (ChangePickerMode, SelectPickerDate, ChangePickerMonth, SelectPickerToday, ConfirmPickerDate, DismissDatePicker).
7. Đổi import trong TodayViewModel.kt, TodayState.kt, PrayerViewModel.kt, PrayerState.kt, TodayViewModelTest.kt, TodayMapperTest.kt từ package cũ (`...feature.today.presentation.model.today.<tên>` / `...feature.prayer.presentation.model.datepicker.<tên>`) sang `com.decoutkhanqindev.hoadang.core.ui.datepicker.<tên>` cho các tên của file model này: DatePickerModeValue, DatePickerUiModel, PickerCellUiModel, PickerLunarMonthUiModel, toPickerCells, toPickerLunarMonths, lastDay, firstDayText, lastDayText, withSelected. Giữ thứ tự import theo bảng chữ cái như file đang làm. Import khác của package model.today (UpcomingKindValue, toDayLeafUiModel, toUiModel…) giữ nguyên.
8. Xoá 4 file: T/model/today/DatePickerUiModel.kt, T/screens/today/components/DatePickerSheet.kt, P/model/datepicker/DatePickerUiModel.kt, P/screens/prayer/components/DatePickerSheet.kt.
9. Xoá 9 chuỗi today_picker_* khỏi feature/today/.../values/strings.xml và 9 chuỗi prayer_picker_* khỏi feature/prayer/.../values/strings.xml (chỉ sau khi grep chắc không còn chỗ dùng).

DON'T:
- Không đụng feature:calendar (nó có bộ chọn ngày riêng, để nguyên).
- Không đổi logic ViewModel, State, Intent, Effect; không đổi tên Effect nào.
- Không viết comment. Không thêm abstraction / wrapper khác ngoài 2 file mới.
- Không sửa file ngoài danh sách (trừ khi build báo import thiếu ở đúng các file trên).

ACCEPTANCE (chạy đủ, dán dòng kết quả):
- grep -rn "today_picker_\|prayer_picker_\|presentation.model.datepicker\|components.DatePickerSheet" feature shared --include='*.kt' --include='*.xml' → rỗng (bỏ qua thư mục build/).
- ./gradlew :core:ui:allTests :feature:today:allTests :feature:prayer:allTests → BUILD SUCCESSFUL, 0 test fail.
- ./gradlew :androidApp:compileDebugKotlin :shared:compileKotlinIosSimulatorArm64 → BUILD SUCCESSFUL.
- bash tools/check-rules.sh → 0 vi phạm.

STOP-IF: build báo lỗi không phải thiếu import / typo ở dòng vừa sửa; test nào fail; cần đổi file ngoài danh sách.
