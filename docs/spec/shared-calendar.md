# Âm lịch, can chi, tiết khí, lịch vạn sự (package `calendar` của `core:domain`)

Viết lúc âm lịch còn là module `core:calendar`; từ 01/12/2026 là package `com.decoutkhanqindev.hoadang.core.domain.calendar` (ADR-001 trong `plans/architecture-review-2026-12-01.md`). Chỗ nào ghi "module này" hiểu là package này.

Tài liệu "sẵn sàng để code", chưa hiện thực. Bám rule [`.claude/rules/calendar.md`](../../.claude/rules/calendar.md), tech-design mục 9, PRD mục 11.3 và 9.4.

## 1. Phạm vi và ràng buộc

- Kotlin thuần, chỉ `commonMain`, phụ thuộc `core:common` và `kotlinx-datetime` (`LocalDate`, `LocalTime`). Không Compose, Koin, serialization.
- Thuật toán của Hồ Ngọc Đức, kinh tuyến 105° Đông, `timeZone = 7.0`. Không dùng lịch âm Trung Quốc của hệ điều hành (tính theo GMT+8).
- Can chi tính bằng công thức; tiết khí theo kinh độ Mặt Trời; không bảng cứng ngày.
- Lịch vạn sự (giờ hoàng đạo, ngày hoàng đạo / hắc đạo, trực, sao, việc nên / kiêng, tuổi xung) là **quy tắc dạng dữ liệu** từ gói nội dung; module này chỉ chạy quy tắc được đưa vào.
- Hàm công khai thuần, không trạng thái, an toàn khi gọi từ nhiều luồng. Bộ đệm theo tháng đặt ở `core:data` (`CalendarRepositoryImpl`, mục 6), không ở module này.

## 2. Kiểu dữ liệu

```kotlin
data class LunarDate(val day: Int, val month: Int, val year: Int, val isLeapMonth: Boolean)

enum class Can { GIAP, AT, BINH, DINH, MAU, KY, CANH, TAN, NHAM, QUY }
enum class Chi { RAT, OX, TIGER, CAT, DRAGON, SNAKE, HORSE, GOAT, MONKEY, ROOSTER, DOG, PIG }
data class CanChi(val can: Can, val chi: Chi)

enum class SolarTerm { XUAN_PHAN, THANH_MINH, COC_VU, LAP_HA, TIEU_MAN, MANG_CHUNG, HA_CHI, TIEU_THU, DAI_THU,
    LAP_THU, XU_THU, BACH_LO, THU_PHAN, HAN_LO, SUONG_GIANG, LAP_DONG, TIEU_TUYET, DAI_TUYET, DONG_CHI,
    TIEU_HAN, DAI_HAN, LAP_XUAN, VU_THUY, KINH_TRAP }

data class LunarMonth(val month: Int, val year: Int, val isLeapMonth: Boolean, val firstDay: LocalDate, val lengthDays: Int)

data class CalendarDay(
    val date: LocalDate,
    val lunar: LunarDate,
    val dayCanChi: CanChi,
    val monthCanChi: CanChi,
    val yearCanChi: CanChi,
    val solarTerm: SolarTerm,
)
```

- Thứ tự `Chi` bắt đầu từ Tý (chỉ số 0) như công thức can chi. Tên enum `Chi` dùng tên con giáp tiếng Anh (Mão là `CAT` theo con giáp Việt) vì Tý và Tỵ bỏ dấu đều thành "TY"; tên hiển thị tiếng Việt ở tầng presentation (chuỗi `Res.string`).
- `SolarTerm` xếp theo chỉ số thuật toán (0 = Xuân phân, kinh độ 0°), như bảng `TK` của bản tham chiếu `amlich.py`.

## 3. API

