pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HoaDang"

include(":androidApp")
include(":shared")
include(":core:common")
include(":core:calendar")
include(":core:domain")
include(":core:database")
include(":core:datastore")
include(":core:content")
include(":core:data")
include(":core:platform")
include(":core:designsystem")
include(":core:ui")
include(":core:navigation")
include(":feature:onboarding")
include(":feature:today")
include(":feature:calendar")
include(":feature:occasion")
include(":feature:prayer")
include(":feature:practice")
include(":feature:sutra")
include(":feature:meditation")
include(":feature:settings")
