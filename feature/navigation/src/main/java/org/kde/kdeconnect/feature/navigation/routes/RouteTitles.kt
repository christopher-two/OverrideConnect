/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.routes

import androidx.annotation.StringRes
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.navigation.R

/** Title of the screens whose title is always the same. The others give theirs to the shell. */
@get:StringRes
val RouteMain.titleRes: Int?
    get() = when (this) {
        RouteMain.Devices -> UiR.string.devices
        is RouteMain.PluginList -> R.string.plugins_title
        is RouteMain.RunCommand -> UiR.string.pref_plugin_runcommand
        is RouteMain.Presenter -> R.string.presenter_title
        is RouteMain.RemoteInput -> UiR.string.pref_plugin_mousepad
        is RouteMain.ComposeText -> R.string.compose_title
        is RouteMain.Bigscreen -> R.string.pref_plugin_bigscreen
        is RouteMain.Digitizer -> UiR.string.pref_plugin_digitizer
        RouteMain.TrustedNetworks -> R.string.trusted_networks
        RouteMain.CustomDevices -> R.string.custom_devices_title
        RouteMain.Settings -> R.string.settings
        RouteMain.Licenses -> R.string.licenses
        is RouteMain.Device, is RouteMain.PluginSettings, RouteMain.About -> null
    }

@get:StringRes
val RouteMain.subtitleRes: Int?
    get() = when (this) {
        RouteMain.CustomDevices -> R.string.custom_devices_subtitle
        is RouteMain.ComposeText -> R.string.compose_subtitle
        else -> null
    }

/** The header of the about screen is its title, so it has no bar. */
val RouteMain.hasTopBar: Boolean
    get() = this != RouteMain.About
