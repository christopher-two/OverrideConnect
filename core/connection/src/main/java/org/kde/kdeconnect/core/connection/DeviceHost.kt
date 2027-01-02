/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

/** A host name or IP address with a valid format. */
@JvmInline
value class DeviceHost private constructor(val value: String) {

    override fun toString(): String = value

    companion object {
        private val validHost = Regex("^[0-9A-Za-z.:%_-]+$")

        fun parse(text: String): DeviceHost? = if (validHost.matches(text)) DeviceHost(text) else null
    }
}
