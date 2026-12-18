package com.decoutkhanqindev.hoadang.shared

import platform.UIKit.UIContentSizeCategoryAccessibilityExtraExtraExtraLarge
import platform.UIKit.UIContentSizeCategoryExtraSmall
import platform.UIKit.UIContentSizeCategoryLarge
import kotlin.test.Test
import kotlin.test.assertEquals

class SystemFontScaleTest {
    @Test
    fun `the default text size keeps the base scale`() {
        assertEquals(1f, fontScaleOf(UIContentSizeCategoryLarge))
    }

    @Test
    fun `the smallest and the largest sizes match the compose table`() {
        assertEquals(0.8f, fontScaleOf(UIContentSizeCategoryExtraSmall))
        assertEquals(1.8f, fontScaleOf(UIContentSizeCategoryAccessibilityExtraExtraExtraLarge))
    }

    @Test
    fun `an unknown or missing size falls back to the base scale`() {
        assertEquals(1f, fontScaleOf(null))
        assertEquals(1f, fontScaleOf("UICTContentSizeCategoryUnspecified"))
    }
}
