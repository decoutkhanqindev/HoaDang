package com.decoutkhanqindev.hoadang.core.domain.usecase.memorial

import com.decoutkhanqindev.hoadang.core.domain.calendar.LunarDate
import com.decoutkhanqindev.hoadang.core.domain.fake.FakeContentRepository
import com.decoutkhanqindev.hoadang.core.domain.model.AnniversaryKind
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PreviewAnniversaryUseCaseTest {
    private val useCase = PreviewAnniversaryUseCase(FakeContentRepository())

    @Test
    fun `a death date not saved yet shows its next anniversary and kind`() = runTest {
        val preview = useCase(LunarDate(8, 11, 1998, false), LocalDate(2026, 12, 8)).getOrThrow()

        assertEquals(LocalDate(2026, 12, 16), preview?.nextDate)
        assertEquals(AnniversaryKind.REGULAR, preview?.kind)
        assertEquals(28, preview?.yearNumber)
    }

    @Test
    fun `a death in the current lunar year gives the first anniversary next year`() = runTest {
        val preview = useCase(LunarDate(1, 10, 2026, false), LocalDate(2026, 12, 8)).getOrThrow()

        assertEquals(AnniversaryKind.FIRST, preview?.kind)
        assertEquals(1, preview?.yearNumber)
    }
}
