/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

interface DeviceSummaryRepository {

    /** Emits the current devices, and again when one of them changes. */
    fun observeDevices(): Flow<List<DeviceSummary>>
}
