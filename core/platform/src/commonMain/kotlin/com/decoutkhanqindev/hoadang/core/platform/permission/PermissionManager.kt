package com.decoutkhanqindev.hoadang.core.platform.permission

import kotlinx.coroutines.flow.StateFlow

interface PermissionManager {
    val notification: StateFlow<PermissionStatus>
    val exactAlarm: StateFlow<Boolean>

    suspend fun requestNotification(): PermissionStatus
}
