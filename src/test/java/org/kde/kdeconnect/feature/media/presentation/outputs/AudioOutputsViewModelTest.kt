/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.outputs

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.media.FakeAudioOutputRepository
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.model.OutputKind
import org.kde.kdeconnect.feature.media.domain.usecase.ObserveAudioOutputsUseCase
import org.kde.kdeconnect.feature.media.domain.usecase.SendAudioOutputCommandUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class AudioOutputsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun showsTheOutputsAndSendsWhatIsAsked() = runTest(dispatcher) {
        val output = AudioOutput("a", "Speakers", OutputKind.Speaker, 50, 100, isMuted = false, isInUse = true)
        val repository = FakeAudioOutputRepository(listOf(output))
        val viewModel = AudioOutputsViewModel(
            "x",
            ObserveAudioOutputsUseCase(repository, testDispatchers(dispatcher)),
            SendAudioOutputCommandUseCase(repository),
        )
        assertEquals(listOf(output), viewModel.state.value.outputs)
        viewModel.onAction(AudioOutputsAction.Send("a", AudioOutputCommand.SetMuted(true)))
        assertEquals(listOf("a" to AudioOutputCommand.SetMuted(true)), repository.sent)
        repository.outputs.value = null
        assertEquals(emptyList<AudioOutput>(), viewModel.state.value.outputs)
    }
}
