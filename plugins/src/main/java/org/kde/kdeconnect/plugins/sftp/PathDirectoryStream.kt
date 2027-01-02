/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import java.nio.file.DirectoryStream
import java.nio.file.Path

/** What a folder has, which [findPaths] looks for when it's asked for. There is nothing to close. */
internal class PathDirectoryStream(private val findPaths: () -> List<Path>) : DirectoryStream<Path> {
    override fun iterator(): MutableIterator<Path> = findPaths().toMutableList().iterator()

    override fun close() = Unit
}
