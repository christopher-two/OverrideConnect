/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain

/** The address that runs a command when it's opened. */
fun commandLink(deviceId: String, commandKey: String): String = "kdeconnect://runcommand/$deviceId/$commandKey"
