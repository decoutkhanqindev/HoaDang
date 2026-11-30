package com.decoutkhanqindev.hoadang

import android.app.Application
import com.decoutkhanqindev.hoadang.shared.initKoin

class HoaDangApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(this, notificationIcon = R.drawable.ic_launcher_monochrome)
    }
}
