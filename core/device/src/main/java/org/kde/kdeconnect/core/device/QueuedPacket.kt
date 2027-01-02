/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback

internal data class QueuedPacket(val np : NetworkPacket, val callback: SendPacketStatusCallback)
