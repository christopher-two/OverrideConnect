/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.util.Log
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Reads what comes in the requests of the computer. What isn't as it should be is left out. */
internal object MessageRequestJson {
    private const val TAG = "MessageRequestJson"

    /**
     * The structure of the input is expected to be as follows:
     * [
     *   {
     *     "fileName": <String>             // Name of the file
     *     "base64EncodedFile": <String>    // Base64 encoded file
     *     "mimeType": <String>             // File type (eg: image/jpg, video/mp4 etc.)
     *   },
     *   ...
     * ]
     */
    fun readAttachments(json: JsonArray): List<Attachment> = read(json) { element ->
        Attachment(
            partID = -1,
            mimeType = element.getString("mimeType"),
            base64EncodedFile = element.getString("base64EncodedFile"),
            uniqueIdentifier = element.getString("fileName"),
        )
    }

    fun readAddresses(json: JsonArray): List<Address> = read(json) { Address(it.getString(Address.ADDRESS)) }

    private fun <T> read(json: JsonArray, parse: (JsonElement) -> T): List<T> = json.mapNotNull { element ->
        try {
            parse(element)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Unexpected type of element", e)
            null
        } catch (e: NoSuchElementException) {
            Log.e(TAG, "The element lacks something", e)
            null
        }
    }

    private fun JsonElement.getString(key: String): String = jsonObject.getValue(key).jsonPrimitive.content
}
