package com.decoutkhanqindev.hoadang.core.ui

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

private data object DestinationA : NavKey
private data object DestinationB : NavKey
private data object DestinationC : NavKey
private data class DestinationBWithParam(val id: Int) : NavKey

class NavExtTest {
    private fun createBackStack(vararg keys: NavKey): NavBackStack<NavKey> {
        val backStack = NavBackStack<NavKey>()
        for (key in keys) backStack.add(key)
        return backStack
    }

    @Test
    fun `navigateTo adds destination above the root`() {
        val backStack = createBackStack(DestinationA)
        backStack.navigateTo(DestinationB)
        assertEquals(listOf(DestinationA, DestinationB), backStack.toList())
    }

    @Test
    fun `navigateTo pops to existing destination type`() {
        val backStack = createBackStack(DestinationA, DestinationB, DestinationC)
        backStack.navigateTo(DestinationB)
        assertEquals(listOf(DestinationA, DestinationB), backStack.toList())
    }

    @Test
    fun `navigateTo new destination goes on top and keeps every screen below it`() {
        val backStack = createBackStack(DestinationA, DestinationB, DestinationC)
        backStack.navigateTo(DestinationBWithParam(1))
        assertEquals(listOf(DestinationA, DestinationB, DestinationC, DestinationBWithParam(1)), backStack.toList())
    }

    @Test
    fun `navigateTo same destination twice adds it once`() {
        val backStack = createBackStack(DestinationA, DestinationB)
        backStack.navigateTo(DestinationBWithParam(1))
        backStack.navigateTo(DestinationBWithParam(1))
        assertEquals(listOf(DestinationA, DestinationB, DestinationBWithParam(1)), backStack.toList())
    }

    @Test
    fun `navigateTo replaces same destination type with different params`() {
        val backStack = createBackStack(DestinationA, DestinationBWithParam(1))
        backStack.navigateTo(DestinationBWithParam(2))
        assertEquals(listOf(DestinationA, DestinationBWithParam(2)), backStack.toList())
    }

    @Test
    fun `navigateTo with preserveState false clears stack and adds destination`() {
        val backStack = createBackStack(DestinationA, DestinationB)
        backStack.navigateTo(DestinationC, preserveState = false)
        assertEquals(listOf(DestinationC), backStack.toList())
    }

    @Test
    fun `navigateTo with same root does not duplicate`() {
        val backStack = createBackStack(DestinationA)
        backStack.navigateTo(DestinationA)
        assertEquals(listOf(DestinationA), backStack.toList())
    }

    @Test
    fun `navigateBack removes last destination when more than one`() {
        val backStack = createBackStack(DestinationA, DestinationB)
        backStack.navigateBack()
        assertEquals(listOf(DestinationA), backStack.toList())
    }

    @Test
    fun `navigateBack keeps at least one destination`() {
        val backStack = createBackStack(DestinationA)
        backStack.navigateBack()
        assertEquals(listOf(DestinationA), backStack.toList())
    }

    @Test
    fun `navigateToStack replaces the whole stack and ignores an empty list`() {
        val backStack = createBackStack(DestinationA, DestinationB)
        backStack.navigateToStack(listOf(DestinationC, DestinationBWithParam(2)))
        assertEquals(listOf(DestinationC, DestinationBWithParam(2)), backStack.toList())

        backStack.navigateToStack(emptyList())
        assertEquals(listOf(DestinationC, DestinationBWithParam(2)), backStack.toList())
    }
}
