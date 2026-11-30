package com.decoutkhanqindev.hoadang.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.decoutkhanqindev.hoadang.core.datastore.DataStoreManager
import com.decoutkhanqindev.hoadang.core.designsystem.theme.Theme
import com.decoutkhanqindev.hoadang.core.navigation.LaunchTarget
import com.decoutkhanqindev.hoadang.shared.navigation.AppNavDisplay
import org.koin.compose.koinInject

@Composable
fun App(launchTarget: LaunchTarget? = null) {
    val dataStoreManager: DataStoreManager = koinInject()
    val displayPrefs by dataStoreManager.display.collectAsStateWithLifecycle()
    val display = displayPrefs ?: return

    Theme(
        isDark = when (display.themeMode) {
            "dark" -> true
            "light" -> false
            else -> isSystemInDarkTheme()
        },
        fontScaleFactor = when (display.fontLevel) {
            "large" -> 1.15f
            "xlarge" -> 1.3f
            else -> 1f
        },
    ) {
        AppNavDisplay(launchTarget)
    }
}
