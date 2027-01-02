/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo

internal class PendingNsdResolve(val serviceInfo: NsdServiceInfo, val listener: NsdManager.ResolveListener)
