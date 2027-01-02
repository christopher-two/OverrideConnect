/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.model

/** What the user can compare to know that nobody is between both devices. */
data class EncryptionInfo(
    val localFingerprint: String,
    val remoteFingerprint: String,
    val protocolVersion: Int,
)
