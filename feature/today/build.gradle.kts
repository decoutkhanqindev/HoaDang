plugins {
    id("hoadang.kmp.feature")
}

kotlin {
    sourceSets {
        commonTest {
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
