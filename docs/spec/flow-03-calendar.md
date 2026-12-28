# Luồng 3. Lịch tháng và đổi ngày (F02)

| Mục | Nội dung |
|---|---|
| Màn | 3.1–3.7 ([user-flow](../design/user-flow.md) mục 3) |
| Module | `feature:calendar` |
| Destination | `CalendarDestination` (tab `CALENDAR`), `DateConverterDestination(direction)`, `HolidaysDestination`; sheet 3.3 là state của `CalendarScreen` |
| Logic, State / Intent / Effect, test | [`features/F02-lich-thang-doi-ngay.md`](../features/F02-lich-thang-doi-ngay.md) |
| Dùng chung | `AppTopBar`, `AppSegmentedTabs`, `AppDateStub`, `AppDateWheel`, `AppSwitchRow`, `AppGlass`, `AppBadge`, `AppFoldRow`, `AppPrimaryButton`, `AppSecondaryButton`, `AppTextButton`, `AppSheet`; `AppMemorialCard` (designsystem, dùng cả 4.1) |
| Dữ liệu | `ObserveMonthGridUseCase`, `GetCalendarDayUseCase`, `ObserveDayItemsUseCase`, `ObserveUpcomingUseCase`, `ConvertSolarToLunarUseCase`, `ConvertLunarToSolarUseCase`, `GetHolidaysUseCase` ([shared-data](shared-data.md) mục 1, 2) |
| Dữ liệu mẫu (preview, test) | Hôm nay Thứ Ba 08/12/2026 06:30; giỗ Bà nội mất 8/11 âm 1998, giỗ thường năm thứ 28, rơi vào Thứ Tư 16/12/2026 ([test-plan](test-plan.md) mục 5) |

## Màn 3.1 Lịch tháng (`CalendarScreen`)

<!-- auto:image 3.1 -->
![3.1 Lịch tháng](../design/screens/03.01_Calendar.png)
<!-- /auto -->

<!-- auto:nav 3.1 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 2.1 Hôm nay, 2.2 Hôm nay · cuộn, 2.3 Hôm nay · ngày khác, 2.8 Hôm nay · chưa bật nhắc, 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 3.3 Chọn tháng, năm, 3.4 Đổi ngày dương → âm, 3.5 Đổi ngày âm → dương, 3.6 Đổi ngày · ngày không có, 3.7 Ngày lễ trong năm, 4.1 Ngày giỗ và sự kiện, 4.2 Ngày giỗ · trống, 5.1 Dịp lễ, 5.4 Văn khấn, 7.1 Tu tập, 11.2 Widget Android, 11.3 Widget iPhone.
- Đi tới:
  - tap "Hôm nay" → 3.1 Lịch tháng
  - tap "Ngày lễ trong năm" → 3.7 Ngày lễ trong năm
  - tap "Đổi ngày âm dương" → 3.4 Đổi ngày dương → âm
  - tap "Ngày giỗ & sự kiện" → 4.1 Ngày giỗ và sự kiện
  - tap "Chọn tháng năm" → 3.3 Chọn tháng, năm
  - tap "Ngày 16/12" → 3.2 Lịch · ngày có giỗ
  - tap "30 tháng 10 âm · Bính Thìn" → 2.5 Chi tiết ngày
  - tap "Giỗ bà nội · còn 8 ngày" → 4.7 Trang ngày giỗ
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

**Mục đích.** Xem cả tháng âm dương, đánh dấu rằm, mùng 1, giỗ, nghỉ lễ; chọn một ngày để xem tóm tắt (F02).

**Bố cục (tự trích)**

<!-- auto:layout 3.1 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **Button/Text** `197,32 · 63×48` · → 3.1 Lịch tháng
    - "Hôm nay" · `BodyMediumBold` · `Primary/Main`
  - **IconButton** `260,32 · 48×48` · nhãn "Ngày lễ trong năm", bo 24, → 3.7 Ngày lễ trong năm
    - icon `hd-festival` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Đổi ngày âm dương", bo 24, → 3.4 Đổi ngày dương → âm
    - icon `hd-convert` 24 dp
- **GlassTabs** `12,86 · 336×50` · bo 20
  - "Lịch tháng" · `BodyLargeBold` · `Primary/Deep`
  - **Link** "Ngày giỗ & sự kiện" `183,91 · 160×40` · → 4.1 Ngày giỗ và sự kiện
    - "Ngày giỗ & sự kiện" · `BodyLargeMedium` · `Text/Muted`
- **Link** "12 Tháng Mười Hai năm 2026" `29,155 · 206×50` · nhãn "Chọn tháng năm", → 3.3 Chọn tháng, năm
  - "12" · `Number60` · `Primary/Deep`
  - "Tháng Mười Hai" · `TitleLarge` · `Text/Primary`
  - "năm 2026" · `BodySmallSemiBold` · `Text/Muted`
    - icon `caret-down` 16 dp
- **Button** `245,156 · 40×48` · nhãn "Tháng trước"
  - icon `caret-left` 22 dp
- **Button** `295,156 · 40×48` · nhãn "Tháng sau"
  - icon `caret-right` 22 dp
- "Tháng 10 và 11 âm lịch, năm Bính Ngọ" · `LabelLarge` · `Text/Muted`
- "T2" · `LabelLargeBold` · `Text/Muted`
- "T3" · `LabelLargeBold` · `Text/Muted`
- "T4" · `LabelLargeBold` · `Text/Muted`
- "T5" · `LabelLargeBold` · `Text/Muted`
- "T6" · `LabelLargeBold` · `Text/Muted`
- "T7" · `LabelLargeBold` · `Text/Muted`
- "CN" · `LabelLargeBold` · `Accent/Red`
- "30" · `Number23` · `Text/Muted`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Primary`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Primary`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "4" · `Number23` · `Text/Primary`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "5" · `Number23` · `Text/Primary`
- "27" · `LabelMediumMedium` · `Text/Muted`
- "6" · `Number23` · `Accent/Red`
- "28" · `LabelMediumMedium` · `Text/Muted`
- "7" · `Number23` · `Text/Primary`
- "29" · `LabelMediumMedium` · `Text/Muted`
- "8" · `Number23` · `Primary/Deep`
- "30" · `LabelMediumMedium` · `Primary/Deep`
- "9" · `Number23` · `Text/Primary`
- "1/11" · `LabelMediumBold` · `Primary/Main`
- "10" · `Number23` · `Text/Primary`
- "2" · `LabelMediumMedium` · `Text/Muted`
- "11" · `Number23` · `Text/Primary`
- "3" · `LabelMediumMedium` · `Text/Muted`
- "12" · `Number23` · `Text/Primary`
- "4" · `LabelMediumMedium` · `Text/Muted`
- "13" · `Number23` · `Accent/Red`
- "5" · `LabelMediumMedium` · `Text/Muted`
- "14" · `Number23` · `Text/Primary`
- "6" · `LabelMediumMedium` · `Text/Muted`
- "15" · `Number23` · `Text/Primary`
- "7" · `LabelMediumMedium` · `Text/Muted`
- **Link** "16 8" `110,385 · 44×56` · nhãn "Ngày 16/12", bo 14, → 3.2 Lịch · ngày có giỗ
  - "16" · `Number23` · `Text/Primary`
  - "8" · `LabelMediumMedium` · `Text/Muted`
- "17" · `Number23` · `Text/Primary`
- "9" · `LabelMediumMedium` · `Text/Muted`
- "18" · `Number23` · `Text/Primary`
- "10" · `LabelMediumMedium` · `Text/Muted`
- "19" · `Number23` · `Text/Primary`
- "11" · `LabelMediumMedium` · `Text/Muted`
- "20" · `Number23` · `Accent/Red`
- "12" · `LabelMediumMedium` · `Text/Muted`
- "21" · `Number23` · `Text/Primary`
- "13" · `LabelMediumMedium` · `Text/Muted`
- "22" · `Number23` · `Text/Primary`
- "14" · `LabelMediumMedium` · `Text/Muted`
- "23" · `Number23` · `Text/Primary`
- "15" · `LabelMediumBold` · `Primary/Main`
- "24" · `Number23` · `Text/Primary`
- "16" · `LabelMediumMedium` · `Text/Muted`
- "25" · `Number23` · `Text/Primary`
- "17" · `LabelMediumMedium` · `Text/Muted`
- "26" · `Number23` · `Text/Primary`
- "18" · `LabelMediumMedium` · `Text/Muted`
- "27" · `Number23` · `Accent/Red`
- "19" · `LabelMediumMedium` · `Text/Muted`
- "28" · `Number23` · `Text/Primary`
- "20" · `LabelMediumMedium` · `Text/Muted`
- "29" · `Number23` · `Text/Primary`
- "21" · `LabelMediumMedium` · `Text/Muted`
- "30" · `Number23` · `Text/Primary`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "31" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Muted`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Muted`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Muted`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "Rằm" · `LabelLarge` · `Text/Muted`
- "Mùng 1" · `LabelLarge` · `Text/Muted`
- "Ngày lễ" · `LabelLarge` · `Text/Muted`
  - icon `hd-festival` 12 dp
- "Ngày giỗ" · `LabelLarge` · `Text/Muted`
- "Nghỉ lễ" · `LabelLarge` · `Text/Muted`
- **Stub** `12,652 · 336×90` · nhãn "30 tháng 10 âm · Bính Thìn", bo 16, → 2.5 Chi tiết ngày
  - "THỨ BA" · `LabelMediumBold` · `Primary/Main`
  - "8" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "30 tháng 10 âm · Bính Thìn" · `BodyLargeBold` · `Text/Primary`
  - "Mai là mùng 1 tháng 11" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `12,752 · 336×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

**Ghi chú bố cục**

- Như 2.1: cả màn cuộn dọc bằng `Column` + `verticalScroll` (README quyết định 15); thanh trên ghim, đổi sang nền kính khi nội dung chạm dưới thanh; thanh tab nổi ghim đáy, nội dung có đệm đáy 104 dp. Lề ngang 12 dp (quyết định 6). Thẻ đầu dưới lưới ở y 652, thẻ thứ hai ở y 750 nằm dưới thanh tab nổi ở khung 800, cuộn lên mới thấy hết.
- Thanh trên: nút chữ "Hôm nay" luôn hiện (bản vẽ 3.1 và 3.2 đều có); icon `hd-festival` (Ngày lễ → 3.7), icon `hd-convert` (Đổi ngày → 3.4).
- `AppSegmentedTabs` "Lịch tháng / Ngày giỗ & sự kiện" cuộn theo nội dung; chạm mục kia gọi `onSelectTab(MEMORIALS)` (shared-architecture mục 2.2).
- Khối tháng (`AppGlass`): hàng tiêu đề (số tháng, tên tháng, "năm 2026" + mũi tên xuống là một vùng bấm mở 3.3; nút ‹ › 40 × 48); dòng tháng âm; hàng thứ T2 … CN (tuần bắt đầu Thứ Hai, CN màu `Accent/Red`); lưới `weeks` × 7 (4–6 hàng theo tháng, 12/2026 là 5 hàng), mỗi hàng có vạch `Surface/Line` ở trên, ô 44 × 56; hàng chú thích có vạch ở trên.
- Lưới: cột rộng 48 dp để đạt vùng chạm 48 dp (quyết định 6): lưới rộng 336, khối tháng, nút chuyển và thẻ dưới lưới lề 12 dp hai bên ở màn này; hình ô 44 × 56 căn giữa cột.
- Ô ngày (số liệu đúng hàm `cell` của bản vẽ):

  | Phần | Ô thường | Chủ nhật | Ô ngoài tháng | Ô đang chọn |
  |---|---|---|---|---|
  | Số dương (`Number23`) | `Text/Primary` | `Accent/Red` | `Text/Muted` | `Primary/Deep` |
  | Số âm (`LabelMediumMedium`) | `Text/Muted` | `Text/Muted` | `Text/Muted` | `Primary/Deep` |
  | Mùng 1, rằm (`LabelMediumBold`) | `Primary/Main`; mùng 1 ghi "1/11" (ngày/tháng âm) | Như ô thường | Chữ thường, không dấu | `Primary/Deep` |
  | Nền | Không | Không | Không | Kính chọn xanh (như ô chọn của 2.4), bo 14 |

