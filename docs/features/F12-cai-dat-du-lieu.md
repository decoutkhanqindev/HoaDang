# F12. Nền tảng: offline, không tài khoản, cỡ chữ, dữ liệu; Cài đặt (PRD 6.5)

| Mục | Nội dung |
|---|---|
| PRD | docs/prd.md, F12, mục 6.5; F05 (cài đặt nhắc); mục 13 (quyền riêng tư) |
| Bản | 1 |
| Module | `feature:settings` (10.1–10.3, 10.5–10.9), `feature:occasion` (10.4); sao lưu ở `core:data`, `FileTransferManager` ở `core:platform` |
| Design | [`spec/flow-10-settings.md`](../spec/flow-10-settings.md) (10.1–10.9) |
| Trạng thái | Nháp, chờ Khang duyệt |

## Mục tiêu

Mọi tính năng chạy offline, không tài khoản; cỡ chữ theo máy cộng mức trong app; giao diện sáng / tối / theo máy; dữ liệu giữ qua mọi bản cập nhật, sao lưu bằng file (chuyển được giữa Android và iOS) và sao lưu của hệ điều hành; không gửi dữ liệu riêng ra khỏi máy (PRD F12).

## User flow

1. 2.1 icon cài đặt → 10.1 → các mục → 10.2 / 10.3 (→ 10.4) / 11.1 / 10.5 / 10.6 (→ 10.7) / 10.8 / 10.9.
2. Thay đổi ở 10.2, 10.3, 10.4, công tắc ẩn danh: ghi ngay, không có nút lưu. Tắt "Rung khi chạm" ở 10.2 thì cả app không rung, kể cả gõ mõ và chuỗi hạt.
3. 10.5: nhập rồi "Lưu"; rời màn chưa lưu thì hỏi.
4. 10.6: "Xuất file" → chọn nơi lưu → toast; "Chọn file" → chọn tệp → 10.7 → "Khôi phục" → toast.
5. 10.8: xem bản nội dung và nguồn. "Kiểm tra cập nhật" → kết quả bằng toast; nút chỉ hiện khi đã có nơi tải gói mới (`ContentInfo.hasUpdateSource`), bản 1 chưa có.

## Màn hình và trạng thái

| Màn | State (rút gọn) | Ghi chú |
|---|---|---|
| `SettingsScreen` | `display: DisplaySummaryUiModel`, `notifications: NotificationSummaryUiModel`, `widgetSummary`, `devoteeName`, `lastExportedAt: LocalDate?`, `contentVersion`, `contentDate`, `hasAnalyticsSwitch`, `isAnalyticsEnabled`, `appVersion` | Mọi dòng phụ đọc thẳng từ Prefs (rule `architecture.md`: cài đặt không có UseCase) |
| `DisplaySettingsScreen` | `fontLevel`, `readerBackground`, `interest`, `isHapticEnabled`, `preview: MiniLeafUiModel?` | Ghi ngay vào `DisplayPrefs` / `AppShellPrefs` |
| `NotificationSettingsScreen` | `hasPermission`, `canAskAgain`, `isMoonDaysEnabled`, `moonDayTime`, `isMoonDayMorningEnabled`, `occasionsEnabledCount`, `occasionsTotal`, `occasionDaysBefore`, `isAnniversariesEnabled`, `isMindfulnessEnabled`, `mindfulnessIntervalMinutes`, `windowStart`, `windowEnd`, `sheet: TimeSheetValue?` | `TimeSheetValue`: `MOON_DAY_TIME`, `WINDOW` |
| `FestivalRemindersScreen` | `isAllEnabled`, `items: List<OccasionToggleUiModel>` (`occasionId`, `name`, `lunarDateText` / `solarTermName`, `isEnabled`), `daysBefore`, `time` | Không gồm dịp `LunarMonthly` |
| `DevoteeInfoScreen` | `fullName`, `address`, `previewBlocks: List<PrayerBlockUiModel>`, `hasChanges`, `showDiscardConfirm` | Xem trước dùng dòng tín chủ của bài văn khấn mùng 1 trong gói (F07 `GetPrayerUseCase`) |
| `BackupScreen` | `deceasedCount`, `eventCount`, `isIncludePhotos`, `isExporting`, `isImporting`, `pendingRestore: BackupSummaryUiModel?` | 10.7 là `pendingRestore != null`; `BackupSummaryUiModel`: `exportedAt`, `deceasedCount`, `eventCount`, `bytes` (giữ trong ViewModel, không vẽ) |
| `ContentInfoScreen` | `info: ContentInfoUiModel`, `isChecking` | Nguồn theo loại nội dung đọc từ gói |
| `AboutScreen` | `appVersionName`, `appVersionCode`, `showLicenses` | |

