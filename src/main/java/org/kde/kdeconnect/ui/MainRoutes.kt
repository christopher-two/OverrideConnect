/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Destinations of the main single-activity Navigation 3 flow. */
@Serializable
sealed interface MainDestination : NavKey

@Serializable
data object OverviewDestination : MainDestination

@Serializable
data object SettingsDestination : MainDestination

@Serializable
data object AboutDestination : MainDestination

@Serializable
data class DeviceDestination(val deviceId: String) : MainDestination

/** The media player of a device, on top of its screen. */
@Serializable
data class PlayerDestination(val deviceId: String, val playerName: String) : MainDestination

fun NavBackStack<NavKey>.navigateOverview() {
    clear()
    add(OverviewDestination)
}

fun NavBackStack<NavKey>.navigateDevice(deviceId: String) {
    val destination = DeviceDestination(deviceId)
    if (lastOrNull() == destination) return
    popToOverviewIfPresent()
    add(destination)
}

fun NavBackStack<NavKey>.navigateSettings() {
    if (lastOrNull() == SettingsDestination) return
    popToOverviewIfPresent()
    add(SettingsDestination)
}

fun NavBackStack<NavKey>.navigateAbout() {
    if (lastOrNull() == AboutDestination) return
    popToOverviewIfPresent()
    add(AboutDestination)
}

/**
 * Pushes [destination] unless it is already on top, mirroring the previous
 * `launchSingleTop = true` behavior used for intent/notification navigation.
 */
fun NavBackStack<NavKey>.pushSingleTop(destination: MainDestination) {
    if (lastOrNull() != destination) {
        add(destination)
    }
}

private fun NavBackStack<NavKey>.popToOverviewIfPresent() {
    val overviewIndex = indexOf(OverviewDestination)
    if (overviewIndex >= 0) {
        while (size > overviewIndex + 1) {
            removeAt(lastIndex)
        }
    }
}
