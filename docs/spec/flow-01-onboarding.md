# Luồng 1. Lần đầu mở app (PRD 6.3)

| Mục | Nội dung |
|---|---|
| Màn | 1.1–1.6 ([user-flow](../design/user-flow.md) mục 1) |
| Module | `feature:onboarding` |
| Destination | `SplashDestination` (1.1), `OnboardingDestination` (1.2–1.6, chứa `OnboardingNavDisplay` với back stack riêng: `WelcomeStep`, `TextSizeStep`, `InterestsStep`, `RemindersStep`, `WidgetStep`) |
| Logic, State / Intent / Effect, test | [`features/P6-3-lan-dau-mo-app.md`](../features/P6-3-lan-dau-mo-app.md) |
| Dùng chung | `AppLogo`, `AppGlass`, `AppStepIndicator`, `AppTextButton`, `AppPrimaryButton`, `AppOptionRow`, `AppSegmentedTabs`, `AppValueRow`, `AppDayLeaf` (bản nhỏ xem trước), `AppLottie` |
| Dữ liệu | `DataStoreManager` (`AppShellPrefs`, `DisplayPrefs`, `NotificationPrefs`), `PermissionManager`, `PlanRemindersUseCase`, `GetCalendarDayUseCase` (tờ lịch xem trước); `Analytics` |
| Dữ liệu mẫu | Hôm nay Thứ Ba 08/12/2026: 30 tháng 10, năm Bính Ngọ; thông báo mẫu "Mai là mùng 1 tháng 11, thứ Tư" lúc 18:00 |
| Chuyển động | [motion-spec](../design/motion-spec.md) mục 6 (trình tự 1.1, vào từng bước, đi tiếp, quay lại, chọn, sau khi bật nhắc) |

## Màn 1.1 Mở app (`SplashScreen`)

<!-- auto:image 1.1 -->
![1.1 Mở app](../design/screens/01.01_Splash.png)
<!-- /auto -->

<!-- auto:nav 1.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: điểm vào ngoài app (thông báo, widget) hoặc lần đầu mở app.
- Đi tới:
  - auto "Lần đầu mở app" → 1.2 Chào
  - auto "Các lần sau" → 2.1 Hôm nay
<!-- /auto -->

**Mục đích.** Nối liền màn chờ của hệ thống vào app, trong lúc đọc dữ liệu hôm nay (PRD 6.3).

<!-- auto:layout 1.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Glass** `50,250 · 260×267` · bo 30
  - **AppMark** `132,291 · 96×96` · bo 23
  - "Hoa Đăng" · `DisplayMedium` · `Text/Primary`
  - "Lịch âm · Lễ Việt · Tu tập" · `BodyMediumSemiBold` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục và hành vi**

- Tấm kính 260 ở giữa (y 250): `AppLogo` 96 (tờ lịch có đèn hoa sen), "Hoa Đăng" (tiêu đề 30), "Lịch âm · Lễ Việt · Tu tập". Hai hoa sen nền.
- Màn chờ của hệ thống trước đó (Android 12+: splash của hệ thống; iOS: launch screen tĩnh) dùng nền `Background/Ground` và dấu app ở giữa để nối liền (motion-spec mục 6).
- Trình tự hiện 0–960 ms theo motion-spec mục 6; xong thì đứng thêm 500 ms rồi đi tiếp (Khang chốt 30/11/2026), dữ liệu chưa sẵn thì chờ tối đa 1,6 giây rồi vẫn đi.
- Đích:

  | Điều kiện | Đi tới |
  |---|---|
  | `AppShellPrefs.isOnboardingDone == false` | `OnboardingDestination` (1.2) |
  | Đã xong lần đầu, mở từ icon | `MainDestination(TODAY)` |
  | Đã xong lần đầu, mở từ thông báo / widget | Back stack của `LaunchTarget` (shared-architecture mục 2.3) |
  | Có buổi thiền đang chạy | `[Main(PRACTICE), Meditation]` (flow-09) |
  | Chưa xong lần đầu mà mở từ thông báo / widget | Vẫn vào 1.2 (shared-common-ui U11) |

- Splash thay bằng đích (`navigateTo(dest, preserveState = false)`), back không quay lại 1.1.

