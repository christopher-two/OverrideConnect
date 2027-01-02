/*
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.util.Base64
import android.util.Log
import com.klinker.android.send_message.Message as OutgoingMessage
import com.klinker.android.send_message.Settings
import com.klinker.android.send_message.Transaction
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.plugins.R

/** Sends the messages that the user writes on the computer. */
class MessageSender(private val context: Context) {

    private val mmsSender = MmsSender(context)

    /**
     * Sends SMS or MMS message.
     *
     * @param subID Note that here subID is of type int and not long because klinker library requires it as int
     * I don't really know the exact reason why they implemented it as int instead of long
     */
    fun send(text: String?, attachments: List<Attachment>, addresses: List<Address>, subID: Int) {
        val sendingPhoneNumber = getSendingPhoneNumber(subID)
        val recipients = withoutTheUser(addresses, sendingPhoneNumber)
        try {
            val settings = createSettings(subID)
            val transaction = Transaction(context, settings)
            val message = createMessage(text, attachments, recipients, sendingPhoneNumber)

            // Sending MMS on android requires the app to be set as the default SMS app,
            // but sending SMS doesn't needs the app to be set as the default app.
            // This is the reason why there are separate branch handling for SMS and MMS.
            if (transaction.checkMMS(message)) {
                Log.v(TAG, "Sending new MMS")
                mmsSender.send(message, settings)
            } else {
                Log.v(TAG, "Sending new SMS")
                transaction.sendNewMessage(message, Transaction.NO_THREAD_ID)
            }
        } catch (e: Exception) {
            // The protocol has no packet to tell the computer
            Log.e(TAG, "Couldn't send the message", e)
        }
    }

    private fun getSendingPhoneNumber(subscriptionID: Int): LocalPhoneNumber? {
        val phoneNumbers = LocalPhoneNumber.getAll(context)
        if (phoneNumbers.isEmpty()) {
            // We were not able to get any phone number for the user's device.
            // The only more-correct thing we could do here is query the user (maybe in a
            // persistent configuration) for their phone number(s).
            Log.w(
                TAG,
                "We do not know *any* phone numbers for this device. " +
                    "Attempting to send a message without knowing the local phone number is likely " +
                    "to result in strange behavior, such as the message being sent to yourself, " +
                    "or might entirely fail to send (or be received).",
            )
            return null
        }
        return phoneNumbers.firstOrNull { it.subscriptionID == subscriptionID } ?: phoneNumbers.first().also {
            Log.w(TAG, "Unable to determine correct outgoing address for sub ID $subscriptionID. Using $it")
        }
    }

    /** Except if there is nobody else, to allow the user to send a message to themselves. */
    private fun withoutTheUser(addresses: List<Address>, user: LocalPhoneNumber?): List<Address> {
        if (user == null || addresses.size <= 1) return addresses
        val matcher = PhoneNumberMatcher.create(context)
        return addresses.filterNot { matcher.areSame(user.number, it.address) }
    }

    private fun createMessage(
        text: String?,
        attachments: List<Attachment>,
        recipients: List<Address>,
        sender: LocalPhoneNumber?,
    ): OutgoingMessage {
        val message = OutgoingMessage(text, recipients.map(Address::address).toTypedArray())
        for (attachment in attachments) {
            val file = Base64.decode(attachment.base64EncodedFile, Base64.DEFAULT)
            message.addMedia(file, attachment.mimeType, attachment.uniqueIdentifier)
        }
        message.fromAddress = sender?.number
        message.save = true
        return message
    }

    private fun createSettings(subID: Int): Settings {
        val preferences = DefaultPreferences.get(context)
        val defaultMmsLength = context.getString(R.string.convert_to_mms_after_default)
        val mmsLength = preferences.getString(context.getString(R.string.convert_to_mms_after), null) ?: defaultMmsLength

        val settings = Settings()
        val apn = ApnReader(context).getPreferred(subID)
        if (apn != null) {
            settings.mmsc = apn.mmsc
            settings.proxy = apn.mmsProxyAddress
            settings.port = apn.mmsProxyPort.toString()
        } else {
            settings.useSystemSending = true
        }
        settings.sendLongAsMms = preferences.getBoolean(context.getString(R.string.set_long_text_as_mms), false)
        settings.sendLongAsMmsAfter = mmsLength.toInt()
        settings.group = preferences.getBoolean(context.getString(R.string.set_group_message_as_mms), true)
        if (subID != -1) {
            settings.subscriptionId = subID
        }
        return settings
    }

    private companion object {
        const val TAG = "MessageSender"
    }
}
