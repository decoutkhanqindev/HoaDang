package com.decoutkhanqindev.hoadang.core.platform.permission

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.collectCatching
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AndroidPermissionManager(
    private val context: Context,
    private val bridge: AndroidActivityBridge,
) : PermissionManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val store = context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    private val _notification = MutableStateFlow(notificationStatus())
    override val notification: StateFlow<PermissionStatus> = _notification.asStateFlow()

    private val _exactAlarm = MutableStateFlow(canScheduleExactAlarms())
    override val exactAlarm: StateFlow<Boolean> = _exactAlarm.asStateFlow()

    init {
        scope.launch {
            bridge.resumes.collectCatching(
                block = { refresh() },
                catch = { throwable -> log(tag).e(throwable) { "Permission refresh failed" } },
            )
        }
    }

    override suspend fun requestNotification(): PermissionStatus {
        val requester = bridge.notificationPermission
        if (notificationStatus() == PermissionStatus.DENIED && requester != null) {
            requester.request()
            store.edit().putBoolean(KEY_NOTIFICATION_ASKED, true).apply()
        } else if (requester == null) {
            log(tag).w { "No activity attached, notification permission not requested" }
        }
        refresh()
        return _notification.value
    }

    private fun refresh() {
        _notification.value = notificationStatus()
        _exactAlarm.value = canScheduleExactAlarms()
    }

    private fun notificationStatus(): PermissionStatus = when {
        notificationManager.areNotificationsEnabled() -> PermissionStatus.GRANTED
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU -> PermissionStatus.BLOCKED
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED ->
            PermissionStatus.BLOCKED
        !store.getBoolean(KEY_NOTIFICATION_ASKED, false) -> PermissionStatus.DENIED
        bridge.notificationPermission?.shouldShowRationale() == true -> PermissionStatus.DENIED
        else -> PermissionStatus.BLOCKED
    }

    private fun canScheduleExactAlarms(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    companion object {
        private const val STORE_NAME = "platform_permissions"
        private const val KEY_NOTIFICATION_ASKED = "notification_asked"
    }
}