- Dấu trong ô (chỉ ô trong tháng, `MonthCell`): rằm chấm đặc 7 dp `Primary/Main` trước số âm, cách 3; mùng 1 vòng 7 dp viền 1,5 `Primary/Main` trước số âm; dịp lễ cờ nhỏ 10 dp `Primary/Main` ở góc trên trái (quyết định 5); giỗ cánh sen 10 × 12 `Accent/Red` ở góc trên phải (cách phải 4, cách trên 5); nghỉ lễ gạch 12 × 3 bo 2 `Status/Danger` sát đáy ô (cách đáy 3), giữa ô.
- Hôm nay không có dấu riêng khi không được chọn (bản vẽ 3.2: ô 8/12 như ô thường); về hôm nay bằng nút "Hôm nay".
- Chú thích: các mục Rằm, Mùng 1, Ngày lễ, Ngày giỗ, Nghỉ lễ, mỗi mục là hình dấu + chữ `LabelLarge` `Text/Muted`, cách nhau 14; không đủ một hàng thì xuống hàng (`FlowRow`).
- Dưới lưới: `AppDateStub` tông xanh của ngày đang chọn; tiếp theo là việc của ngày đó (3.2), hoặc `AppDateStub` tông đỏ của giỗ / sự kiện gần nhất tính từ hôm nay khi ngày chọn không có việc (quyết định 1). Cách nhau 10.
- Hoa sen nền: đỏ ở (238, 612) cỡ 190, xanh ở (-130, 300) cỡ 240.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Mở tab (rời tab rồi quay lại cũng về đây, như Aodamn) | Tháng hiện tại, chọn hôm nay |
| Ngày có giỗ / sự kiện | Chọn ngày có việc | Màn 3.2 |
| Tháng khác | ‹ / › / vuốt / 3.3 | Lưới tháng mới; ô chọn về ngày 1 của tháng mới, hoặc hôm nay nếu là tháng hiện tại (quyết định 3) |
| Tháng 6 tuần | Vd 8/2026 | Lưới 6 hàng, khối tháng cao thêm 62; nội dung dưới đẩy xuống, không co ô |
| Biên khoảng | Tháng 1/1900 hoặc 12/2100 | Nút tương ứng tắt (đục 0,4), vuốt không qua; ô trước 31/01/1900 vẫn có số âm (thuật toán vẫn tính, shared-calendar mục 3) |
| Năm chưa có dữ liệu nghỉ lễ | `holidays.json` chưa có năm đó | Không gạch nghỉ lễ; không báo lỗi |
| Không có giỗ / sự kiện nào trong 30 ngày tới | Chưa thêm, hoặc còn xa | Chỉ có thẻ tóm tắt ngày đang chọn |

**Dữ liệu**

| Trường | Nguồn | Định dạng |
|---|---|---|
| Lưới | `ObserveMonthGridUseCase(year, month)` → `MonthGrid` | `weeks` × 7 ô từ Thứ Hai của tuần chứa ngày 1; dấu theo cờ của `MonthCell` (giỗ tính bằng `anniversaryDate` cho năm âm của ô) |
| Tiêu đề tháng | `year`, `month` | Số tháng; tên tháng chữ ("Tháng Mười Hai", chuỗi giao diện theo tháng); "năm 2026" |
| Dòng tháng âm | `MonthGrid.lunarMonths` | Một năm âm: "Tháng 10 và 11 âm lịch, năm Bính Ngọ"; một tháng: "Tháng 10 âm lịch, năm Bính Ngọ"; hai năm âm: "Tháng Chạp năm Bính Ngọ và tháng Giêng năm Đinh Mùi"; tháng nhuận ghi "tháng 6 nhuận" (`lunarMonthName`) |
| Thẻ tóm tắt | `GetCalendarDayUseCase(selected)` | Thứ (chữ hoa), số ngày, "tháng 12"; tiêu đề `lunarDateText` + " âm · " + can chi ngày ("30 tháng 10 âm · Bính Thìn"); dòng phụ theo quyết định 8 |
| Việc của ngày chọn | `ObserveDayItemsUseCase(selected)` | Giỗ: `AppMemorialCard`; sự kiện: thẻ sự kiện của 4.1; dịp lễ: `AppDateStub` tông xanh tới 5.2 |
| Thẻ việc gần nhất | `ObserveUpcomingUseCase(today, limit = 1, kinds = {ANNIVERSARY, EVENT})` | "Giỗ bà nội · còn 8 ngày" (`daysLeft`), dòng phụ "8 tháng 11 âm · giỗ thường" |

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Ô ngày | Chọn ngày | Kính chọn trượt sang ô (250 ms, `motion.quick`), tóm tắt mờ chéo, `haptic.toggle` |
| Ô ngoài tháng | Chuyển sang tháng đó và chọn ngày đó (quyết định 7) | Lưới trượt như vuốt |
| ‹ / › / vuốt ngang lưới | Tháng trước / sau | Lưới đi theo tay, nhả quá 30% sang tháng (`motion.enter`) |
| Tên tháng ("Chọn tháng năm") | Mở 3.3 | Sheet |
| Thẻ tóm tắt | `navigateTo(DayDetailDestination(selected))` | |
| Thẻ giỗ / sự kiện | 4.7 / 4.8 | |
| "Hôm nay" | Về tháng này, chọn hôm nay; đang ở hôm nay thì không đổi | Lưới trượt nếu khác tháng |
| Icon Ngày lễ / Đổi ngày | 3.7 / 3.4 | Đẩy màn |
| "Ngày giỗ & sự kiện" | `onSelectTab(MEMORIALS)` | Mờ chéo |

<!-- auto:actions 3.1 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Hôm nay | Button/Text | 63×48 | → 3.1 Lịch tháng |
| Ngày lễ trong năm | IconButton | 48×48 | → 3.7 Ngày lễ trong năm |
| Đổi ngày âm dương | IconButton | 48×48 | → 3.4 Đổi ngày dương → âm |
| Ngày giỗ & sự kiện | Link | 160×40 (mở rộng vùng chạm lên 48) | → 4.1 Ngày giỗ và sự kiện |
| Chọn tháng năm | Link | 206×50 | → 3.3 Chọn tháng, năm |
| Tháng trước | Button | 40×48 (mở rộng vùng chạm lên 48) | trong màn |
| Tháng sau | Button | 40×48 (mở rộng vùng chạm lên 48) | trong màn |
| Ngày 16/12 | Link | 44×56 (mở rộng vùng chạm lên 48) | → 3.2 Lịch · ngày có giỗ |
| 30 tháng 10 âm · Bính Thìn | Stub | 336×90 | → 2.5 Chi tiết ngày |
| Giỗ bà nội · còn 8 ngày | Stub | 336×90 | → 4.7 Trang ngày giỗ |
| Hôm nay | Link | 83×58 | → 2.1 Hôm nay |
| Lịch | Link | 85×58 | → 3.1 Lịch tháng |
| Lễ Việt | Link | 83×58 | → 5.1 Dịp lễ |
| Tu tập | Link | 83×58 | → 7.1 Tu tập |
<!-- /auto -->

**Android / iOS.** Giống nhau; vùng vuốt lưới chừa 24 dp hai mép cho cử chỉ back.

**Đo lường.** PRD không có event riêng cho lưới tháng. Mở 2.5 từ thẻ tóm tắt gửi `day_view` với `source = calendar` (thêm giá trị vào danh sách `source` của F01), `offset_days` so với hôm nay.

<!-- auto:strings 3.1 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `calendar_lich` | Lịch |
| `calendar_hom_nay` | Hôm nay |
| `calendar_lich_thang` | Lịch tháng |
| `calendar_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `calendar_thang_muoi_hai` | Tháng Mười Hai |
| `calendar_nam_n` | năm {n} (có dữ liệu) |
| `calendar_thang_n_va_n_am_lich_nam_binh_ngo` | Tháng {n} và {n} âm lịch, năm Bính Ngọ (có dữ liệu) |
| `calendar_t2` | T2 |
| `calendar_t3` | T3 |
| `calendar_t4` | T4 |
| `calendar_t5` | T5 |
| `calendar_t6` | T6 |
| `calendar_t7` | T7 |
| `calendar_cn` | CN |
| `calendar_ram` | Rằm |
| `calendar_mung_n` | Mùng {n} (có dữ liệu) |
| `calendar_ngay_le` | Ngày lễ |
| `calendar_ngay_gio` | Ngày giỗ |
| `calendar_nghi_le` | Nghỉ lễ |
| `calendar_thu_ba` | THỨ BA |
| `calendar_thang_n` | tháng {n} (có dữ liệu) |
| `calendar_n_thang_n_am_binh_thin` | {n} tháng {n} âm · Bính Thìn (có dữ liệu) |
| `calendar_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `calendar_thu_tu` | THỨ TƯ |
| `calendar_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `calendar_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `calendar_le_viet` | Lễ Việt |
| `calendar_tu_tap` | Tu tập |
<!-- /auto -->

<!-- auto:a11y 3.1 -->
- Nhãn trình đọc màn hình: Hôm nay (nút); Ngày lễ trong năm (nút); Đổi ngày âm dương (nút); Ngày giỗ & sự kiện (nút); Chọn tháng năm (nút); Tháng trước (nút); Tháng sau (nút); Ngày 16/12 (nút); 30 tháng 10 âm · Bính Thìn (nút); Giỗ bà nội · còn 8 ngày (nút); Hôm nay (nút); Lịch (nút); Lễ Việt (nút); Tu tập (nút).
- "Ngày giỗ & sự kiện" 160×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tháng trước" 40×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Tháng sau" 40×48 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- "Ngày 16/12" 44×56 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

- Ô ngày đọc một câu gộp: "Thứ Tư 16 tháng 12, 8 tháng 11 âm, có ngày giỗ" (thêm "rằm", "mùng 1", "dịp lễ", "nghỉ lễ" khi có); ô đang chọn có trạng thái "đã chọn"; hôm nay đọc thêm "hôm nay". Bản tự trích ở trên ghi nhãn mẫu "Ngày 16/12" của bản vẽ; code dùng câu gộp này.
- Vùng chạm ô ngày là cả cột 48 × 62 (gồm đệm 3 trên dưới), không nới tràn sang ô bên (quyết định 6).
- Dấu luôn có hình riêng (chấm, vòng, cờ, cánh sen, gạch), không chỉ khác màu.

## Màn 3.2 Lịch · ngày có giỗ

<!-- auto:image 3.2 -->
![3.2 Lịch · ngày có giỗ](../design/screens/03.02_CalendarMemorialDay.png)
<!-- /auto -->

<!-- auto:nav 3.2 -->
- Loại: màn (destination trong `AppDestination`); khung 360×800 dp.
- Vào từ: 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ.
- Đi tới:
  - tap "Hôm nay" → 3.1 Lịch tháng
  - tap "Ngày lễ trong năm" → 3.7 Ngày lễ trong năm
  - tap "Đổi ngày âm dương" → 3.4 Đổi ngày dương → âm
  - tap "Ngày giỗ & sự kiện" → 4.1 Ngày giỗ và sự kiện
  - tap "Chọn tháng năm" → 3.3 Chọn tháng, năm
  - tap "Ngày 16/12" → 3.2 Lịch · ngày có giỗ
  - tap "8 tháng 11 âm · Giáp Tý" → 2.5 Chi tiết ngày
  - tap "Ngày giỗ Bà nội" → 4.7 Trang ngày giỗ
  - tap "Hôm nay" → 2.1 Hôm nay
  - tap "Lịch" → 3.1 Lịch tháng
  - tap "Lễ Việt" → 5.1 Dịp lễ
  - tap "Tu tập" → 7.1 Tu tập
