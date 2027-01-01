/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad
import org.kde.kdeconnect.feature.remoteinput.domain.model.TvRemote
import org.kde.kdeconnect.feature.remoteinput.domain.repository.RemoteInputRepository

class FakeRemoteInputRepository(touchpad: Touchpad? = null, tvRemote: TvRemote? = null) : RemoteInputRepository {

    val touchpad = MutableStateFlow(touchpad)
    val tvRemote = MutableStateFlow(tvRemote)
    val sent = mutableListOf<RemoteInput>()

    override fun observeTouchpad(deviceId: String): Flow<Touchpad?> = touchpad

    override fun observeTvRemote(deviceId: String): Flow<TvRemote?> = tvRemote

    override fun send(deviceId: String, input: RemoteInput) {
        sent += input
    }
}
