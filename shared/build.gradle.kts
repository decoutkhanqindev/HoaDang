plugins {
    id("hoadang.kmp.compose")
}

kotlin {
    android {
        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:common"))
                implementation(project(":core:calendar"))
                implementation(project(":core:domain"))
                implementation(project(":core:database"))
                implementation(project(":core:datastore"))
                implementation(project(":core:content"))
                implementation(project(":core:data"))
                implementation(project(":core:platform"))
                implementation(project(":core:designsystem"))
                implementation(project(":core:ui"))
                implementation(project(":core:navigation"))
                implementation(project(":feature:onboarding"))
                implementation(project(":feature:today"))
                implementation(project(":feature:calendar"))
                implementation(project(":feature:occasion"))
                implementation(project(":feature:prayer"))
                implementation(project(":feature:practice"))
                implementation(project(":feature:sutra"))
                implementation(project(":feature:meditation"))
                implementation(project(":feature:settings"))
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.compose.viewmodel)
                implementation(libs.navigation3.ui)
                implementation(libs.lifecycle.viewmodel.navigation3)
            }
        }
        getByName("androidDeviceTest") {
            dependencies {
                implementation(libs.androidx.test.core)
                implementation(libs.androidx.test.ext.junit)
                implementation(libs.androidx.test.runner)
                implementation(libs.junit)
                implementation(libs.kotlin.test)
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }
}
