/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import org.apache.sshd.server.auth.password.PasswordAuthenticator
import org.apache.sshd.server.session.ServerSession
import org.kde.kdeconnect.core.security.constantTimeCompare
import java.security.MessageDigest

/** Lets in whoever knows the last password that was set. */
internal class SimplePasswordAuthenticator : PasswordAuthenticator {
    @Volatile
    private var passwordHash: ByteArray = byteArrayOf()

    fun setPassword(password: String) {
        passwordHash = hash(password)
    }

    override fun authenticate(user: String, password: String, session: ServerSession): Boolean =
        user == SimpleSftpServer.USER && constantTimeCompare(passwordHash, hash(password))

    private fun hash(password: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(password.toByteArray(Charsets.UTF_8))
}
