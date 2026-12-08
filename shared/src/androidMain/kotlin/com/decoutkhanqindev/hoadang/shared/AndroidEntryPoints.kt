package com.decoutkhanqindev.hoadang.shared

import android.content.BroadcastReceiver
import android.content.Intent
import android.view.View
import com.decoutkhanqindev.hoadang.core.common.Analytics
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.settings.ObserveAppShellSettingsUseCase
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import com.decoutkhanqindev.hoadang.core.platform.widget.AndroidWidgetManager
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView
import com.decoutkhanqindev.hoadang.shared.widget.toWidgetView
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.mp.KoinPlatform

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

    fun trackLaunch(intent: Intent) {
        trackAfterSettingsRead(intent.launchEvents())
    }

    fun trackWidget(event: String, type: String) {
        trackAfterSettingsRead(listOf(event to mapOf(PARAM_TYPE to type)))
    }

    private fun trackAfterSettingsRead(events: List<Pair<String, Map<String, Any?>>>) {
        scope.launch {
            suspendRunCatching { get<ObserveAppShellSettingsUseCase>()().first() }
                .onSuccess { events.forEach { (event, params) -> get<Analytics>().track(event, params) } }
                .onFailure { throwable -> log(TAG).w(throwable) { "Read settings before tracking failed" } }
        }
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

    fun refreshWidgets(result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                get<WidgetUpdater>().refresh()
            } finally {
                result.finish()
            }
        }
    }

    suspend fun widgetView(type: String): WidgetView? = get<AndroidWidgetManager>().snapshot()?.toWidgetView(type)

    fun widgetViews(type: String): Flow<WidgetView?> =
        get<AndroidWidgetManager>().snapshots.filterNotNull().map { it.toWidgetView(type) }

    private suspend fun rescheduleAll() {
        get<ReminderScheduler>().reschedule()
        get<BellScheduler>().reschedule()
        get<WidgetUpdater>().refresh()
    }

    const val EVENT_WIDGET_ADDED = "widget_added"
    const val EVENT_WIDGET_REMOVED = "widget_removed"
    private const val PARAM_TYPE = "type"
    private const val TAG = "AndroidEntryPoints"
}
