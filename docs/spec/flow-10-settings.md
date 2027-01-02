# Luồng 10. Cài đặt và dữ liệu (PRD 6.5, F12)

| Mục | Nội dung |
|---|---|
| Màn | 10.1–10.9 ([user-flow](../design/user-flow.md) mục 10) |
| Module | `feature:settings` (10.1–10.3, 10.5–10.9, 11.1); `feature:occasion` (10.4, shared-architecture mục 1) |
| Destination | `SettingsDestination`, `DisplaySettingsDestination`, `NotificationSettingsDestination`, `FestivalRemindersDestination`, `DevoteeInfoDestination`, `BackupDestination` (sheet 10.7), `ContentInfoDestination`, `AboutDestination` |
| Logic, State / Intent / Effect, test | [`features/F12-cai-dat-du-lieu.md`](../features/F12-cai-dat-du-lieu.md) |
| Dùng chung | `AppTopBar`, `AppSectionLabel`, `AppGlass`, `AppValueRow`, `AppSwitchRow`, `AppSegmentedTabs`, `AppTextField`, `AppTextArea`, `AppPrimaryButton`, `AppSecondaryButton`, `AppTextButton`, `AppConfirmSheet`, `AppSheet`, `AppTimeWheel`, `AppDayLeaf` (xem trước), `AppLogo`, `AppToastHost` |
| Dữ liệu | `DataStoreManager` (`AppShellPrefs`, `DisplayPrefs`, `NotificationPrefs`, `DevoteePrefs`, `MeditationPrefs`, `WidgetPrefs`), `PlanRemindersUseCase`, `PlanBellsUseCase`, `ObserveOccasionsUseCase`, `ExportBackupUseCase`, `ImportBackupUseCase`, `GetContentInfoUseCase`, `CheckContentUpdateUseCase`, `GetPrayerUseCase` (xem trước 10.5); `PermissionManager`, `SystemSettingsManager`, `FileTransferManager`, `ShareManager` |
| Dữ liệu mẫu | Cỡ chữ "Lớn", giao diện theo máy; tín chủ Nguyễn Văn An, phường Hoàn Kiếm, Hà Nội; xuất file lần cuối 01/12/2026; 5 ngày giỗ, 2 sự kiện; bản nội dung 1.0.3 (01/12/2026); app 1.0.0 (100); 8 / 11 dịp lễ đang nhắc |

## Màn 10.1 Cài đặt (`SettingsScreen`)

<!-- auto:image 10.1 -->
![10.1 Cài đặt](../design/screens/10.01_Settings.png)
<!-- /auto -->

<!-- auto:nav 10.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 10.2 Hiển thị, 10.3 Cài đặt thông báo, 10.5 Thông tin tín chủ, 10.6 Sao lưu và khôi phục, 10.7 Khôi phục từ file, 10.8 Nội dung, 10.9 Giới thiệu, 11.1 Cài đặt widget.
- Đi tới:
  - tap "Quay lại" → 2.1 Hôm nay
  - tap "Hiển thị" → 10.2 Hiển thị
  - tap "Thông báo" → 10.3 Cài đặt thông báo
  - tap "Widget" → 11.1 Cài đặt widget
  - tap "Thông tin tín chủ" → 10.5 Thông tin tín chủ
  - tap "Sao lưu và khôi phục" → 10.6 Sao lưu và khôi phục
  - tap "Nội dung" → 10.8 Nội dung
  - tap "Giới thiệu, góp ý" → 10.9 Giới thiệu
<!-- /auto -->

<!-- auto:layout 10.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 2.1 Hôm nay
    - icon `caret-left` 24 dp
  - "Cài đặt" · `HeadlineSmall` · `Text/Primary`
