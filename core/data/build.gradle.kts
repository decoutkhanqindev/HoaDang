plugins {
    id("hoadang.kmp.library")
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:domain"))
                implementation(project(":core:database"))
                implementation(project(":core:datastore"))
                implementation(project(":core:content"))
                implementation(project(":core:calendar"))
                implementation(project(":core:common"))
            }
        }
    }
}
