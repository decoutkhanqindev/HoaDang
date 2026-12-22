# Luồng 2. Hôm nay (F01, PRD 6.4)

| Mục | Nội dung |
|---|---|
| Màn | 2.1–2.8 ([user-flow](../design/user-flow.md) mục 2) |
| Module | `feature:today` |
| Destination | `TodayDestination` (tab `TODAY`), `DayDetailDestination(dateIso)`; sheet 2.4, 2.6, 2.7 là state của `TodayScreen` / `DayDetailScreen` |
| Logic, State / Intent / Effect, test | [`features/F01-hom-nay.md`](../features/F01-hom-nay.md) |
| Dùng chung | `AppTopBar`, `AppDateStub`, `AppHourDial`, `AppSeal`, `AppTieTag`, `AppSheet`, `AppSegmentedTabs`, `AppGlass`, `AppPrimaryButton`, `AppSecondaryButton`, `AppTextButton`, `AppToastHost`, `AppDayLeaf` ([shared-designsystem](shared-designsystem.md)) |
| Dữ liệu | `GetCalendarDayUseCase`, `ObserveUpcomingUseCase`, `ObserveTodayPracticeUseCase` (bản 2), `ContentRepository.quote` ([shared-data](shared-data.md)) |

Ngày mẫu trong bản vẽ: Thứ Ba 08/12/2026 = 30/10 Bính Ngọ (shared-calendar ca C8).

## Màn 2.1 Hôm nay (`TodayScreen`)

<!-- auto:image 2.1 -->
![2.1 Hôm nay](../design/screens/02.01_Today.png)
<!-- /auto -->

<!-- auto:nav 2.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 1.1 Mở app, 1.2 Chào, 1.6 Gợi ý widget, 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.4 Chọn ngày, 2.5 Chi tiết ngày, 2.6 Chia sẻ tờ lịch, 2.8 Hôm nay · chưa bật nhắc, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống, 5.1 Dịp lễ, 5.4 Văn khấn, 7.1 Tu tập, 10.1 Cài đặt, 11.2 Widget Android, 11.3 Widget iPhone.
- Đi tới:
  - gesture "Vuốt trái / phải" → 2.3 Hôm nay · ngày khác
  - gesture "Cuộn xuống" → 2.2 Hôm nay · cuộn
  - auto "Đã từ chối quyền thông báo" → 2.8 Hôm nay · chưa bật nhắc
  - tap "Chia sẻ tờ lịch" → 2.6 Chia sẻ tờ lịch
  - tap "Cài đặt" → 10.1 Cài đặt
  - tap "Chọn ngày khác" → 2.4 Chọn ngày
  - tap "Hôm qua" → 2.3 Hôm nay · ngày khác
  - tap "Chi tiết ngày" → 2.5 Chi tiết ngày
  - tap "Ngày mai" → 2.3 Hôm nay · ngày khác
  - tap "Mai là mùng 1 tháng 11" → 5.8 Văn khấn mùng 1
  - tap "Giỗ bà nội · còn 8 ngày" → 4.7 Trang ngày giỗ
  - tap "Gõ mõ" → 7.2 Gõ mõ
  - tap "Tụng kinh" → 8.1 Tủ kinh
  - tap "Thiền" → 9.1 Thiền · chuẩn bị
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Mở app là thấy ngay ngày âm, can chi, giờ hoàng đạo của hôm nay và việc sắp tới (F01, PRD 6.4). Màn gốc của tab Hôm nay.

**Bố cục (tự trích)**

<!-- auto:layout 2.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- **DayLeaf** `16,86 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,140 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,146 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,276 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,466 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,466 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,466 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Stub** `16,556 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,640 · 328×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- "Tu tập hôm nay" · `TitleLarge` · `Text/Primary`
- **TieTag** `16,772 · 104×89` · bo 16, → 7.2 Gõ mõ
  - icon `hd-mo` 40 dp
  - "Gõ mõ" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `128,772 · 104×89` · bo 16, → 8.1 Tủ kinh
  - icon `hd-sutra` 40 dp
  - "Tụng kinh" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `240,772 · 104×89` · bo 16, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 40 dp
  - "Thiền" · `BodyMediumBold` · `Text/Primary`
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Cả màn cuộn dọc bằng `Column` + `verticalScroll` (vài khối có giới hạn, README quyết định 15); thanh trên ghim, đổi sang nền kính khi nội dung chạm dưới thanh (2.2), đọc bằng `remember { derivedStateOf { scrollState.value > 0 } }`. Thanh tab nổi ghim đáy, nội dung có đệm đáy 104 dp để khối cuối không bị che.
- Thứ tự khối: tờ lịch → (thẻ 2.8 nếu có) → "Sắp tới" → "Tu tập hôm nay" → "Câu mỗi ngày". Interest = `practice` (1.4) thì "Tu tập hôm nay" lên trước "Sắp tới" (PRD 6.4).
- Tờ lịch (`AppDayLeaf`) rộng 328, cao theo nội dung (402 ở cỡ chữ mặc định): dải xanh 44 (thứ, tháng năm, hai lỗ ghim), số ngày `Number150`, triện âm lịch 88 bên phải, ba dòng can chi / tiết khí bên trái, vòng giờ 150 bên phải, hàng nút "‹ Hôm qua · Chi tiết ngày · Ngày mai ›" ở đáy.
- Hoa sen nền: đỏ (dương) ở (214, 96) cỡ 200; xanh (âm) ở (-120, 566) cỡ 250 (ngoài khung bên trái); nằm sau kính, không sau chữ ngoài thẻ.
- Cỡ chữ 200%: số ngày giữ `Number150` co theo bề ngang (tối đa 3 chữ số không xảy ra; ngày luôn 1–2 chữ số), khối can chi xuống dòng; vòng giờ chuyển xuống dưới khối can chi khi bề ngang còn lại < 150 dp.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Ngày đang xem = hôm nay | Như bản vẽ 2.1 |
| Đang tải | Lần đầu mở, dữ liệu chưa về sau 300 ms | Khung xương tờ lịch và 2 thẻ (README "Trạng thái chung") |
| Ngày khác | Ngày đang xem ≠ hôm nay (vuốt, nút Hôm qua / Ngày mai, 2.4) | Màn 2.3 |
| Không có việc sắp tới | `ObserveUpcomingUseCase` trả rỗng | Ẩn tiêu đề "Sắp tới" và khối thẻ (không hiện thẻ trống) |
| Thiếu quy tắc lịch vạn sự | `AlmanacRules` chưa có giờ hoàng đạo (shared-calendar mục 4) | Ẩn vòng giờ và chữ "Giờ hoàng đạo"; khối can chi chiếm cả bề ngang |
| Chưa bật nhắc | Màn 2.8 | |
| Qua nửa đêm khi đang mở | Đồng hồ sang ngày mới | Ngày đang xem = hôm nay cũ thì tự sang hôm nay mới trong vòng 1 phút (F01); đang xem ngày khác thì giữ nguyên |
| Đổi giờ hoàng đạo | Sang mốc giờ chẵn (1, 3, 5… giờ) | Viền đỏ của vòng giờ chuyển sang giờ mới |
| Lỗi đọc dữ liệu | `Result.failure` | Thẻ lỗi + "Thử lại" (README) |

**Dữ liệu**

| Trường | Nguồn | Định dạng | Ghi chú |
|---|---|---|---|
| Thứ (dải xanh) | `Clock.today` → `weekdayName` | `THỨ BA` (chữ hoa của component) | |
| Tháng năm (dải xanh) | ngày đang xem | `THÁNG 12 · 2026` | |
| Số ngày dương | ngày đang xem | `8` | |
| Nhãn triện | `lunar.day` | `ÂM LỊCH`; ngày 1: `MÙNG 1`; ngày 15: `NGÀY RẰM` | Bản vẽ 2.3 có `NGÀY RẰM` |
| Ngày âm (triện) | `LunarCalendar.toLunar` | `30`, dưới là `tháng 10` (nhuận: `tháng 10 nhuận`) | |
| Năm âm | `yearCanChi` | `năm Bính Ngọ` | |
| NGÀY / THÁNG / TIẾT KHÍ | `dayCanChi`, `monthCanChi`, `solarTermOf` | `Bính Thìn`, `Kỷ Hợi`, `Đại tuyết` | Công thức ở shared-calendar mục 3 |
| Vòng giờ | `AlmanacDay.goodHours`; giờ đang tới = `hourChi(now)` | 12 cánh, 6 cánh tô | Chỉ tô "giờ đang tới" khi đang xem hôm nay |
| Sắp tới | `ObserveUpcomingUseCase(today, limit = 3)` | Thẻ `AppDateStub` | Quy tắc mục dưới |
| Tu tập hôm nay | Cố định 3 lối tắt (bản 2 thêm số lần / phút) | `AppTieTag` | |
| Câu mỗi ngày | `ContentRepository.quote(date)` (theo ngày trong năm) | Lời + nguồn (`Ca dao`, `Tục ngữ`, `Lời Phật dạy`) | |

Quy tắc "Sắp tới" (PRD 6.4, tối đa 3 thẻ, sắp theo ngày, cùng ngày thì giỗ → dịp lễ → mùng 1 / rằm → sự kiện):

| Loại | Điều kiện | Tiêu đề | Dòng phụ | Màu tờ nhỏ | Chạm |
|---|---|---|---|---|---|
| Mùng 1 / rằm | Ngày mai hoặc hôm nay là mùng 1 / rằm | `Mai là mùng 1 tháng 11` / `Hôm nay là rằm tháng 11` | `Văn khấn mùng 1 · nhắc 18:00` (nhắc đang bật) / `Văn khấn mùng 1` | Đỏ | 5.8 với bài khấn của ngày |
| Dịp lễ | Trong 14 ngày tới | `<tên dịp> · còn N ngày` | Ngày âm | Đỏ | 5.2 |
| Giỗ | Trong 30 ngày tới | `Giỗ <quan hệ> · còn N ngày` | `8 tháng 11 âm · giỗ thường` | Đỏ | 4.7 |
| Sự kiện cá nhân | Trong 14 ngày tới | `<tên> · còn N ngày` | Ngày âm / dương | Xanh | 4.8 (sửa) |

**Tương tác**

| Phần tử | Việc làm | Phản hồi | Bật khi |
|---|---|---|---|
| Nút chia sẻ (thanh trên) | Mở 2.6 cho ngày đang xem | Sheet (`Enter`) | Luôn |
| Nút cài đặt | `navigateTo(SettingsDestination)` | Đẩy màn | Luôn |
| Số ngày dương (nhãn "Chọn ngày khác") | Mở 2.4 | Sheet | Luôn |
| Vuốt ngang trên tờ lịch | Trái: ngày sau; phải: ngày trước | Xé tờ lịch: tờ cũ nhấc lên, nghiêng 4°, bay theo hướng vuốt (motion-spec mục 8); nhả chưa quá 30% bề ngang thì trả về | Luôn |
| "‹ Hôm qua" / "Ngày mai ›" | Đổi ngày như vuốt | Như vuốt | Luôn |
| "Chi tiết ngày" | `navigateTo(DayDetailDestination(date))` | Tờ lịch bay thành thẻ đầu của 2.5 (shared element, motion-spec mục 10) | Luôn |
| Thẻ "Sắp tới" | Theo bảng quy tắc | Đẩy màn | Luôn |
| Lối tắt Gõ mõ / Tụng kinh / Thiền | `InstrumentDestination` / `SutrasDestination` / `MeditationSetupDestination` | Thẻ treo đung đưa ±2° (motion-spec mục 8), đẩy màn | Luôn |
| Nút chia sẻ câu | Mở 2.7 | Sheet | Có câu |
| Chọn lại tab Hôm nay | Cuộn lên đầu và về hôm nay | Cuộn mượt | Luôn |