<!-- /auto -->

Cùng `CalendarScreen`, ngày chọn có việc (`ObserveDayItemsUseCase`). Khác 3.1:

- Dòng phụ của thẻ tóm tắt tính theo ngày chọn ("Còn 8 ngày · tiết Đại tuyết").
- Dưới tóm tắt là `AppMemorialCard` của từng người có giỗ ngày đó (khung ảnh, tên, ngày âm · dương, triện số ngày còn lại, loại giỗ, "năm thứ 28"); chạm → `MemorialDestination(deceasedId)`. Sự kiện của ngày đó: thẻ sự kiện của 4.1 → `EventFormDestination(eventId)`. Giỗ đứng trước sự kiện.
- Không có thẻ "việc gần nhất" như 3.1 (đã có việc của chính ngày đó).

<!-- auto:layout 3.2 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **Button/Text** `197,32 · 63×48` · → 3.1 Lịch tháng
    - "Hôm nay" · `BodyMediumBold` · `Primary/Main`
  - **IconButton** `260,32 · 48×48` · nhãn "Ngày lễ trong năm", bo 24, → 3.7 Ngày lễ trong năm
    - icon `hd-festival` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Đổi ngày âm dương", bo 24, → 3.4 Đổi ngày dương → âm
    - icon `hd-convert` 24 dp
- **GlassTabs** `12,86 · 336×50` · bo 20
  - "Lịch tháng" · `BodyLargeBold` · `Primary/Deep`
  - **Link** "Ngày giỗ & sự kiện" `183,91 · 160×40` · → 4.1 Ngày giỗ và sự kiện
    - "Ngày giỗ & sự kiện" · `BodyLargeMedium` · `Text/Muted`
- **Link** "12 Tháng Mười Hai năm 2026" `29,155 · 206×50` · nhãn "Chọn tháng năm", → 3.3 Chọn tháng, năm
  - "12" · `Number60` · `Primary/Deep`
  - "Tháng Mười Hai" · `TitleLarge` · `Text/Primary`
  - "năm 2026" · `BodySmallSemiBold` · `Text/Muted`
    - icon `caret-down` 16 dp
- **Button** `245,156 · 40×48` · nhãn "Tháng trước"
  - icon `caret-left` 22 dp
- **Button** `295,156 · 40×48` · nhãn "Tháng sau"
  - icon `caret-right` 22 dp
- "Tháng 10 và 11 âm lịch, năm Bính Ngọ" · `LabelLarge` · `Text/Muted`
- "T2" · `LabelLargeBold` · `Text/Muted`
- "T3" · `LabelLargeBold` · `Text/Muted`
- "T4" · `LabelLargeBold` · `Text/Muted`
- "T5" · `LabelLargeBold` · `Text/Muted`
- "T6" · `LabelLargeBold` · `Text/Muted`
- "T7" · `LabelLargeBold` · `Text/Muted`
- "CN" · `LabelLargeBold` · `Accent/Red`
- "30" · `Number23` · `Text/Muted`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Primary`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Primary`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "4" · `Number23` · `Text/Primary`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "5" · `Number23` · `Text/Primary`
- "27" · `LabelMediumMedium` · `Text/Muted`
- "6" · `Number23` · `Accent/Red`
- "28" · `LabelMediumMedium` · `Text/Muted`
- "7" · `Number23` · `Text/Primary`
- "29" · `LabelMediumMedium` · `Text/Muted`
- "8" · `Number23` · `Text/Primary`
- "30" · `LabelMediumMedium` · `Text/Muted`
- "9" · `Number23` · `Text/Primary`
- "1/11" · `LabelMediumBold` · `Primary/Main`
- "10" · `Number23` · `Text/Primary`
- "2" · `LabelMediumMedium` · `Text/Muted`
- "11" · `Number23` · `Text/Primary`
- "3" · `LabelMediumMedium` · `Text/Muted`
- "12" · `Number23` · `Text/Primary`
- "4" · `LabelMediumMedium` · `Text/Muted`
- "13" · `Number23` · `Accent/Red`
- "5" · `LabelMediumMedium` · `Text/Muted`
- "14" · `Number23` · `Text/Primary`
- "6" · `LabelMediumMedium` · `Text/Muted`
- "15" · `Number23` · `Text/Primary`
- "7" · `LabelMediumMedium` · `Text/Muted`
- **Link** "16 8" `110,385 · 44×56` · nhãn "Ngày 16/12", bo 14, → 3.2 Lịch · ngày có giỗ
  - "16" · `Number23` · `Primary/Deep`
  - "8" · `LabelMediumMedium` · `Primary/Deep`
- "17" · `Number23` · `Text/Primary`
- "9" · `LabelMediumMedium` · `Text/Muted`
- "18" · `Number23` · `Text/Primary`
- "10" · `LabelMediumMedium` · `Text/Muted`
- "19" · `Number23` · `Text/Primary`
- "11" · `LabelMediumMedium` · `Text/Muted`
- "20" · `Number23` · `Accent/Red`
- "12" · `LabelMediumMedium` · `Text/Muted`
- "21" · `Number23` · `Text/Primary`
- "13" · `LabelMediumMedium` · `Text/Muted`
- "22" · `Number23` · `Text/Primary`
- "14" · `LabelMediumMedium` · `Text/Muted`
- "23" · `Number23` · `Text/Primary`
- "15" · `LabelMediumBold` · `Primary/Main`
- "24" · `Number23` · `Text/Primary`
- "16" · `LabelMediumMedium` · `Text/Muted`
- "25" · `Number23` · `Text/Primary`
- "17" · `LabelMediumMedium` · `Text/Muted`
- "26" · `Number23` · `Text/Primary`
- "18" · `LabelMediumMedium` · `Text/Muted`
- "27" · `Number23` · `Accent/Red`
- "19" · `LabelMediumMedium` · `Text/Muted`
- "28" · `Number23` · `Text/Primary`
- "20" · `LabelMediumMedium` · `Text/Muted`
- "29" · `Number23` · `Text/Primary`
- "21" · `LabelMediumMedium` · `Text/Muted`
- "30" · `Number23` · `Text/Primary`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "31" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Muted`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Muted`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Muted`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "Rằm" · `LabelLarge` · `Text/Muted`
- "Mùng 1" · `LabelLarge` · `Text/Muted`
- "Ngày lễ" · `LabelLarge` · `Text/Muted`
  - icon `hd-festival` 12 dp
- "Ngày giỗ" · `LabelLarge` · `Text/Muted`
- "Nghỉ lễ" · `LabelLarge` · `Text/Muted`
- **Stub** `12,652 · 336×90` · nhãn "8 tháng 11 âm · Giáp Tý", bo 16, → 2.5 Chi tiết ngày
  - "THỨ TƯ" · `LabelMediumBold` · `Primary/Main`
  - "16" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "8 tháng 11 âm · Giáp Tý" · `BodyLargeBold` · `Text/Primary`
  - "Còn 8 ngày · tiết Đại tuyết" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **MemorialCard** `12,752 · 336×87` · nhãn "Ngày giỗ Bà nội", bo 18, → 4.7 Trang ngày giỗ
  - **Portrait/Default** `25,766 · 44×59`
    - icon `hd-lantern` 33 dp
  - "Bà nội" · `TitleLarge` · `Text/Primary`
  - "8/11 âm · Thứ Tư 16/12" · `BodyMediumSemiBold` · `Text/Body`
  - "Giỗ thường · năm thứ 28" · `LabelLarge` · `Text/Muted`
  - **Seal** `277,767 · 58×58` · bo 12
    - "8" · `Number26` · `Accent/Red deep`
    - "ngày nữa" · `LabelSmallBold` · `Accent/Red deep`
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
<!-- /auto -->

<!-- auto:strings 3.2 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `calendar_memorial_day_lich` | Lịch |
| `calendar_memorial_day_hom_nay` | Hôm nay |
| `calendar_memorial_day_lich_thang` | Lịch tháng |
| `calendar_memorial_day_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `calendar_memorial_day_thang_muoi_hai` | Tháng Mười Hai |
| `calendar_memorial_day_nam_n` | năm {n} (có dữ liệu) |
| `calendar_memorial_day_thang_n_va_n_am_lich_nam_binh_ngo` | Tháng {n} và {n} âm lịch, năm Bính Ngọ (có dữ liệu) |
| `calendar_memorial_day_t2` | T2 |
| `calendar_memorial_day_t3` | T3 |
| `calendar_memorial_day_t4` | T4 |
| `calendar_memorial_day_t5` | T5 |
| `calendar_memorial_day_t6` | T6 |
| `calendar_memorial_day_t7` | T7 |
| `calendar_memorial_day_cn` | CN |
| `calendar_memorial_day_ram` | Rằm |
| `calendar_memorial_day_mung_n` | Mùng {n} (có dữ liệu) |
| `calendar_memorial_day_ngay_le` | Ngày lễ |
| `calendar_memorial_day_ngay_gio` | Ngày giỗ |
| `calendar_memorial_day_nghi_le` | Nghỉ lễ |
| `calendar_memorial_day_thu_tu` | THỨ TƯ |
| `calendar_memorial_day_thang_n` | tháng {n} (có dữ liệu) |
| `calendar_memorial_day_n_thang_n_am_giap_ty` | {n} tháng {n} âm · Giáp Tý (có dữ liệu) |
| `calendar_memorial_day_con_n_ngay_tiet_dai_tuyet` | Còn {n} ngày · tiết Đại tuyết (có dữ liệu) |
| `calendar_memorial_day_ba_noi` | Bà nội |
| `calendar_memorial_day_n_n_am_thu_tu_n_n` | {n}/{n} âm · Thứ Tư {n}/{n} (có dữ liệu) |
| `calendar_memorial_day_gio_thuong_nam_thu_n` | Giỗ thường · năm thứ {n} (có dữ liệu) |
| `calendar_memorial_day_ngay_nua` | ngày nữa |
| `calendar_memorial_day_le_viet` | Lễ Việt |
| `calendar_memorial_day_tu_tap` | Tu tập |
<!-- /auto -->

## Màn 3.3 Chọn tháng, năm (`MonthYearPickerSheet`)

<!-- auto:image 3.3 -->
![3.3 Chọn tháng, năm](../design/screens/03.03_MonthYearSheet.png)
<!-- /auto -->

<!-- auto:nav 3.3 -->
- Loại: lớp phủ (Sheet / Dialog, không phải destination); khung 360×800 dp.
- Vào từ: 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ.
- Đi tới:
  - tap "Xong" → 3.1 Lịch tháng
  - tap "Về tháng này" → 3.1 Lịch tháng
<!-- /auto -->

`AppSheet` của `CalendarScreen` (`showMonthYearPicker`), che cả thanh tab. Tiêu đề "Chọn tháng, năm" và nút chữ "Xong" cùng hàng; `AppDateWheel` hai cột: tháng ("Tháng 1" … "Tháng 12"), năm (1900 … 2100), 5 hàng thấy được, hàng giữa đậm; dòng phụ "Tháng 12/2026 ứng với tháng 10 và 11 âm lịch, năm Bính Ngọ." đổi khi bánh xe dừng; nút chữ "Về tháng này" (icon `calendar-check`) giữa đáy. Mở sheet thì bánh xe ở tháng đang xem.

