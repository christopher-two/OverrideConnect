/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.media.FakeAudioOutputRepository
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.model.OutputKind

class StepOutputVolumeUseCaseTest {

    private val repository = FakeAudioOutputRepository(
        listOf(
            AudioOutput("a", "Monitor", OutputKind.Screen, 50, 100, isMuted = false, isInUse = false),
            AudioOutput("b", "Speakers", OutputKind.Speaker, 100, 100, isMuted = false, isInUse = true),
        )
    )
    private val stepOutputVolume = StepOutputVolumeUseCase(repository)

    @Test
    fun movesTheOneInUseWithinItsLimits() {
        stepOutputVolume("x", isUp = true)
        assertEquals(emptyList<Any>(), repository.sent)
        stepOutputVolume("x", isUp = false)
        val (id, command) = repository.sent.single()
        assertEquals("b", id)
        assertTrue((command as AudioOutputCommand.SetVolume).volume < 100)
    }
}
