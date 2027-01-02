/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import org.apache.sshd.server.auth.pubkey.PublickeyAuthenticator
import org.apache.sshd.server.session.ServerSession
import java.security.PublicKey

/** Lets in the device that the phone is paired with. */
internal class DeviceKeyAuthenticator(private val deviceKey: PublicKey) : PublickeyAuthenticator {
    override fun authenticate(user: String, key: PublicKey, session: ServerSession): Boolean =
        user == SimpleSftpServer.USER && deviceKey == key
}