| Tương tác | Việc làm | Phản hồi |
|---|---|---|
| Cuộn bánh xe | Đổi tháng / năm đang chọn | `haptic.tick` mỗi nấc (tối đa 1 lần / 40 ms) |
| "Xong" | Đóng sheet, lưới sang tháng đã chọn | |
| "Về tháng này" | Bánh xe về tháng hiện tại | |
| Vuốt xuống / chạm lớp tối / Back | Đóng, không đổi | |

<!-- auto:layout 3.3 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - "Lịch" · `HeadlineLarge` · `Text/Primary`
  - **Button/Text** `197,32 · 63×48` · → 3.1 Lịch tháng
    - "Hôm nay" · `BodyMediumBold` · `Primary/Main`
  - **IconButton** `260,32 · 48×48` · nhãn "Ngày lễ trong năm", bo 24, → 3.7 Ngày lễ trong năm
    - icon `hd-festival` 24 dp
  - **IconButton** `308,32 · 48×48` · nhãn "Đổi ngày âm dương", bo 24, → 3.4 Đổi ngày dương → âm
    - icon `hd-convert` 24 dp
- **GlassTabs** `12,86 · 336×50` · bo 20
  - "Lịch tháng" · `BodyLargeBold` · `Primary/Deep`
  - **Link** "Ngày giỗ & sự kiện" `183,91 · 160×40` · → 4.1 Ngày giỗ và sự kiện
    - "Ngày giỗ & sự kiện" · `BodyLargeMedium` · `Text/Muted`
- **Link** "12 Tháng Mười Hai năm 2026" `29,155 · 206×50` · nhãn "Chọn tháng năm", → 3.3 Chọn tháng, năm
  - "12" · `Number60` · `Primary/Deep`
  - "Tháng Mười Hai" · `TitleLarge` · `Text/Primary`
  - "năm 2026" · `BodySmallSemiBold` · `Text/Muted`
    - icon `caret-down` 16 dp
- **Button** `245,156 · 40×48` · nhãn "Tháng trước"
  - icon `caret-left` 22 dp
- **Button** `295,156 · 40×48` · nhãn "Tháng sau"
  - icon `caret-right` 22 dp
- "Tháng 10 và 11 âm lịch, năm Bính Ngọ" · `LabelLarge` · `Text/Muted`
- "T2" · `LabelLargeBold` · `Text/Muted`
- "T3" · `LabelLargeBold` · `Text/Muted`
- "T4" · `LabelLargeBold` · `Text/Muted`
- "T5" · `LabelLargeBold` · `Text/Muted`
- "T6" · `LabelLargeBold` · `Text/Muted`
- "T7" · `LabelLargeBold` · `Text/Muted`
- "CN" · `LabelLargeBold` · `Accent/Red`
- "30" · `Number23` · `Text/Muted`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Primary`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Primary`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "4" · `Number23` · `Text/Primary`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "5" · `Number23` · `Text/Primary`
- "27" · `LabelMediumMedium` · `Text/Muted`
- "6" · `Number23` · `Accent/Red`
- "28" · `LabelMediumMedium` · `Text/Muted`
- "7" · `Number23` · `Text/Primary`
- "29" · `LabelMediumMedium` · `Text/Muted`
- "8" · `Number23` · `Primary/Deep`
- "30" · `LabelMediumMedium` · `Primary/Deep`
- "9" · `Number23` · `Text/Primary`
- "1/11" · `LabelMediumBold` · `Primary/Main`
- "10" · `Number23` · `Text/Primary`
- "2" · `LabelMediumMedium` · `Text/Muted`
- "11" · `Number23` · `Text/Primary`
- "3" · `LabelMediumMedium` · `Text/Muted`
- "12" · `Number23` · `Text/Primary`
- "4" · `LabelMediumMedium` · `Text/Muted`
- "13" · `Number23` · `Accent/Red`
- "5" · `LabelMediumMedium` · `Text/Muted`
- "14" · `Number23` · `Text/Primary`
- "6" · `LabelMediumMedium` · `Text/Muted`
- "15" · `Number23` · `Text/Primary`
- "7" · `LabelMediumMedium` · `Text/Muted`
- **Link** "16 8" `110,385 · 44×56` · nhãn "Ngày 16/12", bo 14, → 3.2 Lịch · ngày có giỗ
  - "16" · `Number23` · `Text/Primary`
  - "8" · `LabelMediumMedium` · `Text/Muted`
- "17" · `Number23` · `Text/Primary`
- "9" · `LabelMediumMedium` · `Text/Muted`
- "18" · `Number23` · `Text/Primary`
- "10" · `LabelMediumMedium` · `Text/Muted`
- "19" · `Number23` · `Text/Primary`
- "11" · `LabelMediumMedium` · `Text/Muted`
- "20" · `Number23` · `Accent/Red`
- "12" · `LabelMediumMedium` · `Text/Muted`
- "21" · `Number23` · `Text/Primary`
- "13" · `LabelMediumMedium` · `Text/Muted`
- "22" · `Number23` · `Text/Primary`
- "14" · `LabelMediumMedium` · `Text/Muted`
- "23" · `Number23` · `Text/Primary`
- "15" · `LabelMediumBold` · `Primary/Main`
- "24" · `Number23` · `Text/Primary`
- "16" · `LabelMediumMedium` · `Text/Muted`
- "25" · `Number23` · `Text/Primary`
- "17" · `LabelMediumMedium` · `Text/Muted`
- "26" · `Number23` · `Text/Primary`
- "18" · `LabelMediumMedium` · `Text/Muted`
- "27" · `Number23` · `Accent/Red`
- "19" · `LabelMediumMedium` · `Text/Muted`
- "28" · `Number23` · `Text/Primary`
- "20" · `LabelMediumMedium` · `Text/Muted`
- "29" · `Number23` · `Text/Primary`
- "21" · `LabelMediumMedium` · `Text/Muted`
- "30" · `Number23` · `Text/Primary`
- "22" · `LabelMediumMedium` · `Text/Muted`
- "31" · `Number23` · `Text/Primary`
- "23" · `LabelMediumMedium` · `Text/Muted`
- "1" · `Number23` · `Text/Muted`
- "24" · `LabelMediumMedium` · `Text/Muted`
- "2" · `Number23` · `Text/Muted`
- "25" · `LabelMediumMedium` · `Text/Muted`
- "3" · `Number23` · `Text/Muted`
- "26" · `LabelMediumMedium` · `Text/Muted`
- "Rằm" · `LabelLarge` · `Text/Muted`
- "Mùng 1" · `LabelLarge` · `Text/Muted`
- "Ngày lễ" · `LabelLarge` · `Text/Muted`
  - icon `hd-festival` 12 dp
- "Ngày giỗ" · `LabelLarge` · `Text/Muted`
- "Nghỉ lễ" · `LabelLarge` · `Text/Muted`
- **Stub** `12,652 · 336×90` · nhãn "30 tháng 10 âm · Bính Thìn", bo 16, → 2.5 Chi tiết ngày
  - "THỨ BA" · `LabelMediumBold` · `Primary/Main`
  - "8" · `Number44` · `Primary/Main`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "30 tháng 10 âm · Bính Thìn" · `BodyLargeBold` · `Text/Primary`
  - "Mai là mùng 1 tháng 11" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **Stub** `12,752 · 336×90` · nhãn "Giỗ bà nội · còn 8 ngày", bo 16, → 4.7 Trang ngày giỗ
  - "THỨ TƯ" · `LabelMediumBold` · `Accent/Red deep`
  - "16" · `Number44` · `Accent/Red`
  - "tháng 12" · `LabelMediumSemiBold` · `Text/Body`
  - "Giỗ bà nội · còn 8 ngày" · `BodyLargeBold` · `Text/Primary`
  - "8 tháng 11 âm · giỗ thường" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 20 dp
- **BottomNav/Lịch** `0,717 · 360×58`
  - **Link** "Hôm nay" `10,717 · 83×58` · nhãn "Hôm nay", → 2.1 Hôm nay
    - icon `hd-today` 26 dp
    - "Hôm nay" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Lịch" `96,717 · 85×58` · nhãn "Lịch", bo 18, → 3.1 Lịch tháng
    - icon `hd-calendar` 32 dp
    - "Lịch" · `LabelLargeBold` · `Primary/Deep`
  - **Link** "Lễ Việt" `184,717 · 83×58` · nhãn "Lễ Việt", → 5.1 Dịp lễ
    - icon `hd-rites` 26 dp
    - "Lễ Việt" · `LabelLargeMedium` · `Text/Muted`
  - **Link** "Tu tập" `267,717 · 83×58` · nhãn "Tu tập", → 7.1 Tu tập
    - icon `hd-practice` 26 dp
    - "Tu tập" · `LabelLargeMedium` · `Text/Muted`
- **Sheet** `0,370 · 360×430` · bo 28
  - "Chọn tháng, năm" · `HeadlineSmall` · `Text/Primary`
  - **Button/Text** `306,398 · 37×48` · → 3.1 Lịch tháng
    - "Xong" · `BodyMediumBold` · `Primary/Main`
  - **Wheel** `17,460 · 326×220`
    - "Tháng 10" · `BodySmallMedium` · `Text/Muted`
    - "Tháng 11" · `BodyLargeMedium` · `Text/Muted`
    - "Tháng 12" · `BodyXLargeBold` · `Text/Primary`
    - "2024" · `BodySmallMedium` · `Text/Muted`
    - "2025" · `BodyLargeMedium` · `Text/Muted`
    - "2026" · `BodyXLargeBold` · `Text/Primary`
    - "2027" · `BodyLargeMedium` · `Text/Muted`
    - "2028" · `BodySmallMedium` · `Text/Muted`
  - "Tháng 12/2026 ứng với tháng 10 và 11 âm lịch, năm Bính Ngọ." · `BodySmall` · `Text/Muted`
  - **Button/Text** `122,740 · 115×48` · → 3.1 Lịch tháng
    - icon `calendar-check` 18 dp
    - "Về tháng này" · `BodyMediumBold` · `Primary/Main`
<!-- /auto -->

<!-- auto:strings 3.3 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `month_year_sheet_lich` | Lịch |
| `month_year_sheet_hom_nay` | Hôm nay |
| `month_year_sheet_lich_thang` | Lịch tháng |
| `month_year_sheet_ngay_gio_su_kien` | Ngày giỗ & sự kiện |
| `month_year_sheet_thang_muoi_hai` | Tháng Mười Hai |
| `month_year_sheet_nam_n` | năm {n} (có dữ liệu) |
| `month_year_sheet_thang_n_va_n_am_lich_nam_binh_ngo` | Tháng {n} và {n} âm lịch, năm Bính Ngọ (có dữ liệu) |
| `month_year_sheet_t2` | T2 |
| `month_year_sheet_t3` | T3 |
| `month_year_sheet_t4` | T4 |
| `month_year_sheet_t5` | T5 |
| `month_year_sheet_t6` | T6 |
| `month_year_sheet_t7` | T7 |
| `month_year_sheet_cn` | CN |
| `month_year_sheet_ram` | Rằm |
| `month_year_sheet_mung_n` | Mùng {n} (có dữ liệu) |
| `month_year_sheet_ngay_le` | Ngày lễ |
| `month_year_sheet_ngay_gio` | Ngày giỗ |
| `month_year_sheet_nghi_le` | Nghỉ lễ |
| `month_year_sheet_thu_ba` | THỨ BA |
| `month_year_sheet_thang_n` | tháng {n} (có dữ liệu) |
| `month_year_sheet_n_thang_n_am_binh_thin` | {n} tháng {n} âm · Bính Thìn (có dữ liệu) |
| `month_year_sheet_mai_la_mung_n_thang_n` | Mai là mùng {n} tháng {n} (có dữ liệu) |
| `month_year_sheet_thu_tu` | THỨ TƯ |
| `month_year_sheet_gio_ba_noi_con_n_ngay` | Giỗ bà nội · còn {n} ngày (có dữ liệu) |
| `month_year_sheet_n_thang_n_am_gio_thuong` | {n} tháng {n} âm · giỗ thường (có dữ liệu) |
| `month_year_sheet_le_viet` | Lễ Việt |
| `month_year_sheet_tu_tap` | Tu tập |
| `month_year_sheet_chon_thang_nam` | Chọn tháng, năm |
| `month_year_sheet_xong` | Xong |
| `month_year_sheet_thang_n` | Tháng {n} (có dữ liệu) |
| `month_year_sheet_thang_n_n_ung_voi_thang_n_va_n_am` | Tháng {n}/{n} ứng với tháng {n} và {n} âm lịch, năm Bính Ngọ. (có dữ liệu) |
| `month_year_sheet_ve_thang_nay` | Về tháng này |
<!-- /auto -->

