package com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader

class ReaderIndex(private val paragraphCounts: List<Int>) {
    private val titleItems = IntArray(paragraphCounts.size)
    private val paragraphsBefore = IntArray(paragraphCounts.size)
    val paragraphTotal: Int
    val itemCount: Int

    init {
        var item = 0
        var paragraphs = 0
        paragraphCounts.forEachIndexed { part, count ->
            titleItems[part] = item
            paragraphsBefore[part] = paragraphs
            item += 1 + count
            paragraphs += count
        }
        paragraphTotal = paragraphs
        itemCount = item
    }

    fun itemIndexOf(position: ReadingPositionUiModel): Int {
        if (paragraphCounts.isEmpty()) return 0
        val part = position.partIndex.coerceIn(0, paragraphCounts.lastIndex)
        val count = paragraphCounts[part]
        if (position.isPartStart || count == 0) return titleItems[part]
        return titleItems[part] + 1 + position.paragraphIndex.coerceIn(0, count - 1)
    }

    fun positionAt(itemIndex: Int, scrollOffset: Int, itemSize: Int): ReadingPositionUiModel {
        if (paragraphCounts.isEmpty() || itemIndex < 0) return ReadingPositionUiModel.START
        val part = partAt(itemIndex)
        val local = itemIndex - titleItems[part]
        if (local == 0) return ReadingPositionUiModel.partStart(part)
        val fraction = if (itemSize > 0) {
            (scrollOffset.toLong() * ReadingPositionUiModel.FRACTION_SCALE / itemSize).toInt()
        } else {
            0
        }
        return ReadingPositionUiModel(
            partIndex = part,
            paragraphIndex = (local - 1).coerceIn(0, lastParagraph(part)),
            fraction = fraction.coerceIn(0, ReadingPositionUiModel.FRACTION_SCALE - 1),
        )
    }

    fun progress(position: ReadingPositionUiModel): Float {
        if (paragraphTotal == 0) return 0f
        val part = position.partIndex.coerceIn(0, paragraphCounts.lastIndex)
        val read = if (position.isPartStart || paragraphCounts[part] == 0) {
            paragraphsBefore[part]
        } else {
            paragraphsBefore[part] + position.paragraphIndex.coerceIn(0, lastParagraph(part)) + 1
        }
        return read.toFloat() / paragraphTotal
    }

    private fun lastParagraph(part: Int): Int = (paragraphCounts[part] - 1).coerceAtLeast(0)

    private fun partAt(itemIndex: Int): Int {
        var low = 0
        var high = titleItems.lastIndex
        while (low < high) {
            val mid = (low + high + 1) / 2
            if (titleItems[mid] <= itemIndex) low = mid else high = mid - 1
        }
        return low
    }
}
