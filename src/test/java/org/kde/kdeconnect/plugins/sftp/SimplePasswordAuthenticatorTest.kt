/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SimplePasswordAuthenticatorTest {
    private val authenticator = SimplePasswordAuthenticator()

    private fun enter(user: String, password: String): Boolean = authenticator.authenticate(user, password, mockk())

    @Test
    fun nobodyEntersBeforeThereIsAPassword() {
        assertFalse(enter(SimpleSftpServer.USER, ""))
    }

    @Test
    fun onlyTheLastPasswordIsValid() {
        authenticator.setPassword("first")
        authenticator.setPassword("second")

        assertTrue(enter(SimpleSftpServer.USER, "second"))
        assertFalse(enter(SimpleSftpServer.USER, "first"))
        assertFalse(enter("someone", "second"))
    }
}
