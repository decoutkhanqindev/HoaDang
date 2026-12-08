package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetReminderOccasionsUseCaseTest {
    @Test
    fun `excludes lunar monthly occasions and keeps order`() = runTest {
        val occasions = listOf(
            Occasion(
                id = "tet",
                name = "Tết Nguyên Đán",
                category = "le",
                rule = OccasionDateRule.LunarYearly(1, 1),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = true,
                isReminderDefault = true,
            ),
            Occasion(
                id = "full_moon",
                name = "Rằm hàng tháng",
                category = "le",
                rule = OccasionDateRule.LunarMonthly(15),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = false,
                isReminderDefault = true,
            ),
            Occasion(
                id = "vu_lan",
                name = "Vu Lan",
                category = "le",
                rule = OccasionDateRule.LunarYearly(7, 15),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = true,
                isReminderDefault = true,
            ),
            Occasion(
                id = "first_day",
                name = "Mùng một hàng tháng",
                category = "le",
                rule = OccasionDateRule.LunarMonthly(1),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = false,
                isReminderDefault = true,
            ),
            Occasion(
                id = "phat_danh",
                name = "Phật Đản",
                category = "le",
                rule = OccasionDateRule.LunarYearly(4, 15),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = true,
                isReminderDefault = true,
            ),
        )
        val repository = FakeOccasionRepository(occasions)

        val result = GetReminderOccasionsUseCase(repository)()

        assertTrue(result.isSuccess)
        val filtered = result.getOrThrow()
        assertEquals(3, filtered.size)
        assertEquals("tet", filtered[0].id)
        assertEquals("vu_lan", filtered[1].id)
        assertEquals("phat_danh", filtered[2].id)
    }
}
