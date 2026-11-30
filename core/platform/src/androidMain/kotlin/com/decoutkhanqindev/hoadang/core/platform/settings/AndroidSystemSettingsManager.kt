package com.decoutkhanqindev.hoadang.core.platform.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log

class AndroidSystemSettingsManager(private val context: Context) : SystemSettingsManager, Tag {
    private val packageUri: Uri
        get() = Uri.fromParts(SCHEME_PACKAGE, context.packageName, null)

    override fun openNotificationSettings() {
        start(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }

    override fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            start(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri))
        } else {
            openAppSettings()
        }
    }

    override fun openAppSettings() {
        start(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
    }

    override fun openEmail(to: String, subject: String, body: String): Boolean = start(
        Intent(Intent.ACTION_SENDTO, Uri.parse(MAILTO))
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
            .putExtra(Intent.EXTRA_SUBJECT, subject)
            .putExtra(Intent.EXTRA_TEXT, body)
    )

    override fun openUrl(url: String): Boolean {
        val uri = Uri.parse(url)
        if (uri.scheme !in WEB_SCHEMES) {
            log(tag).w { "Refused to open a non web url" }
            return false
        }
        return start(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun start(intent: Intent): Boolean = try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (e: ActivityNotFoundException) {
        log(tag).w(e) { "No app can handle ${intent.action}" }
        false
    }

    companion object {
        private const val SCHEME_PACKAGE = "package"
        private const val MAILTO = "mailto:"
        private val WEB_SCHEMES = setOf("http", "https")
    }
}