## Màn 3.4 Đổi ngày dương → âm (`DateConverterScreen`)

<!-- auto:image 3.4 -->
![3.4 Đổi ngày dương → âm](../design/screens/03.04_DateConverter.png)
<!-- /auto -->

<!-- auto:nav 3.4 -->
- Loại: màn (destination trong `AppDestination`); khung 360×860 dp, cuộn dọc.
- Vào từ: 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ, 3.5 Đổi ngày âm → dương, 3.6 Đổi ngày · ngày không có.
- Đi tới:
  - tap "Quay lại" → 3.1 Lịch tháng
  - tap "Âm → Dương" → 3.5 Đổi ngày âm → dương
  - tap "Tạo ngày giỗ vào ngày này" → 4.4 Thêm ngày giỗ
  - tap "Tạo sự kiện" → 4.8 Thêm sự kiện
<!-- /auto -->

**Mục đích.** Tra ngày âm của một ngày dương và ngược lại; tạo ngày giỗ / sự kiện từ kết quả (F02).

**Bố cục (tự trích)**

<!-- auto:layout 3.4 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 3.1 Lịch tháng
    - icon `caret-left` 24 dp
  - "Đổi ngày âm dương" · `HeadlineSmall` · `Text/Primary`
- **GlassTabs** `16,90 · 328×50` · bo 20
  - "Dương → Âm" · `BodyLargeBold` · `Primary/Deep`
  - **Link** "Âm → Dương" `183,95 · 156×40` · → 3.5 Đổi ngày âm → dương
    - "Âm → Dương" · `BodyLargeMedium` · `Text/Muted`
- **Glass** `16,148 · 328×274` · bo 20
  - "NGÀY DƯƠNG LỊCH" · `LabelMediumBold` · `Gold/Text`
  - **Wheel** `31,187 · 298×220`
    - "14" · `BodySmallMedium` · `Text/Muted`
    - "15" · `BodyLargeMedium` · `Text/Muted`
    - "16" · `BodyXLargeBold` · `Text/Primary`
    - "17" · `BodyLargeMedium` · `Text/Muted`
    - "18" · `BodySmallMedium` · `Text/Muted`
    - "Tháng 10" · `BodySmallMedium` · `Text/Muted`
    - "Tháng 11" · `BodyLargeMedium` · `Text/Muted`
    - "Tháng 12" · `BodyXLargeBold` · `Text/Primary`
    - "2024" · `BodySmallMedium` · `Text/Muted`
    - "2025" · `BodyLargeMedium` · `Text/Muted`
    - "2026" · `BodyXLargeBold` · `Text/Primary`
    - "2027" · `BodyLargeMedium` · `Text/Muted`
    - "2028" · `BodySmallMedium` · `Text/Muted`
- **Glass** `16,452 · 328×171` · bo 20
  - "ÂM LỊCH" · `LabelMediumBold` · `Gold/Text`
  - "8 tháng 11" · `DisplayMedium` · `Accent/Red deep`
  - "năm Bính Ngọ · Thứ Tư" · `BodyLargeSemiBold` · `Text/Body`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Giáp Tý" · `BodyLargeBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Canh Tý" · `BodyLargeBold` · `Text/Primary`
- **Button/Primary** `16,710 · 328×54` · bo 16, → 4.4 Thêm ngày giỗ
  - icon `hd-portrait` 22 dp
  - "Tạo ngày giỗ vào ngày này" · `BodyLargeBold` · `Ink/On primary`
- **Button/Secondary** `16,774 · 328×54` · bo 16, → 4.8 Thêm sự kiện
  - icon `calendar-plus` 22 dp
  - "Tạo sự kiện" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy, cuộn dọc (khung 860 ở bản vẽ); thanh trên ghim. `AppSegmentedTabs` "Dương → Âm / Âm → Dương"; thẻ nhập: nhãn "NGÀY DƯƠNG LỊCH", `AppDateWheel` ba cột ngày (1–31) / tháng ("Tháng 1" … "Tháng 12") / năm (1900–2100); thẻ kết quả: "ÂM LỊCH", ngày âm (`lunarDateText`, "8 tháng 11", thêm "nhuận" khi là tháng nhuận), dòng "năm Bính Ngọ · Thứ Tư", hai ô can chi NGÀY / THÁNG (năm đã nằm trong dòng trên); hai nút cuối nội dung, không ghim: "Tạo ngày giỗ vào ngày này" (`AppPrimaryButton`, icon `hd-portrait`), "Tạo sự kiện" (`AppSecondaryButton`, icon `calendar-plus`). Kiểu chữ, màu theo khối tự trích.

**Trạng thái**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Mở màn | Hướng `direction` (mặc định Dương → Âm), bánh xe ở hôm nay (bản vẽ đặt 16/12/2026 làm mẫu) |
| Đang cuộn | Bánh xe chưa dừng | Kết quả giữ giá trị cũ; tính lại khi bánh xe dừng 120 ms (motion-spec mục 10) |
| Ngày dương không có (vd 31/2) | Cột ngày vượt số ngày của tháng | Bánh xe tự về ngày cuối tháng (không báo lỗi) |
| Âm → Dương | Màn 3.5 | |
| Ngày âm không tồn tại | Màn 3.6 | |

**Dữ liệu.** `ConvertSolarToLunarUseCase(date)` → `LunarDate` + can chi ngày, tháng, năm + thứ.

**Tương tác**

| Phần tử | Việc làm | Phản hồi |
|---|---|---|
| Nút chuyển hướng | Đổi hướng, giữ cùng một ngày: bánh xe mới đặt ở ngày kết quả hiện tại | Kính chọn trượt; kết quả mờ chéo (`motion.quick`), `haptic.toggle` |
| "Tạo ngày giỗ vào ngày này" | `navigateTo(DeceasedFormDestination(lunarDay, lunarMonth, lunarYear, isLeapMonth))` với ngày âm của kết quả | Đẩy màn |
| "Tạo sự kiện" | `navigateTo(EventFormDestination(dateIso = ngày dương))` | Đẩy màn |
| ‹ / back | Về màn trước | |

<!-- auto:actions 3.4 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 3.1 Lịch tháng |
| Âm → Dương | Link | 156×40 (mở rộng vùng chạm lên 48) | → 3.5 Đổi ngày âm → dương |
| Tạo ngày giỗ vào ngày này | Button/Primary | 328×54 | → 4.4 Thêm ngày giỗ |
| Tạo sự kiện | Button/Secondary | 328×54 | → 4.8 Thêm sự kiện |
<!-- /auto -->

**Đo lường.** `date_convert` (`direction`): gửi khi người dùng đổi ngày và kết quả hiện, không gửi lúc mở màn, tối đa một lần cho mỗi hướng trong một lần mở màn (quyết định 11).

<!-- auto:strings 3.4 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `date_converter_doi_ngay_am_duong` | Đổi ngày âm dương |
| `date_converter_duong_am` | Dương → Âm |
| `date_converter_am_duong` | Âm → Dương |
| `date_converter_ngay_duong_lich` | NGÀY DƯƠNG LỊCH |
| `date_converter_thang_n` | Tháng {n} (có dữ liệu) |
| `date_converter_am_lich` | ÂM LỊCH |
| `date_converter_n_thang_n` | {n} tháng {n} (có dữ liệu) |
| `date_converter_nam_binh_ngo_thu_tu` | năm Bính Ngọ · Thứ Tư |
| `date_converter_ngay` | NGÀY |
| `date_converter_giap_ty` | Giáp Tý |
| `date_converter_thang` | THÁNG |
| `date_converter_canh_ty` | Canh Tý |
| `date_converter_tao_ngay_gio_vao_ngay_nay` | Tạo ngày giỗ vào ngày này |
| `date_converter_tao_su_kien` | Tạo sự kiện |
<!-- /auto -->

<!-- auto:a11y 3.4 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Âm → Dương (nút); Tạo ngày giỗ vào ngày này (nút); Tạo sự kiện (nút).
- "Âm → Dương" 156×40 dp: mở rộng vùng chạm tối thiểu 48 dp (Android) / 44 pt (iOS), giữ nguyên hình.
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Màn 3.5 Đổi ngày âm → dương

<!-- auto:image 3.5 -->
![3.5 Đổi ngày âm → dương](../design/screens/03.05_DateConverterLunar.png)
<!-- /auto -->

<!-- auto:nav 3.5 -->
- Loại: màn (destination trong `AppDestination`); khung 360×860 dp, cuộn dọc.
- Vào từ: 3.4 Đổi ngày dương → âm, 3.6 Đổi ngày · ngày không có.
- Đi tới:
  - auto "Chọn ngày không có trong tháng" → 3.6 Đổi ngày · ngày không có
  - tap "Quay lại" → 3.1 Lịch tháng
  - tap "Dương → Âm" → 3.4 Đổi ngày dương → âm
  - tap "Tạo ngày giỗ vào ngày này" → 4.4 Thêm ngày giỗ
  - tap "Tạo sự kiện" → 4.8 Thêm sự kiện
<!-- /auto -->

Cùng `DateConverterScreen`, hướng Âm → Dương. Khác 3.4:

- Thẻ nhập: nhãn "NGÀY ÂM LỊCH"; bánh xe ba cột: ngày âm 1–30, tháng ("tháng Giêng", "tháng 2" … "tháng Chạp"), năm âm ghi can chi + năm ("Đinh Mùi 2027"), 1900–2100.
- Hàng "Tháng nhuận" (`AppSwitchRow`): bật được chỉ khi năm đó nhuận đúng tháng đang chọn; không bật được thì công tắc mờ 0,45 (thành phần đang tắt), dòng giải thích luôn rõ chữ ("Năm Đinh Mùi không có tháng nhuận" / "Năm Ất Tỵ nhuận tháng 6"); đổi tháng hay năm mà mất điều kiện thì công tắc tự tắt.
- Kết quả "DƯƠNG LỊCH": "20 tháng 2, 2027", dòng "Thứ Bảy · rằm tháng Giêng" (thứ · `lunarDayName` + `lunarMonthName`), can chi NGÀY / THÁNG.
- "Tạo sự kiện" điền sẵn ngày dương của kết quả; "Tạo ngày giỗ vào ngày này" điền sẵn ngày âm đang chọn (cả cờ nhuận).

<!-- auto:layout 3.5 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 3.1 Lịch tháng
    - icon `caret-left` 24 dp
  - "Đổi ngày âm dương" · `HeadlineSmall` · `Text/Primary`
- **GlassTabs** `16,90 · 328×50` · bo 20
  - **Link** "Dương → Âm" `21,95 · 156×40` · → 3.4 Đổi ngày dương → âm
    - "Dương → Âm" · `BodyLargeMedium` · `Text/Muted`
  - "Âm → Dương" · `BodyLargeBold` · `Primary/Deep`
