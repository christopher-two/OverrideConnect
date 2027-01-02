/*
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.SmsManager
import android.util.Log
import androidx.core.content.getSystemService
import com.google.android.mms.MMSPart
import com.google.android.mms.pdu_alt.PduComposer
import com.google.android.mms.pdu_alt.SendReq
import com.klinker.android.send_message.Message as OutgoingMessage
import com.klinker.android.send_message.Settings
import java.io.File
import java.io.IOException
import java.util.UUID

/** Sends MMS with SmsManager.sendMultimediaMessage, which doesn't need the app to be the default one for messages. */
internal class MmsSender(private val context: Context) {

    private val pduBuilder = MmsPduBuilder(context)

    fun send(message: OutgoingMessage, settings: Settings) {
        val request = pduBuilder.build(
            fromAddress = message.fromAddress,
            recipients = message.addresses.toList(),
            subject = message.subject,
            parts = createParts(message),
            subscriptionId = settings.subscriptionId,
        )

        // Write the PDUs to disk so that we can pass them to the SmsManager
        val fileName = "send.${UUID.randomUUID()}.dat"
        if (!writePdu(request, fileName)) {
            MmsSentReceiver.deletePduFile(context, fileName)
            return
        }
        val contentUri = Uri.Builder()
            .authority("${context.packageName}.MmsFileProvider")
            .path(fileName)
            .scheme(ContentResolver.SCHEME_CONTENT)
            .build()
        val configOverrides = Bundle().apply {
            putBoolean(SmsManager.MMS_CONFIG_GROUP_MMS_ENABLED, settings.group)
        }
        try {
            getSmsManager(settings.subscriptionId).sendMultimediaMessage(
                context,
                contentUri,
                null,
                configOverrides,
                createSentIntent(contentUri, fileName),
            )
        } catch (e: Exception) {
            MmsSentReceiver.deletePduFile(context, fileName)
            throw e
        }
    }

    private fun createParts(message: OutgoingMessage): List<MMSPart> {
        val media = message.parts.map { part ->
            createPart(part.name ?: part.contentType.substringBefore("/"), part.contentType, part.media)
        }
        // add text to the end of the part and send
        val text = message.text.orEmpty()
        return if (text.isEmpty()) media else media + createPart("text", "text/plain", text.toByteArray())
    }

    private fun createPart(name: String, mimeType: String, data: ByteArray) = MMSPart().apply {
        Name = name
        MimeType = mimeType
        Data = data
    }

    private fun writePdu(request: SendReq, fileName: String): Boolean = try {
        File(context.cacheDir, fileName).writeBytes(PduComposer(context, request).make())
        true
    } catch (e: IOException) {
        Log.e(TAG, "Error while writing temporary PDU file: ", e)
        false
    }

    private fun getSmsManager(subscriptionId: Int): SmsManager =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = checkNotNull(context.getSystemService<SmsManager>()) { "This device can't send messages" }
            if (subscriptionId < 0) manager else manager.createForSubscriptionId(subscriptionId)
        } else {
            @Suppress("DEPRECATION")
            if (subscriptionId < 0) SmsManager.getDefault() else SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
        }

    /**
     * The system reads the PDU file asynchronously, so it can only be deleted once it reports
     * that sending finished, in [MmsSentReceiver]
     */
    private fun createSentIntent(contentUri: Uri, fileName: String): PendingIntent {
        val intent = Intent(context, MmsSentReceiver::class.java)
            .setData(contentUri) // Makes each PendingIntent unique, so they don't replace each other
            .putExtra(MmsSentReceiver.EXTRA_PDU_FILE_NAME, fileName)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val TAG = "MmsSender"
    }
}
