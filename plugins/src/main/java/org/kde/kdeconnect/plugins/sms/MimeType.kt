/*
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

internal object MimeType {
    private const val TYPE_TEXT: String = "text/plain"
    private const val TYPE_IMAGE: String = "image"
    private const val TYPE_VIDEO: String = "video"
    private const val TYPE_AUDIO: String = "audio"

    fun isTypeText(mimeType: String): Boolean = mimeType.startsWith(TYPE_TEXT)

    fun isTypeImage(mimeType: String): Boolean = mimeType.startsWith(TYPE_IMAGE)

    fun isTypeVideo(mimeType: String): Boolean = mimeType.startsWith(TYPE_VIDEO)

    fun isTypeAudio(mimeType: String): Boolean = mimeType.startsWith(TYPE_AUDIO)
}
