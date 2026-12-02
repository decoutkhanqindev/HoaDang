package com.decoutkhanqindev.hoadang.shared

import android.content.BroadcastReceiver
import android.content.Intent
import android.view.View
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.mp.KoinPlatform
import kotlin.time.Clock

object AndroidEntryPoints {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private inline fun <reified T : Any> get(): T = KoinPlatform.getKoin().get()

    fun attachActivity(
        view: View,
        notificationPermission: NotificationPermissionRequester,
        backupFiles: BackupFileRequester,
        imagePicker: ImagePickRequester,
    ) {
        get<AndroidActivityBridge>().attach(view, notificationPermission, backupFiles, imagePicker)
    }

    fun detachActivity(view: View) {
        get<AndroidActivityBridge>().detach(view)
    }

    fun onActivityResumed() {
        get<AndroidActivityBridge>().onResume()
    }

    fun onAppOpened() {
        scope.launch { rescheduleAll() }
        scope.launch { get<PortraitManager>().cleanTemp() }
    }

    fun showReminder(intent: Intent, result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                get<AndroidReminderManager>().show(intent)
            } finally {
                result.finish()
            }
        }
    }

    fun rescheduleAlarms(result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                rescheduleAll()
            } finally {
                result.finish()
            }
        }
    }

    fun handleBell(intent: Intent, result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                val bells = get<AndroidBellManager>()
                if (bells.isSkipToday(intent)) {
                    get<SkipMindfulnessBellsUseCase>()(Clock.System.todayIn(TimeZone.currentSystemDefault()))
                        .onSuccess { bells.dismissMindfulness() }
                        .onFailure { throwable -> log(TAG).e(throwable) { "Skip mindfulness bells failed" } }
                } else {
                    bells.ring(intent)
                }
            } finally {
                result.finish()
            }
        }
    }

    private suspend fun rescheduleAll() {
        get<ReminderScheduler>().reschedule()
        get<BellScheduler>().reschedule()
        get<WidgetUpdater>().refresh()
    }

    private const val TAG = "AndroidEntryPoints"
}
