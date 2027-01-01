/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Whoever takes part in a conversation: a phone number, an email address... */
@JvmInline
value class Address(val address: String) {
    fun toJson(): JsonObject = buildJsonObject { put(ADDRESS, address) }

    override fun toString() = address

    companion object {
        const val ADDRESS = "address"
    }
}
