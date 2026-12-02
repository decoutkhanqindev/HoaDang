package com.decoutkhanqindev.hoadang.shared

import android.content.BroadcastReceiver
import android.content.Intent
import android.view.View
import com.decoutkhanqindev.hoadang.core.domain.scheduler.ReminderScheduler
import com.decoutkhanqindev.hoadang.core.platform.AndroidActivityBridge
import com.decoutkhanqindev.hoadang.core.platform.BackupFileRequester
import com.decoutkhanqindev.hoadang.core.platform.NotificationPermissionRequester
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

object AndroidEntryPoints {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private inline fun <reified T : Any> get(): T = KoinPlatform.getKoin().get()

    fun attachActivity(view: View, notificationPermission: NotificationPermissionRequester, backupFiles: BackupFileRequester) {
        get<AndroidActivityBridge>().attach(view, notificationPermission, backupFiles)
    }

    fun detachActivity(view: View) {
        get<AndroidActivityBridge>().detach(view)
    }

    fun onActivityResumed() {
        get<AndroidActivityBridge>().onResume()
    }

    fun onAppOpened() {
        scope.launch { get<ReminderScheduler>().reschedule() }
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

    fun rescheduleReminders(result: BroadcastReceiver.PendingResult) {
        scope.launch {
            try {
                get<ReminderScheduler>().reschedule()
            } finally {
                result.finish()
            }
        }
    }
}
