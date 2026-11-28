import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.get
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.multiplatform")
                apply("com.android.kotlin.multiplatform.library")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                jvmToolchain(17)

                extensions.configure<KotlinMultiplatformAndroidLibraryExtension>("android") {
                    namespace = hoadangNamespace
                    compileSdk = libs.versionInt("androidCompileSdk")
                    minSdk = libs.versionInt("androidMinSdk")
                    withHostTest {
                        isIncludeAndroidResources = true
                    }
                }

                iosArm64()
                iosSimulatorArm64()

                sourceSets["commonTest"].dependencies {
                    implementation(libs.library("kotlin-test"))
                }
            }
        }
    }
}