```kotlin
object LunarCalendar {
    fun toLunar(date: LocalDate): LunarDate
    fun toSolar(lunar: LunarDate): LocalDate?
    fun lunarYearMonths(lunarYear: Int): List<LunarMonth>
    fun leapMonthOf(lunarYear: Int): Int?
    fun dayOf(date: LocalDate): CalendarDay
    fun monthDays(year: Int, month: Int): List<CalendarDay>
    fun dayCanChi(date: LocalDate): CanChi
    fun monthCanChi(lunar: LunarDate): CanChi
    fun yearCanChi(lunarYear: Int): CanChi
    fun solarTermOf(date: LocalDate): SolarTerm
    fun solarTermStarts(year: Int): List<Pair<SolarTerm, LocalDate>>
    fun hourChi(time: LocalTime): Chi
}
```

| Hàm | Hợp đồng |
|---|---|
| `toLunar` | Ngày dương 1900-01-31 … 2100-12-31 → ngày âm. Ngoài khoảng: vẫn tính theo thuật toán, test chỉ bảo đảm trong khoảng |
| `toSolar` | `null` khi ngày âm không tồn tại: ngày 30 của tháng thiếu; `isLeapMonth = true` mà năm đó không nhuận đúng tháng ấy |
| `lunarYearMonths` | 12 hoặc 13 tháng của năm âm, theo thứ tự, mỗi tháng có ngày dương của mùng 1 và độ dài 29 / 30 |
| `leapMonthOf` | Tháng nhuận của năm âm, `null` nếu không nhuận |
| `monthDays` | Mọi ngày của tháng dương, tính trong một lượt (dùng chung các điểm sóc của tháng), cho lưới lịch 3.1 và widget tháng |
| `dayCanChi` | Can = (jd + 9) mod 10, Chi = (jd + 1) mod 12, `jd` là số ngày Julius của ngày dương |
| `monthCanChi` | Can = (năm âm × 12 + tháng âm + 3) mod 10, Chi = (tháng âm + 1) mod 12; tháng nhuận dùng can chi của tháng chính đứng trước |
| `yearCanChi` | Can = (năm âm + 6) mod 10, Chi = (năm âm + 8) mod 12 |
| `solarTermOf` | Tiết khí của ngày = vị trí Mặt Trời lúc 24:00 giờ Việt Nam của ngày đó: chỉ số = ⌊kinh độ Mặt Trời(jd + 1 − 0,5 − 7/24) / π × 12⌋ |
| `solarTermStarts` | 24 ngày bắt đầu tiết khí trong năm dương |
| `hourChi` | Giờ can chi: Tý 23:00–00:59, Sửu 01:00–02:59, …, Hợi 21:00–22:59 |

Hàm nội bộ (port từ bản tham chiếu `~/reskin/figma-reskin/x-spiritual/amlich.py`, cùng thuật toán của tác giả): `jdFromDate`, `newMoon(k)`, `sunLongitude(jdn)`, `lunarMonth11(year)`, `leapMonthOffset(a11)`. Hằng số đúng như thuật toán gốc (2415021.076998695, 29.530588853, …).

## 4. Lịch vạn sự (bộ chạy quy tắc)

```kotlin
data class AlmanacRules(
    val version: Int,
    val goodHoursByDayChi: Map<Chi, List<Chi>>,
    val firstDeityDayChiByMonthChi: Map<Chi, Chi> = emptyMap(),
    val deities: List<DayDeity> = emptyList(),
    val officers: List<DayOfficer> = emptyList(),
    val mansionStartDate: LocalDate? = null,
    val mansions: List<LunarMansion> = emptyList(),
    val clashingCansByDayCan: Map<Can, List<Can>> = emptyMap(),
)

data class AlmanacDay(
    val goodHours: List<Chi>,
    val deity: DayDeity? = null,
    val officer: DayOfficer? = null,
    val mansion: LunarMansion? = null,
    val clashingAges: List<CanChi> = emptyList(),
)

data class DayDeity(val name: String, val isAuspicious: Boolean)
data class DayOfficer(val name: String, val goodFor: List<String>, val avoidFor: List<String>)
data class LunarMansion(val name: String, val isGood: Boolean)

object Almanac {
    fun evaluate(day: CalendarDay, rules: AlmanacRules): AlmanacDay
}
```

