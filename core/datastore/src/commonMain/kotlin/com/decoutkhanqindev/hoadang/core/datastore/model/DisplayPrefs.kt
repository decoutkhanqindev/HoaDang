package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.serialization.Serializable

@Serializable
data class DisplayPrefs(
    val fontLevel: String = "normal",
    val themeMode: String = "system",
    val readerBackground: String = "light",
    val readerFontStep: Int = 2,
    val readerLineSpacing: String = "wide",
    val isKeepScreenOnWhileReading: Boolean = true,
    val isHapticEnabled: Boolean = true
) {
    companion object {
        val DEFAULT = DisplayPrefs()
    }
}
