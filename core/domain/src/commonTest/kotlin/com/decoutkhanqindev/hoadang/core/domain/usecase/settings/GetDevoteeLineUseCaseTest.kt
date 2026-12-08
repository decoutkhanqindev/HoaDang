package com.decoutkhanqindev.hoadang.core.domain.usecase.settings

import com.decoutkhanqindev.hoadang.core.domain.fake.FakePrayerRepository
import com.decoutkhanqindev.hoadang.core.domain.model.Prayer
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerBlock
import com.decoutkhanqindev.hoadang.core.domain.model.PrayerField
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GetDevoteeLineUseCaseTest {
    private var prayer: Prayer? = null
    private val useCase: GetDevoteeLineUseCase
        get() = GetDevoteeLineUseCase(FakePrayerRepository(listOfNotNull(prayer)))

    @Test
    fun `extracts devotee line from valid prayer`() = runTest {
        prayer = Prayer(
            id = "van_khan_mung1",
            code = "van_khan_mung1",
            title = "Văn khấn mùng 1",
            categoryId = "moon",
            minutes = 3,
            whenToUse = "",
            offerings = emptyList(),
            body = listOf(
                PrayerBlock.Text("Hôm nay là "),
                PrayerBlock.Field(PrayerField.LUNAR_DATE),
                PrayerBlock.Text(". Tín chủ con là "),
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text(", ngụ tại "),
                PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
                PrayerBlock.Text(". Thành tâm sắm lễ."),
            ),
            source = "",
            reviewedBy = "",
            reviewedAt = LocalDate(2026, 1, 1),
        )

        val result = useCase().getOrThrow()

        assertEquals("Tín chủ con là ", result?.beforeName)
        assertEquals(", ngụ tại ", result?.betweenNameAndAddress)
        assertEquals(".", result?.afterAddress)
    }

    @Test
    fun `returns null when address field is missing`() = runTest {
        prayer = Prayer(
            id = "van_khan_mung1",
            code = "van_khan_mung1",
            title = "Văn khấn mùng 1",
            categoryId = "moon",
            minutes = 3,
            whenToUse = "",
            offerings = emptyList(),
            body = listOf(
                PrayerBlock.Text("Tín chủ con là "),
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text(". Thành tâm sắm lễ."),
            ),
            source = "",
            reviewedBy = "",
            reviewedAt = LocalDate(2026, 1, 1),
        )

        val result = useCase().getOrThrow()

        assertNull(result)
    }

    @Test
    fun `returns null when prayer not found`() = runTest {
        prayer = null

        val result = useCase().getOrThrow()

        assertNull(result)
    }

    @Test
    fun `returns null when address comes before name`() = runTest {
        prayer = Prayer(
            id = "van_khan_mung1",
            code = "van_khan_mung1",
            title = "Văn khấn mùng 1",
            categoryId = "moon",
            minutes = 3,
            whenToUse = "",
            offerings = emptyList(),
            body = listOf(
                PrayerBlock.Text("Ngụ tại "),
                PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
                PrayerBlock.Text(", tín chủ con là "),
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text("."),
            ),
            source = "",
            reviewedBy = "",
            reviewedAt = LocalDate(2026, 1, 1),
        )

        val result = useCase().getOrThrow()

        assertNull(result)
    }

    @Test
    fun `extracts beforeName stopping at sentence end`() = runTest {
        prayer = Prayer(
            id = "van_khan_mung1",
            code = "van_khan_mung1",
            title = "Văn khấn mùng 1",
            categoryId = "moon",
            minutes = 3,
            whenToUse = "",
            offerings = emptyList(),
            body = listOf(
                PrayerBlock.Text("Nam mô A Di Đà Phật. "),
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text(", ngụ tại "),
                PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
                PrayerBlock.Text("."),
            ),
            source = "",
            reviewedBy = "",
            reviewedAt = LocalDate(2026, 1, 1),
        )

        val result = useCase().getOrThrow()

        assertEquals("", result?.beforeName)
    }

    @Test
    fun `extracts afterAddress up to first sentence end`() = runTest {
        prayer = Prayer(
            id = "van_khan_mung1",
            code = "van_khan_mung1",
            title = "Văn khấn mùng 1",
            categoryId = "moon",
            minutes = 3,
            whenToUse = "",
            offerings = emptyList(),
            body = listOf(
                PrayerBlock.Field(PrayerField.DEVOTEE_NAME),
                PrayerBlock.Text(", ngụ tại "),
                PrayerBlock.Field(PrayerField.DEVOTEE_ADDRESS),
                PrayerBlock.Text(". Thành tâm sắm lễ. Nay con xin khấn nguyện."),
            ),
            source = "",
            reviewedBy = "",
            reviewedAt = LocalDate(2026, 1, 1),
        )

        val result = useCase().getOrThrow()

        assertEquals(".", result?.afterAddress)
    }
}
