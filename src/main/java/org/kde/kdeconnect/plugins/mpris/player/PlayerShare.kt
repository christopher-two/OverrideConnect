/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import android.content.Context
import android.content.Intent
import org.kde.kdeconnect.plugins.mpris.lyrics.BREAK_MARK
import org.kde.kdeconnect.plugins.mpris.lyrics.Lyrics

/** What is sent when sharing a song: its name, and its address if the player told us one. */
fun songShareText(title: String, artist: String, url: String?): String {
    val name = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" – ")
    return listOfNotNull(name, url?.takeIf { it.isNotBlank() }).joinToString("\n")
}

/** The whole lyrics under the name of the song, or null when there are no words to share. */
fun lyricsShareText(title: String, artist: String, lyrics: Lyrics): String? {
    val lines = when (lyrics) {
        // The mark of an instrumental break becomes an empty line
        is Lyrics.Synced -> lyrics.lines.map { if (it.text == BREAK_MARK) "" else it.text }
        is Lyrics.Plain -> lyrics.lines
        else -> return null
    }
    return songShareText(title, artist, null) + "\n\n" + lines.joinToString("\n").trim()
}

fun shareText(context: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(send, null))
}