<!-- auto:actions 2.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Chia sẻ tờ lịch | IconButton | 48×48 | → 2.6 Chia sẻ tờ lịch |
| Cài đặt | IconButton | 48×48 | → 10.1 Cài đặt |
| Chọn ngày khác | Link | 150×132 | → 2.4 Chọn ngày |
| Hôm qua | Button/Text | 86×48 | → 2.3 Hôm nay · ngày khác |
| Chi tiết ngày | Button/Text | 92×48 | → 2.5 Chi tiết ngày |
| Ngày mai | Button/Text | 88×48 | → 2.3 Hôm nay · ngày khác |
| Mai là mùng 1 tháng 11 | Stub | 328×90 | → 5.8 Văn khấn mùng 1 |
| Giỗ bà nội · còn 8 ngày | Stub | 328×90 | → 4.7 Trang ngày giỗ |
| Gõ mõ | TieTag | 104×89 | → 7.2 Gõ mõ |
| Tụng kinh | TieTag | 104×89 | → 8.1 Tủ kinh |
| Thiền | TieTag | 104×89 | → 9.1 Thiền · chuẩn bị |
| Hôm nay | Link | 85×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
<!-- /auto -->

**Chuyển động.** Vào màn từ 1.x: hoa sen trôi, phần tử vào theo trình tự (`motion.stagger` 80 ms, tối đa 5 bậc); đổi tab: mờ chéo (motion-spec mục 10). Vuốt đổi ngày `motion.enter`. Bản giảm: đổi ngày bằng mờ chéo 150 ms (motion-spec mục 4).

**Android / iOS.** Giống nhau. Vuốt ngang trên tờ lịch không xung đột cử chỉ back vì vùng vuốt chừa 24 dp hai mép (như chuỗi hạt, motion-spec mục 7).

**Đo lường.** `day_view` (`source` = `today` / `swipe` / `picker` / `widget`, `offset_days`), `app_open` khi màn là điểm vào (PRD mục 13).

**Chuỗi (tự trích)**

<!-- auto:strings 2.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `today_hom_nay` | Hôm nay |
| `today_thu_ba` | THỨ BA |
| `today_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `today_am_lich` | ÂM LỊCH |
| `today_thang_n` | tháng {n} (có dữ liệu) |
| `today_nam_binh_ngo` | năm Bính Ngọ |
| `today_ngay` | NGÀY |
| `today_binh_thin` | Bính Thìn |
| `today_thang` | THÁNG |
| `today_ky_hoi` | Kỷ Hợi |
| `today_tiet_khi` | TIẾT KHÍ |
| `today_dai_tuyet` | Đại tuyết |
| `today_ty` | Tý |
| `today_suu` | Sửu |
| `today_dan` | Dần |
| `today_mao` | Mão |
| `today_thin` | Thìn |
| `today_ty` | Tỵ |
| `today_ngo` | Ngọ |
| `today_mui` | Mùi |
| `today_than` | Thân |
| `today_dau` | Dậu |
| `today_tuat` | Tuất |
| `today_hoi` | Hợi |
| `today_gio_hoang_dao` | Giờ hoàng đạo |
| `today_hom_qua` | Hôm qua |
| `today_chi_tiet_ngay` | Chi tiết ngày |
| `today_ngay_mai` | Ngày mai |
| `today_sap_toi` | Sắp tới |
| `today_thu_tu` | THỨ TƯ |
| `today_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `today_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `today_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `today_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `today_tu_tap_hom_nay` | Tu tập hôm nay |
| `today_go_mo` | Gõ mõ |
| `today_tung_kinh` | Tụng kinh |
| `today_thien` | Thiền |
| `today_lich` | Lịch |
| `today_le_viet` | Lễ Việt |
| `today_tu_tap` | Tu tập |
<!-- /auto -->

**Trợ năng (tự trích)**

<!-- auto:a11y 2.1 -->
- Nhãn trình đọc màn hình: Chia sẻ tờ lịch (nút); Cài đặt (nút); Chọn ngày khác (nút); Hôm qua (nút); Chi tiết ngày (nút); Ngày mai (nút); Mai là mùng 1 tháng 11 (nút); Giỗ bà nội · còn 8 ngày (nút); Gõ mõ (nút); Tụng kinh (nút); Thiền (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Tờ lịch đọc gộp một câu: "Thứ Ba, 8 tháng 12 năm 2026. Âm lịch 30 tháng 10 năm Bính Ngọ. Ngày Bính Thìn, tháng Kỷ Hợi, tiết Đại tuyết."
- Vuốt đổi ngày có hành động thay thế cho trình đọc màn hình: nút "Hôm qua", "Ngày mai".

## Màn 2.2 Hôm nay · cuộn

<!-- auto:image 2.2 -->
![2.2 Hôm nay · cuộn](../design/screens/02.02_TodayScrolled.png)
<!-- /auto -->

<!-- auto:nav 2.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.7 Chia sẻ câu mỗi ngày.
- Đi tới:
  - tap "Chọn ngày khác" → 2.4 Chọn ngày
  - tap "Hôm qua" → 2.3 Hôm nay · ngày khác
  - tap "Chi tiết ngày" → 2.5 Chi tiết ngày
  - tap "Ngày mai" → 2.3 Hôm nay · ngày khác
  - tap "Chia sẻ tờ lịch" → 2.6 Chia sẻ tờ lịch
  - tap "Cài đặt" → 10.1 Cài đặt
  - tap "Mai là mùng 1 tháng 11" → 5.8 Văn khấn mùng 1
  - tap "Giỗ bà nội · còn 8 ngày" → 4.7 Trang ngày giỗ
  - tap "Gõ mõ" → 7.2 Gõ mõ
  - tap "Tụng kinh" → 8.1 Tủ kinh
  - tap "Thiền" → 9.1 Thiền · chuẩn bị
  - tap "Chia sẻ câu này" → 2.7 Chia sẻ câu mỗi ngày
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

Cùng `TodayScreen`, trạng thái đã cuộn. Chỉ khác 2.1:

- Thanh trên dạng gọn: tiêu đề "Hôm nay" còn `HeadlineSmall`, nền kính, đường kẻ dưới; đổi trong 200 ms khi nội dung chạm dưới thanh (motion-spec mục 10).
- Hiện "Tu tập hôm nay" (3 thẻ treo) và "Câu mỗi ngày" (thẻ kính: dấu nháy đỏ, lời `ReadingMedium`, nguồn `BodySmallSemiBold`, nút chia sẻ 48).

<!-- auto:layout 2.2 -->
- **DayLeaf** `16,-262 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,-208 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,-202 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,-72 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,118 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,118 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,118 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Stub** `16,222 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,306 · 328×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- "Tu tập hôm nay" · `TitleLarge` · `Text/Primary`
- **TieTag** `16,438 · 104×89` · bo 16, → 7.2 Gõ mõ
  - icon `hd-mo` 40 dp
  - "Gõ mõ" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `128,438 · 104×89` · bo 16, → 8.1 Tủ kinh
  - icon `hd-sutra` 40 dp
  - "Tụng kinh" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `240,438 · 104×89` · bo 16, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 40 dp
  - "Thiền" · `BodyMediumBold` · `Text/Primary`
- "Câu mỗi ngày" · `TitleLarge` · `Text/Primary`
- **Glass** `16,582 · 328×212` · bo 20
  - "Công cha như núi Thái Sơn,Nghĩa mẹ như nước trong nguồn chảy ra." · `ReadingMedium` · `Text/Primary`
  - "Ca dao" · `BodySmallSemiBold` · `Text/Muted`
  - **IconButton** `277,727 · 48×48` · nhãn "Chia sẻ câu này", bo 24, → 2.7 Chia sẻ câu mỗi ngày
    - icon `share-network` 22 dp
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 2.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `today_scrolled_thu_ba` | THỨ BA |
| `today_scrolled_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `today_scrolled_am_lich` | ÂM LỊCH |
| `today_scrolled_thang_n` | tháng {n} (có dữ liệu) |
| `today_scrolled_nam_binh_ngo` | năm Bính Ngọ |
| `today_scrolled_ngay` | NGÀY |
| `today_scrolled_binh_thin` | Bính Thìn |
| `today_scrolled_thang` | THÁNG |
| `today_scrolled_ky_hoi` | Kỷ Hợi |
| `today_scrolled_tiet_khi` | TIẾT KHÍ |
| `today_scrolled_dai_tuyet` | Đại tuyết |
| `today_scrolled_ty` | Tý |
| `today_scrolled_suu` | Sửu |
| `today_scrolled_dan` | Dần |
| `today_scrolled_mao` | Mão |
| `today_scrolled_thin` | Thìn |
| `today_scrolled_ty` | Tỵ |
| `today_scrolled_ngo` | Ngọ |
| `today_scrolled_mui` | Mùi |
| `today_scrolled_than` | Thân |
| `today_scrolled_dau` | Dậu |
| `today_scrolled_tuat` | Tuất |
| `today_scrolled_hoi` | Hợi |
| `today_scrolled_gio_hoang_dao` | Giờ hoàng đạo |
| `today_scrolled_hom_qua` | Hôm qua |
| `today_scrolled_chi_tiet_ngay` | Chi tiết ngày |
| `today_scrolled_ngay_mai` | Ngày mai |
| `today_scrolled_hom_nay` | Hôm nay |
| `today_scrolled_sap_toi` | Sắp tới |
| `today_scrolled_thu_tu` | THỨ TƯ |
| `today_scrolled_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `today_scrolled_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `today_scrolled_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `today_scrolled_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `today_scrolled_tu_tap_hom_nay` | Tu tập hôm nay |
| `today_scrolled_go_mo` | Gõ mõ |
| `today_scrolled_tung_kinh` | Tụng kinh |
| `today_scrolled_thien` | Thiền |
| `today_scrolled_cau_moi_ngay` | Câu mỗi ngày |
| `today_scrolled_cong_cha_nhu_nui_thai_son_nghia_me` | Công cha như núi Thái Sơn,Nghĩa mẹ như nước trong nguồn chảy ra. |
| `today_scrolled_ca_dao` | Ca dao |
| `today_scrolled_lich` | Lịch |
| `today_scrolled_le_viet` | Lễ Việt |
| `today_scrolled_tu_tap` | Tu tập |
<!-- /auto -->

## Màn 2.3 Hôm nay · ngày khác

<!-- auto:image 2.3 -->
![2.3 Hôm nay · ngày khác](../design/screens/02.03_TodayOtherDay.png)
<!-- /auto -->

<!-- auto:nav 2.3 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.4 Chọn ngày, 2.8 Hôm nay · chưa bật nhắc.
- Đi tới:
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Chia sẻ tờ lịch" → 2.6 Chia sẻ tờ lịch
  - tap "Cài đặt" → 10.1 Cài đặt
  - tap "Chọn ngày khác" → 2.4 Chọn ngày
  - tap "Hôm qua" → 2.3 Hôm nay · ngày khác
  - tap "Chi tiết ngày" → 2.5 Chi tiết ngày
  - tap "Ngày mai" → 2.3 Hôm nay · ngày khác
  - tap "Rằm tháng 11 · còn 15 ngày" → 5.8 Văn khấn mùng 1
  - tap "Tạo sự kiện ngày này" → 4.8 Thêm sự kiện
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

Cùng `TodayScreen`, ngày đang xem khác hôm nay. Khác 2.1:

- Tiêu đề thanh trên là ngày đang xem `23 tháng 12` (`dayMonthName`: ngày + "tháng" + tháng); chip "Hôm nay" (`AppChip` kiểu kính) cạnh tiêu đề, mờ dần vào (`motion.quick`).
- Không có vòng "giờ đang tới" (viền đỏ) vì không phải hôm nay.
- Khối "Ngày này" thay "Sắp tới": các việc rơi đúng ngày đang xem (mùng 1 / rằm, dịp lễ, giỗ, sự kiện), mỗi việc một `AppDateStub`, dòng phụ "còn N ngày" tính từ hôm nay; không có việc thì chỉ hiện nút.
- Nút "Tạo sự kiện ngày này" (`AppSecondaryButton`) → `EventFormDestination(dateIso)`.
- Ẩn "Tu tập hôm nay" và "Câu mỗi ngày" (thuộc về hôm nay).

