/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.annotation.WorkerThread
import androidx.core.content.ContextCompat
import com.klinker.android.send_message.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.device.protocol.PacketPayload
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect_tp.R
import java.io.ByteArrayInputStream
import java.io.IOException

@LoadablePlugin
@RequiresApi(Build.VERSION_CODES.O)
class SMSPlugin : Plugin() {
    private val messageReader by lazy { MessageReader(context) }
    private val messageSender by lazy { MessageSender(context) }

    /**
     * Keep track of the most-recently-seen message so that we can query for later ones as they arrive
     */
    private var mostRecentTimestamp: Long = 0

    /**
     * Keep track of whether we have received any packet which requested messages.
     *
     * If not, we will not send updates, since probably the user doesn't care.
     */
    @Volatile
    private var haveMessagesBeenRequested: Boolean = false

    /** Something has changed in the messages. Changes that come while the last ones are being read count as one. */
    private val changes = Channel<Unit>(Channel.CONFLATED)
    private var sendChangesJob: Job? = null

    /** Called whenever *anything* in the Messages database changes, in any thread. */
    private val messageObserver = object : ContentObserver(null) {
        override fun onChange(selfChange: Boolean) {
            changes.trySend(Unit)
        }
    }

    /**
     * This receiver will be invoked only when the app will be set as the default sms app
     * Whenever the app will be set as the default, the database update alert will be sent
     * using messageUpdateReceiver and not the contentObserver class
     */
    private val messagesUpdateReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (Transaction.REFRESH == intent.action) {
                changes.trySend(Unit)
            }
        }
    }

    /**
     * Helper method to read the latest message from the sms-mms database and sends it to the desktop
     */
    private fun sendLatestMessages() {
        // Since the user has not requested a message, there is most likely nobody listening
        // for message updates, so just drop them rather than spending battery/time sending
        // updates that don't matter.
        if (!haveMessagesBeenRequested) return

        val messages = messageReader.getMessagesInRange(null, mostRecentTimestamp, null, false)
        mostRecentTimestamp = maxOf(mostRecentTimestamp, messages.maxOfOrNull(Message::date) ?: Long.MIN_VALUE)
        device.sendPacket(constructBulkMessagePacket(messages))
    }

    override val minSdk: Int = Build.VERSION_CODES.O

    override val permissionExplanation: Int = R.string.telepathy_permission_explanation

    override fun onCreate() {
        val refreshFilter = IntentFilter(Transaction.REFRESH)
        refreshFilter.priority = 500
        ContextCompat.registerReceiver(context, messagesUpdateReceiver, refreshFilter, ContextCompat.RECEIVER_EXPORTED)

        context.contentResolver.registerContentObserver(MessagesUri.conversations, true, messageObserver)

        mostRecentTimestamp = messageReader.getNewestMessageTimestamp()
        sendChangesJob = CoroutineScope(device.dispatchers.io).launch {
            for (change in changes) {
                sendChanges()
            }
        }
    }

    private fun sendChanges() {
        try {
            sendLatestMessages()
        } catch (e: RuntimeException) {
            // The permission may have been taken away, or the messages may be unreadable right now
            Log.e(TAG, "Couldn't read the latest messages", e)
        }
    }

    override fun onDestroy() {
        context.unregisterReceiver(messagesUpdateReceiver)
        context.contentResolver.unregisterContentObserver(messageObserver)
        sendChangesJob?.cancel()
        sendChangesJob = null
    }

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_telepathy)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_telepathy_desc)

    override fun onPacketReceived(np: NetworkPacket): Boolean = when (np.type) {
        PACKET_TYPE_SMS_REQUEST_CONVERSATIONS -> {
            launchInBackground(::sendConversations)
            true
        }
        PACKET_TYPE_SMS_REQUEST_CONVERSATION -> {
            launchInBackground { sendConversation(np) }
            true
        }
        PACKET_TYPE_SMS_REQUEST -> {
            sendMessage(np)
            true
        }
        PACKET_TYPE_SMS_REQUEST_ATTACHMENT -> {
            sendAttachment(partID = np.getLong("part_id"), fileName = np.getString("unique_identifier"))
            true
        }
        else -> true
    }

    private fun sendMessage(request: NetworkPacket) {
        // Older versions of the desktop app only give a phone number
        val addresses = request.getJsonArray("addresses")?.let(MessageRequestJson::readAddresses)
            ?: listOf(Address(request.getString("phoneNumber")))
        messageSender.send(
            text = request.getString("messageBody"),
            attachments = request.getJsonArray("attachments")?.let(MessageRequestJson::readAttachments).orEmpty(),
            addresses = addresses,
            subID = request.getLong("subID", -1).toInt(),
        )
    }

    private fun sendAttachment(partID: Long, fileName: String) {
        val file = try {
            MmsPartStorage(context).readBytes(partID)
        } catch (e: IOException) {
            // An empty file tells the computer not to wait for it
            Log.e(TAG, "Couldn't read the attachment $partID", e)
            ByteArray(0)
        }
        val np = NetworkPacket(PACKET_TYPE_SMS_ATTACHMENT_FILE)
        np["filename"] = fileName
        np.payload = PacketPayload(ByteArrayInputStream(file), file.size.toLong())
        device.sendPacket(np)
    }

    /** Respond to a request for all conversations, with the last message of each one. */
    @WorkerThread
    private fun sendConversations() {
        haveMessagesBeenRequested = true
        ConversationReader(context, messageReader).getConversations().forEach { message ->
            device.sendPacket(constructBulkMessagePacket(listOf(message)))
        }
    }

    @WorkerThread
    private fun sendConversation(request: NetworkPacket) {
        haveMessagesBeenRequested = true
        val threadID = ThreadID(request.getLong("threadID"))
        val rangeStartTimestamp: Long = request.getLong("rangeStartTimestamp", -1)
        val numberToGet: Long? = request.getLong("numberToRequest", -1).takeIf { it >= 0 }

        val conversation = if (rangeStartTimestamp < 0) {
            messageReader.getMessagesInThread(threadID, numberToGet)
        } else {
            messageReader.getMessagesInRange(threadID, rangeStartTimestamp, numberToGet, true)
        }
        device.sendPacket(constructBulkMessagePacket(conversation))
    }

    override val hasSettings: Boolean = true

    override val settingsScope = SettingsScope.APP_WIDE


    override val supportedPacketTypes: Array<String> = arrayOf(
            PACKET_TYPE_SMS_REQUEST,
            PACKET_TYPE_SMS_REQUEST_CONVERSATIONS,
            PACKET_TYPE_SMS_REQUEST_CONVERSATION,
            PACKET_TYPE_SMS_REQUEST_ATTACHMENT
        )

    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_SMS_MESSAGE, PACKET_TYPE_SMS_ATTACHMENT_FILE)

    override val requiredPermissions: Array<String> = arrayOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_SMS,  // READ_PHONE_STATE should be optional, since we can just query the user, but that
            // requires a GUI implementation for querying the user!
            Manifest.permission.READ_PHONE_STATE,
        )

    companion object {
        private const val TAG = "SMSPlugin"

        /**
         * Packet used to indicate a batch of messages has been pushed from the remote device
         *
         * The body should contain the key "messages" mapping to an array of messages
         *
         * For example:
         * ```
         * {
         *     "version": 2 // This is the second version of this packet type and version 1 packets
         *                  // (which did not carry this flag) are incompatible with the new format
         *     "messages" : [
         *         {
         *             "event"     : 1,               // 32-bit field containing a bitwise-or of event flags
         *                                            // See constants declared in Message for define
         *                                            // values and explanations
         *             "body"      : "Hello",         // Text message body
         *             "addresses": <List<Address>>   // List of Address objects, one for each participant of the conversation
         *                                            // The user's Address is excluded so:
         *                                            // If this is a single-target message, there will only be one
         *                                            // Address (the other party)
         *                                            // If this is an incoming multi-target message, the first Address is the
         *                                            // sender and all other addresses are other parties to the conversation
         *                                            // If this is an outgoing multi-target message, the sender is implicit
         *                                            // (the user's phone number) and all Addresses are recipients
         *             "date"      : "1518846484880", // Timestamp of the message
         *             "type"      : "2",             // Compare with Android's Telephony.TextBasedSmsColumns.MESSAGE_TYPE_*
         *             "thread_id" : 132              // Thread to which the message belongs
         *             "read"      : true             // Boolean representing whether a message is read or unread
         *         },
         *         ...
         *     ]
         * }
         * ```
         *
         * The following optional fields of a message object may be defined
         * "sub_id": <int> // Android's subscriber ID, which is basically used to determine which SIM card the message
         *                 // belongs to. This is mostly useful when attempting to reply to an SMS with the correct
         *                 // SIM card using [PACKET_TYPE_SMS_REQUEST].
         *                 // If this value is not defined or if it does not match a valid subscriber_id known by
         *                 // Android, we will use whatever subscriber ID Android gives us as the default
         *
         * "attachments": <List<Attachment>>    // List of Attachment objects, one for each attached file in the message.
         *
         * An Attachment object looks like:
         * {
         *     "part_id": <long>                // part_id of the attachment used to read the file from MMS database
         *     "mime_type": <String>            // contains the mime type of the file (eg: image/jpg, video/mp4 etc.)
         *     "encoded_thumbnail": <String>    // Optional base64-encoded thumbnail preview of the content for types which support it
         *     "unique_identifier": <String>    // Unique name of the file
         * }
         *
         * An Address object looks like:
         * {
         *     "address": <String> // Address (phone number, email address, etc.) of this object
         * }
         */
        private const val PACKET_TYPE_SMS_MESSAGE: String = "kdeconnect.sms.messages"
        private const val SMS_MESSAGE_PACKET_VERSION: Int = 2 // We *send* packets of this version

        /**
         * Packet sent to request a message be sent
         *
         * The body should look like so:
         * {
         *     "version": 2,                     // The version of the packet being sent. Compare to SMS_REQUEST_PACKET_VERSION before attempting to handle.
         *     "sendSms": true,                  // (Depreciated, ignored) Old versions of the desktop app used to mix phone calls, SMS, etc. in the same packet type and used this field to differentiate.
         *     "phoneNumber": "542904563213",    // (Depreciated) Retained for backwards-compatibility. Old versions of the desktop app send a single phoneNumber. Use the Addresses field instead.
         *     "addresses": <List of Addresses>  // The one or many targets of this message
         *     "messageBody": "Hi mom!",         // Plain-text string to be sent as the body of the message (Optional if sending an attachment)
         *     "attachments": <List of Attached files>,
         *     "sub_id": 3859358340534           // Some magic number which tells Android which SIM card to use (Optional, if omitted, sends with the default SIM card)
         * }
         *
         * An AttachmentContainer object looks like:
         * {
         *     "fileName": <String>             // Name of the file
         *     "base64EncodedFile": <String>    // Base64 encoded file
         *     "mimeType": <String>             // File type (eg: image/jpg, video/mp4 etc.)
         * }
         */
        private const val PACKET_TYPE_SMS_REQUEST: String = "kdeconnect.sms.request"

        /**
         * Packet sent to request the most-recent message in each conversations on the device
         *
         * The request packet shall contain no body
         */
        private const val PACKET_TYPE_SMS_REQUEST_CONVERSATIONS: String = "kdeconnect.sms.request_conversations"

        /**
         * Packet sent to request all the messages in a particular conversation
         *
         * The following fields are available:
         * "threadID": <long>            // (Required) ThreadID to request
         * "rangeStartTimestamp": <long> // (Optional) Millisecond epoch timestamp indicating the start of the range from which to return messages
         * "numberToRequest": <long>     // (Optional) Number of messages to return, starting from rangeStartTimestamp.
         *                               // May return fewer than expected if there are not enough or more than expected if many
         *                               // messages have the same timestamp.
         */
        private const val PACKET_TYPE_SMS_REQUEST_CONVERSATION: String = "kdeconnect.sms.request_conversation"

        /**
         * Packet sent to request an attachment file in a particular message of a conversation
         *
         *
         * The body should look like so:
         * "part_id": <long>                // Part id of the attachment
         * "unique_identifier": <String>    // This unique_identifier should come from a previous message packet's attachment field
         */
        private const val PACKET_TYPE_SMS_REQUEST_ATTACHMENT: String = "kdeconnect.sms.request_attachment"

        /**
         * Packet used to send original attachment file from mms database to desktop
         *
         *
         * The following fields are available:
         * "filename": <String>     // Name of the attachment file in the database
         * "payload":               // Actual attachment file to be transferred
         */
        private const val PACKET_TYPE_SMS_ATTACHMENT_FILE: String = "kdeconnect.sms.attachment_file"

        /**
         * Construct a proper packet of [PACKET_TYPE_SMS_MESSAGE] from the passed messages
         *
         * @param messages Messages to include in the packet
         * @return NetworkPacket of type [PACKET_TYPE_SMS_MESSAGE]
         */
        private fun constructBulkMessagePacket(messages: Iterable<Message>): NetworkPacket {
            val reply = NetworkPacket(PACKET_TYPE_SMS_MESSAGE)

            reply["messages"] = JsonArray(messages.map { it.toJsonObject() })
            reply["version"] = SMS_MESSAGE_PACKET_VERSION

            return reply
        }
    }
}
