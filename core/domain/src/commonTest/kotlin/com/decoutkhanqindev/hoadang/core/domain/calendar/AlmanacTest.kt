package com.decoutkhanqindev.hoadang.core.domain.calendar

import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.CAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.DOG
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.DRAGON
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.GOAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.HORSE
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.MONKEY
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.OX
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.PIG
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.RAT
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.ROOSTER
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.SNAKE
import com.decoutkhanqindev.hoadang.core.domain.calendar.Chi.TIGER
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AlmanacTest {
    private val ratHorse = listOf(RAT, OX, CAT, HORSE, MONKEY, ROOSTER)
    private val oxGoat = listOf(TIGER, CAT, SNAKE, MONKEY, DOG, PIG)
    private val tigerMonkey = listOf(RAT, OX, DRAGON, SNAKE, GOAT, DOG)
    private val catRooster = listOf(RAT, TIGER, CAT, HORSE, GOAT, ROOSTER)
    private val dragonDog = listOf(TIGER, DRAGON, SNAKE, MONKEY, ROOSTER, PIG)
    private val snakePig = listOf(OX, DRAGON, HORSE, GOAT, DOG, PIG)

    private val goodHours = mapOf(
        RAT to ratHorse, HORSE to ratHorse,
        OX to oxGoat, GOAT to oxGoat,
        TIGER to tigerMonkey, MONKEY to tigerMonkey,
        CAT to catRooster, ROOSTER to catRooster,
        DRAGON to dragonDog, DOG to dragonDog,
        SNAKE to snakePig, PIG to snakePig,
    )

    private val rules = AlmanacRules(version = 1, goodHoursByDayChi = goodHours)

    @Test
    fun `evaluate returns the six good hours of the day chi`() {
        val start = LocalDate(2026, 12, 8)
        (0 until 12).map { LunarCalendar.dayOf(start.plus(it, DateTimeUnit.DAY)) }.forEach { day ->
            val hours = Almanac.evaluate(day, rules).goodHours
            assertEquals(6, hours.size)
            assertEquals(goodHours.getValue(day.dayCanChi.chi), hours)
        }
    }

    @Test
    fun `evaluate on 8 December 2026 gives the good hours of a Thin day`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        assertEquals(listOf(TIGER, DRAGON, SNAKE, MONKEY, ROOSTER, PIG), Almanac.evaluate(day, rules).goodHours)
    }

    @Test
    fun `evaluate without rules returns no good hours`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        assertTrue(Almanac.evaluate(day, AlmanacRules(version = 1, goodHoursByDayChi = emptyMap())).goodHours.isEmpty())
    }

    @Test
    fun `evaluate with default rules returns null deity officer mansion and empty clashingAges`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        val result = Almanac.evaluate(day, AlmanacRules(version = 1, goodHoursByDayChi = emptyMap()))
        assertNull(result.deity)
        assertNull(result.officer)
        assertNull(result.mansion)
        assertTrue(result.clashingAges.isEmpty())
    }

    @Test
    fun `evaluate with incomplete deities returns null deity`() {
        val day = LunarCalendar.dayOf(LocalDate(2026, 12, 8))
        val incompleteRules = AlmanacRules(
            version = 2,
            goodHoursByDayChi = emptyMap(),
            deities = listOf(DayDeity("Test", true)),
        )
        val result = Almanac.evaluate(day, incompleteRules)
        assertNull(result.deity)
    }

    private data class Expected(
        val date: LocalDate,
        val deity: String,
        val isAuspicious: Boolean,
        val officer: String,
        val mansion: String,
        val clashingAges: List<String>,
    )

    @Test
    fun `evaluate table of 40 days produces correct results`() {
        val fullRules = createFullRules()
        val expectedTable = listOf(
            Expected(LocalDate(2025, 7, 25), "Huyền Vũ", false, "Kiến", "Cang Kim Long", listOf("Kỷ Sửu", "Tân Sửu")),
            Expected(LocalDate(2025, 8, 8), "Câu Trận", false, "Trừ", "Lâu Kim Cẩu", listOf("Quý Mão", "Ất Mão")),
            Expected(LocalDate(2025, 8, 22), "Minh Đường", true, "Bình", "Cang Kim Long", listOf("Đinh Tỵ", "Kỷ Tỵ")),
            Expected(LocalDate(2025, 8, 23), "Thanh Long", true, "Định", "Đê Thổ Lạc", listOf("Mậu Ngọ", "Canh Ngọ")),
            Expected(LocalDate(2026, 1, 4), "Bạch Hổ", false, "Mãn", "Tinh Nhật Mã", listOf("Nhâm Thân", "Giáp Thân")),
            Expected(LocalDate(2026, 1, 5), "Ngọc Đường", true, "Mãn", "Trương Nguyệt Lộc", listOf("Quý Dậu", "Ất Dậu")),
            Expected(LocalDate(2026, 2, 3), "Tư Mệnh", true, "Nguy", "Dực Hỏa Xà", listOf("Nhâm Dần", "Giáp Dần")),
            Expected(LocalDate(2026, 2, 4), "Câu Trận", false, "Nguy", "Chẩn Thủy Dẫn", listOf("Quý Mão", "Ất Mão")),
            Expected(LocalDate(2026, 2, 17), "Tư Mệnh", true, "Thành", "Thất Hỏa Trư", listOf("Bính Thìn", "Mậu Thìn")),
            Expected(LocalDate(2026, 3, 3), "Thanh Long", true, "Khai", "Dực Hỏa Xà", listOf("Canh Ngọ", "Nhâm Ngọ")),
            Expected(LocalDate(2026, 3, 4), "Minh Đường", true, "Bế", "Chẩn Thủy Dẫn", listOf("Tân Mùi", "Quý Mùi")),
            Expected(LocalDate(2026, 3, 5), "Thiên Hình", false, "Bế", "Giác Mộc Giao", listOf("Nhâm Thân", "Giáp Thân")),
            Expected(LocalDate(2026, 4, 4), "Bạch Hổ", false, "Chấp", "Đê Thổ Lạc", listOf("Nhâm Dần", "Giáp Dần")),
            Expected(LocalDate(2026, 4, 5), "Ngọc Đường", true, "Chấp", "Phòng Nhật Thố", listOf("Quý Mão", "Ất Mão")),
            Expected(LocalDate(2026, 4, 14), "Kim Quỹ", true, "Mãn", "Thất Hỏa Trư", listOf("Nhâm Tý", "Giáp Tý")),
            Expected(LocalDate(2026, 5, 4), "Tư Mệnh", true, "Khai", "Tâm Nguyệt Hồ", listOf("Nhâm Thân", "Giáp Thân")),
            Expected(LocalDate(2026, 5, 5), "Câu Trận", false, "Khai", "Vĩ Hỏa Hổ", listOf("Quý Dậu", "Ất Dậu")),
            Expected(LocalDate(2026, 6, 4), "Chu Tước", false, "Định", "Đẩu Mộc Giải", listOf("Quý Mão", "Ất Mão")),
            Expected(LocalDate(2026, 6, 5), "Kim Quỹ", true, "Định", "Ngưu Kim Ngưu", listOf("Giáp Thìn", "Bính Thìn")),
            Expected(LocalDate(2026, 6, 19), "Kim Quỹ", true, "Phá", "Quỷ Kim Dương", listOf("Mậu Ngọ", "Canh Ngọ")),
            Expected(LocalDate(2026, 7, 6), "Huyền Vũ", false, "Bế", "Nguy Nguyệt Yến", listOf("Ất Hợi", "Đinh Hợi")),
            Expected(LocalDate(2026, 7, 7), "Tư Mệnh", true, "Bế", "Thất Hỏa Trư", listOf("Bính Tý", "Mậu Tý")),
            Expected(LocalDate(2026, 8, 6), "Thiên Hình", false, "Chấp", "Khuê Mộc Lang", listOf("Bính Ngọ", "Mậu Ngọ")),
            Expected(LocalDate(2026, 8, 7), "Chu Tước", false, "Chấp", "Lâu Kim Cẩu", listOf("Đinh Mùi", "Kỷ Mùi")),
            Expected(LocalDate(2026, 8, 27), "Huyền Vũ", false, "Trừ", "Đẩu Mộc Giải", listOf("Đinh Mão", "Kỷ Mão")),
            Expected(LocalDate(2026, 9, 6), "Ngọc Đường", true, "Bế", "Mão Nhật Kê", listOf("Đinh Sửu", "Kỷ Sửu")),
            Expected(LocalDate(2026, 9, 7), "Thiên Lao", false, "Bế", "Tất Nguyệt Ô", listOf("Mậu Dần", "Canh Dần")),
            Expected(LocalDate(2026, 9, 30), "Thiên Đức", true, "Khai", "Bích Thủy Du", listOf("Tân Sửu", "Quý Sửu")),
            Expected(LocalDate(2026, 10, 7), "Thanh Long", true, "Chấp", "Sâm Thủy Viên", listOf("Mậu Thân", "Canh Thân")),
            Expected(LocalDate(2026, 10, 8), "Minh Đường", true, "Chấp", "Tỉnh Mộc Hãn", listOf("Kỷ Dậu", "Tân Dậu")),
            Expected(LocalDate(2026, 11, 6), "Kim Quỹ", true, "Khai", "Quỷ Kim Dương", listOf("Mậu Dần", "Canh Dần")),
            Expected(LocalDate(2026, 11, 7), "Thiên Đức", true, "Khai", "Liễu Thổ Chướng", listOf("Kỷ Mão", "Tân Mão")),
            Expected(LocalDate(2026, 12, 6), "Thiên Lao", false, "Bình", "Tinh Nhật Mã", listOf("Mậu Thân", "Canh Thân")),
            Expected(LocalDate(2026, 12, 7), "Huyền Vũ", false, "Bình", "Trương Nguyệt Lộc", listOf("Kỷ Dậu", "Tân Dậu")),
            Expected(LocalDate(2027, 1, 4), "Câu Trận", false, "Nguy", "Trương Nguyệt Lộc", listOf("Đinh Sửu", "Kỷ Sửu")),
            Expected(LocalDate(2027, 1, 5), "Thanh Long", true, "Nguy", "Dực Hỏa Xà", listOf("Mậu Dần", "Canh Dần")),
            Expected(LocalDate(2027, 2, 3), "Chu Tước", false, "Kiến", "Chẩn Thủy Dẫn", listOf("Đinh Mùi", "Kỷ Mùi")),
            Expected(LocalDate(2027, 2, 4), "Kim Quỹ", true, "Kiến", "Giác Mộc Giao", listOf("Mậu Thân", "Canh Thân")),
            Expected(LocalDate(2027, 2, 6), "Kim Quỹ", true, "Mãn", "Đê Thổ Lạc", listOf("Canh Tuất", "Nhâm Tuất")),
            Expected(LocalDate(2027, 2, 20), "Bạch Hổ", false, "Định", "Vị Thổ Trĩ", listOf("Giáp Tý", "Bính Tý")),
        )

        expectedTable.forEach { expected ->
            val day = LunarCalendar.dayOf(expected.date)
            val result = Almanac.evaluate(day, fullRules)

            assertEquals(expected.deity, result.deity?.name, "Deity name on ${expected.date}")
            assertEquals(expected.isAuspicious, result.deity?.isAuspicious, "Deity isAuspicious on ${expected.date}")
            assertEquals(expected.officer, result.officer?.name, "Officer name on ${expected.date}")
            assertEquals(expected.mansion, result.mansion?.name, "Mansion name on ${expected.date}")
            assertEquals(expected.clashingAges, result.clashingAges.map(::canChiName), "Clashing ages on ${expected.date}")
        }
    }

    private fun createFullRules(): AlmanacRules {
        val deities = listOf(
            DayDeity("Thanh Long", true),
            DayDeity("Minh Đường", true),
            DayDeity("Thiên Hình", false),
            DayDeity("Chu Tước", false),
            DayDeity("Kim Quỹ", true),
            DayDeity("Thiên Đức", true),
            DayDeity("Bạch Hổ", false),
            DayDeity("Ngọc Đường", true),
            DayDeity("Thiên Lao", false),
            DayDeity("Huyền Vũ", false),
            DayDeity("Tư Mệnh", true),
            DayDeity("Câu Trận", false),
        )

        val firstDeityDayChiByMonthChi = mapOf(
            TIGER to RAT, MONKEY to RAT,
            CAT to TIGER, ROOSTER to TIGER,
            DRAGON to DRAGON, DOG to DRAGON,
            SNAKE to HORSE, PIG to HORSE,
            HORSE to MONKEY, RAT to MONKEY,
            GOAT to DOG, OX to DOG,
        )

        val officers = listOf(
            DayOfficer("Kiến", emptyList(), emptyList()),
            DayOfficer("Trừ", emptyList(), emptyList()),
            DayOfficer("Mãn", emptyList(), emptyList()),
            DayOfficer("Bình", emptyList(), emptyList()),
            DayOfficer("Định", emptyList(), emptyList()),
            DayOfficer("Chấp", emptyList(), emptyList()),
            DayOfficer("Phá", emptyList(), emptyList()),
            DayOfficer("Nguy", emptyList(), emptyList()),
            DayOfficer("Thành", emptyList(), emptyList()),
            DayOfficer("Thu", emptyList(), emptyList()),
            DayOfficer("Khai", emptyList(), emptyList()),
            DayOfficer("Bế", emptyList(), emptyList()),
        )

        val mansionStartDate = LocalDate(2026, 11, 12)

        val mansions = listOf(
            LunarMansion("Giác Mộc Giao", true),
            LunarMansion("Cang Kim Long", false),
            LunarMansion("Đê Thổ Lạc", false),
            LunarMansion("Phòng Nhật Thố", true),
            LunarMansion("Tâm Nguyệt Hồ", false),
            LunarMansion("Vĩ Hỏa Hổ", true),
            LunarMansion("Cơ Thủy Báo", true),
            LunarMansion("Đẩu Mộc Giải", true),
            LunarMansion("Ngưu Kim Ngưu", false),
            LunarMansion("Nữ Thổ Bức", false),
            LunarMansion("Hư Nhật Thử", false),
            LunarMansion("Nguy Nguyệt Yến", false),
            LunarMansion("Thất Hỏa Trư", true),
            LunarMansion("Bích Thủy Du", true),
            LunarMansion("Khuê Mộc Lang", false),
            LunarMansion("Lâu Kim Cẩu", true),
            LunarMansion("Vị Thổ Trĩ", true),
            LunarMansion("Mão Nhật Kê", false),
            LunarMansion("Tất Nguyệt Ô", true),
            LunarMansion("Chủy Hỏa Hầu", false),
            LunarMansion("Sâm Thủy Viên", true),
            LunarMansion("Tỉnh Mộc Hãn", true),
            LunarMansion("Quỷ Kim Dương", false),
            LunarMansion("Liễu Thổ Chướng", false),
            LunarMansion("Tinh Nhật Mã", false),
            LunarMansion("Trương Nguyệt Lộc", true),
            LunarMansion("Dực Hỏa Xà", false),
            LunarMansion("Chẩn Thủy Dẫn", true),
        )

        val clashingCansByDayCan = mapOf(
            Can.GIAP to listOf(Can.MAU, Can.CANH),
            Can.AT to listOf(Can.KY, Can.TAN),
            Can.BINH to listOf(Can.CANH, Can.NHAM),
            Can.DINH to listOf(Can.TAN, Can.QUY),
            Can.MAU to listOf(Can.NHAM, Can.GIAP),
            Can.KY to listOf(Can.QUY, Can.AT),
            Can.CANH to listOf(Can.GIAP, Can.BINH),
            Can.TAN to listOf(Can.AT, Can.DINH),
            Can.NHAM to listOf(Can.BINH, Can.MAU),
            Can.QUY to listOf(Can.DINH, Can.KY),
        )

        return AlmanacRules(
            version = 2,
            goodHoursByDayChi = goodHours,
            firstDeityDayChiByMonthChi = firstDeityDayChiByMonthChi,
            deities = deities,
            officers = officers,
            mansionStartDate = mansionStartDate,
            mansions = mansions,
            clashingCansByDayCan = clashingCansByDayCan,
        )
    }
}
