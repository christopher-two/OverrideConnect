/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.provider.Telephony

/** Turns a row of the table of SMS into a [Message]. */
internal class SmsParser {

    fun parse(row: Map<String, String?>): Message = Message(
        addresses = listOfNotNull(row[Telephony.Sms.ADDRESS]).map(::Address),
        body = row[Telephony.Sms.BODY].orEmpty(),
        date = row[Telephony.Sms.DATE]?.toLongOrNull() ?: 0L,
        type = row[Telephony.Sms.TYPE]?.toIntOrNull() ?: 0,
        read = row[Telephony.Sms.READ]?.toIntOrNull() ?: 0,
        threadID = row[Telephony.Sms.THREAD_ID]?.toLongOrNull()?.let(::ThreadID) ?: ThreadID.invalidThreadId,
        uID = row[Telephony.Sms._ID]?.toLongOrNull() ?: 0L,
        event = Message.EVENT_TEXT_MESSAGE,
        subscriptionID = row[Telephony.Sms.SUBSCRIPTION_ID]?.toIntOrNull() ?: 0,
        attachments = null,
    )
}
