/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers

/** Does everything at once, for the tests that don't care about the order of what runs at the same time. */
@OptIn(ExperimentalCoroutinesApi::class)
fun testDispatchers(dispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()): AppDispatchers =
    AppDispatchers(main = dispatcher, io = dispatcher, connections = dispatcher)
