/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation

fun storageLocation(name: String, uri: String = "content://$name") = StorageLocation(name, StorageFolder(uri, name))
