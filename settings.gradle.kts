pluginManagement {
    includeBuild("build-logic")
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://jitpack.io")
        }
    }
}

rootProject.name = "override-connect"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// The app is the root project: src
include(":core:common")
include(":core:connection")
include(":core:designsystem")
include(":core:device")
include(":core:network")
include(":core:picture")
include(":core:protocol")
include(":core:security")
include(":core:testing")
include(":core:ui")

include(":plugins")

include(":feature:about")
include(":feature:customdevices")
include(":feature:device")
include(":feature:devicelist")
include(":feature:findmyphone")
include(":feature:media")
include(":feature:navigation")
include(":feature:pluginlist")
include(":feature:pluginsettings")
include(":feature:presenter")
include(":feature:remoteinput")
include(":feature:runcommand")
include(":feature:settings")
include(":feature:share")
include(":feature:trustednetworks")
