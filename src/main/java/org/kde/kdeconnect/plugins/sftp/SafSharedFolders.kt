/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

/**
 * Where each of the folders is in the file system of the server, which has the ones that aren't inside another at its root.
 * They have to be sorted by their Uri.
 */
internal fun List<StorageInfo>.toSharedFolders(): List<SharedFolder> {
    var parent: StorageInfo? = null
    return map { folder ->
        val currentParent = parent
        if (currentParent != null && currentParent.isParentOf(folder)) {
            SharedFolder("/${currentParent.displayName}/${folder.pathInside(currentParent)}", folder.displayName)
        } else {
            parent = folder
            SharedFolder("/${folder.displayName}", folder.displayName)
        }
    }
}

/** Only the ones that aren't inside another. They have to be sorted by their Uri. */
internal fun List<StorageInfo>.withoutChildren(): List<StorageInfo> =
    fold(emptyList()) { parents, folder ->
        if (parents.lastOrNull()?.isParentOf(folder) == true) parents else parents + folder
    }

private fun StorageInfo.isParentOf(other: StorageInfo): Boolean = other.uri.toString().startsWith(uri.toString())

private fun StorageInfo.pathInside(parent: StorageInfo): String =
    uri.path.orEmpty().removePrefix(parent.uri.path.orEmpty())
