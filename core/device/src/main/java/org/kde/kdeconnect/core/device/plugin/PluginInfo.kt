/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.plugin

import kotlin.reflect.KClass


class PluginInfo private constructor(
    val displayName: String,
    val description: String,
    val isEnabledByDefault: Boolean,
    val hasSettings: Boolean,
    val listenToUnpaired: Boolean,
    val keepAliveWhenUnreachable: Boolean,
    supportedPacketTypes: Array<String>,
    outgoingPacketTypes: Array<String>,
    val pluginClass: KClass<out Plugin>,
) {
    internal constructor(p: Plugin) : this(p.displayName, p.description,
        p.isEnabledByDefault, p.hasSettings, p.listenToUnpairedDevices, p.keepAliveWhenUnreachable,
        p.supportedPacketTypes, p.outgoingPacketTypes, p::class)

    val supportedPacketTypes: Set<String> = supportedPacketTypes.toSet()
    val outgoingPacketTypes: Set<String> = outgoingPacketTypes.toSet()
}