- `AlmanacRules` do `core:content` đọc từ `almanac.json` trong gói nội dung, `core:data` đổi DTO sang model này (rule `data.md`: model JSON chỉ ở `core:content`). Quy tắc, nguồn và đối chiếu 100 ngày mẫu: `plans/quy-tac-gio-van-su.md` (Khang duyệt 22/12/2026).
- `goodHoursByDayChi`: 12 khoá, bảng truyền thống (Tý, Ngọ: Tý Sửu Mão Ngọ Thân Dậu; Sửu, Mùi: Dần Mão Tỵ Thân Tuất Hợi; Dần, Thân: Tý Sửu Thìn Tỵ Mùi Tuất; Mão, Dậu: Tý Dần Mão Ngọ Mùi Dậu; Thìn, Tuất: Dần Thìn Tỵ Thân Dậu Hợi; Tỵ, Hợi: Sửu Thìn Ngọ Mùi Tuất Hợi).
- Thần trực ngày (`deity`): `deities` là 12 thần theo thứ tự từ Thanh Long; thần của ngày = `deities[(chi ngày − firstDeityDayChiByMonthChi[chi tháng âm]) mod 12]`. Chi tháng lấy từ `monthCanChi` (tháng nhuận dùng tháng chính cùng số).
- Trực (`officer`): `officers` là 12 trực từ Kiến; trực của ngày = `officers[(chi ngày − chi tháng tiết khí) mod 12]`, chi tháng tiết khí suy từ `solarTerm` của ngày (Lập xuân, Vũ thủy là tháng Dần…), nên ngày giao tiết lặp trực hôm trước.
- Sao (`mansion`): Nhị thập bát tú, `mansions[(số ngày từ mansionStartDate) mod 28]`; `mansionStartDate` là một ngày sao Giác.
- Tuổi xung (`clashingAges`): chi xung chi ngày (cách 6), can lấy từ `clashingCansByDayCan[can ngày]` theo thứ tự của dữ liệu.
- Quy tắc thiếu hoặc sai độ dài (thần, trực khác 12; sao khác 28; thiếu khoá) thì trường đó `null` / rỗng, màn ẩn khối tương ứng (flow-02, màn 2.5). Bộ sao Ngọc Hạp chưa làm.

## 5. Định dạng hiển thị

- Ngày dương, số, ngày / tháng âm dạng số ("Thứ Ba, 8/12/2026", "30/10", "mùng 1 tháng 11", "tháng Giêng", "tháng Chạp") ở `core:common` (rule `compose-ui.md`: định dạng ngày / số ở `core:common`).
- Tên can chi, tiết khí, giờ và `lunarFull` ("năm Bính Ngọ", "Đại tuyết", "3–5 giờ") ở module này (`CalendarNames.kt`), vì cần `Can`, `Chi`, `SolarTerm`, `LunarDate` mà `core:common` không phụ thuộc được (README quyết định 20).
- Hợp đồng từng hàm: [`shared-common-ui.md`](shared-common-ui.md) mục 1.4.

## 6. Bộ đệm (ở `core:data`)

- `CalendarRepositoryImpl` giữ bộ đệm `monthDays` theo (năm, tháng), tối đa 24 tháng, bảo vệ bằng `Mutex`, chạy trên `Dispatchers.Default` qua `withContextCatching` (rule `coroutines.md`).
- Lưới lịch 3.1 gồm 4–6 tuần × 7 ô (theo bản vẽ, tháng 12/2026 là 5 tuần): gọi tối đa 3 tháng (tháng trước, tháng này, tháng sau) và lấy từ bộ đệm.

## 7. Kế hoạch test

Bắt buộc theo rule: so mọi ngày 1900–2100 với fixture.

