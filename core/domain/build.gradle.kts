plugins {
    id("hoadang.kmp.library")
}

val generateLunarMonthsFixture = tasks.register("generateLunarMonthsFixture") {
    val csv = layout.projectDirectory.file("src/commonTest/resources/lunar-months-1900-2100.csv")
    val outputDir = layout.buildDirectory.dir("generated/lunarMonthsFixture/kotlin")
    inputs.file(csv)
    outputs.dir(outputDir)
    doLast {
        val file = outputDir.get().file("com/decoutkhanqindev/hoadang/core/domain/calendar/LunarMonthsCsv.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            "package com.decoutkhanqindev.hoadang.core.domain.calendar\n\n" +
                "internal const val LUNAR_MONTHS_CSV = \"\"\"" + csv.asFile.readText() + "\"\"\"\n",
        )
    }
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":core:common"))
                api(libs.kotlinx.coroutines.core)
                api(libs.kotlinx.datetime)
            }
        }
        commonTest {
            kotlin.srcDir(generateLunarMonthsFixture)
            dependencies {
                implementation(libs.kotlinx.coroutines.test)
            }
        }
    }
}
