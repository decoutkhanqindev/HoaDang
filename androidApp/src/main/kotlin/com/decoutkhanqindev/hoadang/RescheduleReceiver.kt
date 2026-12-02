package com.decoutkhanqindev.hoadang

import android.content.BroadcastReceiver
import android.content.Context
import android.app.AlarmManager
import android.content.Intent
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints

class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESCHEDULE_ACTIONS) return
        AndroidEntryPoints.rescheduleAlarms(goAsync())
    }

    companion object {
        private val RESCHEDULE_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
