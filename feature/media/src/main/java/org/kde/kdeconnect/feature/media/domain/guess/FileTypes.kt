/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

private val videoExtensions =
    setOf("mkv", "mp4", "m4v", "avi", "mov", "webm", "wmv", "flv", "mpg", "mpeg", "ts", "m2ts", "ogv", "3gp")

private val audioExtensions =
    setOf("mp3", "flac", "ogg", "oga", "opus", "m4a", "aac", "wav", "wma", "aiff", "ape", "mka")

/** What [text] ends in, be it an address or the name of a file. */
internal fun extensionOf(text: String): String =
    text.substringBefore('?').substringBefore('#').substringAfterLast('/').substringAfterLast('.', "").lowercase()

internal fun isVideoFile(name: String): Boolean = extensionOf(name) in videoExtensions

internal fun isAudioFile(name: String): Boolean = extensionOf(name) in audioExtensions