- "ỨNG DỤNG" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,116 · 328×188` · bo 20
  - **Row** `33,119 · 294×61` · nhãn "Hiển thị", → 10.2 Hiển thị
    - **Medal** `33,133 · 32×32` · bo 50%
      - icon `text-aa` 17 dp
    - "Hiển thị" · `BodyLargeSemiBold` · `Text/Primary`
    - "Cỡ chữ Lớn" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,180 · 294×61` · nhãn "Thông báo", → 10.3 Cài đặt thông báo
    - icon `hd-bell` 32 dp
    - "Thông báo" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mùng 1, rằm, dịp lễ, giỗ, chuông" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,241 · 294×60` · nhãn "Widget", → 11.1 Cài đặt widget
    - icon `hd-today` 32 dp
    - "Widget" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ngày ngang đang dùng" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "ĐIỀN SẴN VÀO VĂN KHẤN" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,346 · 328×66` · bo 20
  - **Row** `33,349 · 294×60` · nhãn "Thông tin tín chủ", → 10.5 Thông tin tín chủ
    - **Medal** `33,363 · 32×32` · bo 50%
      - icon `user` 17 dp
    - "Thông tin tín chủ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Nguyễn Văn An" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "DỮ LIỆU" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,454 · 328×127` · bo 20
  - **Row** `33,457 · 294×61` · nhãn "Sao lưu và khôi phục", → 10.6 Sao lưu và khôi phục
    - **Medal** `33,471 · 32×32` · bo 50%
      - icon `download-simple` 17 dp
    - "Sao lưu và khôi phục" · `BodyLargeSemiBold` · `Text/Primary`
    - "Xuất file lần cuối 01/12/2026" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,518 · 294×60` · nhãn "Nội dung", → 10.8 Nội dung
    - icon `hd-sutra` 32 dp
    - "Nội dung" · `BodyLargeSemiBold` · `Text/Primary`
    - "Bản 1.0.3 · 01/12/2026" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "HỖ TRỢ" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,623 · 328×62` · bo 20
  - **Row** `33,626 · 294×56` · nhãn "Giới thiệu, góp ý", → 10.9 Giới thiệu
    - **Medal** `33,638 · 32×32` · bo 50%
      - icon `info` 17 dp
    - "Giới thiệu, góp ý" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
- "Hoa Đăng · phiên bản 1.0.0" · `LabelLarge` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy (từ icon cài đặt của 2.1), cuộn khi chữ lớn. Các nhóm `AppSectionLabel` + khối kính nhiều hàng `AppValueRow` (icon, tiêu đề, dòng phụ là trạng thái hiện tại, mũi tên):

| Nhóm | Hàng | Dòng phụ (dữ liệu) | Đích |
|---|---|---|---|
| ỨNG DỤNG | Hiển thị | "Cỡ chữ Lớn · giao diện theo máy" (`DisplayPrefs`) | 10.2 |
| | Thông báo | "Mùng 1, rằm, dịp lễ, giỗ, chuông" (loại đang bật); quyền tắt: "Đang tắt trong cài đặt máy" | 10.3 |
| | Widget | "Ngày ngang đang dùng" (widget đang đặt trên màn hình chính; chưa có: "Chưa thêm widget") | 11.1 |
| ĐIỀN SẴN VÀO VĂN KHẤN | Thông tin tín chủ | Họ tên; chưa có: "Chưa nhập" | 10.5 |
| DỮ LIỆU | Sao lưu và khôi phục | "Xuất file lần cuối 01/12/2026"; chưa xuất: "Chưa xuất file" | 10.6 |
| | Nội dung | "Bản 1.0.3 · 01/12/2026" | 10.8 |
| HỖ TRỢ | Giới thiệu, góp ý | | 10.9 |
| QUYỀN RIÊNG TƯ (chỉ hiện khi `Analytics.isRemote`; bản 1 ẩn, quyết định 20) | `AppSwitchRow` "Gửi dữ liệu sử dụng ẩn danh" | "Không có tên, số điện thoại hay vị trí" | Ghi `AppShellPrefs.isAnalyticsEnabled` |

Dòng cuối "Hoa Đăng · phiên bản 1.0.0" (`Text/Muted`, giữa).

<!-- auto:actions 10.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 2.1 Hôm nay |
| Hiển thị | Row | 294×61 | → 10.2 Hiển thị |
| Thông báo | Row | 294×61 | → 10.3 Cài đặt thông báo |
| Widget | Row | 294×60 | → 11.1 Cài đặt widget |
| Thông tin tín chủ | Row | 294×60 | → 10.5 Thông tin tín chủ |
| Sao lưu và khôi phục | Row | 294×61 | → 10.6 Sao lưu và khôi phục |
| Nội dung | Row | 294×60 | → 10.8 Nội dung |
| Giới thiệu, góp ý | Row | 294×56 | → 10.9 Giới thiệu |
<!-- /auto -->

<!-- auto:strings 10.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `settings_cai_dat` | Cài đặt |
| `settings_ung_dung` | ỨNG DỤNG |
| `settings_hien_thi` | Hiển thị |
| `settings_co_chu_lon` | Cỡ chữ Lớn |
| `settings_thong_bao` | Thông báo |
| `settings_mung_n_ram_dip_le_gio_chuong` | Mùng {n}, rằm, dịp lễ, giỗ, chuông (có dữ liệu) |
| `settings_widget` | Widget |
| `settings_ngay_ngang_dang_dung` | Ngày ngang đang dùng |
| `settings_dien_san_vao_van_khan` | ĐIỀN SẴN VÀO VĂN KHẤN |
| `settings_thong_tin_tin_chu` | Thông tin tín chủ |
| `settings_nguyen_van_an` | Nguyễn Văn An |
| `settings_du_lieu` | DỮ LIỆU |
| `settings_sao_luu_va_khoi_phuc` | Sao lưu và khôi phục |
| `settings_xuat_file_lan_cuoi_n_n_n` | Xuất file lần cuối {n}/{n}/{n} (có dữ liệu) |
| `settings_noi_dung` | Nội dung |
| `settings_ban_n_n_n_n` | Bản {n} · {n}/{n}/{n} (có dữ liệu) |
| `settings_ho_tro` | HỖ TRỢ |
| `settings_gioi_thieu_gop_y` | Giới thiệu, góp ý |
| `settings_hoa_dang_phien_ban_n` | Hoa Đăng · phiên bản {n} (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 10.1 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Hiển thị (nút); Thông báo (nút); Widget (nút); Thông tin tín chủ (nút); Sao lưu và khôi phục (nút); Nội dung (nút); Giới thiệu, góp ý (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 10.2 Hiển thị (`DisplaySettingsScreen`)

<!-- auto:image 10.2 -->
![10.2 Hiển thị](../design/screens/10.02_DisplaySettings.png)
<!-- /auto -->

<!-- auto:nav 10.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×860 dp, cuộn dọc.
- Vào từ: 10.1 Cài đặt.
- Đi tới:
  - tap "Quay lại" → 10.1 Cài đặt
<!-- /auto -->

<!-- auto:layout 10.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Hiển thị" · `HeadlineSmall` · `Text/Primary`
- "CỠ CHỮ" · `LabelMediumBold` · `Gold/Text`
- "THỨ BA" · `Number14` · `Ink/On primary`
- "12 · 2026" · `Number14` · `Ink/On primary`
- "8" · `Number100` · `Primary/Deep`
- "30 tháng 10" · `HeadlineLarge` · `Accent/Red deep`
- "năm Bính Ngọ" · `BodyLargeMedium` · `Text/Muted`
- **Link** "Aa Vừa" `16,335 · 103×112` · tắt, bo 18
  - "Aa" · `HeadlineMedium` · `Text/Primary`
  - "Vừa" · `BodyMediumMedium` · `Text/Body`
- **Link** "Aa Lớn" `129,335 · 103×112` · bật, bo 18
  - "Aa" · `DisplayMedium` · `Primary/Deep`
  - "Lớn" · `BodyMediumBold` · `Primary/Deep`
- **Link** "Aa Rất lớn" `241,335 · 103×112` · tắt, bo 18
  - "Aa" · `DisplayLarge` · `Text/Primary`
  - "Rất lớn" · `BodyMediumMedium` · `Text/Body`
- "Theo cỡ chữ của máy, cộng thêm mức bạn chọn." · `BodySmall` · `Text/Muted`
- "NỀN MÀN ĐỌC" · `LabelMediumBold` · `Gold/Text`
- **Chip/On** `16,520 · 100×40` · đang chọn, bo 14
  - "Sáng" · `BodyMediumBold` · `Primary/Deep`
- **Chip/Off** `124,520 · 100×40` · bo 14
  - "Ngà" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `232,520 · 100×40` · bo 14
  - "Tối" · `BodyMediumMedium` · `Text/Body`
- "MÀN HÔM NAY ƯU TIÊN" · `LabelMediumBold` · `Gold/Text`
- **Chip/Off** `16,604 · 98×40` · bo 14
  - "Lịch và lễ" · `BodyMediumMedium` · `Text/Body`
- **Chip/Off** `122,604 · 77×40` · bo 14
  - "Tu tập" · `BodyMediumMedium` · `Text/Body`
- **Chip/On** `207,604 · 76×40` · đang chọn, bo 14
  - "Cả hai" · `BodyMediumBold` · `Primary/Deep`
- "Đổi thứ tự thẻ Sắp tới và lối tắt tu tập trên màn Hôm nay." · `BodySmall` · `Text/Muted`
- "RUNG" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,734 · 328×85` · bo 20
  - **Row** `33,737 · 294×79`
    - "Rung khi chạm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tắt thì cả app không rung, kể cả gõ mõ và chuỗi hạt." · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,761 · 52×32` · nhãn "Rung khi chạm", bật, bo 16
<!-- /auto -->

**Ghi chú bố cục và hành vi.** Màn đẩy. "CỠ CHỮ": tờ lịch xem trước + ba ô "Vừa / Lớn / Rất lớn" (như 1.3) + "Theo cỡ chữ của máy, cộng thêm mức bạn chọn."; "GIAO DIỆN": bỏ ở bản v2 (Khang chốt bỏ giao diện tối 19/12/2026; `DisplayPrefs.themeMode` còn lưu nhưng không đọc, README revamp-v2 Q4); "NỀN MÀN ĐỌC": "Sáng / Ngà / Tối" (`readerBackground`, như 6.2); "MÀN HÔM NAY ƯU TIÊN": "Lịch và lễ / Tu tập / Cả hai" (`AppShellPrefs.interest`) + "Đổi thứ tự thẻ Sắp tới và lối tắt tu tập trên màn Hôm nay."; "RUNG": khối kính một hàng `AppSwitchRow` "Rung khi chạm" (`DisplayPrefs.isHapticEnabled`, mặc định bật), tắt thì `LocalHaptic` của `Theme` và `LocalHapticFeedback` của Compose (chọn chữ trong ô nhập) đều không làm gì nên mọi màn không rung, kể cả gõ mõ (7.2) và chuỗi hạt (7.7); công tắc "Rung mỗi hạt" của 7.10 giữ nguyên lựa chọn riêng. Mọi lựa chọn ghi ngay, áp ngay (cỡ chữ đổi cả màn đang xem).

<!-- auto:strings 10.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `display_settings_hien_thi` | Hiển thị |
| `display_settings_co_chu` | CỠ CHỮ |
| `display_settings_thu_ba` | THỨ BA |
| `display_settings_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `display_settings_nam_binh_ngo` | năm Bính Ngọ |
| `display_settings_aa` | Aa |
| `display_settings_vua` | Vừa |
| `display_settings_lon` | Lớn |
| `display_settings_rat_lon` | Rất lớn |
| `display_settings_theo_co_chu_cua_may_cong_them_muc` | Theo cỡ chữ của máy, cộng thêm mức bạn chọn. |
| `display_settings_nen_man_doc` | NỀN MÀN ĐỌC |
| `display_settings_sang` | Sáng |
| `display_settings_nga` | Ngà |
| `display_settings_toi` | Tối |
| `display_settings_man_hom_nay_uu_tien` | MÀN HÔM NAY ƯU TIÊN |
| `display_settings_lich_va_le` | Lịch và lễ |
| `display_settings_tu_tap` | Tu tập |
| `display_settings_ca_hai` | Cả hai |
| `display_settings_doi_thu_tu_the_sap_toi_va_loi_tat` | Đổi thứ tự thẻ Sắp tới và lối tắt tu tập trên màn Hôm nay. |
| `display_settings_rung` | RUNG |
| `display_settings_rung_khi_cham` | Rung khi chạm |
| `display_settings_tat_thi_ca_app_khong_rung_ke_ca_go` | Tắt thì cả app không rung, kể cả gõ mõ và chuỗi hạt. |
<!-- /auto -->

