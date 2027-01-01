/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.provider.Telephony

/**
 * Turns a row of the table of MMS into a [Message]. Its text, files and addresses are somewhere else.
 * Original implementation from https://stackoverflow.com/a/6446831/3723163
 */
internal class MmsParser(context: Context) {

    private val contentReader = MmsContentReader(context)
    private val addressReader = MmsAddressReader(context)

    fun parse(row: Map<String, String?>, userPhoneNumbers: List<LocalPhoneNumber>): Message {
        val uID = row[Telephony.Mms._ID]?.toLongOrNull() ?: 0L
        val content = contentReader.read(uID)
        val addresses = addressReader.read(uID, userPhoneNumbers)
        return Message(
            addresses = addresses,
            body = content.text.orEmpty(),
            // Canonicalize the date field
            // SMS uses epoch milliseconds, MMS uses epoch seconds. Standardize on milliseconds.
            date = (row[Telephony.Mms.DATE]?.toLongOrNull() ?: 0L) * 1000,
            type = typeOf(row[Telephony.Mms.MESSAGE_BOX]?.toIntOrNull() ?: 0),
            read = row[Telephony.Mms.READ]?.toIntOrNull() ?: 0,
            threadID = row[Telephony.Mms.THREAD_ID]?.toLongOrNull()?.let(::ThreadID) ?: ThreadID.invalidThreadId,
            uID = uID,
            event = eventOf(hasText = content.text != null, addressCount = addresses.size),
            subscriptionID = row[Telephony.Mms.SUBSCRIPTION_ID]?.toIntOrNull() ?: 0,
            attachments = content.attachments,
        )
    }

    /** Determine whether the message was in- our out- bound */
    private fun typeOf(messageBox: Int): Int = when (messageBox) {
        Telephony.Mms.MESSAGE_BOX_INBOX -> Telephony.Sms.MESSAGE_TYPE_INBOX
        Telephony.Mms.MESSAGE_BOX_SENT -> Telephony.Sms.MESSAGE_TYPE_SENT
        // As an undocumented feature, it looks like the values of Mms.MESSAGE_BOX_* are the same
        // as Sms.MESSAGE_TYPE_* of the same type. So by default let's just use the value we've got.
        // This includes things like drafts, which are a far-distant plan to support
        else -> messageBox
    }

    private fun eventOf(hasText: Boolean, addressCount: Int): Int {
        val textFlag = if (hasText) Message.EVENT_TEXT_MESSAGE else Message.EVENT_UNKNOWN
        // It looks like addresses[0] is always the sender of the message and
        // following addresses are recipient(s)
        // This usually means the addresses list is at least 2 long, but there are cases (special
        // telco service messages) where it is not (only 1 long in that case, just the "sender")
        val targetFlag = if (addressCount >= 2) Message.EVENT_MULTI_TARGET else Message.EVENT_UNKNOWN
        return textFlag or targetFlag
    }
}
