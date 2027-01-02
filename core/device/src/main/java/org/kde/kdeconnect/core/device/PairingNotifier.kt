/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

/** Tells the user about the devices that ask to be paired, even if the app isn't open. */
interface PairingNotifier {

    fun show(device: Device)

    fun hide(deviceId: String)
}
