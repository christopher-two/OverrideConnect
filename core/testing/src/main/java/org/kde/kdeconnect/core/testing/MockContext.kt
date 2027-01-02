/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import android.content.Context
import io.mockk.every
import io.mockk.mockk

object MockContext {
    fun create(mockSharedPrefs: MockSharedPreference = MockSharedPreference(), block: Context.() -> Unit = {}) : Context {
        return mockk<Context> {
            every { getSharedPreferences(any(), Context.MODE_PRIVATE) } returns mockSharedPrefs
            every { packageName } returns "org.kde.kdeconnect_tp"
            every { applicationContext } returns this
            block()
        }
    }
}
