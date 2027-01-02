/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.presentation

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.findmyphone.FakePhoneRingerRepository
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.GetSeekerNameUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StartRingingUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StopRingingUseCase

class FindMyPhoneViewModelTest {

    private val ringer = FakePhoneRingerRepository(mapOf("a" to "Laptop"))

    private fun createViewModel(deviceId: String) = FindMyPhoneViewModel(
        deviceId,
        GetSeekerNameUseCase(ringer),
        StartRingingUseCase(ringer),
        StopRingingUseCase(ringer),
    )

    @Test
    fun tellsWhoIsLookingForThePhone() {
        assertEquals("Laptop", createViewModel("a").state.value.deviceName)
        assertEquals("", createViewModel("forgotten").state.value.deviceName)
    }

    @Test
    fun ringsOnlyWhileItIsAskedTo() {
        val viewModel = createViewModel("a")
        assertEquals(emptySet<String>(), ringer.ringingFor)

        viewModel.onAction(FindMyPhoneAction.StartRinging)
        assertEquals(setOf("a"), ringer.ringingFor)

        viewModel.onAction(FindMyPhoneAction.StopRinging)
        assertEquals(emptySet<String>(), ringer.ringingFor)
    }
}
