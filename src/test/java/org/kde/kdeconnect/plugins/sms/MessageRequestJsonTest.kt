/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MessageRequestJsonTest {

    @Test
    fun leavesOutTheAddressesThatItCannotRead() {
        val json = Json.parseToJsonElement("""[{"address":"1"},{"number":"2"},"3",{"address":"4"}]""").jsonArray

        assertEquals(listOf(Address("1"), Address("4")), MessageRequestJson.readAddresses(json))
    }

    @Test
    fun readsTheFilesToSend() {
        val json = Json.parseToJsonElement(
            """[{"fileName":"a.jpg","base64EncodedFile":"QQ==","mimeType":"image/jpeg"}]""",
        ).jsonArray

        val attachment = MessageRequestJson.readAttachments(json).single()

        assertEquals("a.jpg", attachment.uniqueIdentifier)
        assertEquals("QQ==", attachment.base64EncodedFile)
        assertEquals("image/jpeg", attachment.mimeType)
    }
}
