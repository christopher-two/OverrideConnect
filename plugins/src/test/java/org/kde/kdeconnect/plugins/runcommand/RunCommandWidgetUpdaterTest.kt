/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.testing.MockContext

@OptIn(ExperimentalCoroutinesApi::class)
class RunCommandWidgetUpdaterTest {

    private val context = MockContext.create()
    private val changes = MutableSharedFlow<List<Device>>()
    private val deviceRepository = mockk<DeviceRepository> {
        every { observeDevices() } returns changes.onStart { emit(emptyList()) }
    }

    @Before
    fun setup() {
        mockkStatic(::forceRefreshWidgets)
        every { forceRefreshWidgets(any()) } returns Unit
    }

    @After
    fun cleanup() = unmockkStatic(::forceRefreshWidgets)

    @Test
    fun redrawsTheWidgetsOncePerChangeWhileStarted() = runTest {
        val updater = RunCommandWidgetUpdater(
            context = context,
            deviceRepository = deviceRepository,
            dispatchers = AppDispatchers(io = UnconfinedTestDispatcher(testScheduler)),
        )

        // Starting twice must not redraw twice, and the current devices aren't a change
        updater.start()
        updater.start()
        verify(exactly = 0) { forceRefreshWidgets(any()) }

        changes.emit(emptyList())
        verify(exactly = 1) { forceRefreshWidgets(context) }

        updater.stop()
        changes.emit(emptyList())
        verify(exactly = 1) { forceRefreshWidgets(context) }
    }
}
