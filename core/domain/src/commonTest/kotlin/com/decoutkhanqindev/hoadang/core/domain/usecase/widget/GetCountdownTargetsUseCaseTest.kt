package com.decoutkhanqindev.hoadang.core.domain.usecase.widget

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryReminder
import com.decoutkhanqindev.hoadang.core.domain.model.CountdownTargetKind
import com.decoutkhanqindev.hoadang.core.domain.model.Deceased
import com.decoutkhanqindev.hoadang.core.domain.model.Occasion
import com.decoutkhanqindev.hoadang.core.domain.model.OccasionDateRule
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import com.decoutkhanqindev.hoadang.core.domain.repository.DeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.repository.OccasionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class TestDeceasedRepository(private val deceased: List<Deceased>) : DeceasedRepository {
    override fun observeAll(): Flow<List<Deceased>> = flowOf(deceased)
    override suspend fun get(id: Long): Deceased? = deceased.find { it.id == id }
    override suspend fun save(deceased: Deceased): Long = deceased.id
    override suspend fun delete(id: Long) = Unit
    override suspend fun restore(deceased: Deceased) = Unit
}

private class TestOccasionRepository(private val occasions: List<Occasion>) : OccasionRepository {
    override suspend fun occasions(): List<Occasion> = occasions
    override fun offeringChecks(key: String, instanceDate: LocalDate): Flow<Set<Int>> = flowOf(emptySet())
    override suspend fun toggleOffering(key: String, instanceDate: LocalDate, index: Int) = Unit
    override suspend fun offeringChecksOf(key: String) = emptyList<com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck>()
    override suspend fun deleteOfferingChecks(key: String) = Unit
    override suspend fun restoreOfferingChecks(checks: List<com.decoutkhanqindev.hoadang.core.domain.model.OfferingCheck>) = Unit
    override fun customOfferings(key: String): Flow<List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>> = flowOf(emptyList())
    override suspend fun addCustomOffering(key: String, text: String) = Unit
    override suspend fun removeCustomOffering(key: String, id: Long) = Unit

    override suspend fun customOfferingsOf(key: String): List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering> = emptyList()

    override suspend fun deleteCustomOfferings(key: String) = Unit

    override suspend fun restoreCustomOfferings(offerings: List<com.decoutkhanqindev.hoadang.core.domain.model.CustomOffering>) = Unit

    override suspend fun deleteOfferingChecksBefore(date: LocalDate) = Unit
}

class GetCountdownTargetsUseCaseTest {
    @Test
    fun `returns targets in correct order with correct ids`() = runTest {
        val deceased = listOf(
            Deceased(
                id = 1,
                fullName = "Nguyễn Văn A",
                relation = Relation.PATERNAL_GRANDFATHER,
                customRelation = null,
                deathDate = LunarDate(1, 1, 2020, false),
                photoPath = null,
                note = null,
                reminder = AnniversaryReminder(),
            ),
            Deceased(
                id = 2,
                fullName = "Trần Thị B",
                relation = Relation.PATERNAL_GRANDMOTHER,
                customRelation = null,
                deathDate = LunarDate(2, 2, 2021, false),
                photoPath = null,
                note = null,
                reminder = AnniversaryReminder(),
            ),
        )
        val occasions = listOf(
            Occasion(
                id = "tet",
                name = "Tết Nguyên Đán",
                category = "le",
                rule = OccasionDateRule.SolarYearly(1, 1),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = true,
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
                isDayOff = false,
                isReminderDefault = true,
            ),
            Occasion(
                id = "monthly",
                name = "Sóc Vọng",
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
        )
        val useCase = GetCountdownTargetsUseCase(
            TestDeceasedRepository(deceased),
            TestOccasionRepository(occasions),
        )

        val result = useCase()

        assertTrue(result.isSuccess)
        val targets = result.getOrThrow()
        assertEquals(6, targets.size)
        assertEquals(BuildWidgetSnapshotUseCase.AUTO, targets[0].id)
        assertEquals(CountdownTargetKind.AUTO, targets[0].kind)
        assertEquals(null, targets[0].title)
        assertEquals("deceased:1", targets[1].id)
        assertEquals(CountdownTargetKind.DECEASED, targets[1].kind)
        assertEquals("ông nội", targets[1].title)
        assertEquals("deceased:2", targets[2].id)
        assertEquals(CountdownTargetKind.DECEASED, targets[2].kind)
        assertEquals("bà nội", targets[2].title)
        assertEquals("occasion:tet", targets[3].id)
        assertEquals(CountdownTargetKind.OCCASION, targets[3].kind)
        assertEquals("Tết Nguyên Đán", targets[3].title)
        assertEquals("occasion:vu_lan", targets[4].id)
        assertEquals(CountdownTargetKind.OCCASION, targets[4].kind)
        assertEquals("Vu Lan", targets[4].title)
        assertEquals(BuildWidgetSnapshotUseCase.MOON_DAY, targets[5].id)
        assertEquals(CountdownTargetKind.MOON_DAY, targets[5].kind)
        assertEquals(null, targets[5].title)
    }

    @Test
    fun `excludes LunarMonthly occasions`() = runTest {
        val occasions = listOf(
            Occasion(
                id = "tet",
                name = "Tết",
                category = "le",
                rule = OccasionDateRule.SolarYearly(1, 1),
                summary = "",
                offerings = emptyList(),
                vegetarianOfferings = null,
                prayerIds = emptyList(),
                tips = emptyList(),
                isDayOff = true,
                isReminderDefault = true,
            ),
            Occasion(
                id = "monthly",
                name = "Sóc Vọng",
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
        )
        val useCase = GetCountdownTargetsUseCase(
            TestDeceasedRepository(emptyList()),
            TestOccasionRepository(occasions),
        )

        val result = useCase()

        assertTrue(result.isSuccess)
        val targets = result.getOrThrow()
        assertEquals(3, targets.size)
        assertEquals("occasion:tet", targets[1].id)
    }
}
