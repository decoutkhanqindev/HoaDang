package com.decoutkhanqindev.hoadang.core.database

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FtsMatchQueryTest {
    @Test
    fun `chu dai bi produces quoted prefix terms`() {
        assertEquals("\"chu\"* \"dai\"* \"bi\"*", ftsMatchQuery("chu dai bi"))
    }

    @Test
    fun `extra whitespace is trimmed and collapsed`() {
        assertEquals("\"chu\"* \"dai\"* \"bi\"*", ftsMatchQuery("  chu   dai  bi  "))
    }

    @Test
    fun `punctuation and hyphens split words`() {
        assertEquals("\"dai\"* \"bi\"* \"chu\"*", ftsMatchQuery("dai-bi, chu"))
    }

    @Test
    fun `numbers are preserved`() {
        assertEquals("\"kinh\"* \"108\"*", ftsMatchQuery("kinh 108"))
    }

    @Test
    fun `empty string returns null`() {
        assertNull(ftsMatchQuery(""))
    }

    @Test
    fun `whitespace only returns null`() {
        assertNull(ftsMatchQuery("   "))
    }

    @Test
    fun `punctuation only returns null`() {
        assertNull(ftsMatchQuery("---, .!"))
    }

    @Test
    fun `title query limits every term to the title column`() {
        assertEquals(
            "title_folded : \"chu\"* title_folded : \"dai\"* title_folded : \"bi\"*",
            ftsTitleMatchQuery(" chu-dai  bi "),
        )
    }

    @Test
    fun `title query without words returns null`() {
        assertNull(ftsTitleMatchQuery("---, .!"))
    }
}
