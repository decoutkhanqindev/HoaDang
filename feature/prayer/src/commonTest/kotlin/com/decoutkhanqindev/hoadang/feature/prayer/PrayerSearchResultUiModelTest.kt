package com.decoutkhanqindev.hoadang.feature.prayer

import com.decoutkhanqindev.hoadang.feature.prayer.presentation.model.prayer.PrayerSearchResultUiModel.Companion.matchRangesOf
import kotlin.test.Test
import kotlin.test.assertEquals

class PrayerSearchResultUiModelTest {
    @Test
    fun `a whole phrase typed without accents marks the accented title`() {
        assertEquals(listOf(0..11), matchRangesOf("Văn khấn rằm", "van khan ram"))
        assertEquals(listOf(0..11), matchRangesOf("Văn khấn rằm", "VĂN KHẤN RẰM"))
    }

    @Test
    fun `separate words are marked where each word starts`() {
        assertEquals(listOf(4..7, 23..25), matchRangesOf("Văn khấn Thần Tài ngày rằm", "khan ram"))
        assertEquals(listOf(0..2, 4..7), matchRangesOf("Văn khấn", "van xyz khan"))
    }

    @Test
    fun `overlapping words merge and letters inside a word are not marked`() {
        assertEquals(listOf(4..7), matchRangesOf("Văn khấn", "kha khan"))
        assertEquals(emptyList(), matchRangesOf("Văn khấn", "an"))
        assertEquals(emptyList(), matchRangesOf("Văn khấn", "  "))
    }
}
