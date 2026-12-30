/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.preferences

import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Returns a version number that increments whenever any preference in [preferences] changes.
 * Reading the returned value in a composable makes it recompose when preferences are updated.
 */
@Composable
fun rememberPreferencesVersion(preferences: SharedPreferences): Int {
    var version by remember(preferences) { mutableIntStateOf(0) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            version++
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
    return version
}

@Composable
fun rememberBooleanPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Boolean,
): Boolean {
    val version = rememberPreferencesVersion(preferences)
    return remember(version, key, defaultValue) {
        preferences.getBoolean(key, defaultValue)
    }
}

@Composable
fun rememberIntPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: Int,
): Int {
    val version = rememberPreferencesVersion(preferences)
    return remember(version, key, defaultValue) {
        preferences.getInt(key, defaultValue)
    }
}

@Composable
fun rememberStringPreference(
    preferences: SharedPreferences,
    key: String,
    defaultValue: String,
): String {
    val version = rememberPreferencesVersion(preferences)
    return remember(version, key, defaultValue) {
        preferences.getString(key, defaultValue) ?: defaultValue
    }
}
