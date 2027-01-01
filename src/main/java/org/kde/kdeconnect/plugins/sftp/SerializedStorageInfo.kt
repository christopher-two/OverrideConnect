/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import androidx.core.net.toUri
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Persisted in the device preferences, so field names must not change */
@Serializable
internal class SerializedStorageInfo(
    @SerialName("DisplayName") val displayName: String,
    @SerialName("Uri") val uri: String,
) {
    fun toStorageInfo() = StorageInfo(displayName, uri.toUri())
}

internal fun StorageInfo.toSerialized() = SerializedStorageInfo(displayName, uri.toString())
