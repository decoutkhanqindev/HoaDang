package com.decoutkhanqindev.hoadang.core.platform.appinfo

interface AppInfoManager {
    val versionName: String
    val versionCode: Long
    val osVersion: String
    val isIos: Boolean
    val privacyPolicyUrl: String? get() = PRIVACY_POLICY_URL.ifEmpty { null }
    val feedbackEmail: String? get() = FEEDBACK_EMAIL.ifEmpty { null }
    val storeUrl: String?

    companion object {
        const val PRIVACY_POLICY_URL = "https://decoutkhanqindev.github.io/HoaDang/privacy-policy.html"
        const val FEEDBACK_EMAIL = "m1nk17n9032101@gmail.com"
    }
}
