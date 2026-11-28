plugins {
    id("hoadang.kmp.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:common"))
                implementation(libs.androidx.datastore.preferences.core)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
    }
}
