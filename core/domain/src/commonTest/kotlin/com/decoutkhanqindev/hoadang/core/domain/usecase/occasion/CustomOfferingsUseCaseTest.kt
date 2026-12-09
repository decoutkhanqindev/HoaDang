package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CustomOfferingsUseCaseTest {
    private val repository = FakeOccasionRepository()
    private val observe = ObserveCustomOfferingsUseCase(repository)
    private val add = AddCustomOfferingUseCase(repository)
    private val remove = RemoveCustomOfferingUseCase(repository)

    @Test
    fun `observe returns empty list initially`() = runTest {
        val offerings = observe("tet").first()
        assertTrue(offerings.isEmpty())
    }

    @Test
    fun `observe returns added offerings`() = runTest {
        add("tet", "Hoa mai").getOrThrow()
        add("tet", "Nhang trầm").getOrThrow()

        val offerings = observe("tet").first()
        assertEquals(2, offerings.size)
        assertEquals("Hoa mai", offerings[0].text)
        assertEquals("Nhang trầm", offerings[1].text)
    }

    @Test
    fun `remove deletes the offering`() = runTest {
        add("tet", "Hoa mai").getOrThrow()
        val added = observe("tet").first()
        assertEquals(1, added.size)

        remove("tet", added[0].id).getOrThrow()

        val afterRemove = observe("tet").first()
        assertTrue(afterRemove.isEmpty())
    }

    @Test
    fun `remove does not affect other offerings`() = runTest {
        add("tet", "Hoa mai").getOrThrow()
        add("tet", "Nhang trầm").getOrThrow()
        val added = observe("tet").first()
        assertEquals(2, added.size)

        remove("tet", added[0].id).getOrThrow()

        val afterRemove = observe("tet").first()
        assertEquals(1, afterRemove.size)
        assertEquals("Nhang trầm", afterRemove[0].text)
    }

    @Test
    fun `checkIndex returns negative id`() = runTest {
        add("tet", "Hoa mai").getOrThrow()
        val added = observe("tet").first()
        assertEquals(1, added.size)

        val checkIndex = added[0].checkIndex
        assertEquals(-added[0].id.toInt(), checkIndex)
        assertTrue(checkIndex < 0)
    }
}
