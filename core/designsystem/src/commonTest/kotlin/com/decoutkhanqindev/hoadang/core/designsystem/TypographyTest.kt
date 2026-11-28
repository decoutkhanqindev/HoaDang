package com.decoutkhanqindev.hoadang.core.designsystem

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.decoutkhanqindev.hoadang.core.designsystem.theme.AppFonts
import com.decoutkhanqindev.hoadang.core.designsystem.theme.appTypography
import kotlin.test.Test
import kotlin.test.assertEquals

class TypographyTest {
    private val fonts = AppFonts(
        spectral = FontFamily.Serif,
        archivo = FontFamily.SansSerif,
        anton = FontFamily.Monospace,
    )
    private val typography = appTypography(fonts)

    @Test
    fun `appTypography DisplayLarge has correct Spectral 700 38 48`() {
        assertEquals(fonts.spectral, typography.displayLarge.fontFamily)
        assertEquals(FontWeight.Bold, typography.displayLarge.fontWeight)
        assertEquals(38.sp, typography.displayLarge.fontSize)
        assertEquals(48.sp, typography.displayLarge.lineHeight)
    }

    @Test
    fun `appTypography BodyLarge has correct Archivo 400 16 22`() {
        assertEquals(fonts.archivo, typography.bodyLarge.fontFamily)
        assertEquals(FontWeight.Normal, typography.bodyLarge.fontWeight)
        assertEquals(16.sp, typography.bodyLarge.fontSize)
        assertEquals(22.sp, typography.bodyLarge.lineHeight)
    }

    @Test
    fun `appTypography Number150 is the biggest Number row`() {
        assertEquals(fonts.anton, typography.number150.fontFamily)
        assertEquals(150.sp, typography.number150.fontSize)
        assertEquals(132.sp, typography.number150.lineHeight)
    }

    @Test
    fun `Eyebrow is LabelMediumSemiBold with 0_06 em letter spacing`() {
        assertEquals(typography.labelMediumSemiBold.copy(letterSpacing = 0.06.em), typography.eyebrow)
    }
}
