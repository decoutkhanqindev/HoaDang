package com.decoutkhanqindev.hoadang.core.platform.permission

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.withContextCatching
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSNotificationCenter
import platform.UIKit.UIApplicationDidBecomeActiveNotification
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatus
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusNotDetermined
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume

class IosPermissionManager : PermissionManager, Tag {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    private val _notification = MutableStateFlow(PermissionStatus.DENIED)
    override val notification: StateFlow<PermissionStatus> = _notification.asStateFlow()

    override val exactAlarm: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()

    init {
        scope.launch { refresh() }
        NSNotificationCenter.defaultCenter.addObserverForName(UIApplicationDidBecomeActiveNotification, null, null) {
            scope.launch { refresh() }
        }
    }

    override suspend fun requestNotification(): PermissionStatus {
        if (currentStatus() == UNAuthorizationStatusNotDetermined) {
            withContextCatching(
                context = Dispatchers.Default,
                block = { requestAuthorization() },
                catch = { throwable -> log(tag).e(throwable) { "Notification permission request failed" } },
            )
        }
        refresh()
        return _notification.value
    }

    private suspend fun refresh() {
        _notification.value = withContextCatching(
            context = Dispatchers.Default,
            block = { statusOf(currentStatus()) },
            catch = { throwable ->
                log(tag).e(throwable) { "Notification permission read failed" }
                _notification.value
            },
        )
    }

    private suspend fun currentStatus(): UNAuthorizationStatus = suspendCancellableCoroutine { continuation ->
        center.getNotificationSettingsWithCompletionHandler { settings ->
            continuation.resume(settings?.authorizationStatus ?: UNAuthorizationStatusNotDetermined)
        }
    }

    private suspend fun requestAuthorization() = suspendCancellableCoroutine { continuation ->
        center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { _, error ->
            if (error != null) log(tag).w { "Notification permission error: ${error.localizedDescription}" }
            continuation.resume(Unit)
        }
    }

    private fun statusOf(status: UNAuthorizationStatus): PermissionStatus = when (status) {
        UNAuthorizationStatusAuthorized,
        UNAuthorizationStatusProvisional,
        UNAuthorizationStatusEphemeral,
        -> PermissionStatus.GRANTED
        UNAuthorizationStatusNotDetermined -> PermissionStatus.DENIED
        else -> PermissionStatus.BLOCKED
    }
}
