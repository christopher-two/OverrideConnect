/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.PluginKeys
import org.kde.kdeconnect.feature.device.FakeDeviceDetailsRepository
import org.kde.kdeconnect.feature.device.deviceDetails
import org.kde.kdeconnect.feature.device.tool

class ObserveDeviceUseCaseTest {

    @Test
    fun putsTheMostUsedToolsFirst() = runTest {
        val keys = listOf(
            PluginKeys.DIGITIZER,
            PluginKeys.MPRIS,
            PluginKeys.RUN_COMMAND,
            PluginKeys.CLIPBOARD,
            PluginKeys.MOUSEPAD,
            PluginKeys.PRESENTER,
            PluginKeys.SHARE,
        )
        val repository = FakeDeviceDetailsRepository(deviceDetails(tools = keys.map(::tool)))
        assertEquals(
            listOf(
                PluginKeys.MOUSEPAD,
                PluginKeys.SHARE,
                PluginKeys.RUN_COMMAND,
                PluginKeys.PRESENTER,
                PluginKeys.MPRIS,
                // The rest stay as they came
                PluginKeys.DIGITIZER,
                PluginKeys.CLIPBOARD,
            ),
            ObserveDeviceUseCase(repository, testDispatchers())("a").first()!!.tools.map { it.pluginKey },
        )
    }

    @Test
    fun saysThatTheDeviceIsNotKnown() = runTest {
        assertNull(ObserveDeviceUseCase(FakeDeviceDetailsRepository(null), testDispatchers())("a").first())
    }
}
