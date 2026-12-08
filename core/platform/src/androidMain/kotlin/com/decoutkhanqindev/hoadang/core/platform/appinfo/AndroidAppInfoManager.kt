package com.decoutkhanqindev.hoadang.core.platform.appinfo

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log

class AndroidAppInfoManager(context: Context) : AppInfoManager, Tag {
    private val packageName: String = context.packageName

    private val packageInfo: PackageInfo? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.PackageInfoFlags.of(0),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }
    }.getOrElse { throwable ->
        log(tag).w(throwable) { "Failed to read package info" }
        null
    }

    override val versionName: String = packageInfo?.versionName ?: ""
    override val versionCode: Long = packageInfo?.longVersionCode ?: 0L
    override val osVersion: String = OS_NAME + Build.VERSION.RELEASE
    override val isIos: Boolean = false
    override val storeUrl: String = PLAY_STORE_URL_PREFIX + packageName

    companion object {
        const val OS_NAME = "Android "
        const val PLAY_STORE_URL_PREFIX = "https://play.google.com/store/apps/details?id="
    }
}
