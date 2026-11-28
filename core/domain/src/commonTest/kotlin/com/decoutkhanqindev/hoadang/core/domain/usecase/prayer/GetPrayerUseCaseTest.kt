package com.decoutkhanqindev.hoadang.core.domain.usecase.prayer

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeDeceasedRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.fake.SampleData
import com.decoutkhanqindev.hoadang.core.domain.model.FilledBlock
import com.decoutkhanqindev.hoadang.core.domain.model.FilledPrayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerFillContext
import com.decoutkhanqindev.hoadang.core.domain.model.Relation
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GetPrayerUseCaseTest {
    private val deceasedRepository = FakeDeceasedRepository().apply { setDeceased(listOf(SampleData.baNoi)) }
    private val useCase = GetPrayerUseCase(FakePrayerRepository(listOf(SampleData.prayerMung1)), deceasedRepository)

    private suspend fun fill(
        date: LocalDate = LocalDate(2026, 12, 9),
        devoteeName: String? = "Nguyễn Văn A",
        devoteeAddress: String? = "Hà Nội",
        deceasedId: Long? = 1,
    ): FilledPrayer = useCase(
        SampleData.prayerMung1.id,
        PrayerFillContext(date, devoteeName, devoteeAddress, deceasedId),
    ).getOrThrow()

    private fun FilledPrayer.lunarDate(): String =
        blocks.filterIsInstance<FilledBlock.Value>().single { it.field == PrayerField.LUNAR_DATE }.text

    @Test
    fun `full context fills every field in order`() = runTest {
        val filled = fill()

        assertEquals(
            listOf(
                FilledBlock.Text("Đoạn mẫu 1 "),
                FilledBlock.Value(PrayerField.LUNAR_DATE, "mùng 1 tháng 11 năm Bính Ngọ"),
                FilledBlock.Text(" "),
                FilledBlock.Value(PrayerField.DEVOTEE_NAME, "Nguyễn Văn A"),
                FilledBlock.Text(" "),
                FilledBlock.Value(PrayerField.DEVOTEE_ADDRESS, "Hà Nội"),
                FilledBlock.Text(" "),
                FilledBlock.Value(PrayerField.DECEASED_NAME, "Nguyễn Thị Lan"),
                FilledBlock.RelationValue(Relation.PATERNAL_GRANDMOTHER, null),
            ),
            filled.blocks,
        )
        assertEquals(emptySet(), filled.missingFields)
    }

    @Test
    fun `missing or blank devotee info becomes missing fields`() = runTest {
        for ((name, address) in listOf(null to null, "   " to "  ")) {
            val filled = fill(devoteeName = name, devoteeAddress = address)

            assertTrue(FilledBlock.Missing(PrayerField.DEVOTEE_NAME) in filled.blocks)
            assertTrue(FilledBlock.Missing(PrayerField.DEVOTEE_ADDRESS) in filled.blocks)
            assertEquals(setOf(PrayerField.DEVOTEE_NAME, PrayerField.DEVOTEE_ADDRESS), filled.missingFields)
        }
    }

    @Test
    fun `no deceased leaves name and relation missing`() = runTest {
        val filled = fill(deceasedId = null)

        assertEquals(setOf(PrayerField.DECEASED_NAME, PrayerField.DECEASED_RELATION), filled.missingFields)
    }

    @Test
    fun `lunar date line follows the lunar calendar`() = runTest {
        assertEquals("rằm tháng 11 năm Bính Ngọ", fill(date = LocalDate(2026, 12, 23)).lunarDate())
        assertEquals("23 tháng Chạp năm Bính Ngọ", fill(date = LocalDate(2027, 1, 30)).lunarDate())
    }

    @Test
    fun `unknown prayer fails`() = runTest {
        val result = useCase("khong_co", PrayerFillContext(LocalDate(2026, 12, 9), null, null, null))

        assertTrue(result.isFailure)
    }
}
