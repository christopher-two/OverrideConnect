/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.protocol

abstract class SendPacketStatusCallback {
    abstract fun onSuccess()

    abstract fun onFailure(e: Throwable)

    open fun onPayloadProgressChanged(percent: Int) {}
}
