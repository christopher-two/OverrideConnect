/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.testing.FakeDeviceConnections
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.testDispatchers
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission

class ApplyGrantedPermissionUseCaseTest {

    private val connections = FakeDeviceConnections()
    private val deviceRepository = FakeDeviceRepository()
    private val applyGrantedPermission = ApplyGrantedPermissionUseCase(
        RefreshConnectionsUseCase(connections, testDispatchers()),
        deviceRepository,
    )

    @Test
    fun looksForDevicesOnceTheNetworkCanBeUsed() = runTest {
        applyGrantedPermission(AppPermission.LocalNetwork)
        assertEquals(1, connections.refreshCount)
        assertEquals(0, deviceRepository.reloadCount)
    }

    @Test
    fun reloadsThePluginsThatWantToNotify() = runTest {
        applyGrantedPermission(AppPermission.Notifications)
        assertEquals(0, connections.refreshCount)
        assertEquals(1, deviceRepository.reloadCount)
    }
}