| Tương tác | Việc làm | Phản hồi |
|---|---|---|
| Chip "Hôm nay" | Về hôm nay | Tờ lịch xé theo hướng về hôm nay; chip mờ đi |
| Vuốt, Hôm qua / Ngày mai | Như 2.1 | |

<!-- auto:layout 2.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "23 tháng 12" · `HeadlineLarge` · `Text/Primary`
  - **Chip/Off** `170,37 · 90×38` · bo 14, → 2.1 Hôm nay
    - "Hôm nay" · `BodySmallMedium` · `Text/Body`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- **DayLeaf** `16,86 · 328×429` · bo 18
  - "THỨ TƯ" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "23" `27,140 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "23" · `Number150` · `Primary/Deep`
  - **Seal** `231,146 · 96×96` · bo 12
    - "NGÀY RẰM" · `LabelSmallBold` · `Accent/Red deep`
    - "15" · `Number44` · `Accent/Red deep`
    - "tháng 11" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Tân Mùi" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Canh Tý" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đông chí" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,276 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Mão, Tỵ, Thân, Tuất, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Ink/On primary`
    - "Thìn" · `LabelLargeBold` · `Text/Body`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Text/Body`
    - "Tuất" · `LabelLargeBold` · `Ink/On primary`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,466 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,466 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,466 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "Ngày này" · `TitleLarge` · `Text/Primary`
- **Stub** `16,556 · 328×90` · nhãn "Rằm tháng 11 · còn 15 ngày", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "23" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Rằm tháng 11 · còn 15 ngày" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn rằm · cúng gia tiên" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Button/Secondary** `16,642 · 328×50` · bo 16, → 4.8 Thêm sự kiện
  - icon `calendar-plus` 22 dp
  - "Tạo sự kiện ngày này" · `BodyLargeBold` · `Primary/Deep`
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 2.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `today_other_day_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `today_other_day_hom_nay` | Hôm nay |
| `today_other_day_thu_tu` | THỨ TƯ |
| `today_other_day_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `today_other_day_ngay_ram` | NGÀY RẰM |
| `today_other_day_thang_n` | tháng {n} (có dữ liệu) |
| `today_other_day_nam_binh_ngo` | năm Bính Ngọ |
| `today_other_day_ngay` | NGÀY |
| `today_other_day_tan_mui` | Tân Mùi |
| `today_other_day_thang` | THÁNG |
| `today_other_day_canh_ty` | Canh Tý |
| `today_other_day_tiet_khi` | TIẾT KHÍ |
| `today_other_day_dong_chi` | Đông chí |
| `today_other_day_ty` | Tý |
| `today_other_day_suu` | Sửu |
| `today_other_day_dan` | Dần |
| `today_other_day_mao` | Mão |
| `today_other_day_thin` | Thìn |
| `today_other_day_ty` | Tỵ |
| `today_other_day_ngo` | Ngọ |
| `today_other_day_mui` | Mùi |
| `today_other_day_than` | Thân |
| `today_other_day_dau` | Dậu |
| `today_other_day_tuat` | Tuất |
| `today_other_day_hoi` | Hợi |
| `today_other_day_gio_hoang_dao` | Giờ hoàng đạo |
| `today_other_day_hom_qua` | Hôm qua |
| `today_other_day_chi_tiet_ngay` | Chi tiết ngày |
| `today_other_day_ngay_mai` | Ngày mai |
| `today_other_day_ngay_nay` | Ngày này |
| `today_other_day_ram_thang_n_con_n_ngay` | Rằm tháng {n} · còn {n} ngày (có dữ liệu) |
| `today_other_day_van_khan_ram_cung_gia_tien` | Văn khấn rằm · cúng gia tiên |
| `today_other_day_tao_su_kien_ngay_nay` | Tạo sự kiện ngày này |
| `today_other_day_lich` | Lịch |
| `today_other_day_le_viet` | Lễ Việt |
| `today_other_day_tu_tap` | Tu tập |
<!-- /auto -->

## Màn 2.4 Chọn ngày (`DatePickerSheet`)

<!-- auto:image 2.4 -->
![2.4 Chọn ngày](../design/screens/02.04_DatePickerSheet.png)
<!-- /auto -->

<!-- auto:nav 2.4 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.6 Chia sẻ tờ lịch, 2.8 Hôm nay · chưa bật nhắc, 5.8 Văn khấn mùng 1, 5.9 Văn khấn · chưa có tín chủ.
- Đi tới:
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Theo âm lịch" → 4.5 Chọn ngày âm
  - tap "Xem ngày này" → 2.3 Hôm nay · ngày khác
<!-- /auto -->

**Mục đích.** Nhảy tới một ngày bất kỳ, chọn theo lịch dương hoặc âm (F01). Là `AppSheet` của `TodayScreen` (`picker.showDatePicker` trong State).

**Bố cục (tự trích)**

<!-- auto:layout 2.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- **DayLeaf** `16,86 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,140 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,146 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,276 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,466 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,466 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,466 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Stub** `16,556 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,640 · 328×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- "Tu tập hôm nay" · `TitleLarge` · `Text/Primary`
- **TieTag** `16,772 · 104×89` · bo 16, → 7.2 Gõ mõ
  - icon `hd-mo` 40 dp
  - "Gõ mõ" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `128,772 · 104×89` · bo 16, → 8.1 Tủ kinh
  - icon `hd-sutra` 40 dp
  - "Tụng kinh" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `240,772 · 104×89` · bo 16, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 40 dp
  - "Thiền" · `BodyMediumBold` · `Text/Primary`
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
- **Sheet** `0,150 · 360×650` · bo 28
  - "Chọn ngày" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `280,178 · 63×48` · → 2.1 Hôm nay
    - "Hôm nay" · `BodyMediumBold` · `Primary/Main`
  - **GlassTabs** `17,232 · 328×50` · bo 20
    - "Theo dương lịch" · `BodyLargeBold` · `Primary/Deep`
    - **Link** "Theo âm lịch" `184,237 · 156×40` · → 4.5 Chọn ngày âm
      - "Theo âm lịch" · `BodyLargeMedium` · `Text/Muted`
  - "Tháng 12, 2026" · `TitleLarge` · `Text/Primary`
  - "Tháng 10 và 11 âm lịch, năm Bính Ngọ" · `LabelLarge` · `Text/Muted`
  - **Button** `257,296 · 40×44` · nhãn "Tháng trước"
    - icon `caret-left` 22 dp
  - **Button** `303,296 · 40×44` · nhãn "Tháng sau"
    - icon `caret-right` 22 dp
  - "T2" · `LabelLargeBold` · `Text/Muted`
  - "T3" · `LabelLargeBold` · `Text/Muted`
  - "T4" · `LabelLargeBold` · `Text/Muted`
  - "T5" · `LabelLargeBold` · `Text/Muted`
  - "T6" · `LabelLargeBold` · `Text/Muted`
  - "T7" · `LabelLargeBold` · `Text/Muted`
  - "CN" · `LabelLargeBold` · `Accent/Red`
  - "30" · `Number20` · `Text/Muted`
  - "22" · `LabelSmallMedium` · `Text/Muted`
  - "1" · `Number20` · `Text/Primary`
  - "23" · `LabelSmallMedium` · `Text/Muted`
  - "2" · `Number20` · `Text/Primary`
  - "24" · `LabelSmallMedium` · `Text/Muted`
  - "3" · `Number20` · `Text/Primary`
  - "25" · `LabelSmallMedium` · `Text/Muted`
  - "4" · `Number20` · `Text/Primary`
  - "26" · `LabelSmallMedium` · `Text/Muted`
  - "5" · `Number20` · `Text/Primary`
  - "27" · `LabelSmallMedium` · `Text/Muted`
  - "6" · `Number20` · `Accent/Red`
  - "28" · `LabelSmallMedium` · `Text/Muted`
  - "7" · `Number20` · `Text/Primary`
  - "29" · `LabelSmallMedium` · `Text/Muted`
  - "8" · `Number20` · `Text/Primary`
  - "30" · `LabelSmallMedium` · `Text/Muted`
  - "9" · `Number20` · `Text/Primary`
  - "1/11" · `LabelSmallBold` · `Primary/Main`
  - "10" · `Number20` · `Text/Primary`
  - "2" · `LabelSmallMedium` · `Text/Muted`
  - "11" · `Number20` · `Text/Primary`
  - "3" · `LabelSmallMedium` · `Text/Muted`
  - "12" · `Number20` · `Text/Primary`
  - "4" · `LabelSmallMedium` · `Text/Muted`
  - "13" · `Number20` · `Accent/Red`
  - "5" · `LabelSmallMedium` · `Text/Muted`
  - "14" · `Number20` · `Text/Primary`
  - "6" · `LabelSmallMedium` · `Text/Muted`
  - "15" · `Number20` · `Text/Primary`
  - "7" · `LabelSmallMedium` · `Text/Muted`
  - "16" · `Number20` · `Text/Primary`
  - "8" · `LabelSmallMedium` · `Text/Muted`
  - "17" · `Number20` · `Text/Primary`
  - "9" · `LabelSmallMedium` · `Text/Muted`
  - "18" · `Number20` · `Text/Primary`
  - "10" · `LabelSmallMedium` · `Text/Muted`
  - "19" · `Number20` · `Text/Primary`
  - "11" · `LabelSmallMedium` · `Text/Muted`
  - "20" · `Number20` · `Accent/Red`
  - "12" · `LabelSmallMedium` · `Text/Muted`
  - "21" · `Number20` · `Text/Primary`
  - "13" · `LabelSmallMedium` · `Text/Muted`
  - "22" · `Number20` · `Text/Primary`
  - "14" · `LabelSmallMedium` · `Text/Muted`
  - "23" · `Number20` · `Primary/Deep`
  - "15" · `LabelSmallBold` · `Primary/Deep`
  - "24" · `Number20` · `Text/Primary`
  - "16" · `LabelSmallMedium` · `Text/Muted`
  - "25" · `Number20` · `Text/Primary`
  - "17" · `LabelSmallMedium` · `Text/Muted`
  - "26" · `Number20` · `Text/Primary`
  - "18" · `LabelSmallMedium` · `Text/Muted`
  - "27" · `Number20` · `Accent/Red`
  - "19" · `LabelSmallMedium` · `Text/Muted`
  - "28" · `Number20` · `Text/Primary`
  - "20" · `LabelSmallMedium` · `Text/Muted`
  - "29" · `Number20` · `Text/Primary`
  - "21" · `LabelSmallMedium` · `Text/Muted`
  - "30" · `Number20` · `Text/Primary`
  - "22" · `LabelSmallMedium` · `Text/Muted`
  - "31" · `Number20` · `Text/Primary`
  - "23" · `LabelSmallMedium` · `Text/Muted`
  - "1" · `Number20` · `Text/Muted`
  - "24" · `LabelSmallMedium` · `Text/Muted`
  - "2" · `Number20` · `Text/Muted`
  - "25" · `LabelSmallMedium` · `Text/Muted`
  - "3" · `Number20` · `Text/Muted`
  - "26" · `LabelSmallMedium` · `Text/Muted`
  - icon `calendar-check` 22 dp
  - "Thứ Tư, 23/12/2026 · rằm tháng 11, Bính Ngọ" · `BodyMediumSemiBold` · `Text/Primary`
  - **Button/Primary** `17,723 · 326×54` · bo 16, → 2.3 Hôm nay · ngày khác
    - "Xem ngày này" · `BodyLargeBold` · `Ink/On primary`
<!-- /auto -->

**Ghi chú bố cục.** Tiêu đề "Chọn ngày" + nút chữ "Hôm nay"; `AppSegmentedTabs` "Theo dương lịch / Theo âm lịch"; tiêu đề tháng có nút tháng trước / sau; dòng phụ tháng âm tương ứng; lưới 7 cột × `weeks` hàng (4–6 theo tháng, README quyết định 7), cột 48 (quyết định 8), ô 44 × 50 căn giữa cột (số dương `Number20`, số âm `LabelSmallMedium`); lưới là `AppMonthGrid` bản gọn, dùng chung với 3.1 (quyết định 17), tuần bắt đầu Thứ Hai như lịch tháng 3.1; dòng ngày đang chọn; nút "Xem ngày này" (`AppPrimaryButton`).

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Theo dương lịch | Mặc định | Lưới tháng dương, số âm nhỏ dưới mỗi ô |
| Theo âm lịch | Chọn nút chuyển | Lưới tháng âm (29 / 30 ô, tháng nhuận ghi "tháng 10 nhuận"), số dương nhỏ dưới mỗi ô; tiêu đề "Tháng 10 âm, năm Bính Ngọ" |
| Ô ngoài tháng | Đầu / cuối lưới | Chữ `Text/Muted`, chọn được (chuyển tháng) |
| Ngày đang chọn | Ô được chạm | Kính chọn xanh trượt sang ô (motion-spec mục 8) |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Ô ngày | Chọn ngày, cập nhật dòng ngày đang chọn | `haptic.toggle` |
| ‹ / › hoặc vuốt ngang lưới | Tháng trước / sau | Lưới trượt (`motion.enter`) |
| "Hôm nay" | Chọn hôm nay, lưới về tháng này | |
| "Xem ngày này" | Đóng sheet, `TodayScreen` đổi ngày đang xem (2.1 hoặc 2.3) | Sheet đóng (`motion.base`), tờ lịch đổi bằng mờ chéo |
| Vuốt xuống / chạm lớp tối / Back | Đóng, không đổi ngày | |

**Dữ liệu.** `ObserveMonthGridUseCase(year, month)` (dương) hoặc `LunarCalendar.lunarYearMonths` (âm); khoảng chọn 1900–2100 (nút tháng tắt ở biên).

<!-- auto:actions 2.4 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Chia sẻ tờ lịch | IconButton | 48×48 | → 2.6 Chia sẻ tờ lịch |
| Cài đặt | IconButton | 48×48 | → 10.1 Cài đặt |
| Chọn ngày khác | Link | 150×132 | → 2.4 Chọn ngày |
| Hôm qua | Button/Text | 86×48 | → 2.3 Hôm nay · ngày khác |
| Chi tiết ngày | Button/Text | 92×48 | → 2.5 Chi tiết ngày |
| Ngày mai | Button/Text | 88×48 | → 2.3 Hôm nay · ngày khác |
| Mai là mùng 1 tháng 11 | Stub | 328×90 | → 5.8 Văn khấn mùng 1 |
| Giỗ bà nội · còn 8 ngày | Stub | 328×90 | → 4.7 Trang ngày giỗ |
| Gõ mõ | TieTag | 104×89 | → 7.2 Gõ mõ |
| Tụng kinh | TieTag | 104×89 | → 8.1 Tủ kinh |
| Thiền | TieTag | 104×89 | → 9.1 Thiền · chuẩn bị |
| Hôm nay | Link | 85×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
| Hôm nay | Button/Text | 63×48 | → 2.1 Hôm nay |
| Theo âm lịch | Link | 156×40 (mở rộng vùng chạm lên 48) | → 4.5 Chọn ngày âm |
| Tháng trước | Button | 40×44 (mở rộng vùng chạm lên 48) | trong màn |
| Tháng sau | Button | 40×44 (mở rộng vùng chạm lên 48) | trong màn |
| Xem ngày này | Button/Primary | 326×54 | → 2.3 Hôm nay · ngày khác |
<!-- /auto -->

<!-- auto:strings 2.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `date_picker_sheet_hom_nay` | Hôm nay |
| `date_picker_sheet_thu_ba` | THỨ BA |
| `date_picker_sheet_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `date_picker_sheet_am_lich` | ÂM LỊCH |
| `date_picker_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `date_picker_sheet_nam_binh_ngo` | năm Bính Ngọ |
| `date_picker_sheet_ngay` | NGÀY |
| `date_picker_sheet_binh_thin` | Bính Thìn |
| `date_picker_sheet_thang` | THÁNG |
| `date_picker_sheet_ky_hoi` | Kỷ Hợi |
| `date_picker_sheet_tiet_khi` | TIẾT KHÍ |
| `date_picker_sheet_dai_tuyet` | Đại tuyết |
| `date_picker_sheet_ty` | Tý |
| `date_picker_sheet_suu` | Sửu |
| `date_picker_sheet_dan` | Dần |
| `date_picker_sheet_mao` | Mão |
| `date_picker_sheet_thin` | Thìn |
| `date_picker_sheet_ty` | Tỵ |
| `date_picker_sheet_ngo` | Ngọ |
| `date_picker_sheet_mui` | Mùi |
| `date_picker_sheet_than` | Thân |
| `date_picker_sheet_dau` | Dậu |
| `date_picker_sheet_tuat` | Tuất |
| `date_picker_sheet_hoi` | Hợi |
| `date_picker_sheet_gio_hoang_dao` | Giờ hoàng đạo |
| `date_picker_sheet_hom_qua` | Hôm qua |
| `date_picker_sheet_chi_tiet_ngay` | Chi tiết ngày |
| `date_picker_sheet_ngay_mai` | Ngày mai |
| `date_picker_sheet_sap_toi` | Sắp tới |
| `date_picker_sheet_thu_tu` | THỨ TƯ |
| `date_picker_sheet_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `date_picker_sheet_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `date_picker_sheet_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `date_picker_sheet_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `date_picker_sheet_tu_tap_hom_nay` | Tu tập hôm nay |
| `date_picker_sheet_go_mo` | Gõ mõ |
| `date_picker_sheet_tung_kinh` | Tụng kinh |
| `date_picker_sheet_thien` | Thiền |
| `date_picker_sheet_lich` | Lịch |
| `date_picker_sheet_le_viet` | Lễ Việt |
| `date_picker_sheet_tu_tap` | Tu tập |
| `date_picker_sheet_chon_ngay` | Chọn ngày |
| `date_picker_sheet_theo_duong_lich` | Theo dương lịch |
| `date_picker_sheet_theo_am_lich` | Theo âm lịch |
| `date_picker_sheet_thang_n_n` | Tháng {n}, {n} (có dữ liệu) |
| `date_picker_sheet_thang_n_va_n_am_lich_nam_binh_ngo` | Tháng {n} và {n} âm lịch, năm Bính Ngọ (có dữ liệu) |
| `date_picker_sheet_t2` | T2 |
| `date_picker_sheet_t3` | T3 |
| `date_picker_sheet_t4` | T4 |
| `date_picker_sheet_t5` | T5 |
| `date_picker_sheet_t6` | T6 |
| `date_picker_sheet_t7` | T7 |
| `date_picker_sheet_cn` | CN |
| `date_picker_sheet_thu_tu_n_n_n_ram_thang_n_binh_ngo` | Thứ Tư, {n}/{n}/{n} · rằm tháng {n}, Bính Ngọ (có dữ liệu) |
| `date_picker_sheet_xem_ngay_nay` | Xem ngày này |
<!-- /auto -->

<!-- auto:a11y 2.4 -->
- Nhãn trình đọc màn hình: Chia sẻ tờ lịch (nút); Cài đặt (nút); Chọn ngày khác (nút); Hôm qua (nút); Chi tiết ngày (nút); Ngày mai (nút); Mai là mùng 1 tháng 11 (nút); Giỗ bà nội · còn 8 ngày (nút); Gõ mõ (nút); Tụng kinh (nút); Thiền (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút); Hôm nay (nút); Theo âm lịch (nút); Tháng trước (nút); Tháng sau (nút); Xem ngày này (nút).
- "Theo âm lịch" 156×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tháng trước" 40×44 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tháng sau" 40×44 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Ô ngày đọc "Thứ Tư 23 tháng 12, rằm tháng 11"; ô đang chọn có trạng thái "đã chọn".

## Màn 2.5 Chi tiết ngày (`DayDetailScreen`)

<!-- auto:image 2.5 -->
![2.5 Chi tiết ngày](../design/screens/02.05_DayDetail.png)
<!-- /auto -->

<!-- auto:nav 2.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1540 dp, cuộn dọc.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ.
- Đi tới:
  - tap "Quay lại" → 2.1 Hôm nay
  - tap "Chia sẻ" → 2.6 Chia sẻ tờ lịch
  - tap "Tạo sự kiện ngày này" → 4.8 Thêm sự kiện
<!-- /auto -->

**Mục đích.** Lịch vạn sự đầy đủ của một ngày (F01): xem giờ tốt, việc nên / tránh trước khi chọn ngày làm việc lớn.

**Bố cục (tự trích)**

<!-- auto:layout 2.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 2.1 Hôm nay
    - icon `caret-left` 24 dp
  - "Chi tiết ngày" · `HeadlineSmall` · `Text/Primary`
  - **IconButton** `308,32 · 48×48` · nhãn "Chia sẻ", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
- **Glass** `16,90 · 328×267` · bo 20
  - "THỨ BA · HÔM NAY" · `LabelMediumBold` · `Gold/Text`
  - "8 tháng 12, 2026" · `HeadlineLarge` · `Text/Primary`
  - "30 tháng 10 năm Bính Ngọ" · `TitleLarge` · `Accent/Red deep`
  - **Badge** "Ngày hoàng đạo · Tư Mệnh" `33,198 · 195×30` · bo 10
  - **Badge** "Trực Định" `236,198 · 92×30` · bo 10
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeBold` · `Text/Primary`
  - "NĂM" · `LabelMediumBold` · `Gold/Text`
  - "Bính Ngọ" · `BodyLargeBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeBold` · `Text/Primary`