## Màn 10.3 Thông báo (`NotificationSettingsScreen`)

<!-- auto:image 10.3 -->
![10.3 Cài đặt thông báo](../design/screens/10.03_NotificationSettings.png)
<!-- /auto -->

<!-- auto:nav 10.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×900 dp, cuộn dọc.
- Vào từ: 10.1 Cài đặt, 10.4 Nhắc dịp lễ.
- Đi tới:
  - external "Thông báo đến máy" → 11.4 Thông báo mẫu
  - tap "Quay lại" → 10.1 Cài đặt
  - tap "Dịp lễ trong năm" → 10.4 Nhắc dịp lễ
- Bước của hệ điều hành: Mở cài đặt thông báo của app trong hệ điều hành.
<!-- /auto -->

<!-- auto:layout 10.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Thông báo" · `HeadlineSmall` · `Text/Primary`
- icon `bell-ringing` 24 dp
- "Thông báo đang tắt trong cài đặt máy" · `BodyMediumBold` · `Text/Primary`
- "Bật lại để nhận nhắc mùng 1, rằm, giỗ." · `BodySmall` · `Text/Body`
- **Button/Text** `259,123 · 70×48`
  - "Mở cài đặt" · `BodySmallBold` · `Primary/Main`
- "MÙNG 1 VÀ RẰM" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,244 · 328×180` · bo 20
  - **Row** `33,247 · 294×56`
    - icon `hd-moon-full` 32 dp
    - "Nhắc mùng 1 và rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - **Switch/On** `275,259 · 52×32` · nhãn "Nhắc mùng 1 và rằm", bật, bo 16
  - **Row** `33,303 · 294×56` · nhãn "Giờ nhắc hôm trước"
    - **Medal** `33,315 · 32×32` · bo 50%
      - icon `clock` 17 dp
    - "Giờ nhắc hôm trước" · `BodyLargeSemiBold` · `Text/Primary`
    - "18:00" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,359 · 294×62`
    - **Medal** `33,374 · 32×32` · bo 50%
      - icon `sun-horizon` 17 dp
    - "Thêm 6:00 sáng của ngày đó" · `BodyLargeSemiBold` · `Text/Primary`
    - **Switch/Off** `275,374 · 52×32` · nhãn "Thêm 6:00 sáng của ngày đó", tắt, bo 16
- "DỊP LỄ" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,466 · 328×85` · bo 20
  - **Row** `33,469 · 294×79` · nhãn "Dịp lễ trong năm", → 10.4 Nhắc dịp lễ
    - icon `hd-festival` 32 dp
    - "Dịp lễ trong năm" · `BodyLargeSemiBold` · `Text/Primary`
    - "8 dịp đang bật · trước 7 ngày và 1 ngày" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
- "GIỖ" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,593 · 328×85` · bo 20
  - **Row** `33,596 · 294×79`
    - icon `hd-portrait` 32 dp
    - "Nhắc ngày giỗ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Từng ngày giỗ có giờ nhắc riêng" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,620 · 52×32` · nhãn "Nhắc ngày giỗ", bật, bo 16
- "CHUÔNG CHÁNH NIỆM" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,720 · 328×123` · bo 20
  - **Row** `33,723 · 294×61`
    - icon `hd-bell` 32 dp
    - "Chuông chánh niệm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mỗi 30 phút" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,737 · 52×32` · nhãn "Chuông chánh niệm", bật, bo 16
  - **Row** `33,784 · 294×56` · nhãn "Khung giờ"
    - **Medal** `33,796 · 32×32` · bo 50%
      - icon `clock` 17 dp
    - "Khung giờ" · `BodyLargeSemiBold` · `Text/Primary`
    - "7:00 – 21:00" · `BodyMediumMedium` · `Text/Muted`
    - icon `caret-right` 20 dp
- "Khoảng cách, ngày và tiếng chuông chỉnh ở tab Tu tập." · `BodySmall` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục và hành vi**

- Màn đẩy, cuộn (khung 900).
- Thẻ đỏ khi quyền thông báo đang tắt: "Thông báo đang tắt trong cài đặt máy", "Bật lại để nhận nhắc mùng 1, rằm, giỗ.", nút "Mở cài đặt" (còn hỏi được: hỏi quyền; không: `SystemSettingsManager.openNotificationSettings()`). Quay lại app thì đọc lại quyền.
- "MÙNG 1 VÀ RẰM": `AppSwitchRow` "Nhắc mùng 1 và rằm" (`isMoonDaysEnabled`); `AppValueRow` "Giờ nhắc hôm trước 18:00" (`moonDayTime`, sheet `AppTimeWheel`); `AppSwitchRow` "Thêm 6:00 sáng của ngày đó" (`isMoonDayMorningEnabled`). Tắt công tắc đầu thì hai hàng dưới mờ 0,6, không bấm được.
- "DỊP LỄ": `AppValueRow` "Dịp lễ trong năm" · "8 dịp đang bật · trước 7 ngày và 1 ngày" → 10.4.
- "GIỖ": `AppSwitchRow` "Nhắc ngày giỗ" · "Từng ngày giỗ có giờ nhắc riêng" (`isAnniversariesEnabled`; giờ riêng chỉnh ở 4.6).
- "CHUÔNG CHÁNH NIỆM": `AppSwitchRow` "Chuông chánh niệm" · "Mỗi 30 phút" (`MeditationPrefs.isMindfulnessEnabled`); `AppValueRow` "Khung giờ 7:00 – 21:00" (sheet hai `AppTimeWheel` "Từ", "Đến"); câu "Khoảng cách, ngày và tiếng chuông chỉnh ở tab Tu tập." (chạm chữ "tab Tu tập" mở 9.9).
- Mọi thay đổi ghi ngay, rồi đặt lại lịch (`PlanRemindersUseCase`; chuông: `PlanBellsUseCase`).

<!-- auto:strings 10.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `notification_settings_thong_bao` | Thông báo |
| `notification_settings_thong_bao_dang_tat_trong_cai_dat_m` | Thông báo đang tắt trong cài đặt máy |
| `notification_settings_bat_lai_de_nhan_nhac_mung_n_ram_gi` | Bật lại để nhận nhắc mùng {n}, rằm, giỗ. (có dữ liệu) |
| `notification_settings_mo_cai_dat` | Mở cài đặt |
| `notification_settings_mung_n_va_ram` | MÙNG {n} VÀ RẰM (có dữ liệu) |
| `notification_settings_nhac_mung_n_va_ram` | Nhắc mùng {n} và rằm (có dữ liệu) |
| `notification_settings_gio_nhac_hom_truoc` | Giờ nhắc hôm trước |
| `notification_settings_them_n_n_sang_cua_ngay_do` | Thêm {n}:{n} sáng của ngày đó (có dữ liệu) |
| `notification_settings_dip_le` | DỊP LỄ |
| `notification_settings_dip_le_trong_nam` | Dịp lễ trong năm |
| `notification_settings_n_dip_dang_bat_truoc_n_ngay_va_n_n` | {n} dịp đang bật · trước {n} ngày và {n} ngày (có dữ liệu) |
| `notification_settings_gio` | GIỖ |
| `notification_settings_nhac_ngay_gio` | Nhắc ngày giỗ |
| `notification_settings_tung_ngay_gio_co_gio_nhac_rieng` | Từng ngày giỗ có giờ nhắc riêng |
| `notification_settings_chuong_chanh_niem` | CHUÔNG CHÁNH NIỆM |
| `notification_settings_chuong_chanh_niem` | Chuông chánh niệm |
| `notification_settings_moi_n_phut` | Mỗi {n} phút (có dữ liệu) |
| `notification_settings_khung_gio` | Khung giờ |
| `notification_settings_khoang_cach_ngay_va_tieng_chuong_c` | Khoảng cách, ngày và tiếng chuông chỉnh ở tab Tu tập. |
<!-- /auto -->

## Màn 10.4 Nhắc dịp lễ (`FestivalRemindersScreen`)

<!-- auto:image 10.4 -->
![10.4 Nhắc dịp lễ](../design/screens/10.04_FestivalReminders.png)
<!-- /auto -->

<!-- auto:nav 10.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×920 dp, cuộn dọc.
- Vào từ: 10.3 Cài đặt thông báo.
- Đi tới:
  - tap "Quay lại" → 10.3 Cài đặt thông báo
<!-- /auto -->

<!-- auto:layout 10.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.3 Cài đặt thông báo
    - icon `caret-left` 24 dp
  - "Nhắc dịp lễ" · `HeadlineSmall` · `Text/Primary`
- **Group** `16,92 · 328×66` · bo 20
  - **Row** `33,95 · 294×60`
    - icon `hd-festival` 32 dp
    - "Nhắc tất cả dịp lễ" · `BodyLargeSemiBold` · `Text/Primary`
    - "8/11 dịp đang bật" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,109 · 52×32` · nhãn "Nhắc tất cả dịp lễ", bật, bo 16