- **Glass** `16,148 · 328×355` · bo 20
  - "NGÀY ÂM LỊCH" · `LabelMediumBold` · `Gold/Text`
  - **Wheel** `31,187 · 298×220`
    - "13" · `BodySmallMedium` · `Text/Muted`
    - "14" · `BodyLargeMedium` · `Text/Muted`
    - "15" · `BodyXLargeBold` · `Text/Primary`
    - "16" · `BodyLargeMedium` · `Text/Muted`
    - "17" · `BodySmallMedium` · `Text/Muted`
    - "tháng Giêng" · `BodyXLargeBold` · `Text/Primary`
    - "tháng 2" · `BodyLargeMedium` · `Text/Muted`
    - "tháng 3" · `BodySmallMedium` · `Text/Muted`
    - "Ất Tỵ 2025" · `BodySmallMedium` · `Text/Muted`
    - "Bính Ngọ 2026" · `BodyLargeMedium` · `Text/Muted`
    - "Đinh Mùi 2027" · `BodyXLargeBold` · `Text/Primary`
    - "Mậu Thân 2028" · `BodyLargeMedium` · `Text/Muted`
    - "Kỷ Dậu 2029" · `BodySmallMedium` · `Text/Muted`
  - "Tháng nhuận" · `BodyLargeSemiBold` · `Text/Muted`
  - "Năm Đinh Mùi không có tháng nhuận" · `BodySmall` · `Text/Muted`
  - **Switch/Off** `277,442 · 52×32` · nhãn "Tháng nhuận", tắt, bo 16
- **Glass** `16,524 · 328×168` · bo 20
  - "DƯƠNG LỊCH" · `LabelMediumBold` · `Gold/Text`
  - "20 tháng 2, 2027" · `DisplayMedium` · `Primary/Deep`
  - "Thứ Bảy · rằm tháng Giêng" · `BodyLargeSemiBold` · `Text/Body`
  - "NGÀY" · `LabelMediumBold` · `Gold/Text`
  - "Canh Ngọ" · `BodyLargeBold` · `Text/Primary`
  - "THÁNG" · `LabelMediumBold` · `Gold/Text`
  - "Nhâm Dần" · `BodyLargeBold` · `Text/Primary`
- **Button/Primary** `16,710 · 328×54` · bo 16, → 4.4 Thêm ngày giỗ
  - icon `hd-portrait` 22 dp
  - "Tạo ngày giỗ vào ngày này" · `BodyLargeBold` · `Ink/On primary`
- **Button/Secondary** `16,774 · 328×54` · bo 16, → 4.8 Thêm sự kiện
  - icon `calendar-plus` 22 dp
  - "Tạo sự kiện" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

<!-- auto:strings 3.5 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `date_converter_lunar_doi_ngay_am_duong` | Đổi ngày âm dương |
| `date_converter_lunar_duong_am` | Dương → Âm |
| `date_converter_lunar_am_duong` | Âm → Dương |
| `date_converter_lunar_ngay_am_lich` | NGÀY ÂM LỊCH |
| `date_converter_lunar_thang_gieng` | tháng Giêng |
| `date_converter_lunar_thang_n` | tháng {n} (có dữ liệu) |
| `date_converter_lunar_at_ty_n` | Ất Tỵ {n} (có dữ liệu) |
| `date_converter_lunar_binh_ngo_n` | Bính Ngọ {n} (có dữ liệu) |
| `date_converter_lunar_dinh_mui_n` | Đinh Mùi {n} (có dữ liệu) |
| `date_converter_lunar_mau_than_n` | Mậu Thân {n} (có dữ liệu) |
| `date_converter_lunar_ky_dau_n` | Kỷ Dậu {n} (có dữ liệu) |
| `date_converter_lunar_thang_nhuan` | Tháng nhuận |
| `date_converter_lunar_nam_dinh_mui_khong_co_thang_nhuan` | Năm Đinh Mùi không có tháng nhuận |
| `date_converter_lunar_duong_lich` | DƯƠNG LỊCH |
| `date_converter_lunar_n_thang_n_n` | {n} tháng {n}, {n} (có dữ liệu) |
| `date_converter_lunar_thu_bay_ram_thang_gieng` | Thứ Bảy · rằm tháng Giêng |
| `date_converter_lunar_ngay` | NGÀY |
| `date_converter_lunar_canh_ngo` | Canh Ngọ |
| `date_converter_lunar_thang` | THÁNG |
| `date_converter_lunar_nham_dan` | Nhâm Dần |
| `date_converter_lunar_tao_ngay_gio_vao_ngay_nay` | Tạo ngày giỗ vào ngày này |
| `date_converter_lunar_tao_su_kien` | Tạo sự kiện |
<!-- /auto -->

## Màn 3.6 Đổi ngày · ngày không tồn tại

<!-- auto:image 3.6 -->
![3.6 Đổi ngày · ngày không có](../design/screens/03.06_DateConverterError.png)
<!-- /auto -->

<!-- auto:nav 3.6 -->
- Loại: màn (destination trong `AppDestination`); khung 360×860 dp, cuộn dọc.
- Vào từ: 3.5 Đổi ngày âm → dương.
- Đi tới:
  - tap "Quay lại" → 3.1 Lịch tháng
  - tap "Dương → Âm" → 3.4 Đổi ngày dương → âm
  - tap "Chọn 29 tháng Chạp" → 3.5 Đổi ngày âm → dương
<!-- /auto -->

Cùng `DateConverterScreen`, `ConvertLunarToSolarUseCase` trả lỗi (shared-data mục 2).

| Lỗi | Hiển thị | Lối sửa |
|---|---|---|
| `DateNotExisting(monthLength = 29)` | Chữ hàng giữa cột ngày màu `Status/Danger`; thẻ lỗi nhuộm đỏ thay chỗ thẻ kết quả: "Tháng Chạp năm Bính Ngọ chỉ có 29 ngày" (tháng khác: "Tháng 10 năm Bính Ngọ chỉ có 29 ngày"); riêng tháng Chạp thêm câu "Năm nay không có ngày 30 Tết. Giao thừa là đêm 29 tháng Chạp, tức Thứ Sáu 5/2/2027." (thứ, ngày dương tính từ ngày 29) | Nút chữ "Chọn 29 tháng Chạp" (`AppTextButton`; tháng khác: "Chọn 29 tháng 10") đặt bánh xe về ngày 29, lỗi mất, về 3.5 |
| `LeapMonthNotInYear` | Không xảy ra vì công tắc nhuận bị khoá (3.5); nếu nhận từ tham số điều hướng thì báo "Năm … không có tháng … nhuận" | Tắt công tắc nhuận |

- Hai nút tạo ở trạng thái tắt (đục 0,4, không nhận chạm; WCAG miễn cho thành phần đang tắt).
- Thẻ lỗi trôi xuống 8 dp, mờ dần vào (200 ms), `haptic.reject` một lần; không lắc ô (motion-spec mục 8).

<!-- auto:layout 3.6 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 3.1 Lịch tháng
    - icon `caret-left` 24 dp
  - "Đổi ngày âm dương" · `HeadlineSmall` · `Text/Primary`
- **GlassTabs** `16,90 · 328×50` · bo 20
  - **Link** "Dương → Âm" `21,95 · 156×40` · → 3.4 Đổi ngày dương → âm
    - "Dương → Âm" · `BodyLargeMedium` · `Text/Muted`
  - "Âm → Dương" · `BodyLargeBold` · `Primary/Deep`
- **Glass** `16,148 · 328×336` · bo 20
  - "NGÀY ÂM LỊCH" · `LabelMediumBold` · `Gold/Text`
  - **Wheel** `31,187 · 298×220`
    - "28" · `BodySmallMedium` · `Text/Muted`
    - "29" · `BodyLargeMedium` · `Text/Muted`
    - "30" · `BodyXLargeBold` · `Status/Danger`
    - "tháng 10" · `BodySmallMedium` · `Text/Muted`
    - "tháng 11" · `BodyLargeMedium` · `Text/Muted`
    - "tháng Chạp" · `BodyXLargeBold` · `Text/Primary`
    - "Giáp Thìn 2024" · `BodySmallMedium` · `Text/Muted`
    - "Ất Tỵ 2025" · `BodyLargeMedium` · `Text/Muted`
    - "Bính Ngọ 2026" · `BodyXLargeBold` · `Text/Primary`
    - "Đinh Mùi 2027" · `BodyLargeMedium` · `Text/Muted`
    - "Mậu Thân 2028" · `BodySmallMedium` · `Text/Muted`
  - "Tháng nhuận" · `BodyLargeSemiBold` · `Text/Muted`
  - "Năm Bính Ngọ không có tháng nhuận" · `BodySmall` · `Text/Muted`
  - **Switch/Off** `277,433 · 52×32` · nhãn "Tháng nhuận", tắt, bo 16
- **Glass** `16,524 · 328×201` · bo 20
  - icon `info` 24 dp
  - "Tháng Chạp năm Bính Ngọ chỉ có 29 ngày" · `BodyLargeBold` · `Accent/Red deep`
  - "Năm nay không có ngày 30 Tết. Giao thừa là đêm 29 tháng Chạp, t…" · `BodyMedium` · `Text/Body`
  - **Button/Text** `33,660 · 166×48` · → 3.5 Đổi ngày âm → dương
    - "Chọn 29 tháng Chạp" · `BodyMediumBold` · `Primary/Main`
    - icon `caret-right` 18 dp
- **Button/Primary** `16,710 · 328×54` · bo 16
  - icon `hd-portrait` 22 dp
  - "Tạo ngày giỗ vào ngày này" · `BodyLargeBold` · `Ink/On primary`
- **Button/Secondary** `16,774 · 328×54` · bo 16
  - icon `calendar-plus` 22 dp
  - "Tạo sự kiện" · `BodyLargeBold` · `Primary/Deep`
<!-- /auto -->

<!-- auto:strings 3.6 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `date_converter_error_doi_ngay_am_duong` | Đổi ngày âm dương |
| `date_converter_error_duong_am` | Dương → Âm |
| `date_converter_error_am_duong` | Âm → Dương |
| `date_converter_error_ngay_am_lich` | NGÀY ÂM LỊCH |
| `date_converter_error_thang_n` | tháng {n} (có dữ liệu) |
| `date_converter_error_thang_chap` | tháng Chạp |
| `date_converter_error_giap_thin_n` | Giáp Thìn {n} (có dữ liệu) |
| `date_converter_error_at_ty_n` | Ất Tỵ {n} (có dữ liệu) |
| `date_converter_error_binh_ngo_n` | Bính Ngọ {n} (có dữ liệu) |
| `date_converter_error_dinh_mui_n` | Đinh Mùi {n} (có dữ liệu) |
| `date_converter_error_mau_than_n` | Mậu Thân {n} (có dữ liệu) |
| `date_converter_error_thang_nhuan` | Tháng nhuận |
| `date_converter_error_nam_binh_ngo_khong_co_thang_nhuan` | Năm Bính Ngọ không có tháng nhuận |
| `date_converter_error_thang_chap_nam_binh_ngo_chi_co_n_n` | Tháng Chạp năm Bính Ngọ chỉ có {n} ngày (có dữ liệu) |
| `date_converter_error_nam_nay_khong_co_ngay_n_tet_giao_t` | Năm nay không có ngày {n} Tết. Giao thừa là đêm {n} tháng Chạp, tức Thứ Sáu {n}/{n}/{n}. (có dữ liệu) |
| `date_converter_error_chon_n_thang_chap` | Chọn {n} tháng Chạp (có dữ liệu) |
| `date_converter_error_tao_ngay_gio_vao_ngay_nay` | Tạo ngày giỗ vào ngày này |
| `date_converter_error_tao_su_kien` | Tạo sự kiện |
<!-- /auto -->

## Màn 3.7 Ngày lễ (`HolidaysScreen`)

