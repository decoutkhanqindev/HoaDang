plugins {
    id("hoadang.kmp.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:common"))
                implementation(libs.kotlinx.datetime)
            }
        }
    }
}
