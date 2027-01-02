/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.core.content.edit
import com.univocity.parsers.common.TextParsingException
import com.univocity.parsers.csv.CsvParser
import com.univocity.parsers.csv.CsvParserSettings
import java.io.IOException
import java.io.Reader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.network.HttpClient

/** Finds out the commercial name of the phone, as Android only tells its model. */
class DeviceNameFetcher(
    private val localDevice: LocalDevice,
    private val preferences: SharedPreferences,
    private val httpClient: HttpClient,
    dispatchers: AppDispatchers,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private var fetchJob: Job? = null

    /** Does nothing if the phone already has a name, or if it was already looked for. */
    @Synchronized
    fun fetchIfNeeded() {
        if (isNotNeeded() || fetchJob?.isActive == true) return
        fetchJob = scope.launch { fetch() }
    }

    private fun isNotNeeded(): Boolean =
        preferences.contains(LocalDevice.KEY_DEVICE_NAME_PREFERENCE) || preferences.getBoolean(KEY_FETCHED, false)

    private suspend fun fetch() {
        try {
            val name = httpClient.read(DEVICE_DATABASE) { findName(it.reader(Charsets.UTF_16)) }
            if (name == null) {
                Log.e(TAG, "Didn't find a device name for ${Build.MODEL}")
            } else {
                Log.i(TAG, "Got device name: $name")
                // Places that display the name should be listening to this change and update it
                localDevice.rename(name)
            }
            // Mark that as done so we don't try again even if we don't end up finding a name.
            preferences.edit { putBoolean(KEY_FETCHED, true) }
        } catch (e: IOException) {
            Log.w(TAG, "Couldn't download the device names", e)
        } catch (e: TextParsingException) {
            Log.w(TAG, "Couldn't read the device names", e)
        }
    }

    private fun findName(database: Reader): String? {
        val settings = CsvParserSettings().apply { isHeaderExtractionEnabled = true }
        return CsvParser(settings).iterate(database)
            .firstOrNull { it.size > MODEL_COLUMN && Build.MODEL.equals(it[MODEL_COLUMN], ignoreCase = true) }
            ?.get(NAME_COLUMN)
    }

    private companion object {
        const val TAG = "DeviceNameFetcher"
        const val DEVICE_DATABASE = "https://storage.googleapis.com/play_public/supported_devices.csv"
        const val KEY_FETCHED = "device_name_downloaded_preference"
        const val NAME_COLUMN = 1
        const val MODEL_COLUMN = 3
    }
}
