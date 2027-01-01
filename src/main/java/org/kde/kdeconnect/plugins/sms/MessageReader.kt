/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.provider.Telephony
import android.util.Log
import androidx.annotation.WorkerThread

/** Reads the SMS and the MMS of the phone, which Android keeps apart, as if they were together. */
@WorkerThread
class MessageReader(private val context: Context) {

    private val smsParser = SmsParser()
    private val mmsParser = MmsParser(context)

    /** Get the timestamp of the newest known message. Will return [Long.MIN_VALUE] if there are no messages. */
    fun getNewestMessageTimestamp(): Long =
        getMessagesInRange(null, Long.MAX_VALUE, 1L, true).maxOfOrNull(Message::date) ?: Long.MIN_VALUE

    /**
     * Get some or all the messages in a requested thread, starting with the most-recent message
     *
     * @param numberToGet Number of messages to return. Pass null for "all"
     */
    fun getMessagesInThread(threadID: ThreadID, numberToGet: Long?): List<Message> =
        getMessagesInRange(threadID, Long.MAX_VALUE, numberToGet, true)

    /**
     * Get some messages in the given thread based on a start timestamp and an optional count
     *
     * @param threadID Optional ThreadID to look up. If not included, this method will return the latest messages from all threads.
     * @param startTimestamp Beginning of the range to return
     * @param numberToGet Number of messages to return. Pass null for "all". There can be more, if several have the same date
     * @param getMessagesOlderStartTime If true, get messages with timestamps before the startTimestamp. If false, get newer messages
     * @return Some messages in the requested conversation, from newest to oldest
     */
    fun getMessagesInRange(
        threadID: ThreadID?,
        startTimestamp: Long,
        numberToGet: Long?,
        getMessagesOlderStartTime: Boolean,
    ): List<Message> {
        // The stickiness with this is that Android's MMS database has its timestamp in epoch *seconds*
        // while the SMS database uses epoch *milliseconds*.
        // I can think of no way around this other than manually querying each one with a different
        // "WHERE" statement.
        val comparison = if (getMessagesOlderStartTime) "<=" else ">="
        val smsFilter = MessageFilter().and("${Telephony.Sms.DATE} $comparison ?", startTimestamp)
        val mmsFilter = MessageFilter().and("${Telephony.Mms.DATE} $comparison ?", startTimestamp / 1000)
        if (threadID != null) {
            smsFilter.and("${Telephony.Sms.THREAD_ID} = ?", threadID.threadID)
            mmsFilter.and("${Telephony.Mms.THREAD_ID} = ?", threadID.threadID)
        }

        val allSms = query(Telephony.Sms.CONTENT_URI, SMS_COLUMNS, smsFilter, numberToGet, smsParser::parse)
        // If we already have enough SMSes, any MMS older than all of them would be dropped below.
        // Don't fetch those, since parsing an MMS is slow and generating thumbnails uses a lot of memory.
        if (numberToGet != null && allSms.size >= numberToGet) {
            allSms.minOfOrNull(Message::date)?.let { oldestSmsTimestamp ->
                mmsFilter.and("${Telephony.Mms.DATE} >= ?", oldestSmsTimestamp / 1000)
            }
        }
        // Get all the active phone numbers so we can filter the user out of the list of targets of any MMSes
        val userPhoneNumbers = LocalPhoneNumber.getAll(context)
        val allMms = query(Telephony.Mms.CONTENT_URI, MMS_COLUMNS, mmsFilter, numberToGet) { row ->
            mmsParser.parse(row, userPhoneNumbers)
        }
        return takeNewest(allSms + allMms, numberToGet)
    }

    /**
     * Need to now only return the requested number of messages:
     * Suppose we were requested to return N values and suppose a user sends only one MMS per
     * week and N SMS per day. We have requested the same N for each, so if we just return everything
     * we would return some very old MMS messages which would be very confusing.
     */
    private fun takeNewest(messages: List<Message>, numberToGet: Long?): List<Message> = buildList {
        for ((_, sameDate) in messages.groupBy(Message::date).toSortedMap(reverseOrder())) {
            addAll(sameDate)
            if (numberToGet != null && size >= numberToGet) break
        }
    }

    private fun query(
        uri: Uri,
        columns: List<String>,
        filter: MessageFilter,
        numberToGet: Long?,
        parse: (Map<String, String?>) -> Message,
    ): List<Message> {
        // Only defined on Android versions with multi-sim capabilities, to determine what SIM card the message belongs to
        val allColumns = if (hasSubscriptionId(uri)) columns + Telephony.Sms.SUBSCRIPTION_ID else columns
        try {
            return context.contentResolver.query(
                uri,
                allColumns.toTypedArray(),
                filter.selection,
                filter.arguments,
                "${Telephony.Sms.DATE} DESC",
            )?.use { parseRows(it, numberToGet, parse) }.orEmpty()
        } catch (e: SQLiteException) {
            throw MessageAccessException(uri, getAvailableColumns(uri), e)
        } catch (e: IllegalArgumentException) {
            throw MessageAccessException(uri, getAvailableColumns(uri), e)
        }
    }

    private fun parseRows(
        cursor: Cursor,
        numberToGet: Long?,
        parse: (Map<String, String?>) -> Message,
    ): List<Message> = buildList {
        while ((numberToGet == null || size < numberToGet) && cursor.moveToNext()) {
            try {
                add(parse(cursor.readRow()))
            } catch (e: Exception) {
                // Swallow exceptions in case we get an error reading one message so that we might be able to read some of them
                Log.e(TAG, "Got an error reading a message", e)
            }
        }
    }

    private fun Cursor.readRow(): Map<String, String?> =
        (0 until columnCount).associate { getColumnName(it) to getString(it) }

    private fun getAvailableColumns(uri: Uri): List<String> =
        context.contentResolver.query(uri, null, null, null, null)?.use { it.columnNames.toList() }.orEmpty()

    /**
     * Some (Xiaomi) devices running >= Android Lollipop (SDK 22+) don't support
     * `Telephony.Sms.SUBSCRIPTION_ID`, so additional check is needed.
     * It may be possible to use "sim_id" instead of "sub_id" on these devices
     * https://stackoverflow.com/a/38152331/6509200
     */
    private fun hasSubscriptionId(uri: Uri): Boolean = try {
        // if we got the cursor, the query shouldn't fail
        context.contentResolver.query(uri, arrayOf(Telephony.Sms.SUBSCRIPTION_ID), null, null, null)
            .use { it != null }
    } catch (e: SQLiteException) {
        !e.isAboutSubscriptionId()
    } catch (e: IllegalArgumentException) {
        !e.isAboutSubscriptionId()
    }

    private fun Exception.isAboutSubscriptionId(): Boolean = message.orEmpty().contains(Telephony.Sms.SUBSCRIPTION_ID)

    private companion object {
        const val TAG = "MessageReader"

        val SMS_COLUMNS = listOf(
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
            Telephony.Sms.TYPE,
            Telephony.Sms.READ,
            Telephony.Sms.THREAD_ID,
            Telephony.Sms._ID,
        )
        val MMS_COLUMNS = listOf(
            Telephony.Mms._ID,
            Telephony.Mms.THREAD_ID,
            Telephony.Mms.DATE,
            Telephony.Mms.READ,
            Telephony.Mms.TEXT_ONLY,
            Telephony.Mms.MESSAGE_BOX,
        )
    }
}
