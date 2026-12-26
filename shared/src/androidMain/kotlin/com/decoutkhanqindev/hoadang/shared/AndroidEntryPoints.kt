package com.decoutkhanqindev.hoadang.shared

import android.content.BroadcastReceiver
import android.content.Intent
import android.view.View
import com.decoutkhanqindev.hoadang.core.common.log
import com.decoutkhanqindev.hoadang.core.common.suspendRunCatching
import com.decoutkhanqindev.hoadang.core.domain.model.WidgetSnapshot
import com.decoutkhanqindev.hoadang.core.domain.scheduler.BellScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.domain.scheduler.WidgetUpdater
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.GetActiveMeditationUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.meditation.ObserveMeditationSettingsUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.occasion.PurgeOldOfferingChecksUseCase
import com.decoutkhanqindev.hoadang.core.domain.usecase.reminder.SkipMindfulnessBellsUseCase
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.ImagePickRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.core.platform.portrait.PortraitManager
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import com.decoutkhanqindev.hoadang.core.platform.screen.SystemBarsManager
import com.decoutkhanqindev.hoadang.core.platform.widget.AndroidWidgetManager
import com.decoutkhanqindev.hoadang.shared.widget.WidgetView
import com.decoutkhanqindev.hoadang.shared.widget.toWidgetView
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.koin.mp.KoinPlatform

object AndroidEntryPoints {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var previewedSnapshot: WidgetSnapshot? = null

    private inline fun <reified T : Any> get(): T = KoinPlatform.getKoin().get()

    val isDarkSystemBars: StateFlow<Boolean> get() = get<SystemBarsManager>().isDarkBackground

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
        track(intent.launchEvents())
    }

    fun trackWidget(event: String, type: String) {
        track(listOf(event to mapOf(PARAM_TYPE to type)))
    }

    private fun track(events: List<Pair<String, Map<String, Any?>>>) {
        scope.launch { trackAfterSettingsRead(events, get(), get()) }
    }

    fun onAppOpened() {
        scope.launch { rescheduleAll() }
        scope.launch { get<PortraitManager>().cleanTemp() }
        scope.launch {
            get<PurgeOldOfferingChecksUseCase>()(Clock.System.todayIn(TimeZone.currentSystemDefault()))
                .onFailure { throwable -> log(TAG).w(throwable) { "Purge old offering checks failed" } }
        }
    }

    fun showReminder(intent: Intent, result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                withTimeoutOrNull(RECEIVER_TIMEOUT_MILLIS) {
                    get<AndroidReminderManager>().show(intent)
                } ?: run { log(TAG).w { "showReminder timed out" } }
            } finally {
                result.finish()
            }
        }
    }

    fun rescheduleAlarms(result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                withTimeoutOrNull(RECEIVER_TIMEOUT_MILLIS) {
                    rescheduleAll()
                } ?: run { log(TAG).w { "rescheduleAlarms timed out" } }
            } finally {
                result.finish()
            }
        }
    }

    fun handleBell(intent: Intent, result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                withTimeoutOrNull(RECEIVER_TIMEOUT_MILLIS) {
                    val bells = get<AndroidBellManager>()
                    if (bells.isSkipToday(intent)) {
                        get<SkipMindfulnessBellsUseCase>()(Clock.System.todayIn(TimeZone.currentSystemDefault()))
                            .onSuccess { bells.dismissMindfulness() }
                            .onFailure { throwable -> log(TAG).e(throwable) { "Skip mindfulness bells failed" } }
                    } else {
                        bells.ring(intent)
                    }
                } ?: run { log(TAG).w { "handleBell timed out" } }
            } finally {
                result.finish()
            }
        }
    }

    fun refreshWidgets(result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                withTimeoutOrNull(RECEIVER_TIMEOUT_MILLIS) {
                    get<WidgetUpdater>().refresh()
                } ?: run { log(TAG).w { "refreshWidgets timed out" } }
            } finally {
                result.finish()
            }
        }
    }

    fun refreshWidgets() {
        scope.launch { get<WidgetUpdater>().refresh() }
    }

    fun publishWidgetPreviews(publish: suspend () -> Boolean) {
        scope.launch {
            suspendRunCatching {
                val snapshot = get<AndroidWidgetManager>().snapshot()
                if (snapshot != null && snapshot != previewedSnapshot && publish()) {
                    previewedSnapshot = snapshot
                }
            }
                .onFailure { throwable -> log(TAG).w(throwable) { "Publish widget previews failed" } }
        }
    }

    suspend fun widgetPreview(type: String): WidgetView? = get<AndroidWidgetManager>().snapshot()
        ?.let { it.copy(settings = it.settings.copy(styles = emptyMap())) }
        ?.toWidgetView(type)

    suspend fun widgetView(type: String): WidgetView? = get<AndroidWidgetManager>().snapshot()?.toWidgetView(type)

    fun widgetViews(type: String): Flow<WidgetView?> =
        get<AndroidWidgetManager>().snapshots.filterNotNull().map { it.toWidgetView(type) }

    private suspend fun rescheduleAll() {
        get<ReminderScheduler>().reschedule()
        get<BellScheduler>().reschedule()
        get<WidgetUpdater>().refresh()
        rescheduleSessionBells()
    }

    private suspend fun rescheduleSessionBells() {
        val session = get<GetActiveMeditationUseCase>()
            .invoke()
            .onFailure { e -> log(TAG).w(e) { "Read active meditation failed" } }
            .getOrNull()
        if (session == null || session.pausedAt != null) return
        val now = Clock.System.now()
        if (session.endAt() <= now) return
        val settings = suspendRunCatching { get<ObserveMeditationSettingsUseCase>()().first() }
            .onFailure { e -> log(TAG).w(e) { "Read meditation settings failed" } }
            .getOrNull() ?: return
        get<AndroidBellManager>().scheduleSessionBells(
            endAt = session.endAt(),
            durationMinutes = session.plannedSeconds / SECONDS_PER_MINUTE,
            intervalMinutes = session.intervalMinutes(settings),
            intervalBellId = settings.intervalBellId,
            endBellId = settings.endBellId,
        )
    }

    const val EVENT_WIDGET_ADDED = "widget_added"
    const val EVENT_WIDGET_REMOVED = "widget_removed"
    private const val PARAM_TYPE = "type"
    private const val TAG = "AndroidEntryPoints"
    private const val SECONDS_PER_MINUTE = 60
    private const val RECEIVER_TIMEOUT_MILLIS = 9_000L
}
