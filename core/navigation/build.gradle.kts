plugins {
    id("hoadang.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                api(libs.navigation3.ui)
                implementation(libs.kotlinx.serialization.json)
            }
        }
    }
}