- **Glass** `16,371 · 328×282` · bo 20
  - "Giờ hoàng đạo" · `TitleLarge` · `Text/Primary`
  - **LotusDial** `33,444 · 140×140` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelSmallBold` · `Text/Body`
    - "Sửu" · `LabelSmallBold` · `Text/Body`
    - "Dần" · `LabelSmallBold` · `Ink/On primary`
    - "Mão" · `LabelSmallBold` · `Text/Body`
    - "Thìn" · `LabelSmallBold` · `Ink/On primary`
    - "Tỵ" · `LabelSmallBold` · `Ink/On primary`
    - "Ngọ" · `LabelSmallBold` · `Text/Body`
    - "Mùi" · `LabelSmallBold` · `Text/Body`
    - "Thân" · `LabelSmallBold` · `Ink/On primary`
    - "Dậu" · `LabelSmallBold` · `Ink/On primary`
    - "Tuất" · `LabelSmallBold` · `Text/Body`
    - "Hợi" · `LabelSmallBold` · `Ink/On primary`
  - "Dần" · `BodyLargeBold` · `Primary/Deep`
  - "3–5 giờ" · `BodySmall` · `Text/Body`
  - "Thìn" · `BodyLargeBold` · `Primary/Deep`
  - "7–9 giờ" · `BodySmall` · `Text/Body`
  - "Tỵ" · `BodyLargeBold` · `Primary/Deep`
  - "9–11 giờ" · `BodySmall` · `Text/Body`
  - "Thân" · `BodyLargeBold` · `Primary/Deep`
  - "15–17 giờ" · `BodySmall` · `Text/Body`
  - "Dậu" · `BodyLargeBold` · `Primary/Deep`
  - "17–19 giờ" · `BodySmall` · `Text/Body`
  - "Hợi" · `BodyLargeBold` · `Primary/Deep`
  - "21–23 giờ" · `BodySmall` · `Text/Body`
  - "Viền đỏ là giờ đang tới: giờ Mão, 5–7 giờ sáng." · `BodySmall` · `Text/Muted`
- **Glass** `16,667 · 328×274` · bo 20
  - "Nên làm" · `TitleLarge` · `Text/Primary`
  - icon `check` 18 dp
  - "Cầu an, lễ chùa" · `BodyLarge` · `Text/Primary`
  - icon `check` 18 dp
  - "Ký kết, giao dịch" · `BodyLarge` · `Text/Primary`
  - icon `check` 18 dp
  - "Nhập học, khai bút" · `BodyLarge` · `Text/Primary`
  - "Nên tránh" · `TitleLarge` · `Text/Primary`
  - icon `x` 18 dp
  - "Kiện tụng" · `BodyLarge` · `Text/Primary`
  - icon `x` 18 dp
  - "Đi xa" · `BodyLarge` · `Text/Primary`
- **Glass** `16,955 · 328×185` · bo 20
  - "Sao tốt, sao xấu" · `TitleLarge` · `Text/Primary`
  - "SAO TỐT" · `LabelMediumBold` · `Gold/Text`
  - **Badge** "Thiên hỷ" `33,1029 · 83×30` · bo 10
  - **Badge** "Sinh khí" `124,1029 · 80×30` · bo 10
  - **Badge** "Phúc sinh" `212,1029 · 90×30` · bo 10
  - "SAO XẤU" · `LabelMediumBold` · `Gold/Text`
  - **Badge** "Thiên cương" `33,1093 · 106×30` · bo 10
  - **Badge** "Hoang vu" `147,1093 · 87×30` · bo 10
- **Glass** `16,1154 · 328×89` · bo 20
  - "Tuổi xung với ngày" · `TitleLarge` · `Text/Primary`
  - "Nhâm Tuất, Canh Tuất" · `BodyLargeSemiBold` · `Text/Primary`
- icon `info` 18 dp
- "Nội dung mang tính tham khảo, theo sách lịch vạn sự cổ truyền." · `BodySmall` · `Text/Muted`
- **Button/Secondary** `16,1315 · 328×54` · bo 16, → 4.8 Thêm sự kiện
  - icon `calendar-plus` 22 dp
  - "Tạo sự kiện ngày này" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú bố cục.** Màn cuộn (khung 360×1540 ở bản vẽ). Thẻ đầu: thứ · "HÔM NAY" (chỉ khi là hôm nay), ngày dương `HeadlineLarge`, ngày âm, nhãn "Ngày hoàng đạo · Tư Mệnh", "Trực Định"; lưới 2×2 NGÀY / THÁNG / NĂM / TIẾT KHÍ; thẻ "Giờ hoàng đạo" (vòng 150 + danh sách 6 giờ kèm khung giờ + câu giải thích viền đỏ); "Nên làm"; "Nên tránh"; "Sao tốt, sao xấu"; "Tuổi xung với ngày"; dòng tham khảo; nút "Tạo sự kiện ngày này". Hoa sen nền ở (292, 690) và (-140, 1010), không sau danh sách giờ.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Đủ quy tắc | `AlmanacDay` đủ | Như bản vẽ |
| Thiếu quy tắc (bản 1 cho tới khi đội nội dung chốt) | Trường tương ứng `null` / rỗng | Ẩn từng khối thiếu (hoàng đạo / trực, nên làm / tránh, sao, tuổi xung); luôn còn ngày, can chi, tiết khí, giờ hoàng đạo (nếu có) |
| Là mùng 1 / rằm | `lunar.day` 1 / 15 | Thêm nút "Văn khấn mùng 1" / "Văn khấn rằm" (`AppPrimaryButton`) trên "Tạo sự kiện ngày này" |
| Không phải hôm nay | | Không có "· HÔM NAY", không có câu "giờ đang tới" |

**Dữ liệu.** `GetCalendarDayUseCase(date)`; khung giờ của từng chi theo `chiHourRange` (Tý 23–1 giờ …); câu giờ đang tới "Viền đỏ là giờ đang tới: giờ Mão, 5–7 giờ sáng." (buổi theo giờ: sáng 5–11, trưa 11–13, chiều 13–18, tối 18–23, đêm 23–5).

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Nút ‹ | `navigateBack()` | |
| Chia sẻ | Mở 2.6 cho ngày này (sheet của màn 2.5) | Sheet |
| "Văn khấn …" | `navigateTo(PrayerDestination(prayerId, dateIso))` | |
| "Tạo sự kiện ngày này" | `navigateTo(EventFormDestination(dateIso = date))` | |

<!-- auto:actions 2.5 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 2.1 Hôm nay |
| Chia sẻ | IconButton | 48×48 | → 2.6 Chia sẻ tờ lịch |
| Tạo sự kiện ngày này | Button/Secondary | 328×54 | → 4.8 Thêm sự kiện |
<!-- /auto -->

**Chuyển động.** Vào màn: tờ lịch bay thành thẻ đầu (shared element, motion-spec mục 10); các thẻ dưới vào cách nhau 60 ms. Bản giảm: mờ dần 150 ms.

**Đo lường.** `day_view` với `source = detail`.

<!-- auto:strings 2.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `day_detail_chi_tiet_ngay` | Chi tiết ngày |
| `day_detail_thu_ba_hom_nay` | THỨ BA · HÔM NAY |
| `day_detail_n_thang_n_n` | {n} tháng {n}, {n} (có dữ liệu) |
| `day_detail_n_thang_n_nam_binh_ngo` | {n} tháng {n} năm Bính Ngọ (có dữ liệu) |
| `day_detail_ngay` | NGÀY |
| `day_detail_binh_thin` | Bính Thìn |
| `day_detail_thang` | THÁNG |
| `day_detail_ky_hoi` | Kỷ Hợi |
| `day_detail_nam` | NĂM |
| `day_detail_binh_ngo` | Bính Ngọ |
| `day_detail_tiet_khi` | TIẾT KHÍ |
| `day_detail_dai_tuyet` | Đại tuyết |
| `day_detail_gio_hoang_dao` | Giờ hoàng đạo |
| `day_detail_ty` | Tý |
| `day_detail_suu` | Sửu |
| `day_detail_dan` | Dần |
| `day_detail_mao` | Mão |
| `day_detail_thin` | Thìn |
| `day_detail_ty` | Tỵ |
| `day_detail_ngo` | Ngọ |
| `day_detail_mui` | Mùi |
| `day_detail_than` | Thân |
| `day_detail_dau` | Dậu |
| `day_detail_tuat` | Tuất |
| `day_detail_hoi` | Hợi |
| `day_detail_n_n_gio` | {n}–{n} giờ (có dữ liệu) |
| `day_detail_vien_do_la_gio_dang_toi_gio_mao_n` | Viền đỏ là giờ đang tới: giờ Mão, {n}–{n} giờ sáng. (có dữ liệu) |
| `day_detail_nen_lam` | Nên làm |
| `day_detail_cau_an_le_chua` | Cầu an, lễ chùa |
| `day_detail_ky_ket_giao_dich` | Ký kết, giao dịch |
| `day_detail_nhap_hoc_khai_but` | Nhập học, khai bút |
| `day_detail_nen_tranh` | Nên tránh |
| `day_detail_kien_tung` | Kiện tụng |
| `day_detail_di_xa` | Đi xa |
| `day_detail_sao_tot_sao_xau` | Sao tốt, sao xấu |
| `day_detail_sao_tot` | SAO TỐT |
| `day_detail_sao_xau` | SAO XẤU |
| `day_detail_tuoi_xung_voi_ngay` | Tuổi xung với ngày |
| `day_detail_nham_tuat_canh_tuat` | Nhâm Tuất, Canh Tuất |
| `day_detail_noi_dung_mang_tinh_tham_khao_theo` | Nội dung mang tính tham khảo, theo sách lịch vạn sự cổ truyền. |
| `day_detail_tao_su_kien_ngay_nay` | Tạo sự kiện ngày này |
<!-- /auto -->

<!-- auto:a11y 2.5 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Chia sẻ (nút); Tạo sự kiện ngày này (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 2.6 Chia sẻ tờ lịch (`ShareDaySheet`)

<!-- auto:image 2.6 -->
![2.6 Chia sẻ tờ lịch](../design/screens/02.06_ShareDaySheet.png)
<!-- /auto -->

<!-- auto:nav 2.6 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.5 Chi tiết ngày, 2.8 Hôm nay · chưa bật nhắc.
- Đi tới:
  - tap "Đóng" → 2.1 Hôm nay
  - tap "Chọn ngày khác" → 2.4 Chọn ngày
- Bước của hệ điều hành: Bảng chia sẻ của hệ điều hành (Android Sharesheet, iOS share sheet); Lưu ảnh ghi vào thư viện ảnh.
<!-- /auto -->

**Mục đích.** Gửi ảnh tờ lịch cho người nhà (F01, PRD 7.4). `AppSheet` của `TodayScreen` / `DayDetailScreen`.

<!-- auto:layout 2.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- **DayLeaf** `16,86 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,140 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,146 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,276 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,466 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,466 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,466 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Stub** `16,556 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,640 · 328×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- "Tu tập hôm nay" · `TitleLarge` · `Text/Primary`
- **TieTag** `16,772 · 104×89` · bo 16, → 7.2 Gõ mõ
  - icon `hd-mo` 40 dp
  - "Gõ mõ" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `128,772 · 104×89` · bo 16, → 8.1 Tủ kinh
  - icon `hd-sutra` 40 dp
  - "Tụng kinh" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `240,772 · 104×89` · bo 16, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 40 dp
  - "Thiền" · `BodyMediumBold` · `Text/Primary`
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
- **Sheet** `0,280 · 360×520` · bo 28
  - "Chia sẻ tờ lịch" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `305,308 · 38×48` · → 2.1 Hôm nay
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - **DayLeaf** `62,380 · 236×266` · bo 18
    - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
    - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
    - **Link** "8" `70,419 · 108×95` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
      - "8" · `Number150` · `Primary/Deep`
    - **Seal** `217,423 · 69×69` · bo 12
      - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
      - "30" · `Number44` · `Accent/Red deep`
      - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
    - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
    - "NGÀY" · `LabelMediumBold` · `Gold/Text`
    - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
    - "THÁNG" · `LabelMediumBold` · `Gold/Text`
    - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
    - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
    - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
    - **LotusDial** `172,517 · 115×115` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
      - "Tý" · `LabelLargeBold` · `Text/Body`
      - "Sửu" · `LabelLargeBold` · `Text/Body`
      - "Dần" · `LabelLargeBold` · `Ink/On primary`
      - "Mão" · `LabelLargeBold` · `Text/Body`
      - "Thìn" · `LabelLargeBold` · `Ink/On primary`
      - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
      - "Ngọ" · `LabelLargeBold` · `Text/Body`
      - "Mùi" · `LabelLargeBold` · `Text/Body`
      - "Thân" · `LabelLargeBold` · `Ink/On primary`
      - "Dậu" · `LabelLargeBold` · `Ink/On primary`
      - "Tuất" · `LabelLargeBold` · `Text/Body`
      - "Hợi" · `LabelLargeBold` · `Ink/On primary`
    - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **AppMark** `141,672 · 18×18` · bo 4
  - "Hoa Đăng" · `LabelMediumSemiBold` · `Text/Muted`
  - **Button/Primary** `17,718 · 158×54` · bo 16
    - icon `share-network` 22 dp
    - "Chia sẻ" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,718 · 158×54` · bo 16
    - icon `download-simple` 22 dp
    - "Lưu ảnh" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú.** Ảnh xem trước 268×336 (tỉ lệ 4:5): `DayLeaf` thu 0,72, nền là tranh giấy (cover, bản v2 thay hai hoa sen), viền trong 1 dp `#C09423` @0,4, dấu app + "Hoa Đăng" ở đáy. Ảnh xuất 1080×1350 px (cùng tỉ lệ) vẽ bằng `GraphicsLayer` của Compose rồi mã hoá PNG ở nền tảng; ảnh xuất có tranh (app chỉ giao diện sáng từ bản v2).

