/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.extensions

import java.io.Closeable
import java.io.IOException

fun Closeable.closeSafe() {
    try {
        close()
    } catch (_ : IOException) { }
}