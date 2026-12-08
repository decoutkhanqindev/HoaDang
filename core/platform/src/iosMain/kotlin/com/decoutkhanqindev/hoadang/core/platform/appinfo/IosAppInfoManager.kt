package com.decoutkhanqindev.hoadang.core.platform.appinfo

import platform.Foundation.NSBundle

class IosAppInfoManager : AppInfoManager {
    override val versionName: String =
        NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: ""

    override val versionCode: Long =
        (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.toLongOrNull() ?: 0L
}
