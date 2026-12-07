package com.decoutkhanqindev.hoadang.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class VnTextTest {
    @Test
    fun `foldVietnamese converts Chu Dai Bi to chu dai bi`() {
        assertEquals("chu dai bi", "Chú Đại Bi".foldVietnamese())
    }

    @Test
    fun `foldVietnamese collapses whitespace and trims`() {
        assertEquals("van khan", "  Văn   khấn ".foldVietnamese())
    }

    @Test
    fun `foldVietnamese handles NFD normalized text`() {
        assertEquals("ngo", "Ngo\u0323".foldVietnamese())
        assertEquals("ong do", "O\u0302\u0300ng \u0111o\u0323\u0302".foldVietnamese())
    }

    @Test
    fun `foldVietnamese collapses non-breaking spaces and tabs`() {
        assertEquals("van khan", "V\u0103n\u00a0\tkh\u1ea5n".foldVietnamese())
    }

    @Test
    fun `foldVietnamese converts DUONG to duong`() {
        assertEquals("duong", "ĐƯỜNG".foldVietnamese())
    }

    @Test
    fun `foldVietnamese handles mixed Vietnamese text`() {
        assertEquals("nguyen van an", "Nguyễn Văn An".foldVietnamese())
    }

    @Test
    fun `foldedMatchRanges marks a whole phrase typed without accents on the accented title`() {
        assertEquals(listOf(0..11), "Văn khấn rằm".foldedMatchRanges("van khan ram"))
        assertEquals(listOf(0..11), "Văn khấn rằm".foldedMatchRanges("VĂN KHẤN RẰM"))
    }

    @Test
    fun `foldedMatchRanges marks separate words where each word starts`() {
        assertEquals(listOf(4..7, 23..25), "Văn khấn Thần Tài ngày rằm".foldedMatchRanges("khan ram"))
        assertEquals(listOf(0..2, 4..7), "Văn khấn".foldedMatchRanges("van xyz khan"))
    }

    @Test
    fun `foldedMatchRanges merges overlapping words and skips letters inside a word`() {
        assertEquals(listOf(4..7), "Văn khấn".foldedMatchRanges("kha khan"))
        assertEquals(emptyList(), "Văn khấn".foldedMatchRanges("an"))
        assertEquals(emptyList(), "Văn khấn".foldedMatchRanges("  "))
    }
}
