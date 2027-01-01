/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.device.DeviceType
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.connection.FakeDeviceConnections
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.feature.share.FakeShareRepository
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.usecase.GetSharedFileNameUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ObserveShareTargetsUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ShareContentUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class ShareViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val here = ShareTarget("a", "Laptop", DeviceType.LAPTOP, isReachable = true)
    private val away = ShareTarget("b", "Phone", DeviceType.PHONE, isReachable = false)
    private val links = SharedContent.Links(listOf("https://kde.org"))
    private val files = SharedContent.Files(listOf("content://1"))
    private val repository = FakeShareRepository(listOf(here, away))
    private val connections = FakeDeviceConnections()
    private val savedStateHandle = SavedStateHandle()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(content: SharedContent, chosenDeviceId: String? = null): ShareViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return ShareViewModel(
            content,
            chosenDeviceId,
            savedStateHandle,
            ObserveShareTargetsUseCase(repository, dispatchers),
            ShareContentUseCase(repository, dispatchers),
            GetSharedFileNameUseCase(repository, dispatchers),
            RefreshConnectionsUseCase(connections, dispatchers),
        )
    }

    @Test
    fun onlyLinksCanWaitForADevice() = runTest(dispatcher) {
        assertEquals(listOf(here, away), viewModel(links).state.value.targets)
        assertEquals(listOf(here), viewModel(files).state.value.targets)
    }

    @Test
    fun namesTheFiles() = runTest(dispatcher) {
        assertEquals("name of content://1", viewModel(files).state.value.fileName)
        assertNull(viewModel(links).state.value.fileName)
    }

    @Test
    fun sharesOnlyOnce() = runTest(dispatcher) {
        repository.result = ShareResult.SavedForLater
        val viewModel = viewModel(links)
        viewModel.onAction(ShareAction.ChooseTarget("b"))
        viewModel.onAction(ShareAction.ChooseTarget("a"))
        assertEquals(ShareEvent.Finished(ShareResult.SavedForLater), viewModel.events.first())
        assertEquals(listOf("b" to links), repository.shared)
    }

    @Test
    fun doesNotAskIfTheDeviceIsAlreadyChosen() = runTest(dispatcher) {
        val viewModel = viewModel(files, chosenDeviceId = "a")
        assertTrue(viewModel.state.value.isTargetChosen)
        assertEquals(ShareEvent.Finished(ShareResult.Sent), viewModel.events.first())
        assertEquals(listOf("a" to files), repository.shared)
    }

    @Test
    fun doesNotShareAgainAfterTheProcessDies() = runTest(dispatcher) {
        viewModel(files, chosenDeviceId = "a")
        val restored = viewModel(files, chosenDeviceId = "a")
        assertEquals(ShareEvent.Finished(ShareResult.Sent), restored.events.first())
        assertEquals(1, repository.shared.size)
    }
}
