package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class OfferingChecklistUseCaseTest {
    private val repository = FakeOccasionRepository()
    private val observe = ObserveOfferingChecklistUseCase(repository)
    private val toggle = ToggleOfferingItemUseCase(repository)
    private val tet = LocalDate(2027, 2, 6)

    @Test
    fun `toggled items show up for that occasion instance only`() = runTest {
        toggle("tet", tet, 0).getOrThrow()
        toggle("tet", tet, 2).getOrThrow()
        toggle("tet", tet, 0).getOrThrow()

        assertEquals(setOf(2), observe("tet", tet).first())
        assertEquals(emptySet(), observe("tet", LocalDate(2028, 1, 26)).first())
    }
}
