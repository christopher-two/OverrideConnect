/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog

import org.kde.kdeconnect.feature.media.domain.model.Film


/** @param because the name of the film that is being watched */
data class RecommendedFilm(val film: Film, val because: String)