- "Nhắc trước 7 ngày và trước 1 ngày, lúc 18:00." · `BodySmall` · `Text/Muted`
- **Group** `16,203 · 328×676` · bo 20
  - **Row** `33,206 · 294×61`
    - "Tết Nguyên Đán" · `BodyLargeSemiBold` · `Text/Primary`
    - "Mùng 1 tháng Giêng âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,220 · 52×32` · nhãn "Tết Nguyên Đán", bật, bo 16
  - **Row** `33,267 · 294×61`
    - "Tết Nguyên Tiêu" · `BodyLargeSemiBold` · `Text/Primary`
    - "15 tháng Giêng âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,281 · 52×32` · nhãn "Tết Nguyên Tiêu", bật, bo 16
  - **Row** `33,328 · 294×61`
    - "Tết Hàn Thực" · `BodyLargeSemiBold` · `Text/Primary`
    - "3 tháng 3 âm" · `BodySmall` · `Text/Muted`
    - **Switch/Off** `275,342 · 52×32` · nhãn "Tết Hàn Thực", tắt, bo 16
  - **Row** `33,389 · 294×61`
    - "Giỗ Tổ Hùng Vương" · `BodyLargeSemiBold` · `Text/Primary`
    - "10 tháng 3 âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,403 · 52×32` · nhãn "Giỗ Tổ Hùng Vương", bật, bo 16
  - **Row** `33,450 · 294×61`
    - "Thanh minh, tảo mộ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Tiết Thanh minh" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,464 · 52×32` · nhãn "Thanh minh, tảo mộ", bật, bo 16
  - **Row** `33,511 · 294×61`
    - "Lễ Phật Đản" · `BodyLargeSemiBold` · `Text/Primary`
    - "15 tháng 4 âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,525 · 52×32` · nhãn "Lễ Phật Đản", bật, bo 16
  - **Row** `33,572 · 294×61`
    - "Tết Đoan Ngọ" · `BodyLargeSemiBold` · `Text/Primary`
    - "5 tháng 5 âm" · `BodySmall` · `Text/Muted`
    - **Switch/Off** `275,586 · 52×32` · nhãn "Tết Đoan Ngọ", tắt, bo 16
  - **Row** `33,633 · 294×61`
    - "Lễ Vu Lan" · `BodyLargeSemiBold` · `Text/Primary`
    - "15 tháng 7 âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,647 · 52×32` · nhãn "Lễ Vu Lan", bật, bo 16
  - **Row** `33,694 · 294×61`
    - "Tết Trung Thu" · `BodyLargeSemiBold` · `Text/Primary`
    - "15 tháng 8 âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,708 · 52×32` · nhãn "Tết Trung Thu", bật, bo 16
  - **Row** `33,755 · 294×61`
    - "Tết Hạ Nguyên" · `BodyLargeSemiBold` · `Text/Primary`
    - "10 tháng 10 âm" · `BodySmall` · `Text/Muted`
    - **Switch/Off** `275,769 · 52×32` · nhãn "Tết Hạ Nguyên", tắt, bo 16
  - **Row** `33,816 · 294×60`
    - "Tết ông Công ông Táo" · `BodyLargeSemiBold` · `Text/Primary`
    - "23 tháng Chạp âm" · `BodySmall` · `Text/Muted`
    - **Switch/On** `275,830 · 52×32` · nhãn "Tết ông Công ông Táo", bật, bo 16
<!-- /auto -->

**Ghi chú bố cục và hành vi.** Màn đẩy, cuộn (khung 920). Thẻ đầu: `AppSwitchRow` "Nhắc tất cả dịp lễ" · "8/11 dịp đang bật" (`isOccasionsEnabled`); câu "Nhắc trước 7 ngày và trước 1 ngày, lúc 9:00." ghép từ `occasionDaysBefore`, `occasionTime` (bản vẽ ghi 18:00, PRD ghi 9:00: theo PRD, quyết định 2). Danh sách dịp (không gồm mùng 1, rằm hằng tháng) theo thứ tự trong năm âm: tên + ngày âm ("Mùng 1 tháng Giêng âm"; dịp theo tiết khí: "Tiết Thanh minh"), công tắc riêng (`occasionEnabled[id]`, mặc định theo `isReminderDefault` của gói nội dung). Tắt công tắc tổng thì danh sách mờ 0,6, giữ lựa chọn riêng. Tên, ngày, số dịp lấy từ gói nội dung: gói `0.3.0` có 12 dịp (thêm Giao thừa) và Tết Hạ Nguyên là "15 tháng 10 âm", khác số "10 tháng 10 âm" trong bản vẽ (nguồn ở `plans/dip-le-noi-dung.md`).

<!-- auto:strings 10.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `festival_reminders_nhac_dip_le` | Nhắc dịp lễ |
| `festival_reminders_nhac_tat_ca_dip_le` | Nhắc tất cả dịp lễ |
| `festival_reminders_n_n_dip_dang_bat` | {n}/{n} dịp đang bật (có dữ liệu) |
| `festival_reminders_nhac_truoc_n_ngay_va_truoc_n_ngay` | Nhắc trước {n} ngày và trước {n} ngày, lúc {n}:{n}. (có dữ liệu) |
| `festival_reminders_tet_nguyen_dan` | Tết Nguyên Đán |
| `festival_reminders_mung_n_thang_gieng_am` | Mùng {n} tháng Giêng âm (có dữ liệu) |
| `festival_reminders_tet_nguyen_tieu` | Tết Nguyên Tiêu |
| `festival_reminders_n_thang_gieng_am` | {n} tháng Giêng âm (có dữ liệu) |
| `festival_reminders_tet_han_thuc` | Tết Hàn Thực |
| `festival_reminders_n_thang_n_am` | {n} tháng {n} âm (có dữ liệu) |
| `festival_reminders_gio_to_hung_vuong` | Giỗ Tổ Hùng Vương |
| `festival_reminders_thanh_minh_tao_mo` | Thanh minh, tảo mộ |
| `festival_reminders_tiet_thanh_minh` | Tiết Thanh minh |
| `festival_reminders_le_phat_dan` | Lễ Phật Đản |
| `festival_reminders_tet_doan_ngo` | Tết Đoan Ngọ |
| `festival_reminders_le_vu_lan` | Lễ Vu Lan |
| `festival_reminders_tet_trung_thu` | Tết Trung Thu |
| `festival_reminders_tet_ha_nguyen` | Tết Hạ Nguyên |
| `festival_reminders_tet_ong_cong_ong_tao` | Tết ông Công ông Táo |
| `festival_reminders_n_thang_chap_am` | {n} tháng Chạp âm (có dữ liệu) |
<!-- /auto -->

