/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.usecase

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.testing.testDispatchers
import org.kde.kdeconnect.feature.devicelist.data.repository.FakeAppPermissionRepository
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.PermissionRequest

class RequestPermissionUseCaseTest {

    private val requestPermission = RequestPermissionUseCase(FakeAppPermissionRepository(), testDispatchers())

    @Test
    fun opensTheSettingsOnceAndroidNoLongerAsks() = runTest {
        val permission = AppPermission.Notifications
        assertEquals(PermissionRequest.AskForIt, requestPermission(permission, canExplain = false))
        assertEquals(PermissionRequest.AskForIt, requestPermission(permission, canExplain = true))
        assertEquals(PermissionRequest.OpenAppSettings, requestPermission(permission, canExplain = false))
        // They are asked for separately
        assertEquals(PermissionRequest.AskForIt, requestPermission(AppPermission.LocalNetwork, canExplain = false))
    }
}
