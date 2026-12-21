plugins {
    id("hoadang.android.application")
}

android {
    namespace = "com.decoutkhanqindev.hoadang"

    defaultConfig {
        applicationId = "com.decoutkhanqindev.hoadang"
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":core:platform"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.lifecycle.runtime.compose)
}
