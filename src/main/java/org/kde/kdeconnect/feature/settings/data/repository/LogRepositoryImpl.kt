/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.data.repository

import android.content.Context
import android.os.Build
import androidx.core.net.toUri
import org.kde.kdeconnect.feature.settings.domain.repository.LogRepository
import org.kde.kdeconnect_tp.BuildConfig

class LogRepositoryImpl(private val context: Context) : LogRepository {

    override fun exportTo(destination: String) {
        val output = context.contentResolver.openOutputStream(destination.toUri()) ?: return
        output.writer(Charsets.UTF_8).use { writer ->
            writer.write("Override Connect ${BuildConfig.VERSION_NAME}\n")
            writer.write("Android ${Build.VERSION.RELEASE} (${Build.MANUFACTURER} ${Build.MODEL})\n")
            val process = Runtime.getRuntime().exec(arrayOf("logcat", "-d"))
            process.inputStream.reader(Charsets.UTF_8).use { it.copyTo(writer) }
        }
    }
}
