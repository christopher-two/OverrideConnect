/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TvRemote

interface RemoteInputRepository {

    /** Emits null if the device is gone or can't be controlled. */
    fun observeTouchpad(deviceId: String): Flow<Touchpad?>

    /** Emits null if the device is gone or can't be controlled. */
    fun observeTvRemote(deviceId: String): Flow<TvRemote?>

    /** It's only queued here, so it never waits. */
    fun send(deviceId: String, input: RemoteInput)
}
