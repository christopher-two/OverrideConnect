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

/** A file of a message. In the ones that the computer sends it's whole, and in the ones of the phone only its thumbnail. */
class Attachment(
    private val partID: Long,
    val mimeType: String,
    val base64EncodedFile: String?,
    val uniqueIdentifier: String,
) {
    fun toJson(): JsonObject = buildJsonObject {
        put("part_id", partID)
        put("mime_type", mimeType)
        if (base64EncodedFile != null) {
            put("encoded_thumbnail", base64EncodedFile)
        }
        put("unique_identifier", uniqueIdentifier)
    }
}
