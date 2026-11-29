import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.get
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("hoadang.kmp.library")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                extensions.configure<KotlinMultiplatformAndroidLibraryExtension>("android") {
                    androidResources.enable = true
                }

                sourceSets["commonMain"].dependencies {
                    implementation(libs.library("compose-runtime"))
                    implementation(libs.library("compose-foundation"))
                    implementation(libs.library("compose-ui"))
                    implementation(libs.library("compose-components-resources"))
                    implementation(libs.library("compose-ui-tooling-preview"))
                }

                sourceSets["commonTest"].dependencies {
                    implementation(libs.library("compose-ui-test"))
                }

                sourceSets["androidHostTest"].resources.srcDir(rootDir.resolve("config/robolectric"))
                sourceSets["androidHostTest"].dependencies {
                    implementation(libs.library("robolectric"))
                    implementation(libs.library("androidx-compose-ui-test-junit4"))
                    implementation(libs.library("androidx-compose-ui-test-manifest"))
                    implementation(libs.library("androidx-test-core"))
                    implementation(libs.library("androidx-test-ext-junit"))
                    implementation(libs.library("junit"))
                }
            }

            extensions.configure<ComposeExtension> {
                (this as ExtensionAware).extensions.configure<ResourcesExtension> {
                    packageOfResClass = "$hoadangNamespace.resources"
                }
            }

            val toolchains = extensions.getByType<JavaToolchainService>()
            tasks.withType<Test>().configureEach {
                javaLauncher.set(toolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
            }

            configurations.matching { it.name == "androidRuntimeClasspath" }.configureEach {
                target.dependencies.addProvider(name, libs.library("compose-ui-tooling"))
            }
        }
    }
}