## Màn 10.5 Thông tin tín chủ (`DevoteeInfoScreen`)

<!-- auto:image 10.5 -->
![10.5 Thông tin tín chủ](../design/screens/10.05_DevoteeInfo.png)
<!-- /auto -->

<!-- auto:nav 10.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 5.9 Văn khấn · chưa có tín chủ, 10.1 Cài đặt.
- Đi tới:
  - tap "Quay lại" → 10.1 Cài đặt
  - tap "Lưu" → 10.1 Cài đặt
<!-- /auto -->

<!-- auto:layout 10.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Thông tin tín chủ" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `316,32 · 28×48` · → 10.1 Cài đặt
    - "Lưu" · `BodyMediumBold` · `Primary/Main`
- **Field/Text** `16,96 · 328×76`
  - "Họ và tên tín chủ" · `LabelLargeSemiBold` · `Text/Muted`
- **Field/Text** `16,188 · 328×100`
  - "Địa chỉ" · `LabelLargeSemiBold` · `Text/Muted`
  - "Ghi như khi khấn: số nhà, đường, phường, tỉnh" · `LabelLarge` · `Text/Muted`
- icon `shield-check` 20 dp
- "Chỉ lưu trên máy, không gửi đi đâu." · `BodySmallSemiBold` · `Text/Body`
- **Glass** `16,340 · 328×148` · bo 20
  - "XEM TRƯỚC TRONG LỜI KHẤN" · `LabelMediumBold` · `Gold/Text`
  - "Tín chủ con là , ngụ tại ." · `ReadingMedium` · `Text/Primary`
    - "Nguyễn Văn An" · `TitleLarge` · `Primary/Deep`
    - "phường Hoàn Kiếm, Hà Nội" · `TitleLarge` · `Primary/Deep`
- **Button/Primary** `16,512 · 328×54` · bo 16, → 10.1 Cài đặt
  - "Lưu" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục và hành vi**

- Màn đẩy; thanh trên ‹ + "Thông tin tín chủ" + nút chữ "Lưu".
- `AppTextField` "Họ và tên tín chủ" (tối đa 80 ký tự); `AppTextArea` "Địa chỉ" (gợi ý "Ghi như khi khấn: số nhà, đường, phường, tỉnh", tối đa 150); câu "Chỉ lưu trên máy, không gửi đi đâu."
- "XEM TRƯỚC TRONG LỜI KHẤN": câu khấn có chỗ điền, đổi ngay khi gõ. Câu này là chữ của văn khấn nên lấy từ gói nội dung đã duyệt (dòng tín chủ của bài văn khấn mùng 1), không viết cứng (quyết định 3).
- `AppPrimaryButton` "Lưu" ở đáy. Cả hai nút ghi `DevoteePrefs`, về màn trước, toast "Đã lưu". Bỏ trống cả hai ô vẫn lưu được (xoá thông tin).
- Rời màn khi đã sửa mà chưa lưu: "Bỏ thay đổi?" như 4.4.

<!-- auto:strings 10.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `devotee_info_thong_tin_tin_chu` | Thông tin tín chủ |
| `devotee_info_luu` | Lưu |
| `devotee_info_ho_va_ten_tin_chu` | Họ và tên tín chủ |
| `devotee_info_dia_chi` | Địa chỉ |
| `devotee_info_ghi_nhu_khi_khan_so_nha_duong_phuo` | Ghi như khi khấn: số nhà, đường, phường, tỉnh |
| `devotee_info_chi_luu_tren_may_khong_gui_di_dau` | Chỉ lưu trên máy, không gửi đi đâu. |
| `devotee_info_xem_truoc_trong_loi_khan` | XEM TRƯỚC TRONG LỜI KHẤN |
| `devotee_info_tin_chu_con_la_ngu_tai` | Tín chủ con là , ngụ tại . |
| `devotee_info_nguyen_van_an` | Nguyễn Văn An |
| `devotee_info_phuong_hoan_kiem_ha_noi` | phường Hoàn Kiếm, Hà Nội |
<!-- /auto -->

## Màn 10.6 Sao lưu và khôi phục (`BackupScreen`)

<!-- auto:image 10.6 -->
![10.6 Sao lưu và khôi phục](../design/screens/10.06_Backup.png)
<!-- /auto -->

<!-- auto:nav 10.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 10.1 Cài đặt, 10.7 Khôi phục từ file.
- Đi tới:
  - tap "Quay lại" → 10.1 Cài đặt
  - tap "Chọn file" → 10.7 Khôi phục từ file
- Bước của hệ điều hành: Xuất: bảng chia sẻ / chọn nơi lưu; Khôi phục: bộ chọn file của hệ điều hành, rồi 10.7.
<!-- /auto -->

<!-- auto:layout 10.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Sao lưu và khôi phục" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×70` · bo 18
  - icon `shield-check` 26 dp
  - "Sao lưu của máy" · `BodyLargeBold` · `Text/Primary`
  - "Theo Sao lưu của Google." · `BodySmall` · `Text/Muted`
- **Glass** `16,176 · 328×231` · bo 20
  - "Xuất file sao lưu" · `TitleLarge` · `Text/Primary`
  - "5 ngày giỗ, 2 sự kiện và cài đặt, trong một file .zip. Mở được …" · `BodyMedium` · `Text/Body`
  - **Row** `33,270 · 294×62`
    - **Medal** `33,285 · 32×32` · bo 50%
      - icon `image` 17 dp
    - "Kèm ảnh người đã khuất" · `BodyLargeSemiBold` · `Text/Primary`
    - **Switch/On** `275,285 · 52×32` · nhãn "Kèm ảnh người đã khuất", bật, bo 16
  - **Button/Primary** `33,340 · 294×50` · bo 16
    - icon `export` 22 dp
    - "Xuất file" · `BodyLargeBold` · `Ink/On primary`
- **Glass** `16,421 · 328×169` · bo 20
  - "Khôi phục từ file" · `TitleLarge` · `Text/Primary`
  - "Dữ liệu trong file thay toàn bộ dữ liệu đang có trên máy, không…" · `BodyMedium` · `Text/Body`
  - **Button/Secondary** `33,523 · 294×50` · bo 16, → 10.7 Khôi phục từ file
    - icon `download-simple` 22 dp
    - "Chọn file" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú bố cục và hành vi**

- Thẻ "Sao lưu của máy": giải thích sao lưu của hệ điều hành đang chạy: Android "Theo Sao lưu của Google." (tối đa 25 MB mỗi app theo PRD F12), iPhone "Theo sao lưu iCloud." (quyết định 19). Không hiện ngày "lần cuối": hợp đồng `core:platform` chưa có cách đọc trạng thái sao lưu của máy (quyết định 4).
- Thẻ "Xuất file sao lưu": "5 ngày giỗ, 2 sự kiện và cài đặt, trong một file .zip. Mở được trên Android và iPhone." (đếm thật; tệp zip có thư mục ảnh theo tech-design mục 13.3: quyết định 5); `AppSwitchRow` "Kèm ảnh người đã khuất" (bật sẵn, tech-design mục 13.3: quyết định 5); `AppPrimaryButton` "Xuất file" → `ExportBackupUseCase(includePhotos)` → `FileTransferManager.saveBackup(bytes, "hoadang-YYYYMMDD.zip")` (Android: tạo tệp bằng SAF; iOS: bảng lưu tệp). Xong: toast "Đã xuất file", dòng 10.1 đổi ngày.
- Thẻ "Khôi phục từ file": "Dữ liệu trong file thay toàn bộ dữ liệu đang có trên máy, không gộp."; `AppSecondaryButton` "Chọn file" → `FileTransferManager.pickBackup()` → đọc phần đầu tệp → 10.7.
- Lỗi: tệp không phải sao lưu của app → toast "File này không phải bản sao lưu của Hoa Đăng"; `schemaVersion` mới hơn app → toast "File từ bản app mới hơn. Cập nhật app rồi thử lại." (shared-data T14); huỷ chọn tệp → không đổi gì.
- Đang xuất / đang khôi phục: lớp phủ chặn chạm + vòng xoay trong nút (rule MVI).

