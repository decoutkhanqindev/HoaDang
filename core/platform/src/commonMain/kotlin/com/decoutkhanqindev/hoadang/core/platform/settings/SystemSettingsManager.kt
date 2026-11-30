package com.decoutkhanqindev.hoadang.core.platform.settings

interface SystemSettingsManager {
    fun openNotificationSettings()

    fun openExactAlarmSettings()

    fun openAppSettings()

    fun openEmail(to: String, subject: String, body: String): Boolean

    fun openUrl(url: String): Boolean
}
