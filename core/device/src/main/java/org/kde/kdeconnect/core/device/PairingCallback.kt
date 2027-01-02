/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device


interface PairingCallback {
    fun incomingPairRequest()

    fun pairingFailed(error: String)

    fun pairingSuccessful()

    fun unpaired(device: Device)
}
