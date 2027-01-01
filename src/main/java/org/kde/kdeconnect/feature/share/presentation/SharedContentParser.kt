/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import android.content.Intent
import android.net.Uri
import org.kde.kdeconnect.feature.share.domain.model.SharedContent

/** Null if there is nothing in it that can be sent. */
fun Intent.toSharedContent(): SharedContent? {
    if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return null
    val files = SharedIntentReader.streamsFromIntent(this)
    val urls = SharedIntentReader.parseIntentUrls(this)
    val text = getStringExtra(Intent.EXTRA_TEXT)
    return when {
        files.isNotEmpty() -> SharedContent.Files(files.map(Uri::toString))
        urls.isNotEmpty() -> SharedContent.Links(urls)
        !text.isNullOrBlank() -> SharedContent.Text(text)
        else -> null
    }
}