<!-- auto:image 3.7 -->
![3.7 Ngày lễ trong năm](../design/screens/03.07_Holidays.png)
<!-- /auto -->

<!-- auto:nav 3.7 -->
- Loại: màn (destination trong `AppDestination`); khung 360×1720 dp, cuộn dọc.
- Vào từ: 3.1 Lịch tháng, 3.2 Lịch · ngày có giỗ.
- Đi tới:
  - tap "Quay lại" → 3.1 Lịch tháng
  - tap "Tết ông Công ông Táo" → 5.2 Trang dịp lễ
  - tap "Tết Nguyên Đán" → 5.2 Trang dịp lễ
  - tap "Tết Nguyên Tiêu" → 5.2 Trang dịp lễ
  - tap "Thanh minh, tảo mộ" → 5.2 Trang dịp lễ
  - tap "Tết Hàn Thực" → 5.2 Trang dịp lễ
  - tap "Giỗ Tổ Hùng Vương" → 5.2 Trang dịp lễ
  - tap "Lễ Phật Đản" → 5.2 Trang dịp lễ
  - tap "Tết Đoan Ngọ" → 5.2 Trang dịp lễ
  - tap "Lễ Vu Lan" → 5.2 Trang dịp lễ
  - tap "Tết Trung Thu" → 5.2 Trang dịp lễ
  - tap "Tết Hạ Nguyên" → 5.2 Trang dịp lễ
<!-- /auto -->

**Mục đích.** Ngày lễ truyền thống và ngày nghỉ lễ trong 12 tháng tới (F02; quyết định "Ngày lễ (3.7)" trong user-flow).

**Bố cục (tự trích)**

<!-- auto:layout 3.7 -->
- "6:30" · `LabelLargeSemiBold` · `Text/Primary`
- **TopBar** `0,28 · 360×56`
  - **IconButton** `4,32 · 48×48` · nhãn "Quay lại", bo 24, → 3.1 Lịch tháng
    - icon `caret-left` 24 dp
  - "Ngày lễ" · `HeadlineSmall` · `Text/Primary`
- icon `info` 18 dp
- "Ngày nghỉ theo Bộ luật Lao động; lịch nghỉ Tết cụ thể theo thôn…" · `BodySmall` · `Text/Muted`
- "Sắp tới" · `TitleLarge` · `Text/Primary`
- "THÁNG 1 · 2027" · `LabelMediumBold` · `Gold/Text`
- "T6" · `LabelSmallBold` · `Text/Muted`
- "1" · `Number26` · `Primary/Deep`
- "Tết Dương lịch" · `BodyLargeBold` · `Text/Primary`
- "còn 24 ngày" · `BodySmall` · `Text/Muted`
- **Badge** "Nghỉ lễ" `265,244 · 64×26` · bo 10
- **Link** "T7 30 Tết ông Công ông Táo 23 tháng Chạp âm · còn 53 ngày" `31,290 · 298×64` · nhãn "Tết ông Công ông Táo", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "30" · `Number26` · `Primary/Deep`
  - "Tết ông Công ông Táo" · `BodyLargeBold` · `Text/Primary`
  - "23 tháng Chạp âm · còn 53 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 2 · 2027" · `LabelMediumBold` · `Gold/Text`
- **Link** "T7 6 Tết Nguyên Đán Mùng 1 tháng Giêng âm · Nghỉ 5 ngày · còn 6…" `31,396 · 298×99` · nhãn "Tết Nguyên Đán", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "6" · `Number26` · `Primary/Deep`
  - "Tết Nguyên Đán" · `BodyLargeBold` · `Text/Primary`
  - "Mùng 1 tháng Giêng âm · Nghỉ 5 ngày · còn 60 ngày" · `BodySmall` · `Text/Muted`
  - **Badge** "Nghỉ lễ" `235,432 · 64×26` · bo 10
  - icon `caret-right` 18 dp
- **Link** "T7 20 Tết Nguyên Tiêu 15 tháng Giêng âm · còn 74 ngày" `31,495 · 298×64` · nhãn "Tết Nguyên Tiêu", → 5.2 Trang dịp lễ
  - "T7" · `LabelSmallBold` · `Text/Muted`
  - "20" · `Number26` · `Primary/Deep`
  - "Tết Nguyên Tiêu" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng Giêng âm · còn 74 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 4 · 2027" · `LabelMediumBold` · `Gold/Text`
- **Link** "T2 5 Thanh minh, tảo mộ Tiết Thanh minh · còn 118 ngày" `31,601 · 298×65` · nhãn "Thanh minh, tảo mộ", → 5.2 Trang dịp lễ
  - "T2" · `LabelSmallBold` · `Text/Muted`
  - "5" · `Number26` · `Primary/Deep`
  - "Thanh minh, tảo mộ" · `BodyLargeBold` · `Text/Primary`
  - "Tiết Thanh minh · còn 118 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T6 9 Tết Hàn Thực 3 tháng 3 âm · còn 122 ngày" `31,666 · 298×65` · nhãn "Tết Hàn Thực", → 5.2 Trang dịp lễ
  - "T6" · `LabelSmallBold` · `Text/Muted`
  - "9" · `Number26` · `Primary/Deep`
  - "Tết Hàn Thực" · `BodyLargeBold` · `Text/Primary`
  - "3 tháng 3 âm · còn 122 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Link** "T6 16 Giỗ Tổ Hùng Vương 10 tháng 3 âm · còn 129 ngày Nghỉ lễ" `31,731 · 298×101` · nhãn "Giỗ Tổ Hùng Vương", → 5.2 Trang dịp lễ
  - "T6" · `LabelSmallBold` · `Text/Muted`
  - "16" · `Number26` · `Primary/Deep`
  - "Giỗ Tổ Hùng Vương" · `BodyLargeBold` · `Text/Primary`
  - "10 tháng 3 âm · còn 129 ngày" · `BodySmall` · `Text/Muted`
  - **Badge** "Nghỉ lễ" `235,768 · 64×26` · bo 10
  - icon `caret-right` 18 dp
- "T6" · `LabelSmallBold` · `Text/Muted`
- "30" · `Number26` · `Primary/Deep`
- "Ngày Chiến thắng" · `BodyLargeBold` · `Text/Primary`
- "còn 143 ngày" · `BodySmall` · `Text/Muted`
- **Badge** "Nghỉ lễ" `265,851 · 64×26` · bo 10
- "THÁNG 5 · 2027" · `LabelMediumBold` · `Gold/Text`
- "T7" · `LabelSmallBold` · `Text/Muted`
- "1" · `Number26` · `Primary/Deep`
- "Ngày Quốc tế Lao động" · `BodyLargeBold` · `Text/Primary`
- "còn 144 ngày" · `BodySmall` · `Text/Muted`
- **Badge** "Nghỉ lễ" `265,966 · 64×26` · bo 10
- **Link** "T5 20 Lễ Phật Đản 15 tháng 4 âm · còn 163 ngày" `31,1020 · 298×64` · nhãn "Lễ Phật Đản", → 5.2 Trang dịp lễ
  - "T5" · `LabelSmallBold` · `Text/Muted`
  - "20" · `Number26` · `Primary/Deep`
  - "Lễ Phật Đản" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng 4 âm · còn 163 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 6 · 2027" · `LabelMediumBold` · `Gold/Text`
- **Link** "T4 9 Tết Đoan Ngọ 5 tháng 5 âm · còn 183 ngày" `31,1126 · 298×64` · nhãn "Tết Đoan Ngọ", → 5.2 Trang dịp lễ
  - "T4" · `LabelSmallBold` · `Text/Muted`
  - "9" · `Number26` · `Primary/Deep`
  - "Tết Đoan Ngọ" · `BodyLargeBold` · `Text/Primary`
  - "5 tháng 5 âm · còn 183 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 8 · 2027" · `LabelMediumBold` · `Gold/Text`
- **Link** "T2 16 Lễ Vu Lan 15 tháng 7 âm · còn 251 ngày" `31,1232 · 298×64` · nhãn "Lễ Vu Lan", → 5.2 Trang dịp lễ
  - "T2" · `LabelSmallBold` · `Text/Muted`
  - "16" · `Number26` · `Primary/Deep`
  - "Lễ Vu Lan" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng 7 âm · còn 251 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 9 · 2027" · `LabelMediumBold` · `Gold/Text`
- "T5" · `LabelSmallBold` · `Text/Muted`
- "2" · `Number26` · `Primary/Deep`
- "Quốc khánh" · `BodyLargeBold` · `Text/Primary`
- "Nghỉ 2 ngày · còn 268 ngày" · `BodySmall` · `Text/Muted`
- **Badge** "Nghỉ lễ" `265,1365 · 64×26` · bo 10
- **Link** "T4 15 Tết Trung Thu 15 tháng 8 âm · còn 281 ngày" `31,1418 · 298×64` · nhãn "Tết Trung Thu", → 5.2 Trang dịp lễ
  - "T4" · `LabelSmallBold` · `Text/Muted`
  - "15" · `Number26` · `Primary/Deep`
  - "Tết Trung Thu" · `BodyLargeBold` · `Text/Primary`
  - "15 tháng 8 âm · còn 281 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- "THÁNG 11 · 2027" · `LabelMediumBold` · `Gold/Text`
- **Link** "CN 7 Tết Hạ Nguyên 10 tháng 10 âm · còn 334 ngày" `31,1524 · 298×64` · nhãn "Tết Hạ Nguyên", → 5.2 Trang dịp lễ
  - "CN" · `LabelSmallBold` · `Accent/Red`
  - "7" · `Number26` · `Primary/Deep`
  - "Tết Hạ Nguyên" · `BodyLargeBold` · `Text/Primary`
  - "10 tháng 10 âm · còn 334 ngày" · `BodySmall` · `Text/Muted`
  - icon `caret-right` 18 dp
- **Glass** `16,1605 · 328×52` · bo 20
  - **Fold** `31,1606 · 298×50`
    - "Đã qua trong năm 2026" · `BodyLargeBold` · `Text/Primary`
    - "11 ngày lễ, mờ đi trong danh sách" · `BodySmall` · `Text/Muted`
    - icon `caret-down` 20 dp
<!-- /auto -->

**Ghi chú bố cục.** Màn đẩy, cuộn dọc (`LazyColumn` vì danh sách theo dữ liệu 12 tháng; `key` là `"<id>_<yyyy-mm-dd>"` của ngày lễ, nhãn tháng là `"m-<yyyy-mm>"`; hai `contentType`: nhãn tháng, dòng ngày lễ; README quyết định 15; khung 1720 ở bản vẽ); thanh trên ghim. Dòng nguồn có icon `info`: "Ngày nghỉ theo Bộ luật Lao động; lịch nghỉ Tết cụ thể theo thông báo hằng năm. Cập nhật ngày 01/12/2026." (ngày lấy từ `holidays.json`); tiêu đề "Sắp tới"; nhóm theo tháng ("THÁNG 1 · 2027", `AppSectionLabel`), mỗi nhóm một khối `AppGlass`; mỗi dòng: tờ lịch nhỏ (thứ viết tắt "T6" từ `weekdayShort`, số ngày), tên dịp, dòng phụ, nhãn "Nghỉ lễ" (`AppBadge` nhuộm đỏ) khi là ngày nghỉ, mũi tên khi bấm được. Ngày của dịp lấy từ gói nội dung: Tết Hạ Nguyên là 15 tháng 10 âm, khác số "10 tháng 10 âm" trong bản vẽ (nguồn ở `plans/dip-le-noi-dung.md`).

