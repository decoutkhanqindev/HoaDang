package com.decoutkhanqindev.hoadang

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.decoutkhanqindev.hoadang.core.platform.bell.AndroidBellManager
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints

class BellAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AndroidBellManager.ACTION_BELL) return
        AndroidEntryPoints.handleBell(intent, goAsync())
    }
}