| # | Lớp | Ca | Kỳ vọng |
|---|---|---|---|
| C1 | `Unit` | `toLunar` cho mọi ngày 1900-01-31 … 2100-12-31 | Khớp fixture, trừ 31 tháng lệch (bảng dưới) |
| C2 | `Unit` | `toSolar(toLunar(d)) == d` cho mọi ngày trong khoảng | Đúng 100% |
| C3 | `Unit` | `lunarYearMonths(y)` 1900–2100 | Số tháng (12 / 13), tháng nhuận, ngày mùng 1, độ dài khớp fixture, trừ 31 tháng lệch |
| C4 | `Unit` | Tết Việt Nam lệch Trung Quốc | 1985: 21/01/1985 (Ất Sửu); 2007: 17/02/2007 (Đinh Hợi) |
| C5 | `Unit` | Tết các năm gần | 2020-01-25, 2023-01-22, 2025-01-29, 2026-02-17, 2027-02-06, 2033-01-31, 2034-02-19 |
| C6 | `Unit` | Tháng nhuận | 2020 tháng 4 (mùng 1 là 23/05/2020); 2023 tháng 2 (22/03/2023); 2025 tháng 6 (25/07/2025); 2028 tháng 5 (23/06/2028); 2031 tháng 3 (21/04/2031); 2033 tháng 11 (22/12/2033); 2036 tháng 6 (23/07/2036) |
| C7 | `Unit` | Ngày âm không tồn tại | `toSolar(30/12/2026)` = `null` (tháng Chạp Bính Ngọ 29 ngày); `toSolar(1/4 nhuận/2026)` = `null` (2026 không nhuận tháng 4) |
| C8 | `Unit` | Ngày mẫu của bản vẽ | 08/12/2026: 30/10/2026, ngày Bính Thìn, tháng Kỷ Hợi, năm Bính Ngọ, tiết Đại tuyết; 09/12/2026 là mùng 1 tháng 11 |
| C9 | `Unit` | Tiết khí đổi đúng ngày | 21/12/2026 Đại tuyết, 22/12/2026 Đông chí; 03/02/2027 Đại hàn, 04/02/2027 Lập xuân |
| C10 | `Unit` | `solarTermStarts(y)` 1900–2100 | 24 tiết, đúng thứ tự, mỗi tiết cách tiết trước 14–16 ngày |
| C11 | `Unit` | Can chi năm | 1900 Canh Tý, 1984 Giáp Tý, 2026 Bính Ngọ, 2100 Canh Thân |
| C12 | `Unit` | `hourChi` biên giờ | 22:59 Hợi, 23:00 Tý, 00:59 Tý, 01:00 Sửu |
| C13 | `Unit` | `Almanac.evaluate` | 12 chi ngày ra đúng 6 giờ theo bảng; 08/12/2026 (Thìn) → Dần, Thìn, Tỵ, Thân, Dậu, Hợi. 40 ngày mẫu ở `plans/quy-tac-gio-van-su.md` mục 2.1 ra đúng thần, hoàng đạo / hắc đạo, trực, sao, tuổi xung |
| C14 | `Unit` | `Almanac.evaluate` khi quy tắc thiếu | Trả trống, không ném lỗi |
| C15 | `Unit` | `monthDays` | 28–31 phần tử, ngày liên tục, khớp `dayOf` từng ngày |
| C16 | `Unit` | Hiệu năng (đo, không chặn build) | `monthDays` 12 tháng liên tiếp dưới 50 ms trên JVM |

Fixture: tệp `commonTest/resources/lunar-months-1900-2100.csv`, mỗi dòng là một tháng âm (năm, tháng, nhuận, ngày dương mùng 1, độ dài), sinh bằng chương trình gốc của tác giả (trang trong rule `calendar.md`), đối chiếu ngẫu nhiên với bảng năm trên trang của tác giả. Ca C4–C9 ở trên tính bằng bản tham chiếu `amlich.py` (cùng thuật toán) ngày 28/11/2026 và phải khớp fixture.