| Tương tác | Việc làm | Phản hồi |
|---|---|---|
| "Chia sẻ" | `ShareManager.shareImage(png, text)`; `text` = "Thứ Ba, 8/12/2026 · 30/10 âm, ngày Bính Thìn" | Bảng chia sẻ của hệ điều hành |
| "Lưu ảnh" | `ShareManager.saveImage(png)` | Toast "Đã lưu ảnh"; lỗi: "Chưa lưu được ảnh" |
| "Đóng" | Đóng sheet | |

**Quyền.** Lưu ảnh trên iOS cần quyền thêm ảnh (shared-platform mục 3, chờ duyệt thêm quyền).

<!-- auto:actions 2.6 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Chia sẻ tờ lịch | IconButton | 48×48 | → 2.6 Chia sẻ tờ lịch |
| Cài đặt | IconButton | 48×48 | → 10.1 Cài đặt |
| Chọn ngày khác | Link | 150×132 | → 2.4 Chọn ngày |
| Hôm qua | Button/Text | 86×48 | → 2.3 Hôm nay · ngày khác |
| Chi tiết ngày | Button/Text | 92×48 | → 2.5 Chi tiết ngày |
| Ngày mai | Button/Text | 88×48 | → 2.3 Hôm nay · ngày khác |
| Mai là mùng 1 tháng 11 | Stub | 328×90 | → 5.8 Văn khấn mùng 1 |
| Giỗ bà nội · còn 8 ngày | Stub | 328×90 | → 4.7 Trang ngày giỗ |
| Gõ mõ | TieTag | 104×89 | → 7.2 Gõ mõ |
| Tụng kinh | TieTag | 104×89 | → 8.1 Tủ kinh |
| Thiền | TieTag | 104×89 | → 9.1 Thiền · chuẩn bị |
| Hôm nay | Link | 85×58 | → 2.1 Hôm nay |
| Lịch | Link | 83×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
| Đóng | Button/Text | 38×48 (mở rộng vùng chạm lên 48) | → 2.1 Hôm nay |
| Chọn ngày khác | Link | 108×95 | → 2.4 Chọn ngày |
| Chia sẻ | Button/Primary | 158×54 | trong màn |
| Lưu ảnh | Button/Secondary | 158×54 | trong màn |
<!-- /auto -->

