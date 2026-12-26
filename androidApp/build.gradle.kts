plugins {
    id("hoadang.android.application")
}

android {
    namespace = "com.decoutkhanqindev.hoadang"

    defaultConfig {
        applicationId = "com.decoutkhanqindev.hoadang"
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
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
