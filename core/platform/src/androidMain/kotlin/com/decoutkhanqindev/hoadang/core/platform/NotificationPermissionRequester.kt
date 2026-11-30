package com.decoutkhanqindev.hoadang.core.platform

interface NotificationPermissionRequester {
    fun shouldShowRationale(): Boolean

    suspend fun request(): Boolean
}
