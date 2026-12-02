package com.decoutkhanqindev.hoadang.core.platform.reminder

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

internal fun Context.canPostNotifications(notificationManager: NotificationManager): Boolean {
    val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    return hasPermission && notificationManager.areNotificationsEnabled()
}

internal fun Context.openAppIntent(requestCode: Int, link: NotificationLink?): PendingIntent {
    val open = (packageManager.getLaunchIntentForPackage(packageName) ?: Intent())
        .setPackage(packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    link?.let { open.putExtra(NotificationLink.EXTRA_KEY, it.encode()) }
    return PendingIntent.getActivity(this, requestCode, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}
