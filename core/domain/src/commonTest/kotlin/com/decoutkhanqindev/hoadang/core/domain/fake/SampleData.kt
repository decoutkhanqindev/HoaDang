package com.decoutkhanqindev.hoadang.core.domain.fake

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryRules
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Holiday
import com.decoutkhanqindev.hoadang.core.domain.model.LeapMonthRule
import com.decoutkhanqindev.hoadang.core.domain.model.MissingDay30Rule
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.OfferingItem
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.model.Sutra
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPart
import com.decoutkhanqindev.hoadang.core.domain.model.SutraPartRole
import kotlinx.datetime.LocalDate

object SampleData {
    val anniversaryRules = AnniversaryRules(
        firstYear = 1,
        finalYear = 2,
        leapMonthRule = LeapMonthRule.SAME_MONTH_REGULAR,
        missingDay30Rule = MissingDay30Rule.USE_DAY_29,
        prayerIds = emptyMap()
    )

    val mung1 = Occasion(
        id = "mung1",
        name = "Mùng 1",
        category = "monthly",
        rule = OccasionDateRule.LunarMonthly(1),
        summary = "Đoạn mẫu 1",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = listOf("p_mung1"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = false
    )

    val ram = Occasion(
        id = "ram",
        name = "Rằm",
        category = "monthly",
        rule = OccasionDateRule.LunarMonthly(15),
        summary = "Đoạn mẫu 2",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = listOf("p_ram"),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = false
    )

    val ongTao = Occasion(
        id = "ong_tao",
        name = "Tết ông Công ông Táo",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(12, 23),
        summary = "Đoạn mẫu 3",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = false
    )

    val tet = Occasion(
        id = "tet",
        name = "Tết Nguyên Đán",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(1, 1),
        summary = "Đoạn mẫu 4",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = true,
        isReminderDefault = false
    )

    val nguyenTieu = Occasion(
        id = "nguyen_tieu",
        name = "Tết Nguyên Tiêu",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(1, 15),
        summary = "Đoạn mẫu 5",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = false
    )

    val vuLan = Occasion(
        id = "vu_lan",
        name = "Lễ Vu Lan",
        category = "yearly",
        rule = OccasionDateRule.LunarYearly(7, 15),
        summary = "Đoạn mẫu 6",
        offerings = emptyList(),
        vegetarianOfferings = null,
        prayerIds = emptyList(),
        tips = emptyList(),
        isDayOff = false,
        isReminderDefault = false
    )

    val occasions = listOf(mung1, ram, ongTao, tet, nguyenTieu, vuLan)

    val baNoi = Deceased(
        id = 1,
        fullName = "Nguyễn Thị Lan",
        relation = Relation.PATERNAL_GRANDMOTHER,
        customRelation = null,
        deathDate = LunarDate(8, 11, 1998, false),
        photoPath = "portraits/1.jpg",
        note = null,
        reminder = AnniversaryReminder()
    )

    val holidays2026 = listOf(
        Holiday(
            name = "Giải phóng miền Nam",
            from = LocalDate(2026, 4, 30),
            to = LocalDate(2026, 5, 1),
            isDayOff = true,
            source = "gov"
        )
    )

    val holidays2027 = listOf(
        Holiday(
            name = "Tết Nguyên Đán",
            from = LocalDate(2027, 2, 5),
            to = LocalDate(2027, 2, 9),
            isDayOff = true,
            source = "gov"
        )
    )

    val holidaysByYear = mapOf(
        2026 to holidays2026,
        2027 to holidays2027
    )

    val prayerMung1 = Prayer(
        id = "van_khan_mung1",
        code = "VK01",
        title = "Văn khấn mùng 1",
        categoryId = "hang_thang",
        minutes = 3,
        whenToUse = "Đoạn mẫu 7",
        offerings = emptyList(),
        body = listOf(
            PrayerBlock.Text("Đoạn mẫu 1 "),
            PrayerBlock.Field(PrayerField.LUNAR_DATE),
            PrayerBlock.Text(" "),
            PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
            PrayerBlock.Text(" "),
            PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
            PrayerBlock.Text(" "),
            PrayerBlock.Field(PrayerField.DECEASED_NAME),
            PrayerBlock.Field(PrayerField.DECEASED_RELATION),
        ),
        source = "Đoạn mẫu 8",
        reviewedBy = "Đoạn mẫu 9",
        reviewedAt = LocalDate(2026, 11, 1),
    )

    val chuDaiBi = prayerMung1.copy(
        id = "chu_dai_bi",
        code = "CH01",
        title = "Chú Đại Bi",
        categoryId = "chu",
        body = listOf(PrayerBlock.Text("Đoạn mẫu 10")),
    )

    val kinhMau = Sutra(
        id = "kinh_mau",
        code = "K01",
        title = "Kinh mẫu",
        categoryId = "kinh",
        minutes = 10,
        intro = "Đoạn mẫu 11",
        parts = listOf(
            SutraPart("Phần 1", "Đoạn mẫu 12", SutraPartRole.INTRO),
            SutraPart("Phần 2", "Đoạn mẫu 13", null),
        ),
        translator = "Đoạn mẫu 14",
        source = "Đoạn mẫu 15",
        reviewedBy = "Đoạn mẫu 16",
    )
}
