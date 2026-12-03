package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

data class ReadingPositionUiModel(
    val partIndex: Int,
    val paragraphIndex: Int,
    val fraction: Int,
) {
    val offset: Int get() = paragraphIndex * FRACTION_SCALE + fraction.coerceIn(0, FRACTION_SCALE - 1)

    val isPartStart: Boolean get() = paragraphIndex == 0 && fraction == 0

    val isStart: Boolean get() = partIndex == 0 && isPartStart

    fun scrollOffset(itemSize: Int): Int = (itemSize.coerceAtLeast(0).toLong() * fraction.coerceIn(0, FRACTION_SCALE - 1) / FRACTION_SCALE).toInt()

    companion object {
        const val FRACTION_SCALE = 10_000
        val START = ReadingPositionUiModel(partIndex = 0, paragraphIndex = 0, fraction = 0)

        fun of(partIndex: Int, offset: Int) = ReadingPositionUiModel(
            partIndex = partIndex.coerceAtLeast(0),
            paragraphIndex = offset.coerceAtLeast(0) / FRACTION_SCALE,
            fraction = offset.coerceAtLeast(0) % FRACTION_SCALE,
        )

        fun partStart(partIndex: Int) = ReadingPositionUiModel(partIndex = partIndex, paragraphIndex = 0, fraction = 0)
    }
}
