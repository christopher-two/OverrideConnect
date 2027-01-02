/*
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.util.Log
import com.android.mms.dom.smil.parser.SmilXmlSerializer
import com.google.android.mms.ContentType
import com.google.android.mms.InvalidHeaderValueException
import com.google.android.mms.MMSPart
import com.google.android.mms.pdu_alt.CharacterSets
import com.google.android.mms.pdu_alt.EncodedStringValue
import com.google.android.mms.pdu_alt.PduBody
import com.google.android.mms.pdu_alt.PduHeaders
import com.google.android.mms.pdu_alt.PduPart
import com.google.android.mms.pdu_alt.SendReq
import com.google.android.mms.smil.SmilHelper
import java.io.ByteArrayOutputStream
import kotlin.time.Duration.Companion.days

/** Creates what is sent to the operator for a MMS. Based on https://github.com/klinker41/android-smsmms */
internal class MmsPduBuilder(private val context: Context) {

    fun build(
        fromAddress: String?,
        recipients: List<String>,
        subject: String?,
        parts: List<MMSPart>,
        subscriptionId: Int,
    ): SendReq {
        val request = SendReq()
        request.prepareFromAddress(context, fromAddress, subscriptionId) // From, per spec
        recipients.forEach { request.addTo(EncodedStringValue(it)) }
        if (!subject.isNullOrEmpty()) {
            request.subject = EncodedStringValue(subject)
        }
        request.date = System.currentTimeMillis() / 1000
        request.body = buildBody(parts)
        request.messageSize = parts.sumOf { it.Data.size.toLong() }
        request.messageClass = PduHeaders.MESSAGE_CLASS_PERSONAL_STR.toByteArray()
        request.expiry = EXPIRY.inWholeSeconds
        try {
            request.priority = PduHeaders.PRIORITY_NORMAL
            request.deliveryReport = PduHeaders.VALUE_NO
            request.readReport = PduHeaders.VALUE_NO
        } catch (e: InvalidHeaderValueException) {
            Log.w(TAG, "The message goes without some of the optional headers", e)
        }
        return request
    }

    private fun buildBody(parts: List<MMSPart>): PduBody {
        val body = PduBody()
        parts.forEach { body.addPart(buildPart(it)) }
        // Always add a smil part for compatibility, without it there may be issues on some carriers/client apps
        body.addPart(0, buildSmilPart(body))
        return body
    }

    private fun buildPart(part: MMSPart) = PduPart().apply {
        // Set Charset if it's a text media.
        if (part.MimeType.startsWith("text")) {
            charset = CharacterSets.UTF_8
        }
        contentType = part.MimeType.toByteArray()
        contentLocation = part.Name.toByteArray()
        contentId = part.Name.substringBeforeLast(".").toByteArray()
        data = part.Data
    }

    private fun buildSmilPart(body: PduBody): PduPart {
        val document = ByteArrayOutputStream()
        SmilXmlSerializer.serialize(SmilHelper.createSmilDocument(body), document)
        return PduPart().apply {
            contentId = "smil".toByteArray()
            contentLocation = "smil.xml".toByteArray()
            contentType = ContentType.APP_SMIL.toByteArray()
            data = document.toByteArray()
        }
    }

    private companion object {
        const val TAG = "MmsPduBuilder"
        val EXPIRY = 7.days
    }
}
