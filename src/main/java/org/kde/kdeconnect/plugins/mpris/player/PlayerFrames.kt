/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

/** A rectangle in dp. */
data class Frame(val x: Float, val y: Float, val width: Float, val height: Float) {
    val right: Float get() = x + width
    val bottom: Float get() = y + height

    fun lerpTo(other: Frame, t: Float) = Frame(
        lerp(x, other.x, t),
        lerp(y, other.y, t),
        lerp(width, other.width, t).coerceAtLeast(0f),
        lerp(height, other.height, t).coerceAtLeast(0f),
    )
}

internal fun lerp(from: Float, to: Float, t: Float): Float = from + (to - from) * t

/** Where each part of the player goes, and how tall the whole thing is. */
data class PlayerFrames(
    val contentHeight: Float,
    val cover: Frame,
    val title: Frame,
    val progress: Frame,
    val transport: Frame,
    val secondary: Frame,
    val volume: Frame,
    val lyrics: Frame,
)

private const val MAX_PHONE_WIDTH = 520f
private const val MARGIN = 16f
private const val TRANSPORT_HEIGHT = 88f
private const val COMPACT_TRANSPORT_HEIGHT = 56f
private const val SECONDARY_HEIGHT = 48f
private const val VOLUME_HEIGHT = 44f
private const val PEEK_HEIGHT = 96f
/** The tab that stands on top of the collapsed lyrics card, taken out of its height. */
internal const val PEEK_TAB_HEIGHT = 28f
private const val THUMB_SIZE = 64f

fun isWidePlayer(width: Float, height: Float): Boolean = width >= 840f && height >= 470f

/**
 * One column. [openLyrics] false shows the large cover with a peek of the lyrics at the bottom;
 * true shrinks the cover into a thumbnail and gives the lyrics the middle of the screen.
 */
fun phoneFrames(width: Float, height: Float, fontScale: Float, openLyrics: Boolean): PlayerFrames {
    val columnWidth = minOf(width, MAX_PHONE_WIDTH)
    val left = (width - columnWidth) / 2
    val inner = columnWidth - 2 * MARGIN
    val titleHeight = 58f * fontScale
    val progressHeight = 32f + 20f * fontScale

    // Everything in the closed layout except the cover
    val fixed = 10f + 22f + titleHeight + 4f + progressHeight + 10f + TRANSPORT_HEIGHT + 8f +
        SECONDARY_HEIGHT + 8f + VOLUME_HEIGHT + 12f + PEEK_HEIGHT + MARGIN
    val coverSize = minOf(height - fixed, inner * 0.8f, 360f).coerceAtLeast(120f)
    val contentHeight = maxOf(height, fixed + coverSize)
    val push = (contentHeight - fixed - coverSize) * 0.4f

    val cover = Frame(left + (columnWidth - coverSize) / 2, 10f + push, coverSize, coverSize)
    val title = Frame(left + MARGIN, cover.bottom + 22f, inner, titleHeight)
    val progress = Frame(left + 24f, title.bottom + 4f, columnWidth - 48f, progressHeight)
    val transport = Frame(left + MARGIN, progress.bottom + 10f, inner, TRANSPORT_HEIGHT)
    val secondary = Frame(left + MARGIN, transport.bottom + 8f, inner, SECONDARY_HEIGHT)
    val volume = Frame(left + MARGIN, secondary.bottom + 8f, inner, VOLUME_HEIGHT)

    if (!openLyrics) {
        val peek = Frame(left + MARGIN, contentHeight - MARGIN - PEEK_HEIGHT, inner, PEEK_HEIGHT)
        return PlayerFrames(contentHeight, cover, title, progress, transport, secondary, volume, peek)
    }

    val thumb = Frame(left + 20f, 6f, THUMB_SIZE, THUMB_SIZE)
    val smallTitle = Frame(thumb.right + MARGIN, 6f, columnWidth - thumb.width - 20f - 2 * MARGIN, THUMB_SIZE)
    val compactTransport =
        Frame(left + MARGIN, height - MARGIN - COMPACT_TRANSPORT_HEIGHT, inner, COMPACT_TRANSPORT_HEIGHT)
    val bottomProgress = Frame(left + 24f, compactTransport.y - 4f - progressHeight, columnWidth - 48f, progressHeight)
    val panelTop = thumb.bottom + 14f
    val panel = Frame(left + MARGIN, panelTop, inner, (bottomProgress.y - 4f - panelTop).coerceAtLeast(0f))
    // The secondary row and the volume fade out where they were
    return PlayerFrames(height, thumb, smallTitle, bottomProgress, compactTransport, secondary, volume, panel)
}

/** Two columns: the player on the left, the lyrics always visible on the right. */
fun wideFrames(width: Float, height: Float, fontScale: Float): PlayerFrames {
    val columnWidth = minOf(448f, width * 0.5f - 48f)
    val panelWidth = minOf(640f, width - columnWidth - 96f)
    val gap = (width - columnWidth - panelWidth - 64f).coerceIn(32f, 72f)
    val left = ((width - columnWidth - gap - panelWidth) / 2).coerceAtLeast(0f)
    val titleHeight = 58f * fontScale
    val progressHeight = 32f + 20f * fontScale

    val fixed = MARGIN + 16f + titleHeight + 10f + progressHeight + 10f + TRANSPORT_HEIGHT + 12f +
        SECONDARY_HEIGHT + 10f + VOLUME_HEIGHT + MARGIN
    val coverSize = minOf(height - fixed, columnWidth * 0.8f, 340f).coerceAtLeast(96f)
    val contentHeight = maxOf(height, fixed + coverSize)
    val push = (contentHeight - fixed - coverSize) / 2

    val cover = Frame(left + (columnWidth - coverSize) / 2, MARGIN + push, coverSize, coverSize)
    val title = Frame(left, cover.bottom + 16f, columnWidth, titleHeight)
    val progress = Frame(left, title.bottom + 10f, columnWidth, progressHeight)
    val transport = Frame(left, progress.bottom + 10f, columnWidth, TRANSPORT_HEIGHT)
    val secondary = Frame(left, transport.bottom + 12f, columnWidth, SECONDARY_HEIGHT)
    val volume = Frame(left, secondary.bottom + 10f, columnWidth, VOLUME_HEIGHT)
    val panel = Frame(left + columnWidth + gap, MARGIN, panelWidth, contentHeight - 2 * MARGIN)
    return PlayerFrames(contentHeight, cover, title, progress, transport, secondary, volume, panel)
}
