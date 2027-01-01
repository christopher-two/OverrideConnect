/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.protocol

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** The on-the-wire representation of a packet */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
internal class SerializedPacket(
    val id: Long = 0,
    val type: String,
    val body: JsonObject,
    @EncodeDefault(EncodeDefault.Mode.NEVER) // omit instead of writing null, peers check for the key's presence
    val payloadSize: Long? = null,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val payloadTransferInfo: JsonObject? = null,
)
