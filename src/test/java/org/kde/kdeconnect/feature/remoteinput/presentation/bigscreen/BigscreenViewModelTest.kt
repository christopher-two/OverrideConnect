/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen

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
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.feature.remoteinput.FakeRemoteInputRepository
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteKey
import org.kde.kdeconnect.feature.remoteinput.domain.model.TvRemote
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTvRemoteUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class BigscreenViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun pressesKeysAndTypesWhatIsSaid() = runTest(dispatcher) {
        val remote = TvRemote(DeviceStatus("TV", isReachable = true), showsHome = true, showsBack = true, showsClose = false)
        val repository = FakeRemoteInputRepository(tvRemote = remote)
        val viewModel = BigscreenViewModel(
            "a",
            ObserveTvRemoteUseCase(repository, testDispatchers(dispatcher)),
            SendRemoteInputUseCase(repository),
        )
        assertEquals(remote, viewModel.state.value.remote)
        viewModel.onAction(BigscreenAction.Press(RemoteKey.Select))
        viewModel.onAction(BigscreenAction.TypeText("cats"))
        assertEquals(listOf(RemoteInput.Press(RemoteKey.Select), RemoteInput.TypeText("cats")), repository.sent)
    }
}
