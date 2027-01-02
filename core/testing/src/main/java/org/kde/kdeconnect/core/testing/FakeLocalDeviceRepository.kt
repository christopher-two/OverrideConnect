/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.core.device.LocalDeviceRepository

class FakeLocalDeviceRepository(name: String) : LocalDeviceRepository {

    val name = MutableStateFlow(name)

    override fun observeName(): Flow<String> = name

    override fun setName(name: String) {
        this.name.value = name
    }

    override fun cleanName(name: String): String = name.filterNot { it == ';' }.take(32)
}
