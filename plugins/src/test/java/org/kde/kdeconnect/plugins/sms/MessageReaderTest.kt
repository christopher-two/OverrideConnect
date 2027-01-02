/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.app.Application
import android.content.ContentValues
import android.net.Uri
import android.provider.Telephony
import androidx.core.content.contentValuesOf
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowContentResolver

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class MessageReaderTest {

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val reader = MessageReader(context)

    @Before
    fun setup() {
        val provider = Robolectric.buildContentProvider(FakeMessagesProvider::class.java)
            .create("sms;mms;mms-sms").get()
        listOf("sms", "mms", "mms-sms").forEach {
            ShadowContentResolver.registerProviderInternal(it, provider)
        }
    }

    private fun insert(uri: Uri, values: ContentValues) {
        context.contentResolver.insert(uri, values)
    }

    private fun addSms(id: Long, thread: Long, date: Long, body: String = "sms $id") = insert(
        Telephony.Sms.CONTENT_URI,
        contentValuesOf(
            "_id" to id, "address" to "555$thread", "body" to body, "date" to date,
            "type" to 1, "read" to 1, "thread_id" to thread, "sub_id" to 3,
        ),
    )

    private fun addMms(id: Long, thread: Long, dateSeconds: Long) {
        insert(
            Telephony.Mms.CONTENT_URI,
            contentValuesOf("_id" to id, "thread_id" to thread, "date" to dateSeconds, "read" to 0, "text_only" to 1, "msg_box" to 2, "sub_id" to 3),
        )
        insert(
            "content://mms/part/".toUri(),
            contentValuesOf("_id" to id * 10, "mid" to id, "ct" to "text/plain", "text" to "mms $id"),
        )
    }

    private fun addThread(id: Long, date: Long) =
        insert("content://mms-sms/conversations?simple=true".toUri(), contentValuesOf("_id" to id, "date" to date))

    @Test
    fun aThreadMixesBothKindsFromNewestToOldest() {
        addSms(id = 1, thread = 1, date = 1_000_000)
        addMms(id = 2, thread = 1, dateSeconds = 2_000)
        addSms(id = 3, thread = 1, date = 3_000_000)
        addSms(id = 4, thread = 2, date = 4_000_000)

        val messages = reader.getMessagesInThread(ThreadID(1), null)

        assertEquals(listOf("sms 3", "mms 2", "sms 1"), messages.map { it.body })
        assertEquals(listOf(3_000_000L, 2_000_000L, 1_000_000L), messages.map { it.date })
    }

    @Test
    fun theLimitKeepsTheNewestOfBothKinds() {
        addSms(id = 1, thread = 1, date = 1_000_000)
        addMms(id = 2, thread = 1, dateSeconds = 2_000)
        addSms(id = 3, thread = 1, date = 3_000_000)

        assertEquals(listOf("sms 3", "mms 2"), reader.getMessagesInThread(ThreadID(1), 2).map { it.body })
    }

    @Test
    fun aRangeGoesBackwardsOrForwardsFromItsStart() {
        (1L..4L).forEach { addSms(id = it, thread = 1, date = it * 1_000_000) }

        val older = reader.getMessagesInRange(ThreadID(1), 2_000_000, null, true)
        val newer = reader.getMessagesInRange(null, 3_000_000, null, false)

        assertEquals(listOf("sms 2", "sms 1"), older.map { it.body })
        assertEquals(listOf("sms 4", "sms 3"), newer.map { it.body })
    }

    @Test
    fun theNewestMessageSetsTheTimestamp() {
        assertEquals(Long.MIN_VALUE, reader.getNewestMessageTimestamp())

        addSms(id = 1, thread = 1, date = 5_000_000)
        addSms(id = 2, thread = 2, date = 4_000_000)

        assertEquals(5_000_000, reader.getNewestMessageTimestamp())
    }

    @Test
    fun conversationsStartWithTheMostRecentAndSkipTheEmptyOnes() {
        addThread(id = 1, date = 1_000_000)
        addThread(id = 2, date = 3_000_000)
        addThread(id = 3, date = 2_000_000)
        addSms(id = 1, thread = 1, date = 1_000_000)
        addSms(id = 2, thread = 2, date = 3_000_000)
        addSms(id = 3, thread = 2, date = 2_500_000)

        assertEquals(listOf("sms 2", "sms 1"), ConversationReader(context, reader).getConversations().map { it.body }.toList())
    }

    @Test
    fun aMessageIsWrittenWithTheNamesThatTheComputerReads() {
        addSms(id = 7, thread = 1, date = 1_000_000, body = "hola")
        addMms(id = 8, thread = 2, dateSeconds = 9)

        val sms = reader.getMessagesInThread(ThreadID(1), null).single().toJsonObject()
        val mms = reader.getMessagesInThread(ThreadID(2), null).single().toJsonObject()

        assertEquals(
            """{"addresses":[{"address":"5551"}],"body":"hola","date":1000000,"type":1,"read":1,""" +
                """"thread_id":1,"_id":7,"sub_id":3,"event":1}""",
            sms.toString(),
        )
        assertEquals(
            """{"addresses":[],"body":"mms 8","date":9000,"type":2,"read":0,""" +
                """"thread_id":2,"_id":8,"sub_id":3,"event":1,"attachments":[]}""",
            mms.toString(),
        )
    }
}
