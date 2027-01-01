/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.content.Context
import android.database.Cursor
import android.util.Log
import androidx.annotation.WorkerThread

/** Finds out which conversations there are in the phone. */
@WorkerThread
class ConversationReader(private val context: Context, private val messageReader: MessageReader) {

    /**
     * Get the last message from each conversation. Can use the thread_ids in those messages to look
     * up more messages in those conversations
     *
     * Each message is read when it's asked for, so that the caller can choose to interrupt us as frequently as desired
     *
     * @return Ordered from most-recently-touched conversation to oldest, if possible. Otherwise ordering is undefined.
     */
    fun getConversations(): Sequence<Message> = getThreadIds().asSequence().mapNotNull(::getLastMessage)

    private fun getLastMessage(threadID: ThreadID): Message? = try {
        messageReader.getMessagesInThread(threadID, 1L).firstOrNull()
    } catch (e: Exception) {
        // The rest of the conversations may be all right
        Log.e(TAG, "Error reading messages of ThreadID: $threadID", e)
        null
    }

    // This is basically instantaneous even with lots of conversations because we only make one query.
    private fun getThreadIds(): List<ThreadID> {
        val datesByThread = context.contentResolver.query(MessagesUri.conversations, null, null, null, null)
            ?.use(::readDatesByThread)
            .orEmpty()
        if (datesByThread.any { (_, date) -> date == null }) {
            Log.w(TAG, "Got no value for date of thread. Return order of results is undefined.")
        }
        // I think the presence of the "date" column depends on the specifics of the device. If it's not there,
        // we'll return them unsorted (maybe you get lucky and the conversations URI returns sorted anyway).
        return datesByThread.sortedByDescending { (_, date) -> date ?: -1 }.map { (threadID, _) -> threadID }
    }

    private fun readDatesByThread(cursor: Cursor): List<Pair<ThreadID, Long?>> = buildList {
        // The "_id" column returned from the `content://sms-mms/conversations?simple=true` URI
        // is actually what the rest of the world calls a thread_id.
        // In my limited experimentation, the other columns are not populated, so don't bother
        // looking at them here.
        val idColumn = cursor.getColumnIndex("_id")
        val dateColumn = cursor.getColumnIndex("date")
        while (cursor.moveToNext()) {
            val id = cursor.getLongOrNull(idColumn) ?: continue
            add(ThreadID(id) to cursor.getLongOrNull(dateColumn))
        }
    }

    private fun Cursor.getLongOrNull(column: Int): Long? =
        if (column < 0 || isNull(column)) null else getLong(column)

    private companion object {
        const val TAG = "ConversationReader"
    }
}
