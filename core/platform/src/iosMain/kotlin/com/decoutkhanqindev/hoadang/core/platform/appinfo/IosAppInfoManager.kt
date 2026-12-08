package com.decoutkhanqindev.hoadang.core.platform.appinfo

import platform.Foundation.NSBundle
import platform.UIKit.UIDevice

class IosAppInfoManager : AppInfoManager {
    override val versionName: String =
        NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

    override val versionCode: Long =
        (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.toLongOrNull() ?: 0L

    override val osVersion: String = UIDevice.currentDevice.systemName + " " + UIDevice.currentDevice.systemVersion

    override val isIos: Boolean = true

    override val storeUrl: String? = if (APP_STORE_ID.isEmpty()) null else APP_STORE_URL_PREFIX + APP_STORE_ID

    companion object {
        const val APP_STORE_ID = ""
        const val APP_STORE_URL_PREFIX = "https://apps.apple.com/app/id"
    }
}
