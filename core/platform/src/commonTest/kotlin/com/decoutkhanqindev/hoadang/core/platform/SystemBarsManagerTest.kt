package com.decoutkhanqindev.hoadang.core.platform

import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SystemBarsManagerTest {
    @Test
    fun `no owner means a light background`() {
        assertFalse(SystemBarsManager().isDarkBackground.value)
    }

    @Test
    fun `one dark owner makes the background dark`() {
        val manager = SystemBarsManager()
        manager.setDarkBackground("meditation", isDark = true)
        assertTrue(manager.isDarkBackground.value)
    }

    @Test
    fun `the background stays dark while another owner is still dark`() {
        val manager = SystemBarsManager()
        manager.setDarkBackground("theme", isDark = true)
        manager.setDarkBackground("meditation", isDark = true)
        manager.setDarkBackground("meditation", isDark = false)
        assertTrue(manager.isDarkBackground.value)
        manager.setDarkBackground("theme", isDark = false)
        assertFalse(manager.isDarkBackground.value)
    }

    @Test
    fun `clearing an owner that never was dark changes nothing`() {
        val manager = SystemBarsManager()
        manager.setDarkBackground("reader", isDark = false)
        assertFalse(manager.isDarkBackground.value)
    }

    @Test
    fun `setting the same owner twice needs one clear`() {
        val manager = SystemBarsManager()
        manager.setDarkBackground("reader", isDark = true)
        manager.setDarkBackground("reader", isDark = true)
        manager.setDarkBackground("reader", isDark = false)
        assertFalse(manager.isDarkBackground.value)
    }
}
