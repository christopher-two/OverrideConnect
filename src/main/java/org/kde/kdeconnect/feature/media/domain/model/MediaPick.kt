/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** What the user said is playing. */
data class MediaPick(val isSeries: Boolean, val id: Int, val season: Int = 0, val episode: Int = 0)
