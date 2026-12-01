package com.decoutkhanqindev.hoadang.core.platform.settings

import com.decoutkhanqindev.hoadang.core.common.Tag
import com.decoutkhanqindev.hoadang.core.common.log
import platform.Foundation.NSURL
import platform.Foundation.NSURLComponents
import platform.Foundation.NSURLQueryItem
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenNotificationSettingsURLString
import platform.UIKit.UIApplicationOpenSettingsURLString

class IosSystemSettingsManager : SystemSettingsManager, Tag {
    override fun openNotificationSettings() {
        open(NSURL.URLWithString(UIApplicationOpenNotificationSettingsURLString))
    }

    override fun openExactAlarmSettings() {
        openAppSettings()
    }

    override fun openAppSettings() {
        open(NSURL.URLWithString(UIApplicationOpenSettingsURLString))
    }

    override fun openEmail(to: String, subject: String, body: String): Boolean {
        val components = NSURLComponents().apply {
            scheme = MAILTO
            path = to
            queryItems = listOf(
                NSURLQueryItem.queryItemWithName(QUERY_SUBJECT, subject),
                NSURLQueryItem.queryItemWithName(QUERY_BODY, body),
            )
        }
        return open(components.URL)
    }

    override fun openUrl(url: String): Boolean {
        val nsUrl = NSURL.URLWithString(url)
        if (nsUrl?.scheme?.lowercase() !in WEB_SCHEMES) {
            log(tag).w { "Refused to open a non web url" }
            return false
        }
        return open(nsUrl)
    }

    private fun open(url: NSURL?): Boolean {
        if (url == null) {
            log(tag).w { "Invalid url" }
            return false
        }
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any?>()) { isOpened ->
            if (!isOpened) log(tag).w { "No app can open the url" }
        }
        return true
    }

    companion object {
        private const val MAILTO = "mailto"
        private const val QUERY_SUBJECT = "subject"
        private const val QUERY_BODY = "body"
        private val WEB_SCHEMES = setOf("http", "https")
    }
}
