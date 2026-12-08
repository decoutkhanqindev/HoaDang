package com.decoutkhanqindev.hoadang

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints

class WidgetMidnightReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidEntryPoints.refreshWidgets(goAsync())
    }
}
