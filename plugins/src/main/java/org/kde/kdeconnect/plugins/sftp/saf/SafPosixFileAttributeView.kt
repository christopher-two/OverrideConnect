/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.util.Log
import java.nio.file.attribute.FileTime
import java.nio.file.attribute.GroupPrincipal
import java.nio.file.attribute.PosixFileAttributeView
import java.nio.file.attribute.PosixFileAttributes
import java.nio.file.attribute.PosixFilePermission
import java.nio.file.attribute.UserPrincipal

/** SAF doesn't let any of them be changed. It's ignored, because many clients try to do it after copying a file. */
internal class SafPosixFileAttributeView(
    private val path: SafPath,
    private val readAttributes: () -> PosixFileAttributes,
) : PosixFileAttributeView {
    override fun name(): String = "posix"

    override fun readAttributes(): PosixFileAttributes = readAttributes.invoke()

    override fun setTimes(lastModifiedTime: FileTime?, lastAccessTime: FileTime?, createTime: FileTime?) =
        ignoreChangeOf("times")

    override fun getOwner(): UserPrincipal? = null

    override fun setOwner(owner: UserPrincipal?) = ignoreChangeOf("owner")

    override fun setPermissions(perms: MutableSet<PosixFilePermission>?) = ignoreChangeOf("permissions")

    override fun setGroup(group: GroupPrincipal?) = ignoreChangeOf("group")

    private fun ignoreChangeOf(attribute: String) {
        Log.w(TAG, "Setting the $attribute of $path is impossible. Ignored.")
    }

    private companion object {
        const val TAG = "SafPosixAttributeView"
    }
}
