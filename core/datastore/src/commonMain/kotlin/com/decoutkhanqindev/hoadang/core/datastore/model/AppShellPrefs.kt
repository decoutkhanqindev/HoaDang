package com.decoutkhanqindev.hoadang.core.datastore.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class AppShellPrefs(
    val isOnboardingDone: Boolean = false,
    val interest: String = "both",
    val isAnalyticsEnabled: Boolean = true,
    val lastOpenedVersion: String = "",
    val reminderCardHiddenUntil: LocalDate? = null,
    val lastExportedAt: LocalDate? = null
) {
    companion object {
        val DEFAULT = AppShellPrefs()
    }
}