## Intent và Effect

| Màn | Intent | Xử lý / Effect |
|---|---|---|
| 10.1 | `NavigateTo<Màn>` (×7), `ToggleAnalytics(isEnabled)` | Ghi `AppShellPrefs.isAnalyticsEnabled`; `Analytics` bỏ mọi event khi tắt |
| 10.2 | `SelectFontLevel`, `SelectThemeMode`, `SelectReaderBackground`, `SelectInterest` | Ghi Prefs; `Theme` đọc lại ngay |
| 10.3 | `ToggleMoonDays`, `ShowTimeSheet` / `DismissTimeSheet`, `ChangeMoonDayTime`, `ToggleMoonDayMorning`, `NavigateToFestivalReminders`, `ToggleAnniversaries`, `ToggleMindfulness`, `ChangeWindow(start, end)`, `NavigateToMindfulnessBell`, `EnableNotifications`, `NotificationPermissionResult` | Ghi Prefs rồi `PlanRemindersUseCase` / `PlanBellsUseCase`; quyền như 2.8 |
| 10.4 | `ToggleAll(isEnabled)`, `ToggleOccasion(id, isEnabled)` | Ghi `NotificationPrefs`; `PlanRemindersUseCase` |
| 10.5 | `ChangeFullName`, `ChangeAddress`, `ConfirmSave`, `NavigateBack`, `ConfirmDiscard`, `DismissDiscard` | Cắt 80 / 150 ký tự; lưu → Effect `NavigateBack` + `ShowMessage(saved)` |
| 10.6 | `ToggleIncludePhotos`, `ExportBackup`, `BackupSaveResult(isSaved)`, `PickRestoreFile`, `RestoreFileResult(bytes?)`, `ConfirmRestore`, `DismissRestore` | `ExportBackupUseCase` → Effect `SaveBackup(bytes, name)` (Screen gọi `FileTransferManager`); `ReadBackupSummaryUseCase` → `pendingRestore` hoặc `ShowMessage(lỗi)`; `ImportBackupUseCase` → `ShowMessage(restored)` |
| 10.8 | `CheckForUpdate` | `CheckContentUpdateUseCase` → `ShowMessage` theo kết quả (flow-10 mục 10.8) |
| 10.9 | `OpenPrivacyPolicy`, `SendFeedback`, `RateApp`, `ShowLicenses` / `DismissLicenses` | Effect `OpenUrl` / `OpenEmail` / `OpenStorePage` |

## Dữ liệu

- Prefs (shared-data mục 4): `AppShellPrefs` (`isAnalyticsEnabled`, `interest`, `lastExportedAt` mới), `DisplayPrefs`, `NotificationPrefs`, `DevoteePrefs`, `MeditationPrefs`, `WidgetPrefs`.
- UseCase: `PlanRemindersUseCase`, `PlanBellsUseCase`, `ObserveOccasionsUseCase`, `ExportBackupUseCase(includePhotos)`, `ReadBackupSummaryUseCase(bytes)`, `ImportBackupUseCase(bytes)`, `GetContentInfoUseCase`, `CheckContentUpdateUseCase`, `GetPrayerUseCase` (xem trước 10.5).
- Sao lưu: `hoadang-YYYYMMDD.zip` = `backup.json` (`schemaVersion`, `exportedAt`, `appVersion`, dữ liệu, Prefs trừ `isOnboardingDone`) + `portraits/<id>.jpg` khi bật "Kèm ảnh" (shared-data mục 8, tech-design mục 13.3). Một định dạng cho cả hai nền tảng (PRD F12).
- Sao lưu của hệ điều hành: Android Auto Backup (giới hạn 25 MB mỗi app, PRD F12) gồm Room, DataStore, thư mục `portraits/` (không gồm `portraits/tmp/`); iOS: dữ liệu nằm trong thư mục được iCloud Backup sao lưu. Cấu hình cụ thể làm ở bước dựng `androidApp` / `iosApp`.
- Không gửi tên người đã khuất, ghi chú, thông tin tín chủ đi đâu (PRD F12, mục 13); góp ý qua email chỉ có bản app, bản nội dung, hệ điều hành.

