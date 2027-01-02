/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import android.util.Log
import kotlinx.serialization.json.Json

/** Turns the back stacks into text and back, so that they outlive the process. */
class NavigationStateSaver(
    private val rootNavigator: RootNavigator,
    private val mainNavigator: MainNavigator,
) {

    fun save(): String = Json.encodeToString(
        NavigationSnapshot(root = rootNavigator.backStack.value, main = mainNavigator.state.value)
    )

    /** Text that can't be read, such as that of another version, leaves the back stacks as they are. */
    fun restore(saved: String) {
        try {
            val snapshot = Json.decodeFromString<NavigationSnapshot>(saved)
            rootNavigator.restore(snapshot.root)
            mainNavigator.restore(snapshot.main)
        } catch (e: IllegalArgumentException) { // SerializationException is one of these
            Log.w(TAG, "Couldn't restore the navigation", e)
        }
    }

    private companion object {
        const val TAG = "NavigationStateSaver"
    }
}
