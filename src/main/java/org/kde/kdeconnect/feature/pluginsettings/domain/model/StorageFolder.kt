/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

/**
 * A folder of this phone that the user has given access to.
 * @param path how it's called in this phone
 */
data class StorageFolder(val uri: String, val path: String)
