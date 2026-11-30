package com.decoutkhanqindev.hoadang

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.decoutkhanqindev.hoadang.core.platform.reminder.AndroidReminderManager
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AndroidReminderManager.ACTION_REMINDER) return
        AndroidEntryPoints.showReminder(intent, goAsync())
    }
}
