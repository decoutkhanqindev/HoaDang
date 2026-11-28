import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.get
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class KmpFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("hoadang.kmp.compose")
            }

            extensions.configure<KotlinMultiplatformExtension> {
                sourceSets["commonMain"].dependencies {
                    implementation(project(":core:domain"))
                    implementation(project(":core:ui"))
                    implementation(project(":core:designsystem"))
                    implementation(project(":core:navigation"))
                    implementation(project(":core:common"))
                    implementation(project(":core:datastore"))
                    implementation(project(":core:platform"))
                    implementation(libs.library("koin-compose-viewmodel"))
                    implementation(libs.library("lifecycle-viewmodel-compose"))
                    implementation(libs.library("lifecycle-runtime-compose"))
                }
            }
        }
    }
}
