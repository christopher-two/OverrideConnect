/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2021 Ilmaz Gumerov <ilmaz1309@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.clipboard

import android.os.Build
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.kde.kdeconnect_tp.BuildConfig

/**
 * Finds out that the clipboard has changed since Android 10, which doesn't tell the apps that aren't on screen.
 * It writes an error in the log of the system instead, that can be read with the permission READ_LOGS.
 */
internal class ClipboardLogWatcher(private val onClipboardChanged: () -> Unit) {

    /** Doesn't return while the log can be read. */
    @WorkerThread
    fun watch() {
        try {
            val process = Runtime.getRuntime().exec(arrayOf("logcat", "-T", now(), clipboardErrors(), "*:S"))
            process.inputStream.bufferedReader().forEachLine { line ->
                if (line.contains(BuildConfig.APPLICATION_ID)) onClipboardChanged()
            }
        } catch (e: IOException) {
            // The clipboard can still be sent by hand
            Log.w(TAG, "Couldn't read the log", e)
        }
    }

    // Listen only ClipboardService errors after now
    private fun now(): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())

    private fun clipboardErrors(): String =
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.VANILLA_ICE_CREAM) "E ClipboardService" else "ClipboardService:E"

    private companion object {
        const val TAG = "ClipboardLogWatcher"
    }
}