## Điều hướng

- Destination: `SettingsDestination`, `DisplaySettingsDestination`, `NotificationSettingsDestination`, `FestivalRemindersDestination`, `DevoteeInfoDestination`, `BackupDestination`, `ContentInfoDestination`, `AboutDestination`; mở `WidgetSettingsDestination` (11.1), `MindfulnessBellDestination` (9.9).
- 5.9 "Thêm" mở thẳng `DevoteeInfoDestination`.

## Riêng từng nền tảng

| Việc | Android | iOS |
|---|---|---|
| Xuất / chọn tệp sao lưu | SAF `CreateDocument` / `OpenDocument` | `UIDocumentPickerViewController` (shared-platform `FileTransferManager`) |
| Sao lưu của hệ điều hành | Auto Backup (25 MB) | iCloud Backup |
| Mở cài đặt thông báo | Cài đặt thông báo của app | Cài đặt của app |
| Đánh giá app | Trang app trên Google Play | Trang app trên App Store |
| Giao diện theo máy | Chế độ tối của hệ thống | Dark Mode |

## Đo lường

| Event | Khi | Thuộc tính |
|---|---|---|
| `backup_export` | Xuất file xong, lỗi hoặc huỷ | `result` (`success` / `failed` / `cancelled`) |
| `backup_import` | Khôi phục xong hoặc lỗi, huỷ ở hộp hỏi, file không dùng được. Đóng hộp chọn file thì không gửi, vì app không phân biệt được với file không đọc được | `result` (`success` / `failed` / `cancelled` / `not_backup` / `newer_version`) |

Nền đọc ở 10.2 gửi `reading_settings_change` (F08), chuông chánh niệm ở màn cài đặt thông báo gửi `bell_schedule_set` (F11). Tắt "Gửi dữ liệu sử dụng ẩn danh" thì không gửi event nào (kể cả `app_open`). Công tắc này chỉ hiện khi `Analytics.isRemote` là true; `LogAnalytics` của bản 1 chỉ ghi log trong máy nên công tắc ẩn.

## Tiêu chí chấp nhận

1. Tắt mạng rồi cài mới, mọi tính năng bản 1 vẫn dùng được (PRD F12).
2. Cập nhật từ bất kỳ bản cũ nào không mất dữ liệu: test migration cho mọi phiên bản schema (PRD F12, rule `testing.md`).
3. Xuất file trên Android rồi nhập trên iOS (và ngược lại) ra đủ dữ liệu, kể cả ảnh (PRD F12, F04).
4. Khôi phục lỗi giữa chừng thì dữ liệu cũ còn nguyên.
5. Mọi thay đổi ở 10.3, 10.4 đặt lại lịch nhắc ngay; không quá 2 lời nhắc mùng 1 / rằm / dịp lễ trong một ngày (PRD F05).
6. Tắt gửi dữ liệu ẩn danh thì không có event nào được gửi.
7. Tắt "Rung khi chạm" thì không còn rung ở bất kỳ màn nào (PRD mục 7.4).

## Kế hoạch dựng

