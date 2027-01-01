/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageNameError
import org.kde.kdeconnect.feature.pluginsettings.storageLocation

class CheckStorageNameUseCaseTest {

    private val checkName = CheckStorageNameUseCase()
    private val music = storageLocation("Music")
    private val locations = listOf(music, storageLocation("Photos"))

    @Test
    fun theNamesHaveToBeDifferent() {
        assertEquals(StorageNameError.Empty, checkName("", locations, editing = null))
        assertEquals(StorageNameError.AlreadyUsed, checkName("Music", locations, editing = null))
        assertNull(checkName("Films", locations, editing = null))
    }

    @Test
    fun aLocationCanKeepItsName() {
        assertNull(checkName("Music", locations, editing = music))
        assertEquals(StorageNameError.AlreadyUsed, checkName("Photos", locations, editing = music))
    }
}
