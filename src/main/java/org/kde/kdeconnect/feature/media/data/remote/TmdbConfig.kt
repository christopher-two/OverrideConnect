/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.remote

/** @param language the one that names and summaries come in, such as es-MX */
data class TmdbConfig(val key: String, val baseUrl: String, val imageUrl: String, val language: String)