<!-- auto:strings 2.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `share_day_sheet_hom_nay` | Hôm nay |
| `share_day_sheet_thu_ba` | THỨ BA |
| `share_day_sheet_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `share_day_sheet_am_lich` | ÂM LỊCH |
| `share_day_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `share_day_sheet_nam_binh_ngo` | năm Bính Ngọ |
| `share_day_sheet_ngay` | NGÀY |
| `share_day_sheet_binh_thin` | Bính Thìn |
| `share_day_sheet_thang` | THÁNG |
| `share_day_sheet_ky_hoi` | Kỷ Hợi |
| `share_day_sheet_tiet_khi` | TIẾT KHÍ |
| `share_day_sheet_dai_tuyet` | Đại tuyết |
| `share_day_sheet_ty` | Tý |
| `share_day_sheet_suu` | Sửu |
| `share_day_sheet_dan` | Dần |
| `share_day_sheet_mao` | Mão |
| `share_day_sheet_thin` | Thìn |
| `share_day_sheet_ty` | Tỵ |
| `share_day_sheet_ngo` | Ngọ |
| `share_day_sheet_mui` | Mùi |
| `share_day_sheet_than` | Thân |
| `share_day_sheet_dau` | Dậu |
| `share_day_sheet_tuat` | Tuất |
| `share_day_sheet_hoi` | Hợi |
| `share_day_sheet_gio_hoang_dao` | Giờ hoàng đạo |
| `share_day_sheet_hom_qua` | Hôm qua |
| `share_day_sheet_chi_tiet_ngay` | Chi tiết ngày |
| `share_day_sheet_ngay_mai` | Ngày mai |
| `share_day_sheet_sap_toi` | Sắp tới |
| `share_day_sheet_thu_tu` | THỨ TƯ |
| `share_day_sheet_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `share_day_sheet_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `share_day_sheet_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `share_day_sheet_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `share_day_sheet_tu_tap_hom_nay` | Tu tập hôm nay |
| `share_day_sheet_go_mo` | Gõ mõ |
| `share_day_sheet_tung_kinh` | Tụng kinh |
| `share_day_sheet_thien` | Thiền |
| `share_day_sheet_lich` | Lịch |
| `share_day_sheet_le_viet` | Lễ Việt |
| `share_day_sheet_tu_tap` | Tu tập |
| `share_day_sheet_chia_se_to_lich` | Chia sẻ tờ lịch |
| `share_day_sheet_dong` | Đóng |
| `share_day_sheet_hoa_dang` | Hoa Đăng |
| `share_day_sheet_chia_se` | Chia sẻ |
| `share_day_sheet_luu_anh` | Lưu ảnh |
<!-- /auto -->

## Màn 2.7 Chia sẻ câu mỗi ngày (`ShareQuoteSheet`)

<!-- auto:image 2.7 -->
![2.7 Chia sẻ câu mỗi ngày](../design/screens/02.07_ShareQuoteSheet.png)
<!-- /auto -->

<!-- auto:nav 2.7 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 2.2 Hôm nay · cuộn.
- Đi tới:
  - tap "Đóng" → 2.2 Hôm nay · cuộn
- Bước của hệ điều hành: Như 2.6.
<!-- /auto -->

Như 2.6, nội dung ảnh là thẻ câu: dấu nháy đỏ, lời `ReadingMedium` 17, nguồn, dòng ngày "Thứ Ba, 8/12/2026 · 30 tháng 10 âm", dấu app. `text` chia sẻ kèm = lời + " — " + nguồn.

<!-- auto:layout 2.7 -->
- **DayLeaf** `16,-262 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,-208 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,-202 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,-72 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,118 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,118 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,118 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Stub** `16,222 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `16,306 · 328×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- "Tu tập hôm nay" · `TitleLarge` · `Text/Primary`
- **TieTag** `16,438 · 104×89` · bo 16, → 7.2 Gõ mõ
  - icon `hd-mo` 40 dp
  - "Gõ mõ" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `128,438 · 104×89` · bo 16, → 8.1 Tủ kinh
  - icon `hd-sutra` 40 dp
  - "Tụng kinh" · `BodyMediumBold` · `Text/Primary`
- **TieTag** `240,438 · 104×89` · bo 16, → 9.1 Thiền · chuẩn bị
  - icon `hd-bodhi` 40 dp
  - "Thiền" · `BodyMediumBold` · `Text/Primary`
- "Câu mỗi ngày" · `TitleLarge` · `Text/Primary`
- **Glass** `16,582 · 328×212` · bo 20
  - "Công cha như núi Thái Sơn,Nghĩa mẹ như nước trong nguồn chảy ra." · `ReadingMedium` · `Text/Primary`
  - "Ca dao" · `BodySmallSemiBold` · `Text/Muted`
  - **IconButton** `277,727 · 48×48` · nhãn "Chia sẻ câu này", bo 24, → 2.7 Chia sẻ câu mỗi ngày
    - icon `share-network` 22 dp
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
- **Sheet** `0,296 · 360×504` · bo 28
  - "Chia sẻ câu mỗi ngày" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `305,324 · 38×48` · → 2.2 Hôm nay · cuộn
    - "Đóng" · `BodyMediumBold` · `Primary/Main`
  - "Công cha như núi Thái Sơn,Nghĩa mẹ như nước trong nguồn chảy ra." · `TitleMediumSemiBold` · `Text/Primary`
  - "Ca dao" · `LabelLargeSemiBold` · `Text/Muted`
  - "Thứ Ba, 8/12/2026 · 30 tháng 10 âm" · `LabelLargeSemiBold` · `Primary/Deep`
  - **AppMark** `141,672 · 18×18` · bo 4
  - "Hoa Đăng" · `LabelMediumSemiBold` · `Text/Muted`
  - **Button/Primary** `17,718 · 158×54` · bo 16
    - icon `share-network` 22 dp
    - "Chia sẻ" · `BodyLargeBold` · `Ink/On primary`
  - **Button/Secondary** `185,718 · 158×54` · bo 16
    - icon `download-simple` 22 dp
    - "Lưu ảnh" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

<!-- auto:strings 2.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `share_quote_sheet_thu_ba` | THỨ BA |
| `share_quote_sheet_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `share_quote_sheet_am_lich` | ÂM LỊCH |
| `share_quote_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `share_quote_sheet_nam_binh_ngo` | năm Bính Ngọ |
| `share_quote_sheet_ngay` | NGÀY |
| `share_quote_sheet_binh_thin` | Bính Thìn |
| `share_quote_sheet_thang` | THÁNG |
| `share_quote_sheet_ky_hoi` | Kỷ Hợi |
| `share_quote_sheet_tiet_khi` | TIẾT KHÍ |
| `share_quote_sheet_dai_tuyet` | Đại tuyết |
| `share_quote_sheet_ty` | Tý |
| `share_quote_sheet_suu` | Sửu |
| `share_quote_sheet_dan` | Dần |
| `share_quote_sheet_mao` | Mão |
| `share_quote_sheet_thin` | Thìn |
| `share_quote_sheet_ty` | Tỵ |
| `share_quote_sheet_ngo` | Ngọ |
| `share_quote_sheet_mui` | Mùi |
| `share_quote_sheet_than` | Thân |
| `share_quote_sheet_dau` | Dậu |
| `share_quote_sheet_tuat` | Tuất |
| `share_quote_sheet_hoi` | Hợi |
| `share_quote_sheet_gio_hoang_dao` | Giờ hoàng đạo |
| `share_quote_sheet_hom_qua` | Hôm qua |
| `share_quote_sheet_chi_tiet_ngay` | Chi tiết ngày |
| `share_quote_sheet_ngay_mai` | Ngày mai |
| `share_quote_sheet_hom_nay` | Hôm nay |
| `share_quote_sheet_sap_toi` | Sắp tới |
| `share_quote_sheet_thu_tu` | THỨ TƯ |
| `share_quote_sheet_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `share_quote_sheet_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `share_quote_sheet_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `share_quote_sheet_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `share_quote_sheet_tu_tap_hom_nay` | Tu tập hôm nay |
| `share_quote_sheet_go_mo` | Gõ mõ |
| `share_quote_sheet_tung_kinh` | Tụng kinh |
| `share_quote_sheet_thien` | Thiền |
| `share_quote_sheet_cau_moi_ngay` | Câu mỗi ngày |
| `share_quote_sheet_cong_cha_nhu_nui_thai_son_nghia_me` | Công cha như núi Thái Sơn,Nghĩa mẹ như nước trong nguồn chảy ra. |
| `share_quote_sheet_ca_dao` | Ca dao |
| `share_quote_sheet_lich` | Lịch |
| `share_quote_sheet_le_viet` | Lễ Việt |
| `share_quote_sheet_tu_tap` | Tu tập |
| `share_quote_sheet_chia_se_cau_moi_ngay` | Chia sẻ câu mỗi ngày |
| `share_quote_sheet_dong` | Đóng |
| `share_quote_sheet_thu_ba_n_n_n_n_thang_n_am` | Thứ Ba, {n}/{n}/{n} · {n} tháng {n} âm (có dữ liệu) |
| `share_quote_sheet_hoa_dang` | Hoa Đăng |
| `share_quote_sheet_chia_se` | Chia sẻ |
| `share_quote_sheet_luu_anh` | Lưu ảnh |
<!-- /auto -->

## Màn 2.8 Hôm nay · chưa bật nhắc

<!-- auto:image 2.8 -->
![2.8 Hôm nay · chưa bật nhắc](../design/screens/02.08_TodayNoReminder.png)
<!-- /auto -->

<!-- auto:nav 2.8 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay.
- Đi tới:
  - tap "Chia sẻ tờ lịch" → 2.6 Chia sẻ tờ lịch
  - tap "Cài đặt" → 10.1 Cài đặt
  - tap "Chọn ngày khác" → 2.4 Chọn ngày
  - tap "Hôm qua" → 2.3 Hôm nay · ngày khác
  - tap "Chi tiết ngày" → 2.5 Chi tiết ngày
  - tap "Ngày mai" → 2.3 Hôm nay · ngày khác
  - tap "Ẩn" → 2.1 Hôm nay
  - tap "Mai là mùng 1 tháng 11" → 5.8 Văn khấn mùng 1
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
- Bước của hệ điều hành: Nút Bật: hỏi lại quyền thông báo, hoặc mở cài đặt thông báo của app nếu máy không cho hỏi lại.
<!-- /auto -->

Cùng `TodayScreen`. Thẻ "Nhắc mùng 1, rằm đang tắt" (kính nhuộm đỏ, icon chuông đỏ) ở trên "Sắp tới".

| Điều kiện hiện | Không hiện |
|---|---|
| `PermissionManager.notification` = từ chối **và** `NotificationPrefs.isMoonDaysEnabled` **và** chưa bấm "Ẩn" trong 30 ngày qua | Đã có quyền; người dùng tự tắt nhắc mùng 1, rằm trong 10.3 |

| Tương tác | Việc làm | Phản hồi |
|---|---|---|
| "Bật nhắc" | Còn hỏi được: `requestNotification()`; không hỏi lại được: `SystemSettingsManager.openNotificationSettings()` | Cho phép: thẻ thu lại (`motion.base`), toast "Đã bật nhắc mùng 1, rằm", lên lịch nhắc |
| "Ẩn" | Ghi `AppShellPrefs.reminderCardHiddenUntil = hôm nay + 30` | Thẻ thu lại |

Quay lại app sau khi mở cài đặt của máy: kiểm lại quyền ở `LifecycleResumeEffect` (rule MVI), có quyền thì ẩn thẻ.

<!-- auto:layout 2.8 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Hôm nay" · `HeadlineLarge` · `Text/Primary`
  - **IconButton** `260,32 · 48×48` · nhãn "Chia sẻ tờ lịch", bo 24, → 2.6 Chia sẻ tờ lịch
    - icon `share-network` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Cài đặt", bo 24, → 10.1 Cài đặt
    - icon `gear-six` 24 dp
- **DayLeaf** `16,86 · 328×429` · bo 18
  - "THỨ BA" · `BodySmallBold` · `Ink/On primary`
  - "THÁNG 12 · 2026" · `BodySmallBold` · `Ink/On primary`
  - **Link** "8" `27,140 · 150×132` · nhãn "Chọn ngày khác", → 2.4 Chọn ngày
    - "8" · `Number150` · `Primary/Deep`
  - **Seal** `231,146 · 96×96` · bo 12
    - "ÂM LỊCH" · `LabelSmallBold` · `Accent/Red deep`
    - "30" · `Number44` · `Accent/Red deep`
    - "tháng 10" · `LabelLargeBold` · `Accent/Red deep`
  - "năm Bính Ngọ" · `BodySmallSemiBold` · `Text/Muted`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Bính Thìn" · `BodyLargeSemiBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Kỷ Hợi" · `BodyLargeSemiBold` · `Text/Primary`
  - "TIẾT KHÍ" · `LabelMediumBold` · `Gold/Text`
  - "Đại tuyết" · `BodyLargeSemiBold` · `Text/Primary`
  - **LotusDial** `169,276 · 160×160` · nhãn "Giờ hoàng đạo: Dần, Thìn, Tỵ, Thân, Dậu, Hợi"
    - "Tý" · `LabelLargeBold` · `Text/Body`
    - "Sửu" · `LabelLargeBold` · `Text/Body`
    - "Dần" · `LabelLargeBold` · `Ink/On primary`
    - "Mão" · `LabelLargeBold` · `Text/Body`
    - "Thìn" · `LabelLargeBold` · `Ink/On primary`
    - "Tỵ" · `LabelLargeBold` · `Ink/On primary`
    - "Ngọ" · `LabelLargeBold` · `Text/Body`
    - "Mùi" · `LabelLargeBold` · `Text/Body`
    - "Thân" · `LabelLargeBold` · `Ink/On primary`
    - "Dậu" · `LabelLargeBold` · `Ink/On primary`
    - "Tuất" · `LabelLargeBold` · `Text/Body`
    - "Hợi" · `LabelLargeBold` · `Ink/On primary`
  - "Giờ hoàng đạo" · `LabelLargeBold` · `Primary/Main`
  - **Button/Text** `27,466 · 86×48` · → 2.3 Hôm nay · ngày khác
    - icon `caret-left` 18 dp
    - "Hôm qua" · `BodyMediumBold` · `Text/Muted`
  - **Button/Text** `133,466 · 92×48` · → 2.5 Chi tiết ngày
    - "Chi tiết ngày" · `BodyMediumBold` · `Primary/Main`
  - **Button/Text** `245,466 · 88×48` · → 2.3 Hôm nay · ngày khác
    - "Ngày mai" · `BodyMediumBold` · `Text/Muted`
    - icon `caret-right` 18 dp
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- **Glass** `16,556 · 328×154` · bo 20
  - icon `bell-ringing` 26 dp
  - "Nhắc mùng 1, rằm đang tắt" · `BodyLargeBold` · `Text/Primary`
  - "Bật để được báo từ chiều hôm trước, kèm văn khấn của ngày đó." · `BodySmall` · `Text/Muted`
  - **Button/Text** `161,645 · 20×48` · → 2.1 Hôm nay
    - "Ẩn" · `BodyMediumBold` · `Text/Muted`
  - **Button/Primary** `195,647 · 132×44` · bo 16
    - "Bật nhắc" · `BodyLargeBold` · `Ink/On primary`
