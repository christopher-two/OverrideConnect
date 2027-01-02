/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

/** How far the pairing with a device has got. */
enum class PairState {
    NotPaired,
    Requested,
    RequestedByPeer,
    Paired,
}
