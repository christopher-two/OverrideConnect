/*
 * SPDX-FileCopyrightText: 2020 Vincent Blücher <vincent.bluecher@gmail.com>
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import android.content.ClipDescription
import android.content.Intent
import android.net.Uri
import android.webkit.URLUtil
import org.kde.kdeconnect.core.common.extensions.getParcelableArrayListCompat
import org.kde.kdeconnect.core.common.extensions.getParcelableCompat

/** Reads what another app asks to share. */
object SharedIntentReader {
    fun streamsFromIntent(intent: Intent): List<Uri> {
        val extras = intent.extras
        if (extras == null || !extras.containsKey(Intent.EXTRA_STREAM)) {
            return emptyList()
        }
        val uriList = if (Intent.ACTION_SEND_MULTIPLE == intent.action) {
            extras.getParcelableArrayListCompat<Uri?>(Intent.EXTRA_STREAM)
                ?.filterNotNull()
                ?: emptyList()
        } else {
            listOfNotNull(extras.getParcelableCompat<Uri?>(Intent.EXTRA_STREAM))
        }
        return uriList
    }

    fun parseIntentUrls(intent: Intent): List<String> {
        val extras = intent.extras
        val text = extras?.getString(Intent.EXTRA_TEXT)?.trim()
            ?: return emptyList()

        // Detect shared YouTube videos, so we can open them in the browser instead of as text
        val subject = extras.getString(Intent.EXTRA_SUBJECT)
        if (subject != null && subject.endsWith("YouTube")) {
            val index = text.indexOf(": http://youtu.be/")
            if (index > 0) {
                return listOf(text.substring(index + 2)) //Skip ": "
            }
        }

        if (text.contains("\n")) {
            // Firefox separates the links with an empty newline (ie: \n\n).
            // Chrome sets the mime type to text/uri-list and prefixes each link with a number 1., 2., etc.
            val isUriList = intent.clipData?.description?.hasMimeType(ClipDescription.MIMETYPE_TEXT_URILIST) == true

            var urls = text.split("\n").filter { it.isNotBlank() }
            if (isUriList) {
                urls = urls.map { it.replace(Regex("""^\d+\.\s*"""), "") }
            }

            if (urls.all { isUrl(it) }) {
                return urls
            }
        } else if (isUrl(text)) {
            return listOf(text)
        }

        return emptyList()
    }

    private fun isUrl(text: String): Boolean =
        URLUtil.isHttpUrl(text) || URLUtil.isHttpsUrl(text)
}