| Loại dòng | Dòng phụ | Bấm |
|---|---|---|
| Dịp theo ngày âm | `lunarDateText` + " âm · còn 53 ngày"; có ngày nghỉ thì chèn "Nghỉ 5 ngày" ("Mùng 1 tháng Giêng âm · Nghỉ 5 ngày · còn 60 ngày") | → 5.2 |
| Dịp theo tiết khí | "Tiết Thanh minh · còn 118 ngày" | → 5.2 |
| Ngày nghỉ không phải dịp truyền thống (Tết Dương lịch, 30/4…) | "còn 24 ngày" | Không (không mũi tên) |

Cuối danh sách: `AppFoldRow` "Đã qua trong năm 2026" + "11 ngày lễ, mờ đi trong danh sách"; mở ra là các dòng đã qua cùng cấu trúc, tên và số ngày dùng `Text/Muted` (quyết định 10), dòng phụ "đã qua" thay "còn N ngày".

**Dữ liệu.** `GetHolidaysUseCase(today, months = 12)`: gộp dịp lễ truyền thống (`occasions.json`, ngày âm đổi ra dương) và ngày nghỉ (`holidays.json`); sắp theo ngày; dịp nghỉ nhiều ngày ghi số ngày nghỉ.

| Tương tác | Việc làm |
|---|---|
| Dòng dịp lễ truyền thống (`occasionId != null`) | `navigateTo(FestivalDestination(occasionId))` |
| Dòng ngày nghỉ không phải dịp truyền thống (vd 30/4) | Không bấm được (không có trang) |
| "Đã qua trong năm" | Mở / thu (`motion.base`) |

<!-- auto:actions 3.7 -->
| Phần tử | Component | Kích thước dp | Đích |
|---|---|---|---|
| Quay lại | IconButton | 48×48 | → 3.1 Lịch tháng |
| Tết ông Công ông Táo | Link | 298×64 | → 5.2 Trang dịp lễ |
| Tết Nguyên Đán | Link | 298×99 | → 5.2 Trang dịp lễ |
| Tết Nguyên Tiêu | Link | 298×64 | → 5.2 Trang dịp lễ |
| Thanh minh, tảo mộ | Link | 298×65 | → 5.2 Trang dịp lễ |
| Tết Hàn Thực | Link | 298×65 | → 5.2 Trang dịp lễ |
| Giỗ Tổ Hùng Vương | Link | 298×101 | → 5.2 Trang dịp lễ |
| Lễ Phật Đản | Link | 298×64 | → 5.2 Trang dịp lễ |
| Tết Đoan Ngọ | Link | 298×64 | → 5.2 Trang dịp lễ |
| Lễ Vu Lan | Link | 298×64 | → 5.2 Trang dịp lễ |
| Tết Trung Thu | Link | 298×64 | → 5.2 Trang dịp lễ |
| Tết Hạ Nguyên | Link | 298×64 | → 5.2 Trang dịp lễ |
| Đã qua trong năm 2026 | Fold | 298×50 | trong màn |
<!-- /auto -->

**Trạng thái.**

| Trạng thái | Khi nào | Hiển thị |
|---|---|---|
| Mặc định | Mở màn | Dòng từ hôm nay tới hết 12 tháng tới, nhóm theo tháng; "Đã qua trong năm" thu gọn |
| Năm sau chưa có dữ liệu nghỉ lễ | `holidays.json` chưa có năm đó | Dòng nguồn thêm "Ngày nghỉ năm 2027 sẽ cập nhật khi có thông báo"; dịp truyền thống vẫn hiện, không nhãn "Nghỉ lễ" |
| Gói nội dung vừa cập nhật | `CheckContentUpdateUseCase` tải bản mới khi mở app có mạng (PRD F02) | Lần mở 3.7 kế tiếp đọc dữ liệu mới, ngày "Cập nhật" đổi theo |
| Lỗi đọc gói nội dung | Hiếm | Trạng thái lỗi chung (README) |

<!-- auto:strings 3.7 -->
| Key | Chữ (tiếng Việt) |
|---|---|
| `holidays_ngay_le` | Ngày lễ |
| `holidays_ngay_nghi_theo_bo_luat_lao_dong_li` | Ngày nghỉ theo Bộ luật Lao động; lịch nghỉ Tết cụ thể theo thông báo hằng năm. Cập nhật ngày {n}/{n}/{n}. (có dữ liệu) |
| `holidays_sap_toi` | Sắp tới |
| `holidays_thang_n_n` | THÁNG {n} · {n} (có dữ liệu) |
| `holidays_t6` | T6 |
| `holidays_tet_duong_lich` | Tết Dương lịch |
| `holidays_con_n_ngay` | còn {n} ngày (có dữ liệu) |
| `holidays_t7` | T7 |
| `holidays_tet_ong_cong_ong_tao` | Tết ông Công ông Táo |
| `holidays_n_thang_chap_am_con_n_ngay` | {n} tháng Chạp âm · còn {n} ngày (có dữ liệu) |
| `holidays_tet_nguyen_dan` | Tết Nguyên Đán |
| `holidays_mung_n_thang_gieng_am_nghi_n_ngay` | Mùng {n} tháng Giêng âm · Nghỉ {n} ngày · còn {n} ngày (có dữ liệu) |
| `holidays_tet_nguyen_tieu` | Tết Nguyên Tiêu |
| `holidays_n_thang_gieng_am_con_n_ngay` | {n} tháng Giêng âm · còn {n} ngày (có dữ liệu) |
| `holidays_t2` | T2 |
| `holidays_thanh_minh_tao_mo` | Thanh minh, tảo mộ |
| `holidays_tiet_thanh_minh_con_n_ngay` | Tiết Thanh minh · còn {n} ngày (có dữ liệu) |
| `holidays_tet_han_thuc` | Tết Hàn Thực |
| `holidays_n_thang_n_am_con_n_ngay` | {n} tháng {n} âm · còn {n} ngày (có dữ liệu) |
| `holidays_gio_to_hung_vuong` | Giỗ Tổ Hùng Vương |
| `holidays_ngay_chien_thang` | Ngày Chiến thắng |
| `holidays_ngay_quoc_te_lao_dong` | Ngày Quốc tế Lao động |
| `holidays_t5` | T5 |
| `holidays_le_phat_dan` | Lễ Phật Đản |
| `holidays_t4` | T4 |
| `holidays_tet_doan_ngo` | Tết Đoan Ngọ |
| `holidays_le_vu_lan` | Lễ Vu Lan |
| `holidays_quoc_khanh` | Quốc khánh |
| `holidays_nghi_n_ngay_con_n_ngay` | Nghỉ {n} ngày · còn {n} ngày (có dữ liệu) |
| `holidays_tet_trung_thu` | Tết Trung Thu |
| `holidays_cn` | CN |
| `holidays_tet_ha_nguyen` | Tết Hạ Nguyên |
| `holidays_da_qua_trong_nam_n` | Đã qua trong năm {n} (có dữ liệu) |
| `holidays_n_ngay_le_mo_di_trong_danh_sach` | {n} ngày lễ, mờ đi trong danh sách (có dữ liệu) |
<!-- /auto -->

<!-- auto:a11y 3.7 -->
- Nhãn trình đọc màn hình: Quay lại (nút); Tết ông Công ông Táo (nút); Tết Nguyên Đán (nút); Tết Nguyên Tiêu (nút); Thanh minh, tảo mộ (nút); Tết Hàn Thực (nút); Giỗ Tổ Hùng Vương (nút); Lễ Phật Đản (nút); Tết Đoan Ngọ (nút); Lễ Vu Lan (nút); Tết Trung Thu (nút); Tết Hạ Nguyên (nút); Đã qua trong năm 2026 (nút).
- Tương phản: đạt WCAG AA ở bản sáng và tối (đo ngày 28/11/2026, `design/user-flow.md` mục "Độ tương phản").
<!-- /auto -->

## Quyết định của luồng

| # | Chỗ lệch / thiếu | Quyết định | Lý do |
|---|---|---|---|
| 1 | Ngày chọn không có việc thì dưới tóm tắt hiện gì | Thẻ giỗ / sự kiện gần nhất tính từ hôm nay (`kinds = {ANNIVERSARY, EVENT}`), trong cửa sổ của `ObserveUpcomingUseCase` | Bản vẽ 3.1 hiện giỗ 16/12 dù mùng 1 (9/12) gần hơn: mùng 1, rằm, dịp lễ đã có dấu trên lưới và trong dòng phụ, việc riêng của người dùng mới cần nhắc |
| 2 | Ngày dương không tồn tại khi đổi tháng (31/2) | Bánh xe tự về ngày cuối tháng, không báo lỗi | Lỗi chỉ dành cho ngày âm (F02) |
| 3 | Đổi tháng thì chọn ngày nào | Ngày 1 (hoặc hôm nay nếu là tháng hiện tại) | Luôn có tóm tắt |
| 4 | Ngày nghỉ không phải dịp truyền thống có mở trang không | Không | Không có trang nội dung cho ngày nghỉ hành chính (bản vẽ 3.7: dòng Tết Dương lịch không có mũi tên) |
| 5 | PRD F02 và user-flow 3.1 yêu cầu đánh dấu cả "ngày lễ" và có chú thích; bản vẽ chỉ có Rằm, Mùng 1, Ngày giỗ, Nghỉ lễ | Thêm dấu "Ngày lễ": cờ nhỏ `Primary/Main` góc trên trái ô (đối xứng cánh sen giỗ), cùng hình với icon Ngày lễ trên thanh trên; thêm mục chú thích, chú thích xuống hàng khi chật. Chỉ dịp không phải mùng 1 / rằm hằng tháng. **Vẽ lại 3.1, 3.2** (đã vẽ lại 28/11/2026) | PRD là nguồn yêu cầu; hình khác các dấu còn lại nên không chỉ dựa vào màu |
| 6 | Ô lưới rộng 44 dp (cột 44,6) dưới vùng chạm tối thiểu 48 × 48 dp của PRD NFR-04 | Cột 48 dp: lưới rộng 336, màn 3.1 / 3.2 lề ngang 12 dp; hình ô giữ 44 × 56 căn giữa cột. Áp cả lưới của sheet 2.4. **Vẽ lại 2.4, 3.1, 3.2** (đã vẽ lại 28/11/2026) | NFR-04; Android khuyên đặt kích thước đủ lớn để vùng chạm các phần tử không chồng nhau ([API defaults, Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility/api-defaults)) |
| 7 | Chạm ô ngoài tháng | Chuyển sang tháng đó và chọn ngày đó | Ô vẽ như ngày thật (có số âm), người dùng sẽ chạm vào |
| 8 | Dòng phụ của thẻ tóm tắt chỉ có hai mẫu trong bản vẽ | Chọn hôm nay: ngày mai là mùng 1 / rằm / dịp lễ thì "Mai là …", không thì "Tiết Đại tuyết"; ngày sau hôm nay: "Còn 8 ngày · tiết Đại tuyết"; ngày trước: "8 ngày trước · tiết Đại tuyết" | Theo đúng hai mẫu 3.1, 3.2; phần còn lại giữ cùng cấu trúc |
| 9 | Ô hôm nay khi không được chọn | Không có dấu riêng; nút "Hôm nay" luôn hiện | Bản vẽ 3.2 (ô 8/12 như ô thường) và cả hai bản vẽ đều có nút |
| 10 | 3.7 ghi dòng đã qua "mờ đi" | Đổi màu chữ sang `Text/Muted`, không giảm độ đục | Giảm độ đục làm chữ dưới mức tương phản AA (user-flow mục "Độ tương phản") |
| 11 | PRD có event `date_convert` nhưng không nói khi nào gửi; bánh xe dừng ở mỗi nấc sẽ gửi rất nhiều | Gửi khi người dùng đổi ngày và kết quả hiện, tối đa một lần cho mỗi hướng trong một lần mở màn | Đo được có dùng đổi ngày và theo chiều nào, không làm nhiễu số liệu |