Tháng lệch (Khang chọn "thuật toán + ngoại lệ" 28/11/2026): app tính bằng thuật toán UTC+7; bảng tính sẵn của tác giả lệch thuật toán 31 / 2486 tháng (56 dòng của fixture, vì lệch ngày mùng 1 kéo theo độ dài tháng trước). Danh sách đủ ở `core/calendar/src/commonTest/.../LunarMonthsFixture.kt`, sinh lại bằng `python3 tools/calendar/crosscheck.py ~/reskin/figma-reskin/x-spiritual tools/calendar/lunar-months-1900-2100.csv`.

| Nhóm | Năm âm | Lý do |
|---|---|---|
| 28 tháng trước 1968 | 1903, 1905, 1908, 1910, 1916, 1917 (2), 1922 (2), 1925, 1933 (2), 1935, 1936, 1938 (2), 1939, 1947, 1950, 1951, 1953, 1956, 1957 (2), 1961, 1964, 1965, 1967; năm 1917, 1922, 1938 lệch vị trí tháng nhuận | Bảng của tác giả theo lịch thực dùng từng thời kỳ, không theo thuật toán UTC+7 |
| 3 tháng sau 1968 | tháng 4/2054, 11/2072, 10/2077 | Trăng mới sát nửa đêm, thuật toán và bảng lệch một ngày |

## 8. Quyết định

| # | Chỗ chưa phủ | Quyết định | Lý do |
|---|---|---|---|
| 1 | Bộ đệm ở đâu khi hàm phải thuần | Engine không trạng thái; bộ đệm theo tháng ở `CalendarRepositoryImpl` | Rule `calendar.md` (lưu đệm theo tháng) + rule `coroutines.md` (dispatcher, lỗi ở Repository) |
| 2 | Giờ hoàng đạo là công thức hay dữ liệu | Dữ liệu trong `AlmanacRules` | Rule `calendar.md`: lịch vạn sự đọc quy tắc từ gói nội dung |
| 3 | Tiết khí tính lúc nào trong ngày | Lúc 24:00 giờ Việt Nam (như hàm `getSolarTerm(jd + 1)` của tác giả) | Khớp bản tham chiếu và bản vẽ (08/12/2026 là Đại tuyết) |
| 4 | Ngày ngay trước sóc khi ước lượng số kỳ trăng lệch một | `toLunar` lùi thêm một kỳ sóc; bản tham chiếu và JS gốc trả "ngày 0" của tháng sau ở 4 ngày 1800–2199 (2 ngày trong khoảng: 07/05/2054, 09/04/2062) | Ngày 0 không tồn tại; sau khi sửa, hai ngày đó là ngày 30 của tháng trước, khớp fixture. Có test riêng (M2b, 28/11/2026) |
| 5 | Test đọc fixture CSV thế nào trên cả Android và iOS | Gradle sinh `LunarMonthsCsv.kt` (hằng `LUNAR_MONTHS_CSV`) từ `commonTest/resources/lunar-months-1900-2100.csv` lúc build | `commonTest` không có API đọc resource chung cho JVM và Kotlin/Native; không thêm thư viện |
| 6 | `AlmanacDay`, `AlmanacRules` bản đầu | Bản M2b chỉ có giờ hoàng đạo. Bản 2 (22/12/2026) thêm thần trực ngày, trực, Nhị thập bát tú, nên / tránh theo trực, tuổi xung; các trường mới có mặc định để gói cũ vẫn đọc được | Quy tắc chốt ở `plans/quy-tac-gio-van-su.md`, Khang duyệt 22/12/2026 |
| 7 | C16 "đo, không chặn build" | Lấy lần nhanh nhất trong 5 lần sau 3 lượt khởi động, chỉ fail khi quá 50 ms; đo được dưới 1 ms trên JVM nên không chập chờn | Phải có ngưỡng thì test mới bắt được lỗi hiệu năng |
| 8 | Tên trường độ dài tháng, khung giờ Tý | `LunarMonth.lengthDays` (rule `conventions.md`: đơn vị trong tên); `chiHourRange(RAT)` = "23–1 giờ" theo mẫu "3–5 giờ" | Chưa có bản vẽ ghi khung giờ Tý; đổi nếu bản vẽ khác |