<!-- auto:strings 1.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `splash_hoa_dang` | Hoa Đăng |
| `splash_lich_am_le_viet_tu_tap` | Lịch âm · Lễ Việt · Tu tập |
<!-- /auto -->

## Màn 1.2 Chào (`WelcomeStep`)

<!-- auto:image 1.2 -->
![1.2 Chào](../design/screens/01.02_Welcome.png)
<!-- /auto -->

<!-- auto:nav 1.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.1 Mở app.
- Đi tới:
  - tap "Bỏ qua" → 2.1 Hôm nay
  - tap "Bắt đầu" → 1.3 Cỡ chữ
<!-- /auto -->

<!-- auto:layout 1.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Button/Text** `300,28 · 48×48` · → 2.1 Hôm nay
  - "Bỏ qua" · `BodyMediumBold` · `Text/Muted`
- "THỨ BA" · `Number14` · `Ink/On primary`
- "12 · 2026" · `Number14` · `Ink/On primary`
- "8" · `Number100` · `Primary/Deep`
- "30 tháng 10" · `HeadlineLarge` · `Accent/Red deep`
- "năm Bính Ngọ" · `BodySmallMedium` · `Text/Muted`
- "Hoa Đăng" · `DisplayMedium` · `Text/Primary`
- "Xem ngày âm, nhớ ngày giỗ, có sẵn văn khấn và giờ tu tập cho mỗ…" · `BodyXLarge` · `Text/Body`
- **Button/Primary** `16,646 · 328×54` · bo 16, → 1.3 Cỡ chữ
  - "Bắt đầu" · `BodyLargeBold` · `Ink/On primary`
- "Không cần tài khoản · dùng được khi không có mạng" · `BodySmall` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục.** "Bỏ qua" (nút chữ `Text/Muted`) góc phải trên; minh hoạ ba tờ lịch chồng (hai tấm kính nghiêng 8° và −7° phía sau, tờ lịch nhỏ nghiêng −1,5° phía trước, ngày hôm nay); "Hoa Đăng" (tiêu đề 32, giữa); câu giá trị "Xem ngày âm, nhớ ngày giỗ, có sẵn văn khấn và giờ tu tập cho mỗi ngày." (18, giữa); `AppPrimaryButton` "Bắt đầu"; dòng "Không cần tài khoản · dùng được khi không có mạng".

| Tương tác | Việc làm |
|---|---|
| "Bắt đầu" | Sang 1.3 (motion-spec mục 6: đi tiếp) |
| "Bỏ qua" | Ghi `isOnboardingDone = true` với mặc định (cỡ chữ "Vừa", quan tâm "Cả hai", chưa xin quyền thông báo), vào `MainDestination(TODAY)` |