<!-- auto:strings 10.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `backup_sao_luu_va_khoi_phuc` | Sao lưu và khôi phục |
| `backup_sao_luu_cua_may` | Sao lưu của máy |
| `backup_theo_sao_luu_cua_google` | Theo Sao lưu của Google. |
| `backup_xuat_file_sao_luu` | Xuất file sao lưu |
| `backup_n_ngay_gio_n_su_kien_va_cai_dat_tr` | {n} ngày giỗ, {n} sự kiện và cài đặt, trong một file .zip. Mở được trên Android và iPhone. (có dữ liệu) |
| `backup_kem_anh_nguoi_da_khuat` | Kèm ảnh người đã khuất |
| `backup_xuat_file` | Xuất file |
| `backup_khoi_phuc_tu_file` | Khôi phục từ file |
| `backup_du_lieu_trong_file_thay_toan_bo_du` | Dữ liệu trong file thay toàn bộ dữ liệu đang có trên máy, không gộp. |
| `backup_chon_file` | Chọn file |
<!-- /auto -->

## Màn 10.7 Xác nhận khôi phục (`RestoreConfirmSheet`)

<!-- auto:image 10.7 -->
![10.7 Khôi phục từ file](../design/screens/10.07_RestoreSheet.png)
<!-- /auto -->

<!-- auto:nav 10.7 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 10.6 Sao lưu và khôi phục.
- Đi tới:
  - tap "Khôi phục" → 10.1 Cài đặt
  - tap "Huỷ" → 10.6 Sao lưu và khôi phục
<!-- /auto -->

Theo README quyết định 1, bản vẽ đã đổi từ hộp thoại giữa màn thành `AppConfirmSheet` của `BackupScreen`. Nội dung: "Khôi phục từ file?", "File ngày 01/12/2026 có 5 ngày giỗ, 2 sự kiện. Dữ liệu đang có trên máy sẽ bị thay toàn bộ, không gộp." (ngày, số đếm đọc từ `backup.json`), `AppDangerButton` "Khôi phục", `AppTextButton` "Huỷ". "Khôi phục" → `ImportBackupUseCase` (thay toàn bộ, ảnh, đặt lại lịch nhắc, chuông, cập nhật widget) → toast "Đã khôi phục"; lỗi giữa chừng thì giữ nguyên dữ liệu cũ (nhập trong một giao dịch).

<!-- auto:layout 10.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Sao lưu và khôi phục" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×70` · bo 18
  - icon `shield-check` 26 dp
  - "Sao lưu của máy" · `BodyLargeBold` · `Text/Primary`
  - "Theo Sao lưu của Google." · `BodySmall` · `Text/Muted`
- **Glass** `16,176 · 328×231` · bo 20
  - "Xuất file sao lưu" · `TitleLarge` · `Text/Primary`
  - "5 ngày giỗ, 2 sự kiện và cài đặt, trong một file .zip. Mở được …" · `BodyMedium` · `Text/Body`
  - **Row** `33,270 · 294×62`
    - **Medal** `33,285 · 32×32` · bo 50%
      - icon `image` 17 dp
    - "Kèm ảnh người đã khuất" · `BodyLargeSemiBold` · `Text/Primary`
    - **Switch/On** `275,285 · 52×32` · nhãn "Kèm ảnh người đã khuất", bật, bo 16
  - **Button/Primary** `33,340 · 294×50` · bo 16
    - icon `export` 22 dp
    - "Xuất file" · `BodyLargeBold` · `Ink/On primary`
- **Glass** `16,421 · 328×169` · bo 20
  - "Khôi phục từ file" · `TitleLarge` · `Text/Primary`
  - "Dữ liệu trong file thay toàn bộ dữ liệu đang có trên máy, không…" · `BodyMedium` · `Text/Body`
  - **Button/Secondary** `33,523 · 294×50` · bo 16, → 10.7 Khôi phục từ file
    - icon `download-simple` 22 dp
    - "Chọn file" · `BodyLargeBold` · `Primary/Deep`
- **ConfirmSheet** `0,488 · 360×312` · bo 28
  - "Khôi phục từ file?" · `HeadlineSmall` · `Text/Primary`
  - "File ngày 01/12/2026 có 5 ngày giỗ, 2 sự kiện. Dữ liệu đang có …" · `BodyMedium` · `Text/Body`
  - **Button/Danger** `17,635 · 326×54` · bo 16, → 10.1 Cài đặt
    - "Khôi phục" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Text** `165,693 · 29×48` · → 10.6 Sao lưu và khôi phục
    - "Huỷ" · `BodyMediumBold` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 10.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `restore_sheet_sao_luu_va_khoi_phuc` | Sao lưu và khôi phục |
| `restore_sheet_sao_luu_cua_may` | Sao lưu của máy |
| `restore_sheet_theo_sao_luu_cua_google` | Theo Sao lưu của Google. |
| `restore_sheet_xuat_file_sao_luu` | Xuất file sao lưu |
| `restore_sheet_n_ngay_gio_n_su_kien_va_cai_dat_tr` | {n} ngày giỗ, {n} sự kiện và cài đặt, trong một file .zip. Mở được trên Android và iPhone. (có dữ liệu) |
| `restore_sheet_kem_anh_nguoi_da_khuat` | Kèm ảnh người đã khuất |
| `restore_sheet_xuat_file` | Xuất file |
| `restore_sheet_khoi_phuc_tu_file` | Khôi phục từ file |
| `restore_sheet_du_lieu_trong_file_thay_toan_bo_du` | Dữ liệu trong file thay toàn bộ dữ liệu đang có trên máy, không gộp. |
| `restore_sheet_chon_file` | Chọn file |
| `restore_sheet_khoi_phuc_tu_file` | Khôi phục từ file? |
| `restore_sheet_file_ngay_n_n_n_co_n_ngay_gio_n_su` | File ngày {n}/{n}/{n} có {n} ngày giỗ, {n} sự kiện. Dữ liệu đang có trên máy sẽ bị thay toàn bộ, không gộp. (có dữ liệu) |
| `restore_sheet_khoi_phuc` | Khôi phục |
| `restore_sheet_huy` | Huỷ |
<!-- /auto -->

## Màn 10.8 Nội dung (`ContentInfoScreen`)

<!-- auto:image 10.8 -->
![10.8 Nội dung](../design/screens/10.08_ContentInfo.png)
<!-- /auto -->

<!-- auto:nav 10.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 10.1 Cài đặt.
- Đi tới:
  - tap "Quay lại" → 10.1 Cài đặt
<!-- /auto -->

<!-- auto:layout 10.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Nội dung" · `HeadlineSmall` · `Text/Primary`
- **Glass** `16,92 · 328×108` · bo 20
  - "BẢN NỘI DUNG" · `LabelMediumBold` · `Gold/Text`
  - "1.0.3" · `DisplayMedium` · `Text/Primary`
  - "Cập nhật ngày 01/12/2026" · `BodySmall` · `Text/Muted`
  - **Seal** `271,118 · 56×56` · bo 12
    - icon `check` 24 dp
- "NGUỒN THEO LOẠI NỘI DUNG" · `LabelMediumBold` · `Gold/Text`
- **Group** `16,242 · 328×367` · bo 20
  - **Row** `33,245 · 294×80`
    - icon `hd-scroll` 32 dp
    - "Văn khấn" · `BodyLargeSemiBold` · `Text/Primary`
    - "Hoa Đăng soạn theo khuôn văn khấn cổ truyền" · `BodySmall` · `Text/Muted`
  - **Row** `33,325 · 294×61`
    - icon `hd-sutra` 32 dp
    - "Kinh và chú" · `BodyLargeSemiBold` · `Text/Primary`
    - "Bản dịch ghi ở trang từng bài" · `BodySmall` · `Text/Muted`
  - **Row** `33,386 · 294×80`
    - icon `hd-festival` 32 dp
    - "Dịp lễ, ngày nghỉ lễ" · `BodyLargeSemiBold` · `Text/Primary`
    - "Bộ luật Lao động; lịch nghỉ Tết theo thông báo hằng năm" · `BodySmall` · `Text/Muted`
  - **Row** `33,466 · 294×61`
    - **Medal** `33,480 · 32×32` · bo 50%
      - icon `sparkle` 17 dp
    - "Câu mỗi ngày" · `BodyLargeSemiBold` · `Text/Primary`
    - "Ca dao, tục ngữ Việt Nam" · `BodySmall` · `Text/Muted`
  - **Row** `33,527 · 294×79`
    - icon `hd-calendar` 32 dp
    - "Âm lịch" · `BodyLargeSemiBold` · `Text/Primary`
    - "Thuật toán Hồ Ngọc Đức, múi giờ UTC+7" · `BodySmall` · `Text/Muted`