| Bước | Việc | Phụ thuộc | Test | Review cuối ([test-plan](../spec/test-plan.md) mục 9) |
|---|---|---|---|---|
| 1 | Sao lưu: `ExportBackupUseCase`, `ReadBackupSummaryUseCase`, `ImportBackupUseCase` (giao dịch, ảnh), `FileTransferManager` hai nền tảng | `core:data`, `core:platform` | T14, F12-1, F12-2, F12-9 | `/code-review`, `/simplify`; tuỳ chọn: ANR (nén, giải nén, ghi tệp, Room) |
| 2 | 10.1, 10.2 (cỡ chữ, giao diện, nền đọc, ưu tiên) | `Theme` (`LocalDensity`, `LocalAppColors` sáng / tối) | F12-3, F12-7 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |
| 3 | 10.3, 10.4 + đặt lại lịch | `PlanRemindersUseCase`, `PlanBellsUseCase` | F12-4, F12-5 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose), ANR (đặt lịch) |
| 4 | 10.5, 10.6, 10.7, 10.8, 10.9 | 1 | F12-6, F12-8, F12-10, F12-11 | `/code-review`, `/simplify`; tuỳ chọn: perf (khi diff đổi Compose) |

## Test

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| F12-1 | `Unit` | `ReadBackupSummaryUseCase`: tệp đúng; tệp lạ; `schemaVersion` mới hơn | Đúng ngày, số đếm; lỗi tệp không hợp lệ; lỗi cần cập nhật app |
| F12-2 | `Unit` (Room trong bộ nhớ) | `ImportBackupUseCase` lỗi ở giữa (tệp ảnh hỏng) | Không đổi dữ liệu cũ |
| F12-3 | `UI JVM` | Chọn "Rất lớn"; chọn "Tối" | `Theme` nhân cỡ chữ 1,3; giao diện tối (khi đã chốt tech-design mục 18 việc 1). iOS: `iOS · sim` |
| F12-12 | `Unit` (ViewModel 10.2), `Máy ảo · drive` | Tắt "Rung khi chạm" rồi gõ mõ, lần hạt | Lưu `isHapticEnabled = false`, giữ các lựa chọn khác; không có lần rung nào |
| F12-4 | `Unit` (ViewModel 10.3) | Tắt mùng 1 / rằm; đổi giờ 19:00; bật 6:00 sáng | `PlanRemindersUseCase` gọi mỗi lần; lịch không còn / đổi giờ / thêm mốc sáng |
| F12-5 | `Unit` | `ReminderPlanner` ngày có cả rằm và một dịp lễ, bật 6:00 sáng | Không quá 2 lời nhắc loại này trong ngày (PRD F05); ưu tiên theo PRD mục 8.2 |
| F12-6 | `UI JVM` | 10.5 gõ tên, địa chỉ | Câu xem trước đổi ngay; "Lưu" về màn trước, 5.8 điền tên |
| F12-7 | `UI JVM` (`FakeAnalytics`) | Tắt ẩn danh rồi đi 3 màn có event | Không event nào |
| F12-8 | `Preview` | 10.1–10.9 (sáng, 360 × khung); 10.1 tối; 10.3 có thẻ quyền tắt; 10.1, 10.5 ở `fontScale = 2f`; 10.6, 10.7 sau khi vẽ lại | Khớp ảnh `10.0x_*.png` qua `ui_compare.py` và khối "Bố cục (tự trích)" ±1 dp |
| F12-9 | `Máy ảo · drive` | Xuất file (SAF) → xoá dữ liệu app → khôi phục từ file đó | Đủ dữ liệu, ảnh; lịch nhắc đặt lại (`dumpsys alarm`). iOS: `iOS · XCUITest` |
| F12-10 | `Máy ảo · drive` | Cài mới khi tắt mạng (`drive.py net off`), đi qua mọi luồng chính | Dùng được hết (PRD F12, tiêu chí 1). iOS: `Máy thật` |
| F12-11 | `Máy thật` (Android và iPhone) | Xuất trên Android, nhập trên iPhone; và ngược lại | Đủ dữ liệu, ảnh (PRD F12, tiêu chí 3) |
| F12-12 | `Máy ảo · class` | Migration Room từ mọi phiên bản schema (T3) | Không mất dữ liệu. iOS: `iOS · sim` |

## Câu hỏi mở

- Cách dựng giao diện tối (tech-design mục 18 việc 1).
- Đường dẫn chính sách quyền riêng tư, email góp ý, mã app trên hai kho (flow-10 mục 10.9).
- Vẽ lại 10.6 (tệp zip, công tắc "Kèm ảnh") và 10.7 (sheet).
