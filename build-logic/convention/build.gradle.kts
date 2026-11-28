plugins {
    `kotlin-dsl`
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("hoadangKmpLibrary") {
            id = "hoadang.kmp.library"
            implementationClass = "KmpLibraryConventionPlugin"
        }
        register("hoadangKmpCompose") {
            id = "hoadang.kmp.compose"
            implementationClass = "KmpComposeConventionPlugin"
        }
        register("hoadangKmpFeature") {
            id = "hoadang.kmp.feature"
            implementationClass = "KmpFeatureConventionPlugin"
        }
        register("hoadangAndroidApplication") {
            id = "hoadang.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
    }
}