- "Thấy chữ sai trong bài nào, chạm ba chấm ở màn đọc rồi chọn Báo…" · `BodySmall` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục và hành vi.** Màn đẩy, cuộn khi chữ lớn. Thẻ "BẢN NỘI DUNG" (số bản `1.0.3`, "Cập nhật ngày 01/12/2026"; có nơi tải gói mới, tức `ContentInfo.hasUpdateSource`, thì thêm `AppSecondaryButton` "Kiểm tra cập nhật" ở đáy thẻ, bản 1 ẩn: quyết định 21); "NGUỒN THEO LOẠI NỘI DUNG": các hàng Văn khấn, Kinh và chú, Dịp lễ và ngày nghỉ lễ, Câu mỗi ngày, Âm lịch, mỗi hàng ghi nguồn (âm lịch: "Thuật toán Hồ Ngọc Đức, múi giờ UTC+7"); câu cuối chỉ cách báo sai chữ (6.6).

| "Kiểm tra cập nhật" (khi có nút) | Hiển thị |
|---|---|
| Đang kiểm | Vòng xoay trong nút, nút tắt |
| Có bản mới, tải xong | Số bản, ngày đổi; toast "Đã cập nhật nội dung lên bản 1.0.4" |
| Đã mới nhất | Toast "Nội dung đang là bản mới nhất" |
| Không có mạng | Toast "Chưa có mạng, sẽ thử lại sau" (README "Trạng thái chung") |
| Tải hỏng (sai SHA, thiếu tệp) | Giữ bản đang có (shared-data T13); toast "Chưa cập nhật được, sẽ thử lại sau" |

<!-- auto:strings 10.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `content_info_noi_dung` | Nội dung |
| `content_info_ban_noi_dung` | BẢN NỘI DUNG |
| `content_info_cap_nhat_ngay_n_n_n` | Cập nhật ngày {n}/{n}/{n} (có dữ liệu) |
| `content_info_nguon_theo_loai_noi_dung` | NGUỒN THEO LOẠI NỘI DUNG |
| `content_info_van_khan` | Văn khấn |
| `content_info_hoa_dang_soan_theo_khuon_van_khan` | Hoa Đăng soạn theo khuôn văn khấn cổ truyền |
| `content_info_kinh_va_chu` | Kinh và chú |
| `content_info_ban_dich_ghi_o_trang_tung_bai` | Bản dịch ghi ở trang từng bài |
| `content_info_dip_le_ngay_nghi_le` | Dịp lễ, ngày nghỉ lễ |
| `content_info_bo_luat_lao_dong_lich_nghi_tet_the` | Bộ luật Lao động; lịch nghỉ Tết theo thông báo hằng năm |
| `content_info_cau_moi_ngay` | Câu mỗi ngày |
| `content_info_ca_dao_tuc_ngu_viet_nam` | Ca dao, tục ngữ Việt Nam |
| `content_info_am_lich` | Âm lịch |
| `content_info_thuat_toan_ho_ngoc_duc_mui_gio_utc` | Thuật toán Hồ Ngọc Đức, múi giờ UTC+{n} (có dữ liệu) |
| `content_info_thay_chu_sai_trong_bai_nao_cham_ba` | Thấy chữ sai trong bài nào, chạm ba chấm ở màn đọc rồi chọn Báo sai chữ. |
<!-- /auto -->

## Màn 10.9 Giới thiệu (`AboutScreen`)

<!-- auto:image 10.9 -->
![10.9 Giới thiệu](../design/screens/10.09_About.png)
<!-- /auto -->

<!-- auto:nav 10.9 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 10.1 Cài đặt.
- Đi tới:
  - tap "Quay lại" → 10.1 Cài đặt
<!-- /auto -->

<!-- auto:layout 10.9 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 10.1 Cài đặt
    - icon `caret-left` 24 dp
  - "Giới thiệu" · `HeadlineSmall` · `Text/Primary`
- **AppMark** `138,100 · 84×84` · bo 20
- "Hoa Đăng" · `HeadlineLarge` · `Text/Primary`
- "Phiên bản 1.0.0 (100)" · `BodySmall` · `Text/Muted`
- "Lịch âm, Lễ Việt và tu tập cho người Việt. Dùng được khi không …" · `BodyMedium` · `Text/Body`
- **Group** `16,380 · 328×235` · bo 20
  - **Row** `33,383 · 294×56` · nhãn "Chính sách quyền riêng tư"
    - **Medal** `33,395 · 32×32` · bo 50%
      - icon `shield-check` 17 dp
    - "Chính sách quyền riêng tư" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
  - **Row** `33,439 · 294×61` · nhãn "Góp ý cho app"
    - **Medal** `33,453 · 32×32` · bo 50%
      - icon `envelope-simple` 17 dp
    - "Góp ý cho app" · `BodyLargeSemiBold` · `Text/Primary`
    - "Gửi email cho nhóm làm app" · `BodySmall` · `Text/Muted`
    - icon `caret-right` 20 dp
  - **Row** `33,500 · 294×56` · nhãn "Đánh giá app"
    - **Medal** `33,512 · 32×32` · bo 50%
      - icon `star` 17 dp
    - "Đánh giá app" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
  - **Row** `33,556 · 294×56` · nhãn "Giấy phép mã nguồn mở"
    - **Medal** `33,568 · 32×32` · bo 50%
      - icon `list-bullets` 17 dp
    - "Giấy phép mã nguồn mở" · `BodyLargeSemiBold` · `Text/Primary`
    - icon `caret-right` 20 dp
<!-- /auto -->

**Ghi chú bố cục và hành vi.** Màn đẩy. `AppLogo`, "Hoa Đăng", "Phiên bản 1.0.0 (100)" (tên và mã bản của app), câu giới thiệu; nhóm hàng:

| Hàng | Việc làm |
|---|---|
| "Chính sách quyền riêng tư" | Mở đường dẫn trong trình duyệt (`SystemSettingsManager.openUrl`) |
| "Góp ý cho app" · "Gửi email cho nhóm làm app" | `openEmail` với tiêu đề "[Hoa Đăng] Góp ý", thân thư có bản app, bản nội dung, hệ điều hành (không có dữ liệu người dùng) |
| "Đánh giá app" | Mở trang của app trên Google Play / App Store (quyết định 6) |
| "Giấy phép mã nguồn mở" | `AppSheet` danh sách thư viện, phông chữ và giấy phép (soạn tay trong tài nguyên của app; quyết định 6) |

Đường dẫn chính sách, email góp ý, mã app trên hai kho: cấu hình của app, chờ Khang cung cấp (cùng câu hỏi với 6.6).