<!-- auto:strings 1.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `welcome_bo_qua` | Bỏ qua |
| `welcome_thu_ba` | THỨ BA |
| `welcome_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `welcome_nam_binh_ngo` | năm Bính Ngọ |
| `welcome_hoa_dang` | Hoa Đăng |
| `welcome_xem_ngay_am_nho_ngay_gio_co_san_va` | Xem ngày âm, nhớ ngày giỗ, có sẵn văn khấn và giờ tu tập cho mỗi ngày. |
| `welcome_bat_dau` | Bắt đầu |
| `welcome_khong_can_tai_khoan_dung_duoc_khi` | Không cần tài khoản · dùng được khi không có mạng |
<!-- /auto -->

## Màn 1.3 Chọn cỡ chữ (`TextSizeStep`)

<!-- auto:image 1.3 -->
![1.3 Cỡ chữ](../design/screens/01.03_TextSize.png)
<!-- /auto -->

<!-- auto:nav 1.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.2 Chào, 1.3 Cỡ chữ.
- Đi tới:
  - tap "Bỏ qua" → 1.4 Điều quan tâm
  - tap "Aa Vừa" → 1.3 Cỡ chữ
  - tap "Aa Lớn" → 1.3 Cỡ chữ
  - tap "Aa Rất lớn" → 1.3 Cỡ chữ
  - tap "Tiếp tục" → 1.4 Điều quan tâm
<!-- /auto -->

<!-- auto:layout 1.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Steps** `20,40 · 192×17`
  - "Bước 1/4" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Text** `300,28 · 48×48` · → 1.4 Điều quan tâm
  - "Bỏ qua" · `BodyMediumBold` · `Text/Muted`
- "Chọn cỡ chữ" · `HeadlineLarge` · `Text/Primary`
- "Đang theo cỡ chữ của máy. Đổi lại được trong Cài đặt." · `BodyMedium` · `Text/Muted`
- "THỨ BA" · `Number14` · `Ink/On primary`
- "12 · 2026" · `Number14` · `Ink/On primary`
- "8" · `Number100` · `Primary/Deep`
- "30 tháng 10" · `DisplayMedium` · `Accent/Red deep`
- "năm Bính Ngọ" · `BodyXLargeMedium` · `Text/Muted`
- **Link** "Aa Vừa" `16,506 · 103×112` · tắt, bo 18, → 1.3 Cỡ chữ
  - "Aa" · `HeadlineMedium` · `Text/Primary`
  - "Vừa" · `BodyMediumMedium` · `Text/Body`
- **Link** "Aa Lớn" `129,506 · 103×112` · bật, bo 18, → 1.3 Cỡ chữ
  - "Aa" · `DisplayMedium` · `Primary/Deep`
  - "Lớn" · `BodyMediumBold` · `Primary/Deep`
- **Link** "Aa Rất lớn" `241,506 · 103×112` · tắt, bo 18, → 1.3 Cỡ chữ
  - "Aa" · `DisplayLarge` · `Text/Primary`
  - "Rất lớn" · `BodyMediumMedium` · `Text/Body`
- **Button/Primary** `16,680 · 328×54` · bo 16, → 1.4 Điều quan tâm
  - "Tiếp tục" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Đầu bước dùng chung cho 1.3–1.6: `AppStepIndicator` (bước i trên 4) góc trái, "Bỏ qua" góc phải, tiêu đề (26, một dòng), dòng phụ. Ở 1.3: tiêu đề "Chọn cỡ chữ", phụ "Đang theo cỡ chữ của máy. Đổi lại được trong Cài đặt."; tờ lịch xem trước rộng 260 (đổi cỡ theo mức đang chọn, 250 ms); ba ô chọn một (cao 112, "Aa" cỡ 22 / 30 / 38 và nhãn "Vừa" / "Lớn" / "Rất lớn"; ô chọn là kính chọn xanh); `AppPrimaryButton` "Tiếp tục".

- Mức chọn ghi ngay vào `DisplayPrefs.fontLevel` (`normal` / `large` / `xlarge`, nhân cỡ chữ của máy 1,0 / 1,15 / 1,3), cả app đổi theo ngay. Mặc định "Vừa" (theo đúng cỡ chữ của máy); bản vẽ chọn "Lớn" chỉ là mẫu (quyết định 1).
- "Tiếp tục" và "Bỏ qua" đều sang 1.4 (giữ mức đang chọn).

<!-- auto:strings 1.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `text_size_buoc_n_n` | Bước {n}/{n} (có dữ liệu) |
| `text_size_bo_qua` | Bỏ qua |
| `text_size_chon_co_chu` | Chọn cỡ chữ |
| `text_size_dang_theo_co_chu_cua_may_doi_lai_d` | Đang theo cỡ chữ của máy. Đổi lại được trong Cài đặt. |
| `text_size_thu_ba` | THỨ BA |
| `text_size_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `text_size_nam_binh_ngo` | năm Bính Ngọ |
| `text_size_aa` | Aa |
| `text_size_vua` | Vừa |
| `text_size_lon` | Lớn |
| `text_size_rat_lon` | Rất lớn |
| `text_size_tiep_tuc` | Tiếp tục |
<!-- /auto -->

