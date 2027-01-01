/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import java.nio.file.attribute.PosixFileAttributes

/** The attributes by their name, as Files.readAttributes gives them. Null if there is no such [view]. */
internal fun PosixFileAttributes.toMap(view: String): Map<String, Any?>? = when (view) {
    "basic" -> mapOf(
        "isDirectory" to isDirectory,
        "isRegularFile" to isRegularFile,
        "isSymbolicLink" to isSymbolicLink,
        "isOther" to isOther,
        "size" to size(),
        "fileKey" to fileKey(),
        "lastModifiedTime" to lastModifiedTime(),
        "lastAccessTime" to lastAccessTime(),
        "creationTime" to creationTime(),
    )
    "posix" -> mapOf(
        "owner" to owner(),
        "group" to group(),
        "permissions" to permissions(),
    )
    else -> null
}
