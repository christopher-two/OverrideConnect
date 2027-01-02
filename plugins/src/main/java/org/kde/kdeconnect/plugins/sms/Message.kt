/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.provider.Telephony
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Represent a message and all of its interesting data columns
 * See https://developer.android.com/reference/android/provider/Telephony.TextBasedSmsColumns.html
 */
class Message(
    /** Contact information (phone number or otherwise) of the remote */
    private val addresses: List<Address>,
    val body: String,
    /** Date (Unix epoch millis) associated with the message */
    val date: Long,
    /** Compare with Telephony.TextBasedSmsColumns.MESSAGE_TYPE_* */
    private val type: Int,
    private val read: Int,
    private val threadID: ThreadID,
    /** Something which uniquely identifies this message */
    private val uID: Long,
    /**
     * A bitwise-or of the EVENT_* flags. Any events not supported by the receiving device should be ignored
     */
    private val event: Int,
    /** An ID which appears to identify a SIM card */
    private val subscriptionID: Int,
    /** Only the MMS can have them */
    private val attachments: List<Attachment>?,
) {
    fun toJsonObject(): JsonObject = buildJsonObject {
        put("addresses", JsonArray(addresses.map { it.toJson() }))
        put(Telephony.Sms.BODY, body)
        put(Telephony.Sms.DATE, date)
        put(Telephony.Sms.TYPE, type)
        put(Telephony.Sms.READ, read)
        put(Telephony.Sms.THREAD_ID, threadID.threadID)
        put(Telephony.Sms._ID, uID)
        put(Telephony.Sms.SUBSCRIPTION_ID, subscriptionID)
        put("event", event)
        if (attachments != null) {
            put("attachments", JsonArray(attachments.map { it.toJson() }))
        }
    }

    override fun toString() = body

    companion object {
        const val EVENT_UNKNOWN = 0x0 // The message was of some type we did not understand
        const val EVENT_TEXT_MESSAGE = 0x1 // This message has a "body" field which contains, human-readable text
        const val EVENT_MULTI_TARGET = 0x2 // Indicates that this message has multiple recipients
    }
}
