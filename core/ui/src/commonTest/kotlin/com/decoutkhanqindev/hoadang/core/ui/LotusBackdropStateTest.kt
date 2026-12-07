package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LotusBackdropStateTest {
    private val density = Density(1f)
    private val today = LotusSpot(214.dp, 96.dp, 200.dp, (-120).dp, 566.dp, 250.dp)
    private val detail = LotusSpot(292.dp, 690.dp, 200.dp, (-140).dp, 1010.dp, 250.dp)

    private fun layer(spot: LotusSpot, visibility: Float, scrollY: Int = 0) =
        LotusLayer(spot = { spot }, scrollY = { scrollY }, visibility = { visibility })

    private fun blend(state: LotusBackdropState): FloatArray {
        val into = FloatArray(LotusLayer.VALUE_COUNT)
        assertTrue(state.blend(into, density))
        return into
    }

    @Test
    fun `a single visible screen keeps its own spot`() {
        val state = LotusBackdropState().apply { add(layer(today, visibility = 1f)) }

        assertContentEquals(floatArrayOf(214f, 96f, 200f, -120f, 566f, 250f), blend(state))
    }

    @Test
    fun `two screens mid transition blend by how visible each is`() {
        val state = LotusBackdropState().apply {
            add(layer(today, visibility = 0.75f))
            add(layer(detail, visibility = 0.25f))
        }

        assertContentEquals(floatArrayOf(233.5f, 244.5f, 200f, -125f, 677f, 250f), blend(state))
    }

    @Test
    fun `scrolling moves both lotuses up with the page`() {
        val state = LotusBackdropState().apply { add(layer(detail, visibility = 1f, scrollY = 300)) }

        assertContentEquals(floatArrayOf(292f, 390f, 200f, -140f, 710f, 250f), blend(state))
    }

    @Test
    fun `a hidden or removed screen no longer pulls the lotuses`() {
        val hidden = layer(detail, visibility = 0f)
        val removed = layer(detail, visibility = 1f)
        val state = LotusBackdropState().apply {
            add(layer(today, visibility = 1f))
            add(hidden)
            add(removed)
            remove(removed)
        }

        assertContentEquals(floatArrayOf(214f, 96f, 200f, -120f, 566f, 250f), blend(state))
    }

    @Test
    fun `no visible screen leaves the blend empty`() {
        val state = LotusBackdropState().apply { add(layer(today, visibility = 0f)) }

        assertFalse(state.blend(FloatArray(LotusLayer.VALUE_COUNT), density))
    }

    @Test
    fun `lotuses sink as the night screen shows and come back as it leaves`() {
        var night = 0f
        val nightVisibility = { night }
        val state = LotusBackdropState().apply {
            add(layer(today, visibility = 1f))
            addNight(nightVisibility)
        }

        assertEquals(0f, state.sink())
        night = 1f
        assertEquals(0.5f, state.sink())
        state.removeNight(nightVisibility)
        assertEquals(0f, state.sink())
    }

    @Test
    fun `the night screen does not pull the lotus spot`() {
        val state = LotusBackdropState().apply {
            add(layer(today, visibility = 0.25f))
            addNight { 0.75f }
        }

        assertEquals(0.75f, state.sink())
        assertContentEquals(floatArrayOf(214f, 96f, 200f, -120f, 566f, 250f), blend(state))
    }
}
