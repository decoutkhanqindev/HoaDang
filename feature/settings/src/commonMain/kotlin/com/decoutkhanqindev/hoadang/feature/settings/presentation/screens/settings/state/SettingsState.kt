package com.decoutkhanqindev.hoadang.feature.settings.presentation.screens.settings.state

import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.FontLevelValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.display.ThemeModeValue
import com.decoutkhanqindev.hoadang.feature.settings.presentation.model.settings.WidgetTypeValue
import kotlinx.datetime.LocalDate

data class SettingsState(
    val fontLevel: FontLevelValue = FontLevelValue.NORMAL,
    val themeMode: ThemeModeValue = ThemeModeValue.SYSTEM,
    val isNotificationBlocked: Boolean = false,
    val isMoonDaysEnabled: Boolean = false,
    val isOccasionsEnabled: Boolean = false,
    val isAnniversariesEnabled: Boolean = false,
    val isBellEnabled: Boolean = false,
    val widgetTypes: List<WidgetTypeValue> = emptyList(),
    val devoteeName: String? = null,
    val lastExportedAt: LocalDate? = null,
    val contentVersion: String? = null,
    val contentDate: LocalDate? = null,
    val isAnalyticsEnabled: Boolean = true,
    val appVersion: String = "",
)