<!-- auto:a11y 1.3 -->
- Nhãn trình đọc màn hình: Bỏ qua (nút); Aa Vừa (lựa chọn); Aa Lớn (lựa chọn); Aa Rất lớn (lựa chọn); Tiếp tục (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 1.4 Điều quan tâm (`InterestsStep`)

<!-- auto:image 1.4 -->
![1.4 Điều quan tâm](../design/screens/01.04_Interests.png)
<!-- /auto -->

<!-- auto:nav 1.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.3 Cỡ chữ, 1.4 Điều quan tâm.
- Đi tới:
  - tap "Bỏ qua" → 1.5 Bật nhắc
  - tap "Lịch và lễ" → 1.4 Điều quan tâm
  - tap "Tu tập" → 1.4 Điều quan tâm
  - tap "Cả hai" → 1.4 Điều quan tâm
  - tap "Tiếp tục" → 1.5 Bật nhắc
<!-- /auto -->

<!-- auto:layout 1.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Steps** `20,40 · 193×17`
  - "Bước 2/4" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Text** `300,28 · 48×48` · → 1.5 Bật nhắc
  - "Bỏ qua" · `BodyMediumBold` · `Text/Muted`
- "Bạn mở app để làm gì?" · `HeadlineLarge` · `Text/Primary`
- "Để xếp thẻ trên màn Hôm nay cho hợp. Đổi lại được trong Cài đặt." · `BodyMedium` · `Text/Muted`
- **Choice/Off** `16,206 · 328×89` · nhãn "Lịch và lễ", tắt, bo 18, → 1.4 Điều quan tâm
  - icon `hd-calendar` 26 dp
  - "Lịch và lễ" · `BodyXLargeBold` · `Text/Primary`
  - "Ngày âm, ngày giỗ, văn khấn, dịp lễ" · `BodySmall` · `Text/Muted`
- **Choice/Off** `16,307 · 328×70` · nhãn "Tu tập", tắt, bo 18, → 1.4 Điều quan tâm
  - icon `hd-practice` 26 dp
  - "Tu tập" · `BodyXLargeBold` · `Text/Primary`
  - "Gõ mõ, tụng kinh, thiền" · `BodySmall` · `Text/Muted`
- **Choice/On** `16,389 · 328×89` · nhãn "Cả hai", bật, bo 18, → 1.4 Điều quan tâm
  - icon `sun-horizon` 26 dp
  - "Cả hai" · `BodyXLargeBold` · `Primary/Deep`
  - "Lịch và lễ ở trên, tu tập ngay bên dưới" · `BodySmall` · `Text/Muted`
- **Button/Primary** `16,680 · 328×54` · bo 16, → 1.5 Bật nhắc
  - "Tiếp tục" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Bước 2/4: "Bạn mở app để làm gì?", phụ "Để xếp thẻ trên màn Hôm nay cho hợp. Đổi lại được trong Cài đặt."; ba thẻ chọn một (`AppOptionRow` dạng thẻ: icon, tiêu đề, dòng phụ, chấm radio): "Lịch và lễ" (`hd-calendar`, "Ngày âm, ngày giỗ, văn khấn, dịp lễ"), "Tu tập" (`hd-practice`, "Gõ mõ, tụng kinh, thiền"), "Cả hai" (`sun-horizon`, "Lịch và lễ ở trên, tu tập ngay bên dưới"); `AppPrimaryButton` "Tiếp tục".

- Mặc định "Cả hai" (`AppShellPrefs.interest = both`); chọn là ghi ngay. "Tu tập" đưa lối tắt tu tập lên trên thẻ "Sắp tới" ở 2.1 (`isPracticeFirst`, F01).
- "Tiếp tục" và "Bỏ qua" sang 1.5.

<!-- auto:strings 1.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `interests_buoc_n_n` | Bước {n}/{n} (có dữ liệu) |
| `interests_bo_qua` | Bỏ qua |
| `interests_ban_mo_app_de_lam_gi` | Bạn mở app để làm gì? |
| `interests_de_xep_the_tren_man_hom_nay_cho_ho` | Để xếp thẻ trên màn Hôm nay cho hợp. Đổi lại được trong Cài đặt. |
| `interests_lich_va_le` | Lịch và lễ |
| `interests_ngay_am_ngay_gio_van_khan_dip_le` | Ngày âm, ngày giỗ, văn khấn, dịp lễ |
| `interests_tu_tap` | Tu tập |
| `interests_go_mo_tung_kinh_thien` | Gõ mõ, tụng kinh, thiền |
| `interests_ca_hai` | Cả hai |
| `interests_lich_va_le_o_tren_tu_tap_ngay_ben` | Lịch và lễ ở trên, tu tập ngay bên dưới |
| `interests_tiep_tuc` | Tiếp tục |
<!-- /auto -->

## Màn 1.5 Nhắc mùng 1, rằm, dịp lễ (`RemindersStep`)

<!-- auto:image 1.5 -->
![1.5 Bật nhắc](../design/screens/01.05_RemindersIntro.png)
<!-- /auto -->

<!-- auto:nav 1.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.4 Điều quan tâm.
- Đi tới:
  - tap "Bỏ qua" → 1.6 Gợi ý widget
  - tap "Bật nhắc" → 1.6 Gợi ý widget
  - tap "Để sau" → 1.6 Gợi ý widget
- Bước của hệ điều hành: Hệ điều hành hỏi quyền thông báo (Android 13+ POST_NOTIFICATIONS, iOS requestAuthorization); cho hay từ chối đều sang 1.6.
<!-- /auto -->

<!-- auto:layout 1.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Steps** `20,40 · 193×17`
  - "Bước 3/4" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Text** `300,28 · 48×48` · → 1.6 Gợi ý widget
  - "Bỏ qua" · `BodyMediumBold` · `Text/Muted`
- "Nhắc mùng 1, rằm, dịp lễ" · `HeadlineLarge` · `Text/Primary`
- "Chạm vào thông báo là mở đúng bài văn khấn của ngày đó." · `BodyMedium` · `Text/Muted`
- "18:00" · `System` · `#FFFFFF` (cố định)
- "Thứ Ba, 8 tháng 12" · `System` · `#FFFFFF` (cố định) @0.9
- **Notification** `28,278 · 304×128` · bo 24
  - **AppMark** `44,292 · 20×20` · bo 5
  - "Hoa Đăng · 18:00" · `System` · `#4A505C` (cố định)
  - "Mai là mùng 1 tháng 11, thứ Tư" · `System` · `#171A20` (cố định)
  - "Chạm để mở văn khấn mùng 1." · `System` · `#3D424C` (cố định)
  - "Tụng kinh" · `System` · `Primary/Main`
- **Group** `16,434 · 328×188` · bo 20
  - **Row** `33,437 · 294×61`
    - icon `hd-moon-full` 32 dp
    - "Mùng 1 và rằm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Chiều hôm trước, lúc 18:00" · `BodySmall` · `Text/Muted`
  - **Row** `33,498 · 294×61`
    - icon `hd-festival` 32 dp
    - "Dịp lễ trong năm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trước 7 ngày và trước 1 ngày" · `BodySmall` · `Text/Muted`
  - **Row** `33,559 · 294×60`
    - icon `hd-portrait` 32 dp
    - "Ngày giỗ bạn thêm" · `BodyLargeSemiBold` · `Text/Primary`
    - "Trước 7 ngày, lúc 9:00" · `BodySmall` · `Text/Muted`
- **Button/Primary** `16,644 · 328×54` · bo 16, → 1.6 Gợi ý widget
  - icon `bell-ringing` 22 dp
  - "Bật nhắc" · `BodyLargeBold` · `Ink/On primary`
- **Button/Text** `156,704 · 48×48` · → 1.6 Gợi ý widget
  - "Để sau" · `BodyMediumBold` · `Text/Muted`
- "Máy sẽ hỏi quyền gửi thông báo" · `LabelLarge` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục.** Bước 3/4: "Nhắc mùng 1, rằm, dịp lễ", phụ "Chạm vào thông báo là mở đúng bài văn khấn của ngày đó."; khung màn khoá (bo 26, hình nền màn khoá, giờ "18:00", "Thứ Ba, 8 tháng 12", thông báo mẫu "Mai là mùng 1 tháng 11, thứ Tư" + "Chạm để mở văn khấn mùng 1." + nút "Tụng kinh"); nhóm ba hàng thông tin (không bấm được): "Mùng 1 và rằm · Chiều hôm trước, lúc 18:00", "Dịp lễ trong năm · Trước 7 ngày và trước 1 ngày", "Ngày giỗ bạn thêm · Trước 7 ngày, lúc 9:00"; `AppPrimaryButton` "Bật nhắc" (icon `bell-ringing`), nút chữ "Để sau", dòng "Máy sẽ hỏi quyền gửi thông báo".

| Tương tác | Việc làm |
|---|---|
| "Bật nhắc" | Android 13+ / iOS: hỏi quyền thông báo của máy. Cho: `PlanRemindersUseCase`, triện đỏ đóng lên thông báo mẫu, 600 ms sau sang 1.6. Từ chối: sang 1.6 luôn, không báo lỗi (motion-spec mục 6). Android dưới 13 (không cần hỏi): đặt lịch nhắc rồi sang 1.6 |
| "Để sau" / "Bỏ qua" | Không hỏi quyền, sang 1.6; Hôm nay sẽ hiện thẻ 2.8 (PRD 6.3) |

- Giờ, số ngày trong các hàng lấy từ `NotificationPrefs` và `AnniversaryReminder` mặc định (không viết cứng).
- Quyền đã từ chối hẳn từ trước (cài lại app trên máy đã chặn): "Bật nhắc" sang 1.6 luôn; thẻ 2.8 lo việc mở cài đặt.

<!-- auto:strings 1.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `reminders_intro_buoc_n_n` | Bước {n}/{n} (có dữ liệu) |
| `reminders_intro_bo_qua` | Bỏ qua |
| `reminders_intro_nhac_mung_n_ram_dip_le` | Nhắc mùng {n}, rằm, dịp lễ (có dữ liệu) |
| `reminders_intro_cham_vao_thong_bao_la_mo_dung_bai` | Chạm vào thông báo là mở đúng bài văn khấn của ngày đó. |
| `reminders_intro_thu_ba_n_thang_n` | Thứ Ba, {n} tháng {n} (có dữ liệu) |
| `reminders_intro_hoa_dang_n_n` | Hoa Đăng · {n}:{n} (có dữ liệu) |
| `reminders_intro_mai_la_mung_n_thang_n_thu_tu` | Mai là mùng {n} tháng {n}, thứ Tư (có dữ liệu) |
| `reminders_intro_cham_de_mo_van_khan_mung_n` | Chạm để mở văn khấn mùng {n}. (có dữ liệu) |
| `reminders_intro_tung_kinh` | Tụng kinh |
| `reminders_intro_mung_n_va_ram` | Mùng {n} và rằm (có dữ liệu) |
| `reminders_intro_chieu_hom_truoc_luc_n_n` | Chiều hôm trước, lúc {n}:{n} (có dữ liệu) |
| `reminders_intro_dip_le_trong_nam` | Dịp lễ trong năm |
| `reminders_intro_truoc_n_ngay_va_truoc_n_ngay` | Trước {n} ngày và trước {n} ngày (có dữ liệu) |
| `reminders_intro_ngay_gio_ban_them` | Ngày giỗ bạn thêm |
| `reminders_intro_truoc_n_ngay_luc_n_n` | Trước {n} ngày, lúc {n}:{n} (có dữ liệu) |
| `reminders_intro_bat_nhac` | Bật nhắc |
| `reminders_intro_de_sau` | Để sau |
| `reminders_intro_may_se_hoi_quyen_gui_thong_bao` | Máy sẽ hỏi quyền gửi thông báo |
<!-- /auto -->

## Màn 1.6 Thêm widget (`WidgetStep`)

<!-- auto:image 1.6 -->
![1.6 Gợi ý widget](../design/screens/01.06_WidgetIntro.png)
<!-- /auto -->

<!-- auto:nav 1.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.5 Bật nhắc, 11.1 Cài đặt widget.
- Đi tới:
  - tap "Bỏ qua" → 2.1 Hôm nay
  - tap "Xong" → 2.1 Hôm nay
<!-- /auto -->

<!-- auto:layout 1.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **Steps** `20,40 · 193×17`
  - "Bước 4/4" · `LabelLargeSemiBold` · `Text/Muted`
- **Button/Text** `300,28 · 48×48` · → 2.1 Hôm nay
  - "Bỏ qua" · `BodyMediumBold` · `Text/Muted`
- "Thêm widget lịch" · `HeadlineLarge` · `Text/Primary`
- "Thấy ngày âm mỗi lần mở máy, không cần mở app." · `BodyMedium` · `Text/Muted`
- **Glass** `204,196 · 140×238` · bo 20
  - "1" · `Number26` · `Primary/Main`
  - "Chạm và giữ chỗ trống trên màn hình chính" · `BodyMediumMedium` · `Text/Primary`
  - "2" · `Number26` · `Primary/Main`
  - "Chọn Tiện ích" · `BodyMediumMedium` · `Text/Primary`
  - "3" · `Number26` · `Primary/Main`
  - "Tìm Hoa Đăng, kéo widget ra" · `BodyMediumMedium` · `Text/Primary`
- **Glass** `16,548 · 328×70` · bo 18
  - icon `gear-six` 24 dp
  - "Đổi nền, màu chữ, cỡ chữ của widget trong Cài đặt, mục Widget." · `BodySmall` · `Text/Body`
- **Button/Primary** `16,680 · 328×54` · bo 16, → 2.1 Hôm nay
  - "Xong" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Bước 4/4: "Thêm widget lịch", phụ "Thấy ngày âm mỗi lần mở máy, không cần mở app."; khung điện thoại thu nhỏ (168 × 318) có ba widget (rộng, ngày, đếm ngược; hiện lần lượt cách 120 ms); thẻ kính cạnh bên: 3 bước có số của hệ điều hành đang chạy, không có khung chọn "Android / iPhone" (quyết định 8); thẻ mẹo (icon bánh răng) "Đổi nền, màu chữ, cỡ chữ của widget trong Cài đặt, mục Widget." trên Android, "Đổi cỡ chữ của widget trong Cài đặt, mục Widget." trên iPhone (widget iPhone nền và màu chữ theo hệ thống, flow-11 quyết định 1); `AppPrimaryButton` "Xong".

- Bước Android (bản vẽ): "Chạm và giữ chỗ trống trên màn hình chính", "Chọn Tiện ích", "Tìm Hoa Đăng, kéo widget ra". Bước iPhone chưa có trong bản vẽ; câu chữ chốt ở quyết định 6.
- "Xong" / "Bỏ qua": ghi `isOnboardingDone = true`, gửi `onboarding_complete`, vào `MainDestination(TODAY)` (bỏ onboarding khỏi back stack).

<!-- auto:strings 1.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `widget_intro_buoc_n_n` | Bước {n}/{n} (có dữ liệu) |
| `widget_intro_bo_qua` | Bỏ qua |
| `widget_intro_them_widget_lich` | Thêm widget lịch |
| `widget_intro_thay_ngay_am_moi_lan_mo_may_khong` | Thấy ngày âm mỗi lần mở máy, không cần mở app. |
| `widget_intro_cham_va_giu_cho_trong_tren_man_hin` | Chạm và giữ chỗ trống trên màn hình chính |
| `widget_intro_chon_tien_ich` | Chọn Tiện ích |
| `widget_intro_tim_hoa_dang_keo_widget_ra` | Tìm Hoa Đăng, kéo widget ra |
| `widget_intro_doi_nen_mau_chu_co_chu_cua_widget` | Đổi nền, màu chữ, cỡ chữ của widget trong Cài đặt, mục Widget. |
| `widget_intro_xong` | Xong |
<!-- /auto -->

## Chung cho 1.2–1.6

- Back (Android) / vuốt (iOS) ở 1.3–1.6: về bước trước (chuyển cảnh ngược). Ở 1.2: thoát app như màn gốc (Android); iOS không có back hệ thống ở màn gốc.
- Bước đã chọn được giữ khi quay lại (state ở ViewModel của `OnboardingDestination`, chung cho cả 5 bước).
- Tắt app giữa chừng: lần sau mở lại từ 1.2 (chỉ ghi `isOnboardingDone` ở bước cuối hay "Bỏ qua" ở 1.2), nhưng mức cỡ chữ và điều quan tâm đã ghi vẫn giữ.
- Đo lường: `onboarding_step` (`step` 1–5, `action` `next` / `skip`) mỗi lần rời một bước; `onboarding_complete` (`font_level`, `interest`, `notif_granted`) khi xong (PRD mục 13).

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bản vẽ 1.3 chọn sẵn "Lớn" mà phụ đề ghi "Đang theo cỡ chữ của máy" | Mặc định "Vừa" (nhân 1,0 = theo máy); mức nhân thêm lên cỡ chữ của máy, không thay thế | PRD 6.3: mặc định theo cỡ chữ hệ thống; rule: không khoá cỡ chữ |
| 2 | Bước thêm widget trên iPhone chưa có chữ | Chốt câu chữ khi kiểm trên iPhone thật | Không viết theo trí nhớ thứ hay đổi giữa các bản iOS |
| 3 | "Bỏ qua" ở 1.2 bỏ cả lần đầu hay chỉ bước đó | Bỏ cả lần đầu, dùng mặc định | user-flow 1.2: "Bỏ qua" → 2.1 |
| 4 | Back stack riêng của 1.2–1.6 và ViewModel chung | `OnboardingNavDisplay` (ở `shared`) giữ back stack các bước (`WelcomeStepDestination` … `WidgetStepDestination`), là nguồn duy nhất của bước đang mở (khôi phục được khi app bị huỷ); `OnboardingViewModel` không giữ bước, biết bước qua cụm Intent (`Welcome`, `TextSize`…) để gửi `onboarding_step` | Rule `navigation.md`; tránh lệch giữa ViewModel và back stack (7-11) |
| 5 | Mẫu thông báo ở 1.5 | Mùng 1 / rằm kế tiếp tính từ ngày mai (`ObserveUpcomingUseCase`), ngày hôm trước, giờ theo cài đặt nhắc; màn khoá mẫu dùng hình nền mẫu của điện thoại (`appWallpaper`, chữ trắng), thẻ thông báo giấy (bản v2; trước đó màu đêm `nightGlow` → `nightGround` cho cả hai giao diện) | Bản vẽ chỉ có bản sáng; app bỏ giao diện tối ở bản v2 |
| 6 | Chữ các bước thêm widget trên iPhone | Chốt 09/12/2026 sau khi chạy trên iOS 27 simulator: "Chạm và giữ chỗ trống trên Màn hình chính", "Chạm nút ở góc trên bên trái, chọn Thêm tiện ích", "Tìm Hoa Đăng, chọn cỡ rồi thêm". Bản iOS mới nút góc trên trái là biểu tượng, bản cũ là chữ "Sửa", nên câu chỉ vị trí nút | Câu tạm trước đó "Chạm Sửa, rồi Thêm tiện ích" không khớp iOS 27 |
| 7 | iOS chưa có `ReminderScheduler` tới M-iOS | "Bật nhắc" vẫn xin quyền và sang 1.6, bỏ bước đặt lại nhắc khi chưa có (`getOrNull`) | Onboarding là màn đầu tiên, không để app iOS cài mới bị lỗi trước M-iOS (7-11) |
| 8 | Khung chọn "Android / iPhone" ở bước 4 | Bỏ; chỉ hiện các bước của máy đang dùng. Chỉ hiện tuỳ chọn, chữ của hệ điều hành đang chạy (Khang chốt 09/12/2026: chọn hệ điều hành kia không có ích gì) | Bản vẽ 1.6 đã bỏ khung chọn |
| 9 | Vị trí ba ô chọn cỡ chữ ở 1.3 trên máy cao hơn khung 800 | Neo ở đáy ngay trên nút "Tiếp tục" (cách nút 62 như bản vẽ: ô y 506, nút y 680), không xếp ngay dưới tờ lịch; ô không trôi khi tờ lịch đổi cỡ | Trên iPhone 6.9" ô xếp sát tờ lịch đè lên hoa sen trang trí, ô đang chọn là kính nên lộ cánh hoa (M-iOS 09/12/2026) |
| 10 | Khung điện thoại ở 1.6 | Vẽ đúng bản vẽ: màn hình chính 360 × 800 thu nhỏ vào khung 168 × 318, ba widget rộng / ngày / đếm ngược vẽ bằng mặt widget dùng chung `AppWidget*` (shared-designsystem quyết định 22, như xem trước ở 11.1) với dữ liệu thật hôm nay, hiện lần lượt cách 120 ms; mỗi dòng chữ trong khung một dòng, thừa thì cắt; giống nhau trên Android và iPhone | Bản tạm của 7-11 (hai ô chữ trơn) khác bản vẽ và vỡ chữ thành từng từ khi cỡ chữ "Lớn" (M-iOS 09/12/2026) |
