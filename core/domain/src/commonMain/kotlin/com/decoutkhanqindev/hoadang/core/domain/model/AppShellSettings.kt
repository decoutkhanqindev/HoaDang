package com.decoutkhanqindev.hoadang.core.domain.model

import kotlinx.datetime.LocalDate

data class AppShellSettings(
    val isOnboardingDone: Boolean,
    val isPracticeFirst: Boolean,
    val reminderCardHiddenUntil: LocalDate?,
    val isAnalyticsEnabled: Boolean,
    val lastExportedAt: LocalDate?,
)
