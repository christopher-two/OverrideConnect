/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.ContentUris
import android.content.Context
import android.provider.Telephony
import android.util.Log
import com.google.android.mms.pdu_alt.EncodedStringValue
import com.google.android.mms.pdu_alt.MultimediaMessagePdu
import com.google.android.mms.pdu_alt.PduPersister
import com.google.android.mms.pdu_alt.RetrieveConf
import com.google.android.mms.util_alt.PduCache

/** Finds out who takes part in a MMS. */
internal class MmsAddressReader(private val context: Context) {

    /** The sender first, and then the recipients. The user isn't among them. */
    fun read(messageId: Long, userPhoneNumbers: List<LocalPhoneNumber>): List<Address> {
        val pdu = loadPdu(messageId) ?: return emptyList()
        val matcher = PhoneNumberMatcher.create(context)
        return (listOfNotNull(pdu.from?.string) + recipientsOf(pdu))
            .filterNot { address ->
                address == SENDER_PLACEHOLDER || userPhoneNumbers.any { matcher.areSame(it.number, address) }
            }
            .withoutDuplicates(matcher)
            .map(::Address)
    }

    private fun loadPdu(messageId: Long): MultimediaMessagePdu? = try {
        val uri = ContentUris.withAppendedId(Telephony.Mms.CONTENT_URI, messageId)
        // Work around https://bugs.kde.org/show_bug.cgi?id=434348 by querying the PduCache directly
        val pduCache = PduCache.getInstance()
        val cached = synchronized(pduCache) { pduCache[uri] }
        (cached?.pdu ?: PduPersister.getPduPersister(context).load(uri)) as MultimediaMessagePdu
    } catch (e: Exception) {
        // The message can still be shown without its addresses
        Log.e(TAG, "Couldn't load the message $messageId", e)
        null
    }

    private fun recipientsOf(pdu: MultimediaMessagePdu): List<String> {
        val recipients = pdu.to.orEmpty().toList() + (pdu as? RetrieveConf)?.cc.orEmpty()
        // Each of them can have several addresses inside
        return recipients.flatMap { it.addresses() }
    }

    private fun EncodedStringValue.addresses(): List<String> =
        string.orEmpty().split(";").map(String::trim).filter(String::isNotEmpty)

    private companion object {
        const val TAG = "MmsAddressReader"

        /** What a message that the phone sends has as its sender, until the operator writes the number. */
        const val SENDER_PLACEHOLDER = "insert-address-token"
    }
}

/** Keeps the first of the ones that are the same number, even if they are written in another way. */
internal fun List<String>.withoutDuplicates(matcher: PhoneNumberMatcher): List<String> =
    fold(emptyList()) { unique, number ->
        if (unique.any { matcher.areSame(it, number) }) unique else unique + number
    }