- **Stub** `16,700 · 328×90` · nhãn "Mai là mùng 1 tháng 11", bo 16, → 5.8 Văn khấn mùng 1
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "9" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Mai là mùng 1 tháng 11" · `BodyLargeBold` · `Text/Primary`
  - "Văn khấn mùng 1 · nhắc 18:00" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **BottomNav/Hôm nay** `0,717 · 360×58`
  - **Link** "Hôm nay" `13,717 · 85×58` · nhãn "Hôm nay", bo 18, → 2.1 Hôm nay
    - icon `hd-today` 32 dp
    - "Hôm nay" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lịch" `101,717 · 83×58` · nhãn "Lịch", → 3.1 Lịch tháng
    - icon `hd-calendar` 26 dp
    - "Lịch" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 2.8 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `today_no_reminder_hom_nay` | Hôm nay |
| `today_no_reminder_thu_ba` | THỨ BA |
| `today_no_reminder_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `today_no_reminder_am_lich` | ÂM LỊCH |
| `today_no_reminder_thang_n` | tháng {n} (có dữ liệu) |
| `today_no_reminder_nam_binh_ngo` | năm Bính Ngọ |
| `today_no_reminder_ngay` | NGÀY |
| `today_no_reminder_binh_thin` | Bính Thìn |
| `today_no_reminder_thang` | THÁNG |
| `today_no_reminder_ky_hoi` | Kỷ Hợi |
| `today_no_reminder_tiet_khi` | TIẾT KHÍ |
| `today_no_reminder_dai_tuyet` | Đại tuyết |
| `today_no_reminder_ty` | Tý |
| `today_no_reminder_suu` | Sửu |
| `today_no_reminder_dan` | Dần |
| `today_no_reminder_mao` | Mão |
| `today_no_reminder_thin` | Thìn |
| `today_no_reminder_ty` | Tỵ |
| `today_no_reminder_ngo` | Ngọ |
| `today_no_reminder_mui` | Mùi |
| `today_no_reminder_than` | Thân |
| `today_no_reminder_dau` | Dậu |
| `today_no_reminder_tuat` | Tuất |
| `today_no_reminder_hoi` | Hợi |
| `today_no_reminder_gio_hoang_dao` | Giờ hoàng đạo |
| `today_no_reminder_hom_qua` | Hôm qua |
| `today_no_reminder_chi_tiet_ngay` | Chi tiết ngày |
| `today_no_reminder_ngay_mai` | Ngày mai |
| `today_no_reminder_sap_toi` | Sắp tới |
| `today_no_reminder_nhac_mung_n_ram_dang_tat` | Nhắc mùng {n}, rằm đang tắt (có dữ liệu) |
| `today_no_reminder_bat_de_duoc_bao_tu_chieu_hom_truoc` | Bật để được báo từ chiều hôm trước, kèm văn khấn của ngày đó. |
| `today_no_reminder_an` | Ẩn |
| `today_no_reminder_bat_nhac` | Bật nhắc |
| `today_no_reminder_thu_tu` | THỨ TƯ |
| `today_no_reminder_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `today_no_reminder_van_khan_mung_n_nhac_n_n` | Văn khấn mùng {n} · nhắc {n}:{n} (có dữ liệu) |
| `today_no_reminder_lich` | Lịch |
| `today_no_reminder_le_viet` | Lễ Việt |
| `today_no_reminder_tu_tap` | Tu tập |
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bản vẽ 2.3 có khối "Ngày này", user-flow không ghi | Giữ khối "Ngày này" + "Tạo sự kiện ngày này" | Ngày khác thì việc của chính ngày đó mới có ích |
| 2 | "Ẩn" thẻ 2.8 ẩn bao lâu | 30 ngày (`reminderCardHiddenUntil` thêm vào `AppShellPrefs`) | Không làm phiền mà vẫn nhắc lại được |
| 3 | Lịch vạn sự chưa có quy tắc | Ẩn từng khối thiếu, không hiện chữ mẫu | Rule `calendar.md`: không viết cứng nội dung từng ngày |
| 4 | Ảnh chia sẻ theo giao diện nào | Theo giao diện đang dùng | Người dùng thấy gì thì gửi đó |
| 5 | Màu tờ nhỏ của thẻ mùng 1 / rằm | Xanh như bản vẽ 2.1, 2.3 (bảng quy tắc ghi đỏ); dịp lễ, giỗ đỏ; sự kiện xanh | Bản vẽ là nguồn số đo và màu (CLAUDE.md) |
| 6 | Tiêu đề thẻ mùng 1 / rằm ngoài hôm nay, ngày mai | `Rằm tháng 11 · còn N ngày` (như 2.3); ngày đã qua ở 2.3: `· N ngày trước` | Cửa sổ "Sắp tới" của mùng 1 / rằm là 14 ngày (shared-data quyết định 10) |
| 7 | Dòng phụ | Mùng 1 / rằm: `Văn khấn mùng 1` / `Văn khấn rằm`, thêm `· nhắc 18:00` khi nhắc mùng 1, rằm đang bật, đã có quyền thông báo và giờ nhắc còn ở phía trước; giỗ, dịp lễ, sự kiện: `<ngày âm> âm` (chưa có "giỗ thường" vì `UpcomingItem` không mang loại giỗ) | Không hiện giờ nhắc sẽ không reo |
| 8 | "Ngày này" ở 2.3 có mùng 1 / rằm | `ObserveDayItemsUseCase(date, includeMoonDays = true)`; mặc định `false` giữ nguyên 3.1 và T17; trùng dịp lễ thì chỉ giữ dịp lễ | Bản vẽ 2.3 có thẻ rằm |
| 9 | `source` của `day_view` khi bấm "Hôm qua" / "Ngày mai" | `swipe` (nút là cách thay cho vuốt); chip "Hôm nay" và chạm lại tab: `today` | Đo lường chỉ có 5 nguồn |
| 10 | Đồng hồ khi app ở nền / máy ngủ | Ngoài bộ hẹn giờ tới mốc giờ và 0:00, `TodayScreen` gửi `Day.TickClock` ở mỗi lần `RESUMED`; múi giờ đọc lại mỗi lần tính | `delay` không chạy khi máy ngủ sâu; đổi múi giờ lúc app đang mở |
| 11 | Chạm lại tab Hôm nay | `MainNavDisplay` phát tín hiệu cho `TodayScreen`: cuộn lên đầu (350 ms, mức tối thiểu thì nhảy) rồi về hôm nay | motion-spec mục 5 |
| 12 | Vuốt tờ lịch | Tờ đi theo tay, nghiêng tới 4°; nhả quá 30% bề ngang thì đổi ngày. Sang ngày sau: tờ cũ bay sang trái phủ lên tờ mới; về ngày trước: tờ mới bay từ trái vào đè lên tờ cũ (`motion.enter`). Mức giảm: mờ chéo 150 ms; tối thiểu: đổi ngay | motion-spec mục 8 |
| 13 | Nút chia sẻ (thanh trên, câu mỗi ngày), chạm số ngày mở 2.4 | Chưa hiện ở M6-1, thêm cùng M6-4 (2.6, 2.7) và M6-2 (2.4) | Không để nút bấm không làm gì |
| 14 | Shared element tờ lịch → 2.5, hai hoa sen trôi giữa các màn | Làm một bước riêng sau M6, trước M7 (Khang chốt 30/11/2026); M6 dùng chuyển màn của M5, hoa sen đứng yên. Bản v2 (19/12/2026): bỏ hoa sen, tranh giấy của từng màn vẽ theo toạ độ cửa sổ nên đứng yên khi chuyển màn (README revamp-v2 Q2) | Cần bọc mọi `NavDisplay` một lần cho cả app |
| 15 | Nút "Hôm nay" trong 2.4 | Intent `Picker.SelectPickerToday`: chọn hôm nay, lưới về tháng chứa hôm nay (theo chế độ đang xem) | F01 bảng Intent chưa có dòng này |
| 16 | Lưới âm lịch 2.4 | Tháng âm xếp theo tuần (Thứ Hai đầu), ô trong tháng có số âm lớn, số dương nhỏ (ngày 1 dương ghi `1/12`); ô ngoài tháng là ngày của tháng âm kề; không có dấu giỗ / dịp lễ (chỉ `ObserveMonthGridUseCase` theo tháng dương có) | Spec chỉ ghi nguồn `lunarYearMonths` |
| 17 | Dòng phụ dưới tiêu đề 2.4 | Dương: `Tháng 10 và 11 âm lịch, năm Bính Ngọ` (khác năm âm: `Tháng 12 năm Bính Ngọ và tháng 1 năm Đinh Mùi âm lịch`); âm: `Dương lịch 9/11 – 8/12/2026` | Bản vẽ chỉ có chế độ dương |
| 18 | Chuyển chế độ dương / âm | Lưới về tháng chứa ngày đang chọn ở chế độ mới; mỗi lần mở sheet bắt đầu ở chế độ dương với ngày đang xem | |
| 19 | Biên 1900 / 2100 | Nút tháng tắt khi tháng trước / sau nằm ngoài 1900-01-31 … 2100-12-31; ô ngoài khoảng không chọn được | F01-8 |
| 20 | Bài khấn của nút "Văn khấn mùng 1 / rằm" ở 2.5 | `GetMoonDayPrayerUseCase(lunarDay)` (UseCase mới ở `core:domain`): bài của dịp `LunarMonthly` cùng ngày âm, kể cả khi rằm trùng dịp lễ (Rằm tháng Giêng, Vu Lan) | `ObserveDayItemsUseCase` bỏ thẻ rằm khi trùng dịp lễ nên không dùng được |
| 21 | Khối lịch vạn sự ở 2.5 | Từ 22/12/2026 gói nội dung có đủ quy tắc (`plans/quy-tac-gio-van-su.md`): nhãn "Ngày hoàng đạo · {thần}" (tô xanh) hoặc "Ngày hắc đạo · {thần}" (tô đỏ, như nhóm sao xấu) và "Trực {tên}"; "Nên làm / tránh" theo trực; "Sao" là Nhị thập bát tú của ngày, vào nhóm tốt hoặc xấu; "Tuổi xung" hai tuổi. Khối nào thiếu quy tắc thì ẩn (quyết định 3); dòng "tham khảo" chỉ hiện khi có ít nhất một khối | F01-10 |
| 22 | Vào màn 2.5 | Chưa có shared element (quyết định 14); các thẻ vào so le 60 ms, trôi lên 16 dp (`motion.enter`); mức giảm: cùng mờ dần 150 ms; tối thiểu: hiện ngay | motion-spec mục 10 |
| 23 | Câu "giờ đang tới" ở 2.5 | Tính một lần khi mở màn, không chạy đồng hồ như 2.1 | Màn xem nhanh, quay về 2.1 thì có đồng hồ |
| 24 | Component chia sẻ dùng ở 2.1 và 2.5 | `core:designsystem`: `AppShareSheet` (tiêu đề, "Đóng", ảnh xem trước, "Chia sẻ", "Lưu ảnh"), `AppShareCard` (thẻ 268×336, hai hoa sen, dấu app; ghi `GraphicsLayer` 1080×1350, góc vuông), `ImageBitmap.toPngBytes()` (`expect` / `actual`) và `GraphicsLayer.toPngBytes()` (mã hoá trên `Dispatchers.Default`), `AppToastState` (bọc `SnackbarHostState` để feature khỏi phụ thuộc Material 3) | Rule `presentation-mvi.md`: dùng ≥ 2 màn thì về `core:designsystem` |
| 25 | Tên Intent kết quả chia sẻ | `Share.ShareImageResult(isSuccess)`, `Share.SaveImageResult(isSuccess)` thay `Share.ImageSaved` ở F01 | Rule MVI cấm thì quá khứ (`check-rules.sh` bắt) |
| 26 | Sau khi lưu ảnh / chia sẻ lỗi | Đóng sheet rồi hiện toast ("Đã lưu ảnh", "Chưa lưu được ảnh", "Chưa chia sẻ được ảnh"); chia sẻ được thì giữ sheet | Toast nằm dưới sheet nên phải đóng sheet mới thấy |
| 27 | Đang chuẩn bị ảnh | `isPreparingImage`: nút "Chia sẻ" xoay, hai nút tắt tới khi màn báo kết quả; bấm lặp không gửi thêm | Rule MVI: thao tác đang xử lý phải có trạng thái chờ |
| 28 | Sự kiện `share_day` | Gửi khi bấm "Chia sẻ" / "Lưu ảnh" (`kind` `day` / `quote`, `action` `share` / `save`), ở cả 2.1 và 2.5 | F01 mục Đo lường (đề xuất) |
| 29 | Đặt nhắc khi được cấp quyền ở 2.8 | ViewModel không gọi `PlanRemindersUseCase`; `ReminderManager` tự đặt lại khi quyền chuyển sang cho phép (M4), kể cả khi cho phép từ cài đặt của máy | Một nơi đặt nhắc, không đặt hai lần |
| 30 | Thẻ 2.8 hiện khi nào | Quyền chưa cho (`DENIED` hoặc `BLOCKED`, kể cả chưa từng hỏi) và bật nhắc mùng 1, rằm và hôm nay ≥ `reminderCardHiddenUntil`; "Ẩn" ghi hôm nay + 30, tức ẩn đúng 30 ngày | F01-6 |
| 32 | Bước shared element (Khang chốt 30/11/2026) | Chia 4 bước: SE-1 khung chuyển màn, SE-2 tờ lịch → 2.5, SE-3 hai hoa sen trôi (một nền chung ở gốc app, mỗi màn khai chỗ hai hoa; màn tạm dùng chỗ mặc định của bản vẽ: đỏ 212,-60 cỡ 230, xanh -110,560 cỡ 240; bản v2 bỏ, thay bằng tranh giấy đứng yên), SE-4 viết lại `AppSheet` trong cùng cửa sổ để nền sheet làm mờ được + vuốt ngang lưới tháng 2.4 | Quyết định 14 |
| 33 | Chuyển màn gốc (SE-1) | `SharedTransitionLayout` bọc app, cả hai `NavDisplay` nhận `sharedTransitionScope`; đẩy màn: màn mới trượt từ phải `motion.enter` `ease.enter`, màn cũ lùi 25%; quay lại `motion.base` `ease.exit`, màn đang rời vẽ ở trên; vuốt back Android thu 90% theo tay; mức Giảm mờ 150 ms, Tối thiểu không hoạt ảnh; rời màn chờ / onboarding thì mờ chéo `motion.base` (metadata `crossfade`). Chưa có: màn cũ "tối nhẹ" (làm ở SE-3 khi nền chung), vuốt back iOS không thu nhỏ (kiểm ở M-iOS) | motion-spec mục 5 |
| 34 | Tờ lịch bay thành thẻ đầu 2.5 (SE-2) | `Modifier.appSharedBounds` (`core:ui`): `sharedBounds` khoá `day_leaf_<ngày>`, khung `motion.enter` `ease.enter`, nội dung giữ cỡ theo bề ngang và neo mép trên (`scaleToBounds(FillWidth, TopCenter)`), cắt theo góc bo; nội dung cũ mờ ra `motion.base`, mới mờ vào `motion.enter`. Chỉ ở mức Đầy đủ; mức khác giữ cách vào của quyết định 22. Lúc đang đọc ngày, 2.5 có sẵn thẻ đầu trống cao 160 dp để tờ lịch có đích bay tới từ khung đầu; các thẻ dưới vào so le khi đã có dữ liệu. Quay lại: thẻ đầu nở lại thành tờ lịch | Quyết định 14, 22; motion-spec mục 5 |
| 35 | Hai hoa sen trôi giữa các màn (SE-3) | Nền chung `LotusBackdrop` (`core:ui`): mỗi màn khai chỗ hai hoa (`LotusSpot`) và vẽ nền + hai hoa theo toạ độ cửa sổ, nên khi màn trượt hoa vẫn đứng đúng chỗ và nền liền giữa hai màn; kính vẫn làm mờ nền. Vị trí vẽ = chỗ của các màn đang hiện, trộn theo mức hiện của từng màn (`motion.calm`, `ease.calm`; vuốt back thì theo tay; mức Giảm / Tối thiểu nhảy ngay sang chỗ mới). Màn tạm dùng chỗ mặc định (đỏ 212,-60 cỡ 230; xanh -110,560 cỡ 240); 2.5 hoa đi theo cuộn; màn chờ vẫn nở hoa rồi trôi sang Hôm nay. Màn cũ tối nhẹ (lớp `0F141E` 12%) khi bị màn mới che, ở mức Đầy đủ, trừ khi rời màn chờ / onboarding (mờ chéo) | Quyết định 32, 33; motion-spec mục 5 |
| 36 | Sheet làm mờ nền + vuốt ngang lưới 2.4 (SE-4) | Sheet 2.4, 2.6 vẽ trong cùng cửa sổ nên kính làm mờ được nền như bản vẽ, nằm trên thanh tab (shared-designsystem quyết định 20). Lưới tháng 2.4: kéo ngang thì lưới đi theo tay, nhả quá 30% bề ngang thì sang tháng trước / sau (lưới cũ trượt ra `motion.base`, lưới mới trượt vào `motion.enter` khi ô của tháng mới về); bấm ‹ › cũng trượt vào; chưa tới ngưỡng thì về chỗ; ở biên 1900 / 2100 không kéo được về phía bị khoá; mức Giảm / Tối thiểu đổi tháng không trượt | Quyết định 32; motion-spec mục 8 |
| 31 | Quay lại từ cài đặt của máy | `PermissionManager` đọc lại quyền mỗi lần app trở lại; ViewModel theo dõi luồng quyền nên thẻ tự thu lại, không cần `LifecycleResumeEffect` riêng; chỉ hỏi thẳng mới có toast "Đã bật nhắc mùng 1, rằm" | Thay câu "kiểm lại quyền ở `LifecycleResumeEffect`" ở mục 2.8 |
