/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.shapes

/** The scallop a song's cover gets, so that songs look a little different from one another. */
data class CoverLook(val lobes: Int, val depth: Float)

private val coverLooks =
    listOf(CoverLook(9, 0.045f), CoverLook(4, 0.085f), CoverLook(12, 0.03f), CoverLook(7, 0.05f))

fun coverLookFor(title: String, artist: String): CoverLook =
    coverLooks[(31 * title.hashCode() + artist.hashCode()).mod(coverLooks.size)]
