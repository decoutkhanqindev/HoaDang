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
}
