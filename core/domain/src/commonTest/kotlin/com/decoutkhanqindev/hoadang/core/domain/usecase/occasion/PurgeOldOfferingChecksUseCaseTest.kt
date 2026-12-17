package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PurgeOldOfferingChecksUseCaseTest {
    private val repository = FakeOccasionRepository()
    private val useCase = PurgeOldOfferingChecksUseCase(repository)

    @Test
    fun `marks older than one year are removed and the rest are kept`() = runTest {
        val old = LocalDate(2025, 12, 16)
        val edge = LocalDate(2025, 12, 17)
        val recent = LocalDate(2026, 12, 16)
        repository.toggleOffering("tet_ong_tao", old, 0)
        repository.toggleOffering("deceased:1", old, -3)
        repository.toggleOffering("tet_ong_tao", edge, 1)
        repository.toggleOffering("deceased:1", recent, -3)

        useCase(today = LocalDate(2026, 12, 17)).getOrThrow()

        assertTrue(repository.offeringChecks("tet_ong_tao", old).first().isEmpty())
        assertTrue(repository.offeringChecks("deceased:1", old).first().isEmpty())
        assertEquals(setOf(1), repository.offeringChecks("tet_ong_tao", edge).first())
        assertEquals(setOf(-3), repository.offeringChecks("deceased:1", recent).first())
    }
}
