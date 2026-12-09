package com.decoutkhanqindev.hoadang.core.domain.usecase.occasion

import com.decoutkhanqindev.hoadang.core.domain.fake.FakeOccasionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AddCustomOfferingUseCaseTest {
    private val repository = FakeOccasionRepository()
    private val add = AddCustomOfferingUseCase(repository)

    @Test
    fun `adding a custom offering trims whitespace`() = runTest {
        add("tet", "  Hoa mai  ").getOrThrow()

        val offerings = repository.customOfferings("tet").first()
        assertEquals(1, offerings.size)
        assertEquals("Hoa mai", offerings[0].text)
    }

    @Test
    fun `adding an empty text fails`() = runTest {
        val result = add("tet", "   ")

        assertTrue(result.isFailure)
        assertTrue(repository.customOfferings("tet").first().isEmpty())
    }

    @Test
    fun `adding text longer than 60 characters truncates to 60`() = runTest {
        val longText = "A".repeat(70)
        add("tet", longText).getOrThrow()

        val offerings = repository.customOfferings("tet").first()
        assertEquals(1, offerings.size)
        assertEquals(60, offerings[0].text.length)
        assertEquals("A".repeat(60), offerings[0].text)
    }

    @Test
    fun `adding exactly 60 characters keeps the full text`() = runTest {
        val text60 = "A".repeat(60)
        add("tet", text60).getOrThrow()

        val offerings = repository.customOfferings("tet").first()
        assertEquals(1, offerings.size)
        assertEquals(60, offerings[0].text.length)
        assertEquals(text60, offerings[0].text)
    }

    @Test
    fun `adding shorter than 60 characters keeps the full text`() = runTest {
        add("tet", "Hoa mai").getOrThrow()

        val offerings = repository.customOfferings("tet").first()
        assertEquals(1, offerings.size)
        assertEquals("Hoa mai", offerings[0].text)
    }

    @Test
    fun `custom offerings are separate per occasion key`() = runTest {
        add("tet", "Hoa mai").getOrThrow()
        add("deceased:1", "Nhang").getOrThrow()

        val tetOfferings = repository.customOfferings("tet").first()
        val deceasedOfferings = repository.customOfferings("deceased:1").first()

        assertEquals(1, tetOfferings.size)
        assertEquals("Hoa mai", tetOfferings[0].text)
        assertEquals(1, deceasedOfferings.size)
        assertEquals("Nhang", deceasedOfferings[0].text)
    }
}
