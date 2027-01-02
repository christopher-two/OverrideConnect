plugins {
    `kotlin-dsl`
}

dependencies {
    // Those that apply them bring their own
    compileOnly(libs.android.gradleApi)
    compileOnly(libs.asm)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "org.kde.kdeconnect.build.android-application"
            implementationClass = "org.kde.kdeconnect.build.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "org.kde.kdeconnect.build.android-library"
            implementationClass = "org.kde.kdeconnect.build.AndroidLibraryConventionPlugin"
        }
        register("compose") {
            id = "org.kde.kdeconnect.build.compose"
            implementationClass = "org.kde.kdeconnect.build.ComposeConventionPlugin"
        }
        register("feature") {
            id = "org.kde.kdeconnect.build.feature"
            implementationClass = "org.kde.kdeconnect.build.FeatureConventionPlugin"
        }
        register("testing") {
            id = "org.kde.kdeconnect.build.testing"
            implementationClass = "org.kde.kdeconnect.build.TestingConventionPlugin"
        }
        register("sshdFixes") {
            id = "org.kde.kdeconnect.build.sshd-fixes"
            implementationClass = "org.kde.kdeconnect.build.SshdFixesConventionPlugin"
        }
        register("signingExtras") {
            id = "org.kde.kdeconnect.build.signing-extras"
            implementationClass = "org.kde.kdeconnect.build.SigningExtrasConventionPlugin"
        }
    }
}
