package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReaderIndex
import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.reader.ReadingPositionUiModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReaderIndexTest {
    private val index = ReaderIndex(listOf(2, 13, 0, 1))

    @Test
    fun `F08-1 a saved place returns to the same paragraph after the font size changes`() {
        val read = index.positionAt(itemIndex = 16, scrollOffset = 340, itemSize = 1_000)
        assertEquals(ReadingPositionUiModel(partIndex = 1, paragraphIndex = 12, fraction = 3_400), read)
        val stored = ReadingPositionUiModel.of(read.partIndex, read.offset)
        assertEquals(read, stored)
        assertEquals(16, index.itemIndexOf(stored))
        assertEquals(340, stored.scrollOffset(itemSize = 1_000))
        assertEquals(510, stored.scrollOffset(itemSize = 1_500))
    }

    @Test
    fun `items count one title per part plus its paragraphs`() {
        assertEquals(16, index.paragraphTotal)
        assertEquals(20, index.itemCount)
        assertEquals(0, index.itemIndexOf(ReadingPositionUiModel.START))
        assertEquals(3, index.itemIndexOf(ReadingPositionUiModel.partStart(1)))
        assertEquals(17, index.itemIndexOf(ReadingPositionUiModel(partIndex = 2, paragraphIndex = 4, fraction = 10)))
        assertEquals(19, index.itemIndexOf(ReadingPositionUiModel(partIndex = 9, paragraphIndex = 40, fraction = 0)))
    }

    @Test
    fun `a title row or a place above the list reads as the start of its part`() {
        assertEquals(ReadingPositionUiModel.START, index.positionAt(itemIndex = -1, scrollOffset = 0, itemSize = 100))
        assertEquals(ReadingPositionUiModel.partStart(1), index.positionAt(itemIndex = 3, scrollOffset = 50, itemSize = 100))
        assertEquals(ReadingPositionUiModel.partStart(2), index.positionAt(itemIndex = 17, scrollOffset = 0, itemSize = 100))
        assertEquals(ReadingPositionUiModel(partIndex = 3, paragraphIndex = 0, fraction = 0), index.positionAt(itemIndex = 19, scrollOffset = 0, itemSize = 0))
        assertTrue(ReadingPositionUiModel.START.isStart)
    }

    @Test
    fun `progress counts the paragraphs read so far`() {
        assertEquals(0f, index.progress(ReadingPositionUiModel.START))
        assertEquals(2f / 16, index.progress(ReadingPositionUiModel.partStart(1)))
        assertEquals(15f / 16, index.progress(ReadingPositionUiModel(partIndex = 1, paragraphIndex = 12, fraction = 0)))
        assertEquals(1f, index.progress(ReadingPositionUiModel(partIndex = 3, paragraphIndex = 0, fraction = 1)))
        assertEquals(0f, ReaderIndex(emptyList()).progress(ReadingPositionUiModel.START))
    }

    @Test
    fun `a damaged stored offset never goes below the start`() {
        assertEquals(ReadingPositionUiModel.START, ReadingPositionUiModel.of(partIndex = -3, offset = -40))
        assertEquals(0, ReadingPositionUiModel(partIndex = 0, paragraphIndex = 0, fraction = 500).scrollOffset(itemSize = -10))
    }
}
