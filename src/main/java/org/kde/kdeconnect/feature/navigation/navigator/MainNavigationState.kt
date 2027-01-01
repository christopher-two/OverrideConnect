/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import kotlinx.serialization.Serializable
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

/** Where the main shell is: the active tab and the back stack of each one. */
@Serializable
data class MainNavigationState(
    val currentTab: MainTab = MainTab.Devices,
    val stacks: Map<MainTab, List<RouteMain>> = MainTab.entries.associateWith { listOf(it.root) },
) {
    init {
        require(MainTab.entries.all { stacks[it]?.firstOrNull() == it.root }) {
            "Every tab has to start at its root: $stacks"
        }
    }

    val currentRoute: RouteMain
        get() = stackOf(currentTab).last()

    val isAtTabRoot: Boolean
        get() = stackOf(currentTab).size == 1

    /** The device that is open in the devices tab, even while another tab is shown. */
    val selectedDeviceId: String?
        get() = stackOf(MainTab.Devices).filterIsInstance<RouteMain.Device>().lastOrNull()?.deviceId

    fun stackOf(tab: MainTab): List<RouteMain> = stacks.getValue(tab)

    fun withStack(tab: MainTab, stack: List<RouteMain>): MainNavigationState =
        copy(currentTab = tab, stacks = stacks + (tab to stack))
}
