/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.build

import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import java.io.File
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Puts next to the signed app what is needed to read its crashes. */
class SigningExtrasConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                // When the "Generate Signed APK/Bundle" wizard is used, copy the source map to the output directory
                val variantName = variant.name
                val capitalized = variantName.replaceFirstChar { it.uppercase() }
                // The 'android.injected.apk.location' property is only set when using the wizard
                val apkLocation = target.providers.gradleProperty("android.injected.apk.location")
                // Plain task with doLast (no declared outputs) so we don't clash with AGP tasks that also write into the
                // destination folder (e.g. createReleaseApkListingFileRedirect writing output-metadata.json).
                val mappingFile = target.layout.buildDirectory.file("outputs/mapping/$variantName/mapping.txt")
                val nativeSymbolsFile = target.layout.buildDirectory.file("outputs/native-debug-symbols/$variantName/native-debug-symbols.zip")
                val destDir = apkLocation.map { File(it, variantName) }
                val copyExtras = target.tasks.register("copySigningExtraOutputs$capitalized") {
                    description = "Copies R8 mapping.txt and native-debug-symbols.zip next to the signed $variantName APK/bundle."
                    onlyIf { apkLocation.isPresent }
                    doLast {
                        val dest = destDir.get().apply { mkdirs() }
                        val mapping = mappingFile.get().asFile
                        if (mapping.exists()) mapping.copyTo(File(dest, "mapping.txt"), overwrite = true)
                        val symbols = nativeSymbolsFile.get().asFile
                        if (symbols.exists()) symbols.copyTo(File(dest, "native-debug-symbols.zip"), overwrite = true)
                    }
                }
                target.tasks.matching { it.name == "assemble$capitalized" || it.name == "bundle$capitalized" }
                    .configureEach { finalizedBy(copyExtras) }
            }
        }
    }
}
