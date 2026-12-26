package com.decoutkhanqindev.hoadang

import android.app.Application
import android.content.res.Configuration
import com.decoutkhanqindev.hoadang.shared.AndroidEntryPoints
import com.decoutkhanqindev.hoadang.shared.initKoin

class HoaDangApplication : Application() {
    private var lastFontScale = 1f

    override fun onCreate() {
        super.onCreate()
        lastFontScale = resources.configuration.fontScale
        initKoin(this, notificationIcon = R.drawable.ic_stat_hoadang)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.fontScale != lastFontScale) {
            lastFontScale = newConfig.fontScale
            AndroidEntryPoints.refreshWidgets()
        }
    }
}
