plugins {
    id("hoadang.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:common"))
                implementation(libs.compose.material3)
                implementation(libs.haze)
                implementation(libs.haze.blur)
                implementation(libs.compottie.lite)
            }
        }
    }
}

compose.resources {
    publicResClass = true
}
