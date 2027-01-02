/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.usecase

import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.repository.RemoteInputRepository

class SendRemoteInputUseCase(private val remoteInputRepository: RemoteInputRepository) {
    operator fun invoke(deviceId: String, input: RemoteInput) = remoteInputRepository.send(deviceId, input)
}
