/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.picture

/** An image that has already been read. Only what draws it needs to know how it's kept. */
interface Picture {
    val width: Int
    val height: Int
}
