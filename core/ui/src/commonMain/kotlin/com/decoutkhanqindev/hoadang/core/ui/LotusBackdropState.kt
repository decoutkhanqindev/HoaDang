package com.decoutkhanqindev.hoadang.core.ui

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Density

class LotusBackdropState {
    private val layers = mutableStateListOf<LotusLayer>()
    private val nights = mutableStateListOf<() -> Float>()

    internal fun add(layer: LotusLayer) {
        layers.add(layer)
    }

    internal fun remove(layer: LotusLayer) {
        layers.remove(layer)
    }

    internal fun addNight(visibility: () -> Float) {
        nights.add(visibility)
    }

    internal fun removeNight(visibility: () -> Float) {
        nights.remove(visibility)
    }

    internal fun sink(): Float {
        if (nights.isEmpty()) return 0f
        var day = 0f
        for (index in layers.indices) day += layers[index].visibility().coerceAtLeast(0f)
        var night = 0f
        for (index in nights.indices) night += nights[index]().coerceAtLeast(0f)
        val total = day + night
        return if (total <= 0f) 0f else night / total
    }

    internal fun blend(into: FloatArray, density: Density): Boolean {
        into.fill(0f)
        var total = 0f
        for (index in layers.indices) {
            val layer = layers[index]
            val weight = layer.visibility()
            if (weight <= 0f) continue
            layer.accumulate(into, weight, density)
            total += weight
        }
        if (total <= 0f) return false
        for (index in into.indices) into[index] /= total
        return true
    }
}

internal class LotusLayer(
    val spot: () -> LotusSpot,
    val scrollY: () -> Int,
    val visibility: () -> Float,
) {
    fun accumulate(into: FloatArray, weight: Float, density: Density) {
        val spot = spot()
        val scroll = scrollY().toFloat()
        with(density) {
            into[RED_X] += weight * spot.redX.toPx()
            into[RED_Y] += weight * (spot.redY.toPx() - scroll)
            into[RED_SIZE] += weight * spot.redSize.toPx()
            into[BLUE_X] += weight * spot.blueX.toPx()
            into[BLUE_Y] += weight * (spot.blueY.toPx() - scroll)
            into[BLUE_SIZE] += weight * spot.blueSize.toPx()
        }
    }

    companion object {
        const val RED_X = 0
        const val RED_Y = 1
        const val RED_SIZE = 2
        const val BLUE_X = 3
        const val BLUE_Y = 4
        const val BLUE_SIZE = 5
        const val VALUE_COUNT = 6
    }
}

val LocalLotusBackdropState = staticCompositionLocalOf<LotusBackdropState?> { null }
