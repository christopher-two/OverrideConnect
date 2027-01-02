import com.github.jk1.license.render.ReportRenderer
import com.github.jk1.license.render.TextReportRenderer
import java.util.Properties
import org.gradle.api.artifacts.component.ModuleComponentIdentifier

buildscript {
    dependencies {
        classpath(libs.android.gradlePlugin)
        classpath(libs.kotlin.gradlePlugin)
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.dependencyLicenseReport)
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kdeconnect.androidApplication)
    alias(libs.plugins.kdeconnect.compose)
    alias(libs.plugins.kdeconnect.signingExtras)
    alias(libs.plugins.kdeconnect.sshdFixes)
    alias(libs.plugins.kdeconnect.testing)
}

val licenseResDir = "$projectDir/build/dependency-license-res"

// The film and series screens need a key for The Movie Database, which stays out of the repository:
// "tmdb.apiKey" in local.properties, or the TMDB_API_KEY environment variable. Without it they are hidden.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun catalogSetting(name: String, variable: String, default: String): String {
    val value = providers.gradleProperty(name).orNull
        ?: localProperties.getProperty(name)
        ?: providers.environmentVariable(variable).orNull
        ?: default
    return "\"" + value.trim().replace("\\", "\\\\").replace("\"", "\\\"") + "\""
}

val catalogApiUrl = "https://api.themoviedb.org/3"
val catalogImageUrl = "https://image.tmdb.org/t/p"

android {
    namespace = "org.kde.kdeconnect_tp"
    defaultConfig {
        applicationId = "org.kde.kdeconnect_tp"
        versionCode = 13708
        versionName = "1.37.8"
        buildConfigField("String", "TMDB_API_KEY", catalogSetting("tmdb.apiKey", "TMDB_API_KEY", ""))
        buildConfigField("String", "TMDB_API_URL", "\"$catalogApiUrl\"")
        buildConfigField("String", "TMDB_IMAGE_URL", "\"$catalogImageUrl\"")
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
    buildFeatures {
        buildConfig = true
    }

    sourceSets.getByName("main") {
        res.directories += licenseResDir
    }

    androidResources {
        generateLocaleConfig = true
    }

    packaging {
        resources {
            merges += listOf("META-INF/DEPENDENCIES", "META-INF/LICENSE", "META-INF/LICENSE.md", "META-INF/NOTICE")
        }
    }
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }
    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            // Debug builds can be pointed at a stand-in service to test against
            buildConfigField("String", "TMDB_API_URL", catalogSetting("tmdb.apiUrl", "TMDB_API_URL", catalogApiUrl))
            buildConfigField("String", "TMDB_IMAGE_URL", catalogSetting("tmdb.imageUrl", "TMDB_IMAGE_URL", catalogImageUrl))
        }
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
        }
    }
    lint {
        // The permissions and the texts of the modules only make sense with those of the app
        checkDependencies = true
        // The texts missing in a language show in English, so they are reported without failing the build
        warning += "MissingTranslation"
    }
}

dependencies {
    // This is the only module that knows all the others, and connects them
    implementation(projects.core.common)
    implementation(projects.core.connection)
    implementation(projects.core.designsystem)
    implementation(projects.core.device)
    implementation(projects.core.network)
    implementation(projects.core.picture)
    implementation(projects.core.protocol)
    implementation(projects.core.security)
    implementation(projects.core.ui)
    implementation(projects.plugins)
    implementation(projects.feature.about)
    implementation(projects.feature.customdevices)
    implementation(projects.feature.device)
    implementation(projects.feature.devicelist)
    implementation(projects.feature.findmyphone)
    implementation(projects.feature.media)
    implementation(projects.feature.navigation)
    implementation(projects.feature.pluginlist)
    implementation(projects.feature.pluginsettings)
    implementation(projects.feature.presenter)
    implementation(projects.feature.remoteinput)
    implementation(projects.feature.runcommand)
    implementation(projects.feature.settings)
    implementation(projects.feature.share)
    implementation(projects.feature.trustednetworks)

    // Dependency injection, which only the app has
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.compose)
    implementation(libs.koin.compose.viewmodel)

    implementation(libs.android.smsmms) // The manifest has its receiver and its service
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.ktor.client.okhttp) // The same engine that Coil uses
    implementation(libs.slf4j.handroid)
}

// The libraries that the app and its modules bring, without the modules: the report can't read them
androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val runtime = variant.runtimeConfiguration
        configurations.register("licensedLibraries") {
            isCanBeConsumed = false
            isTransitive = false
            runtime.attributes.keySet().forEach { key ->
                @Suppress("UNCHECKED_CAST")
                attributes.attributeProvider(key as Attribute<Any>, provider { runtime.attributes.getAttribute(key) })
            }
            withDependencies {
                runtime.incoming.resolutionResult.allComponents
                    .mapNotNull { it.id as? ModuleComponentIdentifier }
                    .forEach { add(project.dependencies.create("${it.group}:${it.module}:${it.version}")) }
            }
        }
    }
}

licenseReport {
    projects = arrayOf(project) // It has what all the modules use
    configurations = arrayOf("licensedLibraries", "coreLibraryDesugaring")
    renderers = arrayOf<ReportRenderer>(TextReportRenderer())
}

tasks.named("generateLicenseReport") {
    val outputFile = file("$licenseResDir/raw/license")
    val inputFiles = files(
        layout.projectDirectory.file("COPYING"),
        layout.buildDirectory.file("reports/dependency-license/THIRD-PARTY-NOTICES.txt")
    )
    outputs.file(outputFile)
    doLast {
        outputFile.apply {
            parentFile.mkdirs()
            writeText(inputFiles.joinToString(separator = "\n") { it.readText() })
        }
    }
}

tasks.named("preBuild") {
    dependsOn("generateLicenseReport")
}

tasks.withType<Test>().configureEach {
    // The tests in `architecture` read the sources themselves, so a change in any of them runs the tests again
    val sources = fileTree(projectDir) {
        include("src/**", "core/**", "feature/**", "plugins/**", "build-logic/**", "*.gradle.kts")
        // One by one, because the code of build-logic is in a package called build
        exclude("core/*/build/**", "feature/*/build/**", "plugins/build/**")
        exclude("build-logic/build/**", "build-logic/conventions/build/**", "build-logic/.*/**", "src/test/**")
    }
    inputs.files(sources).withPropertyName("sources").withPathSensitivity(PathSensitivity.RELATIVE)
}
