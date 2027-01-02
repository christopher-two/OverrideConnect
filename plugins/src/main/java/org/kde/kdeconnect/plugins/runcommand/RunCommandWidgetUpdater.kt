/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.DeviceRepository

/** Redraws the widgets when a device changes. It outlives the receiver, which only lives for one broadcast. */
class RunCommandWidgetUpdater(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    dispatchers: AppDispatchers,
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private var job: Job? = null

    @Synchronized
    fun start() {
        job?.cancel()
        // Undispatched, so that no change is missed between this call and the first value, which is dropped
        job = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            deviceRepository.observeDevices().drop(1).collect { forceRefreshWidgets(context) }
        }
    }

    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
    }
}
