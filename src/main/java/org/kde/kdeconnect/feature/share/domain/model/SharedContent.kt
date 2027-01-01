/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.model

/** What another app hands over to be sent. */
sealed interface SharedContent {

    /** The only thing that can wait until the device is back. */
    data class Links(val urls: List<String>) : SharedContent

    data class Files(val uris: List<String>) : SharedContent

    data class Text(val text: String) : SharedContent
}
