/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.util.Log
import java.nio.file.attribute.BasicFileAttributeView
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.FileTime

internal class SafBasicFileAttributeView(
    private val path: SafPath,
    private val readAttributes: () -> BasicFileAttributes,
) : BasicFileAttributeView {
    override fun name(): String = "basic"

    override fun readAttributes(): BasicFileAttributes = readAttributes.invoke()

    override fun setTimes(lastModifiedTime: FileTime?, lastAccessTime: FileTime?, createTime: FileTime?) {
        Log.w(TAG, "Setting the times of $path is impossible. Ignored.")
    }

    private companion object {
        const val TAG = "SafBasicAttributeView"
    }
}