<!-- auto:strings 10.9 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `about_gioi_thieu` | Giới thiệu |
| `about_hoa_dang` | Hoa Đăng |
| `about_phien_ban_n_n` | Phiên bản {n} ({n}) (có dữ liệu) |
| `about_lich_am_le_viet_va_tu_tap_cho_nguo` | Lịch âm, Lễ Việt và tu tập cho người Việt. Dùng được khi không có mạng, không cần tài khoản. |
| `about_chinh_sach_quyen_rieng_tu` | Chính sách quyền riêng tư |
| `about_gop_y_cho_app` | Góp ý cho app |
| `about_gui_email_cho_nhom_lam_app` | Gửi email cho nhóm làm app |
| `about_danh_gia_app` | Đánh giá app |
| `about_giay_phep_ma_nguon_mo` | Giấy phép mã nguồn mở |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | 10.7 là hộp thoại giữa màn | `AppConfirmSheet`; **vẽ lại 10.7** (đã vẽ lại 28/11/2026) | README quyết định 1 |
| 2 | 10.4 ghi dịp lễ nhắc lúc 18:00 | Theo PRD: 9:00 (`occasionTime`); câu ghép từ cài đặt nên tự đúng | PRD mục 8.1 (ma trận nhắc: dịp lễ "trước 7 ngày và 1 ngày, 9:00") |
| 3 | Câu xem trước "Tín chủ con là …" ở 10.5 là chữ văn khấn | Lấy từ gói nội dung đã duyệt | `CLAUDE.md`: chữ thiêng chỉ lấy từ gói đã duyệt |
| 4 | 10.6 hiện ngày sao lưu cuối của máy | Không hiện ngày, chỉ giải thích | Chưa có hợp đồng đọc trạng thái sao lưu của hệ điều hành; không đưa số liệu không đọc được |
| 5 | 10.6 ghi "file .json", thiếu công tắc "Kèm ảnh" | Tệp `.zip` (`backup.json` + `portraits/`), thêm công tắc "Kèm ảnh người đã khuất" bật sẵn; **vẽ lại 10.6** (đã vẽ lại 28/11/2026) | tech-design mục 13.3, shared-data mục 8 |
| 6 | "Đánh giá app", "Giấy phép mã nguồn mở" chưa có đích | Mở trang app trên kho (không thêm thư viện đánh giá trong app); giấy phép là danh sách soạn tay | Không thêm dependency (CLAUDE.md: thêm phải hỏi) |
| 7 | 10.1 dòng phụ "Thông báo" khi không loại nhắc nào bật; dòng "Widget" khi có nhiều widget | "Đang tắt"; tên các loại nối ", " + "đang dùng" ("Ngày ngang, Tháng đang dùng"); quyền thông báo khác "đã cho" thì "Đang tắt trong cài đặt máy" | Bản vẽ chỉ có ca đủ loại và một widget (máy văn phòng, 7-10a, 08/12/2026) |
| 8 | 10.1 ngày "Xuất file lần cuối 01/12/2026", "Bản 1.0.3 · 01/12/2026" | Dùng `solarDate` (1/12/2026) như các màn khác của app | Một cách ghi ngày cho toàn app (7-10a) |
| 9 | 10.1 trên iOS khi chưa có `WidgetManager` (M-iOS) | Dòng "Widget" hiện "Chưa thêm widget", màn không lỗi | Không để Cài đặt crash trên iOS trước M-iOS (7-10a) |
| 10 | 10.3 "Khung giờ" mở sheet nào | Một sheet hai cột "Từ" / "Đến" (bánh xe 5 phút), như ghi chú bố cục | Giữ đúng spec; 9.9 vẫn dùng hai ô riêng (7-10b) |
| 11 | 10.3 bật "Chuông chánh niệm" khi chưa có quyền | Như 9.9: còn hỏi được thì xin quyền, cho thì bật; bị chặn thì toast có nút "Mở cài đặt" | Một cách xử lý quyền cho cùng công tắc (7-10b) |
| 12 | 10.4 thứ tự dịp lễ | Theo thứ tự trong gói nội dung (đã xếp theo năm âm), bỏ mùng 1 / rằm hằng tháng | Gói nội dung là nguồn; dịp theo tiết khí không có ngày âm cố định để sắp (7-10b) |
| 13 | 10.4 dịp theo tiết khí, dịp theo ngày dương | "Tiết Thanh minh"; "1/5 dương lịch" | Bản vẽ chỉ có dịp âm lịch và tiết khí (7-10b) |
| 14 | 10.5 câu xem trước lấy câu nào, ô trống hiện gì | Câu chứa hai ô tín chủ của bài `van_khan_mung1` trong gói nội dung (từ ký tự kết câu trước ô tên tới hết câu sau ô địa chỉ), không sửa chữ; ô trống hiện "…"; ô điền vẽ như màn đọc (`AppMarkedText`, tách từ `AppReaderPage`) | Chữ văn khấn chỉ lấy từ gói đã duyệt (quyết định 3); xem trước giống hệt lúc đọc (7-10c) |
| 15 | 10.6 xuất file xong | Lưu được thì ghi ngày xuất (`lastExportedAt`, 10.1 hiện "Xuất file lần cuối") và toast "Đã lưu file sao lưu"; huỷ chọn nơi lưu thì không báo gì | Trước đó chưa nơi nào ghi `lastExportedAt` (7-10c) |
| 16 | 10.8 dòng "Văn khấn" ghi "Nguồn: [đơn vị biên soạn] · duyệt: [tên]" | "Hoa Đăng soạn theo khuôn văn khấn cổ truyền" (02/01/2027; trước đó "Nguồn và người duyệt ghi ở trang từng bài") | Trang bài khấn không hiện nguồn hay người duyệt, nên câu cũ không đúng; bài khấn soạn theo khuôn cổ truyền (PRD mục 9.2, `plans/van-khan-dan-y.md`) |
| 17 | 10.9 chưa có đường dẫn chính sách, email góp ý, mã App Store | Ba giá trị để trống, gom một chỗ (`AppInfoManager`: `PRIVACY_POLICY_URL`, `FEEDBACK_EMAIL`; `IosAppInfoManager.APP_STORE_ID`); bấm khi còn trống thì toast "Mục này sẽ có ở bản phát hành". Android "Đánh giá app" mở trang Google Play theo tên gói. Email báo sai chữ 6.6 dùng chung `FEEDBACK_EMAIL` | Khang chọn để trống, điền trước bản phát hành (08/12/2026). 02/01/2027: đã điền đường dẫn chính sách (trang ở `website/`, chưa lên mạng) và email góp ý; còn trống mã App Store |
| 18 | 10.9 danh sách giấy phép | Kotlin và kotlinx, Compose Multiplatform, AndroidX, Koin, Ktor, Okio, Kermit, Haze: Apache License 2.0; Compottie, Phosphor Icons: MIT; Archivo: SIL OFL 1.1 (kiểm giấy phép từng repo trên GitHub 08/12/2026) | Soạn tay trong tài nguyên (quyết định 6) |
| 19 | Câu ở thẻ "Sao lưu của máy" | Mỗi máy một câu: Android "Theo Sao lưu của Google.", iPhone "Theo sao lưu iCloud."; trước đó một câu nhắc cả hai. Chỉ hiện tuỳ chọn, chữ của hệ điều hành đang chạy (Khang chốt 09/12/2026: chọn hệ điều hành kia không có ích gì) | Bản vẽ 10.6, 10.7 là câu Android |
| 20 | 10.1 công tắc "Gửi dữ liệu sử dụng ẩn danh" khi app chưa gửi gì (02/01/2027) | Ẩn cả nhóm "QUYỀN RIÊNG TƯ"; hiện lại khi bản `Analytics` đang dùng có `isRemote = true`. Cờ đã lưu và `ToggleAnalyticsUseCase` giữ nguyên | Bản 1 chỉ ghi log trong máy; công tắc làm người dùng tưởng app đang gửi dữ liệu |
| 21 | 10.8 nút "Kiểm tra cập nhật" khi chưa có nơi đặt gói (02/01/2027) | Ẩn nút; `ContentPackLoader` có nguồn tải (`downloaded`) thì hiện lại | Nút luôn báo "Nội dung đang là bản mới nhất" dù chưa kiểm gì |
| 22 | Tắt rung chung (PRD mục 7.4) chưa có trong bản vẽ (02/01/2027) | Thêm nhóm "RUNG" ở cuối 10.2; gõ mõ, chuỗi hạt rung qua `LocalHaptic` như các màn khác; **vẽ lại 10.2** | Công tắc đã có chỗ lưu (`isHapticEnabled`) nhưng chưa có chỗ bật, tắt; rung là phản hồi khi dùng app nên đặt ở "Hiển thị" |
