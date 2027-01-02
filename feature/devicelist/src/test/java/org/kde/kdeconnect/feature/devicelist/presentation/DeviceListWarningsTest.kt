/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.devicelist.deviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.model.NetworkStatus

class DeviceListWarningsTest {

    private val network = NetworkStatus(isAvailable = true, isTrusted = true)
    private val someDevice = DeviceList(nearby = listOf(deviceSummary("a", isPaired = false)))

    private fun warnings(
        missingPermissions: Set<AppPermission> = emptySet(),
        network: NetworkStatus = this.network,
        devices: DeviceList = DeviceList(),
    ) = deviceListWarnings(missingPermissions, network, devices)

    @Test
    fun allIsWell() = assertEquals(emptyList<DeviceListWarning>(), warnings())

    @Test
    fun missingPermissionsGoAlone() {
        assertEquals(
            listOf(DeviceListWarning.NoLocalNetworkPermission, DeviceListWarning.NoNotificationsPermission),
            warnings(
                missingPermissions = AppPermission.entries.toSet(),
                network = NetworkStatus(isAvailable = false, isTrusted = false),
                devices = DeviceList(hasDuplicateNames = true),
            ),
        )
    }

    @Test
    fun withoutNetworkItDoesNotMatterIfItIsTrusted() {
        assertEquals(
            listOf(DeviceListWarning.NoNetwork),
            warnings(network = NetworkStatus(isAvailable = false, isTrusted = false)),
        )
    }

    @Test
    fun aDeviceWithinReachMeansThatThereIsNetwork() {
        assertEquals(
            emptyList<DeviceListWarning>(),
            warnings(network = NetworkStatus(isAvailable = false, isTrusted = true), devices = someDevice),
        )
        assertEquals(
            listOf(DeviceListWarning.UntrustedNetwork),
            warnings(network = NetworkStatus(isAvailable = false, isTrusted = false), devices = someDevice),
        )
    }

    @Test
    fun duplicateNamesComeFirst() {
        assertEquals(
            listOf(DeviceListWarning.DuplicateNames, DeviceListWarning.NoNetwork),
            warnings(
                network = NetworkStatus(isAvailable = false, isTrusted = true),
                devices = DeviceList(hasDuplicateNames = true),
            ),
        )
    }
}
