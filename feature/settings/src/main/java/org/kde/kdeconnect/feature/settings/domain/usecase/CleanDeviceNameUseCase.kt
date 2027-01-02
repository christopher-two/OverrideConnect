/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import org.kde.kdeconnect.core.device.LocalDeviceRepository

/** Leaves out of a name that is being typed what the other devices wouldn't accept. */
class CleanDeviceNameUseCase(private val localDeviceRepository: LocalDeviceRepository) {
    operator fun invoke(typedName: String): String = localDeviceRepository.cleanName(typedName)
}
