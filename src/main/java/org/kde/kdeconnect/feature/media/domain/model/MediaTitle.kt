/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** A title fit to read. [year] and [quality] are only found in the names of files. */
data class MediaTitle(val name: String, val year: String? = null, val quality: String? = null, val isFile: Boolean = false)
